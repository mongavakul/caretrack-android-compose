package com.caretrack.app.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caretrack.app.core.common.CareTrackLogger
import com.caretrack.app.domain.model.AppThemeMode
import com.caretrack.app.domain.model.NotificationPreferences
import com.caretrack.app.domain.model.UserProfile
import com.caretrack.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var hasInitializedInputs = false

    init {
        viewModelScope.launch {
            preferencesRepository.observePreferences().collect { prefs ->
                _uiState.update { current ->
                    val shouldPopulateInputs = !hasInitializedInputs
                    hasInitializedInputs = true
                    current.copy(
                        isLoading = false,
                        profile = prefs.profile,
                        nameInput = if (shouldPopulateInputs) prefs.profile.name else current.nameInput,
                        emailInput = if (shouldPopulateInputs) prefs.profile.email else current.emailInput,
                        ageInput = if (shouldPopulateInputs) prefs.profile.age.toString() else current.ageInput,
                        themeMode = prefs.themeMode,
                        notifications = prefs.notifications
                    )
                }
            }
        }
    }

    fun updateNameInput(name: String) {
        _uiState.update { it.copy(nameInput = name, validationError = null, statusMessage = null) }
    }

    fun updateEmailInput(email: String) {
        _uiState.update { it.copy(emailInput = email, validationError = null, statusMessage = null) }
    }

    fun updateAgeInput(age: String) {
        _uiState.update { it.copy(ageInput = age, validationError = null, statusMessage = null) }
    }

    fun saveProfile() {
        val current = _uiState.value
        val trimmedName = current.nameInput.trim()
        val trimmedEmail = current.emailInput.trim()
        val age = current.ageInput.trim().toIntOrNull()

        val error = when {
            trimmedName.isEmpty() -> "Name cannot be empty."
            trimmedEmail.isEmpty() || !trimmedEmail.contains("@") || !trimmedEmail.contains(".") ->
                "Enter a valid email address."
            age == null || age !in 1..120 -> "Age must be between 1 and 120."
            else -> null
        }

        if (error != null) {
            _uiState.update { it.copy(validationError = error, statusMessage = null) }
            return
        }

        val updatedProfile = UserProfile(
            name = trimmedName,
            email = trimmedEmail,
            age = age!!
        )

        viewModelScope.launch {
            runCatching {
                preferencesRepository.updateProfile(updatedProfile)
            }.onSuccess {
                CareTrackLogger.i(TAG, "Updated user profile in DataStore")
                _uiState.update {
                    it.copy(
                        profile = updatedProfile,
                        validationError = null,
                        statusMessage = "Profile saved"
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(validationError = throwable.message ?: "Unable to save profile.")
                }
            }
        }
    }

    fun selectThemeMode(themeMode: AppThemeMode) {
        viewModelScope.launch {
            preferencesRepository.updateThemeMode(themeMode)
        }
    }

    fun toggleRemindersNotifications(enabled: Boolean) {
        val updated = _uiState.value.notifications.copy(remindersEnabled = enabled)
        viewModelScope.launch {
            preferencesRepository.updateNotificationPreferences(updated)
        }
    }

    fun toggleDailyCheckInNotifications(enabled: Boolean) {
        val updated = _uiState.value.notifications.copy(dailyCheckInEnabled = enabled)
        viewModelScope.launch {
            preferencesRepository.updateNotificationPreferences(updated)
        }
    }

    companion object {
        private const val TAG = "ProfileViewModel"
    }
}
