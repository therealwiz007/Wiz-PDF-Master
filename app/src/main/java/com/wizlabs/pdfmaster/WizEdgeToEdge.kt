package com.wizlabs.pdfmaster

import android.app.Activity
import android.os.Build
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Wiz edge-to-edge helper (copy this file into any Wiz app; no other dependency).
 *
 * Replaces androidx.activity's `enableEdgeToEdge()`. That helper reaches `Window.setStatusBarColor`,
 * `Window.setNavigationBarColor` and `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`, which Play lists as
 * deprecated for Android 15. This one calls none of them:
 *  - API 35+: targetSdk 36 already enforces edge-to-edge; only the icon colours are set.
 *  - API 26-34: content is laid out behind the bars (`setDecorFitsSystemWindows(false)`); the system keeps its own
 *    bar background (no colour, no cutout mode set), the screens pad themselves with WindowInsets.
 * Call before `setContent` and again whenever the in-app theme changes.
 */
object WizEdgeToEdge {
    fun apply(activity: Activity, darkTheme: Boolean) {
        val window = activity.window
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val ctl = WindowInsetsControllerCompat(window, window.decorView)
        if (Build.VERSION.SDK_INT >= 35) {
            // Transparent bars: icon colour follows the in-app theme.
            ctl.isAppearanceLightStatusBars = !darkTheme
            ctl.isAppearanceLightNavigationBars = !darkTheme
        } else {
            // The system theme still paints the bar background (dark grey / black), so keep light icons.
            ctl.isAppearanceLightStatusBars = false
            ctl.isAppearanceLightNavigationBars = false
        }
        if (Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
    }
}
