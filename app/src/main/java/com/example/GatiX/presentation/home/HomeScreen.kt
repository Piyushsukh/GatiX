
package com.gatix.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.GatiX.presentation.home.components.LiveJourneyCard
import com.example.GatiX.presentation.home.components.QuickActions
import com.example.GatiX.presentation.home.components.WelcomeHeader

import com.gatix.presentation.home.components.JourneySearchCard
import com.gatix.presentation.components.*

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var searchQuery by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // Welcome
        WelcomeHeader(
            userName = uiState.userName
        )

        // Global search
        GatiXSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Search trains, stations, PNR..."
        )

        // Journey search
        JourneySearchCard(
            fromStation = uiState.fromStation,
            toStation = uiState.toStation,
            journeyDate = uiState.journeyDate,
            onFromChange = viewModel::onFromStationChange,
            onToChange = viewModel::onToStationChange,
            onSwapStations = viewModel::swapStations,
            onDateChange = viewModel::onJourneyDateChange,
            onSearch = viewModel::searchTrains
        )

        // Quick actions
        QuickActions()

        // Live journey
        SectionHeader(
            title = "Live Journey",
            actionText = "See all",
            onActionClick = {}
        )

        LiveJourneyCard()

        // Recent searches
        SectionHeader(
            title = "Recent Searches"
        )

        Text(
            text = "Your recent searches will appear here.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
