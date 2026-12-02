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
class ReminderActionReceiver : BroadcastReceiver() {

    @Inject lateinit var remindersRepository: RemindersRepository
    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var reminderScheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != NotificationHelper.ACTION_MARK_REMINDER_DONE) return
        val reminderId = intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_ID) ?: return
        val notificationId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, -1)

        if (notificationId != -1) {
            notificationHelper.cancelNotification(notificationId)
        }

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val reminder = remindersRepository.getReminderById(reminderId)
                if (reminder != null) {
                    reminderScheduler.cancel(reminder)
                    remindersRepository.markReminderCompleted(reminderId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
