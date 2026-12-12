package com.wizlabs.pdfmaster.ui.mascot

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wizlabs.pdfmaster.engine.Action
import com.wizlabs.pdfmaster.engine.Expression
import com.wizlabs.pdfmaster.engine.PaigeBrain
import com.wizlabs.pdfmaster.rememberMotionOn
import com.wizlabs.pdfmaster.ui.theme.Ruby
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import com.wizlabs.pdfmaster.MotionIdle

/** Pure rule for the idle settle: Paige's loop rests this long after the last touch / event (PLAN §6: 20-30 s). */
object PaigeIdle {
    const val SETTLE_NS = 20_000_000_000L
    fun settled(sinceWakeNs: Long): Boolean = sinceWakeNs >= SETTLE_NS
}

/**
 * Paige, the PDF Master mascot. Decorative (no semantics). Alive while visible: a ~12 fps loop that rests after 20 s untouched
 * (blink, breathe, glances, idle beats) that reads its clock ONLY in the draw phase. It is a
 * still frame under reduce-motion / Battery Saver / when the window is not focused.
 * [action] plays once each time [actionToken] changes (a counter owned by the caller).
 */
@Composable
fun Paige(
    expression: Expression,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    action: Action = Action.NONE,
    actionToken: Int = 0,
    glasses: Boolean = false,
    lockProp: Boolean = false,
    /** Home only: a real change of emotion also plays its sound + haptic (PLAN §8). */
    soundOnChange: Boolean = false,
    onTap: (() -> Unit)? = null
) {
    val art = remember { PaigeArt() }
    val pose = remember { PaigePose() }
    val clock = remember { mutableLongStateOf(0L) }
    var taps by remember { mutableIntStateOf(0) }
    val motionOn = rememberMotionOn()
    val focused = LocalWindowInfo.current.isWindowFocused
    val running = motionOn && focused
    val feel = com.wizlabs.pdfmaster.ui.rememberWizFeel()
    var firstLook by remember { mutableStateOf(true) }
    LaunchedEffect(expression) {
        if (firstLook) firstLook = false else if (soundOnChange && running) feel.emotion(expression)
    }
    val expr by rememberUpdatedState(expression)
    val gl by rememberUpdatedState(glasses)
    val lk by rememberUpdatedState(lockProp)

    // Any touch anywhere (MotionIdle), a tap on Paige or a new event wakes the loop; it rests 20 s later.
    val touches = MotionIdle.touches
    var wake by remember { mutableIntStateOf(0) }
    LaunchedEffect(actionToken) { if (actionToken > 0 && running) pose.trigger(action) }
    LaunchedEffect(running, expression, glasses, lockProp, touches, wake, actionToken) {
        if (!running) {                       // still frame of the current emotion
            pose.snap(expression, glasses, lockProp); clock.longValue = SystemClock.uptimeMillis()
        } else {
            val began = System.nanoTime()
            while (isActive && !PaigeIdle.settled(System.nanoTime() - began)) {   // ~12 fps; sleepy is slower (it is calm)
                clock.longValue = SystemClock.uptimeMillis()
                delay(if (expr == Expression.SLEEPY) 125L else 80L)
            }
            if (isActive) { pose.snap(expression, glasses, lockProp); clock.longValue = SystemClock.uptimeMillis() }   // rest on a clean frame
        }
    }
    val click = if (onTap != null) Modifier.clickable(
        interactionSource = remember { MutableInteractionSource() }, indication = null
    ) {
        feel.mascotTap()
        pose.trigger(PaigeBrain.tapReaction(taps++)); clock.longValue = SystemClock.uptimeMillis(); wake++
        onTap()
    } else Modifier
    val dark = Ruby.dark
    Canvas(modifier.size(size).semantics { contentDescription = "" }.then(click)) {
        val now = clock.longValue                       // the only clock read: draw phase
        if (running) pose.update(now, expr, gl, lk)
        with(art) { draw(pose, dark) }
    }
}
