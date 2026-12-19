package com.gatix.presentation.train_search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import com.gatix.domain.model.CoachType
import com.gatix.domain.model.TimeSlotFilter
import com.gatix.domain.model.Train
import com.gatix.domain.model.TrainSearchFilter
import com.gatix.domain.model.TrainSortOption
import com.gatix.domain.model.TrainType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TrainSearchViewModel : ViewModel() {

    private val searchTrainsUseCase = AppModule.searchTrainsUseCase
    private val getStationDetailsUseCase = AppModule.getStationDetailsUseCase
    private val observeFavoritesUseCase = AppModule.observeFavoritesUseCase
    private val toggleFavoriteUseCase = AppModule.toggleFavoriteUseCase

    private val _uiState = MutableStateFlow(TrainSearchUiState())
    val uiState = _uiState.asStateFlow()

    private var allMatchingTrains: List<Train> = emptyList()

    init {
        viewModelScope.launch {
            observeFavoritesUseCase.observeKeys().collect { keys ->
                _uiState.update { it.copy(favoriteKeys = keys) }
            }
        }
    }

    fun load(fromCode: String, toCode: String, dateMillis: Long) {
        if (_uiState.value.fromCode == fromCode &&
            _uiState.value.toCode == toCode &&
            _uiState.value.journeyDateMillis == dateMillis &&
            allMatchingTrains.isNotEmpty()
        ) {
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    fromCode = fromCode,
                    toCode = toCode,
                    journeyDateMillis = dateMillis,
                    isLoading = true
                )
            }
            val from = getStationDetailsUseCase(fromCode)
            val to = getStationDetailsUseCase(toCode)
            allMatchingTrains = searchTrainsUseCase(fromCode, toCode, dateMillis, _uiState.value.filter)
            _uiState.update {
                it.copy(
                    fromStation = from,
                    toStation = to,
                    results = searchTrainsUseCase.applyTrainFilters(allMatchingTrains, it.filter),
                    isLoading = false
                )
            }
        }
    }

    fun setSortOption(option: TrainSortOption) {
        updateFilter { it.copy(sortOption = option) }
    }

    fun toggleTrainType(type: TrainType) {
        updateFilter { f ->
            val next = if (type in f.trainTypes) f.trainTypes - type else f.trainTypes + type
            f.copy(trainTypes = next)
        }
    }

    fun toggleClassFilter(coachType: CoachType) {
        updateFilter { f ->
            val next = if (coachType in f.classes) f.classes - coachType else f.classes + coachType
            f.copy(classes = next)
        }
    }

    fun setDepartureSlot(slot: TimeSlotFilter) {
        updateFilter { it.copy(departureSlot = slot) }
    }

    fun clearFilters() {
        updateFilter { TrainSearchFilter(sortOption = it.sortOption) }
    }

    fun toggleFavorite(train: Train) {
        viewModelScope.launch {
            toggleFavoriteUseCase.toggleTrain(train)
        }
    }

    private fun updateFilter(transform: (TrainSearchFilter) -> TrainSearchFilter) {
        _uiState.update { state ->
            val newFilter = transform(state.filter)
            state.copy(
                filter = newFilter,
                results = searchTrainsUseCase.applyTrainFilters(allMatchingTrains, newFilter)
            )
        }
    }
}
