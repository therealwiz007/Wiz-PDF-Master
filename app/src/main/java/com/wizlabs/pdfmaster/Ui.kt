package com.wizlabs.pdfmaster

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import com.wizlabs.pdfmaster.ui.theme.Ruby
import com.wizlabs.pdfmaster.ui.theme.ThemePref
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---- Ruby Ink palette (light + dark; see ui/theme/RubyTokens.kt) ------------------------------
// The old Wiz* names stay so every screen keeps compiling; they now read the Ruby tokens.
val WizBg: Color get() = Ruby.bg
val WizBar: Color get() = Ruby.bar
val WizPanel: Color get() = Ruby.surface
val WizPanelHi: Color get() = Ruby.surfaceHi
val WizLine: Color get() = Ruby.line
/** The single action colour (ruby). */
val WizYellow: Color get() = Ruby.primary
val WizYellowDeep: Color get() = Ruby.primaryDeep
/** Colour of content drawn ON the action colour. */
val WizInk: Color get() = Ruby.onPrimary
val WizText: Color get() = Ruby.ink
val WizMuted: Color get() = Ruby.muted
val WizGood: Color get() = Ruby.good
val WizBad: Color get() = Ruby.bad
val WizGlass: Color get() = Ruby.glass

private fun rubyScheme() = (if (Ruby.dark) darkColorScheme() else lightColorScheme()).copy(
    primary = Ruby.primary, onPrimary = Ruby.onPrimary,
    primaryContainer = Ruby.primaryDeep, onPrimaryContainer = Ruby.onPrimary,
    secondary = Ruby.primary, onSecondary = Ruby.onPrimary,
    background = Ruby.bg, onBackground = Ruby.ink,
    surface = Ruby.surface, onSurface = Ruby.ink,
    surfaceVariant = Ruby.surfaceHi, onSurfaceVariant = Ruby.muted,
    surfaceContainer = Ruby.surface, surfaceContainerHigh = Ruby.surfaceHi, surfaceContainerHighest = Ruby.surfaceHi,
    surfaceContainerLow = Ruby.bg, outline = Ruby.line, error = Ruby.bad
)

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private val Outfit = FontFamily(
    Font(R.font.outfit, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.outfit, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

/** Scale from handoff section 11: Display 30/36, H1 22/28, H2 17/22, Body 15/22, Label 13/18, Caption 12/16. */
private val WizType = Typography(
    displaySmall = TextStyle(fontFamily = Outfit, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontFamily = Outfit, fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = Outfit, fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Outfit, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = Outfit, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, lineHeight = 16.sp),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, lineHeight = 16.sp)
)

/** 12 / 18 / 26 dp shapes (section 11). */
private val WizShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WizTheme(content: @Composable () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val sys = androidx.compose.foundation.isSystemInDarkTheme()
    val dark = when (ThemePref.get(ctx)) { ThemePref.LIGHT -> false; ThemePref.DARK -> true; else -> sys }
    Ruby.dark = dark
    ThemePref.darkNow = dark
    MaterialTheme(colorScheme = rubyScheme(), typography = WizType, shapes = WizShapes, content = content)
}

@Composable
fun rememberTick(): () -> Unit {
    val haptic = LocalHapticFeedback.current
    return { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
}

/** Round translucent icon button for use over camera / images. */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    enabled: Boolean = true,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp
) {
    val tick = rememberTick()
    val bg by animateColorAsState(if (active) WizYellow else WizGlass, tween(180), label = "bg")
    val fg by animateColorAsState(
        when { !enabled -> Color.White.copy(alpha = .35f); active -> WizInk; else -> Color.White },
        tween(180), label = "fg"
    )
    Surface(
        onClick = { tick(); onClick() },
        enabled = enabled,
        shape = CircleShape,
        modifier = modifier.size(size).pressScale(0.9f),
        color = bg,
        contentColor = fg,
        border = if (active) null else BorderStroke(1.dp, Color.White.copy(alpha = .10f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(iconSize))
        }
    }
}

/** Selectable pill used for filters and toggles. */
@Composable
fun WizChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val tick = rememberTick()
    val bg by animateColorAsState(if (selected) WizYellow else WizPanelHi, tween(160), label = "chip")
    Surface(
        onClick = { tick(); onClick() },
        shape = RoundedCornerShape(50),
        color = bg,
        contentColor = if (selected) WizInk else WizText,
        border = if (selected) null else BorderStroke(1.dp, WizLine),
        modifier = modifier.pressScale(0.94f)
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp).animateContentSize(spring(dampingRatio = .7f, stiffness = 700f)), verticalAlignment = Alignment.CenterVertically) {
            AnimatedVisibility(
                visible = selected && icon == null,
                enter = scaleIn(spring(dampingRatio = .4f, stiffness = 600f), initialScale = .2f) + fadeIn(),
                exit = scaleOut(tween(120)) + fadeOut(tween(120))
            ) {
                Row {
                    Icon(Icons.Rounded.Check, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                }
            }
            if (icon != null) {
                Icon(icon, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

/** Big tile on the home screen ("Scan", "Open PDF" ...). */
@Composable
fun ActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false
) {
    val tick = rememberTick()
    Surface(
        onClick = { tick(); onClick() },
        shape = RoundedCornerShape(22.dp),
        color = if (primary) WizYellow else WizPanel,
        contentColor = if (primary) WizInk else WizText,
        border = if (primary) null else BorderStroke(1.dp, WizLine),
        modifier = modifier.pressScale()
    ) {
        Column(Modifier.padding(16.dp)) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (primary) WizInk.copy(alpha = .10f) else WizYellow.copy(alpha = .14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = if (primary) WizInk else WizYellow, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (primary) WizInk.copy(alpha = .7f) else WizMuted,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier, trailing: @Composable () -> Unit = {}) {
    Row(
        modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text.uppercase(), style = MaterialTheme.typography.labelMedium, color = WizMuted)
        trailing()
    }
}
