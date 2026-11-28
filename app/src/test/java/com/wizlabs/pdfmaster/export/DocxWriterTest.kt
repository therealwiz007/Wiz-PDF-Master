package com.wizlabs.pdfmaster.export

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DocxWriterTest {
    private fun parts(bytes: ByteArray): Map<String, String> {
        val m = LinkedHashMap<String, String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { z -> generateSequence { z.nextEntry }.forEach { m[it.name] = z.readBytes().toString(Charsets.UTF_8) } }
        return m
    }
    @Test fun validZipWithThreeParts() {
        val bo = ByteArrayOutputStream(); DocxWriter.write(listOf("Hello", "", "World & <co>"), bo)
        val p = parts(bo.toByteArray())
        assertEquals(listOf("[Content_Types].xml", "_rels/.rels", "word/document.xml"), p.keys.toList())
        assertTrue(p["word/document.xml"]!!.contains("Hello"))
        assertTrue(p["word/document.xml"]!!.contains("World &amp; &lt;co&gt;"))
        assertEquals(3, Regex("<w:p>").findAll(p["word/document.xml"]!!).count())
    }
    @Test fun escapesAndDropsControlChars() { assertEquals("a&amp;b", DocxWriter.escape("a&b\u0001")) }
    @Test fun unicodeSurvives() {
        val bo = ByteArrayOutputStream(); DocxWriter.write(listOf("नमस्ते"), bo)
        assertTrue(parts(bo.toByteArray())["word/document.xml"]!!.contains("नमस्ते"))
    }
    @Test fun pageBreaks() {
        assertTrue(DocxWriter.document(listOf("a", "b"), setOf(1)).contains("""<w:br w:type="page"/>"""))
    }
    @Test fun wellFormedXml() {
        val doc = DocxWriter.document(listOf("x < y", "ok"))
        javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(ByteArrayInputStream(doc.toByteArray()))
    }
}
