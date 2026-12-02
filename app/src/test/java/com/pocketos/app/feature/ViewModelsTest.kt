package com.pocketos.app.feature

import com.pocketos.app.domain.model.Folder
import com.pocketos.app.domain.model.GlobalSearchResults
import com.pocketos.app.domain.model.Note
import com.pocketos.app.domain.model.Tag
import com.pocketos.app.domain.model.Task
import com.pocketos.app.domain.model.TaskPriority
import com.pocketos.app.domain.repository.NotesRepository
import com.pocketos.app.domain.repository.SearchRepository
import com.pocketos.app.domain.repository.TasksRepository
import com.pocketos.app.feature.notes.NotesViewModel
import com.pocketos.app.feature.search.SearchScope
import com.pocketos.app.feature.search.SearchViewModel
import com.pocketos.app.feature.tasks.TaskFilter
import com.pocketos.app.feature.tasks.TasksViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun notesViewModel_filtersByQueryAndFolderAndTogglesPin() = runTest {
        val repo = FakeNotesRepository()
        val folder = repo.createFolder("Personal")
        val note1 = Note(id = "n1", title = "Grocery List", content = "Milk, Eggs", folderId = folder.id, folderName = folder.name)
        val note2 = Note(id = "n2", title = "Work Ideas", content = "Architecture", isPinned = true)
        repo.upsertNote(note1)
        repo.upsertNote(note2)

        val vm = NotesViewModel(repo)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect()
        }
        advanceUntilIdle()
        assertEquals(2, vm.uiState.value.notes.size)

        vm.onSelectFolder(folder.id)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.notes.size)
        assertEquals("Grocery List", vm.uiState.value.notes.first().title)

        vm.onSelectFolder(null)
        vm.onQueryChange("Architecture")
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.notes.size)
        assertEquals("Work Ideas", vm.uiState.value.notes.first().title)

        vm.togglePin("n1")
        vm.onQueryChange("")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.notes.first { it.id == "n1" }.isPinned)
        collectJob.cancel()
    }

    @Test
    fun tasksViewModel_filtersPendingCompletedAndSortsByPriority() = runTest {
        val repo = FakeTasksRepository()
        val vm = TasksViewModel(repo)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect()
        }

        vm.saveTask(null, "Low task", "", TaskPriority.LOW, null, "General")
        vm.saveTask(null, "Urgent task", "", TaskPriority.URGENT, null, "Work")
        advanceUntilIdle()

        assertEquals(2, vm.uiState.value.tasks.size)
        assertEquals("Urgent task", vm.uiState.value.tasks.first().title)

        val urgentId = vm.uiState.value.tasks.first().id
        vm.toggleTaskCompletion(urgentId)
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.tasks.size)
        assertEquals("Low task", vm.uiState.value.tasks.first().title)

        vm.onFilterChange(TaskFilter.COMPLETED)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.tasks.size)
        assertEquals("Urgent task", vm.uiState.value.tasks.first().title)
        collectJob.cancel()
    }

    @Test
    fun searchViewModel_filtersByScope() = runTest {
        val searchRepo = FakeSearchRepository()
        val vm = SearchViewModel(searchRepo)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect()
        }

        vm.onQueryChange("Pocket")
        advanceUntilIdle()
        assertEquals(2, vm.uiState.value.results.totalCount)

        vm.onScopeChange(SearchScope.NOTES)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.results.totalCount)
        assertEquals(1, vm.uiState.value.results.notes.size)
        assertEquals(0, vm.uiState.value.results.tasks.size)
        collectJob.cancel()
    }

    private class FakeNotesRepository : NotesRepository {
        private val notes = MutableStateFlow<List<Note>>(emptyList())
        private val folders = MutableStateFlow<List<Folder>>(emptyList())
        private val tags = MutableStateFlow<List<Tag>>(emptyList())

        override fun observeNotes(query: String, folderId: String?, tagId: String?): Flow<List<Note>> =
            notes.map { list ->
                list.filter { n ->
                    (query.isBlank() || n.title.contains(query, true) || n.content.contains(query, true)) &&
                        (folderId == null || n.folderId == folderId) &&
                        (tagId == null || n.tags.any { it.id == tagId })
                }.sortedByDescending { it.isPinned }
            }

        override fun observeNoteById(noteId: String): Flow<Note?> =
            notes.map { list -> list.firstOrNull { it.id == noteId } }

        override suspend fun getNoteById(noteId: String): Note? =
            notes.value.firstOrNull { it.id == noteId }

        override suspend fun upsertNote(note: Note, tagIds: List<String>) {
            notes.value = notes.value.filterNot { it.id == note.id } + note
        }

        override suspend fun togglePin(noteId: String) {
            notes.value = notes.value.map {
                if (it.id == noteId) it.copy(isPinned = !it.isPinned) else it
            }
        }

        override suspend fun deleteNote(noteId: String) {
            notes.value = notes.value.filterNot { it.id == noteId }
        }

        override fun observeFolders(): Flow<List<Folder>> = folders
        override suspend fun createFolder(name: String): Folder {
            val f = Folder(name = name)
            folders.value = folders.value + f
            return f
        }

        override suspend fun renameFolder(folderId: String, name: String) {}
        override suspend fun deleteFolder(folderId: String) {
            folders.value = folders.value.filterNot { it.id == folderId }
        }

        override fun observeTags(): Flow<List<Tag>> = tags
        override suspend fun createOrGetTag(name: String): Tag = Tag(name = name)
        override suspend fun deleteTag(tagId: String) {}
    }

    private class FakeTasksRepository : TasksRepository {
        private val tasks = MutableStateFlow<List<Task>>(emptyList())

        override fun observeTasks(): Flow<List<Task>> = tasks
        override suspend fun getTaskById(taskId: String): Task? = tasks.value.firstOrNull { it.id == taskId }
        override suspend fun upsertTask(task: Task) {
            tasks.value = tasks.value.filterNot { it.id == task.id } + task
        }

        override suspend fun toggleTaskCompletion(taskId: String) {
            tasks.value = tasks.value.map {
                if (it.id == taskId) it.copy(isCompleted = !it.isCompleted) else it
            }
        }

        override suspend fun deleteTask(taskId: String) {
            tasks.value = tasks.value.filterNot { it.id == taskId }
        }
    }

    private class FakeSearchRepository : SearchRepository {
        override fun searchAll(query: String): Flow<GlobalSearchResults> {
            return if (query.isBlank()) {
                MutableStateFlow(GlobalSearchResults())
            } else {
                MutableStateFlow(
                    GlobalSearchResults(
                        notes = listOf(Note(id = "1", title = "Pocket Note", content = "Offline")),
                        tasks = listOf(Task(id = "2", title = "Pocket Task"))
                    )
                )
            }
        }
    }
}
