package com.pocketos.app.domain.repository

import com.pocketos.app.domain.model.GlobalSearchResults
import kotlinx.coroutines.flow.Flow

interface SearchRepository {
    fun searchAll(query: String): Flow<GlobalSearchResults>
}
