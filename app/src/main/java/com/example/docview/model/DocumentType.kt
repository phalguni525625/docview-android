package com.example.docview.model

import android.content.Context
import android.net.Uri

object DocumentType {
    enum class Kind { PDF, TEXT, MARKDOWN, IMAGE, OFFICE, UNSUPPORTED }

    data class Info(val kind: Kind, val mimeType: String?, val displayName: String)

    private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "bmp", "gif")
    private val TEXT_EXTENSIONS = setOf("txt", "md", "markdown", "log", "csv", "ini", "json", "xml", "html", "htm")
    private val OFFICE_EXTENSIONS = setOf("doc", "docx", "xls", "xlsx", "ppt", "pptx")

    fun detect(uri: Uri, context: Context? = null): Info {
        val mime = context?.contentResolver?.getType(uri)
        val extension = uri.lastPathSegment?.substringAfterLast('.')?.lowercase()
        return when {
            mime != null -> detectByMime(mime, extension)
            extension != null -> detectByExtension(extension)
            else -> Info(Kind.UNSUPPORTED, mime, "Unknown document")
        }
    }

    private fun detectByMime(mime: String, extension: String?): Info = when {
        mime == "application/pdf" -> Info(Kind.PDF, mime, "PDF document")
        mime.startsWith("text/") || mime == "application/json" || mime == "application/xml" || mime == "application/javascript" -> {
            val kind = if (extension == "md" || extension == "markdown") Kind.MARKDOWN else Kind.TEXT
            Info(kind, mime, "${kind.name.lowercase()} document")
        }
        mime.startsWith("image/") -> Info(Kind.IMAGE, mime, "Image")
        mime.startsWith("application/vnd.") || mime.contains("word", ignoreCase = true) || mime.contains("excel", ignoreCase = true) || mime.contains("powerpoint", ignoreCase = true) -> Info(Kind.OFFICE, mime, "Office document")
        else -> Info(Kind.UNSUPPORTED, mime, "Unknown document")
    }

    private fun detectByExtension(extension: String): Info = when (extension) {
        "pdf" -> Info(Kind.PDF, "application/pdf", "PDF document")
        "md", "markdown" -> Info(Kind.MARKDOWN, "text/markdown", "Markdown document")
        in TEXT_EXTENSIONS -> Info(Kind.TEXT, "text/plain", "Text document")
        in IMAGE_EXTENSIONS -> Info(Kind.IMAGE, null, "Image")
        in OFFICE_EXTENSIONS -> Info(Kind.OFFICE, null, "Office document")
        else -> Info(Kind.UNSUPPORTED, null, "Unknown document")
    }

    fun isNativelySupported(kind: Kind) = kind != Kind.UNSUPPORTED && kind != Kind.OFFICE
}
