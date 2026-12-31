# Home Screen Spec Delta

## MODIFIED Requirements

### Requirement: Single Home Screen Widget Slot
The home screen (`HomeFragment`) SHALL support hosting a single Android `AppWidgetHostView` inside `homeWidgetContainer`, persisted via `Prefs.widgetId` (default `-1`) and `Prefs.widgetHeightDp` (default `180`, clamped to `80..400`), and SHALL immediately display the committed widget when returning from Settings or widget configuration.

#### Scenario: Rendering an active home widget
- **WHEN** `HomeFragment` starts or resumes and `prefs.widgetId != -1` resolves to a valid `AppWidgetProviderInfo`
- **THEN** `HomeFragment` SHALL start `AppWidgetHost` listening, inflate the `AppWidgetHostView` into `homeWidgetContainer` with height `prefs.widgetHeightDp.dpToPx()`, pass a mutable `Bundle()` to `updateAppWidgetSize(...)`, make `homeWidgetContainer` visible, and forward normal tap/scroll interactions to the widget

#### Scenario: Cleaning up an uninstalled or invalid widget
- **WHEN** `prefs.widgetId != -1` but `AppWidgetManager.getAppWidgetInfo(prefs.widgetId)` returns `null`
- **THEN** `HomeFragment` SHALL call `appWidgetHost.deleteAppWidgetId(prefs.widgetId)`, reset `prefs.widgetId` to `-1`, and hide `homeWidgetContainer`

#### Scenario: Resizing or removing a placed widget via long-press
- **WHEN** the user long-presses `homeWidgetContainer` while a widget is placed
- **THEN** Olauncher SHALL display a dialog allowing the user to resize `widgetHeightDp` (`80..400` dp in `20` dp steps) or remove the widget (deleting the `appWidgetId` and setting `prefs.widgetId = -1`)
