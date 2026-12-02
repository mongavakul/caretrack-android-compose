package com.caretrack.app.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID, 0L)
        val title = intent.getStringExtra(ReminderNotificationHelper.EXTRA_TITLE)
            ?: "CareTrack Reminder"
        val description = intent.getStringExtra(ReminderNotificationHelper.EXTRA_DESCRIPTION)
            ?: "Time for your scheduled health check-in."

        ReminderNotificationHelper(context.applicationContext)
            .showNotification(id, title, description)
    }
}
