package com.caretrack.app.feature.metrics

import androidx.compose.runtime.Immutable
import com.caretrack.app.domain.model.DateRange
import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.HealthStatus
import com.caretrack.app.domain.model.MetricSnapshot
import com.caretrack.app.domain.model.MetricType

@Immutable
data class MetricsOverviewUiState(
    val isLoading: Boolean = true,
    val snapshots: List<MetricSnapshot> = emptyList(),
    val errorMessage: String? = null
)

@Immutable
data class MetricDetailUiState(
    val isLoading: Boolean = true,
    val metricType: MetricType = MetricType.HEART_RATE,
    val selectedRange: DateRange = DateRange.THIRTY_DAYS,
    val latestReading: HealthReading? = null,
    val previousReading: HealthReading? = null,
    val latestStatus: HealthStatus? = null,
    val comparisonText: String = "",
    val filteredReadings: List<HealthReading> = emptyList(),
    val allReadingsCount: Int = 0,
    val errorMessage: String? = null
)
