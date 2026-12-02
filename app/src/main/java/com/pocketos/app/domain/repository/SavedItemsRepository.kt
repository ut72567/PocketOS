package com.pocketos.app.domain.repository

import com.pocketos.app.domain.model.SavedItem
import kotlinx.coroutines.flow.Flow

interface SavedItemsRepository {
    fun observeSavedItems(): Flow<List<SavedItem>>
    suspend fun getSavedItemById(itemId: String): SavedItem?
    suspend fun upsertSavedItem(item: SavedItem)
    suspend fun deleteSavedItem(itemId: String)
}
