package com.gatix.domain.usecase.locomotive

import com.gatix.domain.model.Locomotive
import com.gatix.domain.repository.LocomotiveRepository

class GetLocomotiveForTrainUseCase(private val repository: LocomotiveRepository) {
    suspend operator fun invoke(trainNumber: String): Locomotive? =
        repository.getLocomotiveForTrain(trainNumber)
}

class GetAllLocomotiveClassesUseCase(private val repository: LocomotiveRepository) {
    suspend operator fun invoke(): List<Locomotive> =
        repository.getAllLocomotiveClasses()
}
