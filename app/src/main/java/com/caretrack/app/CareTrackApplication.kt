package com.caretrack.app

import android.app.Application
import com.caretrack.app.core.common.CareTrackLogger
import com.caretrack.app.core.database.DatabaseSeeder
import com.caretrack.app.core.di.ApplicationScope
import com.caretrack.app.core.notification.ReminderNotificationHelper
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class CareTrackApplication : Application() {

    @Inject
    lateinit var databaseSeeder: DatabaseSeeder

    @Inject
    lateinit var reminderNotificationHelper: ReminderNotificationHelper

    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        reminderNotificationHelper.ensureNotificationChannel()
        applicationScope.launch {
            runCatching {
                databaseSeeder.seedIfNeeded()
            }.onFailure { throwable ->
                CareTrackLogger.e("CareTrackApplication", "Failed to seed initial data", throwable)
            }
        }
    }
}
