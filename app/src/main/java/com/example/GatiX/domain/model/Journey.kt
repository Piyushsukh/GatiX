package com.gatix.domain.model

enum class ThemeMode(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class QuotaType(val label: String) {
    GENERAL("General (GN)"),
    TATKAL("Tatkal (TQ)"),
    LADIES("Ladies (LD)"),
    SENIOR_CITIZEN("Senior Citizen (SS)")
}

enum class GenderOption(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other")
}

enum class BerthPreference(val label: String) {
    NO_PREFERENCE("No Preference"),
    LOWER("Lower"),
    MIDDLE("Middle"),
    UPPER("Upper"),
    SIDE_LOWER("Side Lower"),
    WINDOW("Window Side")
}

data class PassengerInput(
    val id: Int,
    val name: String = "",
    val age: String = "",
    val gender: GenderOption = GenderOption.MALE,
    val berthPreference: BerthPreference = BerthPreference.NO_PREFERENCE
)

data class FareBreakdown(
    val baseFarePerPassenger: Int,
    val passengerCount: Int,
    val quotaCharge: Int,
    val reservationAndSuperfastFee: Int,
    val gstAmount: Int
) {
    val subtotal: Int get() = baseFarePerPassenger * passengerCount
    val totalFare: Int get() = subtotal + quotaCharge + reservationAndSuperfastFee + gstAmount
}

data class DemoBooking(
    val bookingId: String,
    val demoPnr: String,
    val trainNumber: String,
    val trainName: String,
    val fromStation: RailwayStation,
    val toStation: RailwayStation,
    val journeyDateMillis: Long,
    val departureTime: String,
    val arrivalTime: String,
    val travelClass: CoachType,
    val quota: QuotaType,
    val passengers: List<PassengerInput>,
    val fareBreakdown: FareBreakdown,
    val isDemoBooking: Boolean = true
)

data class RecentSearch(
    val fromCode: String,
    val fromName: String,
    val toCode: String,
    val toName: String,
    val journeyDateMillis: Long
)

data class PopularRoute(
    val fromStation: RailwayStation,
    val toStation: RailwayStation,
    val trainCountLabel: String,
    val fastestDurationLabel: String,
    val tagline: String
)

data class RailwayAnnouncement(
    val id: String,
    val title: String,
    val message: String,
    val tag: String,
    val timestampLabel: String,
    val isSampleData: Boolean = true
)

sealed interface FavoriteItem {
    val key: String

    data class TrainFav(val train: Train) : FavoriteItem {
        override val key: String = "train_${train.trainNumber}"
    }

    data class StationFav(val station: RailwayStation) : FavoriteItem {
        override val key: String = "station_${station.code}"
    }

    data class RouteFav(
        val from: RailwayStation,
        val to: RailwayStation
    ) : FavoriteItem {
        override val key: String = "route_${from.code}_${to.code}"
    }
}

enum class NotificationCategory(val label: String) {
    DELAY("Train Delay"),
    REMINDER("Journey Reminder"),
    UPCOMING_STATION("Upcoming Station"),
    PNR_UPDATE("PNR Update"),
    SAVED_TRAIN("Saved Train")
}

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val category: NotificationCategory,
    val timestampLabel: String,
    val isRead: Boolean = false,
    val relatedTrainNumber: String? = null,
    val isDemoAlert: Boolean = true
)

data class NotificationPreferences(
    val delayAlerts: Boolean = true,
    val journeyReminders: Boolean = true,
    val upcomingStationAlerts: Boolean = false,
    val pnrUpdates: Boolean = true,
    val savedTrainUpdates: Boolean = true
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val timestampMillis: Long,
    val toolSourceHint: String? = null,
    val isSampleData: Boolean = false
)

enum class TrainSortOption(val label: String) {
    DEPARTURE_ASC("Departure"),
    ARRIVAL_ASC("Arrival"),
    DURATION_ASC("Fastest")
}

enum class TimeSlotFilter(val label: String) {
    ALL("Any Time"),
    MORNING("Morning (00–12)"),
    AFTERNOON("Afternoon (12–17)"),
    EVENING("Evening (17–21)"),
    NIGHT("Night (21–24)")
}

data class TrainSearchFilter(
    val sortOption: TrainSortOption = TrainSortOption.DEPARTURE_ASC,
    val trainTypes: Set<TrainType> = emptySet(),
    val classes: Set<CoachType> = emptySet(),
    val departureSlot: TimeSlotFilter = TimeSlotFilter.ALL,
    val arrivalSlot: TimeSlotFilter = TimeSlotFilter.ALL
)

sealed interface GlobalSearchResult {
    data class TrainResult(val train: Train) : GlobalSearchResult
    data class StationResult(val station: RailwayStation) : GlobalSearchResult
    data class PnrHint(val pnrNumber: String) : GlobalSearchResult
}

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val message: String) : ValidationResult
}
