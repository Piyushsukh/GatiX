package com.gatix.presentation.navigation

import kotlinx.serialization.Serializable

// 4 Main Bottom Navigation Destinations (NO Profile destination)
@Serializable
data object Home

@Serializable
data object Explore

@Serializable
data object LiveTracking

@Serializable
data object Bookings

// Secondary Feature Destinations
@Serializable
data class TrainSearch(
    val fromCode: String,
    val toCode: String,
    val journeyDateMillis: Long
)

@Serializable
data class TrainDetails(
    val trainNumber: String,
    val initialTab: Int = 0
)

@Serializable
data class LiveTrackingDetail(
    val trainNumber: String
)

@Serializable
data class StationDetails(
    val stationCode: String
)

@Serializable
data class TicketBooking(
    val trainNumber: String = "",
    val fromCode: String = "",
    val toCode: String = "",
    val journeyDateMillis: Long = 0L
)

@Serializable
data class Pnr(
    val initialPnr: String = ""
)

@Serializable
data object Favorites

@Serializable
data object Notifications

@Serializable
data object AiAssistant

@Serializable
data class RailwayMap(
    val trainNumber: String = ""
)

@Serializable
data object Settings

@Serializable
data object LocomotiveCatalog
