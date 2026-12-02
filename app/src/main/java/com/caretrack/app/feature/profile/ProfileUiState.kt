package com.caretrack.app.feature.profile

import androidx.compose.runtime.Immutable
import com.caretrack.app.domain.model.AppThemeMode
import com.caretrack.app.domain.model.NotificationPreferences
import com.caretrack.app.domain.model.UserProfile

@Immutable
data class ProfileUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile = UserProfile(),
    val nameInput: String = "",
    val emailInput: String = "",
    val ageInput: String = "",
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val notifications: NotificationPreferences = NotificationPreferences(),
    val validationError: String? = null,
    val statusMessage: String? = null
)
