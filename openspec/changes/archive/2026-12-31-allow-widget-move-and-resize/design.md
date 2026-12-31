# Design: Free-Form Home Widget Positioning & Dual-Axis Resizing

## 1. Layout Hierarchy (`fragment_home.xml` & `layout-land/fragment_home.xml`)
- Move `homeWidgetContainer` out of `homeAppsLayout` and place it directly inside `mainLayout` (`FrameLayout`), after `homeAppsLayout` so it sits on its own layer and can be placed above, below, beside, or anywhere on the home screen without being constrained by `homeAppsLayout`'s vertical `LinearLayout`.
- Add a small `"Done"` pill (`widgetMoveDone`, `visibility="gone"`) in `mainLayout` (bottom-center) shown only while widget drag-move mode is active.

## 2. Persistence (`Prefs` & `Constants`)
- `Constants`:
  - `WIDGET_MIN_WIDTH_DP = 120`
  - `WIDGET_WIDTH_STEP_DP = 20`
- `Prefs`:
  - `WIDGET_X` (`Int`, default `-1` — unset, falls back to horizontal margin `24dp` portrait / `74dp` landscape)
  - `WIDGET_Y` (`Int`, default `-1` — unset, falls back to `112dp` top margin)
  - `WIDGET_WIDTH_DP` (`Int`, default `0` — `0` means full available width `screenWidthDp - 2 * horizontalMarginDp`; positive values clamped to `[120, screenWidthDp]`)
- `clearStoredWidget` resets `widgetId = -1`, `widgetX = -1`, `widgetY = -1`, and `widgetWidthDp = 0`.

## 3. Dual-Axis Resize & Move Controls (`WidgetHelper` + `HomeFragment`)
- `clampWidgetWidthDp(widthDp, maxWidthDp)` clamps positive widths to `[120, maxWidthDp]`.
- `clampWidgetPosition(x, y, widgetWidth, widgetHeight, parentWidth, parentHeight)` clamps `(x, y)` to `[0, max(0, parentWidth - widgetWidth)]` and `[0, max(0, parentHeight - widgetHeight)]`.
- Long-pressing `homeWidgetContainer` (or **Widgets** in Settings) opens `dialog_widget_options.xml`:
  - **Width** `-` / `+` stepper (`20dp` steps; displays `"Auto"` when `0`, or `"<N> dp"`).
  - **Height** `-` / `+` stepper (`80..400dp` in `20dp` steps).
  - **Move** button (when launched from `HomeFragment`, closes dialog and enters drag-move mode; when launched from `SettingsFragment`, pops back to home or shows move-on-home behavior).
  - **Remove** neutral button.
- **Drag-Move Mode (`HomeFragment`)**:
  - `isMovingWidget = true` highlights `homeWidgetContainer` with `@drawable/rounded_rect_shade_color` (or subtle border) and shows `widgetMoveDone`.
  - A touch overlay / `OnTouchListener` on `homeWidgetContainer` intercepts `ACTION_DOWN` / `ACTION_MOVE` / `ACTION_UP` to update `leftMargin` and `topMargin` smoothly, clamped via `clampWidgetPosition`, and saves `prefs.widgetX` and `prefs.widgetY` on `ACTION_UP`.
  - Tapping `widgetMoveDone` exits move mode (`isMovingWidget = false`), clears the highlight, hides `widgetMoveDone`, and restores normal widget interaction.
