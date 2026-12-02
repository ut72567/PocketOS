package com.pocketos.app.data.repository

import com.pocketos.app.core.database.dao.NotesDao
import com.pocketos.app.core.database.dao.RemindersDao
import com.pocketos.app.core.database.dao.SavedItemsDao
import com.pocketos.app.core.database.dao.TasksDao
import com.pocketos.app.data.mapper.toDomain
import com.pocketos.app.domain.model.GlobalSearchResults
import com.pocketos.app.domain.repository.SearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepositoryImpl @Inject constructor(
    private val notesDao: NotesDao,
    private val tasksDao: TasksDao,
    private val savedItemsDao: SavedItemsDao,
    private val remindersDao: RemindersDao
) : SearchRepository {

    override fun searchAll(query: String): Flow<GlobalSearchResults> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return flowOf(GlobalSearchResults())
        }
        return combine(
            notesDao.searchNotes(trimmed),
            tasksDao.searchTasks(trimmed),
            savedItemsDao.searchSavedItems(trimmed),
            remindersDao.searchReminders(trimmed)
        ) { notes, tasks, savedItems, reminders ->
            GlobalSearchResults(
                notes = notes.map { it.toDomain() },
                tasks = tasks.map { it.toDomain() },
                savedItems = savedItems.map { it.toDomain() },
                reminders = reminders.map { it.toDomain() }
            )
        }
    }
}
