package com.pocketos.app.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketos.app.domain.model.RecentItem
import com.pocketos.app.domain.model.RecentItemType
import com.pocketos.app.domain.model.Reminder
import com.pocketos.app.domain.repository.NotesRepository
import com.pocketos.app.domain.repository.PreferencesRepository
import com.pocketos.app.domain.repository.RemindersRepository
import com.pocketos.app.domain.repository.SavedItemsRepository
import com.pocketos.app.domain.repository.TasksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DashboardUiState(
    val displayName: String = "",
    val notesCount: Int = 0,
    val pendingTasksCount: Int = 0,
    val savedItemsCount: Int = 0,
    val activeRemindersCount: Int = 0,
    val upcomingReminders: List<Reminder> = emptyList(),
    val recentItems: List<RecentItem> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    notesRepository: NotesRepository,
    tasksRepository: TasksRepository,
    savedItemsRepository: SavedItemsRepository,
    remindersRepository: RemindersRepository,
    preferencesRepository: PreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        preferencesRepository.observePreferences(),
        notesRepository.observeNotes(),
        tasksRepository.observeTasks(),
        savedItemsRepository.observeSavedItems(),
        remindersRepository.observeReminders()
    ) { prefs, notes, tasks, savedItems, reminders ->
        val now = System.currentTimeMillis()
        val upcoming = reminders
            .filter { it.isEnabled && !it.isCompleted && it.triggerAtMillis >= now }
            .sortedBy { it.triggerAtMillis }
            .take(4)

        val recent = buildList {
            notes.forEach { n ->
                add(
                    RecentItem(
                        id = n.id,
                        title = n.title.ifBlank { "Untitled Note" },
                        subtitle = n.folderName ?: n.content.lineSequence().firstOrNull().orEmpty().ifBlank { "Empty note" },
                        type = RecentItemType.NOTE,
                        updatedAt = n.updatedAt
                    )
                )
            }
            tasks.forEach { t ->
                add(
                    RecentItem(
                        id = t.id,
                        title = t.title,
                        subtitle = if (t.isCompleted) "Completed" else "${t.priority.label} priority",
                        type = RecentItemType.TASK,
                        updatedAt = t.updatedAt
                    )
                )
            }
            savedItems.forEach { s ->
                add(
                    RecentItem(
                        id = s.id,
                        title = s.title,
                        subtitle = s.url?.takeIf { it.isNotBlank() } ?: s.itemType.label,
                        type = RecentItemType.SAVED,
                        updatedAt = s.updatedAt
                    )
                )
            }
        }
            .sortedByDescending { it.updatedAt }
            .take(6)

        DashboardUiState(
            displayName = prefs.displayName,
            notesCount = notes.size,
            pendingTasksCount = tasks.count { !it.isCompleted },
            savedItemsCount = savedItems.size,
            activeRemindersCount = reminders.count { it.isEnabled && !it.isCompleted },
            upcomingReminders = upcoming,
            recentItems = recent,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )
}
