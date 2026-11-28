package com.wizlabs.pdfmaster.engine

import kotlin.random.Random

/** Everything Paige can feel. Each one changes eyes, brows, mouth and body (see PaigePose). */
enum class Expression { HAPPY, EXCITED, PROUD, CURIOUS, THINKING, SURPRISED, WORRIED, SAD, SLEEPY, FOCUSED }

/** One-shot reactions, 600 ms at most, played on top of the current expression. */
enum class Action { NONE, HOP, TWIRL, SHAKE, PEEK, WINK, FLIP, WAVE, GIGGLE }

/** Speech lines as keys, so the UI can show them in any of the 12 languages. */
enum class Line { NONE, SCAN_FIRST, SAVED, READING, SHRINKING, EXPORT_READY, COULDNT_OPEN, NEEDS_PASSWORD }

/** Things that happen in the app that Paige reacts to (section 14 table). */
sealed interface PaigeEvent {
    data class HomeIdle(val hasDocuments: Boolean, val hourOfDay: Int) : PaigeEvent
    data class ScanSaved(val name: String) : PaigeEvent
    data object OcrRunning : PaigeEvent
    data object CompressRunning : PaigeEvent
    data object ExportDone : PaigeEvent
    data object Error : PaigeEvent
    data object PasswordNeeded : PaigeEvent
}

/** What Paige should show: the settled expression, a one-shot action, an optional line, and a prop. */
data class Mood(
    val expression: Expression,
    val action: Action = Action.NONE,
    val line: Line = Line.NONE,
    /** Name for lines that carry one ("Saved: {name}."), capped at 24 characters. */
    val arg: String? = null,
    val lockProp: Boolean = false,
    val glasses: Boolean = false
)

/** Pure logic: no Android types, so every mapping is unit-tested. */
object PaigeBrain {
    const val NIGHT_FROM = 22
    const val NIGHT_TO = 5

    fun isLateNight(hour: Int) = hour >= NIGHT_FROM || hour < NIGHT_TO

    fun react(e: PaigeEvent): Mood = when (e) {
        is PaigeEvent.HomeIdle -> when {
            isLateNight(e.hourOfDay) -> Mood(Expression.SLEEPY)
            !e.hasDocuments -> Mood(Expression.CURIOUS, Action.PEEK, Line.SCAN_FIRST)
            else -> Mood(Expression.HAPPY)
        }
        is PaigeEvent.ScanSaved -> Mood(Expression.PROUD, Action.FLIP, Line.SAVED, shorten(e.name))
        PaigeEvent.OcrRunning -> Mood(Expression.FOCUSED, line = Line.READING, glasses = true)
        PaigeEvent.CompressRunning -> Mood(Expression.THINKING, line = Line.SHRINKING)
        PaigeEvent.ExportDone -> Mood(Expression.EXCITED, Action.TWIRL, Line.EXPORT_READY)
        PaigeEvent.Error -> Mood(Expression.WORRIED, Action.SHAKE, Line.COULDNT_OPEN)
        PaigeEvent.PasswordNeeded -> Mood(Expression.THINKING, line = Line.NEEDS_PASSWORD, lockProp = true)
    }

    /** The reaction pool for taps: four different ones, cycling, so a tap never repeats itself. */
    private val tapPool = listOf(Action.WINK, Action.FLIP, Action.WAVE, Action.GIGGLE)
    fun tapReaction(tapCount: Int): Action = tapPool[Math.floorMod(tapCount, tapPool.size)]

    /** Delay until the next blink: 3 to 5 seconds. */
    fun nextBlinkDelayMs(r: Random): Long = 3000L + r.nextLong(2001)

    /** Delay until the next small idle beat (look around, stretch): 8 to 15 seconds. */
    fun nextIdleBeatDelayMs(r: Random): Long = 8000L + r.nextLong(7001)

    /** Where the eyes glance during an idle beat: x in -1..1 (towards the main control). */
    fun glanceTarget(r: Random): Float = (r.nextFloat() * 2f - 1f)

    private fun shorten(s: String, max: Int = 24) = if (s.length <= max) s else s.take(max - 1).trimEnd() + "…"
}
