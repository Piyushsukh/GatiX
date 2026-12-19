package com.gatix.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificationsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            AppModule.observeNotificationsUseCase().collect { list ->
                _uiState.update { it.copy(notifications = list) }
            }
        }
    }

    fun markRead(id: String) {
        viewModelScope.launch { AppModule.manageNotificationsUseCase.markRead(id) }
    }

    fun markAllRead() {
        viewModelScope.launch { AppModule.manageNotificationsUseCase.markAllRead() }
    }
}
