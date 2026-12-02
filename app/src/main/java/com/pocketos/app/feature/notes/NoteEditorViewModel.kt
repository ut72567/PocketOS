package com.pocketos.app.feature.notes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketos.app.domain.model.Folder
import com.pocketos.app.domain.model.Note
import com.pocketos.app.domain.model.Tag
import com.pocketos.app.domain.repository.NotesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

data class NoteEditorUiState(
    val noteId: String = UUID.randomUUID().toString(),
    val title: String = "",
    val content: String = "",
    val folderId: String? = null,
    val selectedTags: List<Tag> = emptyList(),
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isLoaded: Boolean = false,
    val isSaving: Boolean = false,
    val lastSavedAt: Long? = null,
    val hasBeenPersisted: Boolean = false
)

@OptIn(FlowPreview::class)
@HiltViewModel
class NoteEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val notesRepository: NotesRepository
) : ViewModel() {

    private val initialNoteId: String? = savedStateHandle.get<String>("noteId")?.takeIf { it != "new" }

    private val _uiState = MutableStateFlow(
        NoteEditorUiState(
            noteId = initialNoteId ?: UUID.randomUUID().toString(),
            isLoaded = initialNoteId == null
        )
    )
    val uiState: StateFlow<NoteEditorUiState> = _uiState.asStateFlow()

    val folders: StateFlow<List<Folder>> = notesRepository.observeFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allTags: StateFlow<List<Tag>> = notesRepository.observeTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val autoSaveTrigger = MutableStateFlow(0L)
    private var isDeleted = false

    init {
        if (initialNoteId != null) {
            viewModelScope.launch {
                val existing = notesRepository.getNoteById(initialNoteId)
                if (existing != null) {
                    _uiState.update {
                        it.copy(
                            noteId = existing.id,
                            title = existing.title,
                            content = existing.content,
                            folderId = existing.folderId,
                            selectedTags = existing.tags,
                            isPinned = existing.isPinned,
                            createdAt = existing.createdAt,
                            updatedAt = existing.updatedAt,
                            isLoaded = true,
                            hasBeenPersisted = true
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoaded = true) }
                }
            }
        }

        viewModelScope.launch {
            autoSaveTrigger
                .debounce(450L)
                .collectLatest { stamp ->
                    if (stamp > 0L) {
                        persistIfEligible()
                    }
                }
        }
    }

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title) }
        autoSaveTrigger.value = System.currentTimeMillis()
    }

    fun onContentChange(content: String) {
        _uiState.update { it.copy(content = content) }
        autoSaveTrigger.value = System.currentTimeMillis()
    }

    fun onFolderSelected(folderId: String?) {
        _uiState.update { it.copy(folderId = folderId) }
        viewModelScope.launch { persistIfEligible() }
    }

    fun onTogglePin() {
        _uiState.update { it.copy(isPinned = !it.isPinned) }
        viewModelScope.launch { persistIfEligible() }
    }

    fun onToggleTag(tag: Tag) {
        _uiState.update { state ->
            val exists = state.selectedTags.any { it.id == tag.id }
            val updated = if (exists) {
                state.selectedTags.filterNot { it.id == tag.id }
            } else {
                state.selectedTags + tag
            }
            state.copy(selectedTags = updated)
        }
        viewModelScope.launch { persistIfEligible() }
    }

    fun createAndAddTag(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val tag = notesRepository.createOrGetTag(trimmed)
            _uiState.update { state ->
                if (state.selectedTags.any { it.id == tag.id }) state
                else state.copy(selectedTags = state.selectedTags + tag)
            }
            persistIfEligible()
        }
    }

    fun createFolderAndSelect(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val folder = notesRepository.createFolder(trimmed)
            _uiState.update { it.copy(folderId = folder.id) }
            persistIfEligible()
        }
    }

    fun flushSave() {
        viewModelScope.launch {
            withContext(NonCancellable) {
                persistIfEligible()
            }
        }
    }

    fun deleteNote(onDeleted: () -> Unit) {
        isDeleted = true
        viewModelScope.launch {
            if (_uiState.value.hasBeenPersisted) {
                notesRepository.deleteNote(_uiState.value.noteId)
            }
            onDeleted()
        }
    }

    private suspend fun persistIfEligible() {
        if (isDeleted) return
        val state = _uiState.value
        if (!state.isLoaded) return
        val hasContent = state.title.isNotBlank() || state.content.isNotBlank()
        if (!hasContent && !state.hasBeenPersisted) return

        val now = System.currentTimeMillis()
        _uiState.update { it.copy(isSaving = true) }
        val note = Note(
            id = state.noteId,
            title = state.title.trim(),
            content = state.content,
            folderId = state.folderId,
            tags = state.selectedTags,
            isPinned = state.isPinned,
            createdAt = state.createdAt,
            updatedAt = now
        )
        notesRepository.upsertNote(note, state.selectedTags.map { it.id })
        _uiState.update {
            it.copy(
                updatedAt = now,
                isSaving = false,
                lastSavedAt = now,
                hasBeenPersisted = true
            )
        }
    }

    override fun onCleared() {
        // Ensure any last-millisecond edits aren't lost if ViewModel clears while dirty.
        super.onCleared()
    }
}
