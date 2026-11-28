package com.wizlabs.pdfmaster.ui.mascot

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Paige's geometry in a 100x100 unit box, built ONCE. A sheet of paper with a folded top-right
 * corner, eyes, brows, a mouth, mitten hands, tiny feet and a ruby scan-beam scarf.
 * Reusable Path / Stroke objects are rewound each frame, so drawing allocates nothing.
 */
class PaigeArt {
    private val page = Path().apply {
        moveTo(30f, 15f); lineTo(64f, 15f); lineTo(78f, 29f); lineTo(78f, 77f)
        quadraticTo(78f, 85f, 70f, 85f); lineTo(30f, 85f); quadraticTo(22f, 85f, 22f, 77f)
        lineTo(22f, 23f); quadraticTo(22f, 15f, 30f, 15f); close()
    }
    private val fold = Path()
    private val mouth = Path()
    private val brow = Path()
    private val arc = Path()
    private val tail = Path()
    private val misc = Path()
    private val s1 = Stroke(1.2f, cap = StrokeCap.Round)
    private val s14 = Stroke(1.4f, cap = StrokeCap.Round)
    private val s2 = Stroke(2f, cap = StrokeCap.Round)
    private val s16 = Stroke(1.6f, cap = StrokeCap.Round)
    private val s32 = Stroke(3.2f, cap = StrokeCap.Round)

    private companion object {
        val Ink = Color(0xFF14111A); val Cheek = Color(0xFFFF9BB8); val Scarf = Color(0xFFD61F56)
        val Glow = Color(0xFFFF6A95); val Lines = Color(0xFFD9D3DD); val Tongue = Color(0xFFFF7FA3)
        val Zero = Offset.Zero
    }

    fun DrawScope.draw(p: PaigePose, dark: Boolean) {
        val u = size.minDimension / 100f
        val pageC = if (dark) Color(0xFFF3F0F7) else Color(0xFFFFFFFF)
        val outline = if (dark) Color(0xFF2E2938) else Color(0xFFE6E1E8)
        val foldC = Color(0xFFF2EFF3)
        scale(u, u, pivot = Zero) {
            // body transform: bob, lean, peek offset, tilt/rot, squash around the feet
            translate(p.lean, p.bobY + p.offY) {
                rotate(p.tilt * 0.6f + p.rot, pivot = Offset(50f, 85f)) {
                    scale(p.scaleX, p.squash * p.scaleY, pivot = Offset(50f, 85f)) { body(p, pageC, outline, foldC) }
                }
            }
        }
    }

    private fun DrawScope.body(p: PaigePose, pageC: Color, outline: Color, foldC: Color) {
        // feet
        drawOval(outline, Offset(32f, 84f), Size(11f, 5f)); drawOval(outline, Offset(57f, 84f), Size(11f, 5f))
        // arms behind the page edge, then body
        arm(p, true, outline, pageC); arm(p, false, outline, pageC)
        drawPath(page, pageC, style = Fill)
        drawPath(page, outline, style = s14)
        // folded corner (droops when sad)
        fold.rewind(); fold.moveTo(64f, 15f); fold.lineTo(64f + p.droop * 6f, 29f + p.droop * 2f); fold.lineTo(78f, 29f - p.droop * 2f); fold.close()
        drawPath(fold, foldC, style = Fill); drawPath(fold, outline, style = s1)
        // belly text lines
        for (i in 0..2) drawLine(Lines, Offset(33f, 66f + i * 5.5f), Offset(if (i == 2) 55f else 67f, 66f + i * 5.5f), 2f, StrokeCap.Round)
        scarf(p)
        face(p)
        extras(p, outline)
        hand(p, true, outline, pageC); hand(p, false, outline, pageC)
        props(p)
    }

    private fun DrawScope.scarf(p: PaigePose) {
        drawRoundRect(Glow.copy(alpha = 0.30f), Offset(20f, 49f), Size(60f, 12f), androidx.compose.ui.geometry.CornerRadius(6f, 6f))
        drawRoundRect(Scarf, Offset(21f, 52f), Size(58f, 6f), androidx.compose.ui.geometry.CornerRadius(3f, 3f))
        // trailing end that swings
        val sw = p.scarfWave
        tail.rewind(); tail.moveTo(70f, 57f); tail.lineTo(77f + sw * 3f, 66f + sw); tail.lineTo(72f + sw * 3f, 68f + sw); tail.lineTo(66f, 58f); tail.close()
        drawPath(tail, Scarf)
    }

