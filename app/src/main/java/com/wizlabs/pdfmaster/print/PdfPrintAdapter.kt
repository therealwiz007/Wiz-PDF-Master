package com.wizlabs.pdfmaster.print

import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import java.io.FileOutputStream
import java.io.InputStream

/** Streams a PDF to the Android print framework (N8). [open] gives a fresh stream each time it is called. */
class PdfPrintAdapter(private val name: String, private val pages: Int, private val open: () -> InputStream) : PrintDocumentAdapter() {
    override fun onLayout(old: PrintAttributes?, new: PrintAttributes?, cancel: CancellationSignal?, cb: LayoutResultCallback, extras: Bundle?) {
        if (cancel?.isCanceled == true) { cb.onLayoutCancelled(); return }
        cb.onLayoutFinished(
            PrintDocumentInfo.Builder(name.ifBlank { "document" } + ".pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(pages).build(), true
        )
    }

    override fun onWrite(range: Array<out PageRange>?, dest: ParcelFileDescriptor, cancel: CancellationSignal?, cb: WriteResultCallback) {
        Thread {
            try {
                open().use { input -> FileOutputStream(dest.fileDescriptor).use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        if (cancel?.isCanceled == true) { cb.onWriteCancelled(); return@Thread }
                        val n = input.read(buf); if (n < 0) break
                        out.write(buf, 0, n)
                    }
                } }
                cb.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) { cb.onWriteFailed(e.message) }
        }.start()
    }
}
