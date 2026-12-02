package com.pocketos.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pocketos.app.core.database.entity.SavedItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedItemsDao {

    @Query("SELECT * FROM saved_items ORDER BY updatedAt DESC")
    fun observeSavedItems(): Flow<List<SavedItemEntity>>

    @Query("SELECT * FROM saved_items WHERE id = :itemId")
    suspend fun getSavedItemById(itemId: String): SavedItemEntity?

    @Query(
        """
        SELECT * FROM saved_items
        WHERE title LIKE '%' || :query || '%'
           OR content LIKE '%' || :query || '%'
           OR url LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
        ORDER BY updatedAt DESC
        """
    )
    fun searchSavedItems(query: String): Flow<List<SavedItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedItem(item: SavedItemEntity)

    @Query("DELETE FROM saved_items WHERE id = :itemId")
    suspend fun deleteSavedItem(itemId: String)

    @Query("SELECT * FROM saved_items")
    suspend fun getAllSavedItemsRaw(): List<SavedItemEntity>

    @Query("DELETE FROM saved_items")
    suspend fun deleteAllSavedItems()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedItems(items: List<SavedItemEntity>)
}
