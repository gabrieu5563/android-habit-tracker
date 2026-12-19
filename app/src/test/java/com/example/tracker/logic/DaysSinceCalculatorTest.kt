package com.example.tracker.logic

import com.example.tracker.model.CalendarMode
import com.example.tracker.model.DailyResponse
import com.example.tracker.model.Response
import com.example.tracker.model.Tracker
import com.example.tracker.model.TrackerPolarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class DaysSinceCalculatorTest {
    private val today = LocalDate.of(2026, 12, 19)
    private val tracker = Tracker(
        id = 42L,
        name = "Test tracker",
        positiveText = "Yes",
        negativeText = "No",
        mode = CalendarMode.GRADIENT,
        polarity = TrackerPolarity.NEGATIVE,
        createdOn = today.minusDays(20),
        displayOrder = 0,
        notificationEnabled = false,
        notificationHour = 20,
        notificationMinute = 0,
        threshold1Days = 1,
        threshold2Days = 7,
        threshold3Days = 30,
        binaryThresholdDays = 0
    )

    @Test
    fun `uses latest response matching selected negative polarity`() {
        val responses = listOf(
            DailyResponse(42L, today.minusDays(8), Response.NEGATIVE),
            DailyResponse(42L, today.minusDays(1), Response.POSITIVE),
            DailyResponse(42L, today.minusDays(3), Response.NEGATIVE)
        )

        assertEquals(3, DaysSinceCalculator.calculate(tracker, responses, today))
    }

    @Test
    fun `switching polarity changes which response resets the counter`() {
        val positiveTracker = tracker.copy(polarity = TrackerPolarity.POSITIVE)
        val responses = listOf(
            DailyResponse(42L, today.minusDays(8), Response.NEGATIVE),
            DailyResponse(42L, today.minusDays(2), Response.POSITIVE)
        )

        assertEquals(2, DaysSinceCalculator.calculate(positiveTracker, responses, today))
    }

    @Test
    fun `same day response displays zero days`() {
        val responses = listOf(DailyResponse(42L, today, Response.NEGATIVE))

        assertEquals(0, DaysSinceCalculator.calculate(tracker, responses, today))
    }

    @Test
    fun `future matching responses are ignored`() {
        val responses = listOf(DailyResponse(42L, today.plusDays(1), Response.NEGATIVE))

        assertNull(DaysSinceCalculator.calculate(tracker, responses, today))
    }

    @Test
    fun `no matching response returns no numeric count`() {
        val responses = listOf(DailyResponse(42L, today.minusDays(1), Response.POSITIVE))

        assertNull(DaysSinceCalculator.calculate(tracker, responses, today))
    }

    @Test
    fun `responses from another tracker are ignored`() {
        val responses = listOf(DailyResponse(7L, today.minusDays(4), Response.NEGATIVE))

        assertNull(DaysSinceCalculator.calculate(tracker, responses, today))
    }
}
