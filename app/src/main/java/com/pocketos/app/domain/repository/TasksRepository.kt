package com.pocketos.app.domain.repository

import com.pocketos.app.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TasksRepository {
    fun observeTasks(): Flow<List<Task>>
    suspend fun getTaskById(taskId: String): Task?
    suspend fun upsertTask(task: Task)
    suspend fun toggleTaskCompletion(taskId: String)
    suspend fun deleteTask(taskId: String)
}
