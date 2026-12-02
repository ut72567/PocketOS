package com.pocketos.app.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pocketos.app.domain.model.RepeatInterval
import com.pocketos.app.domain.repository.RemindersRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ReminderReceiver : BroadcastReceiver() {

    @Inject lateinit var remindersRepository: RemindersRepository
    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var reminderScheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderScheduler.ACTION_TRIGGER_REMINDER) return
        val reminderId = intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_ID) ?: return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val reminder = remindersRepository.getReminderById(reminderId) ?: return@launch
                if (!reminder.isEnabled || reminder.isCompleted) return@launch

                notificationHelper.showReminderNotification(reminder)

                if (reminder.repeatInterval == RepeatInterval.NONE) {
                    remindersRepository.markReminderCompleted(reminder.id)
                } else {
                    val nextTrigger = reminderScheduler.computeNextOccurrenceMillis(
                        reminder.triggerAtMillis,
                        reminder.repeatInterval
                    )
                    if (nextTrigger != null) {
                        val updated = reminder.copy(
                            triggerAtMillis = nextTrigger,
                            updatedAt = System.currentTimeMillis()
                        )
                        remindersRepository.upsertReminder(updated)
                        reminderScheduler.schedule(updated)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
