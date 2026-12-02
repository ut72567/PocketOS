package com.pocketos.app.feature.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketos.app.core.backup.BackupInspectionResult
import com.pocketos.app.core.backup.BackupManager
import com.pocketos.app.core.backup.BackupPayload
import com.pocketos.app.core.backup.BackupSummary
import com.pocketos.app.domain.model.ThemeMode
import com.pocketos.app.domain.model.UserPreferences
import com.pocketos.app.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface RestoreFlowState {
    data object Idle : RestoreFlowState
    data object Inspecting : RestoreFlowState
    data class NeedsPassword(
        val uri: Uri,
        val exportedAtMillis: Long,
        val appVersionName: String,
        val errorMessage: String? = null
    ) : RestoreFlowState

    data class ConfirmRestore(
        val summary: BackupSummary,
        val payload: BackupPayload
    ) : RestoreFlowState

    data object Restoring : RestoreFlowState
}

data class SettingsUiState(
    val isExporting: Boolean = false,
    val restoreState: RestoreFlowState = RestoreFlowState.Idle,
    val statusMessage: String? = null,
    val isError: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val backupManager: BackupManager
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.observePreferences()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setDisplayName(name: String) {
        viewModelScope.launch {
            preferencesRepository.setDisplayName(name)
            _uiState.update {
                it.copy(statusMessage = "Display name updated", isError = false)
            }
        }
    }

    fun exportBackup(uri: Uri, password: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, statusMessage = null) }
            val result = backupManager.exportToUri(uri, password)
            result.onSuccess { summary ->
                val total = summary.notesCount + summary.tasksCount +
                    summary.savedItemsCount + summary.remindersCount
                _uiState.update {
                    it.copy(
                        isExporting = false,
                        statusMessage = "Backup exported ($total records saved).",
                        isError = false
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isExporting = false,
                        statusMessage = "Backup export failed: ${error.localizedMessage ?: "Unknown error"}",
                        isError = true
                    )
                }
            }
        }
    }

    fun inspectBackupUri(uri: Uri, password: String? = null) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(restoreState = RestoreFlowState.Inspecting, statusMessage = null)
            }
            when (val result = backupManager.inspectUri(uri, password)) {
                is BackupInspectionResult.Ready -> {
                    _uiState.update {
                        it.copy(
                            restoreState = RestoreFlowState.ConfirmRestore(
                                summary = result.summary,
                                payload = result.payload
                            )
                        )
                    }
                }
                is BackupInspectionResult.PasswordRequired -> {
                    _uiState.update {
                        it.copy(
                            restoreState = RestoreFlowState.NeedsPassword(
                                uri = uri,
                                exportedAtMillis = result.exportedAtMillis,
                                appVersionName = result.appVersionName
                            )
                        )
                    }
                }
                is BackupInspectionResult.Invalid -> {
                    if (password != null) {
                        val previous = _uiState.value.restoreState
                        if (previous is RestoreFlowState.NeedsPassword) {
                            _uiState.update {
                                it.copy(
                                    restoreState = previous.copy(errorMessage = result.reason)
                                )
                            }
                            return@launch
                        }
                    }
                    _uiState.update {
                        it.copy(
                            restoreState = RestoreFlowState.Idle,
                            statusMessage = result.reason,
                            isError = true
                        )
                    }
                }
            }
        }
    }

    fun submitRestorePassword(uri: Uri, password: String) {
        if (password.isBlank()) return
        viewModelScope.launch {
            when (val result = backupManager.inspectUri(uri, password)) {
                is BackupInspectionResult.Ready -> {
                    _uiState.update {
                        it.copy(
                            restoreState = RestoreFlowState.ConfirmRestore(
                                summary = result.summary,
                                payload = result.payload
                            )
                        )
                    }
                }
                is BackupInspectionResult.Invalid -> {
                    val current = _uiState.value.restoreState
                    if (current is RestoreFlowState.NeedsPassword) {
                        _uiState.update {
                            it.copy(restoreState = current.copy(errorMessage = result.reason))
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                restoreState = RestoreFlowState.Idle,
                                statusMessage = result.reason,
                                isError = true
                            )
                        }
                    }
                }
                is BackupInspectionResult.PasswordRequired -> Unit
            }
        }
    }

    fun confirmRestore(payload: BackupPayload) {
        viewModelScope.launch {
            _uiState.update { it.copy(restoreState = RestoreFlowState.Restoring) }
            val result = backupManager.restorePayload(payload)
            result.onSuccess { summary ->
                val total = summary.notesCount + summary.tasksCount +
                    summary.savedItemsCount + summary.remindersCount
                _uiState.update {
                    it.copy(
                        restoreState = RestoreFlowState.Idle,
                        statusMessage = "Restored $total records from backup.",
                        isError = false
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        restoreState = RestoreFlowState.Idle,
                        statusMessage = "Restore failed: ${error.localizedMessage ?: "Unknown error"}",
                        isError = true
                    )
                }
            }
        }
    }

    fun dismissRestoreDialog() {
        _uiState.update { it.copy(restoreState = RestoreFlowState.Idle) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
