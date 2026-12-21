package com.example.tracker.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tracker.data.TrackerRepository
import com.example.tracker.model.Response
import com.example.tracker.model.TrackerSettings
import com.example.tracker.notifications.TrackerNotificationScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class TrackerViewModel(
    private val repository: TrackerRepository,
    private val notificationScheduler: TrackerNotificationScheduler
) : ViewModel() {
    /**
     * Null means the first database emission has not arrived yet.
     * An empty list after that is a real empty state.
     */
    val trackers = repository.observeTrackersWithResponses().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    fun createTracker(settings: TrackerSettings) {
        viewModelScope.launch {
            val id = repository.createTracker(settings)
            if (id >= 0L && settings.notificationEnabled) {
                notificationScheduler.scheduleEnabledTracker(id)
            }
        }
    }

    fun updateTracker(trackerId: Long, settings: TrackerSettings) {
        viewModelScope.launch {
            repository.updateTracker(trackerId, settings)
            // Remove any reminder created with the previous response-date setting.
            notificationScheduler.cancelVisibleNotification(trackerId)
            if (settings.notificationEnabled) {
                notificationScheduler.scheduleEnabledTracker(trackerId)
            } else {
                notificationScheduler.cancel(trackerId)
            }
        }
    }

    fun deleteTracker(trackerId: Long) {
        viewModelScope.launch {
            notificationScheduler.cancel(trackerId)
            repository.deleteTracker(trackerId)
        }
    }

    fun recordResponse(trackerId: Long, date: LocalDate, response: Response) {
        viewModelScope.launch {
            val today = LocalDate.now()
            val reminderResponseDate = repository.currentReminderResponseDate(trackerId, today)
            repository.recordResponse(trackerId, date, response)
            if (date == reminderResponseDate) {
                notificationScheduler.cancelVisibleNotification(trackerId)
            }
        }
    }

    fun clearResponse(trackerId: Long, date: LocalDate) {
        viewModelScope.launch { repository.clearResponse(trackerId, date) }
    }

    fun reorderTrackers(orderedIds: List<Long>) {
        viewModelScope.launch { repository.reorderTrackers(orderedIds) }
    }

    fun scheduleAllNotifications() {
        viewModelScope.launch { notificationScheduler.scheduleAll() }
    }

    class Factory(
        private val repository: TrackerRepository,
        private val notificationScheduler: TrackerNotificationScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TrackerViewModel::class.java)) {
                return TrackerViewModel(repository, notificationScheduler) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
