package com.wizlabs.pdfmaster.ui.mascot

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.wizlabs.pdfmaster.R
import com.wizlabs.pdfmaster.engine.Line
import com.wizlabs.pdfmaster.engine.Mood
import com.wizlabs.pdfmaster.engine.PaigeBrain
import com.wizlabs.pdfmaster.engine.PaigeEvent

/**
 * Screens post what happened ("scan saved", "export done"); Home's Paige shows it for a few seconds.
 * Paige never lives on the camera, viewer or sign canvas, so events from there wait until Home.
 */
object PaigeBus {
    var mood by mutableStateOf<Mood?>(null); private set
    var token by mutableIntStateOf(0); private set
    private var postedAt = 0L

    fun post(e: PaigeEvent) { mood = PaigeBrain.react(e); token++; postedAt = System.currentTimeMillis() }

    /** The posted mood while it is fresh (8 s), else null. */
    fun fresh(): Mood? = mood?.takeIf { System.currentTimeMillis() - postedAt < 8000 }
    fun clear() { mood = null }
}

@Composable
fun lineText(line: Line, arg: String?): String? = when (line) {
    Line.NONE -> null
    Line.SCAN_FIRST -> stringResource(R.string.paige_scan_first)
    Line.SAVED -> stringResource(R.string.paige_saved, arg ?: "")
    Line.READING -> stringResource(R.string.paige_reading)
    Line.SHRINKING -> stringResource(R.string.paige_shrinking)
    Line.EXPORT_READY -> stringResource(R.string.paige_export_ready)
    Line.COULDNT_OPEN -> stringResource(R.string.paige_couldnt_open)
    Line.NEEDS_PASSWORD -> stringResource(R.string.paige_needs_password)
}
