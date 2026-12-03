package com.pocketos.app.feature.search

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketos.app.core.common.DateTimeUtils
import com.pocketos.app.core.designsystem.EmptyStateView
import com.pocketos.app.core.designsystem.PocketMotion
import com.pocketos.app.core.designsystem.PocketSearchField
import com.pocketos.app.core.designsystem.SectionHeader

private enum class SearchDisplayState {
    PROMPT,
    NO_RESULTS,
    RESULTS
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun GlobalSearchScreen(
    onNavigateBack: () -> Unit,
    onOpenNote: (String) -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToSaved: () -> Unit,
    onNavigateToReminders: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search Workspace") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PocketSearchField(
                query = state.query,
                onQueryChange = viewModel::onQueryChange,
                placeholder = "Search notes, tasks, saved items, reminders...",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SearchScope.entries) { scope ->
                    FilterChip(
                        selected = state.scope == scope,
                        onClick = { viewModel.onScopeChange(scope) },
                        label = { Text(scope.label) }
                    )
                }
            }

            val displayState = when {
                state.query.isBlank() -> SearchDisplayState.PROMPT
                state.results.totalCount == 0 -> SearchDisplayState.NO_RESULTS
                else -> SearchDisplayState.RESULTS
            }

            AnimatedContent(
                targetState = displayState,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = { PocketMotion.contentFadeTransform() },
                label = "global_search_content"
            ) { targetState ->
                when (targetState) {
                    SearchDisplayState.PROMPT -> {
                        EmptyStateView(
                            icon = Icons.Outlined.Search,
                            title = "Search across PocketOS",
                            description = "Find notes, tasks, saved URLs, snippets, and reminders instantly offline."
                        )
                    }

                    SearchDisplayState.NO_RESULTS -> {
                        EmptyStateView(
                            icon = Icons.Outlined.Search,
                            title = "No results found",
                            description = "Nothing matched \"${state.query.trim()}\"."
                        )
                    }

                    SearchDisplayState.RESULTS -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (state.results.notes.isNotEmpty()) {
                                item { SectionHeader(title = "Notes (${state.results.notes.size})") }
                                items(state.results.notes, key = { "n_${it.id}" }) { note ->
                                    SearchResultRow(
                                        icon = Icons.Outlined.Description,
                                        title = note.title.ifBlank { "Untitled Note" },
                                        subtitle = note.content.ifBlank { note.folderName ?: "Note" },
                                        onClick = { onOpenNote(note.id) },
                                        modifier = Modifier.animateItemPlacement(PocketMotion.itemPlacementSpec())
                                    )
                                }
                            }

                            if (state.results.tasks.isNotEmpty()) {
                                item { SectionHeader(title = "Tasks (${state.results.tasks.size})") }
                                items(state.results.tasks, key = { "t_${it.id}" }) { task ->
                                    SearchResultRow(
                                        icon = Icons.Outlined.CheckBox,
                                        title = task.title,
                                        subtitle = "${if (task.isCompleted) "Completed" else "Pending"} • ${task.priority.label}",
                                        onClick = onNavigateToTasks,
                                        modifier = Modifier.animateItemPlacement(PocketMotion.itemPlacementSpec())
                                    )
                                }
                            }

                            if (state.results.savedItems.isNotEmpty()) {
                                item { SectionHeader(title = "Saved Items (${state.results.savedItems.size})") }
                                items(state.results.savedItems, key = { "s_${it.id}" }) { item ->
                                    SearchResultRow(
                                        icon = Icons.Outlined.BookmarkBorder,
                                        title = item.title,
                                        subtitle = item.url?.takeIf { it.isNotBlank() } ?: item.content,
                                        onClick = onNavigateToSaved,
                                        modifier = Modifier.animateItemPlacement(PocketMotion.itemPlacementSpec())
                                    )
                                }
                            }

                            if (state.results.reminders.isNotEmpty()) {
                                item { SectionHeader(title = "Reminders (${state.results.reminders.size})") }
                                items(state.results.reminders, key = { "r_${it.id}" }) { reminder ->
                                    SearchResultRow(
                                        icon = Icons.Outlined.Alarm,
                                        title = reminder.title,
                                        subtitle = DateTimeUtils.formatDateTime(reminder.triggerAtMillis),
                                        onClick = onNavigateToReminders,
                                        modifier = Modifier.animateItemPlacement(PocketMotion.itemPlacementSpec())
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = PocketMotion.animatePressScale(interactionSource)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
