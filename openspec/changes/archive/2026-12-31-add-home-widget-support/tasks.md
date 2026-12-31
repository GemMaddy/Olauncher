# Tasks: Add Home Screen Widget Support

## 1. Tests First (RED)
- [x] 1.1 Add unit tests (`WidgetHelperTest.kt`) covering widget ID defaults (`-1`), height clamping (`80..400` dp, default `180`), `20dp` step resizing, and cleanup/reset state transitions.
- [x] 1.2 Run `./gradlew testDebugUnitTest` and verify new tests fail before implementation.

## 2. Persistence & Widget Helper
- [x] 2.1 Add `WIDGET_HOST_ID = 1024`, `WIDGET_DEFAULT_HEIGHT_DP = 180`, `WIDGET_MIN_HEIGHT_DP = 80`, `WIDGET_MAX_HEIGHT_DP = 400`, and `WIDGET_HEIGHT_STEP_DP = 20` to `Constants.kt`.
- [x] 2.2 Add `widgetId: Int` (default `-1`) and `widgetHeightDp: Int` (default `180`) to `Prefs.kt`.
- [x] 2.3 Create `WidgetHelper.kt` for clamping widget height, stepping height, and managing `AppWidgetHost` / `AppWidgetManager` lookup and cleanup.

## 3. Layouts & Strings
- [x] 3.1 Add widget strings (`widgets`, `none`, `resize_widget`, `remove_widget`, `widget_height`, `unable_to_add_widget`) to `res/values/strings.xml`.
- [x] 3.2 Add `homeWidgetContainer` to `res/layout/fragment_home.xml` and `res/layout-land/fragment_home.xml`.
- [x] 3.3 Add the **Widgets** row (`widgetLayout`, `widgetValue`) to the Home Screen section of `res/layout/fragment_settings.xml` and `res/layout-land/fragment_settings.xml`.
- [x] 3.4 Add `res/layout/dialog_widget_options.xml` for resizing height (`-` / `+`) and removing the placed widget.

## 4. Settings & Home Screen Integration (GREEN)
- [x] 4.1 Implement `ACTION_APPWIDGET_PICK` + `configure` activity flow, `widgetValue` label display, and long-press resize/remove dialog in `SettingsFragment.kt`.
- [x] 4.2 Implement `AppWidgetHost` lifecycle (`startListening` / `stopListening`), `AppWidgetHostView` inflation/sizing, invalid widget cleanup, and long-press resize/remove dialog in `HomeFragment.kt`.

## 5. Verification & Spec Sync
- [x] 5.1 Run `./gradlew testDebugUnitTest` and `./gradlew assembleDebug` to confirm all unit tests pass and APK compiles cleanly.
- [x] 5.2 Sync delta specs to `openspec/specs/home-screen/spec.md` and `openspec/specs/settings-and-customization/spec.md`, archive `add-home-widget-support`, and run `openspec validate --specs --strict --no-interactive`.
