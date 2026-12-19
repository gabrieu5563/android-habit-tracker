package com.example.tracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tracker.model.CalendarRange
import com.example.tracker.model.DailyResponse
import com.example.tracker.model.Response
import com.example.tracker.model.Tracker
import com.example.tracker.logic.DaysSinceCalculator
import com.example.tracker.ui.calendar.CalendarGrid
import com.example.tracker.ui.theme.TrackerColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TrackerCard(
    tracker: Tracker,
    responses: List<DailyResponse>,
    onRecordResponse: (LocalDate, Response) -> Unit,
    onClearResponse: (LocalDate) -> Unit,
    onEdit: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable(tracker.id) { mutableStateOf(true) }
    var rangeIndex by rememberSaveable(tracker.id) { mutableStateOf(CalendarRange.YEAR_TO_DATE.ordinal) }
    var selectedDate by rememberSaveable { mutableStateOf<String?>(null) }
    val range = CalendarRange.entries[rangeIndex]
    val selectedLocalDate = selectedDate?.let(LocalDate::parse)
    val displayDateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault()) }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CardControlButton(
                    label = if (expanded) "▾  ${tracker.name}" else "▸  ${tracker.name}",
                    onClick = { expanded = !expanded },
                    modifier = Modifier.weight(1f),
                    alignStart = true
                )
                CardControlButton("↑", onMoveUp, enabled = canMoveUp, fontSize = 18)
                CardControlButton("↓", onMoveDown, enabled = canMoveDown, fontSize = 18)
                CardControlButton("⋮", onEdit, fontSize = 23)
            }

            val daysSince = DaysSinceCalculator.calculate(
                tracker = tracker,
                responses = responses,
                today = LocalDate.now()
            )
            val counterText = tracker.daysSinceText
                .trim()
                .ifBlank { Tracker.DEFAULT_DAYS_SINCE_TEXT }
            val counterLabel = daysSince?.let { count ->
                val unit = if (count == 1) "day" else "days"
                "$count $unit since $counterText"
            } ?: "No matching response recorded yet"
            Text(
                text = counterLabel,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )

            if (expanded) {
                CalendarGrid(
                    tracker = tracker,
                    responses = responses,
                    range = range,
                    onDayClick = { selectedDate = it.toString() }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CalendarRange.entries.forEachIndexed { index, option ->
                        CardControlButton(
                            label = when (option) {
                                CalendarRange.YEAR_TO_DATE -> "YTD"
                                CalendarRange.MONTH_TO_DATE -> "MTD"
                                CalendarRange.PREVIOUS_MONTH -> "Prev mo."
                                CalendarRange.PREVIOUS_YEAR -> "Prev yr."
                            },
                            onClick = { rangeIndex = index },
                            modifier = Modifier.weight(1f),
                            fontSize = 10,
                            compact = true
                        )
                    }
                }
            }
        }
    }

    selectedLocalDate?.let { date ->
        val existing = responses.firstOrNull { it.date == date }
        AlertDialog(
            onDismissRequest = { selectedDate = null },
            title = { Text(date.format(displayDateFormatter)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onRecordResponse(date, Response.POSITIVE)
                            selectedDate = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TrackerColors.cardButtonBackground,
                            contentColor = TrackerColors.cardButtonContent
                        )
                    ) { Text(tracker.positiveText) }
                    Button(
                        onClick = {
                            onRecordResponse(date, Response.NEGATIVE)
                            selectedDate = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TrackerColors.cardButtonBackground,
                            contentColor = TrackerColors.cardButtonContent
                        )
                    ) { Text(tracker.negativeText) }
                    if (existing != null) {
                        Button(
                            onClick = {
                                onClearResponse(date)
                                selectedDate = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TrackerColors.cardButtonBackground,
                                contentColor = TrackerColors.cardButtonContent
                            )
                        ) { Text("Clear this day") }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedDate = null },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TrackerColors.cardButtonBackground,
                        contentColor = TrackerColors.cardButtonContent
                    )
                ) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CardControlButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fontSize: Int = 13,
    compact: Boolean = false,
    alignStart: Boolean = false
) {
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.38f)
            .background(TrackerColors.cardButtonBackground, RoundedCornerShape(9.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(
                horizontal = if (compact) 3.dp else 9.dp,
                vertical = if (compact) 7.dp else 6.dp
            ),
        contentAlignment = if (alignStart) Alignment.CenterStart else Alignment.Center
    ) {
        Text(
            text = label,
            color = TrackerColors.cardButtonContent,
            fontSize = fontSize.sp,
            fontWeight = if (label == "⋮") FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}
