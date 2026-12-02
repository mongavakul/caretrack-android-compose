package com.caretrack.app.feature.readings

import androidx.lifecycle.SavedStateHandle
import com.caretrack.app.core.navigation.CareTrackRoutes
import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.MetricType
import com.caretrack.app.domain.usecase.SaveHealthReadingUseCase
import com.caretrack.app.testing.FakeHealthReadingRepository
import com.caretrack.app.testing.MainDispatcherRule
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddEditReadingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `saveReading creates new heart rate reading in repository`() = runTest {
        val repository = FakeHealthReadingRepository()
        val viewModel = AddEditReadingViewModel(
            savedStateHandle = SavedStateHandle(
                mapOf(
                    CareTrackRoutes.ARG_READING_ID to -1L,
                    CareTrackRoutes.ARG_METRIC_TYPE to MetricType.HEART_RATE.name
                )
            ),
            repository = repository,
            saveHealthReadingUseCase = SaveHealthReadingUseCase(repository)
        )

        viewModel.updatePrimaryInput("74")
        viewModel.updateNotes("Resting after morning walk")
        viewModel.saveReading()

        assertThat(viewModel.uiState.value.isSaved).isTrue()
        val all = repository.observeAllReadings().first()
        assertThat(all).hasSize(1)
        assertThat(all.first().primaryValue).isEqualTo(74.0)
        assertThat(all.first().notes).isEqualTo("Resting after morning walk")
    }

    @Test
    fun `saveReading rejects invalid blood pressure when systolic is not greater than diastolic`() = runTest {
        val repository = FakeHealthReadingRepository()
        val viewModel = AddEditReadingViewModel(
            savedStateHandle = SavedStateHandle(
                mapOf(
                    CareTrackRoutes.ARG_READING_ID to -1L,
                    CareTrackRoutes.ARG_METRIC_TYPE to MetricType.BLOOD_PRESSURE.name
                )
            ),
            repository = repository,
            saveHealthReadingUseCase = SaveHealthReadingUseCase(repository)
        )

        viewModel.updatePrimaryInput("80")
        viewModel.updateSecondaryInput("90")
        viewModel.saveReading()

        assertThat(viewModel.uiState.value.isSaved).isFalse()
        assertThat(viewModel.uiState.value.validationError).contains("greater than diastolic")
        assertThat(repository.observeAllReadings().first()).isEmpty()
    }

    @Test
    fun `edit mode loads existing reading and updates it`() = runTest {
        val existing = HealthReading(
            id = 5L,
            metricType = MetricType.WEIGHT,
            primaryValue = 72.4,
            timestampMillis = 1_700_000_000_000L,
            notes = "Initial"
        )
        val repository = FakeHealthReadingRepository(listOf(existing))
        val viewModel = AddEditReadingViewModel(
            savedStateHandle = SavedStateHandle(
                mapOf(
                    CareTrackRoutes.ARG_READING_ID to 5L,
                    CareTrackRoutes.ARG_METRIC_TYPE to MetricType.WEIGHT.name
                )
            ),
            repository = repository,
            saveHealthReadingUseCase = SaveHealthReadingUseCase(repository)
        )

        assertThat(viewModel.uiState.value.isEditMode).isTrue()
        assertThat(viewModel.uiState.value.primaryInput).isEqualTo("72.4")

        viewModel.updatePrimaryInput("71.8")
        viewModel.updateNotes("Updated weigh-in")
        viewModel.saveReading()

        assertThat(viewModel.uiState.value.isSaved).isTrue()
        val updated = repository.getReadingById(5L)
        assertThat(updated?.primaryValue).isEqualTo(71.8)
        assertThat(updated?.notes).isEqualTo("Updated weigh-in")
    }
}
