package com.wizlabs.pdfmaster.engine

import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BookSplitTest {
    private fun spread(n: Int, valleyAt: Int, depth: Float) = FloatArray(n) { i ->
        val d = Math.abs(i - valleyAt) / (n * 0.04f); 200f - depth * Math.exp(-(d * d).toDouble()).toFloat()
    }
    @Test fun findsCentredSpine() {
        val c = BookSplit.spineColumn(spread(400, 205, 80f))!!
        assertTrue("got $c", Math.abs(c - 205) <= 6)
    }
    @Test fun findsOffCentreSpine() {
        val c = BookSplit.spineColumn(spread(400, 160, 60f))!!
        assertTrue("got $c", Math.abs(c - 160) <= 6)
    }
    @Test fun flatPageHasNoSpine() { assertNull(BookSplit.spineColumn(FloatArray(400) { 200f })) }
    @Test fun valleyOutsideCentreBandIgnored() { assertNull(BookSplit.spineColumn(spread(400, 40, 90f))) }
    @Test fun tinyProfileIsNull() { assertNull(BookSplit.spineColumn(FloatArray(5))) }
}
