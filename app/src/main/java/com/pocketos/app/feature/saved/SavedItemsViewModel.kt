package com.pocketos.app.feature.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketos.app.domain.model.SavedItem
import com.pocketos.app.domain.model.SavedItemType
import com.pocketos.app.domain.repository.SavedItemsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class SavedItemsUiState(
    val query: String = "",
    val selectedType: SavedItemType? = null,
    val selectedCategory: String? = null,
    val items: List<SavedItem> = emptyList(),
    val categories: List<String> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class SavedItemsViewModel @Inject constructor(
    private val savedItemsRepository: SavedItemsRepository
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val typeFlow = MutableStateFlow<SavedItemType?>(null)
    private val categoryFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SavedItemsUiState> = combine(
        queryFlow,
        typeFlow,
        categoryFlow,
        savedItemsRepository.observeSavedItems()
    ) { query, selectedType, selectedCategory, allItems ->
        val categories = allItems
            .map { it.category.ifBlank { "General" } }
            .distinct()
            .sorted()

        val q = query.trim()
        val filtered = allItems.filter { item ->
            val matchesType = selectedType == null || item.itemType == selectedType
            val matchesCategory = selectedCategory == null ||
                item.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.content.contains(q, ignoreCase = true) ||
                (item.url?.contains(q, ignoreCase = true) == true) ||
                item.category.contains(q, ignoreCase = true)
            matchesType && matchesCategory && matchesQuery
        }

        SavedItemsUiState(
            query = query,
            selectedType = selectedType,
            selectedCategory = selectedCategory,
            items = filtered,
            categories = categories,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SavedItemsUiState()
    )

    fun onQueryChange(query: String) {
        queryFlow.value = query
    }

    fun onTypeSelect(type: SavedItemType?) {
        typeFlow.value = if (typeFlow.value == type) null else type
    }

    fun onCategorySelect(category: String?) {
        categoryFlow.value = if (categoryFlow.value == category) null else category
    }

    fun saveItem(
        existing: SavedItem?,
        title: String,
        content: String,
        url: String,
        category: String,
        itemType: SavedItemType
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        val now = System.currentTimeMillis()
        val normalizedUrl = url.trim().takeIf { it.isNotEmpty() }
        val item = SavedItem(
            id = existing?.id ?: UUID.randomUUID().toString(),
            title = trimmedTitle,
            content = content.trim(),
            url = normalizedUrl,
            category = category.trim().ifBlank { "General" },
            itemType = itemType,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        viewModelScope.launch {
            savedItemsRepository.upsertSavedItem(item)
        }
    }

    fun deleteItem(itemId: String) {
        viewModelScope.launch {
            savedItemsRepository.deleteSavedItem(itemId)
        }
    }
}
