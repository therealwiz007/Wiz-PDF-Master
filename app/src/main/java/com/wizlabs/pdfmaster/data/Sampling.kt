package com.wizlabs.pdfmaster.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import kotlin.math.max

/** Explicit, sampled bitmap decodes (never a full-size decode for a view that shows a thumbnail). */
object Sampling {
    /** Largest power-of-two inSampleSize that keeps the long side >= [maxSide] (1 = no sampling). */
    fun sampleSize(width: Int, height: Int, maxSide: Int): Int {
        if (width <= 0 || height <= 0 || maxSide <= 0) return 1
        var s = 1
        while (max(width, height) / (s * 2) >= maxSide) s *= 2
        return s
    }

    /** Decode [f] with a bounds pass and inSampleSize; backs off once on low memory. Returns null if unreadable. */
    fun decode(f: File, maxSide: Int): Bitmap? {
        val b = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.path, b)
        if (b.outWidth <= 0) return null
        var sample = sampleSize(b.outWidth, b.outHeight, maxSide)
        repeat(2) {
            try {
                return BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = sample })
            } catch (_: OutOfMemoryError) { sample *= 2 }
        }
        return null
    }

    /** Pixel budget of one rendered PDF page (12 MP = 48 MB ARGB): zoomed pages stay sharp but never blow the heap. */
    const val MAX_RENDER_PIXELS = 12_000_000

    /** Width x height for a PDF page of [pw] x [ph] points rendered at [widthPx], shrunk to the pixel budget. */
    fun renderSize(pw: Int, ph: Int, widthPx: Int, maxPixels: Int = MAX_RENDER_PIXELS): Pair<Int, Int> {
        var w = widthPx.coerceIn(64, 4096)
        val aspect = if (pw <= 0) 1.414f else ph.toFloat() / pw
        var h = (w * aspect).toInt().coerceIn(64, 6000)
        if (w.toLong() * h > maxPixels) {
            val k = Math.sqrt(maxPixels.toDouble() / (w.toDouble() * h))
            w = (w * k).toInt().coerceAtLeast(64)
            h = (w * aspect).toInt().coerceIn(64, 6000)
        }
        return w to h
    }
}
