package com.gatix.presentation.train_search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gatix.domain.model.CoachType
import com.gatix.domain.model.TimeSlotFilter
import com.gatix.domain.model.TrainSortOption
import com.gatix.domain.model.TrainType
import com.gatix.presentation.components.DataSourceBadge
import com.gatix.presentation.components.ErrorView
import com.gatix.presentation.components.GatiXCard
import com.gatix.presentation.components.LoadingIndicator
import com.gatix.presentation.components.StatusChip
import com.gatix.presentation.components.TrainStatus
import com.gatix.presentation.components.formatInr
import com.gatix.presentation.components.formatJourneyDate
import com.gatix.presentation.theme.StatusRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainSearchScreen(
    fromCode: String,
    toCode: String,
    journeyDateMillis: Long,
    onBack: () -> Unit,
    onOpenTrainDetails: (String) -> Unit,
    onBookTrain: (trainNumber: String, fromCode: String, toCode: String, dateMillis: Long) -> Unit,
    viewModel: TrainSearchViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(fromCode, toCode, journeyDateMillis) {
        viewModel.load(fromCode, toCode, journeyDateMillis)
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
                            text = "${uiState.fromCode} → ${uiState.toCode}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatJourneyDate(journeyDateMillis),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    DataSourceBadge(
                        label = "SAMPLE",
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Sort by",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TrainSortOption.entries) { option ->
                            FilterChip(
                                selected = uiState.filter.sortOption == option,
                                onClick = { viewModel.setSortOption(option) },
                                label = { Text(option.label) }
                            )
                        }
                    }

                    Text(
                        text = "Filter by train type, class & departure",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(
                            listOf(TrainType.RAJDHANI, TrainType.VANDE_BHARAT, TrainType.SHATABDI, TrainType.DURONTO, TrainType.SUPERFAST)
                        ) { type ->
                            FilterChip(
                                selected = type in uiState.filter.trainTypes,
                                onClick = { viewModel.toggleTrainType(type) },
                                label = { Text(type.label) }
                            )
                        }
                        items(listOf(CoachType.A1, CoachType.A2, CoachType.A3, CoachType.CC, CoachType.EC, CoachType.SL)) { coach ->
                            FilterChip(
                                selected = coach in uiState.filter.classes,
                                onClick = { viewModel.toggleClassFilter(coach) },
                                label = { Text(coach.code) }
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TimeSlotFilter.entries) { slot ->
                            FilterChip(
                                selected = uiState.filter.departureSlot == slot,
                                onClick = { viewModel.setDepartureSlot(slot) },
                                label = { Text(slot.label) }
                            )
                        }
                    }
                }
            }

            if (uiState.isLoading) {
                item { LoadingIndicator(message = "Searching trains...") }
            } else if (uiState.results.isEmpty()) {
                item {
                    ErrorView(
                        title = "No matching trains found",
                        message = "Try clearing filters or searching sample routes like NDLS → MMCT, NDLS → BSB, NDLS → BPL, or HWH → NDLS.",
                        actionLabel = "Clear Filters",
                        onAction = viewModel::clearFilters
                    )
                }
            } else {
                items(uiState.results, key = { it.trainNumber }) { train ->
                    val isFav = "train_${train.trainNumber}" in uiState.favoriteKeys
                    GatiXCard(onClick = { onOpenTrainDetails(train.trainNumber) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${train.trainNumber} • ${train.trainName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${train.trainType.label} • ${if (train.runsDaily) "Runs Daily" else train.runningDays.joinToString(" ") { it.shortLabel }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { viewModel.toggleFavorite(train) }) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = if (isFav) "Remove favourite" else "Save train",
                                    tint = if (isFav) StatusRed else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(train.departureTime, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(train.source.code, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(train.formattedDuration, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("${train.distanceKm} km", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(train.arrivalTime, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(train.destination.code, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(train.availableClasses) { cls ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                        Text(
                                            text = "${cls.coachType.code} • ${formatInr(cls.baseFareInr)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = cls.sampleAvailabilityLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusChip(
                                status = TrainStatus.from(train.runningState),
                                overrideLabel = if (train.delayMinutes > 0) "Delay ${train.delayMinutes}m (sample)" else train.runningState.label
                            )
                            TextButton(
                                onClick = { onBookTrain(train.trainNumber, fromCode, toCode, journeyDateMillis) }
                            ) {
                                Text("Demo Book")
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }
}
