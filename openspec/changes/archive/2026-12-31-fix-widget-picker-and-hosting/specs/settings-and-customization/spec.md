# Settings and Customization Spec Delta

## REMOVED Requirements

### Requirement: Home Screen Widgets Menu
**Reason**: Replaced the legacy system `ACTION_APPWIDGET_PICK` flow (which rendered with overlapping rows and caused `MainActivity` to pop `SettingsFragment`) with a non-overlapping in-app widget picker.
**Migration**: Users tap **Widgets** in the Home Screen section of Settings to open the in-app widget picker.

## ADDED Requirements

### Requirement: In-App Home Screen Widgets Menu
The **Home Screen** section in `SettingsFragment` SHALL include a **Widgets** row (`widgetLayout` / `widgetValue`) displaying the active widget's label or `None` when no widget is configured, and tapping it SHALL open a clean, non-overlapping in-app widget picker.

#### Scenario: Selecting a widget from the in-app widget picker
- **WHEN** the user taps **Widgets** in `SettingsFragment`
- **THEN** Olauncher SHALL display a scrollable, non-overlapping list of installed widgets (showing app icon, app name, widget label, and minimum dimensions); upon selecting one, Olauncher SHALL allocate an `appWidgetId`, bind it (`bindAppWidgetIdIfAllowed` or `ACTION_APPWIDGET_BIND` while suppressing `MainActivity.backToHomeScreen()`), run any `configure` activity via `AppWidgetHost.startAppWidgetConfigureActivityForResult`, persist `prefs.widgetId`, and navigate back to the home screen to display the widget

#### Scenario: Canceling widget selection, binding, or configuration
- **WHEN** the user cancels the widget picker, bind permission dialog, or widget configuration activity
- **THEN** Olauncher SHALL delete any newly allocated `pendingWidgetId`, reset `isPickingWidget = false`, and preserve any previously configured `prefs.widgetId`

#### Scenario: Managing an active widget from Settings
- **WHEN** the user long-presses **Widgets** in `SettingsFragment` while `prefs.widgetId != -1`
- **THEN** Olauncher SHALL open the widget resize/remove dialog to adjust `widgetHeightDp` or remove the active widget
