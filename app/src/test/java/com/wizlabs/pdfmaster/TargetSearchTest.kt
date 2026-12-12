package com.wizlabs.pdfmaster

import com.wizlabs.pdfmaster.engine.TargetSearch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TargetSearchTest {
    /** A document whose size falls smoothly from 10 MB (gentlest) to 1 MB (floor) over the 11 levels. */
    private fun sizeOf(i: Int) = 10_000_000L - i * 900_000L
    private fun run(target: Long, start: Int, size: (Int) -> Long = ::sizeOf): Pair<TargetSearch.Result, List<Int>> {
        val calls = ArrayList<Int>()
        val r = runBlocking { TargetSearch.search(target, start) { calls += it; size(it) } }
        return r to calls
    }

    @Test fun stopsAtOnceWhenTheFirstPassIsCloseEnough() {
        val (r, calls) = run(target = 5_000_000, start = 5)        // level 5 = 5.5 MB misses; level 6 = 4.6 MB fits (92 %)
        assertTrue(r.met)
        assertEquals(6, r.best)
        assertTrue(calls.size <= 3)
        assertTrue(r.bytes <= 5_000_000 && r.bytes >= 4_250_000)
    }

    @Test fun neverMoreThanSixPasses() {
        val steep: (Int) -> Long = { i -> 10_000_000L shr (i / 2) }   // 10, 10, 5, 5, 2.5 ... jumps: hard to land within 85 %
        for (target in listOf(900_000L, 2_000_000L, 3_100_000L, 7_000_000L)) for (start in 0..10) {
            val (r, calls) = run(target, start, steep)
            assertTrue("target $target start $start: ${calls.size} passes", calls.size <= TargetSearch.MAX_PASSES)
            assertEquals(calls.size, r.passes)
        }
    }

    @Test fun keepsTheBestQualityThatFits() {
        val (r, _) = run(target = 6_000_000, start = 10)            // the estimate was far too harsh (floor): search back up
        assertTrue(r.met)
        assertEquals(5_500_000L, r.bytes)                            // level 5: 5.5 MB is the largest at or under 6 MB
        assertEquals(5, r.best)
    }

    @Test fun unreachableTargetReportsTheClosestResultAndTheFloor() {
        val (r, calls) = run(target = 500_000, start = 3)           // even the floor (1 MB) is above 0.5 MB
        assertFalse(r.met)
        assertTrue(r.floorReached)
        assertEquals(10, r.best)
        assertEquals(1_000_000L, r.bytes)
        assertTrue(calls.size <= TargetSearch.MAX_PASSES)
    }

    @Test fun gentlestLevelFittingEndsTheSearch() {
        val (r, calls) = run(target = 20_000_000, start = 4)        // everything fits: go as gentle as possible
        assertTrue(r.met)
        assertEquals(0, r.best)
        assertTrue(calls.size <= TargetSearch.MAX_PASSES)
    }

    @Test fun startIndexIsTheClosestLevel() {
        assertEquals(0, TargetSearch.startIndex(200, 85))
        assertEquals(TargetSearch.LADDER.size - 1, TargetSearch.startIndex(96, 30))
        assertEquals(TargetSearch.LADDER.indexOf(TargetSearch.Level(150, 60)), TargetSearch.startIndex(150, 60))
    }

    @Test fun ladderIsGentleToHarsh() {
        val l = TargetSearch.LADDER
        assertTrue(l.zipWithNext().all { (a, b) -> b.dpi <= a.dpi && b.quality <= a.quality })
        assertEquals(96, l.last().dpi); assertEquals(30, l.last().quality)
    }
}
