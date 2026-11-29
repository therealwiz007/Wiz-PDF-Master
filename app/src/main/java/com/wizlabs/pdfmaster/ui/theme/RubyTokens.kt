package com.wizlabs.pdfmaster.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * "Ruby Ink" tokens (handoff section 10). One global dark flag held in snapshot state, so every
 * composable that reads a token recomposes when the theme flips. Old `Wiz*` names in Ui.kt map to these.
 */
object Ruby {
    /** Set by WizTheme from system / user choice. */
    var dark by mutableStateOf(true)

    val bg get() = if (dark) Color(0xFF0F0D13) else Color(0xFFFBFAF8)
    val surface get() = if (dark) Color(0xFF18151F) else Color(0xFFFFFFFF)
    val surfaceHi get() = if (dark) Color(0xFF221E2B) else Color(0xFFF2EFF3)
    val line get() = if (dark) Color(0xFF2E2938) else Color(0xFFE6E1E8)
    val primary get() = if (dark) Color(0xFFFF4F82) else Color(0xFFD61F56)
    val primaryDeep get() = if (dark) Color(0xFFE23E70) else Color(0xFFA3123F)
    val onPrimary get() = if (dark) Color(0xFF1A0610) else Color(0xFFFFFFFF)
    val ink get() = if (dark) Color(0xFFF3F0F7) else Color(0xFF14111A)
    val muted get() = if (dark) Color(0xFFA49DB0) else Color(0xFF5F5869)
    val good get() = if (dark) Color(0xFF34D399) else Color(0xFF15803D)
    val warn get() = if (dark) Color(0xFFFBBF24) else Color(0xFFB45309)
    val bad get() = if (dark) Color(0xFFF87171) else Color(0xFFB91C1C)
    val viewerCanvas get() = if (dark) Color(0xFF0A090D) else Color(0xFFE9E6EC)
    val bar get() = if (dark) Color(0xFF0A090D) else Color(0xFFFFFFFF)
    val beam = Color(0x99FF6A95)
    /** Translucent chrome over camera / images; always dark so white icons stay readable. */
    val glass = Color(0x99101012)
}

/** WCAG contrast ratio of two opaque colours (used by the unit test that guards the palette). */
fun contrastRatio(a: Color, b: Color): Double {
    fun lum(c: Color): Double {
        fun ch(v: Float): Double { val x = v.toDouble(); return if (x <= 0.03928) x / 12.92 else Math.pow((x + 0.055) / 1.055, 2.4) }
        return 0.2126 * ch(c.red) + 0.7152 * ch(c.green) + 0.0722 * ch(c.blue)
    }
    val l1 = lum(a); val l2 = lum(b)
    return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
}
