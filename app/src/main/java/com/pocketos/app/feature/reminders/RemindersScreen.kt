package com.pocketos.app.feature.reminders

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketos.app.core.common.DateTimeUtils
import com.pocketos.app.core.common.ExternalIntentHelper
import com.pocketos.app.core.designsystem.ConfirmationDialog
import com.pocketos.app.core.designsystem.EmptyStateView
import com.pocketos.app.core.designsystem.PocketMotion
import com.pocketos.app.core.designsystem.SectionHeader
import com.pocketos.app.domain.model.Reminder
import com.pocketos.app.domain.model.RepeatInterval
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun RemindersScreen(
    viewModel: RemindersViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var showEditor by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<Reminder?>(null) }
    var reminderToDelete by remember { mutableStateOf<Reminder?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshPermissions()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Reminders") })
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingReminder = null
                    showEditor = true
                }
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Add Reminder")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 88.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!state.hasNotificationPermission) {
                item {
                    PermissionRationaleCard(
                        icon = Icons.Outlined.NotificationsOff,
                        title = "Notification permission required",
                        description = "PocketOS needs notification permission to alert you when your scheduled reminders are due. All reminders are scheduled locally on your device.",
                        primaryActionLabel = "Allow Notifications",
                        onPrimaryAction = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                ExternalIntentHelper.openAppNotificationSettings(context)
                            }
                        },
                        secondaryActionLabel = "Open Settings",
                        onSecondaryAction = {
                            ExternalIntentHelper.openAppNotificationSettings(context)
                        }
                    )
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !state.canScheduleExactAlarms) {
                item {
                    PermissionRationaleCard(
                        icon = Icons.Outlined.Schedule,
                        title = "Exact alarms disabled",
                        description = "Without exact alarm access, Android may delay reminders by a few minutes to save battery. You can grant exact timing in system settings.",
                        primaryActionLabel = "Grant Exact Alarms",
                        onPrimaryAction = {
                            ExternalIntentHelper.openExactAlarmSettings(context)
                        }
                    )
                }
            }

            if (state.upcomingReminders.isEmpty() && state.completedReminders.isEmpty() && !state.isLoading) {
                item {
                    EmptyStateView(
                        icon = Icons.Outlined.Alarm,
                        title = "No reminders scheduled",
                        description = "Schedule one-time or repeating reminders with real local notifications.",
                        actionLabel = "Add Reminder",
                        onActionClick = {
                            editingReminder = null
                            showEditor = true
                        },
                        modifier = Modifier.fillParentMaxHeight(0.65f)
                    )
                }
            } else {
                if (state.upcomingReminders.isNotEmpty()) {
                    item { SectionHeader(title = "Scheduled") }
                    items(state.upcomingReminders, key = { it.id }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            onToggleEnabled = { viewModel.toggleEnabled(reminder) },
                            onMarkCompleted = { viewModel.markCompleted(reminder) },
                            onEdit = {
                                editingReminder = reminder
                                showEditor = true
                            },
                            onDelete = { reminderToDelete = reminder },
                            modifier = Modifier.animateItemPlacement(PocketMotion.itemPlacementSpec())
                        )
                    }
                }

                if (state.completedReminders.isNotEmpty()) {
                    item { SectionHeader(title = "Completed") }
                    items(state.completedReminders, key = { it.id }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            onToggleEnabled = {},
                            onMarkCompleted = {},
                            onEdit = {
                                editingReminder = reminder
                                showEditor = true
                            },
                            onDelete = { reminderToDelete = reminder },
                            modifier = Modifier.animateItemPlacement(PocketMotion.itemPlacementSpec())
                        )
                    }
                }
            }
        }
    }

    if (showEditor) {
        ReminderEditorDialog(
            existingReminder = editingReminder,
            onDismiss = { showEditor = false },
            onSave = { title, notes, triggerAtMillis, repeatInterval ->
                viewModel.saveReminder(editingReminder, title, notes, triggerAtMillis, repeatInterval)
                showEditor = false
            }
        )
    }

    reminderToDelete?.let { reminder ->
        ConfirmationDialog(
            title = "Delete Reminder",
            message = "Cancel and remove \"${reminder.title}\"?",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteReminder(reminder)
                reminderToDelete = null
            },
            onDismiss = { reminderToDelete = null }
        )
    }
}

