package com.example.tracker.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.tracker.data.TrackerDatabase
import com.example.tracker.logic.ResponseDateCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Fires at a tracker's selected local time and schedules its next daily occurrence. */
class DailyTrackerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val trackerId = intent.getLongExtra(TrackerNotificationScheduler.EXTRA_TRACKER_ID, -1L)
        if (trackerId < 0L) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = TrackerDatabase.getInstance(appContext).trackerDao()
                val tracker = dao.getTrackerById(trackerId) ?: return@launch
                if (!tracker.notificationEnabled) return@launch

                val today = LocalDate.now()
                val responseDate = ResponseDateCalculator.forDailyReminder(
                    today = today,
                    respondOnFollowingDay = tracker.respondOnFollowingDay
                )
                val alreadyAnswered = dao.getDailyResponse(trackerId, responseDate.toEpochDay()) != null
                val scheduler = TrackerNotificationScheduler(appContext)
                if (!alreadyAnswered) {
                    TrackerNotificationPublisher.show(appContext, tracker, responseDate)
                } else {
                    // Also clear any notification left over from a previous day.
                    scheduler.cancelVisibleNotification(trackerId)
                }

                // Whether a reminder was shown or suppressed, schedule tomorrow's check.
                scheduler.scheduleNextDay(tracker)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
