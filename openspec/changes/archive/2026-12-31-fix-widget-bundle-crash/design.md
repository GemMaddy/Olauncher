# Design: Mutable Widget Size Options Bundle

- In `HomeFragment.populateHomeWidget()`, pass `Bundle()` (mutable) instead of `Bundle.EMPTY` to `hostView.updateAppWidgetSize(Bundle(), widthDp, heightDp, widthDp, heightDp)`.
- In `Prefs.widgetId` setter, use `prefs.edit(commit = true) { putInt(WIDGET_ID, value) }` so widget ID updates are immediately durable.
