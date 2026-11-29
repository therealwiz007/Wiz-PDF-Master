package com.wizlabs.pdfmaster.read

import org.junit.Assert.assertEquals
import org.junit.Test

class SentenceSplitterTest {
    private fun s(t: String) = SentenceSplitter.split(t).map { it.text }
    @Test fun basic() { assertEquals(listOf("Hello there.", "How are you?", "Fine!"), s("Hello there. How are you? Fine!")) }
    @Test fun keepsAbbreviationsAndDecimals() {
        assertEquals(listOf("Dr. Rao paid 3.5 dollars.", "Next."), s("Dr. Rao paid 3.5 dollars. Next."))
        assertEquals(listOf("J. Smith left."), s("J. Smith left."))
    }
    @Test fun hindiDanda() { assertEquals(listOf("यह एक है।", "वह दो है।"), s("यह एक है। वह दो है।")) }
    @Test fun blankLineSplits() { assertEquals(listOf("Title", "Body text"), s("Title\n\nBody text")) }
    @Test fun rangesPointIntoSource() {
        val t = "One. Two  three? Four"
        SentenceSplitter.split(t).forEach { assertEquals(it.text, t.substring(it.start, it.end)) }
    }
    @Test fun linesWhenThereAreNoSentenceMarks() {
        val t = "MEMBER ID CARD\nName: Meera\nValid till: 31 Dec 2028"
        assertEquals(listOf("MEMBER ID CARD", "Name: Meera", "Valid till: 31 Dec 2028"), s(t))
        SentenceSplitter.split(t).forEach { assertEquals(it.text, t.substring(it.start, it.end)) }
    }
    @Test fun emptyAndSpaces() { assertEquals(emptyList<String>(), s("  \n ")) }
    @Test fun indexAt() {
        val ss = SentenceSplitter.split("One. Two. Three.")
        assertEquals(0, SentenceSplitter.indexAt(ss, 0)); assertEquals(1, SentenceSplitter.indexAt(ss, 6)); assertEquals(2, SentenceSplitter.indexAt(ss, 100))
    }
}
