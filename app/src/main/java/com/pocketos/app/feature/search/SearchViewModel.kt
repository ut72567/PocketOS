package com.pocketos.app.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketos.app.domain.model.GlobalSearchResults
import com.pocketos.app.domain.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class SearchScope(val label: String) {
    ALL("All"),
    NOTES("Notes"),
    TASKS("Tasks"),
    SAVED("Saved"),
    REMINDERS("Reminders")
}

data class SearchUiState(
    val query: String = "",
    val scope: SearchScope = SearchScope.ALL,
    val results: GlobalSearchResults = GlobalSearchResults()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val scopeFlow = MutableStateFlow(SearchScope.ALL)

    val uiState: StateFlow<SearchUiState> = combine(
        queryFlow,
        scopeFlow,
        queryFlow.flatMapLatest { q -> searchRepository.searchAll(q) }
    ) { query, scope, results ->
        val scoped = when (scope) {
            SearchScope.ALL -> results
            SearchScope.NOTES -> GlobalSearchResults(notes = results.notes)
            SearchScope.TASKS -> GlobalSearchResults(tasks = results.tasks)
            SearchScope.SAVED -> GlobalSearchResults(savedItems = results.savedItems)
            SearchScope.REMINDERS -> GlobalSearchResults(reminders = results.reminders)
        }
        SearchUiState(
            query = query,
            scope = scope,
            results = scoped
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState()
    )

    fun onQueryChange(query: String) {
        queryFlow.value = query
    }

    fun onScopeChange(scope: SearchScope) {
        scopeFlow.value = scope
    }
}
