package com.gatix.domain.model

enum class TrainType(val label: String) {
    RAJDHANI("Rajdhani"),
    SHATABDI("Shatabdi"),
    VANDE_BHARAT("Vande Bharat"),
    DURONTO("Duronto"),
    TEJAS("Tejas"),
    SUPERFAST("Superfast"),
    EXPRESS("Express"),
    GARIB_RATH("Garib Rath")
}

enum class DayOfWeekShort(val shortLabel: String) {
    MON("M"),
    TUE("T"),
    WED("W"),
    THU("T"),
    FRI("F"),
    SAT("S"),
    SUN("S")
}

enum class TrainRunningState(val label: String) {
    ON_TIME("On Time"),
    DELAYED("Delayed"),
    CANCELLED("Cancelled"),
    LIVE("Live"),
    ESTIMATED("Estimated")
}

enum class DataSourceStatus(val badgeLabel: String) {
    LIVE("LIVE"),
    SIMULATED("SIMULATED"),
    SAMPLE_DATA("SAMPLE DATA"),
    ESTIMATED("ESTIMATED"),
    UNAVAILABLE("UNAVAILABLE")
}

data class TravelClassInfo(
    val coachType: CoachType,
    val baseFareInr: Int,
    val sampleAvailabilityLabel: String,
    val isSampleData: Boolean = true
)

data class Train(
    val trainNumber: String,
    val trainName: String,
    val trainType: TrainType,
    val source: RailwayStation,
    val destination: RailwayStation,
    val departureTime: String,
    val arrivalTime: String,
    val durationMinutes: Int,
    val distanceKm: Int,
    val runningDays: Set<DayOfWeekShort>,
    val availableClasses: List<TravelClassInfo>,
    val runningState: TrainRunningState,
    val delayMinutes: Int = 0,
    val dataStatus: DataSourceStatus = DataSourceStatus.SAMPLE_DATA,
    val averageSpeedKmh: Int = 0,
    val maxPermittedSpeedKmh: Int = 0,
    val pantryAvailable: Boolean = false,
    val description: String = ""
) {
    val formattedDuration: String
        get() {
            val hours = durationMinutes / 60
            val mins = durationMinutes % 60
            return "${hours}h ${mins}m"
        }

    val runsDaily: Boolean
        get() = runningDays.size == 7
}
