package com.wizlabs.pdfmaster.engine

/** Smart file names (N6): "<doc type or first text line> · <date>", e.g. "Receipt · 28 Nov 2026". Pure Kotlin. */
object SmartName {
    enum class DocType(val label: String, val keywords: List<String>) {
        INVOICE("Invoice", listOf("invoice", "bill to", "amount due", "tax invoice", "बिल", "factura", "fatura", "rechnung")),
        RECEIPT("Receipt", listOf("receipt", "thank you for your purchase", "change due", "cash memo", "रसीद", "recibo", "quittung")),
        ID("ID", listOf("passport", "driving licence", "driving license", "identity card", "aadhaar", "date of birth", "आधार", "dni")),
        LETTER("Letter", listOf("dear sir", "dear madam", "yours sincerely", "yours faithfully", "to whom it may concern", "sehr geehrte"));
    }

    /** Doc type from simple keywords in [text] (case-insensitive), or null. First type with a hit wins; order = specificity. */
    fun detectType(text: String?): DocType? {
        if (text.isNullOrBlank()) return null
        val t = text.lowercase()
        return DocType.entries.firstOrNull { ty -> ty.keywords.any { t.contains(it) } }
    }

    /** First usable text line: 3..40 chars, with at least 3 letters, trimmed of punctuation. */
    fun firstLine(text: String?): String? {
        if (text.isNullOrBlank()) return null
        for (raw in text.lines()) {
            val l = raw.trim().trim('-', '_', '*', '.', ':', '|', '=', '#').trim()
            if (l.length < 3) continue
            if (l.count { it.isLetter() } < 3) continue
            return if (l.length <= 40) l else l.take(39).trimEnd() + "…"
        }
        return null
    }

    /**
     * [typeLabel] maps a type to its (localised) label; [date] is the formatted date; [fallback] is used when
     * the scan has no text (e.g. OCR off): "Scan · 28 Nov 2026".
     */
    fun suggest(text: String?, date: String, fallback: String = "Scan", typeLabel: (DocType) -> String = { it.label }): String {
        val head = detectType(text)?.let(typeLabel) ?: firstLine(text) ?: fallback
        return "$head · $date"
    }
}
