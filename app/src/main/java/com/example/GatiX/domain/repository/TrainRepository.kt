package com.gatix.domain.repository

import com.gatix.domain.model.PopularRoute
import com.gatix.domain.model.RailwayAnnouncement
import com.gatix.domain.model.RecentSearch
import com.gatix.domain.model.Train
import com.gatix.domain.model.TrainRoute
import kotlinx.coroutines.flow.Flow

interface TrainRepository {
    suspend fun getAllTrains(): List<Train>
    suspend fun searchTrainsBetween(
        fromCode: String,
        toCode: String,
        journeyDateMillis: Long
    ): List<Train>
    suspend fun searchTrainsByQuery(query: String): List<Train>
    suspend fun getTrainByNumber(trainNumber: String): Train?
    suspend fun getTrainRoute(trainNumber: String): TrainRoute?
    suspend fun getPopularRoutes(): List<PopularRoute>
    suspend fun getAnnouncements(): List<RailwayAnnouncement>
    fun observeRecentSearches(): Flow<List<RecentSearch>>
    suspend fun addRecentSearch(search: RecentSearch)
}
