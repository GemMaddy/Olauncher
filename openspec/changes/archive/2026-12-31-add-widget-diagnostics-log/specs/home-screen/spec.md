# Home Screen Spec Delta

## ADDED Requirements

### Requirement: Widget Lifecycle Diagnostic Logging
Olauncher SHALL record structured diagnostic log entries (`OlauncherWidget`) for every widget picker, bind, configure, activity-lifecycle, and home-hosting step into both Android `Log.d` and a bounded `Prefs.widgetDebugLog` ring buffer (max 50 lines).

#### Scenario: Logging widget selection and lifecycle events
- **WHEN** the user opens the widget picker, selects a widget, triggers bind/configure, or returns to `HomeFragment`
- **THEN** `WidgetLogger` SHALL append a timestamped line describing the step, IDs, and result codes to `Prefs.widgetDebugLog` (retaining the latest 50 lines) and emit it to `Log.d("OlauncherWidget", ...)`

#### Scenario: Copying the widget diagnostic log
- **WHEN** the user long-presses **Widgets** in `SettingsFragment` while no widget is active (`prefs.widgetId == -1`)
- **THEN** Olauncher SHALL copy `prefs.widgetDebugLog` to the system clipboard and display a confirmation toast
