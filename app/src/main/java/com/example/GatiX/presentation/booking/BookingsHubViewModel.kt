package com.gatix.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BookingsHubViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(BookingsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            AppModule.observeDemoBookingsUseCase().collect { list ->
                _uiState.update { it.copy(bookings = list) }
            }
        }
    }
}
