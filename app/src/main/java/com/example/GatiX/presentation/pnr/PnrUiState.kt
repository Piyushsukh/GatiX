package com.gatix.presentation.pnr

import com.gatix.domain.model.PnrStatus

data class PnrUiState(
    val pnrInput: String = "",
    val validationError: String? = null,
    val samplePnrs: List<String> = emptyList(),
    val status: PnrStatus? = null,
    val notFoundMessage: String? = null,
    val isLoading: Boolean = false
)
