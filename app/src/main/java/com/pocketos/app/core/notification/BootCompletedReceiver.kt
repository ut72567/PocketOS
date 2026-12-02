package com.pocketos.app.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pocketos.app.domain.repository.RemindersRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootCompletedReceiver : BroadcastReceiver() {

    @Inject lateinit var remindersRepository: RemindersRepository
    @Inject lateinit var reminderScheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val validActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED
        )
        if (intent.action !in validActions) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val activeReminders = remindersRepository.getActiveReminders()
                val now = System.currentTimeMillis()
                activeReminders.forEach { reminder ->
                    if (reminder.triggerAtMillis > now) {
                        reminderScheduler.schedule(reminder)
                    } else {
                        val next = reminderScheduler.computeNextOccurrenceMillis(
                            reminder.triggerAtMillis,
                            reminder.repeatInterval
                        )
                        if (next != null) {
                            val updated = reminder.copy(triggerAtMillis = next, updatedAt = now)
                            remindersRepository.upsertReminder(updated)
                            reminderScheduler.schedule(updated)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
