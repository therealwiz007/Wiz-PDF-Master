package com.wizlabs.pdfmaster

import com.wizlabs.pdfmaster.data.Sampling
import com.wizlabs.pdfmaster.ui.mascot.PaigeIdle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SamplingTest {
    @Test fun sampleSizeKeepsLongSideAtLeastMax() {
        assertEquals(1, Sampling.sampleSize(1000, 800, 1000))
        assertEquals(2, Sampling.sampleSize(4000, 3000, 1500))
        assertEquals(8, Sampling.sampleSize(4000, 3000, 480))
        assertEquals(1, Sampling.sampleSize(300, 200, 480))
        assertEquals(1, Sampling.sampleSize(0, 0, 480))
        assertEquals(1, Sampling.sampleSize(4000, 3000, 0))
    }

    @Test fun renderSizeStaysInsideThePixelBudget() {
        val (w, h) = Sampling.renderSize(595, 842, 4096)
        assertTrue(w.toLong() * h <= Sampling.MAX_RENDER_PIXELS)
        assertTrue(w >= 2500)                         // still sharp
        assertEquals(842f / 595f, h.toFloat() / w, 0.01f)
    }

    @Test fun renderSizeLeavesNormalPagesAlone() {
        assertEquals(1080 to 1528, Sampling.renderSize(595, 842, 1080))
        assertEquals(260 to 367, Sampling.renderSize(595, 842, 260))
    }

    @Test fun paigeRestsAfterTwentySecondsAndNotBefore() {
        assertFalse(PaigeIdle.settled(0))
        assertFalse(PaigeIdle.settled(19_999_000_000L))
        assertTrue(PaigeIdle.settled(20_000_000_000L))
    }
}
