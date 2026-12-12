package com.wizlabs.pdfmaster

import com.wizlabs.pdfmaster.ui.theme.ThemePref
import com.wizlabs.pdfmaster.data.WizLinks
import com.wizlabs.pdfmaster.ui.WizSettings
import com.wizlabs.pdfmaster.ui.WizFeel
import kotlinx.coroutines.launch
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import android.webkit.WebView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun SettingsScreen(nav: Nav) {
    val ctx = LocalContext.current
    var filter by remember { mutableStateOf(Prefs.defaultFilter(ctx)) }
    var auto by remember { mutableStateOf(Prefs.autoCapture(ctx)) }
    var rotate by remember { mutableStateOf(Prefs.autoRotate(ctx)) }
    var ocr by remember { mutableStateOf(Prefs.ocrDefault(ctx)) }
    var page by remember { mutableStateOf(Prefs.pageSize(ctx)) }
    var night by remember { mutableStateOf(Prefs.nightReading(ctx)) }
    var privacy by remember { mutableStateOf(false) }
    val smartPossible = remember { PlayModules.playServices(ctx) }
    var scanner by remember { mutableStateOf(SmartScanner.kind(ctx, idCard = false)) }
    var cleanup by remember { mutableStateOf(Prefs.scannerCleanup(ctx)) }
    var langs by remember { mutableStateOf(Prefs.ocrLangs(ctx)) }
    val docs by Library.docs.collectAsState()
    val intro = rememberIntro()
    val version = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "" }

    Column(Modifier.fillMaxSize().background(WizBg)) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 6.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { nav.pop() }) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") }
            Text(stringResource(R.string.home_settings), style = MaterialTheme.typography.titleLarge)
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).navigationBarsPadding()) {
            SectionHeader(stringResource(R.string.set_appearance))
            Card(Modifier.rise(intro, 1)) {
                var theme by remember { mutableStateOf(ThemePref.get(ctx)) }
                Text(stringResource(R.string.set_theme), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ThemePref.SYSTEM to R.string.theme_system, ThemePref.LIGHT to R.string.theme_light, ThemePref.DARK to R.string.theme_dark).forEach { (k, label) ->
                        WizChip(stringResource(label), theme == k, { theme = k; ThemePref.set(ctx, k) })
                    }
                }
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    Spacer(Modifier.height(12.dp))
                    Surface(onClick = { runCatching { ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_APP_LOCALE_SETTINGS, android.net.Uri.parse("package:" + ctx.packageName))) } },
                        color = WizPanelHi, contentColor = WizText, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().pressScale(0.98f)) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.set_language), style = MaterialTheme.typography.titleSmall)
                                Text(stringResource(R.string.set_language_hint), style = MaterialTheme.typography.bodySmall, color = WizMuted)
                            }
                            Icon(Icons.Outlined.ChevronRight, null, tint = WizMuted)
                        }
                    }
                }
            }
            SectionHeader(stringResource(R.string.sound_touch))
            Card(Modifier.rise(intro, 1)) {
                val feel = com.wizlabs.pdfmaster.ui.rememberWizFeel()
                ToggleRow(stringResource(R.string.sounds), stringResource(R.string.sounds_sub), WizSettings.sounds) {
                    WizSettings.setSounds(ctx, it); feel.toggle(it)
                }
                Spacer(Modifier.height(14.dp))
                ToggleRow(stringResource(R.string.vibration), stringResource(R.string.vibration_sub), WizSettings.vibration) {
                    WizSettings.setVibration(ctx, it); feel.toggle(it)
                }
                Spacer(Modifier.height(14.dp))
                ToggleRow(stringResource(R.string.show_mascot), stringResource(R.string.show_mascot_sub), WizSettings.showMascot) {
                    WizSettings.setShowMascot(ctx, it); feel.toggle(it)
                }
            }
            SectionHeader("Scanner")
            Card(Modifier.rise(intro, 1)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScannerKind.entries.forEach { k ->
                        WizChip(k.label, scanner == k, {
                            if (k == ScannerKind.SMART && !smartPossible) toast(ctx, "This phone has no Google Play services, so the Smart scanner can't run here")
                            else { scanner = k; Prefs.setScanner(ctx, k); if (k == ScannerKind.SMART) SmartScanner.warmUp(ctx) }
                        })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (scanner == ScannerKind.SMART) "Google's scanner (part of Google Play services on this phone) takes the photos; the pages then come back here for looks, text and saving. If it can't start, the Wiz scanner opens instead. ID cards always use the Wiz scanner."
                    else "The app's own camera: live page outline, auto capture, batch and ID card modes.",
                    style = MaterialTheme.typography.bodySmall, color = WizMuted
                )
                if (scanner == ScannerKind.SMART) {
                    Spacer(Modifier.height(14.dp))
                    ToggleRow("Extra clean-up", "Adds tools that remove stains, creases and fingers", cleanup) { cleanup = it; Prefs.setScannerCleanup(ctx, it); SmartScanner.warmUp(ctx) }
                }
            }
            SectionHeader("Scanning")
            Card(Modifier.rise(intro, 1)) {
                Text(stringResource(R.string.x_default_look), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScanFilter.entries.forEach { f -> WizChip(f.label, filter == f, { filter = f; Prefs.setDefaultFilter(ctx, f) }) }
                }
                Spacer(Modifier.height(14.dp))
                ToggleRow("Auto capture", "Takes the photo by itself when the page is steady", auto) { auto = it; Prefs.setAutoCapture(ctx, it) }
                Spacer(Modifier.height(14.dp))
                ToggleRow("Auto-rotate pages", "Turns pages the right way up and straightens tilted text", rotate) { rotate = it; Prefs.setAutoRotate(ctx, it) }
            }
            SectionHeader("Saving")
            Card(Modifier.rise(intro, 2)) {
                ToggleRow("Make text searchable", "Run OCR on every new scan so you can search and copy text", ocr) { ocr = it; Prefs.setOcrDefault(ctx, it) }
                Spacer(Modifier.height(14.dp))
                Text(stringResource(R.string.x_page_size), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PageSize.entries.forEach { p -> WizChip(p.label, page == p, { page = p; Prefs.setPageSize(ctx, p) }) }
                }
            }
            SectionHeader("OCR languages")
            Card(Modifier.rise(intro, 3)) {
                OcrLanguagePicker(langs) { langs = it; Prefs.setOcrLangs(ctx, it); Prefs.setOcrLangsAsked(ctx) }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Each page is read in English and in the scripts ticked here; the clearest reading is kept. More scripts make saving a little slower.",
                    style = MaterialTheme.typography.bodySmall, color = WizMuted
                )
            }
            SectionHeader("Reading")
            Card(Modifier.rise(intro, 3)) {
                ToggleRow("Night reading", "Dark pages with light text, easier on the eyes at night", night) { night = it; Prefs.setNightReading(ctx, it) }
            }
            SectionHeader("Privacy")
            Card(Modifier.rise(intro, 4)) {
                Text(stringResource(R.string.x_your_documents_stay_on), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Scanning, text recognition and PDF creation all run on your device; nothing you scan, sign or open is uploaded. " +
                        "The Smart scanner, extra OCR languages and QR reading are on-device components of Google Play services. " +
                        "No account needed. ${docs.size} document${if (docs.size == 1) "" else "s"} stored privately in the app.",
                    style = MaterialTheme.typography.bodySmall, color = WizMuted
                )
                Spacer(Modifier.height(10.dp))
                Surface(onClick = { privacy = true }, color = WizPanelHi, contentColor = WizText, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().pressScale(0.98f)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.x_privacy_policy), modifier = Modifier.weight(1f))
                        Icon(Icons.Outlined.ChevronRight, null, tint = WizMuted)
                    }
                }
            }
            SectionHeader(stringResource(R.string.set_sharing))
            Card(Modifier.rise(intro, 5)) {
                val feel = com.wizlabs.pdfmaster.ui.rememberWizFeel()
                ToggleRow(stringResource(R.string.share_link_title), stringResource(R.string.share_link_sub), WizSettings.shareLink) {
                    WizSettings.setShareLink(ctx, it); feel.toggle(it)
                }
            }
            SectionHeader(stringResource(R.string.set_support))
            Card(Modifier.rise(intro, 5)) {
                LinkRow(stringResource(R.string.rate_app), stringResource(R.string.rate_app_sub)) { openPlayPage(ctx, WizLinks.PACKAGE) }
                Spacer(Modifier.height(10.dp))
                LinkRow(stringResource(R.string.send_feedback), stringResource(R.string.send_feedback_sub)) { sendFeedback(ctx) }
            }
            SectionHeader(stringResource(R.string.set_backup))
            Card(Modifier.rise(intro, 5)) {
                val scope = androidx.compose.runtime.rememberCoroutineScope()
                var busyMsg by remember { mutableStateOf<String?>(null) }
                val makeBackup = androidx.activity.compose.rememberLauncherForActivityResult(
                    androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/zip")
                ) { uri ->
                    if (uri != null) scope.launch {
                        busyMsg = ctx.getString(R.string.backup_working)
                        val n = runCatching { ctx.contentResolver.openOutputStream(uri, "w")!!.use { BackupManager.backup(ctx, it) } }
                        busyMsg = null
                        if (n.isSuccess) { WizFeel.current?.play(com.wizlabs.pdfmaster.engine.Slot.PDF_SAVED); toast(ctx, ctx.getString(R.string.backup_done, n.getOrDefault(0))) }
                        else { WizFeel.current?.play(com.wizlabs.pdfmaster.engine.Slot.ERROR); toast(ctx, ctx.getString(R.string.backup_failed)) }
                    }
                }
                val restore = androidx.activity.compose.rememberLauncherForActivityResult(
                    androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) scope.launch {
                        busyMsg = ctx.getString(R.string.restore_working)
                        val r = runCatching { ctx.contentResolver.openInputStream(uri)!!.use { BackupManager.restore(ctx, it) } }
                        busyMsg = null
                        val v = r.getOrNull()
                        if (v != null) { WizFeel.current?.play(com.wizlabs.pdfmaster.engine.Slot.PDF_SAVED); toast(ctx, ctx.getString(R.string.restore_done, v.added, v.replaced, v.skipped)) }
                        else { WizFeel.current?.play(com.wizlabs.pdfmaster.engine.Slot.ERROR); toast(ctx, if (r.exceptionOrNull() is com.wizlabs.pdfmaster.data.BadBackup) ctx.getString(R.string.restore_not_backup) else ctx.getString(R.string.restore_failed)) }
                    }
                }
                Text(stringResource(R.string.backup_note), style = MaterialTheme.typography.bodySmall, color = WizMuted)
                Spacer(Modifier.height(10.dp))
                LinkRow(stringResource(R.string.backup_make), stringResource(R.string.backup_make_sub)) {
                    if (busyMsg == null) makeBackup.launch("Wiz-PDF-Master-backup-" + java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date()) + ".zip")
                }
                Spacer(Modifier.height(10.dp))
                LinkRow(stringResource(R.string.backup_restore), stringResource(R.string.backup_restore_sub)) {
                    if (busyMsg == null) restore.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream"))
                }
                busyMsg?.let { Spacer(Modifier.height(8.dp)); Text(it, style = MaterialTheme.typography.bodySmall, color = WizYellow) }
            }
            SectionHeader(stringResource(R.string.more_wiz_apps))
            Card(Modifier.rise(intro, 5)) {
                Text(stringResource(R.string.more_wiz_sub), style = MaterialTheme.typography.bodySmall, color = WizMuted)
                FAMILY_ROWS.forEach { (pkg, name, line, icon) ->
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { openPlayPage(ctx, pkg) }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(icon), null, Modifier.size(44.dp).clip(RoundedCornerShape(11.dp)))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(name, style = MaterialTheme.typography.titleSmall)
                            Text(stringResource(line), style = MaterialTheme.typography.bodySmall, color = WizMuted)
                        }
                        Text(stringResource(R.string.open_play), style = MaterialTheme.typography.labelLarge, color = WizYellow)
                    }
                }
            }
            SectionHeader("About")
            Card(Modifier.rise(intro, 5)) {
                Text(stringResource(R.string.app_full_name) + " $version", style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.by_wiz_labs), style = MaterialTheme.typography.bodySmall, color = WizMuted)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Open-source engines: OpenCV (Apache 2.0), PDFBox-Android (Apache 2.0), Google ML Kit on-device text recognition, document scanner and barcode reading, AndroidX CameraX.",
                    style = MaterialTheme.typography.bodySmall, color = WizMuted
                )
            }
            Spacer(Modifier.height(30.dp))
        }
    }

    if (privacy) Dialog(onDismissRequest = { privacy = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = WizBg, modifier = Modifier.fillMaxSize()) {
            Column(Modifier.statusBarsPadding().navigationBarsPadding()) {
                Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { privacy = false }) { Icon(Icons.Outlined.Close, "Close") }
                    Text(stringResource(R.string.x_privacy_policy), style = MaterialTheme.typography.titleMedium)
                }
                AndroidView(
                    factory = { c ->
                        WebView(c).apply {
                            settings.javaScriptEnabled = false
                            settings.allowFileAccess = false
                            setBackgroundColor(WizBg.toArgb())
                            loadUrl("file:///android_asset/privacy-policy.html")
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun Card(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(color = WizPanel, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, WizLine), modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

/** A tappable row inside a card: title, one quiet line, chevron. At least 48 dp tall. */
private data class FamilyRow(val pkg: String, val name: String, val line: Int, val icon: Int)
private val FAMILY_ROWS = listOf(
    FamilyRow("com.wizlabs.gpscamera", "Wiz GPS Camera", R.string.fam_gpscam, R.drawable.family_gpscam),
    FamilyRow("com.wizlabs.billbox", "Wiz Bill Box", R.string.fam_bill, R.drawable.family_bill),
    FamilyRow("com.wizlabs.photofit", "Wiz Photo Fit", R.string.fam_photofit, R.drawable.family_photofit),
    FamilyRow("com.wizlabs.wizdipcharts", "Wiz Dip Charts", R.string.fam_dip, R.drawable.family_dip),
    FamilyRow("com.wizlabs.fueldensity", "Wiz Fuel Density", R.string.fam_fuel, R.drawable.family_fuel)
)

@Composable
private fun LinkRow(title: String, body: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = WizPanelHi, contentColor = WizText, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().pressScale(0.98f)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(body, style = MaterialTheme.typography.bodySmall, color = WizMuted)
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = WizMuted)
        }
    }
}

@Composable
private fun ToggleRow(title: String, body: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(body, style = MaterialTheme.typography.bodySmall, color = WizMuted)
        }
        Spacer(Modifier.height(1.dp))
        Switch(value, onChange, colors = SwitchDefaults.colors(checkedTrackColor = WizYellow, checkedThumbColor = WizInk))
    }
}
