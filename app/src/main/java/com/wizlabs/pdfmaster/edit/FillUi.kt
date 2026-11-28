package com.wizlabs.pdfmaster.edit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wizlabs.pdfmaster.R
import com.wizlabs.pdfmaster.SignatureEngine
import com.wizlabs.pdfmaster.WizBad
import com.wizlabs.pdfmaster.WizInk
import com.wizlabs.pdfmaster.WizLine
import com.wizlabs.pdfmaster.WizMuted
import com.wizlabs.pdfmaster.WizPanel
import com.wizlabs.pdfmaster.WizPanelHi
import com.wizlabs.pdfmaster.WizText
import com.wizlabs.pdfmaster.WizYellow
import com.wizlabs.pdfmaster.pressScale
import com.wizlabs.pdfmaster.rememberTick
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Fill & Sign toolbar (N3): Text, Date, tick, cross, Initials, My details, Signature. */
@Composable
fun FillToolbar(onFill: (FillKind) -> Unit, onSignature: () -> Unit) {
    val items = listOf(
        Triple(FillKind.TEXT, Icons.Outlined.TextFields, R.string.fill_text),
        Triple(FillKind.DATE, Icons.Outlined.CalendarToday, R.string.fill_date),
        Triple(FillKind.TICK, Icons.Outlined.Check, R.string.fill_tick),
        Triple(FillKind.CROSS, Icons.Outlined.Close, R.string.fill_cross),
        Triple(FillKind.INITIALS, Icons.Outlined.Badge, R.string.fill_initials),
        Triple(FillKind.DETAILS, Icons.Outlined.Person, R.string.fill_details),
        Triple(FillKind.SIGNATURE, Icons.Outlined.Draw, R.string.fill_signature)
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items) { (k, icon, label) -> FillChip(icon, stringResource(label)) { if (k == FillKind.SIGNATURE) onSignature() else onFill(k) } }
    }
}

@Composable
private fun FillChip(icon: ImageVector, label: String, onClick: () -> Unit) {
    val tick = rememberTick()
    Surface(
        onClick = { tick(); onClick() }, shape = RoundedCornerShape(50), color = WizPanelHi, contentColor = WizText,
        border = BorderStroke(1.dp, WizLine), modifier = Modifier.pressScale(0.94f)
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(18.dp), tint = WizYellow); Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

private val COLORS = intArrayOf(SignatureEngine.BLACK, SignatureEngine.BLUE, SignatureEngine.RED, 0xFF15803D.toInt())

/** Add or edit a text box: text, size, bold, colour (N4). */
@Composable
fun TextFillDialog(initial: FillMeta?, initialInk: Int, onDismiss: () -> Unit, onOk: (FillMeta, Int) -> Unit) {
    var text by remember { mutableStateOf(initial?.text ?: "") }
    var size by remember { mutableStateOf(initial?.sizePt ?: 14f) }
    var bold by remember { mutableStateOf(initial?.bold ?: false) }
    var ink by remember { mutableStateOf(initialInk) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.fill_text_title)) },
        text = {
            Column {
                OutlinedTextField(text, { text = it.take(500) }, label = { Text(stringResource(R.string.fill_text_label)) }, modifier = Modifier.fillMaxWidth(), minLines = 1, maxLines = 4)
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.fill_size, size.toInt()), style = MaterialTheme.typography.labelLarge, color = WizMuted)
                Slider(size, { size = FillText.clampSize(it) }, valueRange = FillText.MIN_PT..FillText.MAX_PT,
                    colors = SliderDefaults.colors(thumbColor = WizYellow, activeTrackColor = WizYellow, inactiveTrackColor = WizPanelHi))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.fill_bold), Modifier.weight(1f))
                    Switch(bold, { bold = it }, colors = SwitchDefaults.colors(checkedTrackColor = WizYellow, checkedThumbColor = WizInk))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    COLORS.forEach { c ->
                        Box(Modifier.size(44.dp).clip(CircleShape).background(Color(c)).clickable { ink = c }.padding(if (ink == c) 0.dp else 0.dp)) {
                            if (ink == c) Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.align(Alignment.Center))
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton({ if (text.isNotBlank()) onOk(FillMeta(FillKind.TEXT, text.trim(), size, bold), ink) }, enabled = text.isNotBlank()) { Text(stringResource(R.string.fill_place), color = WizYellow) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel), color = WizMuted) } },
        containerColor = WizPanel
    )
}

/** Date picker for a placed date ("today, tap to change"). Calls [onPick] with the formatted text. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateFillDialog(onDismiss: () -> Unit, onPick: (String) -> Unit) {
    val st = rememberDatePickerState()
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton({ st.selectedDateMillis?.let { onPick(formatDate(it, utc = true)) } ?: onDismiss() }) { Text(stringResource(R.string.fill_place), color = WizYellow) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel), color = WizMuted) } }
    ) { DatePicker(st) }
}

fun todayText(): String = formatDate(System.currentTimeMillis(), utc = false)

fun formatDate(ms: Long, utc: Boolean): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).apply { if (utc) timeZone = TimeZone.getTimeZone("UTC") }.format(Date(ms))

/** "My details": one tap inserts a saved detail as text; edit them with the pencil. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsSheet(onDismiss: () -> Unit, onInsert: (String) -> Unit) {
    val ctx = LocalContext.current
    var editing by remember { mutableStateOf(false) }
    var rev by remember { mutableStateOf(0) }
    val labels = listOf(R.string.detail_name, R.string.detail_phone, R.string.detail_email, R.string.detail_address).map { stringResource(it) }
    val values = remember(rev) { FillProfile.KEYS.map { FillProfile.get(ctx, it) } }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = WizPanel) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.fill_details), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TextButton({ editing = !editing }) { Text(stringResource(if (editing) R.string.done else R.string.fill_edit), color = WizYellow) }
            }
            Text(stringResource(R.string.details_private), style = MaterialTheme.typography.bodySmall, color = WizMuted)
            Spacer(Modifier.height(10.dp))
            labels.forEachIndexed { i, label ->
                if (editing) {
                    var v by remember(rev) { mutableStateOf(values[i]) }
                    OutlinedTextField(v, { v = it.take(200); FillProfile.set(ctx, FillProfile.KEYS[i], it) }, label = { Text(label) }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), singleLine = i != 3)
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp), color = WizPanelHi, border = BorderStroke(1.dp, WizLine),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(enabled = values[i].isNotBlank()) { onInsert(values[i]) }
                    ) {
                        Column(Modifier.padding(14.dp).fillMaxWidth()) {
                            Text(label, style = MaterialTheme.typography.labelMedium, color = WizMuted)
                            Text(values[i].ifBlank { "—" }, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}
