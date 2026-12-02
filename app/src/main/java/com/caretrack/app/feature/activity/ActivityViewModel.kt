package com.caretrack.app.feature.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caretrack.app.core.common.CareTrackLogger
import com.caretrack.app.domain.repository.ActivityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActivityViewModel @Inject constructor(
    private val activityRepository: ActivityRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActivityUiState())
    val uiState: StateFlow<ActivityUiState> = _uiState.asStateFlow()

    init {
        observeActivity()
    }

    fun observeActivity() {
        viewModelScope.launch {
            activityRepository.observeWeeklyActivity()
                .catch { throwable ->
                    CareTrackLogger.e(TAG, "Error loading weekly activity", throwable)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Unable to load activity data."
                        )
                    }
                }
                .collect { records ->
                    _uiState.update { current ->
                        val defaultIndex = if (records.isNotEmpty()) records.lastIndex else 0
                        val validIndex = if (current.weeklyRecords.isEmpty()) {
                            defaultIndex
                        } else {
                            current.selectedDayIndex.coerceIn(0, (records.size - 1).coerceAtLeast(0))
                        }
                        current.copy(
                            isLoading = false,
                            weeklyRecords = records,
                            selectedDayIndex = validIndex,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    fun selectDay(index: Int) {
        _uiState.update { state ->
            state.copy(
                selectedDayIndex = index.coerceIn(0, (state.weeklyRecords.size - 1).coerceAtLeast(0))
            )
        }
    }

    fun refreshMockSource() {
        viewModelScope.launch {
            runCatching {
                activityRepository.syncActivitySource()
            }.onFailure { throwable ->
                CareTrackLogger.w(TAG, "Unable to refresh activity source", throwable)
            }
        }
    }

    companion object {
        private const val TAG = "ActivityViewModel"
    }
}
