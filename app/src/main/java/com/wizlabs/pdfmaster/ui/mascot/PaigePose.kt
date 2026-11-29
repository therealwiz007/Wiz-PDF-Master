package com.wizlabs.pdfmaster.ui.mascot

import com.wizlabs.pdfmaster.engine.Action
import com.wizlabs.pdfmaster.engine.Expression
import com.wizlabs.pdfmaster.engine.PaigeBrain
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Plain data holder for Paige's face and body, updated IN PLACE every frame (no allocation).
 * Each expression sets a target for eyes, brows, mouth, body and extras; [update] eases towards it
 * over ~200 ms (a "surprised" pop takes ~110 ms) and layers blink, breathing, glances and one-shots.
 */
class PaigePose {
    // ---- face (eased) ----
    var eyeOpen = 1f; var eyeArc = 0f; var eyeSize = 1f
    var browRaise = 0f; var browTilt = 0f
    var mouthCurve = 0.6f; var mouthOpen = 0f; var mouthWidth = 1f
    // ---- body (eased) ----
    var squash = 1f; var lean = 0f; var tilt = 0f; var armL = 20f; var armR = 20f
    // ---- extras (eased alpha 0..1) ----
    var blush = 0.45f; var sparkle = 0f; var sweat = 0f; var zz = 0f; var bang = 0f; var question = 0f
    var tear = 0f; var droop = 0f; var glasses = 0f; var pen = 0f; var lock = 0f
    // ---- live layers (not eased) ----
    var blinkK = 1f; var pupilX = 0f; var pupilY = 0f
    var bobY = 0f; var scaleX = 1f; var scaleY = 1f; var offY = 0f; var rot = 0f
    var scarfWave = 0f; var winkRight = 0f; var armRWave = 0f
    var time = 0f

    private var lastMs = -1L
    private var rng = Random(42)
    private var nextBlink = 0L; private var closeUntil = 0L
    private var nextBeat = 0L; private var beatStart = -1L; private var beatGlance = 0f
    private var action = Action.NONE; private var actionStart = -1L
    private var fast = false
    private var lastExpr: Expression? = null

    fun trigger(a: Action) { action = a; actionStart = -1L }

    /** Jump straight to [e] with no motion: the still frame for reduce-motion, Battery Saver, hidden. */
    fun snap(e: Expression, glassesOn: Boolean = false, lockOn: Boolean = false) {
        applyTarget(e, glassesOn, lockOn, 1f)
        blinkK = 1f; pupilX = 0f; pupilY = 0f; bobY = 0f; scaleX = 1f; scaleY = 1f; offY = 0f; rot = 0f
        scarfWave = 0f; winkRight = 0f; armRWave = 0f; action = Action.NONE; lastMs = -1L; lastExpr = e
    }

    fun update(nowMs: Long, e: Expression, glassesOn: Boolean, lockOn: Boolean) {
        if (lastMs < 0) { lastMs = nowMs; nextBlink = nowMs + 1200; nextBeat = nowMs + 6000 }
        val dt = (nowMs - lastMs).coerceIn(0, 120).toFloat(); lastMs = nowMs
        time = nowMs / 1000f
        if (lastExpr != e) { fast = e == Expression.SURPRISED; lastExpr = e }
        applyTarget(e, glassesOn, lockOn, 1f - exp(-dt / (if (fast) 38f else 70f)))
        // breathing + bob
        bobY = sin(nowMs / 900.0).toFloat() * 1.4f
        scaleY = 1f + sin(nowMs / 900.0 + 0.6).toFloat() * 0.015f; scaleX = 1f; offY = 0f; rot = 0f
        scarfWave = sin(nowMs / 520.0).toFloat() * 0.35f; winkRight = 0f; armRWave = 0f
        // blink every 3-5 s (slower and longer when sleepy)
        if (nowMs >= nextBlink) { closeUntil = nowMs + (if (e == Expression.SLEEPY) 380 else 140); nextBlink = nowMs + PaigeBrain.nextBlinkDelayMs(rng) }
        blinkK = if (nowMs < closeUntil) 0.08f else 1f
        // idle beat every 8-15 s: look around + small head tilt
        if (beatStart < 0 && nowMs >= nextBeat) { beatStart = nowMs; beatGlance = PaigeBrain.glanceTarget(rng); nextBeat = nowMs + PaigeBrain.nextIdleBeatDelayMs(rng) }
        var gx = 0f
        if (beatStart >= 0) {
            val p = (nowMs - beatStart) / 900f
            if (p >= 1f) beatStart = -1L else { val w = sin(p * PI.toFloat()); gx = beatGlance * w; rot += beatGlance * 3f * w }
        }
        pupilX = gx; pupilY = if (e == Expression.THINKING || e == Expression.CURIOUS) -0.5f else 0f
        runAction(nowMs)
    }

