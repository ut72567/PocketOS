package com.pocketos.app.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DateTimeUtilsTest {

    @Test
    fun greetingForHour_coversAllDayPeriods() {
        assertEquals("Good morning", DateTimeUtils.greetingForHour(8))
        assertEquals("Good afternoon", DateTimeUtils.greetingForHour(14))
        assertEquals("Good evening", DateTimeUtils.greetingForHour(19))
        assertEquals("Good night", DateTimeUtils.greetingForHour(23))
        assertEquals("Good night", DateTimeUtils.greetingForHour(2))
    }

    @Test
    fun backupFilename_usesPocketBackupExtension() {
        val filename = DateTimeUtils.formatBackupFilename(1_700_000_000_000L)
        assertTrue(filename.startsWith("pocketos-backup-"))
        assertTrue(filename.endsWith(".pocketbackup"))
    }

    @Test
    fun isOverdue_comparesAgainstCurrentMillis() {
        assertTrue(DateTimeUtils.isOverdue(1000L, nowMillis = 2000L))
        assertFalse(DateTimeUtils.isOverdue(3000L, nowMillis = 2000L))
    }
}