@Composable
private fun PermissionRationaleCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onPrimaryAction) {
                    Text(primaryActionLabel)
                }
                if (secondaryActionLabel != null && onSecondaryAction != null) {
                    OutlinedButton(onClick = onSecondaryAction) {
                        Text(secondaryActionLabel)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderCard(
    reminder: Reminder,
    onToggleEnabled: () -> Unit,
    onMarkCompleted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardAlpha by animateFloatAsState(
        targetValue = when {
            reminder.isCompleted -> 0.72f
            !reminder.isEnabled -> 0.78f
            else -> 1f
        },
        animationSpec = PocketMotion.floatTween(),
        label = "reminder_alpha"
    )
    val subtitleColor by animateColorAsState(
        targetValue = if (!reminder.isCompleted && DateTimeUtils.isOverdue(reminder.triggerAtMillis)) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.primary
        },
        animationSpec = PocketMotion.colorTween(),
        label = "reminder_time_color"
    )

    Card(
        modifier = modifier.graphicsLayer { alpha = cardAlpha },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(PocketMotion.contentSizeSpec())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reminder.title,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (reminder.isCompleted) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    )
                    Text(
                        text = "${DateTimeUtils.formatDateTime(reminder.triggerAtMillis)} • ${reminder.repeatInterval.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = subtitleColor
                    )
                }
                if (!reminder.isCompleted) {
                    Switch(
                        checked = reminder.isEnabled,
                        onCheckedChange = { onToggleEnabled() }
                    )
                }
            }

            if (reminder.notes.isNotBlank()) {
                Text(
                    text = reminder.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (!reminder.isCompleted) {
                    IconButton(onClick = onMarkCompleted, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircleOutline,
                            contentDescription = "Mark completed",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit reminder",
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete reminder",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ReminderEditorDialog(
    existingReminder: Reminder?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long, RepeatInterval) -> Unit
) {
    val defaultZdt = remember(existingReminder) {
        if (existingReminder != null) {
            Instant.ofEpochMilli(existingReminder.triggerAtMillis).atZone(ZoneId.systemDefault())
        } else {
            ZonedDateTime.now().plusHours(1).withSecond(0).withNano(0)
        }
    }

    var title by remember { mutableStateOf(existingReminder?.title.orEmpty()) }
    var notes by remember { mutableStateOf(existingReminder?.notes.orEmpty()) }
    var repeatInterval by remember {
        mutableStateOf(existingReminder?.repeatInterval ?: RepeatInterval.NONE)
    }
    var selectedDateUtcMillis by remember {
        mutableStateOf(
            defaultZdt.toLocalDate()
                .atStartOfDay(ZoneId.of("UTC"))
                .toInstant()
                .toEpochMilli()
        )
    }
    var selectedHour by remember { mutableIntStateOf(defaultZdt.hour) }
    var selectedMinute by remember { mutableIntStateOf(defaultZdt.minute) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val previewTriggerMillis = DateTimeUtils.combineDateAndTimeMillis(
        selectedDateUtcMillis,
        selectedHour,
        selectedMinute
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existingReminder == null) "New Reminder" else "Edit Reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Reminder title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = { showDatePicker = true },
                        label = { Text(DateTimeUtils.formatShortDate(previewTriggerMillis)) },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                    AssistChip(
                        onClick = { showTimePicker = true },
                        label = { Text(DateTimeUtils.formatTime(previewTriggerMillis)) },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
                Text(
                    text = "Repeat",
                    style = MaterialTheme.typography.labelMedium
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RepeatInterval.entries.forEach { interval ->
                        FilterChip(
                            selected = repeatInterval == interval,
                            onClick = { repeatInterval = interval },
                            label = { Text(interval.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(title, notes, previewTriggerMillis, repeatInterval) },
                enabled = title.isNotBlank()
            ) {
                Text("Schedule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateUtcMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedDateUtcMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text("Set")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedHour,
            initialMinute = selectedMinute
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select Time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedHour = timePickerState.hour
                        selectedMinute = timePickerState.minute
                        showTimePicker = false
                    }
                ) {
                    Text("Set")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
