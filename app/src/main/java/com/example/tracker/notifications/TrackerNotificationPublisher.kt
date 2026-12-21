package com.example.tracker.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.tracker.MainActivity
import com.example.tracker.data.TrackerEntity
import com.example.tracker.model.Response
import java.time.LocalDate
import com.example.tracker.R

object TrackerNotificationPublisher {
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                TrackerNotificationScheduler.CHANNEL_ID,
                "Daily tracker reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily reminders to record tracker progress."
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun show(context: Context, tracker: TrackerEntity, date: LocalDate) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        createChannel(context)
        val contentIntent = PendingIntent.getActivity(
            context,
            tracker.id.hashCode(),
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(context, TrackerNotificationScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.icon_mono)
            .setContentTitle(tracker.name)
            .setContentText(
                if (date == LocalDate.now().minusDays(1)) {
                    "Record yesterday's response"
                } else {
                    "Record today's response"
                }
            )
            .setCategory(Notification.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .addAction(
                action(
                    context,
                    tracker,
                    date,
                    Response.POSITIVE,
                    tracker.positiveText,
                    requestCode = tracker.id.hashCode() * 2
                )
            )
            .addAction(
                action(
                    context,
                    tracker,
                    date,
                    Response.NEGATIVE,
                    tracker.negativeText,
                    requestCode = tracker.id.hashCode() * 2 + 1
                )
            )
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(TrackerNotificationScheduler.notificationId(tracker.id), notification)
    }

    private fun action(
        context: Context,
        tracker: TrackerEntity,
        date: LocalDate,
        response: Response,
        label: String,
        requestCode: Int
    ): Notification.Action {
        val intent = Intent(context, TrackerNotificationActionReceiver::class.java).apply {
            action = "com.example.tracker.RESPOND_${response.name}_${tracker.id}_${date.toEpochDay()}"
            putExtra(TrackerNotificationScheduler.EXTRA_TRACKER_ID, tracker.id)
            putExtra(TrackerNotificationScheduler.EXTRA_RESPONSE_DATE, date.toEpochDay())
            putExtra(TrackerNotificationScheduler.EXTRA_RESPONSE, response.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Action.Builder(
            Icon.createWithResource(context, android.R.drawable.ic_menu_add),
            label,
            pendingIntent
        ).build()
    }
}
