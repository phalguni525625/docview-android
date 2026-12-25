package com.example.docview.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.runtime.SnapshotStateMap
import androidx.compose.runtime.mutableStateMap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.docview.model.DocumentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class ViewerUiState {
    object Loading : ViewerUiState()
    data class Error(val message: String) : ViewerUiState()
    data class PermissionDenied(val uri: Uri) : ViewerUiState()
    data class Content(
        val info: DocumentType.Info,
        val pageCount: Int,
        val currentPage: Int,
        val zoom: Float,
        val fitToWidth: Boolean,
        val pageBitmaps: SnapshotStateMap<Int, Bitmap>,
        val text: String?,
        val uri: Uri,
    ) : ViewerUiState()
}

class DocumentViewerViewModelFactory(
    private val parentFactory: androidx.lifecycle.ViewModelProvider.Factory,
    private val application: Application,
    private val uri: Uri?,
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return DocumentViewerViewModel(application, uri) as T
    }
}

class DocumentViewerViewModel(application: Application, uri: Uri?) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(ViewerUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private var renderer: PdfRenderer? = null
    private var fileDescriptor: ParcelFileDescriptor? = null
    private val pageBitmaps = mutableStateMapOf<Int, Bitmap>()
    private var containerWidth = 0
    private var zoom = 1f
    private var fitToWidth = true
    private var currentPage = 0
    private var text: String? = null
    private var renderVersion = 0L

    init {
        viewModelScope.launch { loadDocument(uri) }
    }

    private suspend fun loadDocument(uri: Uri?) {
        if (uri == null) {
            _uiState.emit(ViewerUiState.Error("No document"))
            return
        }
        try {
            val info = DocumentType.detect(uri, application)
            when (info.kind) {
                DocumentType.Kind.PDF -> loadPdf(uri, info)
                DocumentType.Kind.TEXT, DocumentType.Kind.MARKDOWN -> loadText(uri, info)
                DocumentType.Kind.IMAGE -> {
                    _uiState.emit(ViewerUiState.Content(info, 0, 0, zoom, fitToWidth, pageBitmaps, null, uri))
                }
                else -> _uiState.emit(ViewerUiState.Error("Format is not supported natively"))
            }
        } catch (e: Exception) {
            closeRenderer()
            _uiState.emit(ViewerUiState.Error("Couldn't open document"))
        }
    }

    fun reload() {
        viewModelScope.launch { loadDocument(uri) }
    }

    private suspend fun loadPdf(uri: Uri, info: DocumentType.Info) {
        closeRenderer()
        fileDescriptor = application.contentResolver.openFileDescriptor(uri, "r")
            ?: throw IllegalStateException("No file descriptor")
        renderer = PdfRenderer(fileDescriptor!!)
        val pageCount = renderer!!.pageCount
        currentPage = 0
        withContext(Dispatchers.Default) {
            renderPageLocked(0)
        }
        withContext(Dispatchers.Main) {
            _uiState.emit(ViewerUiState.Content(info, pageCount, 0, zoom, fitToWidth, pageBitmaps, null, uri))
        }
    }

    private suspend fun loadText(uri: Uri, info: DocumentType.Info) {
        withContext(Dispatchers.Default) {
            val input = application.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("No input stream")
            input.use { stream ->
                val reader = java.io.InputStreamReader(stream, java.nio.charset.StandardCharsets.UTF_8)
                val sb = StringBuilder()
                val chars = CharArray(65536)
                var remaining = 2_000_000
                while (remaining > 0) {
                    val read = reader.read(chars, 0, kotlin.math.min(chars.size, remaining))
                    if (read < 0) break
                    sb.append(chars, 0, read)
                    remaining -= read
                }
                if (reader.read() != -1) {
                    sb.append("\n...\n[content truncated]")
                }
                text = sb.toString()
            }
        }
        withContext(Dispatchers.Main) {
            _uiState.emit(ViewerUiState.Content(info, 0, 0, zoom, fitToWidth, pageBitmaps, text, uri))
        }
    }

    private fun targetWidth(): Int {
        return if (fitToWidth && containerWidth > 0) {
            containerWidth
        } else if (containerWidth > 0) {
            (containerWidth * zoom).coerceIn(1, 1600).toInt()
        } else {
            1024
        }
    }

    private suspend fun renderPageLocked(index: Int) {
        if (pageBitmaps.containsKey(index)) return
        val pdfRenderer = renderer ?: return
        val page = pdfRenderer.openPage(index)
        val width = targetWidth()
        val height = (width * page.height / page.width).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        page.close()
        withContext(Dispatchers.Main) {
            while (pageBitmaps.size > 16) {
                val oldest = pageBitmaps.keys.first()
                pageBitmaps.remove(oldest)
            }
            pageBitmaps[index] = bitmap
            renderVersion++
        }
    }

    fun requestPageRender(pageIndex: Int) {
        viewModelScope.launch(Dispatchers.Default) { renderPageLocked(pageIndex) }
    }

    fun onContainerWidthChanged(width: Int) {
        if (containerWidth == width) return
        containerWidth = width
        renderVersion++
        pageBitmaps.values.forEach { it.recycle() }
        pageBitmaps.clear()
        val current = currentPage
        viewModelScope.launch(Dispatchers.Default) { renderPageLocked(current) }
    }

    fun onPageScrolledTo(index: Int) {
        currentPage = index
    }

    fun onZoomIn() {
        fitToWidth = false
        zoom = (zoom * 1.25f).coerceIn(0.5f, 4f)
        renderVersion++
        requestCurrentPageRender()
    }

    fun onZoomOut() {
        fitToWidth = false
        zoom = (zoom / 1.25f).coerceIn(0.5f, 4f)
        renderVersion++
        requestCurrentPageRender()
    }

    fun onFitToWidth() {
        fitToWidth = true
        zoom = 1f
        renderVersion++
        requestCurrentPageRender()
    }

    private fun requestCurrentPageRender() {
        pageBitmaps.values.forEach { it.recycle() }
        pageBitmaps.clear()
        viewModelScope.launch(Dispatchers.Default) { renderPageLocked(currentPage) }
    }

    fun onPreviousPage(pageCount: Int) {
        if (currentPage > 0) currentPage--
        requestCurrentPageRender()
    }

    fun onNextPage(pageCount: Int) {
        if (currentPage < pageCount - 1) currentPage++
        requestCurrentPageRender()
    }

    override fun onCleared() {
        closeRenderer()
        pageBitmaps.values.forEach { it.recycle() }
        pageBitmaps.clear()
        super.onCleared()
    }

    private fun closeRenderer() {
        renderer?.close()
        renderer = null
        fileDescriptor?.close()
        fileDescriptor = null
    }
}
