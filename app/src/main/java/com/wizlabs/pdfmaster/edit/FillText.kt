package com.wizlabs.pdfmaster.edit

/** What kind of mark a Fill & Sign item is (handoff N3/N4). Pure Kotlin helpers below are unit-tested. */
enum class FillKind { TEXT, DATE, TICK, CROSS, INITIALS, DETAILS, SIGNATURE }

/** Remembered so a placed text or date can be edited again: re-rendered into a new image. */
data class FillMeta(val kind: FillKind, val text: String = "", val sizePt: Float = 14f, val bold: Boolean = false)

object FillText {
    /** "Aashish Kumar Singh" -> "AKS"; at most 3 letters; single name -> first two letters; blank -> "". */
    fun initials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { w -> w.any { it.isLetter() } }
        if (parts.isEmpty()) return ""
        val letters = parts.map { w -> w.first { it.isLetter() }.uppercaseChar().toString() }
        return if (letters.size == 1) {
            val w = parts[0].filter { it.isLetter() }
            if (w.length >= 2) w.take(2).replaceFirstChar { it.uppercaseChar() }.let { it[0].uppercaseChar().toString() + it.drop(1).lowercase() } else letters[0]
        } else letters.take(3).joinToString("")
    }

    /** Text size limits for the text-box tool (points on the PDF page). */
    const val MIN_PT = 8f
    const val MAX_PT = 72f
    fun clampSize(pt: Float) = pt.coerceIn(MIN_PT, MAX_PT)

    /** Non-blank lines of the user's profile, in a fixed order, for the "My details" sheet. */
    data class Detail(val label: String, val value: String)
    fun details(name: String, phone: String, email: String, address: String, labels: List<String>): List<Detail> =
        listOf(name, phone, email, address).mapIndexedNotNull { i, v -> v.trim().takeIf { it.isNotEmpty() }?.let { Detail(labels[i], it) } }

    /** Simple e-mail sanity check for the profile (not a validator): one @, a dot after it, no spaces. */
    fun looksLikeEmail(s: String): Boolean {
        val t = s.trim(); val at = t.indexOf('@')
        return at > 0 && at == t.lastIndexOf('@') && t.indexOf('.', at) > at + 1 && !t.endsWith(".") && ' ' !in t
    }
}
