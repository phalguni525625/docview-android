package com.example.docview.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.docview.model.DocumentType
import com.example.docview.model.RecentDocument
import com.example.docview.model.RecentDocuments
import com.example.docview.model.RecentDocumentsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class DocumentListUiState {
    object Loading : DocumentListUiState()
    data class Content(
        val recents: List<RecentDocument>,
        val sortByDate: Boolean,
        val query: String,
        val message: String?,
    ) : DocumentListUiState()
    data class Error(val message: String) : DocumentListUiState()
    data class PermissionDenied(val uri: Uri) : DocumentListUiState()
    data class Viewing(val uri: Uri) : DocumentListUiState()
}

class DocumentListViewModel(application: Application) : AndroidViewModel(application) {
    private val manager = RecentDocumentsManager(application)
    private val _uiState = MutableStateFlow(DocumentListUiState.Loading)
    val uiState: StateFlow<DocumentListUiState> = _uiState

    private var recents: List<RecentDocument> = emptyList()
    private var sortByDate = false
    private var query = ""

    init {
        reload()
    }

    fun reload() {
        viewModelScope.launch {
            recents = manager.load()
            emitContent()
        }
    }

    private fun emitContent() {
        val filtered = recents.filter { it.displayName.lowercase().contains(query.lowercase()) }
        val ordered = if (sortByDate) RecentDocuments.sortByDate(filtered) else RecentDocuments.sortByName(filtered)
        _uiState.emit(DocumentListUiState.Content(ordered, sortByDate, query, null))
    }

    fun onSortToggled() {
        sortByDate = !sortByDate
        emitContent()
    }

    fun onQueryChanged(newQuery: String) {
        query = newQuery
        emitContent()
    }

    fun onDocumentPicked(uri: Uri) {
        viewModelScope.launch {
            try {
                application.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                val name = manager.displayNameFor(uri)
                val extension = uri.lastPathSegment?.substringAfterLast('.') ?: ""
                val mime = application.contentResolver.getType(uri)
                    ?: MimeTypeMap.getSingleton()?.getMimeTypeFromExtension(extension)
                val size = manager.sizeFor(uri)
                manager.add(RecentDocument(uri.toString(), name, System.currentTimeMillis(), mime, size))
                recents = manager.load()
                _uiState.emit(DocumentListUiState.Viewing(uri))
            } catch (e: Exception) {
                _uiState.emit(DocumentListUiState.Error("Couldn't access document"))
            }
        }
    }

    fun openDocument(uri: Uri) {
        viewModelScope.launch {
            if (manager.isAccessible(uri)) {
                _uiState.emit(DocumentListUiState.Viewing(uri))
            } else {
                _uiState.emit(DocumentListUiState.PermissionDenied(uri))
            }
        }
    }

    fun returnToList() {
        emitContent()
    }

    fun deleteRecent(uri: String) {
        manager.remove(uri)
        recents = manager.load()
        emitContent()
    }
}
