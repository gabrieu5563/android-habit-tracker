package com.example.tracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
    modifier: Modifier = Modifier
) {
    var expanded by remember(tracker.id) { mutableStateOf(true) }
    var range by remember(tracker.id) { mutableStateOf(CalendarRange.YEAR_TO_DATE) }
    var rangeMenuOpen by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { expanded = !expanded }) {
                    Text(if (expanded) "▾  ${tracker.name}" else "▸  ${tracker.name}")
                }
                Column {
                    OutlinedButton(onClick = { rangeMenuOpen = true }) { Text(range.label) }
                    DropdownMenu(expanded = rangeMenuOpen, onDismissRequest = { rangeMenuOpen = false }) {
                        CalendarRange.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    range = option
                                    rangeMenuOpen = false
                                }
                            )
                        }
                    }
                }
            }

            if (expanded) {
                CalendarGrid(
                    tracker = tracker,
                    responses = responses,
                    range = range,
                    onDayClick = { selectedDate = it }
                )
                Text(
                    text = "Grey = no response. Tap a day to add or edit its response.",
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }

    selectedDate?.let { date ->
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
