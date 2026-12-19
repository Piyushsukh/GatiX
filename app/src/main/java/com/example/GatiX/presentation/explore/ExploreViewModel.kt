package com.gatix.presentation.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import com.gatix.domain.model.Train
import com.gatix.domain.model.TrainType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExploreViewModel : ViewModel() {

    private val getAllTrainsUseCase = AppModule.getAllTrainsUseCase
    private val getPopularStationsUseCase = AppModule.getPopularStationsUseCase
    private val getPopularRoutesUseCase = AppModule.getPopularRoutesUseCase

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val trains = getAllTrainsUseCase()
            val stations = getPopularStationsUseCase()
            val routes = getPopularRoutesUseCase()
            _uiState.update {
                it.copy(
                    allTrains = trains,
                    filteredTrains = trains,
                    popularStations = stations,
                    popularRoutes = routes,
                    isLoading = false
                )
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                query = query,
                filteredTrains = filterTrains(state.allTrains, query, state.selectedCategory)
            )
        }
    }

    fun onCategorySelect(type: TrainType?) {
        _uiState.update { state ->
            val next = if (state.selectedCategory == type) null else type
            state.copy(
                selectedCategory = next,
                filteredTrains = filterTrains(state.allTrains, state.query, next)
            )
        }
    }

    private fun filterTrains(
        trains: List<Train>,
        query: String,
        category: TrainType?
    ): List<Train> {
        val q = query.trim()
        return trains.filter { train ->
            val catOk = category == null || train.trainType == category
            val qOk = q.isEmpty() ||
                train.trainNumber.contains(q, ignoreCase = true) ||
                train.trainName.contains(q, ignoreCase = true) ||
                train.source.name.contains(q, ignoreCase = true) ||
                train.destination.name.contains(q, ignoreCase = true) ||
                train.source.code.contains(q, ignoreCase = true) ||
                train.destination.code.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }
}
