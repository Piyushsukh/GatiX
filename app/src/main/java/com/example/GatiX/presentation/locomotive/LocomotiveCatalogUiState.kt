package com.gatix.presentation.locomotive

import com.gatix.domain.model.Locomotive

data class LocomotiveCatalogUiState(
    val locomotives: List<Locomotive> = emptyList()
)
