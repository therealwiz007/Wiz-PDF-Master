package com.wizlabs.pdfmaster

import android.graphics.Bitmap
import com.wizlabs.pdfmaster.engine.BookSplit
import java.io.File

/**
 * Book mode (N5): one photo of an open book becomes two page photos, split at the spine found by
 * [BookSplit] (a vertical brightness valley between 35 and 65 % of the width; centre when none is clear).
 */
object BookSpread {
    /** Left and right page files written next to [file] (the original is deleted), or null when the photo can't be read. */
    fun split(file: File): List<File>? {
        val full = ScanEngine.decodeFile(file, 3200) ?: return null
        try {
            val w = full.width; val h = full.height
            val small = Bitmap.createScaledBitmap(full, 600.coerceAtMost(w), (h * 600.coerceAtMost(w) / w).coerceAtLeast(1), true)
            val profile = try { columnProfile(small) } finally { if (small !== full) small.recycle() }
            val col = BookSplit.spineColumn(profile)
            val x = ((col?.toFloat() ?: (profile.size / 2f)) / profile.size * w).toInt().coerceIn(w / 5, w * 4 / 5)
            val left = Bitmap.createBitmap(full, 0, 0, x, h)
            val right = Bitmap.createBitmap(full, x, 0, w - x, h)
            val dir = file.parentFile ?: return null
            val lf = File(dir, "${System.nanoTime()}-l.jpg"); val rf = File(dir, "${System.nanoTime()}-r.jpg")
            ScanEngine.saveJpeg(left, lf, 90); ScanEngine.saveJpeg(right, rf, 90)
            left.recycle(); right.recycle()
            file.delete()
            return listOf(lf, rf)
        } finally { full.recycle() }
    }

    /** Mean brightness of every pixel column, over the middle 80 % of the rows (margins and fingers are ignored). */
    private fun columnProfile(b: Bitmap): FloatArray {
        val w = b.width; val h = b.height
        val y0 = (h * 0.1f).toInt(); val y1 = (h * 0.9f).toInt().coerceAtLeast(y0 + 1)
        val sums = FloatArray(w); val row = IntArray(w)
        for (y in y0 until y1) {
            b.getPixels(row, 0, w, 0, y, w, 1)
            for (x in 0 until w) { val p = row[x]; sums[x] += (((p shr 16) and 255) * 0.299f + ((p shr 8) and 255) * 0.587f + (p and 255) * 0.114f) }
        }
        val n = (y1 - y0).toFloat()
        return FloatArray(w) { sums[it] / n }
    }
}
