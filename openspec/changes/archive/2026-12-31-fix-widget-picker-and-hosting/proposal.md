# Proposal: Fix Widget Selection, Placement, and Picker Layout

## Why
When selecting a widget via `ACTION_APPWIDGET_PICK`, `MainActivity` immediately pops `SettingsFragment` in `onUserLeaveHint()`/`onStop()`, discarding `pendingWidgetId` and preventing the `ActivityResultLauncher` callback from committing the selected widget to `Prefs`. Additionally, Android's legacy `ACTION_APPWIDGET_PICK` UI renders with scrambled/overlapping rows on modern Android devices, and launching non-exported widget configuration activities via raw `Intent` can fail.

## What Changes
- Suppress `MainActivity.backToHomeScreen()` while widget binding or configuration is in progress (`MainViewModel.isPickingWidget`), and store `pendingWidgetId` in `MainViewModel`.
- Replace the scrambled system `ACTION_APPWIDGET_PICK` UI with a clean, non-overlapping in-app widget picker dialog/list (`WidgetPickerDialog` / `RecyclerView`) backed by `AppWidgetManager.getInstalledProvidersForProfile(...)`.
- Bind the selected widget using `AppWidgetManager.bindAppWidgetIdIfAllowed(...)` with `ACTION_APPWIDGET_BIND` fallback when permission is not yet granted, and launch any required `configure` activity via `AppWidgetHost.startAppWidgetConfigureActivityForResult(...)` handled in `MainActivity.onActivityResult`.
- Navigate back to `HomeFragment` automatically (or refresh it) once a widget is committed so the widget appears on the home screen immediately.
