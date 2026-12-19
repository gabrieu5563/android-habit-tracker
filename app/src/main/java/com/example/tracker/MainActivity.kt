package com.example.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.tracker.data.TrackerDatabase
import com.example.tracker.data.TrackerRepository
import com.example.tracker.ui.home.HomeScreen
import com.example.tracker.ui.home.TrackerViewModel
import com.example.tracker.ui.theme.TrackerTheme

class MainActivity : ComponentActivity() {
    private val viewModel: TrackerViewModel by viewModels {
        val database = TrackerDatabase.getInstance(applicationContext)
        TrackerViewModel.Factory(TrackerRepository(database.trackerDao()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TrackerTheme {
                val trackers by viewModel.trackers.collectAsState()
                HomeScreen(
                    trackers = trackers,
                    onCreateTracker = viewModel::createTracker,
                    onRecordResponse = viewModel::recordResponse,
                    onClearResponse = viewModel::clearResponse,
                    onReorderTrackers = viewModel::reorderTrackers
                )
            }
        }
    }
}
