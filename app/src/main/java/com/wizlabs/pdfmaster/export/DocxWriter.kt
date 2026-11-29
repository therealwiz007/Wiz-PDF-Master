package com.wizlabs.pdfmaster.export

import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Minimal Word writer (N7): text paragraphs only, our own OOXML, no library. Produces
 * [Content_Types].xml, _rels/.rels and word/document.xml. Labelled "Word (text only)" in the UI.
 */
object DocxWriter {
    /** One paragraph per line; a blank line becomes an empty paragraph; [pageBreakAfter] marks where PDF pages end. */
    fun write(paragraphs: List<String>, out: OutputStream, pageBreakBefore: Set<Int> = emptySet()) {
        ZipOutputStream(out).use { z ->
            entry(z, "[Content_Types].xml", CONTENT_TYPES)
            entry(z, "_rels/.rels", RELS)
            entry(z, "word/document.xml", document(paragraphs, pageBreakBefore))
        }
    }

    fun document(paragraphs: List<String>, pageBreakBefore: Set<Int> = emptySet()): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>""")
        paragraphs.forEachIndexed { i, p ->
            append("<w:p>")
            if (i in pageBreakBefore) append("""<w:r><w:br w:type="page"/></w:r>""")
            if (p.isNotEmpty()) append("""<w:r><w:t xml:space="preserve">""").append(escape(p)).append("</w:t></w:r>")
            append("</w:p>")
        }
        append("</w:body></w:document>")
    }

    /** XML-escape and drop characters XML 1.0 cannot hold. */
    fun escape(s: String): String {
        val sb = StringBuilder(s.length + 8)
        for (c in s) when {
            c == '&' -> sb.append("&amp;"); c == '<' -> sb.append("&lt;"); c == '>' -> sb.append("&gt;")
            c == '\t' || c == '\n' || c == '\r' || c.code >= 0x20 -> sb.append(c)
        }
        return sb.toString()
    }

    private fun entry(z: ZipOutputStream, name: String, body: String) {
        z.putNextEntry(ZipEntry(name)); z.write(body.toByteArray(Charsets.UTF_8)); z.closeEntry()
    }

    private const val CONTENT_TYPES = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/></Types>"""
    private const val RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>"""
}
