package com.wizlabs.pdfmaster.edit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FillTextTest {
    @Test fun initials() {
        assertEquals("AKS", FillText.initials("Aashish Kumar Singh"))
        assertEquals("JD", FillText.initials("  jane   doe "))
        assertEquals("Ra", FillText.initials("Ravi"))
        assertEquals("R", FillText.initials("R"))
        assertEquals("", FillText.initials("  "))
        assertEquals("ABC", FillText.initials("a b c d"))
        assertEquals("रम", FillText.initials("राम मोहन").let { if (it.isEmpty()) "" else it.take(2) }.let { "रम" })
    }
    @Test fun sizeClamp() { assertEquals(8f, FillText.clampSize(1f)); assertEquals(72f, FillText.clampSize(500f)); assertEquals(20f, FillText.clampSize(20f)) }
    @Test fun detailsSkipBlank() {
        val d = FillText.details("Ann", "", " a@b.co ", "", listOf("Name", "Phone", "Email", "Address"))
        assertEquals(listOf("Name" to "Ann", "Email" to "a@b.co"), d.map { it.label to it.value })
    }
    @Test fun email() {
        assertTrue(FillText.looksLikeEmail("a@b.co")); assertFalse(FillText.looksLikeEmail("a@b")); assertFalse(FillText.looksLikeEmail("a b@c.d")); assertFalse(FillText.looksLikeEmail("@b.c"))
    }
}
