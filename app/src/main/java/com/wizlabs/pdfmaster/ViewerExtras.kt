package com.wizlabs.pdfmaster

import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.TextSnippet
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.wizlabs.pdfmaster.export.ExportOps
import com.wizlabs.pdfmaster.read.ReadAloud
import com.wizlabs.pdfmaster.read.SentenceSplitter
import kotlinx.coroutines.launch

/** Bottom toolbar of the viewer (handoff 12.5): Fill & Sign, Add text, Annotate, Read aloud, Export. */
@Composable
fun ViewerToolbar(onFill: () -> Unit, onAddText: () -> Unit, onAnnotate: () -> Unit, onRead: () -> Unit, onExport: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        ToolbarButton(Icons.Outlined.EditNote, stringResource(R.string.tb_fill), onFill)
        ToolbarButton(Icons.Outlined.TextFields, stringResource(R.string.tb_add_text), onAddText)
        ToolbarButton(Icons.Outlined.Edit, stringResource(R.string.tb_annotate), onAnnotate)
        ToolbarButton(Icons.AutoMirrored.Outlined.VolumeUp, stringResource(R.string.tb_read), onRead)
        ToolbarButton(Icons.Outlined.FileUpload, stringResource(R.string.tb_export), onExport)
    }
}

@Composable
private fun ToolbarButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    val tick = rememberTick()
    Surface(onClick = { tick(); onClick() }, color = androidx.compose.ui.graphics.Color.Transparent, shape = RoundedCornerShape(14.dp), modifier = Modifier.pressScale(0.92f)) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, Modifier.size(24.dp), tint = WizYellow)
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1, color = WizText)
        }
    }
}

