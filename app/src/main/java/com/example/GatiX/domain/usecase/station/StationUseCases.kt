package com.gatix.domain.usecase.station

import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.StationScheduleEntry
import com.gatix.domain.repository.StationRepository

class SearchStationsUseCase(private val repository: StationRepository) {
    suspend operator fun invoke(query: String): List<RailwayStation> =
        if (query.isBlank()) emptyList() else repository.searchStations(query.trim())
}

class GetAllStationsUseCase(private val repository: StationRepository) {
    suspend operator fun invoke(): List<RailwayStation> = repository.getAllStations()
}

class GetPopularStationsUseCase(private val repository: StationRepository) {
    suspend operator fun invoke(): List<RailwayStation> = repository.getPopularStations()
}

class GetStationDetailsUseCase(private val repository: StationRepository) {
    suspend operator fun invoke(stationCode: String): RailwayStation? =
        repository.getStationByCode(stationCode)
}

class GetStationScheduleUseCase(private val repository: StationRepository) {
    suspend operator fun invoke(stationCode: String): List<StationScheduleEntry> =
        repository.getStationSchedule(stationCode)
}
