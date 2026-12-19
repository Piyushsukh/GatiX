package com.gatix.presentation.pnr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import com.gatix.domain.model.ValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PnrViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PnrUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val samples = AppModule.getPnrStatusUseCase.getSamplePnrs()
            _uiState.update { it.copy(samplePnrs = samples) }
        }
    }

    fun onInputChange(value: String) {
        val cleaned = value.filter { it.isDigit() }.take(10)
        _uiState.update {
            it.copy(pnrInput = cleaned, validationError = null, notFoundMessage = null)
        }
    }

    fun lookup(overridePnr: String? = null) {
        val target = overridePnr ?: _uiState.value.pnrInput
        if (overridePnr != null) {
            _uiState.update { it.copy(pnrInput = overridePnr) }
        }
        val validation = AppModule.validatePnrUseCase(target)
        if (validation is ValidationResult.Invalid) {
            _uiState.update {
                it.copy(validationError = validation.message, status = null, notFoundMessage = null)
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, validationError = null, notFoundMessage = null, status = null)
            }
            val result = AppModule.getPnrStatusUseCase(target)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    status = result,
                    notFoundMessage = if (result == null) {
                        "PNR $target is not in the local sample dataset. Try a sample PNR above."
                    } else null
                )
            }
        }
    }
}
