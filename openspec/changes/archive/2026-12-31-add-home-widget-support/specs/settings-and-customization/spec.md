# Settings and Customization Spec Delta

## ADDED Requirements

### Requirement: Home Screen Widgets Menu
The **Home Screen** section in `SettingsFragment` SHALL include a **Widgets** row (`widgetLayout` / `widgetValue`) displaying the active widget's label or `None` when no widget is configured.

#### Scenario: Selecting a widget via the system picker
- **WHEN** the user taps **Widgets** in `SettingsFragment`
- **THEN** Olauncher SHALL allocate an `appWidgetId` and launch `AppWidgetManager.ACTION_APPWIDGET_PICK`; upon `RESULT_OK` (and completion of any provider `configure` activity), Olauncher SHALL delete any previously stored `widgetId`, persist the new `widgetId` in `Prefs`, and display the widget on the home screen

#### Scenario: Canceling widget selection or configuration
- **WHEN** the user cancels the system widget picker or the widget's configuration activity
- **THEN** Olauncher SHALL delete the newly allocated temporary `appWidgetId` and preserve any previously configured `prefs.widgetId`

#### Scenario: Managing an active widget from Settings
- **WHEN** the user long-presses **Widgets** in `SettingsFragment` while `prefs.widgetId != -1`
- **THEN** Olauncher SHALL open the widget resize/remove dialog to adjust `widgetHeightDp` or remove the active widget
