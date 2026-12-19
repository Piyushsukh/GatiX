package com.gatix.domain.usecase.pnr

import com.gatix.domain.model.PnrStatus
import com.gatix.domain.model.ValidationResult
import com.gatix.domain.repository.PnrRepository

class ValidatePnrUseCase {
    operator fun invoke(pnr: String): ValidationResult {
        val cleaned = pnr.trim()
        if (cleaned.isEmpty()) {
            return ValidationResult.Invalid("Please enter a 10-digit PNR number.")
        }
        if (!cleaned.all { it.isDigit() }) {
            return ValidationResult.Invalid("PNR must contain digits only.")
        }
        if (cleaned.length != 10) {
            return ValidationResult.Invalid("PNR must be exactly 10 digits long.")
        }
        return ValidationResult.Valid
    }
}

class GetPnrStatusUseCase(private val repository: PnrRepository) {
    suspend operator fun invoke(pnrNumber: String): PnrStatus? =
        repository.getPnrStatus(pnrNumber.trim())

    suspend fun getSamplePnrs(): List<String> = repository.getSamplePnrNumbers()
}
