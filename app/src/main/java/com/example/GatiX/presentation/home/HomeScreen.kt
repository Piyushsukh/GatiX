package com.gatix.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.AssistChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gatix.domain.model.GlobalSearchResult
import com.gatix.presentation.components.DataSourceBadge
import com.gatix.presentation.components.GatiXCard
import com.gatix.presentation.components.GatiXSearchBar
import com.gatix.presentation.components.SectionHeader
import com.gatix.presentation.components.formatJourneyDate
import com.gatix.presentation.home.components.JourneySearchCard
import com.gatix.presentation.home.components.LiveJourneyCard
import com.gatix.presentation.home.components.QuickActions
import com.gatix.presentation.home.components.WelcomeHeader
import com.gatix.presentation.navigation.mainTabContentPadding
import com.gatix.presentation.theme.AssistantColor

@Composable
fun HomeScreen(
    onSearchTrains: (fromCode: String, toCode: String, dateMillis: Long) -> Unit,
    onOpenTrainDetails: (String) -> Unit,
    onOpenStationDetails: (String) -> Unit,
    onOpenLiveTracking: () -> Unit,
    onOpenLiveTrackingDetail: (String) -> Unit,
    onOpenPnr: (String) -> Unit,
    onOpenBooking: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = mainTabContentPadding(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            WelcomeHeader(
                userName = uiState.userName,
                unreadNotifications = uiState.unreadNotificationCount,
                onNotificationsClick = onOpenNotifications,
                onFavoritesClick = onOpenFavorites,
                onSettingsClick = onOpenSettings
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GatiXSearchBar(
                    query = uiState.globalQuery,
                    onQueryChange = viewModel::onGlobalQueryChange,
                    placeholder = "Search train no., name, station, or PNR"
                )
                if (uiState.globalResults.isNotEmpty()) {
                    GatiXCard(contentPadding = 8.dp) {
                        uiState.globalResults.forEachIndexed { idx, result ->
                            when (result) {
                                is GlobalSearchResult.PnrHint -> {
                                    GlobalResultRow(
                                        title = "Check PNR: ${result.pnrNumber}",
                                        subtitle = "Open PNR status lookup (sample data)",
                                        icon = Icons.Default.ReceiptLong,
                                        onClick = {
                                            viewModel.clearGlobalSearch()
                                            onOpenPnr(result.pnrNumber)
                                        }
                                    )
                                }
                                is GlobalSearchResult.TrainResult -> {
                                    GlobalResultRow(
                                        title = "${result.train.trainNumber} • ${result.train.trainName}",
                                        subtitle = "${result.train.source.code} → ${result.train.destination.code} • ${result.train.trainType.label}",
                                        icon = Icons.Default.Train,
                                        onClick = {
                                            viewModel.clearGlobalSearch()
                                            onOpenTrainDetails(result.train.trainNumber)
                                        }
                                    )
                                }
                                is GlobalSearchResult.StationResult -> {
                                    GlobalResultRow(
                                        title = result.station.displayName,
                                        subtitle = "${result.station.city}, ${result.station.state}",
                                        icon = Icons.Default.Train,
                                        onClick = {
                                            viewModel.clearGlobalSearch()
                                            onOpenStationDetails(result.station.code)
                                        }
                                    )
                                }
                            }
                            if (idx < uiState.globalResults.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }
        }

        item {
            JourneySearchCard(
                fromQuery = uiState.fromQuery,
                selectedFrom = uiState.selectedFromStation,
                fromSuggestions = uiState.fromSuggestions,
                toQuery = uiState.toQuery,
                selectedTo = uiState.selectedToStation,
                toSuggestions = uiState.toSuggestions,
                journeyDateMillis = uiState.journeyDateMillis,
                validationError = uiState.validationError,
                onFromQueryChange = viewModel::onFromQueryChange,
                onFromStationSelected = viewModel::onFromStationSelected,
                onClearFrom = viewModel::clearFromStation,
                onToQueryChange = viewModel::onToQueryChange,
                onToStationSelected = viewModel::onToStationSelected,
                onClearTo = viewModel::clearToStation,
                onSwapStations = viewModel::swapStations,
                onDateChange = viewModel::onJourneyDateChange,
                onSearch = {
                    viewModel.validateAndSearch(onSearchTrains)
                }
            )
        }

        item {
            QuickActions(
                onTrackClick = onOpenLiveTracking,
                onPnrClick = { onOpenPnr("") },
                onBookClick = onOpenBooking,
                onMapClick = onOpenMap,
                onAiClick = onOpenAiAssistant
            )
        }

        uiState.liveJourney?.let { live ->
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Live Journey",
                        actionText = "Track all",
                        onActionClick = onOpenLiveTracking
                    )
                    LiveJourneyCard(
                        liveStatus = live,
                        onClick = { onOpenLiveTrackingDetail(live.trainNumber) }
                    )
                }
            }
        }

        if (uiState.recentSearches.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Recent Searches")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(uiState.recentSearches) { recent ->
                            AssistChip(
                                onClick = {
                                    onSearchTrains(
                                        recent.fromCode,
                                        recent.toCode,
                                        recent.journeyDateMillis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null
                                    )
                                },
                                label = {
                                    Column {
                                        Text(
                                            text = "${recent.fromCode} → ${recent.toCode}",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = formatJourneyDate(recent.journeyDateMillis),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        if (uiState.popularRoutes.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Popular Corridors")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(uiState.popularRoutes) { route ->
                            GatiXCard(
                                modifier = Modifier.width(230.dp),
                                onClick = {
                                    onSearchTrains(
                                        route.fromStation.code,
                                        route.toStation.code,
                                        uiState.journeyDateMillis
                                    )
                                }
                            ) {
                                Text(
                                    text = route.tagline,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = route.fromStation.code,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = route.toStation.code,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${route.trainCountLabel} • Fastest ${route.fastestDurationLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenAiAssistant),
                color = AssistantColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = AssistantColor
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ask GatiX AI Assistant",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Locomotive specs, coach layouts, routes & railway terms",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = AssistantColor
                    )
                }
            }
        }

        if (uiState.announcements.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Railway Updates & Notices")
                    uiState.announcements.forEach { notice ->
                        GatiXCard(contentPadding = 14.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = notice.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                DataSourceBadge(label = notice.tag)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = notice.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun GlobalResultRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
