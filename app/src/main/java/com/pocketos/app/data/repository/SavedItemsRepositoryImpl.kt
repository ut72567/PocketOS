package com.pocketos.app.data.repository

import com.pocketos.app.core.database.dao.SavedItemsDao
import com.pocketos.app.data.mapper.toDomain
import com.pocketos.app.data.mapper.toEntity
import com.pocketos.app.domain.model.SavedItem
import com.pocketos.app.domain.repository.SavedItemsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavedItemsRepositoryImpl @Inject constructor(
    private val savedItemsDao: SavedItemsDao
) : SavedItemsRepository {

    override fun observeSavedItems(): Flow<List<SavedItem>> =
        savedItemsDao.observeSavedItems().map { list -> list.map { it.toDomain() } }

    override suspend fun getSavedItemById(itemId: String): SavedItem? =
        savedItemsDao.getSavedItemById(itemId)?.toDomain()

    override suspend fun upsertSavedItem(item: SavedItem) {
        savedItemsDao.upsertSavedItem(item.toEntity())
    }

    override suspend fun deleteSavedItem(itemId: String) {
        savedItemsDao.deleteSavedItem(itemId)
    }
}
