package com.wizlabs.pdfmaster

import android.content.Context
import com.wizlabs.pdfmaster.data.BackupFormat
import com.wizlabs.pdfmaster.data.BackupReader
import com.wizlabs.pdfmaster.data.BackupWriter
import com.wizlabs.pdfmaster.data.BadBackup
import com.wizlabs.pdfmaster.data.LibraryIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import kotlin.coroutines.coroutineContext

/**
 * Back up / restore the library without an account: one ZIP the user saves or opens through the system picker (Drive, a USB
 * drive, Downloads...). Nothing is uploaded by the app, no permission is needed (PLAN §11 policy line in POLICY_CHECK.md).
 */
object BackupManager {
    class RestoreResult(val added: Int, val replaced: Int, val skipped: Int, val signatures: Int)

    /** Writes every document, folder, favourite and saved signature to [out]. Returns the number of documents. */
    suspend fun backup(ctx: Context, out: OutputStream): Int = withContext(Dispatchers.IO) {
        Library.awaitLoaded()
        val docs = Library.docs.value.filter { Library.fileOf(ctx, it.id).exists() }
        val sigs = SignatureStore.snapshot(ctx)
        BackupWriter(out).use { w ->
            w.text(BackupFormat.MANIFEST, JSONObject().put("app", ctx.packageName).put("format", BackupFormat.FORMAT)
                .put("created", System.currentTimeMillis()).put("documents", docs.size).put("signatures", sigs.size).toString())
            w.text(BackupFormat.LIBRARY, JSONObject().put("docs", JSONArray().apply {
                docs.forEach { d ->
                    put(JSONObject().put("id", d.id).put("name", d.name).put("pages", d.pages).put("created", d.created)
                        .put("modified", d.modified).put("size", d.sizeBytes).put("searchable", d.searchable))
                }
            }).toString())
            w.text(BackupFormat.INDEX, Library.index.value.encode())
            w.text(BackupFormat.SIG_INDEX, JSONObject().put("items", JSONArray().apply {
                sigs.forEach { (s, _) ->
                    put(JSONObject().put("id", s.id).put("name", s.name).put("created", s.created).put("used", s.used)
                        .put("ink", s.ink).put("w", s.w).put("h", s.h))
                }
            }).toString())
            for (d in docs) { coroutineContext.ensureActive(); w.file(BackupFormat.docEntry(d.id), Library.fileOf(ctx, d.id)) }
            for ((s, f) in sigs) if (f.exists() && BackupFormat.validId(s.id)) w.file(BackupFormat.sigEntry(s.id), f)
        }
        docs.size
    }

    /** Merges the backup in [input] into the library: adds what is missing, replaces only older copies, never deletes. */
    suspend fun restore(ctx: Context, input: InputStream): RestoreResult = withContext(Dispatchers.IO) {
        Library.awaitLoaded()
        val tmp = File(ctx.cacheDir, "restore-${System.nanoTime()}")
        try {
            val c = BackupReader.read(input, tmp)
            val manifest = runCatching { JSONObject(c.texts.getValue(BackupFormat.MANIFEST)) }.getOrElse { throw BadBackup("Not a Wiz PDF Master backup") }
            if (manifest.optString("app") != ctx.packageName || manifest.optInt("format", 0) > BackupFormat.FORMAT) throw BadBackup("Not a Wiz PDF Master backup")
            val arr = runCatching { JSONObject(c.texts.getValue(BackupFormat.LIBRARY)).optJSONArray("docs") ?: JSONArray() }
                .getOrElse { throw BadBackup("Not a Wiz PDF Master backup") }
            var added = 0; var replaced = 0; var skipped = 0
            val restored = HashSet<String>()
            for (i in 0 until arr.length()) {
                coroutineContext.ensureActive()
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id"); val file = c.docs[id]
                if (!BackupFormat.validId(id) || file == null) { skipped++; continue }
                val modified = o.optLong("modified")
                val local = Library.doc(id)
                val action = BackupFormat.decide(local?.modified, modified)
                when (action) {
                    BackupFormat.Merge.SKIP -> skipped++
                    else -> {
                        val dest = Library.fileOf(ctx, id)
                        val part = File(dest.parentFile, "$id.pdf.part")
                        file.copyTo(part, overwrite = true)
                        if (!part.renameTo(dest)) { part.copyTo(dest, overwrite = true); part.delete() }
                        PdfOps.makeThumb(ctx, dest, id)
                        Library.add(
                            Doc(id, o.optString("name", "Document"), o.optInt("pages"), o.optLong("created"), modified, dest.length(), o.optBoolean("searchable")),
                            announce = false
                        )
                        restored += id
                        if (action == BackupFormat.Merge.ADD) added++ else replaced++
                    }
                }
            }
            if (restored.isNotEmpty()) {
                val backupIndex = LibraryIndex.decode(c.texts[BackupFormat.INDEX])
                Library.updateIndex { BackupFormat.mergeIndex(it, backupIndex, restored) }
            }
            var sigCount = 0
            c.texts[BackupFormat.SIG_INDEX]?.let { txt ->
                runCatching {
                    val items = JSONObject(txt).optJSONArray("items") ?: JSONArray()
                    for (i in 0 until items.length()) {
                        val o = items.getJSONObject(i); val id = o.getString("id"); val f = c.sigs[id] ?: continue
                        val sig = SavedSignature(id, o.optString("name", "Signature"), o.optLong("created"), o.optLong("used"), o.optInt("ink"), o.optInt("w", 1), o.optInt("h", 1))
                        if (BackupFormat.validId(id) && SignatureStore.restore(ctx, sig, f)) sigCount++
                    }
                }
            }
            RestoreResult(added, replaced, skipped, sigCount)
        } finally {
            tmp.deleteRecursively()
        }
    }
}
