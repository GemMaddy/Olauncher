# Design: Home Screen Widget Support

## Architecture Overview
Olauncher will host a single `AppWidgetHostView` using Android's standard `AppWidgetHost` and `AppWidgetManager` APIs.

### 1. Persistence (`Prefs`)
Add two preferences to `app.olauncher.data.Prefs`:
- `WIDGET_ID` (`Int`, default `-1`): The allocated `appWidgetId` currently placed on the home screen. `-1` indicates no widget is placed.
- `WIDGET_HEIGHT_DP` (`Int`, default `180`): Height of the widget container in `dp`, clamped to `[80, 400]`.

### 2. Widget Host & Lifecycle (`HomeWidgetHost` / `HomeFragment`)
- Use a fixed host ID (`Constants.WIDGET_HOST_ID = 1024`) with `AppWidgetHost`.
- In `HomeFragment.onStart()`, call `appWidgetHost.startListening()`.
- In `HomeFragment.onStop()`, call `appWidgetHost.stopListening()` to avoid leaking binder callbacks when the home screen is not visible.
- When `HomeFragment` resumes or `refreshHome` fires:
  - If `prefs.widgetId != -1`, query `AppWidgetManager.getInstance(context).getAppWidgetInfo(prefs.widgetId)`.
  - If `info == null` (e.g., widget provider uninstalled), clean up by calling `appWidgetHost.deleteAppWidgetId(prefs.widgetId)` and resetting `prefs.widgetId = -1`, hiding `homeWidgetContainer`.
  - Otherwise, create/attach `AppWidgetHostView` inside `homeWidgetContainer`, set `layoutParams.height = prefs.widgetHeightDp.dpToPx()`, and call `updateAppWidgetSize(...)` with the container's width/height in dp.

### 3. Widget Selection Flow (`SettingsFragment`)
- Add a **Widgets** row (`widgetLayout` / `widgetValue`) to the **Home Screen** card in `res/layout/fragment_settings.xml` and `res/layout-land/fragment_settings.xml`, placed after `screenTimeLayout`.
- Display value (`widgetValue`):
  - When `prefs.widgetId == -1` or `getAppWidgetInfo` is `null`: display `@string/off` (or `@string/none`).
  - When a widget is active: display `info.loadLabel(packageManager)`.
- **Click (`widgetValue` / `widgetLayout`)**:
  1. Allocate a temporary `appWidgetId = appWidgetHost.allocateAppWidgetId()`.
  2. Launch `Intent(AppWidgetManager.ACTION_APPWIDGET_PICK)` with `EXTRA_APPWIDGET_ID = appWidgetId` using `ActivityResultContracts.StartActivityForResult`.
  3. On `RESULT_CANCELED`: call `appWidgetHost.deleteAppWidgetId(tempId)`.
  4. On `RESULT_OK`: read `appWidgetId` from result data (falling back to `tempId`), retrieve `AppWidgetProviderInfo`:
     - If `info.configure != null`: launch the configuration activity via `ACTION_APPWIDGET_CONFIGURE` (or `appWidgetHost.startAppWidgetConfigureActivityForResult`) before committing `prefs.widgetId`.
     - Otherwise: if an old `prefs.widgetId != -1` existed and differs from the new ID, delete the old ID via `appWidgetHost.deleteAppWidgetId(oldId)`, save `prefs.widgetId = newId`, and update `widgetValue`.
- **Long-Press (`widgetValue` / `widgetLayout` in Settings, or `homeWidgetContainer` on Home)**:
  - If `prefs.widgetId != -1`, open a widget options dialog (`OlDialog`) allowing:
    - **Resize**: `-` / `+` stepper adjusting `prefs.widgetHeightDp` in `20dp` steps within `[80, 400]`.
    - **Remove**: calls `appWidgetHost.deleteAppWidgetId(prefs.widgetId)`, resets `prefs.widgetId = -1`, hides `homeWidgetContainer`, and updates Settings UI.

### 4. Home Screen Layout (`fragment_home.xml` & `layout-land/fragment_home.xml`)
- Add `FrameLayout` `@+id/homeWidgetContainer` (`visibility="gone"`) inside `homeAppsLayout` (or positioned directly above `homeAppsLayout` below `dateTimeLayout`) so it coexists cleanly with `0..8` home app slots and respects horizontal margins (`24dp` portrait, `74dp` landscape).
- Long-press interception on `homeWidgetContainer` (or a dedicated long-press handler that does not block normal widget clicks/scrolls) opens the Resize/Remove dialog.
