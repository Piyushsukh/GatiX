
package com.gatix.presentation.navigation

import androidx.compose.foundation.layout.padding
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
import com.example.GatiX.presentation.explore.ExploreScreen
import com.example.GatiX.presentation.home.*
import com.example.GatiX.presentation.liveTracking.LiveTrackingScreen
import com.example.GatiX.presentation.profile.ProfileScreen
import com.gatix.presentation.home.HomeScreen


@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentDestination = backStackEntry?.destination

    val selectedTab = currentDestination.toMainTab()

    Scaffold(
        bottomBar = {
            if (selectedTab != null) {
                GatiXBottomNavigation(
                    selectedTab = selectedTab,
                    onNavigate = { tab ->

                        when (tab) {
                            MainTab.HOME ->
                                navController.navigate(Home)

                            MainTab.EXPLORE ->
                                navController.navigate(Explore)

                            MainTab.LIVE ->
                                navController.navigate(LiveTracking)

                            MainTab.BOOKINGS ->
                                navController.navigate(Bookings)

                            MainTab.PROFILE ->
                                navController.navigate(Profile)
                        }.also {
                            // Navigation options are configured below
                        }
                    }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Home,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable<Home> {
                HomeScreen()
            }

            composable<Explore> {
                ExploreScreen()
            }

            composable<LiveTracking> {
                LiveTrackingScreen()
            }

            composable<Bookings> {
                BookingsScreen()
            }

            composable<Profile> {
                ProfileScreen()
            }
        }
    }
}

@Composable
fun BookingsScreen() {
    TODO("Not yet implemented")
}

private fun NavDestination?.toMainTab(): MainTab? {
    return when {
        this?.hasRoute<Home>() == true -> MainTab.HOME
        this?.hasRoute<Explore>() == true -> MainTab.EXPLORE
        this?.hasRoute<LiveTracking>() == true -> MainTab.LIVE
        this?.hasRoute<Bookings>() == true -> MainTab.BOOKINGS
        this?.hasRoute<Profile>() == true -> MainTab.PROFILE
        else -> null
    }
}
