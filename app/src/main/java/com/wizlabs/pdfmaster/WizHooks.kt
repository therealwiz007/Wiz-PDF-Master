package com.wizlabs.pdfmaster

import android.app.Activity
import androidx.compose.ui.graphics.toArgb
import com.wizlabs.pdfmaster.ui.theme.Ruby
import com.wizlabs.update.UpdatePalette
import com.wizlabs.update.WizReview
import com.wizlabs.update.WizUpdate

/** Screen state read outside Compose (set from the Home composable). */
internal object PdfUi {
    /** True while the calm Home screen is showing: the update card appears on Home only (PLAN §10). */
    @Volatile var onHome = false
    /** Something on Home is asking for attention (multi-select bar, the "open PDFs with" card, an import). */
    @Volatile var homeBusy = false
    /** The "What's new" sheet is open. */
    @Volatile var sheetOpen = false
    /** The "Scan" button floats at the bottom end: the update card lifts clear of it. */
    @Volatile var fabVisible = false
    /** Set by MainActivity: hides the update card when the user leaves Home. */
    @Volatile var hideCard: (() -> Unit)? = null
}

/** Non-blocking Play update card (flexible, always dismissible, English only), coloured from the Ruby tokens. */
internal fun createWizUpdate(activity: Activity): WizUpdate = WizUpdate(activity, object : WizUpdate.Host {
    override fun palette() = UpdatePalette(Ruby.surface.toArgb(), Ruby.line.toArgb(), Ruby.ink.toArgb(), Ruby.muted.toArgb(), Ruby.primary.toArgb(), Ruby.onPrimary.toArgb(), 18)
    override fun mayPromptNow(): Boolean {
        if (!PdfUi.onHome || PdfUi.homeBusy || PdfUi.sheetOpen) return false
        val i = activity.window.decorView.rootWindowInsets
        return !(i != null && android.os.Build.VERSION.SDK_INT >= 30 && i.isVisible(android.view.WindowInsets.Type.ime()))
    }
    override fun appName() = activity.getString(R.string.app_full_name)
    override fun restartNote(): String? = null
    override fun barBottomOffsetPx(): Int {
        val d = activity.resources.displayMetrics.density
        return ((16 + if (PdfUi.fabVisible) 72 else 0) * d).toInt()
    }
}, BuildConfig.DEBUG)

/**
 * Rating prompt (PLAN §10, now-and-then tier N = 2: people scan documents when they need one).
 * The success moment is "a PDF was saved or exported". Play decides whether its sheet shows.
 */
internal object SaveMoment {
    const val MIN_EVENTS = 2
    const val MIN_ACTIVE_DAYS = 3

    /** Call from a coroutine right after a PDF was saved; waits ~600 ms, never with the update card in the same process. */
    suspend fun report(activity: Activity?) {
        val a = activity ?: return
        WizReview.event(a, "saved")
        kotlinx.coroutines.delay(600)
        WizReview.maybeAsk(a, MIN_EVENTS, MIN_ACTIVE_DAYS, WizUpdate.wasShownThisProcess(), BuildConfig.DEBUG)
    }
}

/** A PDF was saved, merged, compressed, signed or exported: one place for sound, mascot and the rating gate. */
object WizMoments {
    /** Emits the name of the new document (null for a plain export). */
    val saved = kotlinx.coroutines.flow.MutableSharedFlow<String?>(extraBufferCapacity = 4)
    fun pdfSaved(name: String? = null) { saved.tryEmit(name) }
}
