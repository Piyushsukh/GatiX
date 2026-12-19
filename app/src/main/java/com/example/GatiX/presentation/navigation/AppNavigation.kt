package com.gatix.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.gatix.presentation.ai_assistant.AiAssistantScreen
import com.gatix.presentation.booking.BookingsScreen
import com.gatix.presentation.explore.ExploreScreen
import com.gatix.presentation.favorites.FavoritesScreen
import com.gatix.presentation.home.HomeScreen
import com.gatix.presentation.liveTracking.LiveTrackingScreen
import com.gatix.presentation.locomotive.LocomotiveCatalogScreen
import com.gatix.presentation.map.RailwayMapScreen
import com.gatix.presentation.notifications.NotificationsScreen
import com.gatix.presentation.pnr.PnrScreen
import com.gatix.presentation.settings.SettingsScreen
import com.gatix.presentation.station_details.StationDetailsScreen
import com.gatix.presentation.theme.AssistantColor
import com.gatix.presentation.ticket_booking.TicketBookingScreen
import com.gatix.presentation.train_details.TrainDetailsScreen
import com.gatix.presentation.train_search.TrainSearchScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val selectedTab = currentDestination.toMainTab()

    fun navigateToTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (selectedTab != null) {
                GatiXBottomNavigation(
                    selectedTab = selectedTab,
                    onNavigate = { tab ->
                        when (tab) {
                            MainTab.HOME -> navigateToTab(Home)
                            MainTab.EXPLORE -> navigateToTab(Explore)
                            MainTab.LIVE -> navigateToTab(LiveTracking)
                            MainTab.BOOKINGS -> navigateToTab(Bookings)
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (selectedTab != null) {
                FloatingActionButton(
                    onClick = { navController.navigate(AiAssistant) },
                    containerColor = AssistantColor,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Open GatiX AI Assistant"
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Home,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Home> {
                HomeScreen(
                    onSearchTrains = { from, to, date ->
                        navController.navigate(TrainSearch(from, to, date))
                    },
                    onOpenTrainDetails = { trainNo ->
                        navController.navigate(TrainDetails(trainNo))
                    },
                    onOpenStationDetails = { code ->
                        navController.navigate(StationDetails(code))
                    },
                    onOpenLiveTracking = { navigateToTab(LiveTracking) },
                    onOpenLiveTrackingDetail = { trainNo ->
                        navController.navigate(LiveTrackingDetail(trainNo))
                    },
                    onOpenPnr = { pnr -> navController.navigate(Pnr(pnr)) },
                    onOpenBooking = { navController.navigate(TicketBooking()) },
                    onOpenMap = { navController.navigate(RailwayMap()) },
                    onOpenFavorites = { navController.navigate(Favorites) },
                    onOpenNotifications = { navController.navigate(Notifications) },
                    onOpenAiAssistant = { navController.navigate(AiAssistant) },
                    onOpenSettings = { navController.navigate(Settings) }
                )
            }

            composable<Explore> {
                ExploreScreen(
                    onOpenTrainDetails = { trainNo -> navController.navigate(TrainDetails(trainNo)) },
                    onOpenStationDetails = { code -> navController.navigate(StationDetails(code)) },
                    onSearchRoute = { from, to, date -> navController.navigate(TrainSearch(from, to, date)) },
                    onOpenMap = { navController.navigate(RailwayMap()) },
                    onOpenLocomotiveCatalog = { navController.navigate(LocomotiveCatalog) }
                )
            }

            composable<LiveTracking> {
                LiveTrackingScreen(
                    onOpenTrainDetails = { trainNo -> navController.navigate(TrainDetails(trainNo)) },
                    onOpenStationDetails = { code -> navController.navigate(StationDetails(code)) },
                    onOpenFullMap = { trainNo -> navController.navigate(RailwayMap(trainNo)) }
                )
            }

            composable<Bookings> {
                BookingsScreen(
                    onStartDemoBooking = { navController.navigate(TicketBooking()) },
                    onOpenPnr = { navController.navigate(Pnr()) },
                    onOpenTrainDetails = { trainNo -> navController.navigate(TrainDetails(trainNo)) }
                )
            }

            composable<TrainSearch> { entry ->
                val args = entry.toRoute<TrainSearch>()
                TrainSearchScreen(
                    fromCode = args.fromCode,
                    toCode = args.toCode,
                    journeyDateMillis = args.journeyDateMillis,
                    onBack = { navController.popBackStack() },
                    onOpenTrainDetails = { trainNo -> navController.navigate(TrainDetails(trainNo)) },
                    onBookTrain = { trainNo, from, to, date ->
                        navController.navigate(TicketBooking(trainNo, from, to, date))
                    }
                )
            }

            composable<TrainDetails> { entry ->
                val args = entry.toRoute<TrainDetails>()
                TrainDetailsScreen(
                    trainNumber = args.trainNumber,
                    initialTab = args.initialTab,
                    onBack = { navController.popBackStack() },
                    onOpenLiveTracking = { trainNo -> navController.navigate(LiveTrackingDetail(trainNo)) },
                    onOpenStation = { code -> navController.navigate(StationDetails(code)) },
                    onOpenFullMap = { trainNo -> navController.navigate(RailwayMap(trainNo)) },
                    onBookDemo = { trainNo, from, to, date ->
                        navController.navigate(TicketBooking(trainNo, from, to, date))
                    }
                )
            }

            composable<LiveTrackingDetail> { entry ->
                val args = entry.toRoute<LiveTrackingDetail>()
                LiveTrackingScreen(
                    initialTrainNumber = args.trainNumber,
                    onOpenTrainDetails = { trainNo -> navController.navigate(TrainDetails(trainNo)) },
                    onOpenStationDetails = { code -> navController.navigate(StationDetails(code)) },
                    onOpenFullMap = { trainNo -> navController.navigate(RailwayMap(trainNo)) }
                )
            }

            composable<StationDetails> { entry ->
                val args = entry.toRoute<StationDetails>()
                StationDetailsScreen(
                    stationCode = args.stationCode,
                    onBack = { navController.popBackStack() },
                    onOpenTrainDetails = { trainNo -> navController.navigate(TrainDetails(trainNo)) }
                )
            }

            composable<TicketBooking> { entry ->
                val args = entry.toRoute<TicketBooking>()
                TicketBookingScreen(
                    trainNumber = args.trainNumber,
                    dateMillis = args.journeyDateMillis,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<Pnr> { entry ->
                val args = entry.toRoute<Pnr>()
                PnrScreen(
                    initialPnr = args.initialPnr,
                    onBack = { navController.popBackStack() },
                    onOpenTrainDetails = { trainNo -> navController.navigate(TrainDetails(trainNo)) }
                )
            }

            composable<Favorites> {
                FavoritesScreen(
                    onBack = { navController.popBackStack() },
                    onOpenTrainDetails = { trainNo -> navController.navigate(TrainDetails(trainNo)) },
                    onOpenStationDetails = { code -> navController.navigate(StationDetails(code)) },
                    onSearchRoute = { from, to, date -> navController.navigate(TrainSearch(from, to, date)) }
                )
            }

            composable<Notifications> {
                NotificationsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenSettings = { navController.navigate(Settings) },
                    onOpenTrainDetails = { trainNo -> navController.navigate(TrainDetails(trainNo)) }
                )
            }

            composable<AiAssistant> {
                AiAssistantScreen(onBack = { navController.popBackStack() })
            }

            composable<RailwayMap> { entry ->
                val args = entry.toRoute<RailwayMap>()
                RailwayMapScreen(
                    initialTrainNumber = args.trainNumber,
                    onBack = { navController.popBackStack() },
                    onOpenTrainDetails = { trainNo -> navController.navigate(TrainDetails(trainNo)) },
                    onOpenStationDetails = { code -> navController.navigate(StationDetails(code)) }
                )
            }

            composable<Settings> {
                SettingsScreen(onBack = { navController.popBackStack() })
            }

            composable<LocomotiveCatalog> {
                LocomotiveCatalogScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

private fun NavDestination?.toMainTab(): MainTab? = when {
    this?.hasRoute<Home>() == true -> MainTab.HOME
    this?.hasRoute<Explore>() == true -> MainTab.EXPLORE
    this?.hasRoute<LiveTracking>() == true -> MainTab.LIVE
    this?.hasRoute<Bookings>() == true -> MainTab.BOOKINGS
    else -> null
}
