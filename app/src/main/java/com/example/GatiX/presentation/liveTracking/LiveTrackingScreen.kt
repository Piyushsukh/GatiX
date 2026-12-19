package com.gatix.presentation.liveTracking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import com.gatix.presentation.components.DataSourceBadge
import com.gatix.presentation.components.GatiXCard
import com.gatix.presentation.components.LoadingIndicator
import com.gatix.presentation.components.SectionHeader
import com.gatix.presentation.components.StatusChip
import com.gatix.presentation.components.TrainStatus
import com.gatix.presentation.components.formatShortTime
import com.gatix.presentation.map.components.RailwayMapCanvas
import com.gatix.presentation.navigation.mainTabContentPadding
import com.gatix.presentation.theme.StatusGreen
import com.gatix.presentation.theme.StatusOrange
import kotlin.math.roundToInt

@Composable
fun LiveTrackingScreen(
    initialTrainNumber: String = "",
    showBottomBarPadding: Boolean = true,
    onOpenTrainDetails: (String) -> Unit,
    onOpenStationDetails: (String) -> Unit,
    onOpenFullMap: (String) -> Unit,
    viewModel: LiveTrackingViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialTrainNumber) {
        if (initialTrainNumber.isNotBlank()) {
            viewModel.selectTrain(initialTrainNumber)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = mainTabContentPadding(includeBottomBar = showBottomBarPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Live Train Tracking",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Simulated movement along sample corridors",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DataSourceBadge(label = "SIMULATED")
            }
        }

        if (uiState.liveTrains.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.liveTrains, key = { it.trainNumber }) { train ->
                        FilterChip(
                            selected = uiState.selectedTrainNumber == train.trainNumber,
                            onClick = { viewModel.selectTrain(train.trainNumber) },
                            label = { Text(train.trainNumber) }
                        )
                    }
                }
            }
        }

        item {
            RailwayMapCanvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(MaterialTheme.shapes.large),
                route = uiState.selectedRoute,
                liveTrains = uiState.liveTrains,
                focusedLiveTrain = uiState.selectedStatus,
                onStationTap = { onOpenStationDetails(it.code) },
                onTrainTap = { viewModel.selectTrain(it.trainNumber) }
            )
        }

        val selected = uiState.selectedStatus
        if (uiState.isLoading || selected == null) {
            item { LoadingIndicator(message = "Starting simulated telemetry...") }
        } else {
            item {
                GatiXCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${selected.trainNumber} • ${selected.trainName}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = selected.currentLocationLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusChip(
                            status = if (selected.delayMinutes > 0) TrainStatus.DELAYED else TrainStatus.ON_TIME,
                            overrideLabel = if (selected.delayMinutes > 0) "+${selected.delayMinutes}m delay" else "On Time"
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { selected.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${selected.distanceTravelledKm.roundToInt()} km travelled",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${selected.remainingDistanceKm.roundToInt()} km remaining",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TelemetryStat("Current (sim)", "${selected.currentSpeedKmh} km/h", highlight = true)
                        TelemetryStat("Average", "${selected.averageSpeedKmh} km/h")
                        TelemetryStat("Max Limit", "${selected.maxPermittedSpeedKmh} km/h")
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Previous station", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(selected.previousStation.displayName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text("Next station", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(selected.nextStation.displayName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Sched ${selected.scheduledArrivalNext} • ETA ${selected.etaNextStation}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusOrange
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "Last simulated update: ${formatShortTime(selected.lastUpdatedMillis)} • Not real GPS telemetry",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenTrainDetails(selected.trainNumber) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Train Details")
                        }
                        OutlinedButton(
                            onClick = { onOpenFullMap(selected.trainNumber) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Full Map")
                        }
                    }
                }
            }
        }

        item { SectionHeader(title = "All Simulated Trains") }
        items(uiState.liveTrains, key = { "list_${it.trainNumber}" }) { train ->
            GatiXCard(
                contentPadding = 12.dp,
                onClick = { viewModel.selectTrain(train.trainNumber) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${train.trainNumber} • ${train.trainName}", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                        Text("Next: ${train.nextStation.displayName} • ${train.currentSpeedKmh} km/h (sim)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    DataSourceBadge(train.dataStatus)
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun TelemetryStat(label: String, value: String, highlight: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
