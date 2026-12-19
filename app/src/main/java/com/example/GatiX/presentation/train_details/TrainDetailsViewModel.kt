package com.gatix.presentation.train_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TrainDetailsViewModel : ViewModel() {

    private val getTrainDetailsUseCase = AppModule.getTrainDetailsUseCase
    private val getTrainRouteUseCase = AppModule.getTrainRouteUseCase
    private val getLocomotiveForTrainUseCase = AppModule.getLocomotiveForTrainUseCase
    private val getCoachCompositionUseCase = AppModule.getCoachCompositionUseCase
    private val observeLiveTrainStatusUseCase = AppModule.observeLiveTrainStatusUseCase
    private val observeFavoritesUseCase = AppModule.observeFavoritesUseCase
    private val toggleFavoriteUseCase = AppModule.toggleFavoriteUseCase

    private val _uiState = MutableStateFlow(TrainDetailsUiState())
    val uiState = _uiState.asStateFlow()

    private var liveJob: Job? = null
    private var favJob: Job? = null

    fun load(trainNumber: String) {
        if (_uiState.value.loadedTrainNumber == trainNumber && !_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadedTrainNumber = trainNumber) }
            val train = getTrainDetailsUseCase(trainNumber)
            val route = getTrainRouteUseCase(trainNumber)
            val loco = getLocomotiveForTrainUseCase(trainNumber)
            val comp = getCoachCompositionUseCase(trainNumber)
            _uiState.update {
                it.copy(
                    train = train,
                    route = route,
                    locomotive = loco,
                    composition = comp,
                    isLoading = false
                )
            }
        }
        liveJob?.cancel()
        liveJob = viewModelScope.launch {
            observeLiveTrainStatusUseCase(trainNumber).collect { status ->
                _uiState.update { it.copy(liveStatus = status) }
            }
        }
        favJob?.cancel()
        favJob = viewModelScope.launch {
            observeFavoritesUseCase.observeKeys().collect { keys ->
                _uiState.update { it.copy(isFavorite = "train_$trainNumber" in keys) }
            }
        }
    }

    fun toggleFavorite() {
        val train = _uiState.value.train ?: return
        viewModelScope.launch {
            toggleFavoriteUseCase.toggleTrain(train)
        }
    }
}
