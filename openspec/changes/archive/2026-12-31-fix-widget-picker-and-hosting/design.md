# Design: In-App Widget Picker & Reliable Hosting Flow

## 1. Preventing Premature Back-Stack Pop (`MainViewModel` & `MainActivity`)
- Add `isPickingWidget: Boolean = false` and `pendingWidgetId: Int = -1` to `MainViewModel`.
- In `MainActivity.backToHomeScreen()`:
  - Return early if `viewModel.isPrivateSpaceToggling || viewModel.isPickingWidget`.
- In `MainActivity.onActivityResult(requestCode, resultCode, data)`:
  - Handle `Constants.REQUEST_CODE_BIND_WIDGET` and `Constants.REQUEST_CODE_CONFIGURE_WIDGET`:
    - Reset `viewModel.isPickingWidget = false`.
    - On `RESULT_OK`:
      - For `REQUEST_CODE_BIND_WIDGET`: check `info.configure`; if non-null, launch `startAppWidgetConfigureActivityForResult`, else commit `pendingWidgetId` via `viewModel.commitWidget(id)`.
      - For `REQUEST_CODE_CONFIGURE_WIDGET`: commit `pendingWidgetId` via `viewModel.commitWidget(id)`.
    - On `RESULT_CANCELED`: delete `pendingWidgetId` via `appWidgetHost.deleteAppWidgetId(id)` and reset `pendingWidgetId = -1`.

## 2. Clean In-App Widget Picker (`WidgetPickerAdapter` + `OlDialog`)
- Query installed widget providers across active user profiles using `AppWidgetManager.getInstalledProvidersForProfile(profile)` (fallback to `installedProviders` if needed).
- Group/sort providers alphabetically by app name and widget label.
- Display each widget in a clean, non-overlapping `RecyclerView` row (`item_widget_picker.xml`) with:
  - App icon + App name + Widget label + grid/size info (`minWidth` x `minHeight` dp) so rows never overlap or scramble.
- When a user taps a widget:
  1. Allocate `newId = appWidgetHost.allocateAppWidgetId()`.
  2. Call `appWidgetManager.bindAppWidgetIdIfAllowed(newId, provider.profile, provider.provider, null)`.
  3. If `false`, set `viewModel.isPickingWidget = true`, `viewModel.pendingWidgetId = newId`, and launch `AppWidgetManager.ACTION_APPWIDGET_BIND` via `startActivityForResult(..., REQUEST_CODE_BIND_WIDGET)`.
  4. If `true`:
     - If `provider.configure != null`: set `viewModel.isPickingWidget = true`, `viewModel.pendingWidgetId = newId`, and call `appWidgetHost.startAppWidgetConfigureActivityForResult(activity, newId, 0, REQUEST_CODE_CONFIGURE_WIDGET, null)`.
     - Else: call `viewModel.commitWidget(newId)` immediately.

## 3. Committing & Showing on Home Screen
- `MainViewModel.commitWidget(newWidgetId)`:
  - Deletes previous `prefs.widgetId` (if valid and different) via `appWidgetHost.deleteAppWidgetId`.
  - Saves `prefs.widgetId = newWidgetId`, clears `pendingWidgetId = -1`, posts `refreshHome(false)` and `widgetUpdated` event.
- `SettingsFragment` observes `widgetUpdated` to refresh `widgetValue` and optionally pop back to `mainFragment` (or `HomeFragment` refreshes in `onResume` / `refreshHome` observer) so the widget is immediately visible on the home page.
