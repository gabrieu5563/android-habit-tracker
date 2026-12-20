package com.example.tracker.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tracker.model.Response
import com.example.tracker.model.TrackerSettings
import com.example.tracker.model.TrackerWithResponses
import com.example.tracker.ui.components.TrackerCard
import java.time.LocalDate

@Composable
fun HomeScreen(
    trackers: List<TrackerWithResponses>,
    onCreateTracker: (TrackerSettings) -> Unit,
    onUpdateTracker: (Long, TrackerSettings) -> Unit,
    onDeleteTracker: (Long) -> Unit,
    onNotificationsEnabled: () -> Unit,
    onRecordResponse: (Long, LocalDate, Response) -> Unit,
    onClearResponse: (Long, LocalDate) -> Unit,
    onReorderTrackers: (List<Long>) -> Unit
) {
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var editingTrackerId by rememberSaveable { mutableStateOf<Long?>(null) }
    val editingTracker = trackers.firstOrNull { it.tracker.id == editingTrackerId }?.tracker

    Scaffold(
        floatingActionButton = {
            Button(
                onClick = {
                    editingTrackerId = null
                    showEditor = true
                },
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("+", fontSize = 28.sp, lineHeight = 28.sp)
            }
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
                Text("No trackers yet. Tap + to create your first one.")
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
                            onEdit = {
                                editingTrackerId = item.tracker.id
                                showEditor = true
                            },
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

    if (showEditor) {
        TrackerEditorDialog(
            tracker = editingTracker,
            onDismiss = { showEditor = false },
            onSave = { settings ->
                if (editingTrackerId == null) {
                    onCreateTracker(settings)
                } else {
                    onUpdateTracker(editingTrackerId!!, settings)
                }
                showEditor = false
                if (settings.notificationEnabled) onNotificationsEnabled()
            },
            onDelete = { trackerId ->
                onDeleteTracker(trackerId)
                showEditor = false
            }
        )
    }
}
