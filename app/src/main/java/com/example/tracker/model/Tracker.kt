package com.example.tracker.model

import java.time.LocalDate

enum class CalendarMode {
    GRADIENT,
    BINARY
}

enum class TrackerPolarity {
    /** A POSITIVE response is the event whose recency is being visualized. */
    POSITIVE,

    /** A NEGATIVE response is the event whose recency is being visualized. */
    NEGATIVE
}

enum class Response {
    POSITIVE,
    NEGATIVE
}

enum class CalendarRange {
    YEAR_TO_DATE,
    MONTH_TO_DATE,
    CURRENT_MONTH,
    CURRENT_YEAR
}

data class Tracker(
    val id: Long,
    val name: String,
    val positiveText: String,
    val negativeText: String,
    val mode: CalendarMode,
    val polarity: TrackerPolarity,
    val createdOn: LocalDate,
    val displayOrder: Int,
    val notificationEnabled: Boolean,
    val notificationHour: Int,
    val notificationMinute: Int,
    val threshold1Days: Int,
    val threshold2Days: Int,
    val threshold3Days: Int,
    val binaryThresholdDays: Int,
    /** User-provided phrase shown after "days since" on the tracker card. */
    val daysSinceText: String = DEFAULT_DAYS_SINCE_TEXT,
    /** When enabled, a response entered for today is stored against yesterday. */
    val respondOnFollowingDay: Boolean = false
) {
    companion object {
        const val DEFAULT_DAYS_SINCE_TEXT = "last tracked response"
    }

    /** The response that resets the days-since counter. */
    val trackedResponse: Response
        get() = when (polarity) {
            TrackerPolarity.POSITIVE -> Response.POSITIVE
            TrackerPolarity.NEGATIVE -> Response.NEGATIVE
        }
}
