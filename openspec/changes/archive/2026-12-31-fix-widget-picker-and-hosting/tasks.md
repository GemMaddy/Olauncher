# Tasks: Fix Widget Selection, Placement, and Picker Layout

## 1. Tests First (RED)
- [x] 1.1 Update `WidgetHelperTest.kt` to test widget provider formatting/sorting helper (`formatWidgetDimensionsDp`, `sortWidgetProviders`) and verify new tests fail before implementation.

## 2. ViewModel & Activity State (GREEN)
- [x] 2.1 Add `REQUEST_CODE_BIND_WIDGET` and `REQUEST_CODE_CONFIGURE_WIDGET` to `Constants.kt`.
- [x] 2.2 Add `isPickingWidget`, `pendingWidgetId`, `widgetUpdated`, and `commitWidget(...)` to `MainViewModel.kt`.
- [x] 2.3 Update `MainActivity.backToHomeScreen()` to skip popping while `viewModel.isPickingWidget` is `true`, and handle `REQUEST_CODE_BIND_WIDGET` / `REQUEST_CODE_CONFIGURE_WIDGET` in `MainActivity.onActivityResult`.

## 3. Clean In-App Widget Picker UI
- [x] 3.1 Create `res/layout/dialog_widget_picker.xml` and `res/layout/item_widget_picker.xml` with clean, non-overlapping spacing.
- [x] 3.2 Add `formatWidgetDimensionsDp`, `loadInstalledWidgets`, and `WidgetPickerAdapter` in `WidgetHelper.kt` / `WidgetPickerAdapter.kt`.
- [x] 3.3 Update `SettingsFragment.kt` to show the in-app widget picker dialog, bind/configure the selected widget, and navigate to home once committed.

## 4. Verification & Spec Sync
- [x] 4.1 Run unit tests and `assembleDebug`.
- [x] 4.2 Sync delta specs, archive `fix-widget-picker-and-hosting`, and run `openspec validate --specs --strict --no-interactive`.
