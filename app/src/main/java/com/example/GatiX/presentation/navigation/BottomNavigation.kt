
package com.gatix.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

enum class MainTab {
    HOME,
    EXPLORE,
    LIVE,
    BOOKINGS,
    PROFILE
}

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val tab: MainTab
)

val bottomNavItems = listOf(
    BottomNavItem("Home", Icons.Default.Home, MainTab.HOME),
    BottomNavItem("Explore", Icons.Default.Search, MainTab.EXPLORE),
    BottomNavItem("Live", Icons.Default.Map, MainTab.LIVE),
    BottomNavItem(
        "Bookings",
        Icons.Default.ConfirmationNumber,
        MainTab.BOOKINGS
    ),
    BottomNavItem("Profile", Icons.Default.Person, MainTab.PROFILE)
)

@Composable
fun GatiXBottomNavigation(
    selectedTab: MainTab,
    onNavigate: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        bottomNavItems.forEach { item ->

            NavigationBarItem(
                selected = selectedTab == item.tab,
                onClick = { onNavigate(item.tab) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title
                    )
                },
                label = {
                    Text(item.title)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(
                        alpha = 0.12f
                    )
                )
            )
        }
    }
}
