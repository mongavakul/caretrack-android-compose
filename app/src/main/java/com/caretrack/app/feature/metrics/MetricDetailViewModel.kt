package com.caretrack.app.feature.metrics

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caretrack.app.core.common.CareTrackLogger
import com.caretrack.app.core.navigation.CareTrackRoutes
import com.caretrack.app.domain.model.DateRange
import com.caretrack.app.domain.model.MetricType
import com.caretrack.app.domain.repository.HealthReadingRepository
import com.caretrack.app.domain.usecase.EvaluateHealthStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MetricDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val healthReadingRepository: HealthReadingRepository,
    private val evaluateHealthStatusUseCase: EvaluateHealthStatusUseCase
) : ViewModel() {

    private val metricType: MetricType = run {
        val raw = savedStateHandle.get<String>(CareTrackRoutes.ARG_METRIC_TYPE)
        runCatching { MetricType.valueOf(raw.orEmpty()) }.getOrDefault(MetricType.HEART_RATE)
    }

    private val selectedRangeFlow = MutableStateFlow(DateRange.THIRTY_DAYS)

    private val _uiState = MutableStateFlow(MetricDetailUiState(metricType = metricType))
    val uiState: StateFlow<MetricDetailUiState> = _uiState.asStateFlow()

    init {
        observeReadings()
    }

    fun observeReadings() {
        viewModelScope.launch {
            combine(
                healthReadingRepository.observeReadingsByMetric(metricType),
                selectedRangeFlow
            ) { readings, range ->
                val sortedDesc = readings.sortedByDescending { it.timestampMillis }
                val cutoffMillis = range.days?.let { days ->
                    System.currentTimeMillis() - days * 86_400_000L
                }
                val filtered = if (cutoffMillis == null) {
                    sortedDesc
                } else {
                    sortedDesc.filter { it.timestampMillis >= cutoffMillis }
                }

                val latest = filtered.firstOrNull() ?: sortedDesc.firstOrNull()
                val previous = if (filtered.isNotEmpty()) {
                    filtered.getOrNull(1)
                } else {
                    sortedDesc.getOrNull(1)
                }

                MetricDetailUiState(
                    isLoading = false,
                    metricType = metricType,
                    selectedRange = range,
                    latestReading = latest,
                    previousReading = previous,
                    latestStatus = latest?.let { evaluateHealthStatusUseCase(it) },
                    comparisonText = latest?.comparisonText(previous) ?: "No readings recorded",
                    filteredReadings = filtered,
                    allReadingsCount = sortedDesc.size
                )
            }
                .catch { throwable ->
                    CareTrackLogger.e(TAG, "Error observing $metricType readings", throwable)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Failed to load readings."
                    )
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    fun selectDateRange(range: DateRange) {
        selectedRangeFlow.value = range
    }

    fun deleteReading(id: Long) {
        viewModelScope.launch {
            runCatching {
                healthReadingRepository.deleteReading(id)
            }.onFailure { throwable ->
                CareTrackLogger.e(TAG, "Failed to delete reading id=$id", throwable)
            }
        }
    }

    companion object {
        private const val TAG = "MetricDetailViewModel"
    }
}
