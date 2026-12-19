package com.example.tracker.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tracker.model.CalendarMode
import com.example.tracker.model.Response
import com.example.tracker.model.TrackerWithResponses
import com.example.tracker.ui.components.TrackerCard
import java.time.LocalDate

@Composable
fun HomeScreen(
    trackers: List<TrackerWithResponses>,
    onCreateTracker: (String, String, String, CalendarMode) -> Unit,
    onRecordResponse: (Long, LocalDate, Response) -> Unit,
    onClearResponse: (Long, LocalDate) -> Unit,
    onReorderTrackers: (List<Long>) -> Unit
) {
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            Button(onClick = { showCreateDialog = true }) { Text("Add tracker") }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text("Tracker", modifier = Modifier.padding(bottom = 12.dp))
            if (trackers.isEmpty()) {
                Text("No trackers yet. Use Add tracker to create your first one.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(trackers, key = { it.tracker.id }) { item ->
                        val index = trackers.indexOfFirst { it.tracker.id == item.tracker.id }
                        TrackerCard(
                            tracker = item.tracker,
                            responses = item.responses,
                            onRecordResponse = { date, response ->
                                onRecordResponse(item.tracker.id, date, response)
                            },
                            onClearResponse = { date -> onClearResponse(item.tracker.id, date) },
                            onMoveUp = {
                                if (index > 0) {
                                    onReorderTrackers(trackers.map { it.tracker.id }.toMutableList().apply {
                                        add(index - 1, removeAt(index))
                                    })
                                }
                            },
                            onMoveDown = {
                                if (index < trackers.lastIndex) {
                                    onReorderTrackers(trackers.map { it.tracker.id }.toMutableList().apply {
                                        add(index + 1, removeAt(index))
                                    })
                                }
                            },
                            canMoveUp = index > 0,
                            canMoveDown = index < trackers.lastIndex
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var name by rememberSaveable { mutableStateOf("") }
        var positiveText by rememberSaveable { mutableStateOf("Yes") }
        var negativeText by rememberSaveable { mutableStateOf("No") }
        var calendarMode by rememberSaveable { mutableStateOf(CalendarMode.GRADIENT) }

        val canCreate = name.isNotBlank() &&
            positiveText.isNotBlank() &&
            negativeText.isNotBlank()

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("New tracker") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Tracker name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = positiveText,
                        onValueChange = { positiveText = it },
                        label = { Text("Positive response") },
                        supportingText = { Text("For example: Yes, Done, or Exercised") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = negativeText,
                        onValueChange = { negativeText = it },
                        label = { Text("Negative response") },
                        supportingText = { Text("For example: No, Skipped, or Didn't exercise") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Calendar color mode",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = calendarMode == CalendarMode.GRADIENT,
                                onClick = { calendarMode = CalendarMode.GRADIENT },
                                label = { Text("Gradient") }
                            )
                            FilterChip(
                                selected = calendarMode == CalendarMode.BINARY,
                                onClick = { calendarMode = CalendarMode.BINARY },
                                label = { Text("Binary") }
                            )
                        }
                        Text(
                            text = when (calendarMode) {
                                CalendarMode.GRADIENT -> "Uses five color levels to show how many days have passed."
                                CalendarMode.BINARY -> "Uses two color levels: within or beyond the configured threshold."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreateTracker(
                            name.trim(),
                            positiveText.trim(),
                            negativeText.trim(),
                            calendarMode
                        )
                        showCreateDialog = false
                    },
                    enabled = canCreate
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}
