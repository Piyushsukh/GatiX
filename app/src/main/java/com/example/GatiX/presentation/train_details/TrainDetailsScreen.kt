package com.gatix.presentation.train_details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gatix.domain.model.Train
import com.gatix.domain.model.TrainStop
import com.gatix.presentation.components.DataSourceBadge
import com.gatix.presentation.components.ErrorView
import com.gatix.presentation.components.GatiXCard
import com.gatix.presentation.components.LoadingIndicator
import com.gatix.presentation.components.StatusChip
import com.gatix.presentation.components.TrainStatus
import com.gatix.presentation.components.formatInr
import com.gatix.presentation.components.startOfTodayMillis
import com.gatix.presentation.map.components.RailwayMapCanvas
import com.gatix.presentation.theme.BrandBlue
import com.gatix.presentation.theme.StatusGreen
import com.gatix.presentation.theme.StatusOrange
import com.gatix.presentation.theme.StatusRed
import com.gatix.presentation.train_details.components.CoachCompositionSection
import com.gatix.presentation.train_details.components.LocomotiveCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainDetailsScreen(
    trainNumber: String,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onOpenLiveTracking: (String) -> Unit,
    onOpenStation: (String) -> Unit,
    onOpenFullMap: (String) -> Unit,
    onBookDemo: (trainNumber: String, fromCode: String, toCode: String, dateMillis: Long) -> Unit,
    viewModel: TrainDetailsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val tabs = listOf("Overview", "Route", "Locomotive", "Coaches", "Map")
    var selectedTab by rememberSaveable { mutableIntStateOf(initialTab.coerceIn(0, tabs.lastIndex)) }

    LaunchedEffect(trainNumber) {
        viewModel.load(trainNumber)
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
                        Text(
                            text = uiState.train?.trainNumber ?: trainNumber,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = uiState.train?.trainName ?: "Train Details",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::toggleFavorite) {
                        Icon(
                            imageVector = if (uiState.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Save train",
                            tint = if (uiState.isFavorite) StatusRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val train = uiState.train
        when {
            uiState.isLoading -> Box(Modifier.fillMaxSize().padding(innerPadding)) {
                LoadingIndicator(message = "Loading train details...")
            }
            train == null -> Box(Modifier.fillMaxSize().padding(innerPadding)) {
                ErrorView("Train not found", "No sample record exists for train $trainNumber.")
            }
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 12.dp
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title) }
                        )
                    }
                }

                when (selectedTab) {
                    0 -> OverviewTab(
                        train = train,
                        liveStatus = uiState.liveStatus,
                        onOpenLiveTracking = { onOpenLiveTracking(train.trainNumber) },
                        onBookDemo = {
                            onBookDemo(train.trainNumber, train.source.code, train.destination.code, startOfTodayMillis())
                        },
                        onSwitchTab = { selectedTab = it }
                    )
                    1 -> RouteTab(
                        stops = uiState.route?.stops.orEmpty(),
                        completedStopIndex = uiState.liveStatus?.completedStopIndex ?: -1,
                        onStationClick = onOpenStation
                    )
                    2 -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            uiState.locomotive?.let { LocomotiveCard(it) }
                                ?: ErrorView("No locomotive data", "Locomotive class info is unavailable for this train.")
                        }
                    }
                    3 -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            uiState.composition?.let { CoachCompositionSection(it) }
                                ?: ErrorView("No coach data", "Sample composition is unavailable for this train.")
                        }
                    }
                    4 -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RailwayMapCanvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(MaterialTheme.shapes.large),
                            route = uiState.route,
                            focusedLiveTrain = uiState.liveStatus,
                            onStationTap = { onOpenStation(it.code) },
                            onTrainTap = { onOpenLiveTracking(it.trainNumber) }
                        )
                        OutlinedButton(
                            onClick = { onOpenFullMap(train.trainNumber) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Open Full-Screen Map")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewTab(
    train: Train,
    liveStatus: com.gatix.domain.model.LiveTrainStatus?,
    onOpenLiveTracking: () -> Unit,
    onBookDemo: () -> Unit,
    onSwitchTab: (Int) -> Unit
) {
    LazyColumn(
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
                    Text(
                        text = train.trainType.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DataSourceBadge(train.dataStatus)
                        StatusChip(TrainStatus.from(train.runningState))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${train.source.name} (${train.source.code}) → ${train.destination.name} (${train.destination.code})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${train.departureTime} – ${train.arrivalTime}  •  ${train.formattedDuration}  •  ${train.distanceKm} km",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = train.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    com.gatix.domain.model.DayOfWeekShort.entries.forEach { day ->
                        val active = day in train.runningDays
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    if (active) BrandBlue.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (active) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            GatiXCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Speed & Performance", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SpeedMetric(
                        label = "Current (sim)",
                        value = liveStatus?.let { "${it.currentSpeedKmh} km/h" } ?: "—",
                        highlight = true
                    )
                    SpeedMetric("Average", "${train.averageSpeedKmh} km/h")
                    SpeedMetric("Max Permitted", "${train.maxPermittedSpeedKmh} km/h")
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Max permitted speed is a route/class limit and is distinct from current running speed.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            GatiXCard {
                Text("Available Classes (Sample Fares)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                train.availableClasses.forEach { cls ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("${cls.coachType.code} — ${cls.coachType.displayName}", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                            Text(cls.sampleAvailabilityLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(formatInr(cls.baseFareInr), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { onSwitchTab(2) }, modifier = Modifier.weight(1f)) {
                    Text("Locomotive")
                }
                OutlinedButton(onClick = { onSwitchTab(3) }, modifier = Modifier.weight(1f)) {
                    Text("Coaches")
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onOpenLiveTracking, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.LocationOn, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Track Live")
                }
                OutlinedButton(onClick = onBookDemo, modifier = Modifier.weight(1f)) {
                    Text("Demo Book")
                }
            }
        }
    }
}

@Composable
private fun SpeedMetric(label: String, value: String, highlight: Boolean = false) {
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

@Composable
private fun RouteTab(
    stops: List<TrainStop>,
    completedStopIndex: Int,
    onStationClick: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Complete Schedule (${stops.size} stops)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                DataSourceBadge(label = "SAMPLE ROUTE")
            }
        }
        itemsIndexed(stops, key = { idx, st -> "${idx}_${st.station.code}" }) { idx, stop ->
            val isSource = idx == 0
            val isDest = idx == stops.lastIndex
            val isCurrent = idx == completedStopIndex
            val isUpcoming = completedStopIndex >= 0 && idx == completedStopIndex + 1
            val dotColor = when {
                isCurrent -> BrandBlue
                isUpcoming -> StatusOrange
                isSource -> StatusGreen
                isDest -> StatusRed
                else -> MaterialTheme.colorScheme.outline
            }
            GatiXCard(
                contentPadding = 12.dp,
                onClick = { onStationClick(stop.station.code) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(dotColor, CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stop.station.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (isCurrent) {
                                Surface(color = BrandBlue.copy(alpha = 0.14f), shape = MaterialTheme.shapes.small) {
                                    Text(
                                        text = "Latest",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandBlue,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else if (isUpcoming) {
                                Surface(color = StatusOrange.copy(alpha = 0.14f), shape = MaterialTheme.shapes.small) {
                                    Text(
                                        text = "Next",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StatusOrange,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Day ${stop.journeyDay} • ${stop.distanceFromSourceKm} km • Halt ${stop.formattedHalt}${stop.platform?.let { " • PF $it" } ?: ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Arr ${stop.arrivalTime ?: "SRC"}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Dep ${stop.departureTime ?: "DST"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
