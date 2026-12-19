package com.gatix.domain.repository

import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.StationScheduleEntry

interface StationRepository {
    suspend fun getAllStations(): List<RailwayStation>
    suspend fun searchStations(query: String): List<RailwayStation>
    suspend fun getStationByCode(code: String): RailwayStation?
    suspend fun getPopularStations(): List<RailwayStation>
    suspend fun getStationSchedule(stationCode: String): List<StationScheduleEntry>
}
