package com.gatix.presentation.ticket_booking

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.gatix.domain.model.QuotaType
import com.gatix.presentation.components.DataSourceBadge
import com.gatix.presentation.components.GatiXCard
import com.gatix.presentation.components.formatInr
import com.gatix.presentation.components.formatJourneyDate
import com.gatix.presentation.theme.StatusGreen
import com.gatix.presentation.theme.StatusOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketBookingScreen(
    trainNumber: String = "",
    dateMillis: Long = 0L,
    onBack: () -> Unit,
    viewModel: TicketBookingViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(trainNumber, dateMillis) {
        viewModel.load(trainNumber, dateMillis)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Demo Ticket Booking", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                actions = {
                    DataSourceBadge(label = "DEMO ONLY", modifier = Modifier.padding(end = 12.dp))
                }
            )
        }
    ) { innerPadding ->
        val confirmed = uiState.confirmedDemoBooking
        if (confirmed != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusGreen, modifier = Modifier.padding(top = 24.dp))
                Text("Demo Booking Summary Saved", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                DataSourceBadge(label = "NOT A REAL TICKET")
                GatiXCard {
                    Text("${confirmed.trainNumber} • ${confirmed.trainName}", fontWeight = FontWeight.Bold)
                    Text("${confirmed.fromStation.displayName} → ${confirmed.toStation.displayName}", style = MaterialTheme.typography.bodySmall)
                    Text("Date: ${formatJourneyDate(confirmed.journeyDateMillis)}", style = MaterialTheme.typography.bodySmall)
                    Text("Class: ${confirmed.travelClass.displayName} • ${confirmed.quota.label}", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(6.dp))
                    Text("Demo Ref: ${confirmed.bookingId}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Total (sample): ${formatInr(confirmed.fareBreakdown.totalFare)}", fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "This preview does not connect to IRCTC, charge money, or reserve an actual berth. It is stored locally in memory for UI demonstration.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Back to Bookings")
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    color = StatusOrange.copy(alpha = 0.14f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "DEMO MODE: No real ticket will be booked and IRCTC is never automated or scraped.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select train", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.availableTrains, key = { it.trainNumber }) { train ->
                            FilterChip(
                                selected = uiState.selectedTrain?.trainNumber == train.trainNumber,
                                onClick = { viewModel.selectTrain(train) },
                                label = { Text("${train.trainNumber} ${train.source.code}-${train.destination.code}") }
                            )
                        }
                    }
                }
            }

            uiState.selectedTrain?.let { train ->
                item {
                    GatiXCard {
                        Text("${train.trainNumber} • ${train.trainName}", fontWeight = FontWeight.Bold)
                        Text("${train.source.displayName} → ${train.destination.displayName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${train.departureTime} – ${train.arrivalTime} • ${formatJourneyDate(uiState.journeyDateMillis)}", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(10.dp))
                        Text("Class", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(train.availableClasses) { cls ->
                                FilterChip(
                                    selected = uiState.selectedClass == cls.coachType,
                                    onClick = { viewModel.selectClass(cls.coachType) },
                                    label = { Text("${cls.coachType.code} ${formatInr(cls.baseFareInr)}") }
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Quota", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(QuotaType.entries) { q ->
                                FilterChip(
                                    selected = uiState.selectedQuota == q,
                                    onClick = { viewModel.selectQuota(q) },
                                    label = { Text(q.label) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                GatiXCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Passengers (${uiState.passengers.size}/4)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = viewModel::addPassenger) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("Add")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    uiState.passengers.forEachIndexed { idx, p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = p.name,
                                onValueChange = { viewModel.updatePassengerName(p.id, it) },
                                label = { Text("Passenger ${idx + 1} name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = p.age,
                                onValueChange = { viewModel.updatePassengerAge(p.id, it) },
                                label = { Text("Age") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.38f)
                            )
                            if (uiState.passengers.size > 1) {
                                IconButton(onClick = { viewModel.removePassenger(p.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove passenger")
                                }
                            }
                        }
                    }
                    AnimatedVisibility(visible = uiState.validationError != null) {
                        Text(
                            text = uiState.validationError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }

            uiState.fareBreakdown?.let { fare ->
                item {
                    GatiXCard {
                        Text("Sample Fare Breakdown", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        FareRow("Base fare × ${fare.passengerCount}", formatInr(fare.subtotal))
                        if (fare.quotaCharge > 0) FareRow("Quota surcharge (Tatkal sample)", formatInr(fare.quotaCharge))
                        FareRow("Reservation & superfast fee", formatInr(fare.reservationAndSuperfastFee))
                        if (fare.gstAmount > 0) FareRow("GST (5% on AC sample)", formatInr(fare.gstAmount))
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total (Demo Estimate)", fontWeight = FontWeight.Bold)
                            Text(formatInr(fare.totalFare), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = viewModel::confirmDemoBooking,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Complete Demo Booking Preview")
                }
            }
        }
    }
}

@Composable
private fun FareRow(label: String, amount: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(amount, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}
