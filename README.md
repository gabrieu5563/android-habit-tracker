# Android Habit Tracker

A modern, offline-first Android app for building and maintaining daily habits. Create custom trackers, log your daily progress, visualize consistency on a calendar, track streaks, and stay on schedule with daily reminder notifications.

## Features

* **Custom Trackers**: Create, edit, and manage habits with ease.
* **Daily Tracking & Streaks**: Automatically calculates streak counts and "days since" metrics.
* **Calendar Visualization**: View historical habit completion at a glance on an interactive calendar grid.
* **Local Persistence**: All trackers and daily logs are stored offline on your device using Room.
* **Smart Daily Notifications**: Scheduled daily reminders with interactive actions to log responses directly from the notification shade, plus automatic rescheduling after device reboots.

## Tech Stack

* **Language**: Kotlin
* **UI**: Jetpack Compose & Material 3
* **Architecture**: MVVM
* **Database**: Room
* **Scheduling**: Android `AlarmManager` & `BroadcastReceiver`
* **Build System**: Gradle (Kotlin DSL)

## Project Structure

```
app/src/main/java/com/example/tracker/
├── MainActivity.kt
├── data/            # Room database, entities, DAO, and repository
├── logic/           # Streak and calendar calculation logic
├── model/           # Domain models
├── notifications/   # Alarm scheduling and notification receivers
└── ui/              # Compose screens, components, ViewModel, and theme
```
