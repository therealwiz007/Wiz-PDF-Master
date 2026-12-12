package com.wizlabs.pdfmaster

import com.wizlabs.pdfmaster.data.BackupFormat
import com.wizlabs.pdfmaster.data.BackupReader
import com.wizlabs.pdfmaster.data.BackupWriter
import com.wizlabs.pdfmaster.data.BadBackup
import com.wizlabs.pdfmaster.data.LibraryIndex
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class BackupTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun zipOf(vararg entries: Pair<String, ByteArray>): ByteArray {
        val bo = ByteArrayOutputStream()
        ZipOutputStream(bo).use { z -> for ((n, b) in entries) { z.putNextEntry(ZipEntry(n)); z.write(b); z.closeEntry() } }
        return bo.toByteArray()
    }

    private val manifest = BackupFormat.MANIFEST to "{\"app\":\"com.wizlabs.pdfmaster\",\"format\":1}".toByteArray()
    private val library = BackupFormat.LIBRARY to "{\"docs\":[]}".toByteArray()

    @Test fun zipRoundTripKeepsEveryByte() {
        val pdf = tmp.newFile("a.pdf").apply { writeBytes(ByteArray(300_000) { (it * 31 % 251).toByte() }) }
        val png = tmp.newFile("s.png").apply { writeBytes(byteArrayOf(1, 2, 3, 4, 5)) }
        val bo = ByteArrayOutputStream()
        BackupWriter(bo).use { w ->
            w.text(BackupFormat.MANIFEST, "{\"app\":\"com.wizlabs.pdfmaster\",\"format\":1}")
            w.text(BackupFormat.LIBRARY, "{\"docs\":[{\"id\":\"abc123\"}]}")
            w.text(BackupFormat.INDEX, "WIZINDEX 1\n")
            w.file(BackupFormat.docEntry("abc123"), pdf)
            w.file(BackupFormat.sigEntry("sig1"), png)
        }
        val c = BackupReader.read(ByteArrayInputStream(bo.toByteArray()), tmp.newFolder("out"))
        assertEquals("{\"docs\":[{\"id\":\"abc123\"}]}", c.texts[BackupFormat.LIBRARY])
        assertArrayEquals(pdf.readBytes(), c.docs.getValue("abc123").readBytes())
        assertArrayEquals(png.readBytes(), c.sigs.getValue("sig1").readBytes())
    }

    @Test fun traversalEntriesAreNeverExtracted() {
        val evil = listOf("../evil.pdf", "docs/../../evil.pdf", "docs/..\\..\\evil.pdf", "/etc/evil.pdf", "C:/evil.pdf", "docs/a/b.pdf", "docs/evil.pdf.exe", "signatures/../x.png", "docs/ab cd.pdf")
        val out = tmp.newFolder("dest")
        val bytes = zipOf(manifest, library, *evil.map { it to byteArrayOf(9) }.toTypedArray(), BackupFormat.docEntry("good1") to byteArrayOf(7))
        val c = BackupReader.read(ByteArrayInputStream(bytes), out)
        assertEquals(setOf("good1"), c.docs.keys)
        // nothing outside the destination, and nothing but the validated names inside it
        assertFalse(tmp.root.resolve("evil.pdf").exists())
        assertFalse(out.parentFile!!.resolve("evil.pdf").exists())
        assertEquals(listOf("good1.pdf"), out.resolve("docs").list()!!.toList())
        evil.forEach { assertNull(it, BackupFormat.classify(it)) }
        assertNotNull(BackupFormat.classify("docs/abc123.pdf"))
    }

    @Test fun fileNameOnDiskComesFromTheValidatedId() {
        val out = tmp.newFolder("dest2")
        val c = BackupReader.read(ByteArrayInputStream(zipOf(manifest, library, "docs/Abc123.pdf" to byteArrayOf(1))), out)
        assertEquals("Abc123.pdf", c.docs.getValue("Abc123").name)
        assertEquals(out.resolve("docs"), c.docs.getValue("Abc123").parentFile)
    }

    @Test fun notABackupIsRejected() {
        val out = tmp.newFolder("dest3")
        try { BackupReader.read(ByteArrayInputStream(zipOf("hello.txt" to byteArrayOf(1))), out); org.junit.Assert.fail() } catch (_: BadBackup) {}
        try { BackupReader.read(ByteArrayInputStream("not a zip at all".toByteArray()), out); org.junit.Assert.fail() } catch (_: BadBackup) {}
    }

    @Test fun oversizeEntriesAreRefused() {
        val out = tmp.newFolder("dest4")
        try {
            BackupReader.read(ByteArrayInputStream(zipOf(manifest, library, BackupFormat.docEntry("big") to ByteArray(5000))), out, maxTotal = 1_000_000, maxEntry = 1000)
            org.junit.Assert.fail()
        } catch (_: BadBackup) {}
        assertFalse(out.resolve("docs/big.pdf").exists())
    }

    @Test fun mergeNeverOverwritesNewerItems() {
        assertEquals(BackupFormat.Merge.ADD, BackupFormat.decide(null, 100))
        assertEquals(BackupFormat.Merge.REPLACE, BackupFormat.decide(100, 200))
        assertEquals(BackupFormat.Merge.SKIP, BackupFormat.decide(200, 100))
        assertEquals(BackupFormat.Merge.SKIP, BackupFormat.decide(100, 100))
    }

    @Test fun indexMergeAddsFoldersAndOnlyRestoredPlacements() {
        val local = LibraryIndex().createFolder("f1", "Work").move("keep", "f1")
        val backup = LibraryIndex().createFolder("f9", "work").createFolder("f2", "Taxes")
            .move("d1", "f2").move("d2", "f9").toggleFavourite("d1").move("keep", "f2")
        val merged = BackupFormat.mergeIndex(local, backup, setOf("d1", "d2"))
        assertEquals(listOf("Work", "Taxes"), merged.folders.map { it.name })       // "work" reuses "Work"
        assertEquals("f2", merged.metaOf("d1").folderId); assertTrue(merged.metaOf("d1").favourite)
        assertEquals("f1", merged.metaOf("d2").folderId)
        assertEquals("f1", merged.metaOf("keep").folderId)                          // not restored: untouched
    }

    @Test fun idsMustBePlainLettersAndDigits() {
        assertTrue(BackupFormat.validId("a1B2c3"))
        listOf("", "../a", "a/b", "a b", "a.b", "x".repeat(41)).forEach { assertFalse(it, BackupFormat.validId(it)) }
    }
}
