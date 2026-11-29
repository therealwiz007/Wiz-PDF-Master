package com.wizlabs.pdfmaster.ui.theme

import android.content.Context

/** User theme choice: follow the system (default), or force light / dark. */
object ThemePref {
    const val SYSTEM = "system"
    const val LIGHT = "light"
    const val DARK = "dark"
    private const val FILE = "wiz_settings"
    private const val KEY = "theme"

    /** Effective darkness of the last composed theme; read by the system-bar style. */
    @Volatile var darkNow = true

    private var state: androidx.compose.runtime.MutableState<String>? = null

    /** Snapshot-backed, so a change in Settings recomposes the theme at once. */
    fun get(ctx: Context): String {
        val st = state ?: androidx.compose.runtime.mutableStateOf(
            ctx.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, SYSTEM) ?: SYSTEM
        ).also { state = it }
        return st.value
    }

    fun set(ctx: Context, v: String) {
        ctx.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, v).apply()
        get(ctx); state?.value = v
    }
}
