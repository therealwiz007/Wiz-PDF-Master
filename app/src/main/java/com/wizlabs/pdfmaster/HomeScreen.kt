package com.wizlabs.pdfmaster

import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.combinedClickable
import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.AddToHomeScreen
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TextSnippet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material.icons.outlined.DriveFileMove
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import com.wizlabs.pdfmaster.data.LibraryFilter
import com.wizlabs.pdfmaster.data.LibraryIndex
import com.wizlabs.pdfmaster.data.FolderInfo
import com.wizlabs.pdfmaster.data.SortKey
import com.wizlabs.pdfmaster.engine.Expression
import com.wizlabs.pdfmaster.engine.PaigeBrain
import com.wizlabs.pdfmaster.engine.PaigeEvent
import com.wizlabs.pdfmaster.ui.WizSettings
import com.wizlabs.pdfmaster.ui.mascot.Paige
import com.wizlabs.pdfmaster.ui.mascot.PaigeBus
import com.wizlabs.pdfmaster.ui.mascot.lineText
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val dateFmt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(nav: Nav) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val docs by Library.docs.collectAsState()
    val recents by Library.recents.collectAsState()
    val index by Library.index.collectAsState()
    val libLoaded by Library.loaded.collectAsState()
    // Tell the system the home list is usable (startup vitals); only the first call counts.
    LaunchedEffect(libLoaded) { if (libLoaded) (ctx as? android.app.Activity)?.reportFullyDrawn() }
    var filter by remember { mutableStateOf<LibraryFilter>(LibraryFilter.All) }
    var sort by rememberSaveable { mutableStateOf(SortKey.DATE) }
    var showOpened by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var importing by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var renameDoc by remember { mutableStateOf<Doc?>(null) }
    var deleteDoc by remember { mutableStateOf<Doc?>(null) }
    var exportDoc by remember { mutableStateOf<Doc?>(null) }
    var folderDialog by remember { mutableStateOf<FolderDialog?>(null) }
    var moveDialog by remember { mutableStateOf<Pair<Doc, Boolean>?>(null) }   // doc, copy?
    val listState = rememberLazyListState()
    val intro = rememberIntro()
    // Tell the update card when Home is calm (it shows on Home only, never over a task or the multi-select bar).
    DisposableEffect(Unit) { PdfUi.onHome = true; onDispose { PdfUi.onHome = false; PdfUi.fabVisible = false; PdfUi.hideCard?.invoke() } }
    var defaultCard by remember { mutableStateOf(false) }
    val starter = rememberScanStarter(nav)
    // Batch rename: long-press a scan to start picking several.
    var picked by remember { mutableStateOf(setOf<String>()) }
    var batchRename by remember { mutableStateOf(false) }
    androidx.activity.compose.BackHandler(enabled = picked.isNotEmpty()) { picked = emptySet() }
    LaunchedEffect(Unit) { SmartScanner.warmUp(ctx) }
    // Shortcut, Quick Settings tile or widget asked for something (N10).
    val launchAction = LaunchActions.pending

    // Paige: the posted event (scan saved, export done ...) while fresh, else the settled idle mood.
    val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val idle = remember(docs.isEmpty(), hour) { PaigeBrain.react(PaigeEvent.HomeIdle(docs.isNotEmpty(), hour)) }
    var posted by remember { mutableStateOf(PaigeBus.fresh()) }
    var actionToken by remember { mutableStateOf(0) }
    LaunchedEffect(PaigeBus.token) {
        val m = PaigeBus.fresh()
        if (m != null) { posted = m; actionToken++; kotlinx.coroutines.delay(8000); posted = null }
    }
    val mood = posted ?: idle
    var tapped by remember { mutableStateOf(0) }
    LaunchedEffect(idle) { if (idle.action != com.wizlabs.pdfmaster.engine.Action.NONE) actionToken++ }

    val openPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) openExternal(ctx, nav, uri)
    }
    val openPdfToFill = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) openExternal(ctx, nav, uri, fill = true)
    }
    val openPdfToSign = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) openExternal(ctx, nav, uri, sign = true)
    }
    val saveTo = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val d = exportDoc
        if (uri != null && d != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) { copyDocTo(ctx, d, uri) }
                if (ok) WizMoments.pdfSaved() else com.wizlabs.pdfmaster.ui.WizFeel.current?.play(com.wizlabs.pdfmaster.engine.Slot.ERROR); toast(ctx, if (ok) "Saved to device" else "Couldn't save the file")
            }
        }
        exportDoc = null
    }
    val pickImages = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(50)) { uris ->
        if (uris.isNotEmpty()) scope.launch {
            importing = 0 to uris.size
            importImages(ctx, uris) { done -> importing = done to uris.size }
            importing = null
            if (ScanSession.pages.isNotEmpty()) nav.push(Screen.Review) else toast(ctx, "Couldn't read those images")
        }
    }

    LaunchedEffect(launchAction) {
        when (launchAction) {
            LaunchActions.SCAN -> { LaunchActions.pending = null; starter.scan() }
            LaunchActions.SIGN -> { LaunchActions.pending = null; openPdfToSign.launch(arrayOf("application/pdf")) }
            LaunchActions.OPEN -> { LaunchActions.pending = null; openPdf.launch(arrayOf("application/pdf")) }
        }
    }

    val q = query.trim()
    val shownDocs = remember(docs, index, filter, sort, q) { index.view(docs, filter, sort, q) }
    val shownRecents = remember(recents, q) { if (q.isEmpty()) recents else recents.filter { it.name.contains(q, true) } }
    val showFab by remember { derivedStateOf { listState.firstVisibleItemIndex > 2 } }
    SideEffect { PdfUi.homeBusy = picked.isNotEmpty() || defaultCard || importing != null; PdfUi.fabVisible = showFab && picked.isEmpty() }
    val docIds = remember(docs) { docs.map { it.id } }
    // The chosen folder may have been deleted.
    LaunchedEffect(index.folders) { (filter as? LibraryFilter.InFolder)?.let { f -> if (index.folders.none { it.id == f.folderId }) filter = LibraryFilter.All } }

    Box(Modifier.fillMaxSize().background(WizBg)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 120.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(top = 14.dp, bottom = 6.dp).rise(intro, 0),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.home_title), style = MaterialTheme.typography.displaySmall)
                        // brand motif: a short ruby beam under the wordmark
                        Box(Modifier.padding(top = 4.dp).size(width = 44.dp, height = 3.dp).clip(RoundedCornerShape(2.dp)).background(WizYellow))
                    }
                    IconButton(onClick = { nav.push(Screen.Settings) }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Outlined.Settings, stringResource(R.string.home_settings), tint = WizText)
                    }
                }
            }
            // An unfinished scan from last time (the app was closed or killed before saving).
            ScanSession.pending.value?.let { draft ->
                item(key = "draft") {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp), color = WizPanel, border = BorderStroke(1.dp, WizYellow.copy(alpha = .55f)),
                        modifier = Modifier.fillMaxWidth().animateItem()
                    ) {
                        Row(Modifier.padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                val n = draft.pages.size
                                Text(
                                    if (draft.idCard) (if (n == 1) stringResource(R.string.scan_draft_side) else stringResource(R.string.scan_draft_sides, n))
                                    else (if (n == 1) stringResource(R.string.scan_draft_page) else stringResource(R.string.scan_draft_n_pages, n)),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(stringResource(R.string.not_saved), style = MaterialTheme.typography.bodySmall, color = WizMuted)
                            }
                            TextButton(onClick = { ScanSession.clear(ctx) }) { Text(stringResource(R.string.discard), color = WizMuted) }
                            TextButton(onClick = {
                                if (ScanSession.resume(ctx)) nav.push(Screen.Review) else toast(ctx, "That scan is no longer available")
                            }) { Text(stringResource(R.string.continue_), color = WizYellow, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(10.dp))
                ScanHero(onClick = { starter.scan() }, modifier = Modifier.rise(intro, 1),
                    paige = { m ->
                      if (WizSettings.loaded && WizSettings.showMascot) Paige(mood.expression, m, 72.dp, action = if (tapped > 0 && posted == null) com.wizlabs.pdfmaster.engine.Action.NONE else mood.action, actionToken = actionToken,
                            glasses = mood.glasses, lockProp = mood.lockProp, soundOnChange = true, onTap = { tapped++ })
                    },
                    line = if (WizSettings.showMascot) lineText(mood.line, mood.arg) else null)
                Spacer(Modifier.height(14.dp))
                QuickActionRow(
                    Modifier.rise(intro, 2),
                    onSign = { openPdfToSign.launch(arrayOf("application/pdf")) },
                    onFill = { openPdfToFill.launch(arrayOf("application/pdf")) },
                    onOpen = { openPdf.launch(arrayOf("application/pdf")) },
                    onTools = { nav.push(Screen.Tools) }
                )
            }
            if (docs.size >= 2 && q.isEmpty()) item(key = "recent") {
                Column(Modifier.rise(intro, 3)) {
                    SectionHeader(stringResource(R.string.home_recent))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(docs.sortedByDescending { it.modified }.take(8), key = { it.id }) { d ->
                            RecentCard(d) { nav.push(Screen.Viewer(PdfRef.Local(d.id, d.name))) }
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(18.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().rise(intro, 3),
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.home_search)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Outlined.Close, stringResource(R.string.home_search_clear)) }
                    },
                    shape = RoundedCornerShape(18.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = WizPanel, focusedContainerColor = WizPanel,
                        unfocusedBorderColor = WizLine, focusedBorderColor = WizYellow
                    )
                )
                SectionHeader(stringResource(R.string.library), trailing = {
                    var m by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { m = true }) {
                            Icon(Icons.Outlined.Sort, null, Modifier.size(18.dp), tint = WizMuted); Spacer(Modifier.width(4.dp))
                            Text(stringResource(when (sort) { SortKey.DATE -> R.string.sort_date; SortKey.NAME -> R.string.sort_name; SortKey.SIZE -> R.string.sort_size }), color = WizMuted)
                        }
                        DropdownMenu(m, { m = false }, containerColor = WizPanelHi) {
                            SortKey.entries.forEach { k ->
                                DropdownMenuItem(
                                    text = { Text(stringResource(when (k) { SortKey.DATE -> R.string.sort_date; SortKey.NAME -> R.string.sort_name; SortKey.SIZE -> R.string.sort_size }), color = if (k == sort) WizYellow else WizText) },
                                    onClick = { sort = k; m = false }
                                )
                            }
                        }
                    }
                })
                LazyRow(Modifier.rise(intro, 4), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { WizChip("${stringResource(R.string.chip_all)}  ${docs.size}", !showOpened && filter == LibraryFilter.All, { showOpened = false; filter = LibraryFilter.All }) }
                    item { WizChip("★ ${index.count(LibraryFilter.Favourites, docIds)}", !showOpened && filter == LibraryFilter.Favourites, { showOpened = false; filter = LibraryFilter.Favourites }) }
                    items(index.folders, key = { it.id }) { f ->
                        val sel = !showOpened && (filter as? LibraryFilter.InFolder)?.folderId == f.id
                        FolderChip(f.name, index.count(LibraryFilter.InFolder(f.id), docIds), sel,
                            onClick = { showOpened = false; filter = LibraryFilter.InFolder(f.id) },
                            onLong = { folderDialog = FolderDialog.Rename(f) })
                    }
                    item { WizChip(stringResource(R.string.chip_opened) + "  ${recents.size}", showOpened, { showOpened = true }) }
                    item { WizChip(stringResource(R.string.chip_new_folder), false, { folderDialog = FolderDialog.Create }, icon = Icons.Outlined.CreateNewFolder) }
                }
                Spacer(Modifier.height(6.dp))
            }

            if (!showOpened) {
                // Library still being read (off the main thread): skeleton rows, never a flash of the empty state.
                if (!libLoaded) items(3, key = { "skel$it" }) { SkeletonRow() }
                else if (shownDocs.isEmpty()) item(key = "empty-docs") {
                    val isAll = filter == LibraryFilter.All
                    EmptyState(
                        Modifier.rise(intro, 5),
                        showPaige = isAll && q.isEmpty() && docs.isEmpty() && WizSettings.showMascot,
                        title = when {
                            q.isNotEmpty() -> stringResource(R.string.empty_search, q)
                            filter == LibraryFilter.Favourites -> stringResource(R.string.empty_fav)
                            filter is LibraryFilter.InFolder -> stringResource(R.string.empty_folder)
                            else -> stringResource(R.string.empty_title)
                        },
                        body = when {
                            q.isNotEmpty() -> stringResource(R.string.empty_search_body)
                            filter == LibraryFilter.Favourites -> stringResource(R.string.empty_fav_body)
                            filter is LibraryFilter.InFolder -> stringResource(R.string.empty_folder_body)
                            else -> stringResource(R.string.empty_body)
                        }
                    )
                }
                if (libLoaded) itemsIndexed(shownDocs, key = { _, it -> it.id }) { i, d ->
                    val meta = index.metaOf(d.id)
                    DocRow(
                        d,
                        folderName = index.folders.firstOrNull { it.id == meta.folderId }?.name,
                        favourite = meta.favourite,
                        modifier = Modifier.animateItem().rise(intro, 5 + i),
                        selecting = picked.isNotEmpty(),
                        selected = d.id in picked,
                        onToggle = { picked = if (d.id in picked) picked - d.id else picked + d.id },
                        onOpen = { nav.push(Screen.Viewer(PdfRef.Local(d.id, d.name))) },
                        onStar = { Library.updateIndex { it.toggleFavourite(d.id) } },
                        onShare = { sharePdf(ctx, shareUriFor(ctx, d), d.name) },
                        onRename = { renameDoc = d },
                        onSave = { exportDoc = d; saveTo.launch(safeFileName(d.name) + ".pdf") },
                        onPages = { nav.push(Screen.Pages(PdfRef.Local(d.id, d.name))) },
                        onCompress = { nav.push(Screen.Compress(PdfRef.Local(d.id, d.name))) },
                        onMove = { moveDialog = d to false },
                        onCopy = { moveDialog = d to true },
                        onDelete = { deleteDoc = d }
                    )
                    // Ad slot (plan 3.10): after the 3rd document, only with 3+ documents, never while
                    // the update card shows or a search is on. Renders nothing while ads are off.
                    if (i == AdsSetup.NATIVE_AFTER_ROW - 1 && shownDocs.size >= AdsSetup.NATIVE_MIN_DOCS && !defaultCard && q.isEmpty())
                        com.wizlabs.ads.compose.WizNativeAdCard(AdsSetup.HOME, AdsSetup.palette, Modifier.padding(vertical = 4.dp))
                }
            } else {
                if (shownRecents.isEmpty()) item(key = "empty-recents") {
                    EmptyState(Modifier.rise(intro, 5), showPaige = false,
                        title = if (q.isEmpty()) stringResource(R.string.empty_recents) else stringResource(R.string.empty_search, q),
                        body = stringResource(R.string.empty_recents_body))
                }
                itemsIndexed(shownRecents, key = { _, it -> it.uri }) { i, r ->
                    RecentRow(
                        r,
                        modifier = Modifier.animateItem().rise(intro, 5 + i),
                        onOpen = {
                            val uri = Uri.parse(r.uri)
                            Library.touchRecent(ctx, uri)
                            nav.push(Screen.Viewer(PdfRef.External(uri, r.name.removeSuffix(".pdf"))))
                        },
                        onRemove = { Library.removeRecent(r.uri) }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showFab && picked.isEmpty(),
            enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(20.dp)
                .padding(bottom = if (defaultCard) 64.dp else 0.dp)
        ) {
            ExtendedFloatingActionButton(
                onClick = { starter.scan() },
                modifier = Modifier.pressScale(),
                containerColor = WizYellow, contentColor = WizInk,
                icon = { Icon(Icons.Outlined.DocumentScanner, null) },
                text = { Text(stringResource(R.string.scan), fontWeight = FontWeight.Bold) }
            )
        }

        // Several scans picked: one bar with what can be done to all of them.
        AnimatedVisibility(
            visible = picked.isNotEmpty(),
            enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(color = WizBar, contentColor = WizText, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.navigationBarsPadding().padding(start = 18.dp, end = 8.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.selected_n, picked.size), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = { picked = shownDocs.map { it.id }.toSet() }) { Text(stringResource(R.string.all), color = WizMuted) }
                    TextButton(onClick = { picked = emptySet() }) { Text(stringResource(R.string.cancel), color = WizMuted) }
                    TextButton(onClick = { batchRename = true }) { Text(stringResource(R.string.rename), color = WizYellow, fontWeight = FontWeight.Bold) }
                }
            }
        }

        // The Play update card is a view overlay (com.wizlabs.update); it only shows while Home is calm (PdfUi).
        // One card at a time: this one asks to be the PDF app (once per version) unless the update card showed.
        DefaultAppCard(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp),
            hidden = picked.isNotEmpty() || com.wizlabs.update.WizUpdate.wasShownThisProcess() ||
                WindowInsets.isImeVisible,   // never sits on the search field while typing
            onVisible = { defaultCard = it }
        )
    }
    WhatsNewSheet()
    ScanStarterUi(starter)
    FolderDialogs(folderDialog, { folderDialog = null })
    moveDialog?.let { (d, copy) ->
        MoveDialog(d, copy, index.folders, index.metaOf(d.id).folderId, onDismiss = { moveDialog = null }) { target ->
            if (copy) { if (Library.duplicate(ctx, d, target, ctx.getString(R.string.copy_suffix)) != null) toast(ctx, ctx.getString(R.string.copied)) }
            else { Library.updateIndex { it.move(d.id, target) }; toast(ctx, ctx.getString(R.string.moved)) }
            moveDialog = null
        }
    }
    if (batchRename) BatchRenameDialog(
        docs.filter { it.id in picked },
        others = docs.filter { it.id !in picked }.map { it.name }.toSet(),
        onDismiss = { batchRename = false },
        onApply = { names -> Library.renameAll(names); batchRename = false; picked = emptySet(); toast(ctx, "${names.size} renamed") }
    )

    importing?.let { (done, total) ->
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            title = { Text(stringResource(R.string.x_importing_photos)) },
            text = {
                Column {
                    Text("Finding page edges… $done of $total", color = WizMuted)
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(progress = { if (total == 0) 0f else done / total.toFloat() }, modifier = Modifier.fillMaxWidth(), color = WizYellow)
                }
            },
            containerColor = WizPanel
        )
    }

    renameDoc?.let { d ->
        var name by remember(d.id) { mutableStateOf(d.name) }
        AlertDialog(
            onDismissRequest = { renameDoc = null },
            title = { Text(stringResource(R.string.rename)) },
            text = {
                OutlinedTextField(name, { name = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) Library.rename(d.id, name.trim())
                    renameDoc = null
                }) { Text(stringResource(R.string.save), color = WizYellow) }
            },
            dismissButton = { TextButton(onClick = { renameDoc = null }) { Text(stringResource(R.string.cancel), color = WizMuted) } },
            containerColor = WizPanel
        )
    }

    deleteDoc?.let { d ->
        AlertDialog(
            onDismissRequest = { deleteDoc = null },
            title = { Text("Delete “${d.name}”?") },
            text = { Text(stringResource(R.string.x_this_removes_the_pdf), color = WizMuted) },
            confirmButton = {
                TextButton(onClick = { Library.delete(ctx, d.id); com.wizlabs.pdfmaster.ui.WizFeel.current?.play(com.wizlabs.pdfmaster.engine.Slot.DELETE); deleteDoc = null }) { Text(stringResource(R.string.delete), color = WizBad) }
            },
            dismissButton = { TextButton(onClick = { deleteDoc = null }) { Text(stringResource(R.string.cancel), color = WizMuted) } },
            containerColor = WizPanel
        )
    }
}

