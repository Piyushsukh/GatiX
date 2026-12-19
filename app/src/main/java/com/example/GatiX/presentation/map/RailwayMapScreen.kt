package com.gatix.presentation.map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gatix.domain.model.LiveTrainStatus
import com.gatix.domain.model.RailwayStation
import com.gatix.presentation.components.DataSourceBadge
import com.gatix.presentation.map.components.RailwayMapCanvas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RailwayMapScreen(
    initialTrainNumber: String = "",
    onBack: () -> Unit,
    onOpenTrainDetails: (String) -> Unit,
    onOpenStationDetails: (String) -> Unit,
    viewModel: RailwayMapViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var tappedStation by remember { mutableStateOf<RailwayStation?>(null) }
    var tappedTrain by remember { mutableStateOf<LiveTrainStatus?>(null) }

    LaunchedEffect(initialTrainNumber) {
        if (initialTrainNumber.isNotBlank()) {
            viewModel.focusTrain(initialTrainNumber)
        }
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
                    Column {
                        Text("Indian Railway Map", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (initialTrainNumber.isNotBlank()) "Route preview for $initialTrainNumber" else "Network stations & simulated trains",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            RailwayMapCanvas(
                modifier = Modifier.fillMaxSize(),
                route = uiState.focusedRoute,
                stations = uiState.stations,
                liveTrains = uiState.liveTrains,
                focusedLiveTrain = uiState.focusedTrain,
                onStationTap = { tappedStation = it },
                onTrainTap = {
                    tappedTrain = it
                    viewModel.focusTrain(it.trainNumber)
                }
            )
        }
    }

    tappedStation?.let { station ->
        ModalBottomSheet(onDismissRequest = { tappedStation = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DataSourceBadge(label = "SAMPLE STATION")
                Text(station.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${station.city}, ${station.state} • ${station.railwayZone}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Coordinates: %.4f°N, %.4f°E • ${station.platforms} platforms (sample)".format(station.latitude, station.longitude), style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = {
                        tappedStation = null
                        onOpenStationDetails(station.code)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View Station Details")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    tappedTrain?.let { train ->
        ModalBottomSheet(onDismissRequest = { tappedTrain = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DataSourceBadge(train.dataStatus)
                Text("${train.trainNumber} • ${train.trainName}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(train.currentLocationLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Speed (sim): ${train.currentSpeedKmh} km/h • Next: ${train.nextStation.displayName}", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            tappedTrain = null
                            onOpenTrainDetails(train.trainNumber)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Train Details")
                    }
                    OutlinedButton(
                        onClick = { tappedTrain = null },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Close")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
