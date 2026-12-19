package com.gatix.domain.repository

import com.gatix.domain.model.LiveTrainStatus
import kotlinx.coroutines.flow.Flow

interface LiveTrackingRepository {
    fun observeLiveStatus(trainNumber: String): Flow<LiveTrainStatus?>
    fun observeAllLiveTrains(): Flow<List<LiveTrainStatus>>
}
