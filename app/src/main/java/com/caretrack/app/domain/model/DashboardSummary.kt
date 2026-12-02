package com.caretrack.app.domain.model

data class MetricSnapshot(
    val metricType: MetricType,
    val latestReading: HealthReading?,
    val previousReading: HealthReading?,
    val status: HealthStatus?
)

data class DashboardSummary(
    val userProfile: UserProfile,
    val metricSnapshots: List<MetricSnapshot>,
    val recentReadings: List<HealthReading>,
    val weeklyActivity: List<ActivityRecord>,
    val todayActivity: ActivityRecord?,
    val upcomingRemindersCount: Int,
    val overallStatusLabel: String,
    val overallStatus: HealthStatus
)
