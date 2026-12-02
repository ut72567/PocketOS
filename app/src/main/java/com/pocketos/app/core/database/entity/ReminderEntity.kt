package com.pocketos.app.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pocketos.app.domain.model.RepeatInterval

@Entity(
    tableName = "reminders",
    indices = [Index("triggerAtMillis"), Index("isEnabled")]
)
data class ReminderEntity(
    @PrimaryKey val id: String,
    val title: String,
    val notes: String,
    val triggerAtMillis: Long,
    val repeatInterval: RepeatInterval,
    val isEnabled: Boolean,
    val isCompleted: Boolean,
    val notificationId: Int,
    val createdAt: Long,
    val updatedAt: Long
)
