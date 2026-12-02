package com.pocketos.app.core.common

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateTimeUtils {

    private val dateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault())
    private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.getDefault())
    private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    private val backupFileFormatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmm", Locale.US)

    fun greetingForHour(hourOfDay: Int = LocalTime.now().hour): String = when (hourOfDay) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Good night"
    }

    fun formatCurrentFullDate(): String = LocalDate.now().format(dateFormatter)

    fun formatShortDate(millis: Long): String =
        Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .format(shortDateFormatter)

    fun formatDateTime(millis: Long): String =
        Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
            .format(dateTimeFormatter)

    fun formatTime(millis: Long): String =
        Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalTime()
            .format(timeFormatter)

    fun formatBackupFilename(millis: Long = System.currentTimeMillis()): String {
        val stamp = Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
            .format(backupFileFormatter)
        return "pocketos-backup-$stamp.pocketbackup"
    }

    fun combineDateAndTimeMillis(dateMillis: Long, hour: Int, minute: Int): Long {
        val selectedDate = Instant.ofEpochMilli(dateMillis)
            .atZone(ZoneId.of("UTC"))
            .toLocalDate()
        val combined = LocalDateTime.of(selectedDate, LocalTime.of(hour, minute))
        return combined.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun isOverdue(millis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean =
        millis < nowMillis
}
