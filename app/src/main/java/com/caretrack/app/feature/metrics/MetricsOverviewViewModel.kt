package com.caretrack.app.feature.metrics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caretrack.app.core.common.CareTrackLogger
import com.caretrack.app.domain.model.MetricSnapshot
import com.caretrack.app.domain.model.MetricType
import com.caretrack.app.domain.repository.HealthReadingRepository
import com.caretrack.app.domain.usecase.EvaluateHealthStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MetricsOverviewViewModel @Inject constructor(
    private val healthReadingRepository: HealthReadingRepository,
    private val evaluateHealthStatusUseCase: EvaluateHealthStatusUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MetricsOverviewUiState())
    val uiState: StateFlow<MetricsOverviewUiState> = _uiState.asStateFlow()

    init {
        observeMetrics()
    }

    fun observeMetrics() {
        viewModelScope.launch {
            healthReadingRepository.observeAllReadings()
                .catch { throwable ->
                    CareTrackLogger.e(TAG, "Error loading metrics overview", throwable)
                    _uiState.value = MetricsOverviewUiState(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Unable to load health metrics."
                    )
                }
                .collect { readings ->
                    val sorted = readings.sortedByDescending { it.timestampMillis }
                    val snapshots = MetricType.entries.map { type ->
                        val items = sorted.filter { it.metricType == type }
                        val latest = items.firstOrNull()
                        val previous = items.getOrNull(1)
                        MetricSnapshot(
                            metricType = type,
                            latestReading = latest,
                            previousReading = previous,
                            status = latest?.let { evaluateHealthStatusUseCase(it) }
                        )
                    }
                    _uiState.value = MetricsOverviewUiState(
                        isLoading = false,
                        snapshots = snapshots
                    )
                }
        }
    }

    companion object {
        private const val TAG = "MetricsOverviewVM"
    }
}
