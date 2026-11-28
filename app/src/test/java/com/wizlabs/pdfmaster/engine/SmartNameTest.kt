package com.wizlabs.pdfmaster.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SmartNameTest {
    @Test fun detectsTypes() {
        assertEquals(SmartName.DocType.INVOICE, SmartName.detectType("ACME Ltd\nTax Invoice No 12"))
        assertEquals(SmartName.DocType.RECEIPT, SmartName.detectType("Thank you for your purchase!"))
        assertEquals(SmartName.DocType.ID, SmartName.detectType("PASSPORT\nDate of birth"))
        assertEquals(SmartName.DocType.LETTER, SmartName.detectType("Dear Sir,\nI write"))
        assertNull(SmartName.detectType("random words here"))
        assertNull(SmartName.detectType(null))
    }
    @Test fun firstLineSkipsNoise() {
        assertEquals("Meeting notes", SmartName.firstLine("--\n1\n  Meeting notes  \nmore"))
        assertNull(SmartName.firstLine("12\n--\n"))
        assertEquals(40, SmartName.firstLine("x".repeat(10) + " " + "y".repeat(80))!!.length)
    }
    @Test fun suggestFormats() {
        assertEquals("Receipt · 28 Nov 2026", SmartName.suggest("Receipt #4", "28 Nov 2026"))
        assertEquals("Hello world · 28 Nov 2026", SmartName.suggest("Hello world\nbye", "28 Nov 2026"))
        assertEquals("Scan · 28 Nov 2026", SmartName.suggest(null, "28 Nov 2026"))
        assertEquals("रसीद · d", SmartName.suggest("receipt", "d") { "रसीद" })
    }
}
