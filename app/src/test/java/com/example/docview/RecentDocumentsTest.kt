package com.example.docview

import com.example.docview.model.RecentDocument
import com.example.docview.model.RecentDocuments
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecentDocumentsTest {
    private fun doc(uri: String, name: String = "doc", addedAt: Long = 0): RecentDocument =
        RecentDocument(uri, name, addedAt, null, null)

    @Test fun addDoesNotDuplicate() {
        val list = listOf(doc("a"), doc("b"))
        val result = RecentDocuments.add(list, doc("a", addedAt = 999))
        assertEquals(2, result.size)
        assertEquals("a", result.first().uri)
        assertEquals(999L, result.first().addedAt)
    }

    @Test fun addCapsAtMax() {
        var list = emptyList<RecentDocument>()
        repeat(60) { list = RecentDocuments.add(list, doc("file$it", addedAt = it.toLong())) }
        assertEquals(RecentDocuments.MAX_RECENTS, list.size)
        assertEquals("file59", list.first().uri)
    }

    @Test fun remove() {
        val list = listOf(doc("a"), doc("b"), doc("c"))
        assertEquals(2, RecentDocuments.remove(list, "b").size)
        assertEquals(listOf("a", "c"), RecentDocuments.remove(list, "b").map { it.uri })
    }

    @Test fun sortByName() {
        val list = listOf(doc("b", "Banana"), doc("a", "apple"), doc("c", "Cherry"))
        val sorted = RecentDocuments.sortByName(list)
        assertEquals(listOf("apple", "Banana", "Cherry"), sorted.map { it.displayName })
    }

    @Test fun sortByDate() {
        val list = listOf(doc("a", "a", 1), doc("b", "b", 3), doc("c", "c", 2))
        val sorted = RecentDocuments.sortByDate(list)
        assertEquals(listOf("b", "c", "a"), sorted.map { it.displayName })
    }

    @Test fun storageLineRoundTrip() {
        val original = RecentDocument("content://provider/1.pdf", "One", 12345, "application/pdf", 1024)
        val parsed = RecentDocument.fromStorageLine(original.toStorageLine())
        assertEquals(original, parsed)
    }

    @Test fun malformedLineReturnsNull() {
        assertNull(RecentDocument.fromStorageLine("a\u0001b"))
        assertNull(RecentDocument.fromStorageLine(""))
    }
}
