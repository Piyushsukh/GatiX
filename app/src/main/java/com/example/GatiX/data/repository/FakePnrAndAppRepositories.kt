package com.gatix.data.repository

import com.gatix.data.local.mock.MockLocomotiveData
import com.gatix.data.local.mock.MockStationData
import com.gatix.data.local.mock.MockTrainData
import com.gatix.domain.model.AppNotification
import com.gatix.domain.model.ChatMessage
import com.gatix.domain.model.DemoBooking
import com.gatix.domain.model.FavoriteItem
import com.gatix.domain.model.PnrStatus
import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.Train
import com.gatix.domain.repository.AiAssistantRepository
import com.gatix.domain.repository.BookingRepository
import com.gatix.domain.repository.FavoritesRepository
import com.gatix.domain.repository.NotificationRepository
import com.gatix.domain.repository.PnrRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

class FakePnrRepository : PnrRepository {
    override suspend fun getPnrStatus(pnrNumber: String): PnrStatus? {
        delay(350L)
        return MockTrainData.samplePnrs[pnrNumber]
    }

    override suspend fun getSamplePnrNumbers(): List<String> =
        MockTrainData.samplePnrs.keys.toList()
}

class FakeBookingRepository : BookingRepository {
    private val bookings = MutableStateFlow<List<DemoBooking>>(emptyList())

    override fun observeBookings(): Flow<List<DemoBooking>> = bookings.asStateFlow()

    override suspend fun saveDemoBooking(booking: DemoBooking) {
        bookings.update { listOf(booking) + it }
    }
}

class FakeFavoritesRepository : FavoritesRepository {
    private val favorites = MutableStateFlow<List<FavoriteItem>>(
        listOf(
            FavoriteItem.TrainFav(MockTrainData.trains.first()),
            FavoriteItem.StationFav(MockStationData.get("NDLS")),
            FavoriteItem.RouteFav(MockStationData.get("NDLS"), MockStationData.get("MMCT"))
        )
    )

    override fun observeFavorites(): Flow<List<FavoriteItem>> = favorites.asStateFlow()

    override fun observeFavoriteKeys(): Flow<Set<String>> =
        favorites.map { list -> list.map { it.key }.toSet() }

    override suspend fun toggleTrainFavorite(train: Train) {
        toggleItem(FavoriteItem.TrainFav(train))
    }

    override suspend fun toggleStationFavorite(station: RailwayStation) {
        toggleItem(FavoriteItem.StationFav(station))
    }

    override suspend fun toggleRouteFavorite(from: RailwayStation, to: RailwayStation) {
        toggleItem(FavoriteItem.RouteFav(from, to))
    }

    override suspend fun removeFavorite(key: String) {
        favorites.update { list -> list.filterNot { it.key == key } }
    }

    private fun toggleItem(item: FavoriteItem) {
        favorites.update { list ->
            if (list.any { it.key == item.key }) {
                list.filterNot { it.key == item.key }
            } else {
                listOf(item) + list
            }
        }
    }
}

class FakeNotificationRepository : NotificationRepository {
    private val notifications = MutableStateFlow(MockTrainData.initialNotifications)

    override fun observeNotifications(): Flow<List<AppNotification>> = notifications.asStateFlow()

    override suspend fun markAsRead(notificationId: String) {
        notifications.update { list ->
            list.map { if (it.id == notificationId) it.copy(isRead = true) else it }
        }
    }

    override suspend fun markAllAsRead() {
        notifications.update { list -> list.map { it.copy(isRead = true) } }
    }
}

class FakeAiAssistantRepository : AiAssistantRepository {
    override fun getInitialMessages(): List<ChatMessage> = listOf(
        ChatMessage(
            id = "ai_welcome",
            text = "Namaste! I'm GatiX AI Assistant (local demo mode). I can help explain locomotives (WAP-7, WAP-5, WAG-9, WDM-3A), coach codes (1A, 2A, 3E, CC, EC), sample trains & routes, and railway terminology.\n\nI will never invent live GPS positions, real delays, ticket availability, or live PNR status.",
            isFromUser = false,
            timestampMillis = System.currentTimeMillis(),
            toolSourceHint = "Local sample knowledge base",
            isSampleData = true
        )
    )

    override fun getSuggestedPrompts(): List<String> = listOf(
        "Tell me about WAP-7 locomotive",
        "Explain 3E vs 3A coach types",
        "Trains between NDLS and MMCT",
        "What does RAC & Chart Prepared mean?",
        "What is the live status of 12951?"
    )

