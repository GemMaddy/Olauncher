# Tasks: Fix Immutable Bundle Crash When Sizing Home Widget

## 1. Implementation & Verification
- [x] 1.1 Replace `Bundle.EMPTY` with `Bundle()` in `HomeFragment.kt` (`updateAppWidgetSize`).
- [x] 1.2 Use `commit = true` for `Prefs.widgetId` in `Prefs.kt`.
- [x] 1.3 Run `testDebugUnitTest assembleDebug`, sync spec, archive change, and validate OpenSpec.
