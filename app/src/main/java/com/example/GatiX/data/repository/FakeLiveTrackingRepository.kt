package com.gatix.data.repository

import com.gatix.data.local.mock.MockTrainData
import com.gatix.domain.model.DataSourceStatus
import com.gatix.domain.model.LiveTrainStatus
import com.gatix.domain.model.Train
import com.gatix.domain.model.TrainRoute
import com.gatix.domain.repository.LiveTrackingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.math.roundToInt
import kotlin.math.sin

class FakeLiveTrackingRepository : LiveTrackingRepository {

    private val trackedTrainNumbers = listOf("12951", "12952", "22436", "12301", "12622")

    private val initialProgressByTrain = mapOf(
        "12951" to 0.56f,
        "12952" to 0.34f,
        "22436" to 0.62f,
        "12301" to 0.44f,
        "12622" to 0.28f
    )

    override fun observeLiveStatus(trainNumber: String): Flow<LiveTrainStatus?> = flow {
        val train = MockTrainData.trains.firstOrNull { it.trainNumber == trainNumber }
        val route = MockTrainData.routesByTrain[trainNumber]
        if (train == null || route == null || route.stops.size < 2) {
            emit(null)
            return@flow
        }
        var progress = initialProgressByTrain[trainNumber] ?: 0.35f
        var tick = 0
        while (true) {
            emit(buildSimulatedStatus(train, route, progress, tick))
            delay(1800L)
            tick++
            progress += 0.008f
            if (progress > 0.96f) progress = 0.08f
        }
    }

    override fun observeAllLiveTrains(): Flow<List<LiveTrainStatus>> = flow {
        var tick = 0
        val progresses = initialProgressByTrain.toMutableMap()
        while (true) {
            val statuses = trackedTrainNumbers.mapNotNull { trainNo ->
                val train = MockTrainData.trains.firstOrNull { it.trainNumber == trainNo } ?: return@mapNotNull null
                val route = MockTrainData.routesByTrain[trainNo] ?: return@mapNotNull null
                if (route.stops.size < 2) return@mapNotNull null
                val p = progresses[trainNo] ?: 0.3f
                buildSimulatedStatus(train, route, p, tick)
            }
            emit(statuses)
            delay(2000L)
            tick++
            trackedTrainNumbers.forEach { no ->
                val next = (progresses[no] ?: 0.3f) + 0.006f
                progresses[no] = if (next > 0.96f) 0.08f else next
            }
        }
    }

    private fun buildSimulatedStatus(
        train: Train,
        route: TrainRoute,
        progress: Float,
        tick: Int
    ): LiveTrainStatus {
        val totalKm = train.distanceKm.toDouble().coerceAtLeast(1.0)
        val travelledKm = (totalKm * progress).coerceIn(0.0, totalKm)
        val remainingKm = (totalKm - travelledKm).coerceAtLeast(0.0)

        val stops = route.stops
        val nextIndex = stops.indexOfFirst { it.distanceFromSourceKm >= travelledKm }
            .takeIf { it > 0 } ?: (stops.size - 1)
        val prevIndex = (nextIndex - 1).coerceAtLeast(0)
        val prevStop = stops[prevIndex]
        val nextStop = stops[nextIndex]

        val segDist = (nextStop.distanceFromSourceKm - prevStop.distanceFromSourceKm).coerceAtLeast(1)
        val segFrac = ((travelledKm - prevStop.distanceFromSourceKm) / segDist).coerceIn(0.0, 1.0)

        val lat = prevStop.station.latitude + (nextStop.station.latitude - prevStop.station.latitude) * segFrac
        val lng = prevStop.station.longitude + (nextStop.station.longitude - prevStop.station.longitude) * segFrac

        val cruiseBase = train.averageSpeedKmh.coerceAtLeast(65)
        val maxPerm = train.maxPermittedSpeedKmh.coerceAtLeast(110)
        val oscillation = (sin(tick * 0.7) * 14).roundToInt()
        val currentSpeed = (cruiseBase + 16 + oscillation).coerceIn(38, maxPerm - 8)

        val distToNext = (nextStop.distanceFromSourceKm - travelledKm).coerceAtLeast(1.0)
        val minsToNext = ((distToNext / currentSpeed.coerceAtLeast(40)) * 60).roundToInt().coerceAtLeast(2)

        return LiveTrainStatus(
            trainNumber = train.trainNumber,
            trainName = train.trainName,
            latitude = lat,
            longitude = lng,
            currentSpeedKmh = currentSpeed,
            averageSpeedKmh = train.averageSpeedKmh,
            maxPermittedSpeedKmh = maxPerm,
            delayMinutes = train.delayMinutes,
            previousStation = prevStop.station,
            nextStation = nextStop.station,
            currentLocationLabel = "Between ${prevStop.station.name} & ${nextStop.station.name}",
            distanceTravelledKm = travelledKm,
            remainingDistanceKm = remainingKm,
            etaNextStation = "~${minsToNext} min (simulated)",
            scheduledArrivalNext = nextStop.arrivalTime ?: nextStop.departureTime ?: "--:--",
            progressFraction = progress,
            completedStopIndex = prevIndex,
            lastUpdatedMillis = System.currentTimeMillis(),
            dataStatus = DataSourceStatus.SIMULATED
        )
    }
}