    override suspend fun askAssistant(prompt: String): ChatMessage {
        delay(450L)
        val q = prompt.lowercase()
        val (reply, source, isSample) = when {
            "live" in q || "delay" in q || "where is" in q || "pnr" in q || "seat" in q || "availability" in q -> Triple(
                "I cannot report real-time live GPS positions, current delays, ticket availability, or real PNR status because no authorized live railway backend is connected yet.\n\nIn this preview build, Live Tracking and PNR screens use clearly labelled SIMULATED / SAMPLE DATA. Connect the Spring Boot backend with authorized data providers to enable verified live answers.",
                "Policy guard: no live tool connected",
                false
            )
            "wap-7" in q || "wap7" in q || "wap-5" in q || "wap-4" in q || "wag-9" in q || "wag-7" in q || "wdm-3a" in q || "loco" in q || "engine" in q -> {
                val loco = MockLocomotiveData.locomotiveClasses.firstOrNull {
                    q.contains(it.locoClass.lowercase()) || q.contains(it.locoClass.lowercase().replace("-", ""))
                } ?: MockLocomotiveData.byClass["WAP-7"]!!
                Triple(
                    "${loco.locoClass} (${loco.model})\n• Traction: ${loco.tractionType.label}\n• Power: ${loco.horsepower?.let { "$it HP (${loco.ratedPowerKw} kW)" } ?: "Distributed EMU"}\n• Max permitted speed: ${loco.maxPermittedSpeedKmh} km/h (class limit, not current train speed)\n• Axle config: ${loco.axleConfiguration}\n• Manufacturer: ${loco.manufacturer}\n\n${loco.description}\n\nNote: Class specs are illustrative; actual assigned locomotive number is unavailable in sample data.",
                    "Tool preview: get_locomotive_specs",
                    true
                )
            }
            "3e" in q || "3a" in q || "2a" in q || "1a" in q || "coach" in q || "cc" in q || "ec" in q -> Triple(
                "Indian Railways Coach Guide:\n• 1A: First AC — lockable cabins/coupes, highest privacy.\n• 2A: AC 2-Tier — open bays with curtains and 2 berth levels.\n• 3A: AC 3-Tier — 3 berth levels per bay (72 berths standard).\n• 3E: AC 3-Tier Economy — higher-density AC 3-tier layout (83 berths).\n• CC / EC: AC Chair Car / Executive Chair Car for daytime trains.\n• SL: Non-AC Sleeper | GEN: Unreserved General.\n• PC: Pantry Car | EOG / SLR: Power / Luggage & Guard van.",
                "Tool preview: railway_glossary",
                true
            )
            "ndls" in q || "mmct" in q || "mumbai" in q || "delhi" in q || "train" in q || "route" in q -> Triple(
                "Sample trains in GatiX's local dataset include:\n• 12951 / 12952 Mumbai–New Delhi Rajdhani (1,384 km)\n• 22436 New Delhi–Varanasi Vande Bharat (759 km)\n• 12002 New Delhi–Bhopal Shatabdi (707 km)\n• 12301 Howrah–New Delhi Rajdhani (1,447 km)\n• 12622 New Delhi–Chennai Tamil Nadu Exp (2,182 km)\n\nUse Home or Train Search to inspect routes, locomotives, and sample coach formations.",
                "Tool preview: search_sample_trains",
                true
            )
            "rac" in q || "chart" in q || "wl" in q || "cnf" in q -> Triple(
                "Common Booking Terminology:\n• CNF (Confirmed): Full berth/seat assigned.\n• RAC (Reservation Against Cancellation): Allowed to board; initially shares a side-lower seat until upgraded.\n• WL (Waitlist): Ticket not yet confirmed.\n• Chart Prepared: Final passenger & berth list has been generated for the train.",
                "Tool preview: railway_glossary",
                false
            )
            else -> Triple(
                "I'm running in local demo mode without a connected Spring Boot LLM backend yet. Try asking about:\n• Locomotive classes (WAP-7, WAP-5, WAG-9, WDM-3A)\n• Coach types (1A, 2A, 3A, 3E, CC, EC, SL)\n• Sample routes (e.g., NDLS to MMCT)\n• Railway terms (RAC, WL, CNF, Chart Prepared)",
                "Local assistant router",
                true
            )
        }
        return ChatMessage(
            id = UUID.randomUUID().toString(),
            text = reply,
            isFromUser = false,
            timestampMillis = System.currentTimeMillis(),
            toolSourceHint = source,
            isSampleData = isSample
        )
    }
}
