# Proposal: Allow Moving and Resizing Home Widget

## Why
Currently `homeWidgetContainer` lives inside `homeAppsLayout` (a vertical `LinearLayout`), which locks the widget directly above the home app list and only allows adjusting height. Users need to be able to resize both width and height and freely move the widget to any position on the home screen.

## What Changes
- Move `homeWidgetContainer` out of `homeAppsLayout` to be a direct child of `mainLayout` (`FrameLayout`) in both `fragment_home.xml` and `layout-land/fragment_home.xml` so it can be positioned at arbitrary `(x, y)` coordinates on the home screen.
- Persist `widgetX` (`Int`, default `-1`), `widgetY` (`Int`, default `-1`), and `widgetWidthDp` (`Int`, default `0` = full available width) alongside `widgetHeightDp` (`Int`, default `180`, range `80..400`) in `Prefs`.
- Extend `dialog_widget_options.xml` and `showWidgetOptionsDialog` to support **Width** (`120..maxWidthDp` in `20dp` steps), **Height** (`80..400dp` in `20dp` steps), **Move** (interactive drag-to-reposition mode on the home screen), and **Remove**.
- Add drag-to-move mode in `HomeFragment` with visual border highlight and a `"Done"` control (or tap outside to finish) that clamps widget coordinates within `mainLayout` bounds and persists `widgetX` / `widgetY`.
