# Tasks: Add Widget Diagnostic Logging

## 1. Tests First (RED)
- [x] 1.1 Add unit tests in `WidgetHelperTest.kt` for `appendWidgetLogLine` (appending, newline formatting, and 50-line cap).
- [x] 1.2 Run `testDebugUnitTest` and verify new tests fail before implementation.

## 2. Implementation (GREEN)
- [x] 2.1 Add `widgetDebugLog` preference in `Prefs.kt`.
- [x] 2.2 Implement `appendWidgetLogLine` and `WidgetLogger` in `WidgetHelper.kt`.
- [x] 2.3 Instrument `SettingsFragment.kt`, `MainActivity.kt`, `MainViewModel.kt`, and `HomeFragment.kt`, and allow copying the log via long-press on **Widgets** when no widget is active.

## 3. Verification & Spec Sync
- [x] 3.1 Run `testDebugUnitTest assembleDebug`, sync spec, archive change, and validate OpenSpec.
