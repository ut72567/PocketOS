package com.pocketos.app.domain.model

import java.util.UUID

enum class SavedItemType(val label: String) {
    LINK("Website Link"),
    SNIPPET("Text Snippet"),
    REFERENCE("Reference")
}

data class SavedItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String = "",
    val url: String? = null,
    val category: String = "General",
    val itemType: SavedItemType = SavedItemType.LINK,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
