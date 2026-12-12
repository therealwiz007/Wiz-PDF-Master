package com.wizlabs.pdfmaster.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.wizlabs.pdfmaster.engine.Expression
import com.wizlabs.pdfmaster.engine.FeelPolicy
import com.wizlabs.pdfmaster.engine.Hap
import com.wizlabs.pdfmaster.engine.Slot
import kotlin.random.Random

/** The three switches of "Sound and touch": Sounds, Vibration and Show mascot. Plain SharedPreferences (no new dependency). */
object WizSettings {
    private const val FILE = "wizfeel"
    var sounds by mutableStateOf(true); private set
    var vibration by mutableStateOf(true); private set
    var showMascot by mutableStateOf(true); private set
    /** Adds "Made with Wiz PDF Master" + the Play link next to a shared PDF (the PDF itself is never changed). ON by default. */
    var shareLink by mutableStateOf(true); private set
    /** True once the saved values have been read (off the main thread at start-up): Paige never flashes before an OFF is known. */
    var loaded by mutableStateOf(false); private set

    fun load(context: Context) {
        val p = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        sounds = p.getBoolean("sounds_enabled", true); vibration = p.getBoolean("haptics_enabled", true); showMascot = p.getBoolean("show_mascot", true); shareLink = p.getBoolean("share_link", true)
        loaded = true
    }

    private fun put(context: Context, key: String, v: Boolean) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(key, v).apply()

    fun setSounds(context: Context, v: Boolean) { sounds = v; put(context, "sounds_enabled", v) }
    fun setVibration(context: Context, v: Boolean) { vibration = v; put(context, "haptics_enabled", v) }
    fun setShareLink(context: Context, v: Boolean) { shareLink = v; put(context, "share_link", v) }
    fun setShowMascot(context: Context, v: Boolean) { showMascot = v; put(context, "show_mascot", v) }
}

/**
 * Sound and touch for the whole app (PLAN §8): `play(slot)`, `haptic(h)`, `emotion(e)`, `mascotTap()`, `release()`.
 * Sounds mark moments only (mascot reactions, saves, signatures, errors, toggles), never ordinary taps, scrolling or the background.
 * Silent and vibrate modes play nothing. The Sounds switch gates audio, the Vibration switch (and the system's touch-feedback
 * setting) gates haptics, and each works without the other. Haptics use [View.performHapticFeedback]: no permission needed.
 * The SoundPool loads on the first sound and is released in `onStop`; the next sound loads it again.
 */
class WizFeel(context: Context, private val view: () -> View?) {
    private val app = context.applicationContext
    private val audio = app.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val policy = FeelPolicy()
    private var pool: SoundPool? = null
    private val ids = HashMap<Slot, Int>()
    private val ready = HashSet<Int>()
    /** Reduce-motion: only Paige's signature sound stops. */
    var reduceMotion = false

    private fun ensurePool(): SoundPool {
        pool?.let { return it }
        val sp = SoundPool.Builder().setMaxStreams(3)
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            .build()
        sp.setOnLoadCompleteListener { _, id, status -> if (status == 0) ready += id }
        pool = sp
        return sp
    }

    private fun idOf(slot: Slot): Int {
        ids[slot]?.let { return it }
        val res = app.resources.getIdentifier("sfx_${slot.file}", "raw", app.packageName)
        if (res == 0) return 0
        val id = ensurePool().load(app, res, 1)
        ids[slot] = id
        return id
    }

    private val audible get() = WizSettings.sounds && audio.ringerMode == AudioManager.RINGER_MODE_NORMAL

    /** Plays [slot]'s sound (if allowed) and its paired haptic on the same frame. */
    fun play(slot: Slot, withHaptic: Boolean = true) {
        if (withHaptic) haptic(slot.haptic)
        if (!audible) return
        if (reduceMotion && slot == Slot.MASCOT_SIGNATURE) return
        if (!policy.allow(slot.file, slot.mascot)) return
        val sp = ensurePool(); val id = idOf(slot)
        if (id == 0 || id !in ready) return // first play may still be loading: skipped, never queued
        sp.play(id, slot.volume, slot.volume, 1, 0, policy.rate(Random.nextDouble()))
    }

    fun haptic(h: Hap) {
        if (h == Hap.NONE || !WizSettings.vibration) return
        val v = view() ?: return
        if (Settings.System.getInt(app.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 0) return
        val c = when (h) {
            Hap.CLICK -> HapticFeedbackConstants.VIRTUAL_KEY
            Hap.TICK -> HapticFeedbackConstants.CLOCK_TICK
            Hap.LOW_TICK -> if (Build.VERSION.SDK_INT >= 34) HapticFeedbackConstants.SEGMENT_FREQUENT_TICK else HapticFeedbackConstants.CLOCK_TICK
            Hap.SUCCESS -> if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS
            Hap.REJECT -> if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
            Hap.NONE -> return
        }
        v.performHapticFeedback(c)
    }

    /** Sound + haptic for a mascot emotion change. */
    fun emotion(e: Expression) { Slot.forEmotion(e)?.let { play(it) } }

    /** A tap on Paige: voice 1..3 in turn, dizzy on the 5th tap in 2 s, the signature when it has been played with. */
    fun mascotTap() { play(Slot.byFile(policy.tapSlot())) }

    // Convenience names used by buttons and switches.
    fun tap() = haptic(Hap.CLICK)
    fun tick() = haptic(Hap.TICK)
    fun confirm() = play(Slot.SUCCESS)
    fun reject() = play(Slot.ERROR)
    fun toggle(on: Boolean) = play(if (on) Slot.TOGGLE_ON else Slot.TOGGLE_OFF)

    fun release() { pool?.release(); pool = null; ids.clear(); ready.clear() }

    companion object {
        /** The activity's instance, for code that has no composition (save moments, failures). Set in MainActivity. */
        @Volatile var current: WizFeel? = null
    }
}

val LocalWizFeel = staticCompositionLocalOf<WizFeel?> { null }

/** The app's [WizFeel], tied to the activity's lifecycle (created in MainActivity, released in onStop). */
@Composable
fun rememberWizFeel(): WizFeel {
    val feel = LocalWizFeel.current
    if (feel != null) return feel
    val ctx = LocalContext.current; val v = LocalView.current
    return androidx.compose.runtime.remember(ctx) { WizFeel(ctx) { v } } // previews / tests only
}
