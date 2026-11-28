package com.wizlabs.pdfmaster.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.wizlabs.pdfmaster.Ocr
import com.wizlabs.pdfmaster.PdfSource
import com.wizlabs.pdfmaster.print.PdfPrintAdapter
import com.wizlabs.pdfmaster.safeFileName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Export sheet actions (N7, N8): text, Word (text only), print, per-page JPG and one long image. */
object ExportOps {
    const val MAX_PAGES = 20
    const val MAX_LONG_PX = 16000
    const val DOCX_MIME = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

    private fun shareDir(ctx: Context) = File(ctx.cacheDir, "share").apply { mkdirs() }.also { d ->
        d.listFiles()?.filter { it.isFile && System.currentTimeMillis() - it.lastModified() > 3_600_000 }?.forEach { it.delete() }
    }

    /** Text of every page: the PDF's own text layer, or OCR of the rendered page when a page has none. */
    suspend fun pageTexts(src: PdfSource, onProgress: (Int, Int) -> Unit): List<String> = withContext(Dispatchers.Default) {
        src.buildIndex { _, _ -> }
        (0 until src.pageCount).map { i ->
            onProgress(i + 1, src.pageCount)
            val t = src.pageText(i)?.trim().orEmpty()
            if (t.isNotEmpty()) t else {
                val bmp = src.renderFresh(i, 1600)
                try { bmp?.let { runCatching { Ocr.recognize(it, flatten = true).text.trim() }.getOrDefault("") }.orEmpty() } finally { bmp?.recycle() }
            }
        }
    }

    /** Text of one page (text layer, else OCR). */
    suspend fun pageText(src: PdfSource, i: Int): String = withContext(Dispatchers.Default) {
        if (src.pageText(i) == null) src.buildIndex { _, _ -> }
        val t = src.pageText(i)?.trim().orEmpty()
        if (t.isNotEmpty()) t else {
            val bmp = src.renderFresh(i, 1600)
            try { bmp?.let { runCatching { Ocr.recognize(it, flatten = true).text.trim() }.getOrDefault("") }.orEmpty() } finally { bmp?.recycle() }
        }
    }

    suspend fun writeTxt(ctx: Context, title: String, pages: List<String>): File? = withContext(Dispatchers.IO) {
        if (pages.all { it.isBlank() }) return@withContext null
        File(shareDir(ctx), safeFileName(title) + ".txt").also { it.writeText(pages.joinToString("\n\n") { p -> p }, Charsets.UTF_8) }
    }

    suspend fun writeDocx(ctx: Context, title: String, pages: List<String>): File? = withContext(Dispatchers.IO) {
        if (pages.all { it.isBlank() }) return@withContext null
        val paras = ArrayList<String>(); val breaks = HashSet<Int>()
        pages.forEachIndexed { pi, t -> if (pi > 0) breaks += paras.size; paras += t.lines().ifEmpty { listOf("") } }
        File(shareDir(ctx), safeFileName(title) + ".docx").also { f -> f.outputStream().use { DocxWriter.write(paras, it, breaks) } }
    }

    fun shareFile(ctx: Context, f: File, mime: String, title: String) {
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        val send = Intent(Intent.ACTION_SEND).apply { type = mime; putExtra(Intent.EXTRA_STREAM, uri); putExtra(Intent.EXTRA_SUBJECT, title); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        ctx.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    /** Pages stitched top to bottom at [widthPx]; at most [MAX_PAGES] pages and [MAX_LONG_PX] px high (the rest are left out). */
    suspend fun longImage(ctx: Context, src: PdfSource, widthPx: Int = 1080): Pair<Uri, Int>? = withContext(Dispatchers.Default) {
        val bmps = ArrayList<Bitmap>(); var h = 0
        try {
            for (i in 0 until minOf(src.pageCount, MAX_PAGES)) {
                val b = src.renderFresh(i, widthPx) ?: continue
                if (h + b.height > MAX_LONG_PX) { b.recycle(); break }
                bmps += b; h += b.height
            }
            if (bmps.isEmpty()) return@withContext null
            val out = Bitmap.createBitmap(widthPx, h, Bitmap.Config.ARGB_8888)
            val c = Canvas(out); c.drawColor(Color.WHITE)
            var y = 0f; bmps.forEach { c.drawBitmap(it, 0f, y, null); y += it.height }
            val f = File(shareDir(ctx), safeFileName(src.ref.title) + "-long.jpg")
            f.outputStream().use { out.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            out.recycle()
            FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f) to bmps.size
        } finally { bmps.forEach { it.recycle() } }
    }

    fun print(ctx: Context, src: PdfSource) {
        val pm = ctx.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        pm.print(src.ref.title.ifBlank { "PDF" }, PdfPrintAdapter(src.ref.title, src.pageCount) { src.openStream() }, PrintAttributes.Builder().build())
    }
}
