package com.pocketos.app.core.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.pocketos.app.BuildConfig
import com.pocketos.app.core.database.PocketDatabase
import com.pocketos.app.core.database.entity.FolderEntity
import com.pocketos.app.core.database.entity.NoteEntity
import com.pocketos.app.core.database.entity.NoteTagCrossRef
import com.pocketos.app.core.database.entity.ReminderEntity
import com.pocketos.app.core.database.entity.SavedItemEntity
import com.pocketos.app.core.database.entity.TagEntity
import com.pocketos.app.core.database.entity.TaskEntity
import com.pocketos.app.core.notification.ReminderScheduler
import com.pocketos.app.data.mapper.toDomain
import com.pocketos.app.domain.model.RepeatInterval
import com.pocketos.app.domain.model.SavedItemType
import com.pocketos.app.domain.model.TaskPriority
import com.pocketos.app.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.nio.charset.StandardCharsets
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: PocketDatabase,
    private val reminderScheduler: ReminderScheduler,
    private val preferencesRepository: PreferencesRepository
) {

    suspend fun exportToUri(uri: Uri, password: String?): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = captureSnapshot()
            val encoded = encodeArchive(
                payload = payload,
                password = password?.takeIf { it.isNotBlank() },
                appVersionName = BuildConfig.VERSION_NAME,
                appVersionCode = BuildConfig.VERSION_CODE
            )
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(encoded.toByteArray(StandardCharsets.UTF_8))
                stream.flush()
            } ?: throw IllegalStateException("Unable to open destination file for writing.")

            val now = System.currentTimeMillis()
            preferencesRepository.setLastBackupTimestamp(now)

            BackupSummary(
                exportedAtMillis = now,
                appVersionName = BuildConfig.VERSION_NAME,
                schemaVersion = PocketBackupEnvelope.CURRENT_SCHEMA_VERSION,
                notesCount = payload.notes.size,
                foldersCount = payload.folders.size,
                tagsCount = payload.tags.size,
                tasksCount = payload.tasks.size,
                savedItemsCount = payload.savedItems.size,
                remindersCount = payload.reminders.size
            )
        }
    }

    suspend fun inspectUri(uri: Uri, password: String? = null): BackupInspectionResult = withContext(Dispatchers.IO) {
        val raw = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.readBytes().toString(StandardCharsets.UTF_8)
            } ?: return@withContext BackupInspectionResult.Invalid("Unable to open the selected backup file.")
        }.getOrElse { error ->
            return@withContext BackupInspectionResult.Invalid(
                "Could not read the selected file: ${error.localizedMessage ?: "I/O error"}"
            )
        }
        inspectRawBackup(raw, password)
    }

    suspend fun restorePayload(payload: BackupPayload): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val notesDao = database.notesDao()
            val tasksDao = database.tasksDao()
            val savedItemsDao = database.savedItemsDao()
            val remindersDao = database.remindersDao()

            // Cancel existing scheduled alarms before replacing reminders.
            remindersDao.getActiveReminders().forEach { existing ->
                reminderScheduler.cancel(existing.toDomain())
            }

            val restoredReminders = payload.reminders.map { r ->
                ReminderEntity(
                    id = r.id,
                    title = r.title,
                    notes = r.notes,
                    triggerAtMillis = r.triggerAtMillis,
                    repeatInterval = runCatching { RepeatInterval.valueOf(r.repeatInterval) }
                        .getOrDefault(RepeatInterval.NONE),
                    isEnabled = r.isEnabled,
                    isCompleted = r.isCompleted,
                    notificationId = r.notificationId,
                    createdAt = r.createdAt,
                    updatedAt = r.updatedAt
                )
            }

            database.withTransaction {
                notesDao.deleteAllCrossRefs()
                notesDao.deleteAllNotes()
                notesDao.deleteAllFolders()
                notesDao.deleteAllTags()
                tasksDao.deleteAllTasks()
                savedItemsDao.deleteAllSavedItems()
                remindersDao.deleteAllReminders()

                val folderIds = payload.folders.map { it.id }.toSet()
                notesDao.insertFolders(
                    payload.folders.map {
                        FolderEntity(it.id, it.name, it.createdAt, it.updatedAt)
                    }
                )
                val tagIds = payload.tags.map { it.id }.toSet()
                notesDao.insertTags(
                    payload.tags.map {
                        TagEntity(it.id, it.name, it.createdAt)
                    }
                )
                val noteIds = payload.notes.map { it.id }.toSet()
                notesDao.insertNotes(
                    payload.notes.map { n ->
                        NoteEntity(
                            id = n.id,
                            title = n.title,
                            content = n.content,
                            folderId = n.folderId?.takeIf { it in folderIds },
                            isPinned = n.isPinned,
                            createdAt = n.createdAt,
                            updatedAt = n.updatedAt
                        )
                    }
                )
                notesDao.insertNoteTagCrossRefs(
                    payload.noteTagRefs
                        .filter { it.noteId in noteIds && it.tagId in tagIds }
                        .map { NoteTagCrossRef(it.noteId, it.tagId) }
                )
                tasksDao.insertTasks(
                    payload.tasks.map { t ->
                        TaskEntity(
                            id = t.id,
                            title = t.title,
                            description = t.description,
                            isCompleted = t.isCompleted,
                            priority = runCatching { TaskPriority.valueOf(t.priority) }
                                .getOrDefault(TaskPriority.MEDIUM),
                            dueDateMillis = t.dueDateMillis,
                            category = t.category,
                            completedAt = t.completedAt,
                            createdAt = t.createdAt,
                            updatedAt = t.updatedAt
                        )
                    }
                )
                savedItemsDao.insertSavedItems(
                    payload.savedItems.map { s ->
                        SavedItemEntity(
                            id = s.id,
                            title = s.title,
                            content = s.content,
                            url = s.url,
                            category = s.category,
                            itemType = runCatching { SavedItemType.valueOf(s.itemType) }
                                .getOrDefault(SavedItemType.LINK),
                            createdAt = s.createdAt,
                            updatedAt = s.updatedAt
                        )
                    }
                )
                remindersDao.insertReminders(restoredReminders)
            }

            // Reschedule active future reminders.
            val now = System.currentTimeMillis()
            restoredReminders
                .map { it.toDomain() }
                .filter { it.isEnabled && !it.isCompleted }
                .forEach { reminder ->
                    if (reminder.triggerAtMillis > now || reminder.repeatInterval != RepeatInterval.NONE) {
                        val target = if (reminder.triggerAtMillis <= now) {
                            val next = reminderScheduler.computeNextOccurrenceMillis(
                                reminder.triggerAtMillis,
                                reminder.repeatInterval
                            )
                            if (next != null) reminder.copy(triggerAtMillis = next) else reminder
                        } else {
                            reminder
                        }
                        reminderScheduler.schedule(target)
                    }
                }

            BackupSummary(
                exportedAtMillis = System.currentTimeMillis(),
                appVersionName = BuildConfig.VERSION_NAME,
                schemaVersion = PocketBackupEnvelope.CURRENT_SCHEMA_VERSION,
                notesCount = payload.notes.size,
                foldersCount = payload.folders.size,
                tagsCount = payload.tags.size,
                tasksCount = payload.tasks.size,
                savedItemsCount = payload.savedItems.size,
                remindersCount = payload.reminders.size
            )
        }
    }

    private suspend fun captureSnapshot(): BackupPayload {
        val notesDao = database.notesDao()
        val tasksDao = database.tasksDao()
        val savedItemsDao = database.savedItemsDao()
        val remindersDao = database.remindersDao()

        return BackupPayload(
            folders = notesDao.getAllFoldersRaw().map {
                BackupFolder(it.id, it.name, it.createdAt, it.updatedAt)
            },
            tags = notesDao.getAllTagsRaw().map {
                BackupTag(it.id, it.name, it.createdAt)
            },
            notes = notesDao.getAllNotesRaw().map {
                BackupNote(it.id, it.title, it.content, it.folderId, it.isPinned, it.createdAt, it.updatedAt)
            },
            noteTagRefs = notesDao.getAllCrossRefsRaw().map {
                BackupNoteTagRef(it.noteId, it.tagId)
            },
            tasks = tasksDao.getAllTasksRaw().map {
                BackupTask(
                    id = it.id,
                    title = it.title,
                    description = it.description,
                    isCompleted = it.isCompleted,
                    priority = it.priority.name,
                    dueDateMillis = it.dueDateMillis,
                    category = it.category,
                    completedAt = it.completedAt,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            },
            savedItems = savedItemsDao.getAllSavedItemsRaw().map {
                BackupSavedItem(
                    id = it.id,
                    title = it.title,
                    content = it.content,
                    url = it.url,
                    category = it.category,
                    itemType = it.itemType.name,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            },
            reminders = remindersDao.getAllRemindersRaw().map {
                BackupReminder(
                    id = it.id,
                    title = it.title,
                    notes = it.notes,
                    triggerAtMillis = it.triggerAtMillis,
                    repeatInterval = it.repeatInterval.name,
                    isEnabled = it.isEnabled,
                    isCompleted = it.isCompleted,
                    notificationId = it.notificationId,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            }
        )
    }

    companion object {
        private val json = Json {
            ignoreUnknownKeys = true
            prettyPrint = true
            encodeDefaults = true
        }

        fun encodeArchive(
            payload: BackupPayload,
            password: String? = null,
            appVersionName: String = "1.0.0",
            appVersionCode: Int = 1,
            exportedAtMillis: Long = System.currentTimeMillis()
        ): String {
            val payloadJson = json.encodeToString(payload)
            val checksum = BackupCrypto.sha256Hex(payloadJson)
            val envelope = if (!password.isNullOrEmpty()) {
                val encrypted = BackupCrypto.encrypt(payloadJson, password)
                PocketBackupEnvelope(
                    appVersionName = appVersionName,
                    appVersionCode = appVersionCode,
                    exportedAtMillis = exportedAtMillis,
                    encrypted = true,
                    saltBase64 = encrypted.saltBase64,
                    ivBase64 = encrypted.ivBase64,
                    checksumSha256 = checksum,
                    payload = encrypted.cipherBase64
                )
            } else {
                PocketBackupEnvelope(
                    appVersionName = appVersionName,
                    appVersionCode = appVersionCode,
                    exportedAtMillis = exportedAtMillis,
                    encrypted = false,
                    checksumSha256 = checksum,
                    payload = payloadJson
                )
            }
            return json.encodeToString(envelope)
        }

        fun inspectRawBackup(raw: String, password: String? = null): BackupInspectionResult {
            if (raw.isBlank()) {
                return BackupInspectionResult.Invalid("The selected backup file is empty.")
            }

            val envelope = runCatching {
                json.decodeFromString<PocketBackupEnvelope>(raw)
            }.getOrElse {
                return BackupInspectionResult.Invalid(
                    "Invalid backup format. Please choose a valid .pocketbackup file."
                )
            }

            if (envelope.magic != PocketBackupEnvelope.MAGIC_HEADER) {
                return BackupInspectionResult.Invalid("This file is not a valid PocketOS backup.")
            }
            if (envelope.schemaVersion < 1 || envelope.schemaVersion > PocketBackupEnvelope.CURRENT_SCHEMA_VERSION) {
                return BackupInspectionResult.Invalid(
                    "Backup schema version ${envelope.schemaVersion} is not supported by this version of PocketOS."
                )
            }

            val payloadJson = if (envelope.encrypted) {
                if (password.isNullOrEmpty()) {
                    return BackupInspectionResult.PasswordRequired(
                        exportedAtMillis = envelope.exportedAtMillis,
                        appVersionName = envelope.appVersionName
                    )
                }
                val salt = envelope.saltBase64
                val iv = envelope.ivBase64
                if (salt.isNullOrBlank() || iv.isNullOrBlank()) {
                    return BackupInspectionResult.Invalid("Encrypted backup metadata is incomplete.")
                }
                val decrypted = BackupCrypto.decrypt(envelope.payload, salt, iv, password)
                decrypted.getOrElse { error ->
                    return BackupInspectionResult.Invalid(
                        error.message ?: "Unable to decrypt backup."
                    )
                }
            } else {
                envelope.payload
            }

            val actualChecksum = BackupCrypto.sha256Hex(payloadJson)
            if (!actualChecksum.equals(envelope.checksumSha256, ignoreCase = true)) {
                return BackupInspectionResult.Invalid(
                    "Backup integrity check failed. The file may be corrupted or modified."
                )
            }

            val payload = runCatching {
                json.decodeFromString<BackupPayload>(payloadJson)
            }.getOrElse {
                return BackupInspectionResult.Invalid("Backup data payload is corrupted.")
            }

            val summary = BackupSummary(
                exportedAtMillis = envelope.exportedAtMillis,
                appVersionName = envelope.appVersionName,
                schemaVersion = envelope.schemaVersion,
                notesCount = payload.notes.size,
                foldersCount = payload.folders.size,
                tagsCount = payload.tags.size,
                tasksCount = payload.tasks.size,
                savedItemsCount = payload.savedItems.size,
                remindersCount = payload.reminders.size
            )
            return BackupInspectionResult.Ready(summary, payload)
        }
    }
}
