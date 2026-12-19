package com.gatix.domain.usecase

import com.gatix.domain.model.AppNotification
import com.gatix.domain.model.ChatMessage
import com.gatix.domain.model.FavoriteItem
import com.gatix.domain.model.NotificationPreferences
import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.ThemeMode
import com.gatix.domain.model.Train
import com.gatix.domain.repository.AiAssistantRepository
import com.gatix.domain.repository.FavoritesRepository
import com.gatix.domain.repository.NotificationRepository
import com.gatix.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveFavoritesUseCase(private val repository: FavoritesRepository) {
    operator fun invoke(): Flow<List<FavoriteItem>> = repository.observeFavorites()
    fun observeKeys(): Flow<Set<String>> = repository.observeFavoriteKeys()
}

class ToggleFavoriteUseCase(private val repository: FavoritesRepository) {
    suspend fun toggleTrain(train: Train) = repository.toggleTrainFavorite(train)
    suspend fun toggleStation(station: RailwayStation) = repository.toggleStationFavorite(station)
    suspend fun toggleRoute(from: RailwayStation, to: RailwayStation) = repository.toggleRouteFavorite(from, to)
    suspend fun remove(key: String) = repository.removeFavorite(key)
}

class ObserveNotificationsUseCase(private val repository: NotificationRepository) {
    operator fun invoke(): Flow<List<AppNotification>> = repository.observeNotifications()
}

class ManageNotificationsUseCase(private val repository: NotificationRepository) {
    suspend fun markRead(id: String) = repository.markAsRead(id)
    suspend fun markAllRead() = repository.markAllAsRead()
}

class AiAssistantUseCase(private val repository: AiAssistantRepository) {
    suspend fun ask(prompt: String): ChatMessage = repository.askAssistant(prompt)
    fun initialMessages(): List<ChatMessage> = repository.getInitialMessages()
    fun suggestedPrompts(): List<String> = repository.getSuggestedPrompts()
}

class SettingsUseCase(private val repository: SettingsRepository) {
    fun observeThemeMode(): Flow<ThemeMode> = repository.observeThemeMode()
    suspend fun setThemeMode(mode: ThemeMode) = repository.setThemeMode(mode)
    fun observeNotificationPrefs(): Flow<NotificationPreferences> =
        repository.observeNotificationPreferences()
    suspend fun updateNotificationPrefs(prefs: NotificationPreferences) =
        repository.updateNotificationPreferences(prefs)
}
