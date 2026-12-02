package com.pocketos.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.ui.graphics.vector.ImageVector

object PocketRoutes {
    const val DASHBOARD = "dashboard"
    const val NOTES = "notes"
    const val NOTE_EDITOR = "note_editor/{noteId}"
    const val TASKS = "tasks"
    const val SAVED = "saved"
    const val REMINDERS = "reminders"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val BUG_REPORT = "bug_report"
    const val FEATURE_REQUEST = "feature_request"

    fun noteEditorRoute(noteId: String = "new"): String = "note_editor/$noteId"
}

enum class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME(PocketRoutes.DASHBOARD, "Home", Icons.Outlined.Home),
    NOTES(PocketRoutes.NOTES, "Notes", Icons.Outlined.Description),
    TASKS(PocketRoutes.TASKS, "Tasks", Icons.Outlined.CheckBox),
    SAVED(PocketRoutes.SAVED, "Saved", Icons.Outlined.BookmarkBorder),
    REMINDERS(PocketRoutes.REMINDERS, "Reminders", Icons.Outlined.Alarm)
}
