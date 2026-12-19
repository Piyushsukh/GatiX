package com.gatix.di

import android.content.Context
import com.gatix.data.repository.DataStoreSettingsRepository
import com.gatix.data.repository.FakeAiAssistantRepository
import com.gatix.data.repository.FakeBookingRepository
import com.gatix.data.repository.FakeCoachRepository
import com.gatix.data.repository.FakeFavoritesRepository
import com.gatix.data.repository.FakeLiveTrackingRepository
import com.gatix.data.repository.FakeLocomotiveRepository
import com.gatix.data.repository.FakeNotificationRepository
import com.gatix.data.repository.FakePnrRepository
import com.gatix.data.repository.FakeStationRepository
import com.gatix.data.repository.FakeTrainRepository
import com.gatix.domain.repository.AiAssistantRepository
import com.gatix.domain.repository.BookingRepository
import com.gatix.domain.repository.CoachRepository
import com.gatix.domain.repository.FavoritesRepository
import com.gatix.domain.repository.LiveTrackingRepository
import com.gatix.domain.repository.LocomotiveRepository
import com.gatix.domain.repository.NotificationRepository
import com.gatix.domain.repository.PnrRepository
import com.gatix.domain.repository.SettingsRepository
import com.gatix.domain.repository.StationRepository
import com.gatix.domain.repository.TrainRepository
import com.gatix.domain.usecase.AiAssistantUseCase
import com.gatix.domain.usecase.ManageNotificationsUseCase
import com.gatix.domain.usecase.ObserveFavoritesUseCase
import com.gatix.domain.usecase.ObserveNotificationsUseCase
import com.gatix.domain.usecase.SettingsUseCase
import com.gatix.domain.usecase.ToggleFavoriteUseCase
import com.gatix.domain.usecase.booking.CalculateFareUseCase
import com.gatix.domain.usecase.booking.CreateDemoBookingUseCase
import com.gatix.domain.usecase.booking.ObserveDemoBookingsUseCase
import com.gatix.domain.usecase.booking.ValidatePassengersUseCase
import com.gatix.domain.usecase.coach.GetCoachCompositionUseCase
import com.gatix.domain.usecase.locomotive.GetAllLocomotiveClassesUseCase
import com.gatix.domain.usecase.locomotive.GetLocomotiveForTrainUseCase
import com.gatix.domain.usecase.pnr.GetPnrStatusUseCase
import com.gatix.domain.usecase.pnr.ValidatePnrUseCase
import com.gatix.domain.usecase.station.GetAllStationsUseCase
import com.gatix.domain.usecase.station.GetPopularStationsUseCase
import com.gatix.domain.usecase.station.GetStationDetailsUseCase
import com.gatix.domain.usecase.station.GetStationScheduleUseCase
import com.gatix.domain.usecase.station.SearchStationsUseCase
import com.gatix.domain.usecase.tracking.ObserveAllLiveTrainsUseCase
import com.gatix.domain.usecase.tracking.ObserveLiveTrainStatusUseCase
import com.gatix.domain.usecase.train.AddRecentSearchUseCase
import com.gatix.domain.usecase.train.GetAllTrainsUseCase
import com.gatix.domain.usecase.train.GetAnnouncementsUseCase
import com.gatix.domain.usecase.train.GetPopularRoutesUseCase
import com.gatix.domain.usecase.train.GetTrainDetailsUseCase
import com.gatix.domain.usecase.train.GetTrainRouteUseCase
import com.gatix.domain.usecase.train.GlobalSearchUseCase
import com.gatix.domain.usecase.train.ObserveRecentSearchesUseCase
import com.gatix.domain.usecase.train.SearchTrainsUseCase
import com.gatix.domain.usecase.train.ValidateJourneySearchUseCase

/**
 * Central dependency container for GatiX.
 * Swap Fake*Repository bindings here when connecting the Spring Boot Kotlin backend.
 */
object AppModule {
    private var initialized = false

    lateinit var stationRepository: StationRepository
        private set
    lateinit var trainRepository: TrainRepository
        private set
    lateinit var liveTrackingRepository: LiveTrackingRepository
        private set
    lateinit var locomotiveRepository: LocomotiveRepository
        private set
    lateinit var coachRepository: CoachRepository
        private set
    lateinit var pnrRepository: PnrRepository
        private set
    lateinit var bookingRepository: BookingRepository
        private set
    lateinit var favoritesRepository: FavoritesRepository
        private set
    lateinit var notificationRepository: NotificationRepository
        private set
    lateinit var aiAssistantRepository: AiAssistantRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set

