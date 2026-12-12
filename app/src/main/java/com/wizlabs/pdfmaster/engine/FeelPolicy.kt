package com.wizlabs.pdfmaster.engine

/**
 * The timing rules of sound and touch (PLAN §8), as pure Kotlin so they can be unit-tested:
 * the same sound is never repeated within 120 ms, a mascot sound at most once per 600 ms, five taps in two seconds make
 * Paige dizzy, and the yawn-hum signature only plays while Paige was touched in the last 30 seconds.
 */
class FeelPolicy(private val now: () -> Long = System::currentTimeMillis) {
    private val lastPlayed = HashMap<String, Long>()
    private var lastMascot = Long.MIN_VALUE / 2
    private val taps = ArrayDeque<Long>()
    private var voiceIndex = 0
    private var tapsSinceSignature = 0

    /** True (and remembered) when [slot] may play now. */
    fun allow(slot: String, mascot: Boolean): Boolean {
        val t = now()
        if (t - (lastPlayed[slot] ?: Long.MIN_VALUE / 2) < SAME_SOUND_GAP_MS) return false
        if (mascot && t - lastMascot < MASCOT_GAP_MS) return false
        lastPlayed[slot] = t
        if (mascot) lastMascot = t
        return true
    }

    /** What a tap on Paige plays: voice 1..3 in turn, "dizzy" on the 5th tap within 2 s, the signature now and then. */
    fun tapSlot(): String {
        val t = now()
        taps.addLast(t)
        while (taps.isNotEmpty() && t - taps.first() > DIZZY_WINDOW_MS) taps.removeFirst()
        if (taps.size >= DIZZY_TAPS) { taps.clear(); tapsSinceSignature = 0; return "mascot_dizzy" }
        tapsSinceSignature++
        // The signature is for someone who has been playing with Paige: the 4th tap of a session within 30 s of the first.
        if (tapsSinceSignature >= SIGNATURE_EVERY && taps.size >= 2 && t - taps.first() <= TOUCH_WINDOW_MS) { tapsSinceSignature = 0; return "mascot_signature" }
        voiceIndex = voiceIndex % 3 + 1
        return "mascot_voice_$voiceIndex"
    }

    /** Pitch (playback rate) in 0.94..1.06, varied per call. */
    fun rate(random: Double): Float = (0.94 + 0.12 * random.coerceIn(0.0, 1.0)).toFloat()

    companion object {
        const val SAME_SOUND_GAP_MS = 120L
        const val MASCOT_GAP_MS = 600L
        const val DIZZY_TAPS = 5
        const val DIZZY_WINDOW_MS = 2000L
        const val TOUCH_WINDOW_MS = 30_000L
        const val SIGNATURE_EVERY = 4
    }
}

/** Slots and the haptic paired with each (PLAN §8). [haptic] is a [Hap]; the player maps it to the best platform effect. */
enum class Hap { NONE, CLICK, TICK, LOW_TICK, SUCCESS, REJECT }

enum class Slot(val file: String, val haptic: Hap, val volume: Float, val mascot: Boolean = false) {
    TOGGLE_ON("toggle_on", Hap.CLICK, 0.35f), TOGGLE_OFF("toggle_off", Hap.TICK, 0.35f),
    SUCCESS("success", Hap.SUCCESS, 0.5f), ERROR("error", Hap.REJECT, 0.35f), POP("pop", Hap.LOW_TICK, 0.35f), DELETE("delete", Hap.LOW_TICK, 0.35f),
    /** A page was captured by the camera (or the shutter button was pressed). */
    SCAN_CAPTURED("scan_captured", Hap.CLICK, 0.35f),
    /** A PDF was saved, merged, compressed, signed or exported. */
    PDF_SAVED("pdf_saved", Hap.SUCCESS, 0.5f),
    /** A signature, date or tick was placed on a page. */
    SIGNATURE_PLACED("signature_placed", Hap.TICK, 0.35f),
    MASCOT_HAPPY("mascot_happy", Hap.CLICK, 0.5f, true), MASCOT_SURPRISED("mascot_surprised", Hap.TICK, 0.5f, true),
    MASCOT_WORRIED("mascot_worried", Hap.LOW_TICK, 0.5f, true), MASCOT_SLEEPY("mascot_sleepy", Hap.NONE, 0.5f, true),
    MASCOT_DIZZY("mascot_dizzy", Hap.TICK, 0.5f, true), MASCOT_SIGNATURE("mascot_signature", Hap.LOW_TICK, 0.5f, true),
    MASCOT_VOICE_1("mascot_voice_1", Hap.TICK, 0.5f, true), MASCOT_VOICE_2("mascot_voice_2", Hap.TICK, 0.5f, true),
    MASCOT_VOICE_3("mascot_voice_3", Hap.TICK, 0.5f, true);

    companion object {
        fun byFile(f: String): Slot = entries.first { it.file == f }

        /** The emotion -> sound map (PLAN §8): happy/excited -> happy, proud -> success, curious/thinking/focused -> voice, surprised, worried/sad, sleepy. */
        fun forEmotion(e: Expression): Slot? = when (e) {
            Expression.HAPPY, Expression.EXCITED -> MASCOT_HAPPY
            Expression.PROUD -> SUCCESS
            Expression.CURIOUS, Expression.THINKING, Expression.FOCUSED -> MASCOT_VOICE_1
            Expression.SURPRISED -> MASCOT_SURPRISED
            Expression.WORRIED, Expression.SAD -> MASCOT_WORRIED
            Expression.SLEEPY -> MASCOT_SLEEPY
        }
    }
}
