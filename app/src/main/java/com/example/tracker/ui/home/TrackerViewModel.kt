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
    val trackers = repository.observeTrackersWithResponses().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun createTracker(settings: TrackerSettings) {
        viewModelScope.launch {
            val id = repository.createTracker(settings)
            if (id >= 0L) {
                if (settings.notificationEnabled) {
                    // The repository insert is complete; fetch the persisted entity for scheduling.
                    notificationScheduler.scheduleEnabledTracker(id)
                }
            }
        }
    }

    fun updateTracker(trackerId: Long, settings: TrackerSettings) {
        viewModelScope.launch {
            repository.updateTracker(trackerId, settings)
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
            repository.recordResponse(trackerId, date, response)
            if (date == LocalDate.now()) notificationScheduler.cancelVisibleNotification(trackerId)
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
