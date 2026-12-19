package com.gatix.presentation.ticket_booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import com.gatix.domain.model.CoachType
import com.gatix.domain.model.PassengerInput
import com.gatix.domain.model.QuotaType
import com.gatix.domain.model.Train
import com.gatix.domain.model.ValidationResult
import com.gatix.presentation.components.startOfTodayMillis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TicketBookingViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(TicketBookingUiState())
    val uiState = _uiState.asStateFlow()

    fun load(trainNumber: String, dateMillis: Long) {
        viewModelScope.launch {
            val all = AppModule.getAllTrainsUseCase()
            val selected = all.firstOrNull { it.trainNumber == trainNumber } ?: all.firstOrNull()
            val cls = selected?.availableClasses?.firstOrNull()?.coachType ?: CoachType.A3
            val date = if (dateMillis > 0L) dateMillis else startOfTodayMillis()
            _uiState.update {
                it.copy(
                    availableTrains = all,
                    selectedTrain = selected,
                    selectedClass = cls,
                    journeyDateMillis = date
                )
            }
            recalcFare()
        }
    }

    fun selectTrain(train: Train) {
        _uiState.update {
            it.copy(
                selectedTrain = train,
                selectedClass = train.availableClasses.firstOrNull()?.coachType ?: CoachType.A3,
                validationError = null
            )
        }
        recalcFare()
    }

    fun selectClass(coachType: CoachType) {
        _uiState.update { it.copy(selectedClass = coachType) }
        recalcFare()
    }

    fun selectQuota(quota: QuotaType) {
        _uiState.update { it.copy(selectedQuota = quota) }
        recalcFare()
    }

    fun addPassenger() {
        _uiState.update { state ->
            if (state.passengers.size >= 4) return@update state
            val nextId = (state.passengers.maxOfOrNull { it.id } ?: 0) + 1
            state.copy(passengers = state.passengers + PassengerInput(id = nextId))
        }
        recalcFare()
    }

    fun removePassenger(id: Int) {
        _uiState.update { state ->
            if (state.passengers.size <= 1) return@update state
            state.copy(passengers = state.passengers.filterNot { it.id == id })
        }
        recalcFare()
    }

    fun updatePassengerName(id: Int, name: String) {
        _uiState.update { state ->
            state.copy(
                passengers = state.passengers.map { if (it.id == id) it.copy(name = name) else it },
                validationError = null
            )
        }
    }

    fun updatePassengerAge(id: Int, age: String) {
        _uiState.update { state ->
            state.copy(
                passengers = state.passengers.map {
                    if (it.id == id) it.copy(age = age.filter { c -> c.isDigit() }.take(3)) else it
                },
                validationError = null
            )
        }
    }

    fun confirmDemoBooking() {
        val state = _uiState.value
        val train = state.selectedTrain ?: return
        val validation = AppModule.validatePassengersUseCase(state.passengers)
        if (validation is ValidationResult.Invalid) {
            _uiState.update { it.copy(validationError = validation.message) }
            return
        }
        val fare = state.fareBreakdown ?: return
        viewModelScope.launch {
            val booking = AppModule.createDemoBookingUseCase(
                train = train,
                fromStation = train.source,
                toStation = train.destination,
                journeyDateMillis = state.journeyDateMillis,
                travelClass = state.selectedClass,
                quota = state.selectedQuota,
                passengers = state.passengers,
                fareBreakdown = fare
            )
            _uiState.update { it.copy(confirmedDemoBooking = booking) }
        }
    }

    private fun recalcFare() {
        val state = _uiState.value
        val train = state.selectedTrain ?: return
        val base = train.availableClasses.firstOrNull { it.coachType == state.selectedClass }?.baseFareInr ?: 1000
        val breakdown = AppModule.calculateFareUseCase(
            baseFarePerPassenger = base,
            passengerCount = state.passengers.size,
            quota = state.selectedQuota,
            coachType = state.selectedClass
        )
        _uiState.update { it.copy(fareBreakdown = breakdown) }
    }
}