@Composable
private fun EmptyState(modifier: Modifier, showPaige: Boolean, title: String, body: String) {
    Column(
        modifier.fillMaxWidth().padding(vertical = 28.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showPaige) Paige(Expression.CURIOUS, size = 120.dp, action = com.wizlabs.pdfmaster.engine.Action.PEEK, actionToken = 1)
        else Box(Modifier.size(width = 128.dp, height = 112.dp).emptyPagesArt())
        Spacer(Modifier.height(14.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = WizMuted, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun DocRow(
    d: Doc,
    folderName: String?,
    favourite: Boolean,
    modifier: Modifier,
    selecting: Boolean,
    selected: Boolean,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
    onStar: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onSave: () -> Unit,
    onPages: () -> Unit,
    onCompress: () -> Unit,
    onMove: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val ctx = LocalContext.current
    val thumb by produceState<Bitmap?>(null, d.id, d.modified) {
        value = withContext(Dispatchers.IO) { Library.thumbnail(ctx, d.id) }
    }
    var menu by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = WizPanel,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) WizYellow else WizLine),
        modifier = modifier.fillMaxWidth().padding(vertical = 5.dp).pressScale(0.98f).clip(RoundedCornerShape(18.dp))
            .combinedClickable(onClick = { if (selecting) onToggle() else onOpen() }, onLongClick = onToggle)
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Thumb(thumb)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(d.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(3.dp))
                Text(
                    (if (d.pages == 1) stringResource(R.string.page_1) else stringResource(R.string.pages_n, d.pages)) + " · " + humanSize(d.sizeBytes),
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"), color = WizMuted
                )
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(dateFmt.format(Date(d.created)), style = MaterialTheme.typography.labelSmall, color = WizMuted)
                    if (d.searchable) {
                        Spacer(Modifier.width(8.dp))
                        Badge(stringResource(R.string.searchable))
                    }
                    if (folderName != null) {
                        Spacer(Modifier.width(8.dp))
                        Badge(folderName, WizMuted)
                    }
                }
            }
            IconButton(onClick = onStar, modifier = Modifier.size(48.dp)) {
                Icon(if (favourite) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                    stringResource(if (favourite) R.string.star_remove else R.string.star_add),
                    tint = if (favourite) WizYellow else WizMuted)
            }
            Box {
                IconButton(onClick = { menu = true }, modifier = Modifier.size(48.dp)) { Icon(Icons.Outlined.MoreVert, stringResource(R.string.more), tint = WizMuted) }
                DropdownMenu(menu, { menu = false }, containerColor = WizPanelHi) {
                    MenuItem(stringResource(R.string.share), Icons.Outlined.Share) { menu = false; onShare() }
                    MenuItem(stringResource(R.string.save_to_device), Icons.Outlined.Save) { menu = false; onSave() }
                    MenuItem(stringResource(R.string.rename), Icons.Outlined.DriveFileRenameOutline) { menu = false; onRename() }
                    MenuItem(stringResource(R.string.select_several), Icons.Outlined.GridView) { menu = false; onToggle() }
                    MenuItem(stringResource(R.string.edit_pages), Icons.Outlined.GridView) { menu = false; onPages() }
                    MenuItem(stringResource(R.string.compress), Icons.Outlined.Compress) { menu = false; onCompress() }
                    MenuItem(stringResource(R.string.move_to_folder), Icons.Outlined.DriveFileMove) { menu = false; onMove() }
                    MenuItem(stringResource(R.string.copy_to_folder), Icons.Outlined.ContentCopy) { menu = false; onCopy() }
                    MenuItem(stringResource(R.string.add_home), Icons.Outlined.AddToHomeScreen) {
                        menu = false
                        if (!HomeShortcuts.pin(ctx, PdfRef.Local(d.id, d.name), thumb)) toast(ctx, "Your home screen app doesn't support shortcuts")
                    }
                    MenuItem(stringResource(R.string.delete), Icons.Outlined.Delete, WizBad) { menu = false; onDelete() }
                }
            }
        }
    }
}

