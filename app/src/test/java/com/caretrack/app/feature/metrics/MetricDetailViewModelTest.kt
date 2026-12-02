package com.caretrack.app.feature.metrics

import androidx.lifecycle.SavedStateHandle
import com.caretrack.app.core.navigation.CareTrackRoutes
import com.caretrack.app.domain.model.DateRange
import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.MetricType
import com.caretrack.app.domain.usecase.EvaluateHealthStatusUseCase
import com.caretrack.app.testing.FakeHealthReadingRepository
import com.caretrack.app.testing.MainDispatcherRule
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MetricDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `date range filtering and deletion update metric detail state`() = runTest {
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val repository = FakeHealthReadingRepository(
            listOf(
                HealthReading(1L, MetricType.HEART_RATE, 70.0, timestampMillis = now - 2 * dayMs),
                HealthReading(2L, MetricType.HEART_RATE, 74.0, timestampMillis = now - 15 * dayMs),
                HealthReading(3L, MetricType.HEART_RATE, 76.0, timestampMillis = now - 45 * dayMs)
            )
        )

        val viewModel = MetricDetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf(CareTrackRoutes.ARG_METRIC_TYPE to MetricType.HEART_RATE.name)),
            healthReadingRepository = repository,
            evaluateHealthStatusUseCase = EvaluateHealthStatusUseCase()
        )

        // Default is 30D -> 2 readings
        assertThat(viewModel.uiState.value.filteredReadings).hasSize(2)
        assertThat(viewModel.uiState.value.latestReading?.primaryValue).isEqualTo(70.0)
        assertThat(viewModel.uiState.value.comparisonText).isEqualTo("-4 bpm vs previous")

        // Switch to 7D -> 1 reading
        viewModel.selectDateRange(DateRange.SEVEN_DAYS)
        assertThat(viewModel.uiState.value.filteredReadings).hasSize(1)

        // Switch to ALL -> 3 readings
        viewModel.selectDateRange(DateRange.ALL)
        assertThat(viewModel.uiState.value.filteredReadings).hasSize(3)

        // Delete one reading
        viewModel.deleteReading(1L)
        assertThat(viewModel.uiState.value.filteredReadings).hasSize(2)
        assertThat(viewModel.uiState.value.latestReading?.primaryValue).isEqualTo(74.0)
    }
}
