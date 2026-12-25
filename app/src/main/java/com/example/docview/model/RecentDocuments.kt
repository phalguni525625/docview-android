package com.example.docview.model

object RecentDocuments {
    const val MAX_RECENTS = 50

    fun add(existing: List<RecentDocument>, entry: RecentDocument): List<RecentDocument> =
        (listOf(entry) + existing.filter { it.uri != entry.uri }).take(MAX_RECENTS)

    fun remove(existing: List<RecentDocument>, uri: String): List<RecentDocument> =
        existing.filter { it.uri != uri }

    fun sortByName(list: List<RecentDocument>): List<RecentDocument> =
        list.sortedBy { it.displayName.lowercase() }

    fun sortByDate(list: List<RecentDocument>): List<RecentDocument> =
        list.sortedByDescending { it.addedAt }

    fun load(lines: List<String>): List<RecentDocument> =
        lines.mapNotNull { RecentDocument.fromStorageLine(it) }

    fun save(documents: List<RecentDocument>): String =
        documents.joinToString("\n") { it.toStorageLine() }
}
