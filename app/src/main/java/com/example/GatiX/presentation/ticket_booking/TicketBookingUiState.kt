package com.gatix.presentation.ticket_booking

import com.gatix.domain.model.CoachType
import com.gatix.domain.model.DemoBooking
import com.gatix.domain.model.FareBreakdown
import com.gatix.domain.model.PassengerInput
import com.gatix.domain.model.QuotaType
import com.gatix.domain.model.Train
import com.gatix.presentation.components.startOfTodayMillis

data class TicketBookingUiState(
    val availableTrains: List<Train> = emptyList(),
    val selectedTrain: Train? = null,
    val selectedClass: CoachType = CoachType.A3,
    val selectedQuota: QuotaType = QuotaType.GENERAL,
    val journeyDateMillis: Long = startOfTodayMillis(),
    val passengers: List<PassengerInput> = listOf(PassengerInput(id = 1, name = "", age = "")),
    val fareBreakdown: FareBreakdown? = null,
    val validationError: String? = null,
    val confirmedDemoBooking: DemoBooking? = null
)
