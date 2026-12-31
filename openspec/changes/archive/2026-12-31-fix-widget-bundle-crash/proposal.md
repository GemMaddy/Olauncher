# Proposal: Fix Immutable Bundle Crash When Sizing Home Widget

## Why
Live `logcat` revealed that `HomeFragment.populateHomeWidget()` passes `Bundle.EMPTY` to `AppWidgetHostView.updateAppWidgetSize(...)`, which mutates the bundle and throws `UnsupportedOperationException: ArrayMap is immutable`, crashing `MainActivity`, triggering the system launcher chooser (`ResolverActivity`), and losing the committed `widgetId`.

## What Changes
- Replace `Bundle.EMPTY` with a fresh mutable `Bundle()` when calling `AppWidgetHostView.updateAppWidgetSize(...)` in `HomeFragment.kt`.
- Persist `Prefs.widgetId` with `commit = true` so widget assignment is flushed synchronously.
