package com.example.tracker.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tracker.logic.CalendarCalculator
import com.example.tracker.logic.CalendarDayState
import com.example.tracker.model.CalendarMode
import com.example.tracker.model.CalendarRange
import com.example.tracker.model.DailyResponse
import com.example.tracker.model.Tracker
import com.example.tracker.model.TrackerPolarity
import com.example.tracker.ui.theme.TrackerColors
import java.time.format.TextStyle
import java.util.Locale
import java.time.LocalDate

@Composable
fun CalendarGrid(
    tracker: Tracker,
    responses: List<DailyResponse>,
    range: CalendarRange,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val dateRange = remember(range, today) { CalendarCalculator.rangeFor(range, today) }
    val states = remember(tracker, responses, dateRange) {
        CalendarCalculator.calculate(tracker, responses, dateRange).associateBy { it.date }
    }
    val weeks = remember(dateRange) { CalendarCalculator.weeksForRange(dateRange) }
    val weekdayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    Box(modifier = modifier.fillMaxWidth()) {
        // Give the weekday labels a fixed narrow column. The week row and
        // each week column use weights so all weeks always fit this card.
        val labelWidth = 24.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier
                    .width(labelWidth),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Spacer(Modifier.height(18.dp))
                weekdayLabels.forEachIndexed { index, label ->
                    // Show every other weekday to give the labels more breathing room.
                    Box(
                        modifier = Modifier.height(12.dp).fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (index % 2 == 0) {
                            Text(
                                text = label,
                                fontSize = 7.sp,
                                lineHeight = 9.sp,
                                maxLines = 1,
                                softWrap = false,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                weeks.forEach { week ->
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        val monthStart = week.firstOrNull { it.dayOfMonth == 1 }
                        Box(
                            modifier = Modifier.height(18.dp).fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            if (monthStart != null) {
                                Text(
                                    text = monthStart.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                                    fontSize = 7.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        week.forEach { date ->
                            val isInRange = !date.isBefore(dateRange.start) && !date.isAfter(dateRange.endInclusive)
                            val state = states[date]
                            val cellColor = if (isInRange) colorForState(tracker, state) else Color.Transparent
                            Box(
                                modifier = Modifier
                                    .height(12.dp)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(cellColor)
                                    .then(
                                        if (isInRange) Modifier.clickable { onDayClick(date) } else Modifier
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun colorForState(tracker: Tracker, state: CalendarDayState?): Color {
    if (state?.isAnswered != true || state.bucketIndex == null) {
        return TrackerColors.calendarEmpty
    }

    val palette = if (tracker.mode == CalendarMode.BINARY) {
        TrackerColors.calendarBinary
    } else {
        TrackerColors.calendarGradient
    }
    val normalIndex = if (tracker.mode == CalendarMode.BINARY) {
        state.bucketIndex.coerceIn(0, 1)
    } else {
        state.bucketIndex.coerceIn(0, 4)
    }
    val paletteIndex = if (tracker.polarity == TrackerPolarity.POSITIVE) {
        palette.lastIndex - normalIndex
    } else {
        normalIndex
    }
    return palette[paletteIndex]
}
