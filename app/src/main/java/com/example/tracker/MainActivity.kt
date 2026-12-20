package com.example.tracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.tracker.data.TrackerDatabase
import com.example.tracker.data.TrackerRepository
import com.example.tracker.notifications.TrackerNotificationPublisher
import com.example.tracker.notifications.TrackerNotificationScheduler
import com.example.tracker.ui.home.HomeScreen
import com.example.tracker.ui.home.TrackerViewModel
import com.example.tracker.ui.theme.TrackerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var notificationScheduler: TrackerNotificationScheduler

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.scheduleAllNotifications()
    }

    private val viewModel: TrackerViewModel by viewModels {
        val database = TrackerDatabase.getInstance(applicationContext)
        TrackerViewModel.Factory(
            TrackerRepository(database),
            notificationScheduler
        )
    }

    override fun onResume() {
        super.onResume()
        if (::notificationScheduler.isInitialized) {
            lifecycleScope.launch { notificationScheduler.scheduleAll() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        notificationScheduler = TrackerNotificationScheduler(applicationContext)
        TrackerNotificationPublisher.createChannel(this)
        lifecycleScope.launch { notificationScheduler.scheduleAll() }

        setContent {
            TrackerTheme {
                val trackers by viewModel.trackers.collectAsState()
                HomeScreen(
                    trackers = trackers.orEmpty(),
                    isLoading = trackers == null,
                    onCreateTracker = viewModel::createTracker,
                    onUpdateTracker = viewModel::updateTracker,
                    onDeleteTracker = viewModel::deleteTracker,
                    onNotificationsEnabled = ::requestNotificationPermissionIfNeeded,
                    onRecordResponse = viewModel::recordResponse,
                    onClearResponse = viewModel::clearResponse,
                    onReorderTrackers = viewModel::reorderTrackers
                )
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
