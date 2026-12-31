# Tasks: Allow Moving and Resizing Home Widget

## 1. Tests First (RED)
- [x] 1.1 Add unit tests in `WidgetHelperTest.kt` for `clampWidgetWidthDp`, `stepWidgetWidthDp`, and `clampWidgetPosition`.
- [x] 1.2 Run `testDebugUnitTest` and verify new tests fail before implementation.

## 2. Persistence & Helper Logic (GREEN)
- [x] 2.1 Add `WIDGET_MIN_WIDTH_DP` and `WIDGET_WIDTH_STEP_DP` to `Constants.kt`.
- [x] 2.2 Add `widgetX`, `widgetY`, and `widgetWidthDp` to `Prefs.kt`.
- [x] 2.3 Add `clampWidgetWidthDp`, `stepWidgetWidthDp`, `clampWidgetPosition`, and update `clearStoredWidget` and `showWidgetOptionsDialog` in `WidgetHelper.kt`.

## 3. Layouts & HomeFragment Drag/Resize
- [x] 3.1 Move `homeWidgetContainer` to `mainLayout` and add `widgetMoveDone` in `res/layout/fragment_home.xml` and `res/layout-land/fragment_home.xml`.
- [x] 3.2 Update `res/layout/dialog_widget_options.xml` and `res/values/strings.xml` with Width stepper and Move button.
- [x] 3.3 Implement free positioning, dual-axis sizing, and drag-to-move mode in `HomeFragment.kt`.

## 4. Verification & Spec Sync
- [x] 4.1 Run `testDebugUnitTest assembleDebug`.
- [x] 4.2 Sync delta spec, archive `allow-widget-move-and-resize`, and run `openspec validate --specs --strict --no-interactive`.
