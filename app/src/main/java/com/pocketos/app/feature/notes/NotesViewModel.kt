package com.pocketos.app.feature.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketos.app.domain.model.Folder
import com.pocketos.app.domain.model.Note
import com.pocketos.app.domain.model.Tag
import com.pocketos.app.domain.repository.NotesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotesUiState(
    val query: String = "",
    val selectedFolderId: String? = null,
    val selectedTagId: String? = null,
    val notes: List<Note> = emptyList(),
    val folders: List<Folder> = emptyList(),
    val tags: List<Tag> = emptyList(),
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NotesViewModel @Inject constructor(
    private val notesRepository: NotesRepository
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val selectedFolderIdFlow = MutableStateFlow<String?>(null)
    private val selectedTagIdFlow = MutableStateFlow<String?>(null)

    private val filteredNotesFlow = combine(
        queryFlow,
        selectedFolderIdFlow,
        selectedTagIdFlow
    ) { query, folderId, tagId ->
        Triple(query, folderId, tagId)
    }.flatMapLatest { (query, folderId, tagId) ->
        notesRepository.observeNotes(query = query, folderId = folderId, tagId = tagId)
    }

    val uiState: StateFlow<NotesUiState> = combine(
        queryFlow,
        selectedFolderIdFlow,
        selectedTagIdFlow,
        filteredNotesFlow,
        notesRepository.observeFolders(),
        notesRepository.observeTags()
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        NotesUiState(
            query = values[0] as String,
            selectedFolderId = values[1] as String?,
            selectedTagId = values[2] as String?,
            notes = values[3] as List<Note>,
            folders = values[4] as List<Folder>,
            tags = values[5] as List<Tag>,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotesUiState()
    )

    fun onQueryChange(query: String) {
        queryFlow.value = query
    }

    fun onSelectFolder(folderId: String?) {
        selectedFolderIdFlow.value = folderId
    }

    fun onSelectTag(tagId: String?) {
        selectedTagIdFlow.value = if (selectedTagIdFlow.value == tagId) null else tagId
    }

    fun togglePin(noteId: String) {
        viewModelScope.launch {
            notesRepository.togglePin(noteId)
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            notesRepository.deleteNote(noteId)
        }
    }

    fun createFolder(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            notesRepository.createFolder(trimmed)
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            if (selectedFolderIdFlow.value == folderId) {
                selectedFolderIdFlow.value = null
            }
            notesRepository.deleteFolder(folderId)
        }
    }
}
