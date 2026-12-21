package com.example.tracker.ui.home

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.tracker.model.CalendarMode
import com.example.tracker.model.Tracker
import com.example.tracker.model.TrackerPolarity
import com.example.tracker.model.TrackerSettings
import com.example.tracker.model.toSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackerEditorDialog(
    tracker: Tracker?,
    onDismiss: () -> Unit,
    onSave: (TrackerSettings) -> Unit,
    onDelete: (Long) -> Unit
) {
    val context = LocalContext.current
    val initial = tracker?.toSettings()
    var name by remember(tracker?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var positiveText by remember(tracker?.id) { mutableStateOf(initial?.positiveText ?: "Yes") }
    var negativeText by remember(tracker?.id) { mutableStateOf(initial?.negativeText ?: "No") }
    var daysSinceText by remember(tracker?.id) { mutableStateOf(initial?.daysSinceText.orEmpty()) }
    var mode by remember(tracker?.id) { mutableStateOf(initial?.mode ?: CalendarMode.GRADIENT) }
    var polarity by remember(tracker?.id) { mutableStateOf(initial?.polarity ?: TrackerPolarity.NEGATIVE) }
    var notificationEnabled by remember(tracker?.id) { mutableStateOf(initial?.notificationEnabled ?: true) }
    var respondOnFollowingDay by remember(tracker?.id) {
        mutableStateOf(initial?.respondOnFollowingDay ?: false)
    }
    var notificationHour by remember(tracker?.id) { mutableStateOf(initial?.notificationHour ?: 20) }
    var notificationMinute by remember(tracker?.id) { mutableStateOf(initial?.notificationMinute ?: 0) }
    var threshold1 by remember(tracker?.id) { mutableStateOf((initial?.threshold1Days ?: 1).toString()) }
    var threshold2 by remember(tracker?.id) { mutableStateOf((initial?.threshold2Days ?: 7).toString()) }
    var threshold3 by remember(tracker?.id) { mutableStateOf((initial?.threshold3Days ?: 30).toString()) }
    var confirmDelete by remember(tracker?.id) { mutableStateOf(false) }

    val t1 = threshold1.toIntOrNull()
    val t2 = threshold2.toIntOrNull()
    val t3 = threshold3.toIntOrNull()
    val numericValuesValid = t1 != null && t2 != null && t3 != null &&
        t1 >= 0 && t2 >= t1 && t3 >= t2
    val canSave = name.isNotBlank() && positiveText.isNotBlank() &&
        negativeText.isNotBlank() && daysSinceText.isNotBlank() && numericValuesValid

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (tracker == null) "New tracker" else "Tracker options") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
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
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = negativeText,
                    onValueChange = { negativeText = it },
                    label = { Text("Negative response") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = daysSinceText,
                    onValueChange = { daysSinceText = it },
                    label = { Text("Text after ‘days since’") },
                    supportingText = {
                        Text("For example, ‘last cigarette’ displays as ‘4 days since last cigarette’.")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Calendar color mode", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = mode == CalendarMode.GRADIENT,
                            onClick = { mode = CalendarMode.GRADIENT },
                            label = { Text("Gradient") }
                        )
                        FilterChip(
                            selected = mode == CalendarMode.BINARY,
                            onClick = { mode = CalendarMode.BINARY },
                            label = { Text("Binary") }
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Count since last response", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Choose whether the calendar and the days-since counter reset on the positive or negative response.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = polarity == TrackerPolarity.POSITIVE,
                            onClick = { polarity = TrackerPolarity.POSITIVE },
                            label = { Text(positiveText.ifBlank { "Positive" }) }
                        )
                        FilterChip(
                            selected = polarity == TrackerPolarity.NEGATIVE,
                            onClick = { polarity = TrackerPolarity.NEGATIVE },
                            label = { Text(negativeText.ifBlank { "Negative" }) }
                        )
                    }
                }

                if (mode == CalendarMode.GRADIENT) {
                    Text("Gradient thresholds (days)", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = threshold1,
                        onValueChange = { threshold1 = it.filter(Char::isDigit).take(4) },
                        label = { Text("First threshold") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = threshold2,
                        onValueChange = { threshold2 = it.filter(Char::isDigit).take(4) },
                        label = { Text("Second threshold") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = threshold3,
                        onValueChange = { threshold3 = it.filter(Char::isDigit).take(4) },
                        label = { Text("Third threshold") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = !numericValuesValid,
                        supportingText = {
                            if (!numericValuesValid) Text("Use non-negative values in ascending order.")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Respond on the following day", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "A response entered today will be saved to yesterday. Older dates you edit manually are not shifted.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = respondOnFollowingDay,
                        onCheckedChange = { respondOnFollowingDay = it }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily notification", style = MaterialTheme.typography.titleSmall)
                        Text(
                            if (respondOnFollowingDay) {
                                "Ask once per day, unless yesterday already has an answer."
                            } else {
                                "Ask for a response once per day, unless this tracker already has an answer for today."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = notificationEnabled, onCheckedChange = { notificationEnabled = it })
                }
                if (notificationEnabled) {
                    var showTimePicker by remember(tracker?.id) { mutableStateOf(false) }
                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reminder time: %02d:%02d".format(notificationHour, notificationMinute))
                    }
                    if (showTimePicker) {
                        val timeState = rememberTimePickerState(
                            initialHour = notificationHour,
                            initialMinute = notificationMinute,
                            is24Hour = true
                        )
                        AlertDialog(
                            onDismissRequest = { showTimePicker = false },
                            title = { Text("Choose reminder time") },
                            text = {
                                TimePicker(state = timeState)
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    notificationHour = timeState.hour
                                    notificationMinute = timeState.minute
                                    showTimePicker = false
                                }) { Text("Set time") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
                            }
                        )
                    }
                    ExactAlarmAccessHint(context = context)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        TrackerSettings(
                            name = name,
                            positiveText = positiveText,
                            negativeText = negativeText,
                            mode = mode,
                            polarity = polarity,
                            notificationEnabled = notificationEnabled,
                            notificationHour = notificationHour,
                            notificationMinute = notificationMinute,
                            threshold1Days = t1 ?: 1,
                            threshold2Days = t2 ?: 7,
                            threshold3Days = t3 ?: 30,
                            binaryThresholdDays = 0,
                            daysSinceText = daysSinceText.trim(),
                            respondOnFollowingDay = respondOnFollowingDay
                        )
                    )
                },
                enabled = canSave
            ) { Text(if (tracker == null) "Create" else "Save") }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (tracker != null) {
                    TextButton(onClick = { confirmDelete = true }) {
                        Text("Delete tracker", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )

    if (confirmDelete && tracker != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete ${tracker.name}?") },
            text = {
                Text("This permanently deletes the tracker and all of its saved daily responses. This cannot be undone.")
            },
            confirmButton = {
                TextButton(onClick = { onDelete(tracker.id) }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ExactAlarmAccessHint(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    if (alarmManager.canScheduleExactAlarms()) return

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            "Android can delay reminders slightly unless precise alarm access is enabled.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(
            onClick = {
                val intent = Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            }
        ) { Text("Allow precise reminders") }
    }
}
