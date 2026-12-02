package com.caretrack.app.feature.readings

import androidx.compose.runtime.Immutable
import com.caretrack.app.domain.model.MetricType
import java.time.LocalDate
import java.time.LocalTime

@Immutable
data class AddEditReadingUiState(
    val readingId: Long = 0L,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val selectedMetric: MetricType = MetricType.HEART_RATE,
    val primaryInput: String = "",
    val secondaryInput: String = "",
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedTime: LocalTime = LocalTime.now().withSecond(0).withNano(0),
    val notes: String = "",
    val validationError: String? = null,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false
)
