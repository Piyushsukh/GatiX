package com.gatix.domain.model

data class LiveTrainStatus(
    val trainNumber: String,
    val trainName: String,
    val latitude: Double,
    val longitude: Double,
    val currentSpeedKmh: Int,
    val averageSpeedKmh: Int,
    val maxPermittedSpeedKmh: Int,
    val delayMinutes: Int,
    val previousStation: RailwayStation,
    val nextStation: RailwayStation,
    val currentLocationLabel: String,
    val distanceTravelledKm: Double,
    val remainingDistanceKm: Double,
    val etaNextStation: String,
    val scheduledArrivalNext: String,
    val progressFraction: Float,
    val completedStopIndex: Int,
    val lastUpdatedMillis: Long,
    val dataStatus: DataSourceStatus = DataSourceStatus.SIMULATED
) {
    val totalDistanceKm: Double
        get() = distanceTravelledKm + remainingDistanceKm
}
