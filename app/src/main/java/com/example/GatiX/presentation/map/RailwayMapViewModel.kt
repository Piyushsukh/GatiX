package com.gatix.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RailwayMapViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RailwayMapUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val stations = AppModule.getAllStationsUseCase()
            _uiState.update { it.copy(stations = stations) }
        }
        viewModelScope.launch {
            AppModule.observeAllLiveTrainsUseCase().collect { list ->
                _uiState.update { state ->
                    val focused = state.focusedTrain?.let { cur ->
                        list.firstOrNull { it.trainNumber == cur.trainNumber }
                    } ?: state.focusedTrain
                    state.copy(liveTrains = list, focusedTrain = focused)
                }
            }
        }
    }

    fun focusTrain(trainNumber: String) {
        if (trainNumber.isBlank()) return
        viewModelScope.launch {
            val route = AppModule.getTrainRouteUseCase(trainNumber)
            val focused = _uiState.value.liveTrains.firstOrNull { it.trainNumber == trainNumber }
            _uiState.update { it.copy(focusedRoute = route, focusedTrain = focused) }
        }
    }
}
