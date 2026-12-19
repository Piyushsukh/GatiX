package com.gatix.presentation.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun mainTabContentPadding(includeBottomBar: Boolean = true): PaddingValues {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomBarHeight = if (includeBottomBar) 80.dp else 0.dp
    return PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = 16.dp + statusTop,
        bottom = 16.dp + navBottom + bottomBarHeight
    )
}

enum class MainTab {
    HOME,
    EXPLORE,
    LIVE,
    BOOKINGS
}

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val tab: MainTab
)

val bottomNavItems = listOf(
    BottomNavItem("Home", Icons.Default.Home, MainTab.HOME),
    BottomNavItem("Explore", Icons.Default.Explore, MainTab.EXPLORE),
    BottomNavItem("Live", Icons.Default.LocationOn, MainTab.LIVE),
    BottomNavItem("Bookings", Icons.Default.ConfirmationNumber, MainTab.BOOKINGS)
)

@Composable
fun GatiXBottomNavigation(
    selectedTab: MainTab,
    onNavigate: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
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
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                )
            )
        }
    }
}
