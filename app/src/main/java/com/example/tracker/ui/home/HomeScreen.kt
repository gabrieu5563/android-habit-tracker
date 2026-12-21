package com.example.tracker.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.unit.sp
import com.example.tracker.model.Response
import com.example.tracker.model.TrackerSettings
import com.example.tracker.model.TrackerWithResponses
import com.example.tracker.ui.components.TrackerCard
import com.example.tracker.ui.theme.TrackerColors
import java.time.LocalDate

@Composable
fun HomeScreen(
    trackers: List<TrackerWithResponses>,
    isLoading: Boolean = false,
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
                shape = RoundedCornerShape(50),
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
            when {
                isLoading -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            count = 2,
                            key = { it },
                            contentType = { "loading" }
                        ) { LoadingTrackerCard() }
                    }
                }

                trackers.isEmpty() -> {
                    Text("No trackers yet. Tap + to create your first one.")
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(
                            items = trackers,
                            key = { _, item -> item.tracker.id },
                            contentType = { _, _ -> "tracker" }
                        ) { index, item ->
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

@Composable
private fun LoadingTrackerCard() {
    val placeholder = TrackerColors.calendarEmpty
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(150.dp)
                    .height(28.dp)
                    .background(placeholder, RoundedCornerShape(9.dp))
            )
            Box(
                modifier = Modifier
                    .width(210.dp)
                    .height(14.dp)
                    .background(placeholder, RoundedCornerShape(7.dp))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                repeat(4) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        repeat(7) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .background(placeholder, RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(4) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                            .background(placeholder, RoundedCornerShape(9.dp))
                    )
                }
            }
        }
    }
}
