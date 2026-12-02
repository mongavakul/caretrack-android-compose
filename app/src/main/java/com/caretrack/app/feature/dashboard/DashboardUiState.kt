package com.caretrack.app.feature.dashboard

import androidx.compose.runtime.Immutable
import com.caretrack.app.domain.model.ActivityRecord
import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.HealthStatus
import com.caretrack.app.domain.model.MetricSnapshot
import com.caretrack.app.domain.model.UserProfile

@Immutable
sealed interface DashboardUiState {
    data object Loading : DashboardUiState

    data class Success(
        val greeting: String,
        val currentDate: String,
        val userProfile: UserProfile,
        val overallStatusLabel: String,
        val overallStatus: HealthStatus,
        val metricSnapshots: List<MetricSnapshot>,
        val recentReadings: List<HealthReading>,
        val weeklyActivity: List<ActivityRecord>,
        val todayActivity: ActivityRecord?,
        val upcomingRemindersCount: Int
    ) : DashboardUiState

    data class Error(val message: String) : DashboardUiState
}
