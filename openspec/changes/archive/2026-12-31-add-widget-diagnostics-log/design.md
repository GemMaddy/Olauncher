# Design: Widget Diagnostic Logging

## Ring Buffer & Logcat
- `WidgetLogger.log(context, prefs, message)`:
  - Emits `Log.d("OlauncherWidget", message)` (wrapped in `runCatching` so JVM unit tests don't throw on `android.util.Log`).
  - Formats `[HH:mm:ss.SSS] <message>` and appends to `prefs.widgetDebugLog` (kept to at most 50 lines via `appendWidgetLogLine(existing, line, maxLines = 50)`).
- Long-pressing the **Widgets** label (left side `TextView` in `widgetLayout`) or adding a "Copy Log" neutral button when no widget is active? Even cleaner: long-pressing `widgetLayout` when no widget is active (`widgetId == -1`) copies `prefs.widgetDebugLog` to the clipboard and shows a toast (`"Widget log copied"`), while `adb logcat -s OlauncherWidget` also streams every event in real time.
