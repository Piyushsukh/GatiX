package com.gatix.presentation.booking

import com.gatix.domain.model.DemoBooking

data class BookingsUiState(
    val bookings: List<DemoBooking> = emptyList()
)
