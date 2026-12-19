package com.gatix.presentation.home

import com.gatix.domain.model.GlobalSearchResult
import com.gatix.domain.model.LiveTrainStatus
import com.gatix.domain.model.PopularRoute
import com.gatix.domain.model.RailwayAnnouncement
import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.RecentSearch
import com.gatix.presentation.components.startOfTodayMillis

data class HomeUiState(
    val userName: String = "Traveler",
    val globalQuery: String = "",
    val globalResults: List<GlobalSearchResult> = emptyList(),
    val fromQuery: String = "",
    val selectedFromStation: RailwayStation? = null,
    val fromSuggestions: List<RailwayStation> = emptyList(),
    val toQuery: String = "",
    val selectedToStation: RailwayStation? = null,
    val toSuggestions: List<RailwayStation> = emptyList(),
    val journeyDateMillis: Long = startOfTodayMillis(),
    val validationError: String? = null,
    val liveJourney: LiveTrainStatus? = null,
    val recentSearches: List<RecentSearch> = emptyList(),
    val popularRoutes: List<PopularRoute> = emptyList(),
    val announcements: List<RailwayAnnouncement> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val isLoading: Boolean = false
)
