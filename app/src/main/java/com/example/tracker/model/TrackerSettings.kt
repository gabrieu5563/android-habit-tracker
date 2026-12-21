package com.example.tracker.model

/** Editable settings for a tracker. Its database ID, creation date and card order are managed separately. */
data class TrackerSettings(
    val name: String,
    val positiveText: String,
    val negativeText: String,
    val mode: CalendarMode,
    val polarity: TrackerPolarity,
    val notificationEnabled: Boolean,
    val notificationHour: Int,
    val notificationMinute: Int,
    val threshold1Days: Int,
    val threshold2Days: Int,
    val threshold3Days: Int,
    val binaryThresholdDays: Int,
    val daysSinceText: String = Tracker.DEFAULT_DAYS_SINCE_TEXT,
    val respondOnFollowingDay: Boolean = false
)

fun Tracker.toSettings(): TrackerSettings = TrackerSettings(
    name = name,
    positiveText = positiveText,
    negativeText = negativeText,
    mode = mode,
    polarity = polarity,
    notificationEnabled = notificationEnabled,
    notificationHour = notificationHour,
    notificationMinute = notificationMinute,
    threshold1Days = threshold1Days,
    threshold2Days = threshold2Days,
    threshold3Days = threshold3Days,
    binaryThresholdDays = binaryThresholdDays,
    daysSinceText = daysSinceText.ifBlank { Tracker.DEFAULT_DAYS_SINCE_TEXT },
    respondOnFollowingDay = respondOnFollowingDay
)
