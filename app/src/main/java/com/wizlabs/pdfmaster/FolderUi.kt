package com.wizlabs.pdfmaster

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wizlabs.pdfmaster.data.FolderInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface FolderDialog {
    data object Create : FolderDialog
    data class Rename(val folder: FolderInfo) : FolderDialog
}

/** Create / rename / delete folder dialogs (handoff 12.7). */
@Composable
fun FolderDialogs(d: FolderDialog?, onDismiss: () -> Unit) {
    when (d) {
        null -> Unit
        FolderDialog.Create -> NameDialog(stringResource(R.string.folder_new_title), "", stringResource(R.string.create), onDismiss) { n ->
            Library.updateIndex { it.createFolder(Library.newId(), n) }; onDismiss()
        }
        is FolderDialog.Rename -> {
            var confirmDelete by remember(d.folder.id) { mutableStateOf(false) }
            if (confirmDelete) AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.folder_delete_title, d.folder.name)) },
                text = { Text(stringResource(R.string.folder_delete_body), color = WizMuted) },
                confirmButton = { TextButton({ Library.updateIndex { it.deleteFolder(d.folder.id) }; onDismiss() }) { Text(stringResource(R.string.delete), color = WizBad) } },
                dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel), color = WizMuted) } },
                containerColor = WizPanel
            ) else NameDialog(stringResource(R.string.folder_rename_title), d.folder.name, stringResource(R.string.save), onDismiss,
                extra = { TextButton({ confirmDelete = true }) { Text(stringResource(R.string.folder_delete), color = WizBad) } }) { n ->
                Library.updateIndex { it.renameFolder(d.folder.id, n) }; onDismiss()
            }
        }
    }
}

@Composable
private fun NameDialog(title: String, initial: String, ok: String, onDismiss: () -> Unit, extra: @Composable () -> Unit = {}, onOk: (String) -> Unit) {
    var name by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(name, { name = it.take(40) }, singleLine = true, label = { Text(stringResource(R.string.folder_name)) }, modifier = Modifier.fillMaxWidth())
                extra()
            }
        },
        confirmButton = { TextButton({ if (name.isNotBlank()) onOk(name) }, enabled = name.isNotBlank()) { Text(ok, color = WizYellow) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel), color = WizMuted) } },
        containerColor = WizPanel
    )
}

/** Move or copy a document into a folder (or back to "All"). */
@Composable
fun MoveDialog(d: Doc, copy: Boolean, folders: List<FolderInfo>, current: String?, onDismiss: () -> Unit, onPick: (String?) -> Unit) {
    var sel by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (copy) R.string.copy_to_folder else R.string.move_to_folder)) },
        text = {
            Column {
                Text(stringResource(R.string.pick_folder), color = WizMuted, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                val rows = listOf<Pair<String?, String>>(null to stringResource(R.string.no_folder_all)) + folders.map { it.id to it.name }
                rows.forEach { (id, name) ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { sel = id }.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = sel == id, onClick = { sel = id })
                        Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        },
        confirmButton = { TextButton({ onPick(sel) }) { Text(stringResource(if (copy) R.string.copy else R.string.move), color = WizYellow) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel), color = WizMuted) } },
        containerColor = WizPanel
    )
}

/** Folder pill: name and count; long-press renames or deletes. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun FolderChip(name: String, count: Int, selected: Boolean, onClick: () -> Unit, onLong: () -> Unit) {
    val tick = rememberTick()
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) WizYellow else WizPanelHi,
        contentColor = if (selected) WizInk else WizText,
        border = if (selected) null else BorderStroke(1.dp, WizLine),
        modifier = Modifier.pressScale(0.94f).clip(RoundedCornerShape(50)).combinedClickable(onClick = { tick(); onClick() }, onLongClick = { tick(); onLong() })
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Folder, null, Modifier.size(16.dp)); Spacer(Modifier.width(6.dp))
            Text("$name  $count", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Sign PDF · Fill form · Open PDF · Tools: four equal tiles (handoff 12.2). */
@Composable
fun QuickActionRow(modifier: Modifier, onSign: () -> Unit, onFill: () -> Unit, onOpen: () -> Unit, onTools: () -> Unit) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        QuickAction(Icons.Outlined.Draw, stringResource(R.string.qa_sign), onSign, Modifier.weight(1f))
        QuickAction(Icons.Outlined.EditNote, stringResource(R.string.qa_fill), onFill, Modifier.weight(1f))
        QuickAction(Icons.Outlined.FileOpen, stringResource(R.string.qa_open), onOpen, Modifier.weight(1f))
        QuickAction(Icons.Outlined.Build, stringResource(R.string.qa_tools), onTools, Modifier.weight(1f))
    }
}

@Composable
private fun QuickAction(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier) {
    val tick = rememberTick()
    Surface(
        onClick = { tick(); onClick() },
        shape = RoundedCornerShape(18.dp), color = WizPanel, border = BorderStroke(1.dp, WizLine),
        modifier = modifier.pressScale(0.96f)
    ) {
        Column(Modifier.padding(vertical = 12.dp, horizontal = 4.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(WizYellow.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = WizYellow, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

/** Small card for the "Recent" carousel. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun RecentCard(d: Doc, onOpen: () -> Unit) {
    val ctx = LocalContext.current
    val thumb by produceState<Bitmap?>(null, d.id, d.modified) { value = withContext(Dispatchers.IO) { Library.thumbnail(ctx, d.id) } }
    Surface(
        onClick = onOpen, shape = RoundedCornerShape(18.dp), color = WizPanel, border = BorderStroke(1.dp, WizLine),
        modifier = Modifier.width(112.dp).pressScale(0.96f)
    ) {
        Column(Modifier.padding(8.dp)) {
            Box(Modifier.fillMaxWidth().height(116.dp).clip(RoundedCornerShape(12.dp)).background(if (thumb != null) Color.White else WizPanelHi), contentAlignment = Alignment.Center) {
                thumb?.let { Image(it.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(116.dp)) }
            }
            Spacer(Modifier.height(6.dp))
            Text(d.name, style = MaterialTheme.typography.labelMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}
