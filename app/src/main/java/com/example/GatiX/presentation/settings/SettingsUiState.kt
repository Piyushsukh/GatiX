package com.gatix.presentation.settings

import com.gatix.domain.model.NotificationPreferences
import com.gatix.domain.model.ThemeMode

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationPrefs: NotificationPreferences = NotificationPreferences()
)
