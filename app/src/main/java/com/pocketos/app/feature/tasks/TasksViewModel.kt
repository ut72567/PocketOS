package com.pocketos.app.feature.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketos.app.domain.model.Task
import com.pocketos.app.domain.model.TaskPriority
import com.pocketos.app.domain.repository.TasksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

enum class TaskFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed")
}

data class TasksUiState(
    val query: String = "",
    val filter: TaskFilter = TaskFilter.PENDING,
    val selectedCategory: String? = null,
    val tasks: List<Task> = emptyList(),
    val categories: List<String> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val tasksRepository: TasksRepository
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val filterFlow = MutableStateFlow(TaskFilter.PENDING)
    private val categoryFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TasksUiState> = combine(
        queryFlow,
        filterFlow,
        categoryFlow,
        tasksRepository.observeTasks()
    ) { query, filter, category, allTasks ->
        val categories = allTasks
            .map { it.category.ifBlank { "General" } }
            .distinct()
            .sorted()

        val filtered = allTasks.filter { task ->
            val matchesFilter = when (filter) {
                TaskFilter.ALL -> true
                TaskFilter.PENDING -> !task.isCompleted
                TaskFilter.COMPLETED -> task.isCompleted
            }
            val matchesCategory = category == null || task.category.equals(category, ignoreCase = true)
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                task.title.contains(q, ignoreCase = true) ||
                task.description.contains(q, ignoreCase = true) ||
                task.category.contains(q, ignoreCase = true)
            matchesFilter && matchesCategory && matchesQuery
        }.sortedWith(
            compareBy<Task> { it.isCompleted }
                .thenByDescending { it.priority.weight }
                .thenBy { it.dueDateMillis ?: Long.MAX_VALUE }
                .thenByDescending { it.updatedAt }
        )

        TasksUiState(
            query = query,
            filter = filter,
            selectedCategory = category,
            tasks = filtered,
            categories = categories,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TasksUiState()
    )

    fun onQueryChange(query: String) {
        queryFlow.value = query
    }

    fun onFilterChange(filter: TaskFilter) {
        filterFlow.value = filter
    }

    fun onCategorySelect(category: String?) {
        categoryFlow.value = if (categoryFlow.value == category) null else category
    }

    fun toggleTaskCompletion(taskId: String) {
        viewModelScope.launch {
            tasksRepository.toggleTaskCompletion(taskId)
        }
    }

    fun saveTask(
        existing: Task?,
        title: String,
        description: String,
        priority: TaskPriority,
        dueDateMillis: Long?,
        category: String
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        val now = System.currentTimeMillis()
        val task = Task(
            id = existing?.id ?: UUID.randomUUID().toString(),
            title = trimmedTitle,
            description = description.trim(),
            isCompleted = existing?.isCompleted ?: false,
            priority = priority,
            dueDateMillis = dueDateMillis,
            category = category.trim().ifBlank { "General" },
            completedAt = existing?.completedAt,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        viewModelScope.launch {
            tasksRepository.upsertTask(task)
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            tasksRepository.deleteTask(taskId)
        }
    }
}
