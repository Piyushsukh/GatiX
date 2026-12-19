package com.gatix.presentation.train_details

import com.gatix.domain.model.LiveTrainStatus
import com.gatix.domain.model.Locomotive
import com.gatix.domain.model.Train
import com.gatix.domain.model.TrainComposition
import com.gatix.domain.model.TrainRoute

data class TrainDetailsUiState(
    val train: Train? = null,
    val route: TrainRoute? = null,
    val locomotive: Locomotive? = null,
    val composition: TrainComposition? = null,
    val liveStatus: LiveTrainStatus? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = true,
    val loadedTrainNumber: String = ""
)
