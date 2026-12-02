package com.pocketos.app.core.notification

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.pocketos.app.domain.model.Reminder
import com.pocketos.app.domain.model.RepeatInterval
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val alarmManager: AlarmManager?
        get() = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        val am = alarmManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun schedule(reminder: Reminder) {
        val am = alarmManager ?: return
        if (!reminder.isEnabled || reminder.isCompleted) {
            cancel(reminder)
            return
        }

        val now = System.currentTimeMillis()
        val triggerAt = if (reminder.triggerAtMillis <= now) {
            // If a one-time reminder was scheduled slightly in the past or just edited,
            // fire shortly so user feedback isn't silently dropped.
            now + 5_000L
        } else {
            reminder.triggerAtMillis
        }

        val pendingIntent = buildPendingIntent(reminder)
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
        if (canExact) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    fun cancel(reminder: Reminder) {
        val am = alarmManager ?: return
        am.cancel(buildPendingIntent(reminder))
    }

    fun computeNextOccurrenceMillis(currentTriggerMillis: Long, repeatInterval: RepeatInterval): Long? {
        if (repeatInterval == RepeatInterval.NONE) return null
        val zone = ZoneId.systemDefault()
        var next = Instant.ofEpochMilli(currentTriggerMillis).atZone(zone)
        val now = Instant.now().atZone(zone)
        do {
            next = when (repeatInterval) {
                RepeatInterval.DAILY -> next.plusDays(1)
                RepeatInterval.WEEKLY -> next.plusWeeks(1)
                RepeatInterval.NONE -> return null
            }
        } while (!next.isAfter(now))
        return next.toInstant().toEpochMilli()
    }

    private fun buildPendingIntent(reminder: Reminder): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_TRIGGER_REMINDER
            putExtra(NotificationHelper.EXTRA_REMINDER_ID, reminder.id)
        }
        return PendingIntent.getBroadcast(
            context,
            reminder.notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val ACTION_TRIGGER_REMINDER = "com.pocketos.app.ACTION_TRIGGER_REMINDER"
    }
}
