package com.caretrack.app.domain.repository

import com.caretrack.app.domain.model.AppThemeMode
import com.caretrack.app.domain.model.NotificationPreferences
import com.caretrack.app.domain.model.UserPreferences
import com.caretrack.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    fun observePreferences(): Flow<UserPreferences>
    suspend fun updateProfile(profile: UserProfile)
    suspend fun updateThemeMode(themeMode: AppThemeMode)
    suspend fun updateNotificationPreferences(preferences: NotificationPreferences)
}
