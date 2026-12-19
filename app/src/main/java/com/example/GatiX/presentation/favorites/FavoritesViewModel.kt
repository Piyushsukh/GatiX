package com.gatix.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FavoritesViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            AppModule.observeFavoritesUseCase().collect { list ->
                _uiState.update { it.copy(favorites = list) }
            }
        }
    }

    fun remove(key: String) {
        viewModelScope.launch {
            AppModule.toggleFavoriteUseCase.remove(key)
        }
    }
}
