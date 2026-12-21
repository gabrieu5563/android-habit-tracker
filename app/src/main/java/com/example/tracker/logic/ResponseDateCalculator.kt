package com.example.tracker.logic

import java.time.LocalDate

/** Resolves the calendar date associated with a response entered at a given time. */
object ResponseDateCalculator {
    /**
     * For normal in-app entry, shift only a response to today's calendar cell.
     * Historical corrections always stay on the explicitly selected date.
     */
    fun forManualEntry(
        selectedDate: LocalDate,
        today: LocalDate,
        respondOnFollowingDay: Boolean
    ): LocalDate = if (respondOnFollowingDay && selectedDate == today) {
        today.minusDays(1)
    } else {
        selectedDate
    }

    /** Date a daily reminder should ask the user to record. */
    fun forDailyReminder(
        today: LocalDate,
        respondOnFollowingDay: Boolean
    ): LocalDate = if (respondOnFollowingDay) today.minusDays(1) else today
}
