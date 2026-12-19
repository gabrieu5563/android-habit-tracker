package com.example.tracker.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tracker.data.TrackerRepository
import com.example.tracker.model.CalendarMode
import com.example.tracker.model.Response
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class TrackerViewModel(private val repository: TrackerRepository) : ViewModel() {
    val trackers = repository.observeTrackersWithResponses().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun createTracker(
        name: String,
        positiveText: String,
        negativeText: String,
        mode: CalendarMode
    ) {
        viewModelScope.launch {
            repository.createTracker(name, positiveText, negativeText, mode)
        }
    }

    fun recordResponse(trackerId: Long, date: LocalDate, response: Response) {
        viewModelScope.launch { repository.recordResponse(trackerId, date, response) }
    }

    fun clearResponse(trackerId: Long, date: LocalDate) {
        viewModelScope.launch { repository.clearResponse(trackerId, date) }
    }

    fun reorderTrackers(orderedIds: List<Long>) {
        viewModelScope.launch { repository.reorderTrackers(orderedIds) }
    }

    class Factory(private val repository: TrackerRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TrackerViewModel::class.java)) {
                return TrackerViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