@Composable
private fun RecentRow(r: Recent, modifier: Modifier, onOpen: () -> Unit, onRemove: () -> Unit) {
    val ctx = LocalContext.current
    val thumb by produceState<Bitmap?>(null, r.uri) {
        value = withContext(Dispatchers.IO) { recentThumb(ctx, r.uri) }
    }
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(18.dp),
        color = WizPanel,
        border = BorderStroke(1.dp, WizLine),
        modifier = modifier.fillMaxWidth().padding(vertical = 5.dp).pressScale(0.98f)
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Thumb(thumb, Icons.Outlined.PictureAsPdf)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(r.name, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(3.dp))
                Text(
                    listOfNotNull(if (r.sizeBytes > 0) humanSize(r.sizeBytes) else null, "Opened " + dateFmt.format(Date(r.opened))).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall, color = WizMuted
                )
            }
            IconButton(onClick = onRemove) { Icon(Icons.Outlined.Close, "Remove from recent", tint = WizMuted) }
        }
    }
}

@Composable
private fun Thumb(bmp: Bitmap?, fallback: androidx.compose.ui.graphics.vector.ImageVector = Icons.AutoMirrored.Outlined.InsertDriveFile) {
    Box(
        Modifier.size(width = 54.dp, height = 70.dp).clip(RoundedCornerShape(10.dp)).background(if (bmp != null) Color.White else WizPanelHi),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) Image(bmp.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        else Icon(fallback, null, tint = WizYellow)
    }
}

