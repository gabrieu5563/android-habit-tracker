package com.example.tracker.logic

import java.time.LocalDate

/** Resolves the calendar date associated with a response entered through a given path. */
object ResponseDateCalculator {
    /** A manual calendar edit always belongs to the date the user selected. */
    fun forCalendarEntry(selectedDate: LocalDate): LocalDate = selectedDate

    /** Date a daily reminder should ask the user to record. */
    fun forDailyReminder(
        today: LocalDate,
        respondOnFollowingDay: Boolean
    ): LocalDate = if (respondOnFollowingDay) today.minusDays(1) else today
}
