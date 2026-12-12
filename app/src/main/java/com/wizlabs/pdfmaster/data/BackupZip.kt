package com.wizlabs.pdfmaster.data

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * The backup ZIP (Settings > Back up library). Plain java.util.zip, no Android types.
 *   manifest.json, library.json, library_index.txt, docs/<id>.pdf, signatures/index.json, signatures/<id>.png
 * The reader only ever extracts entries whose names match this list exactly, and builds the file name on disk from the
 * validated id, never from the entry name: a crafted ZIP cannot write outside the destination folder (path traversal).
 */
object BackupFormat {
    const val MANIFEST = "manifest.json"
    const val LIBRARY = "library.json"
    const val INDEX = "library_index.txt"
    const val SIG_INDEX = "signatures/index.json"
    const val FORMAT = 1

    private val ID = Regex("[A-Za-z0-9]{1,40}")
    private val DOC = Regex("docs/([A-Za-z0-9]{1,40})\\.pdf")
    private val SIG = Regex("signatures/([A-Za-z0-9]{1,40})\\.png")

    fun docEntry(id: String) = "docs/$id.pdf"
    fun sigEntry(id: String) = "signatures/$id.png"
    fun validId(id: String) = ID.matches(id)

    sealed interface Kind {
        data class Text(val name: String) : Kind
        data class Doc(val id: String) : Kind
        data class Sig(val id: String) : Kind
    }

    /** What an entry name is, or null when it must be ignored (anything else, including every path with "..", "\\", a drive or a leading "/"). */
    fun classify(name: String): Kind? {
        if (name.contains("..") || name.contains('\\') || name.contains('\u0000') || name.startsWith("/") || name.contains(':')) return null
        return when {
            name == MANIFEST || name == LIBRARY || name == INDEX || name == SIG_INDEX -> Kind.Text(name)
            DOC.matches(name) -> Kind.Doc(DOC.matchEntire(name)!!.groupValues[1])
            SIG.matches(name) -> Kind.Sig(SIG.matchEntire(name)!!.groupValues[1])
            else -> null
        }
    }

    enum class Merge { ADD, REPLACE, SKIP }

    /** Merge rule: a document is added when missing here, replaced only when the backup copy is newer, else left alone. */
    fun decide(localModified: Long?, backupModified: Long): Merge = when {
        localModified == null -> Merge.ADD
        backupModified > localModified -> Merge.REPLACE
        else -> Merge.SKIP
    }

    /**
     * Folders and favourites after a restore: missing folders are added (a folder with the same name here is reused),
     * and only the restored documents take their place from the backup. Everything else is left exactly as it was.
     */
    fun mergeIndex(local: LibraryIndex, backup: LibraryIndex, restoredDocIds: Set<String>): LibraryIndex {
        var out = local
        val idMap = HashMap<String, String>()
        for (f in backup.folders) {
            val same = out.folders.firstOrNull { it.id == f.id } ?: out.folders.firstOrNull { it.name.equals(f.name, true) }
            if (same != null) { idMap[f.id] = same.id; continue }
            out = out.createFolder(f.id, f.name)
            idMap[f.id] = f.id
        }
        for (id in restoredDocIds) {
            val m = backup.metaOf(id)
            val folder = m.folderId?.let { idMap[it] }
            if (folder != null) out = out.move(id, folder)
            if (m.favourite && !out.metaOf(id).favourite) out = out.toggleFavourite(id)
        }
        return out
    }
}

/** Writes the ZIP: text entries and files. Streams, so a big library never sits in memory. */
class BackupWriter(out: OutputStream) : AutoCloseable {
    private val zip = ZipOutputStream(out.buffered(64 * 1024))

    fun text(name: String, content: String) {
        zip.putNextEntry(ZipEntry(name)); zip.write(content.toByteArray(Charsets.UTF_8)); zip.closeEntry()
    }

    /** PDFs and PNGs are already compressed: stored, not deflated twice. */
    fun file(name: String, f: File) {
        val e = ZipEntry(name)
        e.method = ZipEntry.STORED; e.size = f.length(); e.compressedSize = f.length(); e.crc = crcOf(f)
        zip.putNextEntry(e)
        f.inputStream().use { it.copyTo(zip, 64 * 1024) }
        zip.closeEntry()
    }

    private fun crcOf(f: File): Long {
        val c = java.util.zip.CRC32(); val buf = ByteArray(64 * 1024)
        f.inputStream().use { i -> while (true) { val n = i.read(buf); if (n < 0) break; c.update(buf, 0, n) } }
        return c.value
    }

    override fun close() { zip.finish(); zip.close() }
}

/** Result of reading a backup: the text entries and the extracted files (docs by id, signatures by id). */
class BackupContents(val texts: Map<String, String>, val docs: Map<String, File>, val sigs: Map<String, File>)

class BadBackup(message: String) : IOException(message)

object BackupReader {
    const val MAX_TEXT = 32L * 1024 * 1024
    const val MAX_ENTRY = 2L * 1024 * 1024 * 1024
    const val MAX_TOTAL = 8L * 1024 * 1024 * 1024

    /** Extracts into [dest] (created if missing). Throws [BadBackup] when it is not a backup or looks like a zip bomb. */
    fun read(input: InputStream, dest: File, maxTotal: Long = MAX_TOTAL, maxEntry: Long = MAX_ENTRY): BackupContents {
        dest.mkdirs()
        val texts = HashMap<String, String>(); val docs = HashMap<String, File>(); val sigs = HashMap<String, File>()
        var total = 0L
        ZipInputStream(input.buffered(64 * 1024)).use { zip ->
            while (true) {
                val e = zip.nextEntry ?: break
                if (e.isDirectory) continue
                val kind = BackupFormat.classify(e.name) ?: continue          // unknown or unsafe names are never extracted
                when (kind) {
                    is BackupFormat.Kind.Text -> {
                        val bytes = zip.readLimited(BackupReader.MAX_TEXT)
                        total += bytes.size; texts[kind.name] = String(bytes, Charsets.UTF_8)
                    }
                    is BackupFormat.Kind.Doc -> docs[kind.id] = copyOut(zip, File(File(dest, "docs").apply { mkdirs() }, kind.id + ".pdf"), maxEntry).also { total += it.length() }
                    is BackupFormat.Kind.Sig -> sigs[kind.id] = copyOut(zip, File(File(dest, "signatures").apply { mkdirs() }, kind.id + ".png"), maxEntry).also { total += it.length() }
                }
                if (total > maxTotal) throw BadBackup("Backup is too large")
            }
        }
        if (BackupFormat.MANIFEST !in texts || BackupFormat.LIBRARY !in texts) throw BadBackup("Not a Wiz PDF Master backup")
        return BackupContents(texts, docs, sigs)
    }

    private fun InputStream.readLimited(max: Long): ByteArray {
        val out = java.io.ByteArrayOutputStream(); val buf = ByteArray(16 * 1024); var n: Int; var sum = 0L
        while (read(buf).also { n = it } >= 0) { sum += n; if (sum > max) throw BadBackup("Entry too large"); out.write(buf, 0, n) }
        return out.toByteArray()
    }

    private fun copyOut(zip: InputStream, target: File, max: Long): File {
        var sum = 0L
        try {
            target.outputStream().use { o ->
                val buf = ByteArray(64 * 1024); var n: Int
                while (zip.read(buf).also { n = it } >= 0) { sum += n; if (sum > max) throw BadBackup("Entry too large"); o.write(buf, 0, n) }
            }
        } catch (t: Throwable) { target.delete(); throw t }
        return target
    }
}
