package com.gatix.domain.model

data class GeoPoint(
    val latitude: Double,
    val longitude: Double
)

data class TrainRoute(
    val trainNumber: String,
    val stops: List<TrainStop>,
    val polylinePoints: List<GeoPoint>,
    val isSampleData: Boolean = true
)
