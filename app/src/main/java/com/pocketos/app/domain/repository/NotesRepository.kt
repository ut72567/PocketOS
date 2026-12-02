package com.pocketos.app.domain.repository

import com.pocketos.app.domain.model.Folder
import com.pocketos.app.domain.model.Note
import com.pocketos.app.domain.model.Tag
import kotlinx.coroutines.flow.Flow

interface NotesRepository {
    fun observeNotes(query: String = "", folderId: String? = null, tagId: String? = null): Flow<List<Note>>
    fun observeNoteById(noteId: String): Flow<Note?>
    suspend fun getNoteById(noteId: String): Note?
    suspend fun upsertNote(note: Note, tagIds: List<String> = note.tags.map { it.id })
    suspend fun togglePin(noteId: String)
    suspend fun deleteNote(noteId: String)

    fun observeFolders(): Flow<List<Folder>>
    suspend fun createFolder(name: String): Folder
    suspend fun renameFolder(folderId: String, name: String)
    suspend fun deleteFolder(folderId: String)

    fun observeTags(): Flow<List<Tag>>
    suspend fun createOrGetTag(name: String): Tag
    suspend fun deleteTag(tagId: String)
}
