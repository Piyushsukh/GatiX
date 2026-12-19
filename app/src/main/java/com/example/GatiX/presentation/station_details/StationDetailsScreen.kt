package com.gatix.presentation.station_details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.StationScheduleEntry
import com.gatix.presentation.components.DataSourceBadge
import com.gatix.presentation.components.ErrorView
import com.gatix.presentation.components.GatiXCard
import com.gatix.presentation.components.LoadingIndicator
import com.gatix.presentation.components.SectionHeader
import com.gatix.presentation.map.components.RailwayMapCanvas
import com.gatix.presentation.theme.StatusGreen
import com.gatix.presentation.theme.StatusOrange
import com.gatix.presentation.theme.StatusRed

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StationDetailsScreen(
    stationCode: String,
    onBack: () -> Unit,
    onOpenTrainDetails: (String) -> Unit,
    viewModel: StationDetailsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(stationCode) {
        viewModel.load(stationCode)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text(
                        text = uiState.station?.displayName ?: stationCode,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = viewModel::toggleFavorite) {
                        Icon(
                            imageVector = if (uiState.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Save station",
                            tint = if (uiState.isFavorite) StatusRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val station = uiState.station
        when {
            uiState.isLoading -> Box(Modifier.fillMaxSize().padding(innerPadding)) {
                LoadingIndicator(message = "Loading station details...")
            }
            station == null -> Box(Modifier.fillMaxSize().padding(innerPadding)) {
                ErrorView("Station not found", "No sample record found for station code $stationCode.")
            }
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    GatiXCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(station.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            DataSourceBadge(label = "SAMPLE DATA")
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("${station.city}, ${station.state}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        Text("Zone: ${station.railwayZone}", style = MaterialTheme.typography.bodySmall)
                        Text("Platforms: ${station.platforms} (sample) • %.4f°N, %.4f°E".format(station.latitude, station.longitude), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                item {
                    RailwayMapCanvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(MaterialTheme.shapes.large),
                        stations = listOf(station)
                    )
                }

                if (station.facilities.isNotEmpty()) {
                    item {
                        GatiXCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Station Facilities", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                DataSourceBadge(label = "SAMPLE")
                            }
                            Spacer(Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                station.facilities.forEach { facility ->
                                    AssistChip(
                                        onClick = {},
                                        label = { Text(facility.label, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SectionHeader(title = "Sample Arrivals & Departures (${uiState.schedule.size})")
                }

                if (uiState.schedule.isEmpty()) {
                    item {
                        GatiXCard {
                            Text(
                                text = "No sample trains currently halt at this station in the local dataset.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(uiState.schedule, key = { it.trainNumber }) { entry ->
                        GatiXCard(
                            contentPadding = 12.dp,
                            onClick = { onOpenTrainDetails(entry.trainNumber) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${entry.trainNumber} • ${entry.trainName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${entry.originCode} → ${entry.destinationCode}${entry.platform?.let { " • PF $it" } ?: ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Arr ${entry.arrivalTime ?: "SRC"} • Dep ${entry.departureTime ?: "DST"}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = if (entry.delayMinutes > 0) "Delay +${entry.delayMinutes}m (sample)" else "On Time (sample)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (entry.delayMinutes > 0) StatusOrange else StatusGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
