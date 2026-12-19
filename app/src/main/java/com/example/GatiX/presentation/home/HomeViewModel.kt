
package com.gatix.presentation.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    fun onFromStationChange(value: String) {
        _uiState.update {
            it.copy(fromStation = value)
        }
    }

    fun onToStationChange(value: String) {
        _uiState.update {
            it.copy(toStation = value)
        }
    }

    fun swapStations() {
        _uiState.update { state ->
            state.copy(
                fromStation = state.toStation,
                toStation = state.fromStation
            )
        }
    }

    fun onJourneyDateChange(date: Long) {
        _uiState.update {
            it.copy(journeyDate = date)
        }
    }

    fun searchTrains() {
        val state = _uiState.value

        if (
            state.fromStation.isBlank() ||
            state.toStation.isBlank() ||
            state.fromStation.equals(state.toStation, ignoreCase = true)
        ) {
            return
        }

        // Next: trigger the train-search use case.
    }
}
