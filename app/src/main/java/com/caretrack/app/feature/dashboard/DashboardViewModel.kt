package com.caretrack.app.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caretrack.app.core.common.CareTrackLogger
import com.caretrack.app.core.common.DateTimeUtils
import com.caretrack.app.domain.usecase.GetDashboardSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getDashboardSummaryUseCase: GetDashboardSummaryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeDashboard()
    }

    fun observeDashboard() {
        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading
            getDashboardSummaryUseCase()
                .catch { throwable ->
                    CareTrackLogger.e(TAG, "Error loading dashboard summary", throwable)
                    _uiState.value = DashboardUiState.Error(
                        throwable.message ?: "Unable to load your health summary."
                    )
                }
                .collect { summary ->
                    _uiState.value = DashboardUiState.Success(
                        greeting = DateTimeUtils.greetingForHour(),
                        currentDate = DateTimeUtils.formatHeaderDate(),
                        userProfile = summary.userProfile,
                        overallStatusLabel = summary.overallStatusLabel,
                        overallStatus = summary.overallStatus,
                        metricSnapshots = summary.metricSnapshots,
                        recentReadings = summary.recentReadings,
                        weeklyActivity = summary.weeklyActivity,
                        todayActivity = summary.todayActivity,
                        upcomingRemindersCount = summary.upcomingRemindersCount
                    )
                }
        }
    }

    companion object {
        private const val TAG = "DashboardViewModel"
    }
}
