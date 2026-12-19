package com.example.tracker.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tracker.model.Response
import com.example.tracker.model.TrackerWithResponses
import com.example.tracker.ui.components.TrackerCard
import java.time.LocalDate

@Composable
fun HomeScreen(
    trackers: List<TrackerWithResponses>,
    onCreateTracker: (String) -> Unit,
    onRecordResponse: (Long, LocalDate, Response) -> Unit,
    onClearResponse: (Long, LocalDate) -> Unit,
    onReorderTrackers: (List<Long>) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }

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
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("New tracker") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tracker name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreateTracker(name)
                        showCreateDialog = false
                    },
                    enabled = name.isNotBlank()
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}
