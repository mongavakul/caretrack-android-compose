package com.caretrack.app.feature.profile

import com.caretrack.app.domain.model.AppThemeMode
import com.caretrack.app.testing.FakeUserPreferencesRepository
import com.caretrack.app.testing.MainDispatcherRule
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `selecting theme mode persists preference`() = runTest {
        val repository = FakeUserPreferencesRepository()
        val viewModel = ProfileViewModel(repository)

        viewModel.selectThemeMode(AppThemeMode.DARK)

        assertThat(viewModel.uiState.value.themeMode).isEqualTo(AppThemeMode.DARK)
        assertThat(repository.observePreferences().first().themeMode).isEqualTo(AppThemeMode.DARK)
    }

    @Test
    fun `saving valid profile updates repository and clears errors`() = runTest {
        val repository = FakeUserPreferencesRepository()
        val viewModel = ProfileViewModel(repository)

        viewModel.updateNameInput("Jordan Lee")
        viewModel.updateEmailInput("jordan@caretrack.dev")
        viewModel.updateAgeInput("42")
        viewModel.saveProfile()

        assertThat(viewModel.uiState.value.validationError).isNull()
        assertThat(viewModel.uiState.value.statusMessage).isEqualTo("Profile saved")
        val saved = repository.observePreferences().first().profile
        assertThat(saved.name).isEqualTo("Jordan Lee")
        assertThat(saved.age).isEqualTo(42)
    }

    @Test
    fun `invalid email blocks profile save`() = runTest {
        val repository = FakeUserPreferencesRepository()
        val viewModel = ProfileViewModel(repository)

        viewModel.updateNameInput("Jordan Lee")
        viewModel.updateEmailInput("not-an-email")
        viewModel.updateAgeInput("42")
        viewModel.saveProfile()

        assertThat(viewModel.uiState.value.validationError).contains("valid email")
    }
}
