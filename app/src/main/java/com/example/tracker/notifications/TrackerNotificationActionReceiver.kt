package com.example.tracker.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.tracker.data.DailyResponseEntity
import com.example.tracker.data.TrackerDatabase
import com.example.tracker.model.Response
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Saves a notification-button response without opening the app. */
class TrackerNotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val trackerId = intent.getLongExtra(TrackerNotificationScheduler.EXTRA_TRACKER_ID, -1L)
        val dateEpochDay = intent.getLongExtra(TrackerNotificationScheduler.EXTRA_RESPONSE_DATE, Long.MIN_VALUE)
        val responseName = intent.getStringExtra(TrackerNotificationScheduler.EXTRA_RESPONSE)
        val response = runCatching { Response.valueOf(responseName.orEmpty()) }.getOrNull()
        if (trackerId < 0L || dateEpochDay == Long.MIN_VALUE || response == null) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = TrackerDatabase.getInstance(appContext).trackerDao()
                val trackerStillExists = dao.getTrackerById(trackerId) != null
                // IGNORE is atomic against Room's (trackerId, date) primary key, so a
                // notification action cannot overwrite a manual answer or another action.
                if (trackerStillExists) {
                    dao.insertDailyResponseIfAbsent(
                        DailyResponseEntity(
                            trackerId = trackerId,
                            dateEpochDay = dateEpochDay,
                            response = response.name
                        )
                    )
                }
                TrackerNotificationScheduler(appContext).cancelVisibleNotification(trackerId)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
