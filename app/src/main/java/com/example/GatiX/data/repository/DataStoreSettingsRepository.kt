package com.gatix.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gatix.domain.model.NotificationPreferences
import com.gatix.domain.model.ThemeMode
import com.gatix.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gatixDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gatix_settings"
)

class DataStoreSettingsRepository(private val context: Context) : SettingsRepository {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DELAY_ALERTS = booleanPreferencesKey("notif_delay_alerts")
        val JOURNEY_REMINDERS = booleanPreferencesKey("notif_journey_reminders")
        val UPCOMING_STATION = booleanPreferencesKey("notif_upcoming_station")
        val PNR_UPDATES = booleanPreferencesKey("notif_pnr_updates")
        val SAVED_TRAIN_UPDATES = booleanPreferencesKey("notif_saved_train_updates")
    }

    override fun observeThemeMode(): Flow<ThemeMode> =
        context.gatixDataStore.data.map { prefs ->
            val raw = prefs[Keys.THEME_MODE]
            ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.SYSTEM
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.gatixDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    override fun observeNotificationPreferences(): Flow<NotificationPreferences> =
        context.gatixDataStore.data.map { prefs ->
            NotificationPreferences(
                delayAlerts = prefs[Keys.DELAY_ALERTS] ?: true,
                journeyReminders = prefs[Keys.JOURNEY_REMINDERS] ?: true,
                upcomingStationAlerts = prefs[Keys.UPCOMING_STATION] ?: false,
                pnrUpdates = prefs[Keys.PNR_UPDATES] ?: true,
                savedTrainUpdates = prefs[Keys.SAVED_TRAIN_UPDATES] ?: true
            )
        }

    override suspend fun updateNotificationPreferences(preferences: NotificationPreferences) {
        context.gatixDataStore.edit { prefs ->
            prefs[Keys.DELAY_ALERTS] = preferences.delayAlerts
            prefs[Keys.JOURNEY_REMINDERS] = preferences.journeyReminders
            prefs[Keys.UPCOMING_STATION] = preferences.upcomingStationAlerts
            prefs[Keys.PNR_UPDATES] = preferences.pnrUpdates
            prefs[Keys.SAVED_TRAIN_UPDATES] = preferences.savedTrainUpdates
        }
    }
}
