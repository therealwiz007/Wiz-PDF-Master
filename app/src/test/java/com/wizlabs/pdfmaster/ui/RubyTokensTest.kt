package com.wizlabs.pdfmaster.ui

import androidx.compose.ui.graphics.Color
import com.wizlabs.pdfmaster.ui.theme.Ruby
import com.wizlabs.pdfmaster.ui.theme.contrastRatio
import org.junit.Assert.assertTrue
import org.junit.Test

class RubyTokensTest {
    private fun check(dark: Boolean) {
        Ruby.dark = dark
        assertTrue("ink/bg", contrastRatio(Ruby.ink, Ruby.bg) >= 4.5)
        assertTrue("ink/surface", contrastRatio(Ruby.ink, Ruby.surface) >= 4.5)
        assertTrue("muted/bg", contrastRatio(Ruby.muted, Ruby.bg) >= 4.5)
        assertTrue("onPrimary/primary", contrastRatio(Ruby.onPrimary, Ruby.primary) >= 4.5)
        assertTrue("primary/bg (icons, large text)", contrastRatio(Ruby.primary, Ruby.bg) >= 3.0)
        assertTrue("good/bg", contrastRatio(Ruby.good, Ruby.bg) >= 3.0)
        assertTrue("bad/bg", contrastRatio(Ruby.bad, Ruby.bg) >= 3.0)
    }

    @Test fun lightPaletteContrast() = check(false)
    @Test fun darkPaletteContrast() = check(true)
    @Test fun contrastOfBlackOnWhiteIs21() {
        assertTrue(contrastRatio(Color.Black, Color.White) > 20.9)
    }
}
