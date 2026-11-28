package com.wizlabs.pdfmaster.engine

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaigeBrainTest {
    @Test fun hasAtLeastTenEmotions() { assertTrue(Expression.entries.size >= 10) }

    @Test fun homeIdleWithDocumentsIsHappy() {
        assertEquals(Expression.HAPPY, PaigeBrain.react(PaigeEvent.HomeIdle(true, 14)).expression)
    }

    @Test fun emptyLibraryIsCuriousAndPeeks() {
        val m = PaigeBrain.react(PaigeEvent.HomeIdle(false, 14))
        assertEquals(Expression.CURIOUS, m.expression)
        assertEquals(Action.PEEK, m.action)
        assertEquals(Line.SCAN_FIRST, m.line)
    }

    @Test fun lateNightIsSleepyEvenWhenEmpty() {
        for (h in listOf(22, 23, 0, 3, 4)) assertEquals("hour $h", Expression.SLEEPY, PaigeBrain.react(PaigeEvent.HomeIdle(false, h)).expression)
        for (h in listOf(5, 12, 21)) assertFalse("hour $h", PaigeBrain.react(PaigeEvent.HomeIdle(true, h)).expression == Expression.SLEEPY)
    }

    @Test fun savedScanIsProudWithFlipAndName() {
        val m = PaigeBrain.react(PaigeEvent.ScanSaved("Receipt · 28 Nov 2026"))
        assertEquals(Expression.PROUD, m.expression); assertEquals(Action.FLIP, m.action)
        assertEquals(Line.SAVED, m.line); assertEquals("Receipt · 28 Nov 2026", m.arg)
    }

    @Test fun longNamesAreShortened() {
        val m = PaigeBrain.react(PaigeEvent.ScanSaved("x".repeat(80)))
        assertTrue(m.arg!!.length <= 24); assertTrue(m.arg!!.endsWith("…"))
    }

    @Test fun ocrIsFocusedWithGlasses() {
        val m = PaigeBrain.react(PaigeEvent.OcrRunning)
        assertEquals(Expression.FOCUSED, m.expression); assertTrue(m.glasses); assertEquals(Line.READING, m.line)
    }

    @Test fun compressIsThinking() {
        val m = PaigeBrain.react(PaigeEvent.CompressRunning)
        assertEquals(Expression.THINKING, m.expression); assertEquals(Line.SHRINKING, m.line)
    }

    @Test fun exportDoneIsExcitedWithTwirl() {
        val m = PaigeBrain.react(PaigeEvent.ExportDone)
        assertEquals(Expression.EXCITED, m.expression); assertEquals(Action.TWIRL, m.action); assertEquals(Line.EXPORT_READY, m.line)
    }

    @Test fun errorIsWorriedAndShakes() {
        val m = PaigeBrain.react(PaigeEvent.Error)
        assertEquals(Expression.WORRIED, m.expression); assertEquals(Action.SHAKE, m.action); assertEquals(Line.COULDNT_OPEN, m.line)
    }

    @Test fun passwordShowsLockProp() {
        val m = PaigeBrain.react(PaigeEvent.PasswordNeeded)
        assertEquals(Expression.THINKING, m.expression); assertTrue(m.lockProp); assertEquals(Line.NEEDS_PASSWORD, m.line)
    }

    @Test fun tapReactionsCycleThroughFourDistinctActions() {
        val first4 = (0..3).map { PaigeBrain.tapReaction(it) }
        assertEquals(4, first4.toSet().size)
        assertEquals(first4[0], PaigeBrain.tapReaction(4))
        assertEquals(PaigeBrain.tapReaction(-1), PaigeBrain.tapReaction(3))
    }

    @Test fun timersStayInTheirRanges() {
        val r = Random(7)
        repeat(500) {
            assertTrue(PaigeBrain.nextBlinkDelayMs(r) in 3000..5000)
            assertTrue(PaigeBrain.nextIdleBeatDelayMs(r) in 8000..15000)
            assertTrue(PaigeBrain.glanceTarget(r) in -1f..1f)
        }
    }
}