    private fun DrawScope.face(p: PaigePose) {
        val squint = p.eyeArc
        val open = p.eyeOpen * p.blinkK
        for (side in 0..1) {
            val cx = if (side == 0) 40f else 60f
            var o = open
            if (side == 1 && p.winkRight > 0.01f) o = open * (1f - p.winkRight * 0.95f)
            val r = 4.6f * p.eyeSize
            val ey = 37f
            val h = (2f * r * o).coerceAtLeast(1.5f)
            val ex = cx + p.pupilX * 1.4f
            if (squint < 0.99f) {
                drawOval(Ink.copy(alpha = 1f - squint), Offset(ex - r, ey - h / 2f + p.pupilY), Size(2f * r, h))
                if (o > 0.4f) drawCircle(Color.White.copy(alpha = (1f - squint) * 0.9f), 1.3f, Offset(ex + 1.3f, ey - h * 0.22f + p.pupilY))
            }
            if (squint > 0.01f) {   // happy "^" arc
                arc.rewind(); arc.moveTo(cx - 5f, ey + 2.5f); arc.quadraticTo(cx, ey - 5f, cx + 5f, ey + 2.5f)
                drawPath(arc, Ink.copy(alpha = squint), style = s2)
            }
            if (p.glasses > 0.02f) drawCircle(Ink.copy(alpha = p.glasses), 7.6f, Offset(cx, ey), style = s14)
            // eyebrow: the inner end is the one towards the nose
            val dir = if (side == 0) 1f else -1f
            val by = 28.5f - p.browRaise
            brow.rewind()
            brow.moveTo(cx - 5f * dir, by + p.browTilt * 1.8f)
            brow.quadraticTo(cx, by - 1.2f, cx + 5f * dir, by - p.browTilt * 1.8f)
            drawPath(brow, Ink, style = s16)
            if (p.blush > 0.01f) drawOval(Cheek.copy(alpha = p.blush), Offset(cx + (if (side == 0) -8f else 2f), 42.5f), Size(6f, 3.6f))
        }
        // glasses bridge
        if (p.glasses > 0.02f) drawLine(Ink.copy(alpha = p.glasses), Offset(47.4f, 37f), Offset(52.6f, 37f), 1.4f)
        // mouth
        val w = 7f * p.mouthWidth; val y = 47f; val c = p.mouthCurve
        mouth.rewind()
        mouth.moveTo(50f - w, y - c * 1.8f); mouth.quadraticTo(50f, y + c * 6f, 50f + w, y - c * 1.8f)
        if (p.mouthOpen > 0.12f) {
            mouth.quadraticTo(50f, y + c * 6f + p.mouthOpen * 13f, 50f - w, y - c * 1.8f)
            drawPath(mouth, Ink, style = Fill)
            if (p.mouthOpen > 0.5f) drawOval(Tongue, Offset(50f - w * 0.45f, y + 1f + p.mouthOpen * 2.5f), Size(w * 0.9f, p.mouthOpen * 3f))
        } else drawPath(mouth, Ink, style = s2)
    }

