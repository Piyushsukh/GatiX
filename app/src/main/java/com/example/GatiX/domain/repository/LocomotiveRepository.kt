package com.gatix.domain.repository

import com.gatix.domain.model.Locomotive

interface LocomotiveRepository {
    suspend fun getLocomotiveForTrain(trainNumber: String): Locomotive?
    suspend fun getAllLocomotiveClasses(): List<Locomotive>
    suspend fun getLocomotiveByClass(locoClass: String): Locomotive?
}
