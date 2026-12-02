package com.pocketos.app.domain.model

import java.util.UUID
import kotlin.math.absoluteValue

enum class RepeatInterval(val label: String) {
    NONE("One-time"),
    DAILY("Daily"),
    WEEKLY("Weekly")
}

data class Reminder(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val notes: String = "",
    val triggerAtMillis: Long,
    val repeatInterval: RepeatInterval = RepeatInterval.NONE,
    val isEnabled: Boolean = true,
    val isCompleted: Boolean = false,
    val notificationId: Int = id.hashCode().absoluteValue.coerceAtLeast(1),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
