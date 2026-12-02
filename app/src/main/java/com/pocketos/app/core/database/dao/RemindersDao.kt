package com.pocketos.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pocketos.app.core.database.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RemindersDao {

    @Query("SELECT * FROM reminders ORDER BY isCompleted ASC, triggerAtMillis ASC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Query(
        """
        SELECT * FROM reminders
        WHERE isEnabled = 1 AND isCompleted = 0 AND triggerAtMillis >= :nowMillis
        ORDER BY triggerAtMillis ASC
        """
    )
    fun observeUpcomingReminders(nowMillis: Long): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE id = :reminderId")
    suspend fun getReminderById(reminderId: String): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE isEnabled = 1 AND isCompleted = 0")
    suspend fun getActiveReminders(): List<ReminderEntity>

    @Query(
        """
        SELECT * FROM reminders
        WHERE title LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%'
        ORDER BY isCompleted ASC, triggerAtMillis ASC
        """
    )
    fun searchReminders(query: String): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :reminderId")
    suspend fun deleteReminder(reminderId: String)

    @Query("SELECT * FROM reminders")
    suspend fun getAllRemindersRaw(): List<ReminderEntity>

    @Query("DELETE FROM reminders")
    suspend fun deleteAllReminders()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(reminders: List<ReminderEntity>)
}
