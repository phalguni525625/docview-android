package com.example.docview.model

data class RecentDocument(
    val uri: String,
    val displayName: String,
    val addedAt: Long,
    val mimeType: String?,
    val size: Long?,
) {
    fun toStorageLine(): String =
        listOf(uri, displayName, addedAt.toString(), mimeType.orEmpty(), size?.toString().orEmpty()).joinToString("\u0001")

    companion object {
        fun fromStorageLine(line: String): RecentDocument? {
            val parts = line.split("\u0001").toTypedArray()
            if (parts.size != 5) return null
            return RecentDocument(
                uri = parts[0],
                displayName = parts[1],
                addedAt = parts[2].toLongOrNull() ?: 0,
                mimeType = parts[3].takeIf { it.isNotEmpty() },
                size = parts[4].toLongOrNull()
            )
        }
    }
}
