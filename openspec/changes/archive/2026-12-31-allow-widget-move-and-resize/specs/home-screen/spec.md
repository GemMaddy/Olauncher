# Home Screen Spec Delta

## MODIFIED Requirements

### Requirement: Single Home Screen Widget Slot
The home screen (`HomeFragment`) SHALL support hosting a single Android `AppWidgetHostView` inside `homeWidgetContainer` as a direct child of `mainLayout` (`FrameLayout`), persisted via `Prefs.widgetId` (default `-1`), `Prefs.widgetX` / `Prefs.widgetY` (default `-1` = default margins), `Prefs.widgetWidthDp` (default `0` = full available width), and `Prefs.widgetHeightDp` (default `180`, clamped to `80..400`), and SHALL immediately display the committed widget when returning from Settings or widget configuration.

#### Scenario: Rendering an active home widget
- **WHEN** `HomeFragment` starts or resumes and `prefs.widgetId != -1` resolves to a valid `AppWidgetProviderInfo`
- **THEN** `HomeFragment` SHALL start `AppWidgetHost` listening, position `homeWidgetContainer` at `(prefs.widgetX, prefs.widgetY)` (or default margins if `-1`) with width `prefs.widgetWidthDp` (or available width if `0`) and height `prefs.widgetHeightDp.dpToPx()`, pass a mutable `Bundle()` to `updateAppWidgetSize(...)`, make `homeWidgetContainer` visible, and forward normal tap/scroll interactions to the widget

#### Scenario: Cleaning up an uninstalled or invalid widget
- **WHEN** `prefs.widgetId != -1` but `AppWidgetManager.getAppWidgetInfo(prefs.widgetId)` returns `null`
- **THEN** `HomeFragment` SHALL call `appWidgetHost.deleteAppWidgetId(prefs.widgetId)`, reset `prefs.widgetId` to `-1`, reset position/width preferences, and hide `homeWidgetContainer`

#### Scenario: Resizing or removing a placed widget via long-press
- **WHEN** the user long-presses `homeWidgetContainer` while a widget is placed
- **THEN** Olauncher SHALL display a dialog allowing the user to resize `widgetWidthDp` (`120..maxWidthDp` in `20` dp steps), resize `widgetHeightDp` (`80..400` dp in `20` dp steps), enter drag-to-move mode, or remove the widget (deleting the `appWidgetId` and resetting `prefs.widgetId = -1`)

#### Scenario: Moving a placed widget on the home screen
- **WHEN** the user activates drag-to-move mode from the widget options dialog
- **THEN** `HomeFragment` SHALL highlight `homeWidgetContainer`, display `widgetMoveDone`, allow dragging the widget anywhere within `mainLayout` bounds (clamped to screen edges), persist `prefs.widgetX` and `prefs.widgetY`, and exit move mode when `widgetMoveDone` is tapped
