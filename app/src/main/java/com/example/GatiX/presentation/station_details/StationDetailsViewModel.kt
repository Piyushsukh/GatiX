package com.gatix.presentation.station_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StationDetailsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(StationDetailsUiState())
    val uiState = _uiState.asStateFlow()
    private var favJob: Job? = null

    fun load(stationCode: String) {
        if (_uiState.value.loadedCode == stationCode && !_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadedCode = stationCode) }
            val station = AppModule.getStationDetailsUseCase(stationCode)
            val schedule = AppModule.getStationScheduleUseCase(stationCode)
            _uiState.update {
                it.copy(station = station, schedule = schedule, isLoading = false)
            }
        }
        favJob?.cancel()
        favJob = viewModelScope.launch {
            AppModule.observeFavoritesUseCase.observeKeys().collect { keys ->
                _uiState.update { it.copy(isFavorite = "station_$stationCode" in keys) }
            }
        }
    }

    fun toggleFavorite() {
        val station = _uiState.value.station ?: return
        viewModelScope.launch {
            AppModule.toggleFavoriteUseCase.toggleStation(station)
        }
    }
}
