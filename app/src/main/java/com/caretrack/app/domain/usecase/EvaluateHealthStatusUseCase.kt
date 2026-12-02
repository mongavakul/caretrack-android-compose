package com.caretrack.app.domain.usecase

import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.HealthStatus
import com.caretrack.app.domain.model.MetricType
import javax.inject.Inject

/**
 * Evaluates wellness status badges from logged readings.
 * Used purely for informational display in the UI, not clinical diagnosis.
 */
class EvaluateHealthStatusUseCase @Inject constructor() {

    operator fun invoke(reading: HealthReading): HealthStatus {
        return when (reading.metricType) {
            MetricType.HEART_RATE -> {
                val bpm = reading.primaryValue
                when {
                    bpm in 60.0..85.0 -> HealthStatus.OPTIMAL
                    bpm in 50.0..100.0 -> HealthStatus.NORMAL
                    bpm in 40.0..115.0 -> HealthStatus.ELEVATED
                    else -> HealthStatus.ATTENTION
                }
            }
            MetricType.BLOOD_PRESSURE -> {
                val sys = reading.primaryValue
                val dia = reading.secondaryValue ?: 0.0
                when {
                    sys < 120.0 && dia < 80.0 -> HealthStatus.OPTIMAL
                    sys < 130.0 && dia < 85.0 -> HealthStatus.NORMAL
                    sys < 140.0 && dia < 90.0 -> HealthStatus.ELEVATED
                    else -> HealthStatus.ATTENTION
                }
            }
            MetricType.OXYGEN_SATURATION -> {
                val spo2 = reading.primaryValue
                when {
                    spo2 >= 97.0 -> HealthStatus.OPTIMAL
                    spo2 >= 95.0 -> HealthStatus.NORMAL
                    spo2 >= 92.0 -> HealthStatus.ELEVATED
                    else -> HealthStatus.ATTENTION
                }
            }
            MetricType.WEIGHT -> {
                // Weight is trend-focused rather than a binary threshold.
                HealthStatus.NORMAL
            }
        }
    }
}
