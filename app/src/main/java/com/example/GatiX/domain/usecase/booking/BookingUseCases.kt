package com.gatix.domain.usecase.booking

import com.gatix.domain.model.CoachType
import com.gatix.domain.model.DemoBooking
import com.gatix.domain.model.FareBreakdown
import com.gatix.domain.model.PassengerInput
import com.gatix.domain.model.QuotaType
import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.Train
import com.gatix.domain.model.ValidationResult
import com.gatix.domain.repository.BookingRepository
import kotlinx.coroutines.flow.Flow
import kotlin.math.roundToInt

class CalculateFareUseCase {
    operator fun invoke(
        baseFarePerPassenger: Int,
        passengerCount: Int,
        quota: QuotaType,
        coachType: CoachType
    ): FareBreakdown {
        val count = passengerCount.coerceAtLeast(1)
        val quotaCharge = when (quota) {
            QuotaType.TATKAL -> (baseFarePerPassenger * 0.25).roundToInt().coerceAtLeast(100) * count
            QuotaType.GENERAL, QuotaType.LADIES, QuotaType.SENIOR_CITIZEN -> 0
        }
        val reservationFee = if (coachType == CoachType.SL || coachType == CoachType.S2) 45 * count else 60 * count
        val isAc = coachType in setOf(CoachType.A1, CoachType.A2, CoachType.A3, CoachType.E3, CoachType.CC, CoachType.EC)
        val gst = if (isAc) ((baseFarePerPassenger * count + quotaCharge + reservationFee) * 0.05).roundToInt() else 0
        return FareBreakdown(
            baseFarePerPassenger = baseFarePerPassenger,
            passengerCount = count,
            quotaCharge = quotaCharge,
            reservationAndSuperfastFee = reservationFee,
            gstAmount = gst
        )
    }
}

class ValidatePassengersUseCase {
    operator fun invoke(passengers: List<PassengerInput>): ValidationResult {
        if (passengers.isEmpty()) {
            return ValidationResult.Invalid("Add at least one passenger to continue.")
        }
        passengers.forEachIndexed { index, p ->
            if (p.name.trim().length < 2) {
                return ValidationResult.Invalid("Enter a valid name for Passenger ${index + 1}.")
            }
            val age = p.age.trim().toIntOrNull()
            if (age == null || age !in 1..120) {
                return ValidationResult.Invalid("Enter a valid age (1–120) for Passenger ${index + 1}.")
            }
        }
        return ValidationResult.Valid
    }
}

class CreateDemoBookingUseCase(private val repository: BookingRepository) {
    suspend operator fun invoke(
        train: Train,
        fromStation: RailwayStation,
        toStation: RailwayStation,
        journeyDateMillis: Long,
        travelClass: CoachType,
        quota: QuotaType,
        passengers: List<PassengerInput>,
        fareBreakdown: FareBreakdown
    ): DemoBooking {
        val randomSuffix = (100000..999999).random()
        val booking = DemoBooking(
            bookingId = "DEMO-$randomSuffix",
            demoPnr = "0000$randomSuffix",
            trainNumber = train.trainNumber,
            trainName = train.trainName,
            fromStation = fromStation,
            toStation = toStation,
            journeyDateMillis = journeyDateMillis,
            departureTime = train.departureTime,
            arrivalTime = train.arrivalTime,
            travelClass = travelClass,
            quota = quota,
            passengers = passengers,
            fareBreakdown = fareBreakdown,
            isDemoBooking = true
        )
        repository.saveDemoBooking(booking)
        return booking
    }
}

class ObserveDemoBookingsUseCase(private val repository: BookingRepository) {
    operator fun invoke(): Flow<List<DemoBooking>> = repository.observeBookings()
}
