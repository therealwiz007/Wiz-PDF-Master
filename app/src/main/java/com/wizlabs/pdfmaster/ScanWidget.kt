package com.wizlabs.pdfmaster

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/** 1x1 home-screen widget that opens the scanner (N10). RemoteViews only: no process of its own. */
class ScanWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        val i = Intent(ctx, MainActivity::class.java).setAction(LaunchActions.SCAN)
        val pi = PendingIntent.getActivity(ctx, 1, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        for (id in ids) mgr.updateAppWidget(id, RemoteViews(ctx.packageName, R.layout.widget_scan).apply { setOnClickPendingIntent(R.id.widget_root, pi) })
    }
}
