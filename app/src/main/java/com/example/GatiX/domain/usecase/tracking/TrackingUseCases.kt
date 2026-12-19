package com.gatix.domain.usecase.tracking

import com.gatix.domain.model.LiveTrainStatus
import com.gatix.domain.repository.LiveTrackingRepository
import kotlinx.coroutines.flow.Flow

class ObserveLiveTrainStatusUseCase(private val repository: LiveTrackingRepository) {
    operator fun invoke(trainNumber: String): Flow<LiveTrainStatus?> =
        repository.observeLiveStatus(trainNumber)
}

class ObserveAllLiveTrainsUseCase(private val repository: LiveTrackingRepository) {
    operator fun invoke(): Flow<List<LiveTrainStatus>> =
        repository.observeAllLiveTrains()
}
