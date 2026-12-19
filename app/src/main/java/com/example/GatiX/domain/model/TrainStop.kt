package com.gatix.domain.model

data class TrainStop(
    val station: RailwayStation,
    val arrivalTime: String?,
    val departureTime: String?,
    val haltMinutes: Int,
    val distanceFromSourceKm: Int,
    val journeyDay: Int,
    val platform: String? = null,
    val stopSequence: Int = 0
) {
    val formattedHalt: String
        get() = if (haltMinutes <= 0) "—" else "${haltMinutes}m"
}
