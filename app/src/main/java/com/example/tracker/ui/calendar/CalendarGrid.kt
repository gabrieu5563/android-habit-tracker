package com.example.tracker.ui.calendar

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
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
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val negativeGradient = listOf(
    "#D94B4B", // event today
    "#E78B38",
    "#E5C94A",
    "#67A66D",
    "#286442"  // event more than the final threshold ago
)
private val negativeBinary = listOf("#D94B4B", "#67A66D")

@Composable
fun CalendarGrid(
    tracker: Tracker,
    responses: List<DailyResponse>,
    range: CalendarRange,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateRange = remember(range) { CalendarCalculator.rangeFor(range) }
    val states = remember(tracker, responses, dateRange) {
        CalendarCalculator.calculate(tracker, responses, dateRange).associateBy { it.date }
    }
    val weeks = remember(dateRange) { CalendarCalculator.weeksForRange(dateRange) }
    val scrollState: ScrollState = rememberScrollState()
    val weekdayLabels = listOf("Mon", "", "Wed", "", "Fri", "", "Sun")

    Row(modifier = modifier, verticalAlignment = Alignment.Top) {
        Column(
            modifier = Modifier.padding(top = 22.dp, end = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            weekdayLabels.forEach { label ->
                Box(modifier = Modifier.size(width = 25.dp, height = 13.dp), contentAlignment = Alignment.CenterStart) {
                    Text(label, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            weeks.forEach { week ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val monthStart = week.firstOrNull { it.dayOfMonth == 1 }
                    Box(modifier = Modifier.size(width = 13.dp, height = 18.dp), contentAlignment = Alignment.BottomStart) {
                        if (monthStart != null) {
                            Text(
                                monthStart.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                    week.forEach { date ->
                        val isInRange = !date.isBefore(dateRange.start) && !date.isAfter(dateRange.endInclusive)
                        val isAfterCreation = !date.isBefore(tracker.createdOn)
                        val state = states[date]
                        val cellColor = if (!isInRange || !isAfterCreation) {
                            Color.Transparent
                        } else {
                            colorForState(tracker, state)
                        }
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(cellColor)
                                .then(
                                    if (isInRange && isAfterCreation) Modifier.clickable { onDayClick(date) }
                                    else Modifier
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun colorForState(tracker: Tracker, state: CalendarDayState?): Color {
    if (state?.isAnswered != true || state.bucketIndex == null) {
        return MaterialTheme.colorScheme.surfaceVariant
    }

    val palette = if (tracker.mode == CalendarMode.BINARY) negativeBinary else negativeGradient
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
    return Color(AndroidColor.parseColor(palette[paletteIndex]))
}
