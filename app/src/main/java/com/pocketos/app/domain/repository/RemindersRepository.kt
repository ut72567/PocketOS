package com.pocketos.app.domain.repository

import com.pocketos.app.domain.model.Reminder
import kotlinx.coroutines.flow.Flow

interface RemindersRepository {
    fun observeReminders(): Flow<List<Reminder>>
    fun observeUpcomingReminders(nowMillis: Long = System.currentTimeMillis()): Flow<List<Reminder>>
    suspend fun getReminderById(reminderId: String): Reminder?
    suspend fun getActiveReminders(): List<Reminder>
    suspend fun upsertReminder(reminder: Reminder)
    suspend fun toggleReminderEnabled(reminderId: String)
    suspend fun markReminderCompleted(reminderId: String)
    suspend fun deleteReminder(reminderId: String)
}
