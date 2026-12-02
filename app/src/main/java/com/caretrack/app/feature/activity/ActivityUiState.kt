package com.caretrack.app.feature.activity

import androidx.compose.runtime.Immutable
import com.caretrack.app.domain.model.ActivityRecord

@Immutable
data class ActivityUiState(
    val isLoading: Boolean = true,
    val weeklyRecords: List<ActivityRecord> = emptyList(),
    val selectedDayIndex: Int = 0,
    val errorMessage: String? = null
) {
    val selectedRecord: ActivityRecord?
        get() = weeklyRecords.getOrNull(selectedDayIndex) ?: weeklyRecords.lastOrNull()

    val weeklyTotalSteps: Int
        get() = weeklyRecords.sumOf { it.steps }

    val weeklyTotalDistanceKm: Double
        get() = weeklyRecords.sumOf { it.distanceKm }

    val weeklyTotalActiveMinutes: Int
        get() = weeklyRecords.sumOf { it.activeMinutes }
}
