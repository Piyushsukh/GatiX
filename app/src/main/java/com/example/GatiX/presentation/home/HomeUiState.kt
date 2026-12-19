
package com.gatix.presentation.home

data class HomeUiState(
    val userName: String = "Traveler",
    val recentSearches: List<String> = emptyList(),
    val isLoading: Boolean = false,

    val fromStation: String = "",
    val toStation: String = "",
    val journeyDate: Long = System.currentTimeMillis()
)
