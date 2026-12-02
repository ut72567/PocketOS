package com.pocketos.app.core.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupArchiveTest {

    private fun samplePayload(): BackupPayload = BackupPayload(
        folders = listOf(BackupFolder("f1", "Work", 1000L, 1000L)),
        tags = listOf(BackupTag("t1", "important", 1000L)),
        notes = listOf(BackupNote("n1", "Project Plan", "Outline details", "f1", true, 1000L, 2000L)),
        noteTagRefs = listOf(BackupNoteTagRef("n1", "t1")),
        tasks = listOf(BackupTask("tk1", "Write tests", "Unit + UI", false, "HIGH", null, "Dev", null, 1000L, 1500L)),
        savedItems = listOf(BackupSavedItem("s1", "XNEON", "Store link", "https://xneon.store", "Links", "LINK", 1000L, 1000L)),
        reminders = listOf(BackupReminder("r1", "Standup", "Daily sync", 9999999999999L, "DAILY", true, false, 42, 1000L, 1000L))
    )

    @Test
    fun unencryptedArchive_roundTripsAndValidatesCounts() {
        val payload = samplePayload()
        val encoded = BackupManager.encodeArchive(payload, password = null, appVersionName = "1.0.0", appVersionCode = 1)
        val result = BackupManager.inspectRawBackup(encoded)

        assertTrue(result is BackupInspectionResult.Ready)
        val ready = result as BackupInspectionResult.Ready
        assertEquals(1, ready.summary.notesCount)
        assertEquals(1, ready.summary.foldersCount)
        assertEquals(1, ready.summary.tagsCount)
        assertEquals(1, ready.summary.tasksCount)
        assertEquals(1, ready.summary.savedItemsCount)
        assertEquals(1, ready.summary.remindersCount)
        assertEquals("Project Plan", ready.payload.notes.first().title)
    }

    @Test
    fun encryptedArchive_requiresPasswordAndDecryptsWithCorrectPassword() {
        val payload = samplePayload()
        val encoded = BackupManager.encodeArchive(payload, password = "secret-password")

        val noPasswordResult = BackupManager.inspectRawBackup(encoded, password = null)
        assertTrue(noPasswordResult is BackupInspectionResult.PasswordRequired)

        val wrongPasswordResult = BackupManager.inspectRawBackup(encoded, password = "wrong-password")
        assertTrue(wrongPasswordResult is BackupInspectionResult.Invalid)

        val validResult = BackupManager.inspectRawBackup(encoded, password = "secret-password")
        assertTrue(validResult is BackupInspectionResult.Ready)
        val ready = validResult as BackupInspectionResult.Ready
        assertEquals("Write tests", ready.payload.tasks.first().title)
    }

    @Test
    fun tamperedArchive_failsIntegrityChecksum() {
        val payload = samplePayload()
        val encoded = BackupManager.encodeArchive(payload, password = null)
        val tampered = encoded.replace("Project Plan", "Tampered Plan")

        val result = BackupManager.inspectRawBackup(tampered)
        assertTrue(result is BackupInspectionResult.Invalid)
    }

    @Test
    fun invalidOrUnsupportedBackup_isRejectedGracefully() {
        assertTrue(BackupManager.inspectRawBackup("") is BackupInspectionResult.Invalid)
        assertTrue(BackupManager.inspectRawBackup("{not json") is BackupInspectionResult.Invalid)
        assertTrue(
            BackupManager.inspectRawBackup(
                """{"magic":"OTHER","schemaVersion":1,"appVersionName":"1.0","appVersionCode":1,"exportedAtMillis":1,"checksumSha256":"abc","payload":"{}"}"""
            ) is BackupInspectionResult.Invalid
        )
        assertTrue(
            BackupManager.inspectRawBackup(
                """{"magic":"POCKETOS_BACKUP","schemaVersion":99,"appVersionName":"1.0","appVersionCode":1,"exportedAtMillis":1,"checksumSha256":"abc","payload":"{}"}"""
            ) is BackupInspectionResult.Invalid
        )
    }
}
