package com.example.tracker.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.tracker.data.TrackerDatabase
import com.example.tracker.data.TrackerEntity
import java.time.LocalDateTime
import java.time.ZoneId

/** Schedules one local-time reminder per enabled tracker, then schedules the next day after it fires. */
class TrackerNotificationScheduler(context: Context) {
    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(tracker: TrackerEntity) {
        if (!tracker.notificationEnabled) {
            cancel(tracker.id)
            return
        }

        val now = LocalDateTime.now()
        var next = now.withHour(tracker.notificationHour.coerceIn(0, 23))
            .withMinute(tracker.notificationMinute.coerceIn(0, 59))
            .withSecond(0)
            .withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        scheduleAt(tracker, next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
    }

    fun scheduleNextDay(tracker: TrackerEntity) {
        val next = LocalDateTime.now()
            .plusDays(1)
            .withHour(tracker.notificationHour.coerceIn(0, 23))
            .withMinute(tracker.notificationMinute.coerceIn(0, 59))
            .withSecond(0)
            .withNano(0)
        scheduleAt(tracker, next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
    }

    private fun scheduleAt(tracker: TrackerEntity, triggerAtMillis: Long) {
        val pendingIntent = alarmPendingIntent(tracker.id, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                // Still deliver reminders without special access; Android may defer them slightly.
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun cancel(trackerId: Long) {
        val pendingIntent = alarmPendingIntent(trackerId, PendingIntent.FLAG_NO_CREATE)
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
        cancelVisibleNotification(trackerId)
    }

    fun cancelVisibleNotification(trackerId: Long) {
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.cancel(notificationId(trackerId))
    }

    suspend fun scheduleEnabledTracker(trackerId: Long) {
        val tracker = TrackerDatabase.getInstance(appContext).trackerDao().getTrackerById(trackerId)
        if (tracker == null || !tracker.notificationEnabled) cancel(trackerId) else schedule(tracker)
    }

    suspend fun scheduleAll() {
        val dao = TrackerDatabase.getInstance(appContext).trackerDao()
        dao.getAllTrackers().forEach { tracker ->
            if (tracker.notificationEnabled) schedule(tracker) else cancel(tracker.id)
        }
    }

    private fun alarmPendingIntent(trackerId: Long, flag: Int): PendingIntent? {
        val intent = Intent(appContext, DailyTrackerAlarmReceiver::class.java).apply {
            action = "com.example.tracker.DAILY_ALARM.$trackerId"
            putExtra(EXTRA_TRACKER_ID, trackerId)
        }
        val flags = flag or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(appContext, trackerId.hashCode(), intent, flags)
    }

    companion object {
        const val EXTRA_TRACKER_ID = "com.example.tracker.extra.TRACKER_ID"
        const val EXTRA_RESPONSE_DATE = "com.example.tracker.extra.RESPONSE_DATE"
        const val EXTRA_RESPONSE = "com.example.tracker.extra.RESPONSE"
        const val CHANNEL_ID = "daily_tracker_reminders"

        fun notificationId(trackerId: Long): Int = trackerId.hashCode()
    }
}