    private fun DrawScope.extras(p: PaigePose, outline: Color) {
        if (p.sparkle > 0.02f) {
            val t = (sin(p.time * 5f) * 0.5f + 0.5f)
            star(80f, 14f, 4f + t * 1.5f, Glow.copy(alpha = p.sparkle)); star(15f, 24f, 3f + (1f - t) * 1.5f, Glow.copy(alpha = p.sparkle * 0.8f))
        }
        if (p.sweat > 0.02f) {
            misc.rewind(); misc.moveTo(72f, 26f); misc.quadraticTo(75.5f, 31f, 72f, 33.5f); misc.quadraticTo(68.5f, 31f, 72f, 26f)
            drawPath(misc, Color(0xFF7DD3FC).copy(alpha = p.sweat))
        }
        if (p.tear > 0.02f) drawOval(Color(0xFF7DD3FC).copy(alpha = p.tear * 0.9f), Offset(36f, 42f + p.tear * 3f), Size(2.4f, 4f))
        if (p.zz > 0.02f) {
            val a = p.zz * (0.55f + 0.45f * sin(p.time * 2.4f))
            for (i in 0..1) {
                val zx = 74f + i * 6f; val zy = 16f - i * 6f - ((p.time * 3f) % 3f); val z = 3.4f + i * 1.4f
                misc.rewind(); misc.moveTo(zx, zy); misc.lineTo(zx + z, zy); misc.lineTo(zx, zy + z); misc.lineTo(zx + z, zy + z)
                drawPath(misc, Glow.copy(alpha = a), style = s16)
            }
        }
        if (p.bang > 0.02f) {
            drawLine(Scarf.copy(alpha = p.bang), Offset(84f, 8f), Offset(84f, 17f), 2.6f, StrokeCap.Round); drawCircle(Scarf.copy(alpha = p.bang), 1.5f, Offset(84f, 21f))
        }
        if (p.question > 0.02f) {
            arc.rewind(); arc.moveTo(80f, 12f); arc.cubicTo(80f, 5f, 90f, 5f, 90f, 12f); arc.cubicTo(90f, 16f, 85f, 16f, 85f, 21f)
            drawPath(arc, Scarf.copy(alpha = p.question), style = Stroke(2.4f, cap = StrokeCap.Round)); drawCircle(Scarf.copy(alpha = p.question), 1.5f, Offset(85f, 26f))
        }
    }

    private fun DrawScope.star(x: Float, y: Float, r: Float, c: Color) {
        misc.rewind(); misc.moveTo(x, y - r); misc.quadraticTo(x, y, x + r, y); misc.quadraticTo(x, y, x, y + r)
        misc.quadraticTo(x, y, x - r, y); misc.quadraticTo(x, y, x, y - r); drawPath(misc, c)
    }

    // arm angle: 0 = hanging down, 90 = out sideways, 180 = straight up
    private fun handPos(p: PaigePose, left: Boolean): Offset {
        val ang = if (left) p.armL else (if (p.armRWave > 0f) p.armRWave + 40f else p.armR)
        val a = (ang * PI / 180.0).toFloat()
        val sx = if (left) 22f else 78f; val dir = if (left) -1f else 1f
        return Offset(sx + dir * sin(a) * 9f, 56f + cos(a) * 9f * 0.9f - (if (ang > 100f) 2f else 0f))
    }

    private fun DrawScope.arm(p: PaigePose, left: Boolean, outline: Color, pageC: Color) {
        val h = handPos(p, left); drawLine(outline, Offset(if (left) 22f else 78f, 56f), h, 3.2f, StrokeCap.Round)
    }

    private fun DrawScope.hand(p: PaigePose, left: Boolean, outline: Color, pageC: Color) {
        val h = handPos(p, left); drawCircle(pageC, 4f, h); drawCircle(outline, 4f, h, style = s1)
    }

    private fun DrawScope.props(p: PaigePose) {
        if (p.pen > 0.02f) {  // pen at the chin, in the right hand
            val h = handPos(p, false)
            rotate(35f, pivot = h) {
                drawLine(Ink.copy(alpha = p.pen), Offset(h.x, h.y - 11f), Offset(h.x, h.y + 1f), 2.4f, StrokeCap.Round)
                drawLine(Glow.copy(alpha = p.pen), Offset(h.x, h.y + 1f), Offset(h.x, h.y + 3.5f), 2.4f, StrokeCap.Round)
            }
        }
        if (p.lock > 0.02f) {
            val x = 82f; val y = 40f; val a = p.lock
            arc.rewind(); arc.moveTo(x - 3f, y); arc.lineTo(x - 3f, y - 3f); arc.quadraticTo(x, y - 8f, x + 3f, y - 3f); arc.lineTo(x + 3f, y)
            drawPath(arc, Ink.copy(alpha = a), style = s16)
            drawRoundRect(Scarf.copy(alpha = a), Offset(x - 5f, y), Size(10f, 8f), androidx.compose.ui.geometry.CornerRadius(2f, 2f))
            drawCircle(Color.White.copy(alpha = a), 1.1f, Offset(x, y + 4f))
        }
    }
}
