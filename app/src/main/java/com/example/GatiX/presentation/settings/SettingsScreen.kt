package com.gatix.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gatix.domain.model.ThemeMode
import com.gatix.presentation.components.GatiXCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GatiXCard {
                    Text("Appearance (Persisted with DataStore)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = uiState.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) },
                                label = { Text(mode.label.substringBefore(" ")) }
                            )
                        }
                    }
                }
            }

            item {
                GatiXCard {
                    Text("Notification Preferences", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    PrefSwitchRow("Train Delay Alerts", uiState.notificationPrefs.delayAlerts) { checked ->
                        viewModel.updatePrefs { it.copy(delayAlerts = checked) }
                    }
                    PrefSwitchRow("Journey Reminders", uiState.notificationPrefs.journeyReminders) { checked ->
                        viewModel.updatePrefs { it.copy(journeyReminders = checked) }
                    }
                    PrefSwitchRow("Upcoming Station Alerts", uiState.notificationPrefs.upcomingStationAlerts) { checked ->
                        viewModel.updatePrefs { it.copy(upcomingStationAlerts = checked) }
                    }
                    PrefSwitchRow("PNR Status Updates", uiState.notificationPrefs.pnrUpdates) { checked ->
                        viewModel.updatePrefs { it.copy(pnrUpdates = checked) }
                    }
                    PrefSwitchRow("Saved Train Updates", uiState.notificationPrefs.savedTrainUpdates) { checked ->
                        viewModel.updatePrefs { it.copy(savedTrainUpdates = checked) }
                    }
                }
            }

            item {
                GatiXCard {
                    Text("Privacy & Data Policy", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "• No personal account or Profile tab is required.\n• Location permission is not requested until a nearby-stations feature is actively used.\n• GatiX does not scrape IRCTC or store credentials/OTPs.\n• All schedules, PNR records, fares, and live positions in this preview are clearly labelled DEMO / SIMULATED / SAMPLE DATA.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                GatiXCard {
                    Text("About GatiX", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Version: 1.0 (Local Preview Build)", style = MaterialTheme.typography.bodySmall)
                    Text("Architecture: Clean Architecture + MVVM + UDF + StateFlow", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Map Engine: Offline vector renderer (ready for MapLibre Compose 0.22.0 / Google Maps Compose 10.0.0)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Backend: Ready for Spring Boot (Kotlin) integration via Repository swap in AppModule", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun PrefSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
