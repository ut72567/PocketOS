package com.pocketos.app.data.mapper

import com.pocketos.app.core.database.entity.FolderEntity
import com.pocketos.app.core.database.entity.NoteEntity
import com.pocketos.app.core.database.entity.NoteWithFolderAndTags
import com.pocketos.app.core.database.entity.ReminderEntity
import com.pocketos.app.core.database.entity.SavedItemEntity
import com.pocketos.app.core.database.entity.TagEntity
import com.pocketos.app.core.database.entity.TaskEntity
import com.pocketos.app.domain.model.Folder
import com.pocketos.app.domain.model.Note
import com.pocketos.app.domain.model.Reminder
import com.pocketos.app.domain.model.SavedItem
import com.pocketos.app.domain.model.Tag
import com.pocketos.app.domain.model.Task

fun FolderEntity.toDomain() = Folder(
    id = id,
    name = name,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Folder.toEntity() = FolderEntity(
    id = id,
    name = name,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun TagEntity.toDomain() = Tag(
    id = id,
    name = name,
    createdAt = createdAt
)

fun Tag.toEntity() = TagEntity(
    id = id,
    name = name,
    createdAt = createdAt
)

fun NoteWithFolderAndTags.toDomain() = Note(
    id = note.id,
    title = note.title,
    content = note.content,
    folderId = note.folderId,
    folderName = folder?.name,
    tags = tags.map { it.toDomain() }.sortedBy { it.name.lowercase() },
    isPinned = note.isPinned,
    createdAt = note.createdAt,
    updatedAt = note.updatedAt
)

fun Note.toEntity() = NoteEntity(
    id = id,
    title = title,
    content = content,
    folderId = folderId,
    isPinned = isPinned,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun TaskEntity.toDomain() = Task(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    priority = priority,
    dueDateMillis = dueDateMillis,
    category = category,
    completedAt = completedAt,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Task.toEntity() = TaskEntity(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    priority = priority,
    dueDateMillis = dueDateMillis,
    category = category,
    completedAt = completedAt,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun SavedItemEntity.toDomain() = SavedItem(
    id = id,
    title = title,
    content = content,
    url = url,
    category = category,
    itemType = itemType,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun SavedItem.toEntity() = SavedItemEntity(
    id = id,
    title = title,
    content = content,
    url = url,
    category = category,
    itemType = itemType,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ReminderEntity.toDomain() = Reminder(
    id = id,
    title = title,
    notes = notes,
    triggerAtMillis = triggerAtMillis,
    repeatInterval = repeatInterval,
    isEnabled = isEnabled,
    isCompleted = isCompleted,
    notificationId = notificationId,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Reminder.toEntity() = ReminderEntity(
    id = id,
    title = title,
    notes = notes,
    triggerAtMillis = triggerAtMillis,
    repeatInterval = repeatInterval,
    isEnabled = isEnabled,
    isCompleted = isCompleted,
    notificationId = notificationId,
    createdAt = createdAt,
    updatedAt = updatedAt
)