/** Export sheet: PDF, JPG, long image, TXT, Word (text only), Print (handoff 11 / N7 / N8). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportSheet(src: PdfSource, onSharePdf: () -> Unit, onJpg: () -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf<String?>(null) }
    fun run(label: String, block: suspend () -> Unit) {
        if (busy != null) return
        scope.launch { busy = label; try { block() } catch (e: Exception) { toast(ctx, ctx.getString(R.string.export_failed)) } finally { busy = null } }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = WizPanel) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp).navigationBarsPadding().verticalScroll(rememberScrollState())) {
            Text(stringResource(R.string.tb_export), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            if (busy != null) Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(20.dp), color = WizYellow, strokeWidth = 2.dp); Spacer(Modifier.size(10.dp))
                Text(busy!!, color = WizMuted)
            }
            ExportRow(Icons.Outlined.Share, stringResource(R.string.exp_pdf), stringResource(R.string.exp_pdf_hint)) { onDismiss(); onSharePdf() }
            ExportRow(Icons.Outlined.Image, stringResource(R.string.exp_jpg), stringResource(R.string.exp_jpg_hint)) { onDismiss(); onJpg() }
            ExportRow(Icons.Outlined.Image, stringResource(R.string.exp_images), stringResource(R.string.exp_images_hint, ExportOps.MAX_PAGES)) {
                run(ctx.getString(R.string.exp_working)) {
                    val uris = ArrayList<android.net.Uri>()
                    for (i in 0 until minOf(src.pageCount, ExportOps.MAX_PAGES)) ImageExport.shareable(ctx, src, i, 150, 88)?.let { uris += it }
                    onDismiss(); shareImages(ctx, uris, src.ref.title)
                }
            }
            ExportRow(Icons.Outlined.Image, stringResource(R.string.exp_long), stringResource(R.string.exp_long_hint)) {
                run(ctx.getString(R.string.exp_working)) {
                    val r = ExportOps.longImage(ctx, src)
                    if (r == null) toast(ctx, ctx.getString(R.string.export_failed)) else {
                        if (r.second < src.pageCount) toast(ctx, ctx.getString(R.string.exp_long_cut, r.second))
                        onDismiss(); shareImages(ctx, listOf(r.first), src.ref.title)
                    }
                }
            }
            ExportRow(Icons.Outlined.TextSnippet, stringResource(R.string.exp_txt), stringResource(R.string.exp_txt_hint)) {
                run(ctx.getString(R.string.exp_reading)) {
                    val f = ExportOps.writeTxt(ctx, src.ref.title, ExportOps.pageTexts(src) { _, _ -> })
                    if (f == null) toast(ctx, ctx.getString(R.string.exp_no_text)) else { onDismiss(); ExportOps.shareFile(ctx, f, "text/plain", src.ref.title) }
                }
            }
            ExportRow(Icons.AutoMirrored.Outlined.Article, stringResource(R.string.exp_word), stringResource(R.string.exp_word_hint)) {
                run(ctx.getString(R.string.exp_reading)) {
                    val f = ExportOps.writeDocx(ctx, src.ref.title, ExportOps.pageTexts(src) { _, _ -> })
                    if (f == null) toast(ctx, ctx.getString(R.string.exp_no_text)) else { onDismiss(); ExportOps.shareFile(ctx, f, ExportOps.DOCX_MIME, src.ref.title) }
                }
            }
            ExportRow(Icons.Outlined.Print, stringResource(R.string.exp_print), stringResource(R.string.exp_print_hint)) {
                if (src.password != null) toast(ctx, ctx.getString(R.string.exp_print_locked)) else { onDismiss(); ExportOps.print(ctx, src) }
            }
        }
    }
}

@Composable
private fun ExportRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, hint: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick, shape = RoundedCornerShape(16.dp), color = WizPanelHi, border = BorderStroke(1.dp, WizLine),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = WizYellow); Spacer(Modifier.size(14.dp))
            Column(Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleSmall); Text(hint, style = MaterialTheme.typography.bodySmall, color = WizMuted) }
        }
    }
}

/** Read aloud: the page text with the current sentence highlighted, play / pause, speed (handoff N9). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadAloudSheet(src: PdfSource, startPage: Int, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var page by remember { mutableStateOf(startPage) }
    var text by remember { mutableStateOf<String?>(null) }
    val talkBack = remember { (ctx.getSystemService(android.content.Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager)?.isTouchExplorationEnabled == true }
    val reader = remember { ReadAloud(ctx) { /* the page ended */ } }
    DisposableEffect(Unit) { onDispose { reader.shutdown() } }
    val sentences = remember(text) { SentenceSplitter.split(text.orEmpty()) }
    LaunchedEffect(page) {
        text = null
        text = ExportOps.pageText(src, page)
    }
    LaunchedEffect(sentences, reader.ready) {
        reader.load(sentences)
        if (reader.ready && sentences.isNotEmpty() && !talkBack) reader.play(0)   // TalkBack users start it themselves
    }
    // Next page when this one is finished.
    LaunchedEffect(reader.playing, reader.index, sentences) {
        if (!reader.playing && sentences.isNotEmpty() && reader.index == sentences.lastIndex && page < src.pageCount - 1 && !talkBack) {
            kotlinx.coroutines.delay(400); if (!reader.playing) page++
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = WizPanel) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 16.dp).navigationBarsPadding()) {
            Text(stringResource(R.string.tb_read) + " · " + stringResource(R.string.page_of, page + 1, src.pageCount), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(260.dp)) {
                val t = text
                when {
                    reader.failed -> Text(stringResource(R.string.read_unavailable), color = WizMuted)
                    t == null -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = WizYellow)
                    t.isBlank() -> Text(stringResource(R.string.exp_no_text), color = WizMuted)
                    else -> Text(
                        buildAnnotatedString {
                            var last = 0
                            val cur = sentences.getOrNull(reader.index)
                            for (s in sentences) {
                                append(t.substring(last, s.start))
                                if (s === cur) withStyle(SpanStyle(background = WizYellow.copy(alpha = .28f))) { append(t.substring(s.start, s.end)) } else append(t.substring(s.start, s.end))
                                last = s.end
                            }
                            append(t.substring(last))
                        },
                        Modifier.verticalScroll(rememberScrollState()), style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                IconButton({ if (reader.index == 0 && page > 0) page-- else reader.prev() }, Modifier.size(48.dp)) { Icon(Icons.Outlined.SkipPrevious, stringResource(R.string.read_prev)) }
                IconButton({ reader.toggle() }, Modifier.size(56.dp)) { Icon(if (reader.playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, stringResource(if (reader.playing) R.string.read_pause else R.string.read_play), tint = WizYellow, modifier = Modifier.size(36.dp)) }
                IconButton({ if (reader.index >= sentences.lastIndex && page < src.pageCount - 1) page++ else reader.next() }, Modifier.size(48.dp)) { Icon(Icons.Outlined.SkipNext, stringResource(R.string.read_next)) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                listOf(0.75f, 1f, 1.25f, 1.5f).forEach { r -> WizChip("${r}×", reader.rate == r, { reader.changeRate(r) }) }
            }
        }
    }
}
