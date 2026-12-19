package com.gatix.presentation.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gatix.presentation.components.DataSourceBadge
import com.gatix.presentation.components.ErrorView
import com.gatix.presentation.components.GatiXCard
import com.gatix.presentation.components.SectionHeader
import com.gatix.presentation.components.formatInr
import com.gatix.presentation.components.formatJourneyDate
import com.gatix.presentation.navigation.mainTabContentPadding
import com.gatix.presentation.theme.StatusOrange

@Composable
fun BookingsScreen(
    onStartDemoBooking: () -> Unit,
    onOpenPnr: () -> Unit,
    onOpenTrainDetails: (String) -> Unit,
    viewModel: BookingsHubViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bookings = uiState.bookings

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = mainTabContentPadding(),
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
                        text = "Bookings & PNR",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Demo booking preview & sample PNR lookup",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DataSourceBadge(label = "DEMO")
            }
        }

        item {
            Surface(
                color = StatusOrange.copy(alpha = 0.12f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Notice: GatiX does not scrape or automate IRCTC. All bookings completed here are clearly labelled DEMO previews only — no real ticket is issued and no payment is charged.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onStartDemoBooking, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Demo Booking")
                }
                OutlinedButton(onClick = onOpenPnr, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("PNR Status")
                }
            }
        }

        item {
            SectionHeader(title = "Demo Booking History (${bookings.size})")
        }

        if (bookings.isEmpty()) {
            item {
                ErrorView(
                    title = "No demo bookings yet",
                    message = "Start a demo booking flow to preview passenger selection, quota, class, and fare breakdown.",
                    actionLabel = "Try Demo Flow",
                    onAction = onStartDemoBooking
                )
            }
        } else {
            items(bookings, key = { it.bookingId }) { booking ->
                GatiXCard(onClick = { onOpenTrainDetails(booking.trainNumber) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${booking.trainNumber} • ${booking.trainName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        DataSourceBadge(label = "DEMO TICKET")
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${booking.fromStation.code} → ${booking.toStation.code}  •  ${formatJourneyDate(booking.journeyDateMillis)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Class ${booking.travelClass.code} • ${booking.quota.label} • ${booking.passengers.size} passenger(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Demo Ref: ${booking.bookingId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatInr(booking.fareBreakdown.totalFare),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}
