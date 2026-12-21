package com.example.tracker.logic

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ResponseDateCalculatorTest {
    private val today = LocalDate.of(2026, 12, 21)
    private val yesterday = today.minusDays(1)

    @Test
    fun calendarEntryAlwaysKeepsTheSelectedDate() {
        assertEquals(today, ResponseDateCalculator.forCalendarEntry(today))
        assertEquals(yesterday, ResponseDateCalculator.forCalendarEntry(yesterday))
        assertEquals(today.minusDays(5), ResponseDateCalculator.forCalendarEntry(today.minusDays(5)))
    }

    @Test
    fun dailyReminderTargetsYesterdayOnlyWhenEnabled() {
        assertEquals(yesterday, ResponseDateCalculator.forDailyReminder(today, true))
        assertEquals(today, ResponseDateCalculator.forDailyReminder(today, false))
    }
}
