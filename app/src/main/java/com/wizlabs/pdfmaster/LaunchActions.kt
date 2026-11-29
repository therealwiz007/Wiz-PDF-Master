package com.wizlabs.pdfmaster

import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Shortcut / tile / widget requests (N10). Home reads and clears them, so each fires once. */
object LaunchActions {
    const val SCAN = "com.wizlabs.pdfmaster.action.SCAN"
    const val SIGN = "com.wizlabs.pdfmaster.action.SIGN"
    const val OPEN = "com.wizlabs.pdfmaster.action.OPEN"
    var pending by mutableStateOf<String?>(null)
    /** Debug builds only: show the emotion sheet instead of the app (QA). */
    var debugSheet by mutableStateOf(false)

    fun from(intent: Intent?): Boolean {
        val a = intent?.action
        if (a == SCAN || a == SIGN || a == OPEN) { pending = a; return true }
        return false
    }
}
