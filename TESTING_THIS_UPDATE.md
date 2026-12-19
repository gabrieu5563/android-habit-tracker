# Testing the tracker settings and reminder update

## Binary calendar

1. Create a tracker with **Negative** as the tracked response and **Binary** mode.
2. Leave the Binary threshold at `0` for this quick test.
3. Record the positive response on today. With no negative event recorded yet, this should use the green/no-recent-negative bucket.
4. Change today's response to the negative response. It should now use the red/recent-negative bucket.
5. Record the positive response on tomorrow (or use another later date). With threshold `0`, it should be green again because at least one day has elapsed since the negative event.
6. Open **Options**, change the tracked response to Positive, and repeat. The palette direction should reverse.

An unanswered date remains grey. The day count advances on answered dates; unanswered dates do not become colored.

## Editing and deleting

1. Open **Options** on a tracker card.
2. Change its name, response labels, mode, polarity, or thresholds; save.
3. Check that its existing response history remains in the calendar.
4. Open **Options** again and choose **Delete tracker**.
5. Confirm deletion. The tracker and all daily responses belonging to it are deleted from Room. The database is then compacted to reclaim free pages where SQLite permits it.

## Daily notification

1. Create a tracker, leaving **Daily notification** enabled.
2. Set the reminder time to a few minutes in the future and save.
3. Allow Android's notification permission when prompted.
4. For the most precise delivery, use **Allow precise reminders** and grant **Alarms & reminders** access in Android Settings.
5. When the notification appears, expand it if necessary. It should show the tracker name and the two configured response actions.
6. Tap one action. The chosen response should be saved without opening the app; open the app and check today's calendar square.
7. Repeat with a tracker that already has any response saved for today before its reminder time. Its reminder should be suppressed.

Android may defer alarms when exact-alarm access is not granted. Notification display also depends on Android's notification permission and the notification channel not being disabled.
