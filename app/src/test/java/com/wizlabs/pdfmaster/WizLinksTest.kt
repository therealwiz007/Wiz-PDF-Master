package com.wizlabs.pdfmaster

import com.wizlabs.pdfmaster.data.WizLinks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WizLinksTest {
    @Test fun feedbackMailGoesToTheContactAddressWithVersionAndDeviceOnly() {
        val subject = WizLinks.feedbackSubject("Wiz PDF Master", "2.1.0")
        val body = WizLinks.feedbackBody("2.1.0", "15", 35, "Pixel 8")
        val uri = WizLinks.mailto(WizLinks.CONTACT, subject, body)
        assertTrue(uri.startsWith("mailto:valvetecho77@gmail.com?subject="))
        assertEquals("Wiz PDF Master 2.1.0 feedback", subject)
        assertTrue(body.contains("App version: 2.1.0") && body.contains("Android: 15 (API 35)") && body.contains("Device: Pixel 8"))
        assertFalse(uri.contains(" "))                    // encoded: spaces as %20, never '+'
        assertFalse(uri.contains("+"))
        assertTrue(uri.contains("subject=Wiz%20PDF%20Master%202.1.0%20feedback"))
    }

    @Test fun feedbackBodyHasNoIdentifiers() {
        val body = WizLinks.feedbackBody("2.1.0", "14", 34, "SM-A546E").lowercase()
        listOf("imei", "serial", "android_id", "advertising", "email", "account").forEach { assertFalse(body.contains(it)) }
    }

    @Test fun shareTextCarriesPlayLinkWithReferrerWhenOn() {
        val t = WizLinks.shareText(true, "Made with Wiz PDF Master")!!
        assertTrue(t.startsWith("Made with Wiz PDF Master\nhttps://play.google.com/store/apps/details?id=com.wizlabs.pdfmaster"))
        assertTrue(t.endsWith("&referrer=utm_source%3Dshare%26utm_medium%3Dpdfmaster"))
    }

    @Test fun shareTextIsNullWhenSwitchedOff() = assertNull(WizLinks.shareText(false, "Made with Wiz PDF Master"))

    @Test fun marketAndWebLinks() {
        assertEquals("market://details?id=com.wizlabs.billbox", WizLinks.marketUri("com.wizlabs.billbox"))
        assertEquals("https://play.google.com/store/apps/details?id=com.wizlabs.billbox", WizLinks.webUri("com.wizlabs.billbox"))
    }
}
