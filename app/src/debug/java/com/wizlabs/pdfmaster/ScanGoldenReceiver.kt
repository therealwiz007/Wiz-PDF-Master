package com.wizlabs.pdfmaster

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/** Debug builds only: `adb shell am broadcast -a com.wizlabs.pdfmaster.GOLDEN -n com.wizlabs.pdfmaster/.ScanGoldenReceiver`, result in logcat tag WizGolden. */
class ScanGoldenReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.getBooleanExtra("ocr", false)) {
            Thread {
                try {
                    val b = android.graphics.Bitmap.createBitmap(1200, 400, android.graphics.Bitmap.Config.ARGB_8888)
                    val c = android.graphics.Canvas(b); c.drawColor(android.graphics.Color.WHITE)
                    val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { textSize = 120f; color = android.graphics.Color.BLACK }
                    c.drawText("Invoice 2026", 60f, 220f, p)
                    val r = kotlinx.coroutines.runBlocking { Ocr.recognize(b, flatten = true) }
                    Log.i("WizGolden", "OCR text=[${r.text.trim()}] words=${r.words.size}")
                } catch (t: Throwable) { Log.e("WizGolden", "OCR FAIL ${t}") }
            }.start()
            return
        }
        Thread {
            try { Log.i("WizGolden", "PASS\n" + ScanGolden.run()) } catch (t: Throwable) { Log.e("WizGolden", "FAIL ${t.message}") }
        }.start()
    }
}
