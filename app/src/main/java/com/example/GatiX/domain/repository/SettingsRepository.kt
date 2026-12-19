package com.gatix.domain.repository

import com.gatix.domain.model.NotificationPreferences
import com.gatix.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeThemeMode(): Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
    fun observeNotificationPreferences(): Flow<NotificationPreferences>
    suspend fun updateNotificationPreferences(preferences: NotificationPreferences)
}
