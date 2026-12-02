package com.pocketos.app.data.repository

import com.pocketos.app.core.database.dao.NotesDao
import com.pocketos.app.core.database.entity.FolderEntity
import com.pocketos.app.core.database.entity.TagEntity
import com.pocketos.app.data.mapper.toDomain
import com.pocketos.app.data.mapper.toEntity
import com.pocketos.app.domain.model.Folder
import com.pocketos.app.domain.model.Note
import com.pocketos.app.domain.model.Tag
import com.pocketos.app.domain.repository.NotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotesRepositoryImpl @Inject constructor(
    private val notesDao: NotesDao
) : NotesRepository {

    override fun observeNotes(
        query: String,
        folderId: String?,
        tagId: String?
    ): Flow<List<Note>> {
        val baseFlow = if (query.isBlank()) {
            notesDao.observeAllNotes()
        } else {
            notesDao.searchNotes(query.trim())
        }
        return baseFlow.map { list ->
            list.map { it.toDomain() }
                .filter { note ->
                    val matchesFolder = folderId == null || note.folderId == folderId
                    val matchesTag = tagId == null || note.tags.any { it.id == tagId }
                    matchesFolder && matchesTag
                }
        }
    }

    override fun observeNoteById(noteId: String): Flow<Note?> =
        notesDao.observeNoteById(noteId).map { it?.toDomain() }

    override suspend fun getNoteById(noteId: String): Note? =
        notesDao.getNoteById(noteId)?.toDomain()

    override suspend fun upsertNote(note: Note, tagIds: List<String>) {
        notesDao.upsertNoteWithTags(note.toEntity(), tagIds)
    }

    override suspend fun togglePin(noteId: String) {
        notesDao.togglePin(noteId, System.currentTimeMillis())
    }

    override suspend fun deleteNote(noteId: String) {
        notesDao.deleteNote(noteId)
    }

    override fun observeFolders(): Flow<List<Folder>> =
        notesDao.observeFolders().map { folders -> folders.map { it.toDomain() } }

    override suspend fun createFolder(name: String): Folder {
        val trimmed = name.trim()
        val now = System.currentTimeMillis()
        val entity = FolderEntity(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            createdAt = now,
            updatedAt = now
        )
        notesDao.upsertFolder(entity)
        return entity.toDomain()
    }

    override suspend fun renameFolder(folderId: String, name: String) {
        notesDao.renameFolder(folderId, name.trim(), System.currentTimeMillis())
    }

    override suspend fun deleteFolder(folderId: String) {
        notesDao.deleteFolder(folderId)
    }

    override fun observeTags(): Flow<List<Tag>> =
        notesDao.observeTags().map { tags -> tags.map { it.toDomain() } }

    override suspend fun createOrGetTag(name: String): Tag {
        val trimmed = name.trim()
        val existing = notesDao.getTagByName(trimmed)
        if (existing != null) return existing.toDomain()

        val entity = TagEntity(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            createdAt = System.currentTimeMillis()
        )
        notesDao.insertTag(entity)
        return entity.toDomain()
    }

    override suspend fun deleteTag(tagId: String) {
        notesDao.deleteTag(tagId)
    }
}
