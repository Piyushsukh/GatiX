package com.gatix.presentation.map

import com.gatix.domain.model.LiveTrainStatus
import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.TrainRoute

data class RailwayMapUiState(
    val stations: List<RailwayStation> = emptyList(),
    val liveTrains: List<LiveTrainStatus> = emptyList(),
    val focusedRoute: TrainRoute? = null,
    val focusedTrain: LiveTrainStatus? = null
)
