package com.pocketos.app.feature.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketos.app.core.notification.NotificationHelper
import com.pocketos.app.core.notification.ReminderScheduler
import com.pocketos.app.domain.model.Reminder
import com.pocketos.app.domain.model.RepeatInterval
import com.pocketos.app.domain.repository.RemindersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class RemindersUiState(
    val upcomingReminders: List<Reminder> = emptyList(),
    val completedReminders: List<Reminder> = emptyList(),
    val hasNotificationPermission: Boolean = true,
    val canScheduleExactAlarms: Boolean = true,
    val isLoading: Boolean = true
)

@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val remindersRepository: RemindersRepository,
    private val reminderScheduler: ReminderScheduler,
    private val notificationHelper: NotificationHelper
) : ViewModel() {

    private val permissionRefreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<RemindersUiState> = combine(
        remindersRepository.observeReminders(),
        permissionRefreshTrigger
    ) { reminders, _ ->
        val upcoming = reminders
            .filter { !it.isCompleted }
            .sortedBy { it.triggerAtMillis }
        val completed = reminders
            .filter { it.isCompleted }
            .sortedByDescending { it.updatedAt }

        RemindersUiState(
            upcomingReminders = upcoming,
            completedReminders = completed,
            hasNotificationPermission = notificationHelper.hasNotificationPermission(),
            canScheduleExactAlarms = reminderScheduler.canScheduleExactAlarms(),
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RemindersUiState()
    )

    fun refreshPermissions() {
        permissionRefreshTrigger.value += 1
    }

    fun saveReminder(
        existing: Reminder?,
        title: String,
        notes: String,
        triggerAtMillis: Long,
        repeatInterval: RepeatInterval
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        val now = System.currentTimeMillis()
        val id = existing?.id ?: UUID.randomUUID().toString()
        val reminder = Reminder(
            id = id,
            title = trimmedTitle,
            notes = notes.trim(),
            triggerAtMillis = triggerAtMillis,
            repeatInterval = repeatInterval,
            isEnabled = true,
            isCompleted = false,
            notificationId = existing?.notificationId
                ?: kotlin.math.abs(id.hashCode()).coerceAtLeast(1),
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        viewModelScope.launch {
            remindersRepository.upsertReminder(reminder)
            reminderScheduler.schedule(reminder)
        }
    }

    fun toggleEnabled(reminder: Reminder) {
        viewModelScope.launch {
            val updated = reminder.copy(
                isEnabled = !reminder.isEnabled,
                updatedAt = System.currentTimeMillis()
            )
            remindersRepository.upsertReminder(updated)
            if (updated.isEnabled && !updated.isCompleted) {
                reminderScheduler.schedule(updated)
            } else {
                reminderScheduler.cancel(updated)
            }
        }
    }

    fun markCompleted(reminder: Reminder) {
        viewModelScope.launch {
            reminderScheduler.cancel(reminder)
            notificationHelper.cancelNotification(reminder.notificationId)
            remindersRepository.markReminderCompleted(reminder.id)
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            reminderScheduler.cancel(reminder)
            notificationHelper.cancelNotification(reminder.notificationId)
            remindersRepository.deleteReminder(reminder.id)
        }
    }
}
