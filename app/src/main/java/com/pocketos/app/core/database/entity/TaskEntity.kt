package com.pocketos.app.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pocketos.app.domain.model.TaskPriority

@Entity(
    tableName = "tasks",
    indices = [Index("isCompleted"), Index("updatedAt")]
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val priority: TaskPriority,
    val dueDateMillis: Long?,
    val category: String,
    val completedAt: Long?,
    val createdAt: Long,
    val updatedAt: Long
)
