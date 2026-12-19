package com.gatix.presentation.locomotive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LocomotiveCatalogViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LocomotiveCatalogUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val list = AppModule.getAllLocomotiveClassesUseCase()
            _uiState.update { it.copy(locomotives = list) }
        }
    }
}
