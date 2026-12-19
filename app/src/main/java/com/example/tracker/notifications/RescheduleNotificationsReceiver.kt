package com.example.tracker.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** AlarmManager alarms are cleared by reboot, and local-time alarms need updating after time-zone changes. */
class RescheduleNotificationsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                TrackerNotificationScheduler(appContext).scheduleAll()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