@Composable
fun Badge(text: String, color: Color = WizYellow) {
    Box(
        Modifier.clip(RoundedCornerShape(6.dp)).background(color.copy(alpha = .14f)).padding(horizontal = 6.dp, vertical = 2.dp)
    ) { Text(text, style = MaterialTheme.typography.labelSmall, color = color) }
}

@Composable
fun MenuItem(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color = WizText, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text, color = tint) },
        leadingIcon = { Icon(icon, null, tint = tint) },
        onClick = onClick
    )
}

/** First-page thumbnail for a PDF from another app, cached on disk. */
private fun recentThumb(ctx: Context, uri: String): Bitmap? = runCatching {
    val f = File(ctx.cacheDir, "rthumbs/${uri.hashCode()}.jpg")
    if (f.exists()) return@runCatching com.wizlabs.pdfmaster.data.Sampling.decode(f, 480)
    ctx.contentResolver.openFileDescriptor(Uri.parse(uri), "r")?.use { pfd ->
        PdfRenderer(pfd).use { r ->
            if (r.pageCount == 0) return@use null
            r.openPage(0).use { p ->
                val w = 220
                val h = (w.toFloat() * p.height / p.width).toInt().coerceAtLeast(1)
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                bmp.eraseColor(android.graphics.Color.WHITE)
                p.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                ScanEngine.saveJpeg(bmp, f, 80)
                bmp
            }
        }
    }
}.getOrNull()

