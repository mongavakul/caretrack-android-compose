package com.caretrack.app.domain.model

data class ActivityRecord(
    val id: Long = 0L,
    val epochDay: Long,
    val steps: Int,
    val distanceKm: Double,
    val activeMinutes: Int,
    val stepGoal: Int = 8_000,
    val isMockData: Boolean = true
) {
    val goalProgress: Float
        get() = (steps.toFloat() / stepGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
}
