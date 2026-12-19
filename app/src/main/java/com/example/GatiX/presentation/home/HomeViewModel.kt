package com.gatix.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatix.di.AppModule
import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.RecentSearch
import com.gatix.domain.model.ValidationResult
import com.gatix.presentation.components.startOfTodayMillis
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val searchStationsUseCase = AppModule.searchStationsUseCase
    private val validateJourneySearchUseCase = AppModule.validateJourneySearchUseCase
    private val globalSearchUseCase = AppModule.globalSearchUseCase
    private val getPopularRoutesUseCase = AppModule.getPopularRoutesUseCase
    private val getAnnouncementsUseCase = AppModule.getAnnouncementsUseCase
    private val observeRecentSearchesUseCase = AppModule.observeRecentSearchesUseCase
    private val addRecentSearchUseCase = AppModule.addRecentSearchUseCase
    private val observeLiveTrainStatusUseCase = AppModule.observeLiveTrainStatusUseCase
    private val observeNotificationsUseCase = AppModule.observeNotificationsUseCase

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    private var globalSearchJob: Job? = null
    private var fromSearchJob: Job? = null
    private var toSearchJob: Job? = null

    init {
        viewModelScope.launch {
            val routes = getPopularRoutesUseCase()
            val announcements = getAnnouncementsUseCase()
            _uiState.update {
                it.copy(popularRoutes = routes, announcements = announcements)
            }
        }
        viewModelScope.launch {
            observeRecentSearchesUseCase().collect { recents ->
                _uiState.update { it.copy(recentSearches = recents) }
            }
        }
        viewModelScope.launch {
            observeLiveTrainStatusUseCase("12951").collect { live ->
                _uiState.update { it.copy(liveJourney = live) }
            }
        }
        viewModelScope.launch {
            observeNotificationsUseCase().collect { notifs ->
                _uiState.update { it.copy(unreadNotificationCount = notifs.count { n -> !n.isRead }) }
            }
        }
    }

    fun onGlobalQueryChange(query: String) {
        _uiState.update { it.copy(globalQuery = query) }
        globalSearchJob?.cancel()
        if (query.isBlank()) {
            _uiState.update { it.copy(globalResults = emptyList()) }
            return
        }
        globalSearchJob = viewModelScope.launch {
            val results = globalSearchUseCase(query)
            _uiState.update { it.copy(globalResults = results) }
        }
    }

    fun clearGlobalSearch() {
        globalSearchJob?.cancel()
        _uiState.update { it.copy(globalQuery = "", globalResults = emptyList()) }
    }

    fun onFromQueryChange(value: String) {
        _uiState.update {
            it.copy(
                fromQuery = value,
                selectedFromStation = null,
                validationError = null
            )
        }
        fromSearchJob?.cancel()
        fromSearchJob = viewModelScope.launch {
            val suggestions = searchStationsUseCase(value).take(6)
            _uiState.update { it.copy(fromSuggestions = suggestions) }
        }
    }

    fun onFromStationSelected(station: RailwayStation) {
        _uiState.update {
            it.copy(
                selectedFromStation = station,
                fromQuery = "",
                fromSuggestions = emptyList(),
                validationError = null
            )
        }
    }

    fun clearFromStation() {
        _uiState.update {
            it.copy(
                selectedFromStation = null,
                fromQuery = "",
                fromSuggestions = emptyList(),
                validationError = null
            )
        }
    }

    fun onToQueryChange(value: String) {
        _uiState.update {
            it.copy(
                toQuery = value,
                selectedToStation = null,
                validationError = null
            )
        }
        toSearchJob?.cancel()
        toSearchJob = viewModelScope.launch {
            val suggestions = searchStationsUseCase(value).take(6)
            _uiState.update { it.copy(toSuggestions = suggestions) }
        }
    }

    fun onToStationSelected(station: RailwayStation) {
        _uiState.update {
            it.copy(
                selectedToStation = station,
                toQuery = "",
                toSuggestions = emptyList(),
                validationError = null
            )
        }
    }

    fun clearToStation() {
        _uiState.update {
            it.copy(
                selectedToStation = null,
                toQuery = "",
                toSuggestions = emptyList(),
                validationError = null
            )
        }
    }

    fun swapStations() {
        _uiState.update { state ->
            state.copy(
                selectedFromStation = state.selectedToStation,
                selectedToStation = state.selectedFromStation,
                fromQuery = state.toQuery,
                toQuery = state.fromQuery,
                fromSuggestions = emptyList(),
                toSuggestions = emptyList(),
                validationError = null
            )
        }
    }

    fun onJourneyDateChange(dateMillis: Long) {
        _uiState.update {
            it.copy(journeyDateMillis = dateMillis, validationError = null)
        }
    }

    fun validateAndSearch(onValidSearch: (fromCode: String, toCode: String, dateMillis: Long) -> Unit) {
        val state = _uiState.value
        val result = validateJourneySearchUseCase(
            fromStation = state.selectedFromStation,
            toStation = state.selectedToStation,
            journeyDateMillis = state.journeyDateMillis,
            startOfTodayMillis = startOfTodayMillis()
        )
        when (result) {
            is ValidationResult.Invalid -> {
                _uiState.update { it.copy(validationError = result.message) }
            }
            ValidationResult.Valid -> {
                val from = state.selectedFromStation!!
                val to = state.selectedToStation!!
                viewModelScope.launch {
                    addRecentSearchUseCase(
                        RecentSearch(
                            fromCode = from.code,
                            fromName = from.name,
                            toCode = to.code,
                            toName = to.name,
                            journeyDateMillis = state.journeyDateMillis
                        )
                    )
                }
                onValidSearch(from.code, to.code, state.journeyDateMillis)
            }
        }
    }
}
