package com.gatix.data.repository

import com.gatix.data.local.mock.MockLocomotiveData
import com.gatix.data.local.mock.MockTrainData
import com.gatix.domain.model.Locomotive
import com.gatix.domain.model.TrainComposition
import com.gatix.domain.repository.CoachRepository
import com.gatix.domain.repository.LocomotiveRepository

class FakeLocomotiveRepository : LocomotiveRepository {
    override suspend fun getLocomotiveForTrain(trainNumber: String): Locomotive? {
        val locoClass = MockLocomotiveData.trainToLocoClass[trainNumber] ?: "WAP-7"
        return MockLocomotiveData.byClass[locoClass]
    }

    override suspend fun getAllLocomotiveClasses(): List<Locomotive> =
        MockLocomotiveData.locomotiveClasses

    override suspend fun getLocomotiveByClass(locoClass: String): Locomotive? =
        MockLocomotiveData.byClass[locoClass]
}

class FakeCoachRepository : CoachRepository {
    override suspend fun getCoachComposition(trainNumber: String): TrainComposition? =
        MockTrainData.compositions[trainNumber]
}
