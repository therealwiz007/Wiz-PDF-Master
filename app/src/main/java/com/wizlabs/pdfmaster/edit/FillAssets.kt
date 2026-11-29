package com.wizlabs.pdfmaster.edit

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.wizlabs.pdfmaster.SavedSignature
import com.wizlabs.pdfmaster.SignatureStore

/**
 * Renders Fill & Sign marks (text, dates, ticks, crosses) as transparent images, so they ride the same
 * move / resize / rotate / copy-to-all-pages / stamping pipeline as signatures. Rendered at [SCALE] px
 * per PDF point; the page stamp is flattened (an image), and the original PDF is never changed.
 */
object FillAssets {
    const val SCALE = 4f
    /** Hidden helper signatures start with this, so the "My signatures" picker never lists them. */
    const val HIDDEN = "§"
    private const val MAX_W = 2400

    fun text(text: String, sizePt: Float, bold: Boolean): Bitmap {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF111111.toInt(); textSize = FillText.clampSize(sizePt) * SCALE
            typeface = Typeface.create(Typeface.SANS_SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
        }
        val widest = text.lines().maxOfOrNull { p.measureText(it) } ?: 1f
        val w = widest.toInt().coerceIn(8, MAX_W) + 8
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, p, w).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
        val bmp = Bitmap.createBitmap(w, layout.height.coerceAtLeast(8) + 8, Bitmap.Config.ARGB_8888)
        Canvas(bmp).apply { translate(4f, 4f); layout.draw(this) }
        return bmp
    }

    fun tick(): Bitmap = glyph { c, s, p ->
        val path = Path().apply { moveTo(s * .14f, s * .54f); lineTo(s * .40f, s * .80f); lineTo(s * .86f, s * .20f) }
        c.drawPath(path, p)
    }

    fun cross(): Bitmap = glyph { c, s, p ->
        c.drawLine(s * .16f, s * .16f, s * .84f, s * .84f, p); c.drawLine(s * .84f, s * .16f, s * .16f, s * .84f, p)
    }

    private fun glyph(draw: (Canvas, Float, Paint) -> Unit): Bitmap {
        val s = 14f * SCALE * 2     // a 28 pt box at 4 px/pt
        val bmp = Bitmap.createBitmap(s.toInt(), s.toInt(), Bitmap.Config.ARGB_8888)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF111111.toInt(); style = Paint.Style.STROKE; strokeWidth = s * .12f
            strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        }
        draw(Canvas(bmp), s, p)
        return bmp
    }

    /** Store [bmp] as a hidden helper signature and return it (ink applied later by the placement). */
    suspend fun store(ctx: Context, bmp: Bitmap, ink: Int): SavedSignature {
        val sig = SignatureStore.add(ctx, bmp, ink)
        val hidden = sig.copy(name = HIDDEN + sig.name)
        SignatureStore.update(hidden)
        return hidden
    }

    /** Helper images pile up: delete hidden ones not used for [maxAgeMs]. Called at app start. */
    fun sweep(ctx: Context, maxAgeMs: Long = 3L * 24 * 3600 * 1000) {
        val cut = System.currentTimeMillis() - maxAgeMs
        SignatureStore.ensureLoaded(ctx)
        SignatureStore.items.value.filter { it.name.startsWith(HIDDEN) && it.used < cut }.forEach { SignatureStore.delete(ctx, it.id) }
    }
}

/** "My details" (N3): name, phone, email, address, kept only on the phone in app-private preferences. */
object FillProfile {
    private fun sp(ctx: Context) = ctx.applicationContext.getSharedPreferences("fill_profile", Context.MODE_PRIVATE)
    fun get(ctx: Context, key: String) = sp(ctx).getString(key, "") ?: ""
    fun set(ctx: Context, key: String, v: String) = sp(ctx).edit().putString(key, v.trim().take(200)).apply()
    val KEYS = listOf("name", "phone", "email", "address")
}
