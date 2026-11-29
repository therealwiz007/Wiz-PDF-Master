package com.wizlabs.pdfmaster.read

/** A sentence and where it sits in the source text, so the text view can highlight it while it is read aloud. */
data class Sentence(val text: String, val start: Int, val end: Int)

object SentenceSplitter {
    private val ABBREV = setOf("mr", "mrs", "ms", "dr", "prof", "sr", "jr", "st", "no", "vs", "etc", "e.g", "i.e", "inc", "ltd")
    private val ENDERS = charArrayOf('.', '!', '?', '।', '。', '؟')

    /** Split on . ! ? । 。 and blank lines; keeps "Dr." / "3.5" together; every char range is within [text]. */
    fun split(text: String): List<Sentence> {
        val first = splitByPunctuation(text)
        // ID cards, receipts and slides have no sentence marks: read them line by line instead of as one block.
        if (first.size <= 1 && text.contains('\n')) {
            val lines = ArrayList<Sentence>(); var off = 0
            for (l in text.split('\n')) {
                val t = l.trim()
                if (t.isNotEmpty()) { val st = off + l.indexOf(t); lines += Sentence(t, st, st + t.length) }
                off += l.length + 1
            }
            if (lines.size > 1) return lines
        }
        return first
    }

    private fun splitByPunctuation(text: String): List<Sentence> {
        val out = ArrayList<Sentence>()
        var start = 0
        var i = 0
        fun emit(endExclusive: Int) {
            var s = start; var e = endExclusive
            while (s < e && text[s].isWhitespace()) s++
            while (e > s && text[e - 1].isWhitespace()) e--
            if (e > s) out += Sentence(text.substring(s, e), s, e)
        }
        while (i < text.length) {
            val c = text[i]
            val paragraphBreak = c == '\n' && i + 1 < text.length && text[i + 1] == '\n'
            if (paragraphBreak) { emit(i); start = i + 1 }
            else if (c in ENDERS) {
                var j = i
                while (j + 1 < text.length && text[j + 1] in ENDERS) j++
                val next = text.getOrNull(j + 1)
                val boundary = next == null || next.isWhitespace()
                if (boundary && !(c == '.' && (isAbbrev(text, i) || isDecimalOrInitial(text, i)))) { emit(j + 1); start = j + 1 }
                i = j
            }
            i++
        }
        emit(text.length)
        return out
    }

    private fun isAbbrev(t: String, dot: Int): Boolean {
        var s = dot
        while (s > 0 && (t[s - 1].isLetter() || t[s - 1] == '.')) s--
        return t.substring(s, dot).lowercase() in ABBREV
    }
    private fun isDecimalOrInitial(t: String, dot: Int): Boolean {
        val prev = t.getOrNull(dot - 1); val next = t.getOrNull(dot + 1)
        if (prev?.isDigit() == true && next?.isDigit() == true) return true
        return prev?.isUpperCase() == true && (dot < 2 || !t[dot - 2].isLetter())   // single capital initial: "J. Smith"
    }

    /** Index of the sentence that contains [offset] (or the last one before it). */
    fun indexAt(sentences: List<Sentence>, offset: Int): Int =
        sentences.indexOfLast { it.start <= offset }.coerceAtLeast(0)
}