    private fun runAction(now: Long) {
        if (action == Action.NONE) return
        if (actionStart < 0) actionStart = now
        val dur = when (action) { Action.TWIRL -> 420f; Action.WAVE -> 600f; Action.PEEK -> 520f; else -> 400f }
        val p = (now - actionStart) / dur
        if (p >= 1f) { action = Action.NONE; return }
        val s = sin(p * PI.toFloat())
        when (action) {
            Action.HOP, Action.FLIP -> { bobY -= s * 8f; scaleY += s * 0.06f; if (action == Action.FLIP) scaleX = abs(cos(p * PI.toFloat())).coerceAtLeast(0.25f) }
            Action.TWIRL -> { scarfWave = sin(p * 4f * PI.toFloat()) * 1.6f; rot += sin(p * 2f * PI.toFloat()) * 8f; bobY -= s * 4f }
            Action.SHAKE -> lean = sin(p * 6f * PI.toFloat()) * 3f * (1f - p)
            Action.PEEK -> offY = (1f - p) * 10f * (1f - p)
            Action.WINK -> { winkRight = s; scaleY += s * 0.03f }
            Action.WAVE -> armRWave = sin(p * 5f * PI.toFloat()) * 18f + 60f * s
            Action.GIGGLE -> { scaleY += sin(p * 6f * PI.toFloat()) * 0.04f; scaleX -= sin(p * 6f * PI.toFloat()) * 0.03f; blush = (blush + s * 0.3f).coerceAtMost(0.9f) }
            Action.NONE -> Unit
        }
    }

    private fun ease(cur: Float, tgt: Float, k: Float) = cur + (tgt - cur) * k

    private fun applyTarget(e: Expression, glassesOn: Boolean, lockOn: Boolean, k: Float) {
        val t = TARGETS[e.ordinal]
        eyeOpen = ease(eyeOpen, t[0], k); eyeArc = ease(eyeArc, t[1], k); eyeSize = ease(eyeSize, t[2], k)
        browRaise = ease(browRaise, t[3], k); browTilt = ease(browTilt, t[4], k)
        mouthCurve = ease(mouthCurve, t[5], k); mouthOpen = ease(mouthOpen, t[6], k); mouthWidth = ease(mouthWidth, t[7], k)
        squash = ease(squash, t[8], k); lean = ease(lean, t[9], k); tilt = ease(tilt, t[10], k)
        armL = ease(armL, t[11], k); armR = ease(armR, t[12], k)
        blush = ease(blush, t[13], k); sparkle = ease(sparkle, t[14], k); sweat = ease(sweat, t[15], k)
        zz = ease(zz, t[16], k); bang = ease(bang, t[17], k); question = ease(question, t[18], k)
        tear = ease(tear, t[19], k); droop = ease(droop, t[20], k); pen = ease(pen, t[21], k)
        glasses = ease(glasses, if (glassesOn) 1f else 0f, k); lock = ease(lock, if (lockOn) 1f else 0f, k)
    }

    companion object {
        // eyeOpen, eyeArc, eyeSize, browRaise(-3 low..+4 high), browTilt(+worried / -angry), mouthCurve, mouthOpen, mouthWidth,
        // squash, lean, tilt, armL, armR, blush, sparkle, sweat, zz, bang, question, tear, droop, pen
        private val TARGETS = arrayOf(
            /* HAPPY     */ floatArrayOf(1f, 0f, 1f, 0f, 0f, 0.8f, 0f, 1f, 1f, 0f, 0f, 22f, 22f, 0.45f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
            /* EXCITED   */ floatArrayOf(1f, 0.9f, 1.1f, 4f, 0.2f, 1f, 0.9f, 1.15f, 1.03f, 0f, -4f, 140f, 140f, 0.7f, 1f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
            /* PROUD     */ floatArrayOf(0.7f, 0.85f, 1f, 1f, 0f, 0.9f, 0f, 1.05f, 1.02f, 0f, 3f, 55f, 55f, 0.6f, 0.7f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
            /* CURIOUS   */ floatArrayOf(1f, 0f, 1.15f, 3f, 0.1f, 0.2f, 0.15f, 0.8f, 1f, 1f, -6f, 22f, 60f, 0.3f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f),
            /* THINKING  */ floatArrayOf(0.85f, 0f, 0.95f, 2f, -0.4f, 0f, 0f, 0.6f, 1f, 0f, 5f, 22f, 125f, 0.2f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f),
            /* SURPRISED */ floatArrayOf(1f, 0f, 1.35f, 4f, 0.2f, 0f, 1f, 0.45f, 1.05f, 0f, 0f, 70f, 70f, 0.2f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f),
            /* WORRIED   */ floatArrayOf(1f, 0f, 1.1f, 1.5f, 1f, -0.7f, 0f, 0.8f, 0.98f, 0f, 0f, 35f, 35f, 0.1f, 0f, 1f, 0f, 0f, 0f, 0f, 0.2f, 0f),
            /* SAD       */ floatArrayOf(0.75f, 0f, 1f, 0f, 1f, -0.9f, 0f, 0.7f, 0.94f, 0f, 0f, 8f, 8f, 0f, 0f, 0f, 0f, 0f, 0f, 1f, 1f, 0f),
            /* SLEEPY    */ floatArrayOf(0.18f, 0f, 0.95f, -1f, 0f, 0.1f, 0f, 0.6f, 0.97f, 0f, 6f, 12f, 12f, 0.2f, 0f, 0f, 1f, 0f, 0f, 0f, 0.3f, 0f),
            /* FOCUSED   */ floatArrayOf(0.8f, 0f, 0.9f, -1f, -0.5f, 0.05f, 0f, 0.7f, 1f, 0f, 0f, 30f, 30f, 0.15f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        )
    }
}
