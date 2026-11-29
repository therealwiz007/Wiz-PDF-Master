package com.wizlabs.pdfmaster.engine

/** Book mode (N5): find the spine of an open book in a column-darkness profile. Pure Kotlin, unit-tested. */
object BookSplit {
    /**
     * [profile]: for every pixel column, the mean brightness (0 dark..255 bright) of the page area.
     * The spine is a vertical valley: the darkest smoothed column within 35..65 % of the width.
     * Returns the column index, or null when there is no clear valley (contrast under [minDepth]).
     */
    fun spineColumn(profile: FloatArray, minDepth: Float = 8f): Int? {
        val n = profile.size
        if (n < 20) return null
        val w = (n / 40).coerceAtLeast(2)
        val sm = FloatArray(n) { i -> var s = 0f; var c = 0; for (k in (i - w)..(i + w)) if (k in 0 until n) { s += profile[k]; c++ }; s / c }
        val lo = (n * 0.35f).toInt(); val hi = (n * 0.65f).toInt()
        var best = lo; for (i in lo..hi) if (sm[i] < sm[best]) best = i
        // depth: how much darker the valley is than the brighter average of both page halves
        val left = sm.slice(0 until (n * 0.3f).toInt().coerceAtLeast(1)).average().toFloat()
        val right = sm.slice((n * 0.7f).toInt() until n).average().toFloat()
        val depth = (left + right) / 2f - sm[best]
        return if (depth >= minDepth) best else null
    }
}
