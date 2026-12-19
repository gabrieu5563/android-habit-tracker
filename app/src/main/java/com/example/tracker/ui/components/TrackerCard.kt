package com.example.tracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tracker.model.CalendarRange
import com.example.tracker.model.DailyResponse
import com.example.tracker.model.Response
import com.example.tracker.model.Tracker
import com.example.tracker.ui.calendar.CalendarGrid
import java.time.LocalDate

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

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(
                    onClick = { expanded = !expanded },
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Text(if (expanded) "▾  ${tracker.name}" else "▸  ${tracker.name}")
                }
                Row {
                    TextButton(onClick = onEdit, contentPadding = PaddingValues(horizontal = 6.dp)) {
                        Text("Options")
                    }
                    TextButton(
                        onClick = onMoveUp,
                        enabled = canMoveUp,
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) { Text("↑", fontSize = 20.sp) }
                    TextButton(
                        onClick = onMoveDown,
                        enabled = canMoveDown,
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) { Text("↓", fontSize = 20.sp) }
                }
            }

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
                        OutlinedButton(
                            onClick = { rangeIndex = index },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 1.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = when (option) {
                                    CalendarRange.YEAR_TO_DATE -> "YTD"
                                    CalendarRange.MONTH_TO_DATE -> "MTD"
                                    CalendarRange.PREVIOUS_MONTH -> "Prev mo."
                                    CalendarRange.PREVIOUS_YEAR -> "Prev yr."
                                },
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    selectedLocalDate?.let { date ->
        val existing = responses.firstOrNull { it.date == date }
        AlertDialog(
            onDismissRequest = { selectedDate = null },
            title = { Text(date.toString()) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onRecordResponse(date, Response.POSITIVE)
                            selectedDate = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(tracker.positiveText) }
                    Button(
                        onClick = {
                            onRecordResponse(date, Response.NEGATIVE)
                            selectedDate = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(tracker.negativeText) }
                    if (existing != null) {
                        TextButton(
                            onClick = {
                                onClearResponse(date)
                                selectedDate = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Clear this day") }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedDate = null }) { Text("Cancel") }
            }
        )
    }
}
