package com.gatix.domain.repository

import com.gatix.domain.model.TrainComposition

interface CoachRepository {
    suspend fun getCoachComposition(trainNumber: String): TrainComposition?
}
