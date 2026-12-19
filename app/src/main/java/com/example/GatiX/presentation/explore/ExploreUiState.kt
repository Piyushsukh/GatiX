package com.gatix.presentation.explore

import com.gatix.domain.model.PopularRoute
import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.Train
import com.gatix.domain.model.TrainType

data class ExploreUiState(
    val query: String = "",
    val selectedCategory: TrainType? = null,
    val allTrains: List<Train> = emptyList(),
    val filteredTrains: List<Train> = emptyList(),
    val popularStations: List<RailwayStation> = emptyList(),
    val popularRoutes: List<PopularRoute> = emptyList(),
    val isLoading: Boolean = true
)
