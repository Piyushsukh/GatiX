package com.gatix.presentation.pnr

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gatix.presentation.components.DataSourceBadge
import com.gatix.presentation.components.ErrorView
import com.gatix.presentation.components.GatiXCard
import com.gatix.presentation.components.LoadingIndicator
import com.gatix.presentation.theme.StatusGreen
import com.gatix.presentation.theme.StatusOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PnrScreen(
    initialPnr: String = "",
    onBack: () -> Unit,
    onOpenTrainDetails: (String) -> Unit,
    viewModel: PnrViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialPnr) {
        if (initialPnr.length == 10) {
            viewModel.lookup(initialPnr)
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
                title = { Text("PNR Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                actions = {
                    DataSourceBadge(label = "SAMPLE DATA", modifier = Modifier.padding(end = 12.dp))
                }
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
                    Text("Check 10-digit PNR", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "PNR results below use local sample data only and do not query live Indian Railways servers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = uiState.pnrInput,
                        onValueChange = viewModel::onInputChange,
                        label = { Text("Enter 10-digit PNR") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    AnimatedVisibility(visible = uiState.validationError != null) {
                        Text(
                            text = uiState.validationError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.lookup() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Check Sample PNR")
                    }
                    if (uiState.samplePnrs.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text("Try sample PNRs:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.samplePnrs) { sample ->
                                AssistChip(
                                    onClick = { viewModel.lookup(sample) },
                                    label = { Text(sample) }
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.isLoading) {
                item { LoadingIndicator(message = "Looking up sample PNR...") }
            }

            uiState.notFoundMessage?.let { msg ->
                item { ErrorView("PNR not found in samples", msg) }
            }

            uiState.status?.let { pnr ->
                item {
                    GatiXCard(onClick = { onOpenTrainDetails(pnr.trainNumber) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("PNR ${pnr.pnrNumber}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            DataSourceBadge(pnr.dataStatus)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("${pnr.trainNumber} • ${pnr.trainName}", fontWeight = FontWeight.SemiBold)
                        Text("${pnr.boardingStation.displayName} → ${pnr.destinationStation.displayName}", style = MaterialTheme.typography.bodySmall)
                        Text("${pnr.journeyDate} • Class ${pnr.travelClass.code} • ${pnr.chartStatus.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(8.dp))
                        Text("Passengers", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        pnr.passengers.forEach { p ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Passenger ${p.index} (Booking: ${p.bookingStatus})", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = listOfNotNull(p.currentStatus, p.coach, p.berth).joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (p.currentStatus.startsWith("CNF")) StatusGreen else StatusOrange
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
