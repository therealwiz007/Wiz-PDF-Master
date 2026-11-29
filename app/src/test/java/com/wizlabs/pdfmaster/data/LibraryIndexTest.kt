package com.wizlabs.pdfmaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryIndexTest {
    private data class D(override val sortId: String, override val sortName: String, override val sortCreated: Long, override val sortSize: Long) : Sortable
    private val docs = listOf(D("a", "Zebra", 10, 500), D("b", "apple", 30, 100), D("c", "Mango", 20, 900))

    @Test fun oldDocsLiveInAllWithoutAnyEntry() {
        val ix = LibraryIndex()
        assertEquals(3, ix.view(docs, LibraryFilter.All, SortKey.DATE).size)
        assertEquals(DocMeta(), ix.metaOf("a"))
    }

    @Test fun sortsByDateNameSize() {
        val ix = LibraryIndex()
        assertEquals(listOf("b", "c", "a"), ix.view(docs, LibraryFilter.All, SortKey.DATE).map { it.sortId })
        assertEquals(listOf("b", "c", "a"), ix.view(docs, LibraryFilter.All, SortKey.NAME).map { it.sortId })
        assertEquals(listOf("c", "a", "b"), ix.view(docs, LibraryFilter.All, SortKey.SIZE).map { it.sortId })
    }

    @Test fun foldersMoveAndFilter() {
        val ix = LibraryIndex().createFolder("f1", "Work").move("a", "f1").move("c", "f1")
        assertEquals(listOf("c", "a"), ix.view(docs, LibraryFilter.InFolder("f1"), SortKey.DATE).map { it.sortId })
        assertEquals(2, ix.count(LibraryFilter.InFolder("f1"), listOf("a", "b", "c")))
    }

    @Test fun moveToMissingFolderIsIgnored() {
        assertEquals(LibraryIndex(), LibraryIndex().move("a", "nope"))
    }

    @Test fun duplicateAndEmptyFolderNamesAreRejected() {
        val ix = LibraryIndex().createFolder("f1", "Work")
        assertEquals(ix, ix.createFolder("f2", " work "))
        assertEquals(ix, ix.createFolder("f3", "  "))
        assertEquals("Job", ix.renameFolder("f1", "Job").folders.single().name)
    }

    @Test fun deletingAFolderMovesDocsBackToAll() {
        val ix = LibraryIndex().createFolder("f1", "Work").move("a", "f1").deleteFolder("f1")
        assertTrue(ix.folders.isEmpty())
        assertEquals(null, ix.metaOf("a").folderId)
        assertEquals(3, ix.view(docs, LibraryFilter.All, SortKey.NAME).size)
    }

    @Test fun favouritesToggleAndFilter() {
        val ix = LibraryIndex().toggleFavourite("b")
        assertEquals(listOf("b"), ix.view(docs, LibraryFilter.Favourites, SortKey.NAME).map { it.sortId })
        assertFalse(ix.toggleFavourite("b").metaOf("b").favourite)
        assertTrue(ix.toggleFavourite("b").meta.isEmpty())   // default meta is not stored
    }

    @Test fun searchFiltersByName() {
        assertEquals(listOf("b"), LibraryIndex().view(docs, LibraryFilter.All, SortKey.NAME, "APP").map { it.sortId })
    }

    @Test fun copyKeepsFolderButNotFavourite() {
        val ix = LibraryIndex().createFolder("f1", "Work").toggleFavourite("a").copyTo("a", "a2", "f1")
        assertEquals(DocMeta("f1", false), ix.metaOf("a2"))
        assertTrue(ix.metaOf("a").favourite)
    }

    @Test fun roundTripAndDamagedFile() {
        val ix = LibraryIndex().createFolder("f1", "Tax\t2026").move("a", "f1").toggleFavourite("b")
        val back = LibraryIndex.decode(ix.encode())
        assertEquals("Tax 2026", back.folders.single().name)
        assertEquals("f1", back.metaOf("a").folderId); assertTrue(back.metaOf("b").favourite)
        assertEquals(LibraryIndex(), LibraryIndex.decode("garbage"))
        assertEquals(LibraryIndex(), LibraryIndex.decode(null))
    }

    @Test fun decodeDropsDanglingFolderReference() {
        val back = LibraryIndex.decode("WIZINDEX 1\ndoc\ta\tghost\t0\n")
        assertEquals(null, back.metaOf("a").folderId)
    }
}
