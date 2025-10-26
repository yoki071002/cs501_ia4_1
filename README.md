# LifeTracker – A Lifecycle-Aware Activity Logger

LifeTracker is an Android app built with Jetpack Compose and a ViewModel that visually displays the Android activity lifecycle events.

In more detail fulfills the following features:
- Use ViewModel to store a log of lifecycle events (e.g., onCreate, onStart, etc.).
- Capture and record these events using LifecycleObserver or lifecycle callbacks.
- Show real-time updates in the UI using a LazyColumn.
- Persist logs in memory during configuration changes.
- Include a timestamp and status color code for each event.
- Show a snackbar notification on a lifecycle transition (configurable via settings).
