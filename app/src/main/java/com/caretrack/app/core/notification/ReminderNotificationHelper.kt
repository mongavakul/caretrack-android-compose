package com.caretrack.app.core.notification

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.caretrack.app.MainActivity
import com.caretrack.app.R
import com.caretrack.app.core.common.CareTrackLogger
import com.caretrack.app.domain.model.Reminder
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

interface ReminderNotifier {
    fun scheduleReminderNotification(reminder: Reminder)
    fun cancelReminderNotification(reminderId: Long)
}

@Singleton
class ReminderNotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) : ReminderNotifier {
    fun ensureNotificationChannel() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "CareTrack Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Scheduled wellness and health check-in reminders"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    override fun scheduleReminderNotification(reminder: Reminder) {
        if (reminder.isCompleted || reminder.scheduledAtMillis <= System.currentTimeMillis()) {
            cancelReminderNotification(reminder.id)
            return
        }
        ensureNotificationChannel()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(
            reminderId = reminder.id,
            title = reminder.title,
            description = reminder.description
        )
        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                reminder.scheduledAtMillis,
                pendingIntent
            )
            CareTrackLogger.d(TAG, "Scheduled reminder notification id=${reminder.id}")
        }.onFailure { throwable ->
            CareTrackLogger.w(TAG, "Unable to schedule alarm for reminder ${reminder.id}", throwable)
        }
    }

    override fun cancelReminderNotification(reminderId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(
            reminderId = reminderId,
            title = "",
            description = ""
        )
        alarmManager.cancel(pendingIntent)
    }

    fun showNotification(reminderId: Long, title: String, description: String) {
        if (!hasNotificationPermission()) {
            CareTrackLogger.d(TAG, "Skipping notification id=$reminderId: permission not granted")
            return
        }
        ensureNotificationChannel()
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            reminderId.toInt(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(description.ifBlank { "Scheduled CareTrack reminder" })
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(reminderId.toInt(), notification)
        }.onFailure { throwable ->
            CareTrackLogger.w(TAG, "Failed to post notification id=$reminderId", throwable)
        }
    }

    private fun buildAlarmPendingIntent(
        reminderId: Long,
        title: String,
        description: String
    ): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_DESCRIPTION, description)
        }
        return PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private const val TAG = "ReminderNotification"
        const val CHANNEL_ID = "caretrack_reminders"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_DESCRIPTION = "extra_description"
    }
}
