package com.gatix.data.repository

import com.gatix.data.local.mock.MockStationData
import com.gatix.data.local.mock.MockTrainData
import com.gatix.domain.model.PopularRoute
import com.gatix.domain.model.RailwayAnnouncement
import com.gatix.domain.model.RecentSearch
import com.gatix.domain.model.Train
import com.gatix.domain.model.TrainRoute
import com.gatix.domain.repository.TrainRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeTrainRepository : TrainRepository {

    private val recentSearches = MutableStateFlow(
        listOf(
            RecentSearch(
                fromCode = "NDLS",
                fromName = MockStationData.get("NDLS").name,
                toCode = "MMCT",
                toName = MockStationData.get("MMCT").name,
                journeyDateMillis = System.currentTimeMillis() + 86_400_000L
            ),
            RecentSearch(
                fromCode = "NDLS",
                fromName = MockStationData.get("NDLS").name,
                toCode = "BSB",
                toName = MockStationData.get("BSB").name,
                journeyDateMillis = System.currentTimeMillis() + 172_800_000L
            )
        )
    )

    override suspend fun getAllTrains(): List<Train> = MockTrainData.trains

    override suspend fun searchTrainsBetween(
        fromCode: String,
        toCode: String,
        journeyDateMillis: Long
    ): List<Train> {
        val from = fromCode.uppercase()
        val to = toCode.uppercase()
        return MockTrainData.trains.filter { train ->
            val route = MockTrainData.routesByTrain[train.trainNumber] ?: return@filter false
            val fromIndex = route.stops.indexOfFirst { it.station.code.equals(from, ignoreCase = true) }
            val toIndex = route.stops.indexOfFirst { it.station.code.equals(to, ignoreCase = true) }
            fromIndex >= 0 && toIndex > fromIndex
        }
    }

    override suspend fun searchTrainsByQuery(query: String): List<Train> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        return MockTrainData.trains.filter { train ->
            train.trainNumber.contains(q, ignoreCase = true) ||
                train.trainName.contains(q, ignoreCase = true) ||
                train.source.code.contains(q, ignoreCase = true) ||
                train.destination.code.contains(q, ignoreCase = true)
        }
    }

    override suspend fun getTrainByNumber(trainNumber: String): Train? =
        MockTrainData.trains.firstOrNull { it.trainNumber == trainNumber }

    override suspend fun getTrainRoute(trainNumber: String): TrainRoute? =
        MockTrainData.routesByTrain[trainNumber]

    override suspend fun getPopularRoutes(): List<PopularRoute> = MockTrainData.popularRoutes

    override suspend fun getAnnouncements(): List<RailwayAnnouncement> = MockTrainData.announcements

    override fun observeRecentSearches(): Flow<List<RecentSearch>> = recentSearches.asStateFlow()

    override suspend fun addRecentSearch(search: RecentSearch) {
        recentSearches.update { current ->
            val deduped = current.filterNot {
                it.fromCode == search.fromCode && it.toCode == search.toCode
            }
            (listOf(search) + deduped).take(5)
        }
    }
}
