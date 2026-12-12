package com.wizlabs.pdfmaster

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private fun installedVersion(ctx: Context): Triple<Int, String, Pair<Long, Long>>? = runCatching {
    val p = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
    Triple(androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(p).toInt(), p.versionName ?: "", p.firstInstallTime to p.lastUpdateTime)
}.getOrNull()

/** Shown once on the first launch after an update: a few lines on what changed. Counts as "busy" for the update card. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsNewSheet() {
    val ctx = LocalContext.current
    var versionName by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        val (code, name, times) = installedVersion(ctx) ?: return@LaunchedEffect
        val seen = Prefs.lastSeenVersion(ctx)
        if (seen != code) Prefs.setLastSeenVersion(ctx, code)
        if (UpdateLogic.showWhatsNew(seen, code, times.first, times.second)) versionName = name
    }
    val name = versionName ?: return
    DisposableEffect(Unit) { PdfUi.sheetOpen = true; onDispose { PdfUi.sheetOpen = false } }
    ModalBottomSheet(onDismissRequest = { versionName = null }, containerColor = WizPanel) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 22.dp, end = 22.dp, bottom = 18.dp)) {
            Text(stringResource(R.string.whats_new_title, name), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.whats_new_body), style = MaterialTheme.typography.bodyMedium, color = WizMuted)
            Spacer(Modifier.height(14.dp))
            TextButton(onClick = { versionName = null }, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.x_got_it), color = WizYellow, fontWeight = FontWeight.Bold)
            }
        }
    }
}
