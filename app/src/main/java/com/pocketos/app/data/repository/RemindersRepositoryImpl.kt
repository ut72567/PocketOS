package com.pocketos.app.data.repository

import com.pocketos.app.core.database.dao.RemindersDao
import com.pocketos.app.data.mapper.toDomain
import com.pocketos.app.data.mapper.toEntity
import com.pocketos.app.domain.model.Reminder
import com.pocketos.app.domain.repository.RemindersRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemindersRepositoryImpl @Inject constructor(
    private val remindersDao: RemindersDao
) : RemindersRepository {

    override fun observeReminders(): Flow<List<Reminder>> =
        remindersDao.observeReminders().map { list -> list.map { it.toDomain() } }

    override fun observeUpcomingReminders(nowMillis: Long): Flow<List<Reminder>> =
        remindersDao.observeUpcomingReminders(nowMillis).map { list -> list.map { it.toDomain() } }

    override suspend fun getReminderById(reminderId: String): Reminder? =
        remindersDao.getReminderById(reminderId)?.toDomain()

    override suspend fun getActiveReminders(): List<Reminder> =
        remindersDao.getActiveReminders().map { it.toDomain() }

    override suspend fun upsertReminder(reminder: Reminder) {
        remindersDao.upsertReminder(reminder.toEntity())
    }

    override suspend fun toggleReminderEnabled(reminderId: String) {
        val existing = remindersDao.getReminderById(reminderId) ?: return
        val updated = existing.copy(
            isEnabled = !existing.isEnabled,
            updatedAt = System.currentTimeMillis()
        )
        remindersDao.upsertReminder(updated)
    }

    override suspend fun markReminderCompleted(reminderId: String) {
        val existing = remindersDao.getReminderById(reminderId) ?: return
        remindersDao.upsertReminder(
            existing.copy(
                isCompleted = true,
                isEnabled = false,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun deleteReminder(reminderId: String) {
        remindersDao.deleteReminder(reminderId)
    }
}
