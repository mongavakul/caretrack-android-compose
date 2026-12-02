package com.caretrack.app.feature.readings

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caretrack.app.core.common.CareTrackLogger
import com.caretrack.app.core.common.DateTimeUtils
import com.caretrack.app.core.common.ValidationResult
import com.caretrack.app.core.navigation.CareTrackRoutes
import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.MetricType
import com.caretrack.app.domain.repository.HealthReadingRepository
import com.caretrack.app.domain.usecase.SaveHealthReadingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class AddEditReadingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: HealthReadingRepository,
    private val saveHealthReadingUseCase: SaveHealthReadingUseCase
) : ViewModel() {

    private val argReadingId: Long = savedStateHandle.get<Long>(CareTrackRoutes.ARG_READING_ID) ?: -1L
    private val argMetricType: MetricType = run {
        val raw = savedStateHandle.get<String>(CareTrackRoutes.ARG_METRIC_TYPE)
        runCatching { MetricType.valueOf(raw.orEmpty()) }.getOrDefault(MetricType.HEART_RATE)
    }

    private val _uiState = MutableStateFlow(
        AddEditReadingUiState(
            readingId = if (argReadingId > 0L) argReadingId else 0L,
            isEditMode = argReadingId > 0L,
            isLoading = argReadingId > 0L,
            selectedMetric = argMetricType
        )
    )
    val uiState: StateFlow<AddEditReadingUiState> = _uiState.asStateFlow()

    init {
        if (argReadingId > 0L) {
            loadExistingReading(argReadingId)
        }
    }

    private fun loadExistingReading(id: Long) {
        viewModelScope.launch {
            val reading = repository.getReadingById(id)
            if (reading != null) {
                val dateTime = DateTimeUtils.toLocalDateTime(reading.timestampMillis)
                val primaryStr = if (reading.metricType == MetricType.WEIGHT) {
                    String.format(Locale.US, "%.1f", reading.primaryValue)
                } else {
                    reading.primaryValue.roundToInt().toString()
                }
                val secondaryStr = reading.secondaryValue?.roundToInt()?.toString().orEmpty()
                _uiState.update {
                    it.copy(
                        readingId = reading.id,
                        isEditMode = true,
                        isLoading = false,
                        selectedMetric = reading.metricType,
                        primaryInput = primaryStr,
                        secondaryInput = secondaryStr,
                        selectedDate = dateTime.toLocalDate(),
                        selectedTime = dateTime.toLocalTime().withSecond(0).withNano(0),
                        notes = reading.notes
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        validationError = "Reading could not be found."
                    )
                }
            }
        }
    }

    fun selectMetric(metricType: MetricType) {
        if (_uiState.value.isEditMode) return
        _uiState.update {
            it.copy(
                selectedMetric = metricType,
                primaryInput = "",
                secondaryInput = "",
                validationError = null
            )
        }
    }

    fun updatePrimaryInput(value: String) {
        _uiState.update { it.copy(primaryInput = value, validationError = null) }
    }

    fun updateSecondaryInput(value: String) {
        _uiState.update { it.copy(secondaryInput = value, validationError = null) }
    }

    fun updateDate(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date, validationError = null) }
    }

    fun updateTime(time: LocalTime) {
        _uiState.update { it.copy(selectedTime = time, validationError = null) }
    }

    fun updateNotes(notes: String) {
        _uiState.update { it.copy(notes = notes) }
    }

    fun saveReading() {
        val current = _uiState.value
        val validation = saveHealthReadingUseCase.validate(
            metricType = current.selectedMetric,
            primaryInput = current.primaryInput,
            secondaryInput = current.secondaryInput
        )
        if (validation is ValidationResult.Invalid) {
            _uiState.update { it.copy(validationError = validation.message) }
            return
        }

        val primaryValue = current.primaryInput.trim().toDouble()
        val secondaryValue = if (current.selectedMetric == MetricType.BLOOD_PRESSURE) {
            current.secondaryInput.trim().toDouble()
        } else {
            null
        }
        val timestampMillis = DateTimeUtils.toEpochMillis(current.selectedDate, current.selectedTime)

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, validationError = null) }
            val reading = HealthReading(
                id = current.readingId,
                metricType = current.selectedMetric,
                primaryValue = primaryValue,
                secondaryValue = secondaryValue,
                timestampMillis = timestampMillis,
                notes = current.notes.trim(),
                isSampleData = false
            )
            saveHealthReadingUseCase(reading)
                .onSuccess {
                    CareTrackLogger.i(TAG, "Saved reading id=$it metric=${reading.metricType}")
                    _uiState.update { it.copy(isSaving = false, isSaved = true) }
                }
                .onFailure { throwable ->
                    CareTrackLogger.e(TAG, "Failed to save reading", throwable)
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            validationError = throwable.message ?: "Unable to save reading."
                        )
                    }
                }
        }
    }

    fun deleteReading() {
        val id = _uiState.value.readingId
        if (id <= 0L) return
        viewModelScope.launch {
            runCatching {
                repository.deleteReading(id)
            }.onSuccess {
                _uiState.update { it.copy(isDeleted = true) }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(validationError = throwable.message ?: "Unable to delete reading.")
                }
            }
        }
    }

    companion object {
        private const val TAG = "AddEditReadingVM"
    }
}
