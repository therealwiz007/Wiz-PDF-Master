package com.wizlabs.pdfmaster.engine

import kotlin.math.abs

/**
 * Compress to a target size: a bounded search over a ladder of settings from gentlest (index 0) to the quality floor.
 * Each probe is one real compress pass (the caller measures the saved file), so the answer is exact, not estimated.
 * Pure Kotlin: the measuring is injected, so the search rules are unit-tested.
 */
object TargetSearch {
    data class Level(val dpi: Int, val quality: Int)

    /** Gentlest to harshest. The last level is the floor below which pages turn unreadable (96 DPI, quality 30). */
    val LADDER = listOf(
        Level(200, 85), Level(200, 70), Level(150, 70), Level(150, 60), Level(150, 50), Level(120, 50),
        Level(120, 42), Level(110, 42), Level(96, 38), Level(96, 32), Level(96, 30)
    )

    const val MAX_PASSES = 6
    /** A result at or under the target and at least this share of it is "close enough": stop, keep the best quality that fits. */
    const val GOOD_FILL = 0.85

    /** The ladder level closest to the estimated plan: where the search starts. */
    fun startIndex(dpi: Int, quality: Int, ladder: List<Level> = LADDER): Int =
        ladder.indices.minByOrNull { abs(ladder[it].dpi - dpi) / 50.0 + abs(ladder[it].quality - quality) / 15.0 } ?: 0

    /**
     * @property best index of the pass to keep: the largest result at or under the target, else the smallest result found.
     * @property met the kept pass is at or under the target.
     * @property floorReached the floor level was probed (the target cannot be met without unreadable pages when [met] is false).
     */
    class Result(val best: Int, val bytes: Long, val passes: Int, val met: Boolean, val floorReached: Boolean, val probed: Map<Int, Long>)

    suspend fun search(
        target: Long, start: Int, size: Int = LADDER.size, maxPasses: Int = MAX_PASSES,
        measure: suspend (Int) -> Long
    ): Result {
        require(size > 0 && target > 0)
        val seen = LinkedHashMap<Int, Long>()
        var failed = -1          // largest index known to miss the target (gentler settings are bigger)
        var fits = size          // smallest index known to fit
        var idx = start.coerceIn(0, size - 1)
        while (true) {
            val bytes = measure(idx)
            seen[idx] = bytes
            if (bytes <= target) {
                fits = minOf(fits, idx)
                if (bytes >= target * GOOD_FILL || idx == 0) break
            } else {
                failed = maxOf(failed, idx)
                if (idx == size - 1) break              // the floor still misses: nothing gentler can fit
            }
            if (seen.size >= maxPasses || fits - failed <= 1) break
            var next = if (fits == size) (idx + size) / 2 else (failed + fits) / 2   // harsher by half the way, or bisect
            if (next <= failed) next = failed + 1
            if (next >= fits) next = fits - 1
            if (next in seen) break
            idx = next
        }
        val under = seen.filter { it.value <= target }
        val best = if (under.isNotEmpty()) under.maxByOrNull { it.value }!!.key else seen.minByOrNull { it.value }!!.key
        return Result(best, seen.getValue(best), seen.size, under.isNotEmpty(), (size - 1) in seen, seen)
    }
}
