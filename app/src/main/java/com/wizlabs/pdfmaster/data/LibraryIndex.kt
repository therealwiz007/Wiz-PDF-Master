package com.wizlabs.pdfmaster.data

/** A user folder in the library. [id] never changes; [name] can be renamed. */
data class FolderInfo(val id: String, val name: String)

/** Where a document sits: its folder (null = "All" only) and whether it is a favourite. */
data class DocMeta(val folderId: String? = null, val favourite: Boolean = false)

enum class SortKey { DATE, NAME, SIZE }

/** What the library list shows. */
sealed interface LibraryFilter {
    data object All : LibraryFilter
    data object Favourites : LibraryFilter
    data class InFolder(val folderId: String) : LibraryFilter
}

/** The minimum a document must expose for sorting (keeps this file free of Android types). */
interface Sortable { val sortName: String; val sortCreated: Long; val sortSize: Long; val sortId: String }

/**
 * Local index: folders and favourites for the library (handoff N2). Immutable: every change returns a
 * new index. Documents missing from the index simply live in "All" (this is the migration for scans
 * made before 2.0.0). No cloud, no account.
 */
data class LibraryIndex(
    val folders: List<FolderInfo> = emptyList(),
    val meta: Map<String, DocMeta> = emptyMap()
) {
    fun metaOf(docId: String) = meta[docId] ?: DocMeta()

    fun createFolder(id: String, name: String): LibraryIndex {
        val n = name.trim()
        return if (n.isEmpty() || folders.any { it.id == id || it.name.equals(n, true) }) this else copy(folders = folders + FolderInfo(id, n))
    }

    fun renameFolder(id: String, name: String): LibraryIndex {
        val n = name.trim()
        if (n.isEmpty() || folders.any { it.id != id && it.name.equals(n, true) }) return this
        return copy(folders = folders.map { if (it.id == id) it.copy(name = n) else it })
    }

    /** Deleting a folder never deletes documents: they go back to "All". */
    fun deleteFolder(id: String): LibraryIndex =
        copy(folders = folders.filter { it.id != id }, meta = meta.mapValues { (_, m) -> if (m.folderId == id) m.copy(folderId = null) else m })

    fun move(docId: String, folderId: String?): LibraryIndex {
        if (folderId != null && folders.none { it.id == folderId }) return this
        return put(docId, metaOf(docId).copy(folderId = folderId))
    }

    fun toggleFavourite(docId: String): LibraryIndex = put(docId, metaOf(docId).let { it.copy(favourite = !it.favourite) })

    /** A copy of [docId] under [newId] in [folderId] (the file itself is copied by Library). */
    fun copyTo(docId: String, newId: String, folderId: String?): LibraryIndex =
        put(newId, DocMeta(folderId = folderId?.takeIf { f -> folders.any { it.id == f } }, favourite = false))

    fun forget(docId: String): LibraryIndex = if (docId in meta) copy(meta = meta - docId) else this

    private fun put(docId: String, m: DocMeta) = copy(meta = if (m == DocMeta()) meta - docId else meta + (docId to m))

    fun count(filter: LibraryFilter, docIds: Collection<String>): Int = docIds.count { matches(it, filter) }

    fun matches(docId: String, filter: LibraryFilter): Boolean = when (filter) {
        LibraryFilter.All -> true
        LibraryFilter.Favourites -> metaOf(docId).favourite
        is LibraryFilter.InFolder -> metaOf(docId).folderId == filter.folderId
    }

    fun <T : Sortable> view(docs: List<T>, filter: LibraryFilter, sort: SortKey, query: String = ""): List<T> {
        val q = query.trim()
        val filtered = docs.filter { matches(it.sortId, filter) && (q.isEmpty() || it.sortName.contains(q, true)) }
        return when (sort) {
            SortKey.DATE -> filtered.sortedByDescending { it.sortCreated }
            SortKey.NAME -> filtered.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.sortName })
            SortKey.SIZE -> filtered.sortedByDescending { it.sortSize }
        }
    }

    // ---- storage: tab-separated lines, readable by a unit test, damaged file = empty index ----
    fun encode(): String = buildString {
        append("WIZINDEX 1\n")
        for (f in folders) append("folder\t").append(clean(f.id)).append('\t').append(clean(f.name)).append('\n')
        for ((id, m) in meta) append("doc\t").append(clean(id)).append('\t').append(m.folderId?.let(::clean) ?: "-").append('\t').append(if (m.favourite) 1 else 0).append('\n')
    }

    companion object {
        private fun clean(s: String) = s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ')

        fun decode(text: String?): LibraryIndex {
            if (text == null) return LibraryIndex()
            val lines = text.lines()
            if (lines.firstOrNull() != "WIZINDEX 1") return LibraryIndex()
            val folders = ArrayList<FolderInfo>(); val meta = HashMap<String, DocMeta>()
            for (line in lines.drop(1)) {
                val p = line.split('\t')
                when {
                    p.size >= 3 && p[0] == "folder" -> if (p[1].isNotEmpty() && p[2].isNotBlank()) folders += FolderInfo(p[1], p[2])
                    p.size >= 4 && p[0] == "doc" -> meta[p[1]] = DocMeta(p[2].takeIf { it != "-" && it.isNotEmpty() }, p[3] == "1")
                }
            }
            val ids = folders.map { it.id }.toSet()
            // a doc pointing at a folder that no longer exists falls back to All
            return LibraryIndex(folders, meta.mapValues { (_, m) -> if (m.folderId != null && m.folderId !in ids) m.copy(folderId = null) else m })
        }
    }
}
