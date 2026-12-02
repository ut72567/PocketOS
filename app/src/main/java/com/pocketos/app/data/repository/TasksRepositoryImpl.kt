package com.pocketos.app.data.repository

import com.pocketos.app.core.database.dao.TasksDao
import com.pocketos.app.data.mapper.toDomain
import com.pocketos.app.data.mapper.toEntity
import com.pocketos.app.domain.model.Task
import com.pocketos.app.domain.repository.TasksRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TasksRepositoryImpl @Inject constructor(
    private val tasksDao: TasksDao
) : TasksRepository {

    override fun observeTasks(): Flow<List<Task>> =
        tasksDao.observeTasks().map { list -> list.map { it.toDomain() } }

    override suspend fun getTaskById(taskId: String): Task? =
        tasksDao.getTaskById(taskId)?.toDomain()

    override suspend fun upsertTask(task: Task) {
        tasksDao.upsertTask(task.toEntity())
    }

    override suspend fun toggleTaskCompletion(taskId: String) {
        val existing = tasksDao.getTaskById(taskId) ?: return
        val now = System.currentTimeMillis()
        val nowCompleted = !existing.isCompleted
        tasksDao.upsertTask(
            existing.copy(
                isCompleted = nowCompleted,
                completedAt = if (nowCompleted) now else null,
                updatedAt = now
            )
        )
    }

    override suspend fun deleteTask(taskId: String) {
        tasksDao.deleteTask(taskId)
    }
}
