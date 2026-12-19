package com.gatix.domain.model

enum class StationFacility(val label: String) {
    WAITING_ROOM("Waiting Rooms"),
    RETIRING_ROOM("Retiring Rooms"),
    FOOD_PLAZA("Food Facilities"),
    PARKING("Parking"),
    ACCESSIBILITY("Wheelchair Access"),
    WASHROOMS("Washrooms"),
    WIFI("Wi-Fi"),
    LIFTS("Lifts"),
    ESCALATORS("Escalators"),
    CLOAK_ROOM("Cloak Room"),
    ATM("ATM / Banking"),
    MEDICAL_AID("Medical Aid")
}

data class RailwayStation(
    val name: String,
    val code: String,
    val city: String,
    val state: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val railwayZone: String = "",
    val platforms: Int = 0,
    val facilities: List<StationFacility> = emptyList(),
    val isSampleData: Boolean = true
) {
    val displayName: String
        get() = "$name ($code)"
}

data class StationScheduleEntry(
    val trainNumber: String,
    val trainName: String,
    val originCode: String,
    val destinationCode: String,
    val arrivalTime: String?,
    val departureTime: String?,
    val platform: String?,
    val delayMinutes: Int,
    val isSampleData: Boolean = true
)
