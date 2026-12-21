package com.example.tracker.logic

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ResponseDateCalculatorTest {
    private val today = LocalDate.of(2026, 12, 21)
    private val yesterday = today.minusDays(1)

    @Test
    fun manualEntryForTodayMovesToYesterdayWhenEnabled() {
        assertEquals(
            yesterday,
            ResponseDateCalculator.forManualEntry(
                selectedDate = today,
                today = today,
                respondOnFollowingDay = true
            )
        )
    }

    @Test
    fun manualHistoricalEntryKeepsTheSelectedDateWhenEnabled() {
        val selectedDate = today.minusDays(5)
        assertEquals(
            selectedDate,
            ResponseDateCalculator.forManualEntry(
                selectedDate = selectedDate,
                today = today,
                respondOnFollowingDay = true
            )
        )
    }

    @Test
    fun manualEntryKeepsTodayWhenSettingIsDisabled() {
        assertEquals(
            today,
            ResponseDateCalculator.forManualEntry(
                selectedDate = today,
                today = today,
                respondOnFollowingDay = false
            )
        )
    }

    @Test
    fun dailyReminderTargetsYesterdayOnlyWhenEnabled() {
        assertEquals(yesterday, ResponseDateCalculator.forDailyReminder(today, true))
        assertEquals(today, ResponseDateCalculator.forDailyReminder(today, false))
    }
}
