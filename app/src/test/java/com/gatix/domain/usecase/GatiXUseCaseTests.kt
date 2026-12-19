package com.gatix.domain.usecase

import com.gatix.data.local.mock.MockStationData
import com.gatix.data.repository.FakeTrainRepository
import com.gatix.domain.model.CoachType
import com.gatix.domain.model.PassengerInput
import com.gatix.domain.model.QuotaType
import com.gatix.domain.model.TimeSlotFilter
import com.gatix.domain.model.TrainSearchFilter
import com.gatix.domain.model.TrainSortOption
import com.gatix.domain.model.TrainType
import com.gatix.domain.model.ValidationResult
import com.gatix.domain.usecase.booking.CalculateFareUseCase
import com.gatix.domain.usecase.booking.ValidatePassengersUseCase
import com.gatix.domain.usecase.pnr.ValidatePnrUseCase
import com.gatix.domain.usecase.train.SearchTrainsUseCase
import com.gatix.domain.usecase.train.ValidateJourneySearchUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GatiXUseCaseTests {

    private val validateJourney = ValidateJourneySearchUseCase()
    private val validatePnr = ValidatePnrUseCase()
    private val calculateFare = CalculateFareUseCase()
    private val validatePassengers = ValidatePassengersUseCase()

    @Test
    fun journeySearch_rejectsEmptyOrSameOrPastDate() {
        val ndls = MockStationData.get("NDLS")
        val mmct = MockStationData.get("MMCT")
        val today = 1_700_000_000_000L

        assertTrue(validateJourney(null, mmct, today, today) is ValidationResult.Invalid)
        assertTrue(validateJourney(ndls, null, today, today) is ValidationResult.Invalid)
        assertTrue(validateJourney(ndls, ndls, today, today) is ValidationResult.Invalid)
        assertTrue(validateJourney(ndls, mmct, today - 1000L, today) is ValidationResult.Invalid)
        assertEquals(ValidationResult.Valid, validateJourney(ndls, mmct, today, today))
    }

    @Test
    fun pnrValidation_acceptsOnlyTenDigits() {
        assertTrue(validatePnr("") is ValidationResult.Invalid)
        assertTrue(validatePnr("12345") is ValidationResult.Invalid)
        assertTrue(validatePnr("12345abcde") is ValidationResult.Invalid)
        assertEquals(ValidationResult.Valid, validatePnr("1234567890"))
    }

    @Test
    fun fareCalculation_addsTatkalAndAcGst() {
        val generalAc = calculateFare(
            baseFarePerPassenger = 2000,
            passengerCount = 2,
            quota = QuotaType.GENERAL,
            coachType = CoachType.A3
        )
        assertEquals(4000, generalAc.subtotal)
        assertEquals(0, generalAc.quotaCharge)
        assertEquals(120, generalAc.reservationAndSuperfastFee)
        assertEquals(206, generalAc.gstAmount)
        assertEquals(4326, generalAc.totalFare)

        val tatkalAc = calculateFare(
            baseFarePerPassenger = 2000,
            passengerCount = 1,
            quota = QuotaType.TATKAL,
            coachType = CoachType.A3
        )
        assertEquals(500, tatkalAc.quotaCharge)

        val generalSleeper = calculateFare(
            baseFarePerPassenger = 800,
            passengerCount = 1,
            quota = QuotaType.GENERAL,
            coachType = CoachType.SL
        )
        assertEquals(0, generalSleeper.gstAmount)
    }

    @Test
    fun passengerValidation_checksNameAndAgeBounds() {
        assertTrue(validatePassengers(emptyList()) is ValidationResult.Invalid)
        assertTrue(validatePassengers(listOf(PassengerInput(1, name = "A", age = "25"))) is ValidationResult.Invalid)
        assertTrue(validatePassengers(listOf(PassengerInput(1, name = "Riya", age = "0"))) is ValidationResult.Invalid)
        assertEquals(
            ValidationResult.Valid,
            validatePassengers(listOf(PassengerInput(1, name = "Riya", age = "28")))
        )
    }

    @Test
    fun trainSearch_filtersAndSortsByDurationAndType() = runBlocking {
        val useCase = SearchTrainsUseCase(FakeTrainRepository())
        val results = useCase(
            fromCode = "NDLS",
            toCode = "MMCT",
            journeyDateMillis = 1_700_000_000_000L,
            filter = TrainSearchFilter(
                sortOption = TrainSortOption.DURATION_ASC,
                trainTypes = setOf(TrainType.RAJDHANI),
                departureSlot = TimeSlotFilter.AFTERNOON
            )
        )
        assertEquals(1, results.size)
        assertEquals("12952", results.first().trainNumber)
    }
}