    fun init(context: Context) {
        if (initialized) return
        val appContext = context.applicationContext
        stationRepository = FakeStationRepository()
        trainRepository = FakeTrainRepository()
        liveTrackingRepository = FakeLiveTrackingRepository()
        locomotiveRepository = FakeLocomotiveRepository()
        coachRepository = FakeCoachRepository()
        pnrRepository = FakePnrRepository()
        bookingRepository = FakeBookingRepository()
        favoritesRepository = FakeFavoritesRepository()
        notificationRepository = FakeNotificationRepository()
        aiAssistantRepository = FakeAiAssistantRepository()
        settingsRepository = DataStoreSettingsRepository(appContext)
        initialized = true
    }

    // Station Use Cases
    val searchStationsUseCase by lazy { SearchStationsUseCase(stationRepository) }
    val getAllStationsUseCase by lazy { GetAllStationsUseCase(stationRepository) }
    val getPopularStationsUseCase by lazy { GetPopularStationsUseCase(stationRepository) }
    val getStationDetailsUseCase by lazy { GetStationDetailsUseCase(stationRepository) }
    val getStationScheduleUseCase by lazy { GetStationScheduleUseCase(stationRepository) }

    // Train Use Cases
    val validateJourneySearchUseCase by lazy { ValidateJourneySearchUseCase() }
    val searchTrainsUseCase by lazy { SearchTrainsUseCase(trainRepository) }
    val getAllTrainsUseCase by lazy { GetAllTrainsUseCase(trainRepository) }
    val getTrainDetailsUseCase by lazy { GetTrainDetailsUseCase(trainRepository) }
    val getTrainRouteUseCase by lazy { GetTrainRouteUseCase(trainRepository) }
    val getPopularRoutesUseCase by lazy { GetPopularRoutesUseCase(trainRepository) }
    val getAnnouncementsUseCase by lazy { GetAnnouncementsUseCase(trainRepository) }
    val observeRecentSearchesUseCase by lazy { ObserveRecentSearchesUseCase(trainRepository) }
    val addRecentSearchUseCase by lazy { AddRecentSearchUseCase(trainRepository) }
    val globalSearchUseCase by lazy { GlobalSearchUseCase(trainRepository, stationRepository) }

    // Tracking Use Cases
    val observeLiveTrainStatusUseCase by lazy { ObserveLiveTrainStatusUseCase(liveTrackingRepository) }
    val observeAllLiveTrainsUseCase by lazy { ObserveAllLiveTrainsUseCase(liveTrackingRepository) }

    // Locomotive & Coach Use Cases
    val getLocomotiveForTrainUseCase by lazy { GetLocomotiveForTrainUseCase(locomotiveRepository) }
    val getAllLocomotiveClassesUseCase by lazy { GetAllLocomotiveClassesUseCase(locomotiveRepository) }
    val getCoachCompositionUseCase by lazy { GetCoachCompositionUseCase(coachRepository) }

    // PNR Use Cases
    val validatePnrUseCase by lazy { ValidatePnrUseCase() }
    val getPnrStatusUseCase by lazy { GetPnrStatusUseCase(pnrRepository) }

    // Booking Use Cases
    val calculateFareUseCase by lazy { CalculateFareUseCase() }
    val validatePassengersUseCase by lazy { ValidatePassengersUseCase() }
    val createDemoBookingUseCase by lazy { CreateDemoBookingUseCase(bookingRepository) }
    val observeDemoBookingsUseCase by lazy { ObserveDemoBookingsUseCase(bookingRepository) }

    // Favorites, Notifications, AI, Settings
    val observeFavoritesUseCase by lazy { ObserveFavoritesUseCase(favoritesRepository) }
    val toggleFavoriteUseCase by lazy { ToggleFavoriteUseCase(favoritesRepository) }
    val observeNotificationsUseCase by lazy { ObserveNotificationsUseCase(notificationRepository) }
    val manageNotificationsUseCase by lazy { ManageNotificationsUseCase(notificationRepository) }
    val aiAssistantUseCase by lazy { AiAssistantUseCase(aiAssistantRepository) }
    val settingsUseCase by lazy { SettingsUseCase(settingsRepository) }
}
