package com.gatix.data.local

import com.gatix.data.local.mock.MockStationData
import com.gatix.domain.model.RailwayStation

object StationData {
    val stations: List<RailwayStation>
        get() = MockStationData.stations
}
