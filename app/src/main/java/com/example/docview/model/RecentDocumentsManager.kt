package com.example.docview.model

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.DocumentFile

class RecentDocumentsManager(private val context: Context) {
    private val PREFS_NAME = "docview_prefs"
    private val KEY_RECENTS = "recents"

    private val prefs: android.content.SharedPreferences
        get() = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<RecentDocument> {
        val raw = prefs.getString(KEY_RECENTS, "")
        return if (raw.isEmpty()) emptyList() else RecentDocuments.load(raw.lines())
    }

    fun save(documents: List<RecentDocument>) {
        prefs.edit().putString(KEY_RECENTS, RecentDocuments.save(documents)).apply()
    }

    fun add(document: RecentDocument) {
        save(RecentDocuments.add(load(), document))
    }

    fun remove(uri: String) {
        save(RecentDocuments.remove(load(), uri))
    }

    fun displayNameFor(uri: Uri): String =
        DocumentFile.fromSingleUri(context, uri)?.name
            ?: uri.lastPathSegment
            ?: uri.authority
            ?: "Document"

    fun sizeFor(uri: Uri): Long? =
        DocumentFile.fromSingleUri(context, uri)?.length()

    fun isAccessible(uri: Uri): Boolean {
        return try {
            context.contentResolver.openInputStream(uri)?.use { } != null
        } catch (e: Exception) {
            false
        }
    }
}
