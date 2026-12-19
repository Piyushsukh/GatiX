package com.gatix.domain.repository

import com.gatix.domain.model.FavoriteItem
import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.Train
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun observeFavorites(): Flow<List<FavoriteItem>>
    fun observeFavoriteKeys(): Flow<Set<String>>
    suspend fun toggleTrainFavorite(train: Train)
    suspend fun toggleStationFavorite(station: RailwayStation)
    suspend fun toggleRouteFavorite(from: RailwayStation, to: RailwayStation)
    suspend fun removeFavorite(key: String)
}
