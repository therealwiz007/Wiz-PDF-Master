package com.wizlabs.pdfmaster

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayOutputStream

/** Golden checks (handoff section 5): page count and page order survive the PDF operations. */
class GoldenPdfTest {
    private fun fixture(vararg labels: String): PDDocument = PDDocument().apply {
        labels.forEachIndexed { i, _ ->
            addPage(PDPage(PDRectangle(300f + i, 400f)))   // no fonts on a plain JVM; the page width carries the identity
        }
    }

    private fun reload(d: PDDocument): PDDocument { val b = ByteArrayOutputStream().also { d.save(it) }.toByteArray(); d.close(); return PDDocument.load(b) }

    /** Page identity by media-box width (300 + index of the original page): stable without a text layer. */
    private fun ids(d: PDDocument) = (0 until d.numberOfPages).map { (d.getPage(it).mediaBox.width - 300f).toInt() }

    @Test fun reorderKeepsEveryPageAndTheRequestedOrder() {
        val d = fixture("A", "B", "C", "D")
        PdfOps.arrange(d, listOf(PdfOps.PageOp(2), PdfOps.PageOp(0), PdfOps.PageOp(3), PdfOps.PageOp(1)))
        reload(d).use { assertEquals(listOf(2, 0, 3, 1), ids(it)) }
    }

    @Test fun extractingPagesGivesExactlyThosePagesInOrder() {
        val d = fixture("A", "B", "C")
        PdfOps.arrange(d, listOf(PdfOps.PageOp(1), PdfOps.PageOp(2)))
        reload(d).use { assertEquals(listOf(1, 2), ids(it)); assertEquals(2, it.numberOfPages) }
    }

    @Test fun mergeOfThreeFixturesKeepsOrder() {
        val a = fixture("A1", "A2"); val b = fixture("B1"); val c = fixture("C1", "C2", "C3")
        val out = PDDocument()
        listOf(a, b, c).forEach { src -> for (p in src.pages) out.importPage(p) }
        reload(out).use {
            assertEquals(6, it.numberOfPages)
            assertEquals(listOf(0, 1, 0, 0, 1, 2), ids(it))      // A: 0,1  B: 0  C: 0,1,2
        }
        listOf(a, b, c).forEach { it.close() }
    }
}
