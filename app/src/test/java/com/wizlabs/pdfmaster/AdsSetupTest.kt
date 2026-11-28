package com.wizlabs.pdfmaster

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdsSetupTest {
    @Test fun adsAreOff() { assertFalse(AdsSetup.ENABLED); assertFalse(AdsSetup.config().enabled) }

    @Test fun noSlotLivesOnANoAdScreen() {
        for ((slot, screen) in AdsSetup.slotScreens) assertFalse("$slot on $screen", screen in AdsSetup.noAdScreenNames)
    }

    @Test fun slotsMatchTheHandoffTable() {
        assertEquals(setOf("library", "tools", "export_exit", "adfree"), AdsSetup.slotScreens.keys)
    }

    @Test fun everyRealScreenIsEitherAdOrNoAd() {
        // Every Screen type maps to a gate name; none of the working screens may be an ad screen.
        val working = listOf("Camera", "Review", "Crop", "Viewer", "Protect", "Form", "Qr", "Annotate", "Stamp", "Pages", "Merge", "Compress", "ToJpg")
        for (w in working) assertTrue(w, w in AdsSetup.noAdScreenNames)
        for (w in listOf("Onboarding", "ExportSheet", "Print", "ReadAloud", "FillSign")) assertTrue(w, w in AdsSetup.noAdScreenNames)
    }
}
