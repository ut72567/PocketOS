package com.pocketos.app.data.repository

import com.pocketos.app.core.datastore.PreferencesManager
import com.pocketos.app.domain.model.ThemeMode
import com.pocketos.app.domain.model.UserPreferences
import com.pocketos.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val preferencesManager: PreferencesManager
) : PreferencesRepository {

    override fun observePreferences(): Flow<UserPreferences> = preferencesManager.preferencesFlow

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        preferencesManager.setThemeMode(themeMode)
    }

    override suspend fun setDisplayName(name: String) {
        preferencesManager.setDisplayName(name)
    }

    override suspend fun setLastBackupTimestamp(millis: Long) {
        preferencesManager.setLastBackupTimestamp(millis)
    }
}
