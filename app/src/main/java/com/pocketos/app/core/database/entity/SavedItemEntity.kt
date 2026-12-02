package com.pocketos.app.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pocketos.app.domain.model.SavedItemType

@Entity(
    tableName = "saved_items",
    indices = [Index("category"), Index("updatedAt")]
)
data class SavedItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val url: String?,
    val category: String,
    val itemType: SavedItemType,
    val createdAt: Long,
    val updatedAt: Long
)
