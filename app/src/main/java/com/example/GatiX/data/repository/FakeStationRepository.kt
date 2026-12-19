package com.gatix.data.repository

import com.gatix.data.local.mock.MockStationData
import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.StationScheduleEntry
import com.gatix.domain.repository.StationRepository

class FakeStationRepository : StationRepository {
    override suspend fun getAllStations(): List<RailwayStation> = MockStationData.stations

    override suspend fun searchStations(query: String): List<RailwayStation> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        return MockStationData.stations.filter { station ->
            station.name.contains(q, ignoreCase = true) ||
                station.code.contains(q, ignoreCase = true) ||
                station.city.contains(q, ignoreCase = true) ||
                station.state.contains(q, ignoreCase = true)
        }
    }

    override suspend fun getStationByCode(code: String): RailwayStation? =
        MockStationData.byCode[code.uppercase()]

    override suspend fun getPopularStations(): List<RailwayStation> =
        MockStationData.popularStationCodes.mapNotNull { MockStationData.byCode[it] }

    override suspend fun getStationSchedule(stationCode: String): List<StationScheduleEntry> =
        MockStationData.buildSampleScheduleFor(stationCode.uppercase())
}
