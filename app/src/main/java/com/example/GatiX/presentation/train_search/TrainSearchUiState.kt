package com.gatix.presentation.train_search

import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.Train
import com.gatix.domain.model.TrainSearchFilter

data class TrainSearchUiState(
    val fromStation: RailwayStation? = null,
    val toStation: RailwayStation? = null,
    val fromCode: String = "",
    val toCode: String = "",
    val journeyDateMillis: Long = 0L,
    val filter: TrainSearchFilter = TrainSearchFilter(),
    val results: List<Train> = emptyList(),
    val favoriteKeys: Set<String> = emptySet(),
    val isLoading: Boolean = true
)
