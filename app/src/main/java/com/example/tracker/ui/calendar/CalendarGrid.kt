package com.example.tracker.ui.calendar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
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
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val WEEKDAY_LABELS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
private const val MONTH_HEADER_HEIGHT_DP = 18f
private const val CELL_HEIGHT_DP = 12f
private const val CELL_GAP_DP = 1f
private const val CALENDAR_HEIGHT_DP = MONTH_HEADER_HEIGHT_DP + (CELL_HEIGHT_DP + CELL_GAP_DP) * 7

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
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant
    val monthTextSize = with(androidx.compose.ui.platform.LocalDensity.current) { 7.sp.toPx() }

    Box(modifier = modifier.fillMaxWidth()) {
        val labelWidth = 24.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.width(labelWidth),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Spacer(Modifier.height(MONTH_HEADER_HEIGHT_DP.dp))
                WEEKDAY_LABELS.forEachIndexed { index, label ->
                    Box(
                        modifier = Modifier.height(CELL_HEIGHT_DP.dp).fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (index % 2 == 0) {
                            Text(
                                text = label,
                                fontSize = 7.sp,
                                lineHeight = 9.sp,
                                maxLines = 1,
                                softWrap = false,
                                color = textColor
                            )
                        }
                    }
                }
            }

            CalendarCanvas(
                modifier = Modifier
                    .weight(1f)
                    .height(CALENDAR_HEIGHT_DP.dp),
                weeks = weeks,
                dateRange = dateRange,
                states = states,
                tracker = tracker,
                textColor = textColor,
                monthTextSize = monthTextSize,
                onDayClick = onDayClick
            )
        }
    }
}

@Composable
private fun CalendarCanvas(
    modifier: Modifier,
    weeks: List<List<LocalDate>>,
    dateRange: ClosedRange<LocalDate>,
    states: Map<LocalDate, CalendarDayState>,
    tracker: Tracker,
    textColor: Color,
    monthTextSize: Float,
    onDayClick: (LocalDate) -> Unit
) {
    val currentOnDayClick by rememberUpdatedState(onDayClick)
    val monthPaint = remember { Paint() }
    val monthNames = remember(weeks) {
        weeks.map { week ->
            week.firstOrNull { it.dayOfMonth == 1 }
                ?.month
                ?.getDisplayName(TextStyle.SHORT, Locale.getDefault())
        }
    }

    Canvas(
        modifier = modifier.pointerInput(weeks, dateRange) {
            detectTapGestures { offset ->
                if (size.width <= 0 || weeks.isEmpty()) return@detectTapGestures

                val weekWidth = size.width / weeks.size
                val weekIndex = (offset.x / weekWidth).toInt().coerceIn(0, weeks.lastIndex)
                val row = ((offset.y - MONTH_HEADER_HEIGHT_DP.dp.toPx()) /
                    (CELL_HEIGHT_DP.dp.toPx() + CELL_GAP_DP.dp.toPx())).toInt()

                if (row in 0..6) {
                    val date = weeks[weekIndex][row]
                    if (!date.isBefore(dateRange.start) && !date.isAfter(dateRange.endInclusive)) {
                        currentOnDayClick(date)
                    }
                }
            }
        }
    ) {
        drawCalendarCells(weeks, dateRange, states, tracker)
        drawMonthLabels(weeks, monthNames, textColor, monthTextSize, monthPaint)
    }
}

private fun DrawScope.drawCalendarCells(
    weeks: List<List<LocalDate>>,
    dateRange: ClosedRange<LocalDate>,
    states: Map<LocalDate, CalendarDayState>,
    tracker: Tracker
) {
    val monthHeaderHeight = 18.dp.toPx()
    val cellHeight = 12.dp.toPx()
    val cellGap = 1.dp.toPx()
    val weekWidth = size.width / weeks.size

    weeks.forEachIndexed { weekIndex, week ->
        week.forEachIndexed { row, date ->
            if (date.isBefore(dateRange.start) || date.isAfter(dateRange.endInclusive)) return@forEachIndexed
            drawRoundRect(
                color = colorForState(tracker, states[date]),
                topLeft = Offset(weekIndex * weekWidth, monthHeaderHeight + row * (cellHeight + cellGap)),
                size = Size(weekWidth - cellGap, cellHeight),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
        }
    }
}

private fun DrawScope.drawMonthLabels(
    weeks: List<List<LocalDate>>,
    monthNames: List<String?>,
    textColor: Color,
    textSize: Float,
    paint: Paint
) {
    val weekWidth = size.width / weeks.size
    val frameworkPaint = paint.asFrameworkPaint().apply {
        color = textColor.toArgb()
        this.textSize = textSize
        textAlign = android.graphics.Paint.Align.CENTER
    }

    drawIntoCanvas { canvas ->
        monthNames.forEachIndexed { weekIndex, month ->
            if (month != null) {
                canvas.nativeCanvas.drawText(
                    month,
                    weekIndex * weekWidth + weekWidth / 2f,
                    14.dp.toPx(),
                    frameworkPaint
                )
            }
        }
    }
}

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
