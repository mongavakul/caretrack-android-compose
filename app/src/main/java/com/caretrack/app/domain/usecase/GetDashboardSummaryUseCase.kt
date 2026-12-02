package com.caretrack.app.domain.usecase

import com.caretrack.app.domain.model.DashboardSummary
import com.caretrack.app.domain.model.HealthStatus
import com.caretrack.app.domain.model.MetricSnapshot
import com.caretrack.app.domain.model.MetricType
import com.caretrack.app.domain.repository.ActivityRepository
import com.caretrack.app.domain.repository.HealthReadingRepository
import com.caretrack.app.domain.repository.ReminderRepository
import com.caretrack.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetDashboardSummaryUseCase @Inject constructor(
    private val healthReadingRepository: HealthReadingRepository,
    private val reminderRepository: ReminderRepository,
    private val activityRepository: ActivityRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val evaluateHealthStatusUseCase: EvaluateHealthStatusUseCase
) {
    operator fun invoke(): Flow<DashboardSummary> = combine(
        healthReadingRepository.observeAllReadings(),
        reminderRepository.observeUpcomingReminders(),
        activityRepository.observeWeeklyActivity(),
        userPreferencesRepository.observePreferences()
    ) { allReadings, upcomingReminders, weeklyActivity, preferences ->
        val sortedAll = allReadings.sortedByDescending { it.timestampMillis }
        val snapshots = MetricType.entries.map { type ->
            val forMetric = sortedAll.filter { it.metricType == type }
            val latest = forMetric.firstOrNull()
            val previous = forMetric.getOrNull(1)
            MetricSnapshot(
                metricType = type,
                latestReading = latest,
                previousReading = previous,
                status = latest?.let { evaluateHealthStatusUseCase(it) }
            )
        }

        val statuses = snapshots.mapNotNull { it.status }
        val overallStatus = when {
            statuses.any { it == HealthStatus.ATTENTION } -> HealthStatus.ATTENTION
            statuses.any { it == HealthStatus.ELEVATED } -> HealthStatus.ELEVATED
            statuses.all { it == HealthStatus.OPTIMAL } && statuses.isNotEmpty() -> HealthStatus.OPTIMAL
            else -> HealthStatus.NORMAL
        }
        val overallLabel = when (overallStatus) {
            HealthStatus.OPTIMAL -> "All tracked sample metrics look balanced"
            HealthStatus.NORMAL -> "Metrics are within expected ranges"
            HealthStatus.ELEVATED -> "One or more readings are mildly elevated"
            HealthStatus.ATTENTION -> "Review recent flagged readings"
        }

        DashboardSummary(
            userProfile = preferences.profile,
            metricSnapshots = snapshots,
            recentReadings = sortedAll.take(5),
            weeklyActivity = weeklyActivity,
            todayActivity = weeklyActivity.lastOrNull(),
            upcomingRemindersCount = upcomingReminders.size,
            overallStatusLabel = overallLabel,
            overallStatus = overallStatus
        )
    }
}
