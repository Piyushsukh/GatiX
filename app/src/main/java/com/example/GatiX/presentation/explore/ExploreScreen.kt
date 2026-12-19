package com.gatix.presentation.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gatix.domain.model.TrainType
import com.gatix.presentation.components.DataSourceBadge
import com.gatix.presentation.components.GatiXCard
import com.gatix.presentation.components.GatiXSearchBar
import com.gatix.presentation.components.LoadingIndicator
import com.gatix.presentation.components.SectionHeader
import com.gatix.presentation.components.StatusChip
import com.gatix.presentation.components.TrainStatus
import com.gatix.presentation.components.startOfTodayMillis
import com.gatix.presentation.navigation.mainTabContentPadding

@Composable
fun ExploreScreen(
    onOpenTrainDetails: (String) -> Unit,
    onOpenStationDetails: (String) -> Unit,
    onSearchRoute: (fromCode: String, toCode: String, dateMillis: Long) -> Unit,
    onOpenMap: () -> Unit,
    onOpenLocomotiveCatalog: () -> Unit,
    viewModel: ExploreViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = mainTabContentPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Explore Railways",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Discover flagship trains, stations & locos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DataSourceBadge(label = "SAMPLE DATA")
            }
        }

        item {
            GatiXSearchBar(
                query = uiState.query,
                onQueryChange = viewModel::onQueryChange,
                placeholder = "Filter trains by name, number, or city"
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenMap,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Map, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Network Map")
                }
                OutlinedButton(
                    onClick = onOpenLocomotiveCatalog,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Train, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Locomotives")
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = "Major Stations")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.popularStations) { station ->
                        GatiXCard(
                            modifier = Modifier.width(175.dp),
                            contentPadding = 12.dp,
                            onClick = { onOpenStationDetails(station.code) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationCity,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = station.code,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = station.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                            Text(
                                text = station.city,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = "Popular Corridors")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.popularRoutes) { route ->
                        GatiXCard(
                            modifier = Modifier.width(215.dp),
                            contentPadding = 12.dp,
                            onClick = {
                                onSearchRoute(
                                    route.fromStation.code,
                                    route.toStation.code,
                                    startOfTodayMillis()
                                )
                            }
                        ) {
                            Text(
                                text = route.tagline,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(route.fromStation.code, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(route.toStation.code, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "Fastest ${route.fastestDurationLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = "Train Categories")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedCategory == null,
                            onClick = { viewModel.onCategorySelect(null) },
                            label = { Text("All") }
                        )
                    }
                    items(
                        listOf(
                            TrainType.RAJDHANI,
                            TrainType.VANDE_BHARAT,
                            TrainType.SHATABDI,
                            TrainType.DURONTO,
                            TrainType.SUPERFAST
                        )
                    ) { type ->
                        FilterChip(
                            selected = uiState.selectedCategory == type,
                            onClick = { viewModel.onCategorySelect(type) },
                            label = { Text(type.label) }
                        )
                    }
                }
            }
        }

        if (uiState.isLoading) {
            item { LoadingIndicator() }
        } else {
            item {
                SectionHeader(title = "Featured Journeys (${uiState.filteredTrains.size})")
            }
            items(uiState.filteredTrains, key = { it.trainNumber }) { train ->
                GatiXCard(onClick = { onOpenTrainDetails(train.trainNumber) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${train.trainNumber} • ${train.trainName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${train.trainType.label} • ${train.distanceKm} km • ${train.formattedDuration}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusChip(TrainStatus.from(train.runningState))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${train.source.code}  ${train.departureTime}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${train.arrivalTime}  ${train.destination.code}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}
