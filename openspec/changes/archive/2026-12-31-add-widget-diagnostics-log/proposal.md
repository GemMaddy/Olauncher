# Proposal: Add Widget Diagnostic Logging

## Why
When selecting a widget on a physical device, the flow unexpectedly triggers a launcher chooser and returns to the home screen without placing the widget. Adding structured diagnostic logging across the widget picker, binding, configuration, and hosting lifecycle will pinpoint the exact failing step without guesswork.

## What Changes
- Add `WidgetLogger` in `WidgetHelper.kt` that writes timestamped events to `android.util.Log.d("OlauncherWidget", ...)` and retains a bounded ring buffer (last 50 entries) in `Prefs.widgetDebugLog` so logs can be inspected via `adb logcat -s OlauncherWidget` or copied from Settings.
- Instrument `SettingsFragment`, `MainActivity`, `MainViewModel`, and `HomeFragment` at every widget lifecycle transition (picker open, widget selection, `bindAppWidgetIdIfAllowed`, `ACTION_APPWIDGET_BIND`, `startAppWidgetConfigureActivityForResult`, `onActivityResult`, `backToHomeScreen`, `commitWidget`, `cancelPendingWidget`, and `populateHomeWidget`).
- Add unit tests for `WidgetLogger` ring-buffer formatting and truncation.
