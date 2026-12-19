package com.gatix.presentation.station_details

import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.StationScheduleEntry

data class StationDetailsUiState(
    val station: RailwayStation? = null,
    val schedule: List<StationScheduleEntry> = emptyList(),
    val isFavorite: Boolean = false,
    val isLoading: Boolean = true,
    val loadedCode: String = ""
)
