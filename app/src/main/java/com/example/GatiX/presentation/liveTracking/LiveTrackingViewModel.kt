package com.gatix.presentation.liveTracking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LiveTrackingViewModel : ViewModel() {

    private val observeAllLiveTrainsUseCase = AppModule.observeAllLiveTrainsUseCase
    private val observeLiveTrainStatusUseCase = AppModule.observeLiveTrainStatusUseCase
    private val getTrainRouteUseCase = AppModule.getTrainRouteUseCase

    private val _uiState = MutableStateFlow(LiveTrackingUiState())
    val uiState = _uiState.asStateFlow()

    private var focusJob: Job? = null

    init {
        viewModelScope.launch {
            observeAllLiveTrainsUseCase().collect { list ->
                _uiState.update { it.copy(liveTrains = list, isLoading = false) }
            }
        }
        selectTrain("12951")
    }

    fun selectTrain(trainNumber: String) {
        if (trainNumber.isBlank()) return
        _uiState.update { it.copy(selectedTrainNumber = trainNumber) }
        focusJob?.cancel()
        focusJob = viewModelScope.launch {
            val route = getTrainRouteUseCase(trainNumber)
            _uiState.update { it.copy(selectedRoute = route) }
            observeLiveTrainStatusUseCase(trainNumber).collect { status ->
                _uiState.update { it.copy(selectedStatus = status) }
            }
        }
    }
}
