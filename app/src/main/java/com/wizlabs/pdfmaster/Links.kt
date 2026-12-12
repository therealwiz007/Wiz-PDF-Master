package com.wizlabs.pdfmaster

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.wizlabs.pdfmaster.data.WizLinks

/** Opens an app's Play page: the Play app first, the browser if there is none. */
fun openPlayPage(ctx: Context, pkg: String) {
    try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(WizLinks.marketUri(pkg))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    catch (_: Exception) { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(WizLinks.webUri(pkg))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
}

/** "Send feedback": a mail draft with app version, Android version and model only. No mail app: copy the address and say so. */
fun sendFeedback(ctx: Context) {
    val version = runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: ""
    val uri = WizLinks.mailto(
        WizLinks.CONTACT,
        WizLinks.feedbackSubject(ctx.getString(R.string.app_full_name), version),
        WizLinks.feedbackBody(version, Build.VERSION.RELEASE, Build.VERSION.SDK_INT, Build.MODEL)
    )
    try {
        ctx.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse(uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        runCatching { (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("email", WizLinks.CONTACT)) }
        toast(ctx, ctx.getString(R.string.feedback_copied, WizLinks.CONTACT))
    }
}
