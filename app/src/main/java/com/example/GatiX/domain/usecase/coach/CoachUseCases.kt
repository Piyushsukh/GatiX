package com.gatix.domain.usecase.coach

import com.gatix.domain.model.TrainComposition
import com.gatix.domain.repository.CoachRepository

class GetCoachCompositionUseCase(private val repository: CoachRepository) {
    suspend operator fun invoke(trainNumber: String): TrainComposition? =
        repository.getCoachComposition(trainNumber)
}