/** Decode, auto-crop and stage gallery images as scan pages. */
suspend fun importImages(ctx: Context, uris: List<Uri>, onProgress: (Int) -> Unit) = withContext(Dispatchers.Default) {
    ScanEngine.ensure()
    val card = withContext(Dispatchers.Main) { ScanSession.idCard.value }
    uris.forEachIndexed { i, uri ->
        // decodeOriented returns null when memory runs out: try once more at half the size.
        val bmp = ScanEngine.decodeOriented(ctx, uri) ?: ScanEngine.decodeOriented(ctx, uri, ScanEngine.MAX_SIDE / 2)
        if (bmp != null) {
            val f = File(ScanSession.dir(ctx), "${System.nanoTime()}.jpg")
            val page = try {
                ScanEngine.saveJpeg(bmp, f)
                // Corners are refined on the photo itself; look and orientation are worked out here too.
                ScanIntake.page(ctx, f, bmp, null, card)
            } catch (_: OutOfMemoryError) {
                ScanPage(original = f, quad = Quad.FULL, filter = Prefs.defaultFilter(ctx), card = card)
            } catch (_: java.io.IOException) {
                f.delete(); null
            } finally {
                bmp.recycle()
            }
            if (page != null) withContext(Dispatchers.Main) { ScanSession.add(ctx, page) }
        }
        withContext(Dispatchers.Main) { onProgress(i + 1) }
    }
}


/** Slim full-width row under the main tiles ("Sign a PDF", "PDF tools"). */
@Composable
fun SlimTile(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tick = rememberTick()
    Surface(
        onClick = { tick(); onClick() },
        shape = RoundedCornerShape(18.dp),
        color = WizPanel,
        border = BorderStroke(1.dp, WizLine),
        modifier = modifier.fillMaxWidth().pressScale()
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(WizYellow.copy(alpha = .14f)),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = WizYellow, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = WizMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = WizMuted)
        }
    }
}

/** Placeholder row while the library loads: same height as a document row, quiet fill, no animation. */
@Composable
private fun SkeletonRow() {
    Surface(
        shape = RoundedCornerShape(18.dp), color = WizPanel, border = BorderStroke(1.dp, WizLine),
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).height(76.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 40.dp, height = 52.dp).clip(RoundedCornerShape(8.dp)).background(WizPanelHi))
            Spacer(Modifier.width(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(width = 150.dp, height = 12.dp).clip(RoundedCornerShape(6.dp)).background(WizPanelHi))
                Box(Modifier.size(width = 90.dp, height = 10.dp).clip(RoundedCornerShape(5.dp)).background(WizPanelHi))
            }
        }
    }
}
