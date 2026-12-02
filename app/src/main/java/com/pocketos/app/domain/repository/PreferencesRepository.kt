package com.pocketos.app.domain.repository

import com.pocketos.app.domain.model.ThemeMode
import com.pocketos.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    fun observePreferences(): Flow<UserPreferences>
    suspend fun setThemeMode(themeMode: ThemeMode)
    suspend fun setDisplayName(name: String)
    suspend fun setLastBackupTimestamp(millis: Long)
}
