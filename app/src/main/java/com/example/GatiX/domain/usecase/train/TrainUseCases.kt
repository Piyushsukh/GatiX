package com.gatix.domain.usecase.train

import com.gatix.domain.model.GlobalSearchResult
import com.gatix.domain.model.PopularRoute
import com.gatix.domain.model.RailwayAnnouncement
import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.RecentSearch
import com.gatix.domain.model.TimeSlotFilter
import com.gatix.domain.model.Train
import com.gatix.domain.model.TrainRoute
import com.gatix.domain.model.TrainSearchFilter
import com.gatix.domain.model.TrainSortOption
import com.gatix.domain.model.ValidationResult
import com.gatix.domain.repository.StationRepository
import com.gatix.domain.repository.TrainRepository
import kotlinx.coroutines.flow.Flow

class ValidateJourneySearchUseCase {
    operator fun invoke(
        fromStation: RailwayStation?,
        toStation: RailwayStation?,
        journeyDateMillis: Long,
        startOfTodayMillis: Long
    ): ValidationResult {
        if (fromStation == null) {
            return ValidationResult.Invalid("Please select a valid source station.")
        }
        if (toStation == null) {
            return ValidationResult.Invalid("Please select a valid destination station.")
        }
        if (fromStation.code.equals(toStation.code, ignoreCase = true)) {
            return ValidationResult.Invalid("Source and destination stations cannot be the same.")
        }
        if (journeyDateMillis < startOfTodayMillis) {
            return ValidationResult.Invalid("Journey date cannot be in the past.")
        }
        return ValidationResult.Valid
    }
}

class SearchTrainsUseCase(private val repository: TrainRepository) {
    suspend operator fun invoke(
        fromCode: String,
        toCode: String,
        journeyDateMillis: Long,
        filter: TrainSearchFilter = TrainSearchFilter()
    ): List<Train> {
        val raw = repository.searchTrainsBetween(fromCode, toCode, journeyDateMillis)
        return applyTrainFilters(raw, filter)
    }

    fun applyTrainFilters(trains: List<Train>, filter: TrainSearchFilter): List<Train> {
        val filtered = trains.filter { train ->
            val typeOk = filter.trainTypes.isEmpty() || train.trainType in filter.trainTypes
            val classOk = filter.classes.isEmpty() ||
                train.availableClasses.any { it.coachType in filter.classes }
            val depOk = matchesTimeSlot(train.departureTime, filter.departureSlot)
            val arrOk = matchesTimeSlot(train.arrivalTime, filter.arrivalSlot)
            typeOk && classOk && depOk && arrOk
        }
        return when (filter.sortOption) {
            TrainSortOption.DEPARTURE_ASC -> filtered.sortedBy { parseTimeMinutes(it.departureTime) }
            TrainSortOption.ARRIVAL_ASC -> filtered.sortedBy { parseTimeMinutes(it.arrivalTime) }
            TrainSortOption.DURATION_ASC -> filtered.sortedBy { it.durationMinutes }
        }
    }

    private fun matchesTimeSlot(time: String, slot: TimeSlotFilter): Boolean {
        if (slot == TimeSlotFilter.ALL) return true
        val hour = time.substringBefore(":").toIntOrNull() ?: return true
        return when (slot) {
            TimeSlotFilter.ALL -> true
            TimeSlotFilter.MORNING -> hour in 0..11
            TimeSlotFilter.AFTERNOON -> hour in 12..16
            TimeSlotFilter.EVENING -> hour in 17..20
            TimeSlotFilter.NIGHT -> hour in 21..23
        }
    }

    private fun parseTimeMinutes(time: String): Int {
        val parts = time.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 60 + m
    }
}

class GetTrainDetailsUseCase(private val repository: TrainRepository) {
    suspend operator fun invoke(trainNumber: String): Train? =
        repository.getTrainByNumber(trainNumber)
}

class GetAllTrainsUseCase(private val repository: TrainRepository) {
    suspend operator fun invoke(): List<Train> = repository.getAllTrains()
}

class GetTrainRouteUseCase(private val repository: TrainRepository) {
    suspend operator fun invoke(trainNumber: String): TrainRoute? =
        repository.getTrainRoute(trainNumber)
}

class GetPopularRoutesUseCase(private val repository: TrainRepository) {
    suspend operator fun invoke(): List<PopularRoute> = repository.getPopularRoutes()
}

class GetAnnouncementsUseCase(private val repository: TrainRepository) {
    suspend operator fun invoke(): List<RailwayAnnouncement> = repository.getAnnouncements()
}

class ObserveRecentSearchesUseCase(private val repository: TrainRepository) {
    operator fun invoke(): Flow<List<RecentSearch>> = repository.observeRecentSearches()
}

class AddRecentSearchUseCase(private val repository: TrainRepository) {
    suspend operator fun invoke(search: RecentSearch) = repository.addRecentSearch(search)
}

class GlobalSearchUseCase(
    private val trainRepository: TrainRepository,
    private val stationRepository: StationRepository
) {
    suspend operator fun invoke(query: String): List<GlobalSearchResult> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()

        val results = mutableListOf<GlobalSearchResult>()
        if (trimmed.length == 10 && trimmed.all { it.isDigit() }) {
            results += GlobalSearchResult.PnrHint(trimmed)
        }
        val trains = trainRepository.searchTrainsByQuery(trimmed)
        val stations = stationRepository.searchStations(trimmed)
        trains.take(6).forEach { results += GlobalSearchResult.TrainResult(it) }
        stations.take(6).forEach { results += GlobalSearchResult.StationResult(it) }
        return results
    }
}
