package com.gatix.presentation.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gatix.domain.model.FavoriteItem
import com.gatix.presentation.components.ErrorView
import com.gatix.presentation.components.GatiXCard
import com.gatix.presentation.components.startOfTodayMillis

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onOpenTrainDetails: (String) -> Unit,
    onOpenStationDetails: (String) -> Unit,
    onSearchRoute: (fromCode: String, toCode: String, dateMillis: Long) -> Unit,
    viewModel: FavoritesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favorites = uiState.favorites

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Saved Favourites", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        if (favorites.isEmpty()) {
            ErrorView(
                title = "No saved items yet",
                message = "Save trains from Search/Details or bookmark stations to access them quickly here.",
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favorites, key = { it.key }) { item ->
                    when (item) {
                        is FavoriteItem.TrainFav -> FavoriteRow(
                            icon = Icons.Default.Train,
                            badge = "Train",
                            title = "${item.train.trainNumber} • ${item.train.trainName}",
                            subtitle = "${item.train.source.code} → ${item.train.destination.code} • ${item.train.formattedDuration}",
                            onClick = { onOpenTrainDetails(item.train.trainNumber) },
                            onRemove = { viewModel.remove(item.key) }
                        )
                        is FavoriteItem.StationFav -> FavoriteRow(
                            icon = Icons.Default.LocationCity,
                            badge = "Station",
                            title = item.station.displayName,
                            subtitle = "${item.station.city}, ${item.station.state}",
                            onClick = { onOpenStationDetails(item.station.code) },
                            onRemove = { viewModel.remove(item.key) }
                        )
                        is FavoriteItem.RouteFav -> FavoriteRow(
                            icon = Icons.Default.Route,
                            badge = "Route",
                            title = "${item.from.code} → ${item.to.code}",
                            subtitle = "${item.from.name} to ${item.to.name}",
                            onClick = { onSearchRoute(item.from.code, item.to.code, startOfTodayMillis()) },
                            onRemove = { viewModel.remove(item.key) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badge: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    GatiXCard(contentPadding = 12.dp, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(badge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
