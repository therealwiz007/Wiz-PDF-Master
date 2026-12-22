package com.wizlabs.pdfmaster

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import kotlin.math.hypot

/**
 * Golden set (2.2.0, debug builds only; run by [ScanGoldenReceiver] or the instrumented wrapper): five drawn document photos with known corners. Each must be found, warp to a page of
 * the right shape, and come out of every filter with readable text (dark ink on light paper).
 */
object ScanGolden {

    private class Scene(val name: String, val q: Quad, val desk: Int, val paper: Int, val shadow: Boolean = false)

    private val scenes = listOf(
        Scene("straight-dark-desk", Quad(P(.12f, .10f), P(.88f, .10f), P(.88f, .90f), P(.12f, .90f)), Color.rgb(60, 45, 35), Color.rgb(245, 244, 240)),
        Scene("strong-perspective", Quad(P(.22f, .08f), P(.80f, .14f), P(.92f, .88f), P(.08f, .80f)), Color.rgb(50, 60, 70), Color.rgb(238, 236, 228)),
        Scene("rotated-20deg", Quad(P(.30f, .06f), P(.92f, .26f), P(.70f, .94f), P(.08f, .74f)), Color.rgb(30, 30, 34), Color.rgb(250, 248, 240)),
        Scene("light-desk-low-contrast", Quad(P(.14f, .12f), P(.86f, .14f), P(.84f, .88f), P(.16f, .86f)), Color.rgb(170, 160, 140), Color.rgb(246, 246, 244)),
        Scene("shadow-gradient", Quad(P(.16f, .10f), P(.84f, .12f), P(.86f, .90f), P(.14f, .88f)), Color.rgb(75, 60, 48), Color.rgb(236, 234, 226), shadow = true)
    )

    private fun photo(s: Scene, w: Int = 960, h: Int = 1280): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(s.desk)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = s.paper
        val path = Path().apply {
            moveTo(s.q.tl.x * w, s.q.tl.y * h); lineTo(s.q.tr.x * w, s.q.tr.y * h)
            lineTo(s.q.br.x * w, s.q.br.y * h); lineTo(s.q.bl.x * w, s.q.bl.y * h); close()
        }
        c.drawPath(path, p)
        // "Print": rows of ink inside the sheet, mapped through the same corners.
        fun pt(u: Float, v: Float): Pair<Float, Float> {
            val tx = s.q.tl.x + (s.q.tr.x - s.q.tl.x) * u; val ty = s.q.tl.y + (s.q.tr.y - s.q.tl.y) * u
            val bx = s.q.bl.x + (s.q.br.x - s.q.bl.x) * u; val by = s.q.bl.y + (s.q.br.y - s.q.bl.y) * u
            return (tx + (bx - tx) * v) * w to (ty + (by - ty) * v) * h
        }
        p.color = Color.rgb(25, 25, 30); p.style = Paint.Style.STROKE; p.strokeWidth = 0.007f * h
        for (row in 0 until 16) {
            val v = 0.16f + row * 0.045f
            val (x1, y1) = pt(0.14f, v); val (x2, y2) = pt(0.86f - (row % 4) * 0.08f, v)
            c.drawLine(x1, y1, x2, y2, p)
        }
        if (s.shadow) {
            val sp = Paint().apply { shader = LinearGradient(0f, 0f, w.toFloat(), 0f, Color.argb(150, 0, 0, 0), Color.argb(0, 0, 0, 0), Shader.TileMode.CLAMP) }
            c.save(); c.clipPath(path); c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), sp); c.restore()
        }
        return bmp
    }

    private fun worstCorner(a: Quad, b: Quad) = a.points.zip(b.points).maxOf { (p, q) -> hypot(p.x - q.x, p.y - q.y) }

    private fun lum(px: Int) = (Color.red(px) * 3 + Color.green(px) * 6 + Color.blue(px)) / 10

    /** Share of ink-dark pixels among the pixels of the page interior (centre 70%). */
    private fun inkShare(b: Bitmap): Double {
        var dark = 0; var n = 0
        for (y in (b.height * .15).toInt() until (b.height * .85).toInt() step 2) for (x in (b.width * .15).toInt() until (b.width * .85).toInt() step 2) {
            n++; if (lum(b.getPixel(x, y)) < 110) dark++
        }
        return dark.toDouble() / n
    }

    private fun paperMean(b: Bitmap): Double {
        var sum = 0L; var n = 0
        for (y in (b.height * .15).toInt() until (b.height * .85).toInt() step 3) for (x in (b.width * .15).toInt() until (b.width * .85).toInt() step 3) {
            val l = lum(b.getPixel(x, y)); if (l > 110) { sum += l; n++ }
        }
        return if (n == 0) 0.0 else sum.toDouble() / n
    }

    /** Returns the report; throws AssertionError on the first failing scene. */
    fun run(): String {
        check(ScanEngine.ensure()) { "OpenCV not loaded" }
        val report = StringBuilder()
        for (s in scenes) {
            val bmp = photo(s)
            val raw = ScanEngine.detectRaw(bmp)
            check(raw != null) { "${s.name}: no outline found" }
            val miss = worstCorner(raw!!, s.q)
            report.append("${s.name}: corner miss %.3f\n".format(miss))
            check(miss < 0.04f) { "${s.name}: corners off by $miss" }
            val page = ScanEngine.warp(bmp, ScanEngine.detect(bmp)!!)
            val ratio = page.width.toFloat() / page.height
            check(ratio in 0.55f..0.95f) { "${s.name}: page shape $ratio" }   // 
            for (f in listOf(ScanFilter.BW, ScanFilter.GRAY, ScanFilter.MAGIC, ScanFilter.LIGHTEN)) {
                val out = ScanEngine.filter(page, f)
                val ink = inkShare(out); val paper = paperMean(out)
                report.append("  ${f.name}: ink %.3f paper %.0f\n".format(ink, paper))
                check(ink in 0.01..0.30) { "${s.name}/${f.name}: ink share $ink" }
                check(paper > 170) { "${s.name}/${f.name}: paper too dark $paper" }
            }
        }
        return report.toString()
    }
}
