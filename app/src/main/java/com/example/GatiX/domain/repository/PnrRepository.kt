package com.gatix.domain.repository

import com.gatix.domain.model.PnrStatus

interface PnrRepository {
    suspend fun getPnrStatus(pnrNumber: String): PnrStatus?
    suspend fun getSamplePnrNumbers(): List<String>
}
