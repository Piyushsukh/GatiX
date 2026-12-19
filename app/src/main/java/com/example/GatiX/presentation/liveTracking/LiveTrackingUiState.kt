package com.gatix.presentation.liveTracking

import com.gatix.domain.model.LiveTrainStatus
import com.gatix.domain.model.TrainRoute

data class LiveTrackingUiState(
    val liveTrains: List<LiveTrainStatus> = emptyList(),
    val selectedTrainNumber: String = "12951",
    val selectedStatus: LiveTrainStatus? = null,
    val selectedRoute: TrainRoute? = null,
    val isLoading: Boolean = true
)
