package com.caretrack.app.domain.usecase

import com.caretrack.app.core.common.ValidationResult
import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.MetricType
import com.caretrack.app.domain.repository.HealthReadingRepository
import javax.inject.Inject

class SaveHealthReadingUseCase @Inject constructor(
    private val repository: HealthReadingRepository
) {
    fun validate(
        metricType: MetricType,
        primaryInput: String,
        secondaryInput: String
    ): ValidationResult {
        val primary = primaryInput.trim().toDoubleOrNull()
            ?: return ValidationResult.Invalid("Enter a valid ${metricType.primaryLabel.lowercase()}.")

        if (primary < metricType.minPrimary || primary > metricType.maxPrimary) {
            return ValidationResult.Invalid(
                "${metricType.primaryLabel} must be between ${metricType.minPrimary.toInt()} and ${metricType.maxPrimary.toInt()} ${metricType.unit}."
            )
        }

        if (metricType == MetricType.BLOOD_PRESSURE) {
            val secondary = secondaryInput.trim().toDoubleOrNull()
                ?: return ValidationResult.Invalid("Enter a valid diastolic value.")

            val minSec = metricType.minSecondary ?: 35.0
            val maxSec = metricType.maxSecondary ?: 160.0
            if (secondary < minSec || secondary > maxSec) {
                return ValidationResult.Invalid(
                    "Diastolic must be between ${minSec.toInt()} and ${maxSec.toInt()} ${metricType.unit}."
                )
            }
            if (primary <= secondary) {
                return ValidationResult.Invalid("Systolic must be greater than diastolic.")
            }
        }

        return ValidationResult.Valid
    }

    suspend operator fun invoke(reading: HealthReading): Result<Long> {
        val validation = validate(
            metricType = reading.metricType,
            primaryInput = reading.primaryValue.toString(),
            secondaryInput = reading.secondaryValue?.toString().orEmpty()
        )
        if (validation is ValidationResult.Invalid) {
            return Result.failure(IllegalArgumentException(validation.message))
        }

        return runCatching {
            if (reading.id == 0L) {
                repository.insertReading(reading)
            } else {
                repository.updateReading(reading)
                reading.id
            }
        }
    }
}
