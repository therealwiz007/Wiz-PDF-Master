package com.wizlabs.pdfmaster.read

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * Read aloud (N9) with Android's own TextToSpeech (offline voices if the phone has them): play / pause,
 * speed, and the index of the sentence being spoken so the text view can highlight it.
 */
class ReadAloud(ctx: Context, private val onFinished: () -> Unit) {
    var ready by mutableStateOf(false); private set
    var failed by mutableStateOf(false); private set
    var playing by mutableStateOf(false); private set
    var index by mutableIntStateOf(0); private set
    var rate by mutableFloatStateOf(1f); private set
    private var sentences: List<Sentence> = emptyList()
    private var tts: TextToSpeech? = null
    private var gen = 0       // bumps on every restart so stale callbacks are ignored

    init {
        tts = TextToSpeech(ctx.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.let { t ->
                    val r = t.setLanguage(Locale.getDefault())
                    if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) t.setLanguage(Locale.US)
                    t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(id: String?) { parse(id)?.let { (g, i) -> if (g == gen) index = i } }
                        override fun onDone(id: String?) { parse(id)?.let { (g, i) -> if (g == gen && i == sentences.lastIndex) { playing = false; onFinished() } } }
                        @Deprecated("API 21") override fun onError(id: String?) { playing = false }
                    })
                }
                ready = true
            } else failed = true
        }
    }

    private fun parse(id: String?): Pair<Int, Int>? = id?.split(':')?.takeIf { it.size == 2 }?.let { (it[0].toIntOrNull() ?: return null) to (it[1].toIntOrNull() ?: return null) }

    fun load(list: List<Sentence>) { stop(); sentences = list; index = 0 }

    fun play(from: Int = index) {
        val t = tts ?: return
        if (!ready || sentences.isEmpty()) return
        gen++; t.stop(); t.setSpeechRate(rate)
        index = from.coerceIn(0, sentences.lastIndex)
        for (i in index..sentences.lastIndex) t.speak(sentences[i].text, TextToSpeech.QUEUE_ADD, null, "$gen:$i")
        playing = true
    }

    fun pause() { gen++; tts?.stop(); playing = false }
    fun stop() { pause() }
    fun toggle() = if (playing) pause() else play(index)
    fun next() = play((index + 1).coerceAtMost((sentences.lastIndex).coerceAtLeast(0)))
    fun prev() = play((index - 1).coerceAtLeast(0))
    fun changeRate(r: Float) { rate = r; if (playing) play(index) }
    fun shutdown() { gen++; tts?.stop(); tts?.shutdown(); tts = null }
}
