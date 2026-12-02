package com.pocketos.app.core.backup

import kotlinx.serialization.Serializable

@Serializable
data class PocketBackupEnvelope(
    val magic: String = MAGIC_HEADER,
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val appVersionName: String,
    val appVersionCode: Int,
    val exportedAtMillis: Long,
    val encrypted: Boolean = false,
    val saltBase64: String? = null,
    val ivBase64: String? = null,
    val checksumSha256: String,
    val payload: String
) {
    companion object {
        const val MAGIC_HEADER = "POCKETOS_BACKUP"
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

@Serializable
data class BackupPayload(
    val folders: List<BackupFolder> = emptyList(),
    val tags: List<BackupTag> = emptyList(),
    val notes: List<BackupNote> = emptyList(),
    val noteTagRefs: List<BackupNoteTagRef> = emptyList(),
    val tasks: List<BackupTask> = emptyList(),
    val savedItems: List<BackupSavedItem> = emptyList(),
    val reminders: List<BackupReminder> = emptyList()
)

@Serializable
data class BackupFolder(
    val id: String,
    val name: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class BackupTag(
    val id: String,
    val name: String,
    val createdAt: Long
)

@Serializable
data class BackupNote(
    val id: String,
    val title: String,
    val content: String,
    val folderId: String? = null,
    val isPinned: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class BackupNoteTagRef(
    val noteId: String,
    val tagId: String
)

@Serializable
data class BackupTask(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val priority: String,
    val dueDateMillis: Long? = null,
    val category: String,
    val completedAt: Long? = null,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class BackupSavedItem(
    val id: String,
    val title: String,
    val content: String,
    val url: String? = null,
    val category: String,
    val itemType: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class BackupReminder(
    val id: String,
    val title: String,
    val notes: String,
    val triggerAtMillis: Long,
    val repeatInterval: String,
    val isEnabled: Boolean,
    val isCompleted: Boolean,
    val notificationId: Int,
    val createdAt: Long,
    val updatedAt: Long
)

data class BackupSummary(
    val exportedAtMillis: Long,
    val appVersionName: String,
    val schemaVersion: Int,
    val notesCount: Int,
    val foldersCount: Int,
    val tagsCount: Int,
    val tasksCount: Int,
    val savedItemsCount: Int,
    val remindersCount: Int
)

sealed interface BackupInspectionResult {
    data class Ready(
        val summary: BackupSummary,
        val payload: BackupPayload
    ) : BackupInspectionResult

    data class PasswordRequired(
        val exportedAtMillis: Long,
        val appVersionName: String
    ) : BackupInspectionResult

    data class Invalid(val reason: String) : BackupInspectionResult
}
