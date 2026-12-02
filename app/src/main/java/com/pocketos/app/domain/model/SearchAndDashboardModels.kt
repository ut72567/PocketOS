package com.pocketos.app.domain.model

enum class RecentItemType(val label: String) {
    NOTE("Note"),
    TASK("Task"),
    SAVED("Saved"),
    REMINDER("Reminder")
}

data class RecentItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: RecentItemType,
    val updatedAt: Long
)

data class GlobalSearchResults(
    val notes: List<Note> = emptyList(),
    val tasks: List<Task> = emptyList(),
    val savedItems: List<SavedItem> = emptyList(),
    val reminders: List<Reminder> = emptyList()
) {
    val totalCount: Int
        get() = notes.size + tasks.size + savedItems.size + reminders.size
}
