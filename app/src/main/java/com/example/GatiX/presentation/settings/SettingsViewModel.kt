package com.gatix.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import com.gatix.domain.model.NotificationPreferences
import com.gatix.domain.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel : ViewModel() {
    private val settingsUseCase = AppModule.settingsUseCase
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsUseCase.observeThemeMode().collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
        viewModelScope.launch {
            settingsUseCase.observeNotificationPrefs().collect { prefs ->
                _uiState.update { it.copy(notificationPrefs = prefs) }
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsUseCase.setThemeMode(mode) }
    }

    fun updatePrefs(transform: (NotificationPreferences) -> NotificationPreferences) {
        val updated = transform(_uiState.value.notificationPrefs)
        viewModelScope.launch { settingsUseCase.updateNotificationPrefs(updated) }
    }
}
