package com.caretrack.app.domain.model

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

data class HealthReading(
    val id: Long = 0L,
    val metricType: MetricType,
    val primaryValue: Double,
    val secondaryValue: Double? = null,
    val timestampMillis: Long,
    val notes: String = "",
    val isSampleData: Boolean = false
) {
    fun formattedValue(includeUnit: Boolean = true): String {
        val valueStr = when (metricType) {
            MetricType.HEART_RATE -> primaryValue.roundToInt().toString()
            MetricType.BLOOD_PRESSURE -> {
                val sys = primaryValue.roundToInt()
                val dia = (secondaryValue ?: 0.0).roundToInt()
                "$sys/$dia"
            }
            MetricType.OXYGEN_SATURATION -> primaryValue.roundToInt().toString()
            MetricType.WEIGHT -> String.format(Locale.US, "%.1f", primaryValue)
        }
        return if (includeUnit) "$valueStr ${metricType.unit}" else valueStr
    }

    fun comparisonText(previous: HealthReading?): String {
        if (previous == null) return "First logged reading"
        return when (metricType) {
            MetricType.HEART_RATE -> {
                val delta = (primaryValue - previous.primaryValue).roundToInt()
                formatDelta(delta.toString(), delta, "bpm")
            }
            MetricType.BLOOD_PRESSURE -> {
                val sysDelta = (primaryValue - previous.primaryValue).roundToInt()
                val diaDelta = ((secondaryValue ?: 0.0) - (previous.secondaryValue ?: 0.0)).roundToInt()
                val sysPrefix = if (sysDelta > 0) "+$sysDelta" else sysDelta.toString()
                val diaPrefix = if (diaDelta > 0) "+$diaDelta" else diaDelta.toString()
                if (sysDelta == 0 && diaDelta == 0) {
                    "Unchanged vs previous"
                } else {
                    "$sysPrefix/$diaPrefix mmHg vs previous"
                }
            }
            MetricType.OXYGEN_SATURATION -> {
                val delta = (primaryValue - previous.primaryValue).roundToInt()
                formatDelta(delta.toString(), delta, "%")
            }
            MetricType.WEIGHT -> {
                val delta = primaryValue - previous.primaryValue
                if (abs(delta) < 0.05) {
                    "Unchanged vs previous"
                } else {
                    val sign = if (delta > 0) "+" else "-"
                    val formatted = String.format(Locale.US, "%.1f", abs(delta))
                    "$sign$formatted kg vs previous"
                }
            }
        }
    }

    private fun formatDelta(absOrSigned: String, delta: Int, unit: String): String = when {
        delta > 0 -> "+$absOrSigned $unit vs previous"
        delta < 0 -> "$absOrSigned $unit vs previous"
        else -> "Unchanged vs previous"
    }
}
