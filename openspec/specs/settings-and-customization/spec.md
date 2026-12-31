# Settings and Customization

## Purpose
Defines user configuration and visual customization in `SettingsFragment` and `MainActivity`, covering themes, daily wallpapers, typography, status bar visibility, device locking, and default launcher management.

## Requirements

### Requirement: Theme Selection and E-Ink Adaptation
Olauncher SHALL support Light (`MODE_NIGHT_NO`), Dark (`MODE_NIGHT_YES`, default), and System Default (`MODE_NIGHT_FOLLOW_SYSTEM`) themes, while adapting automatically for E-Ink displays.

#### Scenario: Hidden System Default theme option
- **WHEN** the user taps `appThemeText`
- **THEN** the popup menu SHALL show only Light and Dark
- **WHEN** the user long-presses `appThemeText`
- **THEN** the popup menu SHALL also reveal the System Default (`themeSystem`) option

#### Scenario: Theme change with daily wallpaper disabled
- **WHEN** the user selects a new theme while `dailyWallpaper` is `false`
- **THEN** Olauncher SHALL prompt whether to switch to a matching plain Black/White wallpaper or keep the current wallpaper before recreating the activity

#### Scenario: E-Ink display detection
- **WHEN** `isEinkDisplay()` returns `true`
- **THEN** `MainActivity` SHALL force `MODE_NIGHT_NO` (Light theme), apply `NoAnimationOverlay`, and disable drawer overscroll

### Requirement: Daily Wallpaper Worker
Olauncher SHALL provide an optional Daily Wallpaper feature powered by `WorkManager` (`WallpaperWorker`) running every 4 hours with network connectivity constraints.

#### Scenario: Enabling and resetting daily wallpaper
- **WHEN** `dailyWallpaper` is enabled
- **THEN** `MainViewModel.setWallpaperWorker()` SHALL enqueue unique periodic work (`WALLPAPER_WORKER_NAME`) that fetches dark or light wallpaper URLs matching the active theme
- **WHEN** the user long-presses `dailyWallpaper` in Settings
- **THEN** Olauncher SHALL disable daily wallpaper, cancel the worker, and apply a plain black (or white on E-Ink) wallpaper

### Requirement: Typography, Status Bar, and Alignment Controls
Olauncher SHALL allow customizing font scale, bold typography, status bar visibility, and drawer label alignment.

#### Scenario: Text size scaling
- **WHEN** the user opens the Text Size dialog
- **THEN** the stepper SHALL allow adjusting `textSizeScale` in `0.1` increments from `0.5` up to `1.5` (or up to `2.0` on tablets, when current scale > `1.5`, or after long-pressing the `+` button) and apply the scale via `attachBaseContext` on dialog dismissal

#### Scenario: Bold font and animations
- **WHEN** `boldFont` is `true`
- **THEN** `MainActivity` SHALL apply `R.style.BoldFontOverlay` to the activity theme

#### Scenario: Syncing app drawer alignment
- **WHEN** the user long-presses `alignment` in Settings
- **THEN** `prefs.appLabelAlignment` SHALL be set to `prefs.homeAlignment` and Olauncher SHALL navigate to the app drawer

### Requirement: Double-Tap Screen Lock Modes
Olauncher SHALL support locking the screen via double-tap using platform-appropriate permissions.

#### Scenario: Accessibility Service on Android 9+ (API 28+)
- **WHEN** the user enables lock mode on API 28+ without `MyAccessibilityService` enabled
- **THEN** Olauncher SHALL present a prominent disclosure dialog (`accessibility_disclosure`) requiring explicit `Accept` before opening Accessibility Settings; `MyAccessibilityService` SHALL perform `GLOBAL_ACTION_LOCK_SCREEN` when triggered

#### Scenario: Device Admin on Android 8.1 and below (API < 28)
- **WHEN** the user toggles lock mode on API < 28
- **THEN** Olauncher SHALL request or remove `DeviceAdmin` (`DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN`)

### Requirement: Default Launcher Management and Periodic Refresh
Olauncher SHALL track whether it is the system default launcher and periodically refresh its activity state.

#### Scenario: Switching default launcher
- **WHEN** the user taps Set/Change Default Launcher
- **THEN** Olauncher SHALL invoke `showLauncherSelector` (API 29+) or `resetLauncherViaFakeActivity` using `FakeHomeActivity` (API < 29)

#### Scenario: Periodic cache cleanup and recreate
- **WHEN** `MainActivity.onStart()` runs without `openDrawerOnResume` and at least 4 hours have elapsed since `launcherRestartTimestamp`
- **THEN** Olauncher SHALL delete `cacheDir` recursively and call `recreate()`

### Requirement: In-App Home Screen Widgets Menu
The **Home Screen** section in `SettingsFragment` SHALL include a **Widgets** row (`widgetLayout` / `widgetValue`) displaying the active widget's label or `None` when no widget is configured, and tapping it SHALL open a clean, non-overlapping in-app widget picker.

#### Scenario: Selecting a widget from the in-app widget picker
- **WHEN** the user taps **Widgets** in `SettingsFragment`
- **THEN** Olauncher SHALL display a scrollable, non-overlapping list of installed widgets (showing app icon, app name, widget label, and minimum dimensions); upon selecting one, Olauncher SHALL allocate an `appWidgetId`, bind it (`bindAppWidgetIdIfAllowed` or `ACTION_APPWIDGET_BIND` while suppressing `MainActivity.backToHomeScreen()`), run any `configure` activity via `AppWidgetHost.startAppWidgetConfigureActivityForResult`, persist `prefs.widgetId`, and navigate back to the home screen to display the widget

#### Scenario: Canceling widget selection, binding, or configuration
- **WHEN** the user cancels the widget picker, bind permission dialog, or widget configuration activity
- **THEN** Olauncher SHALL delete any newly allocated `pendingWidgetId`, reset `isPickingWidget = false`, and preserve any previously configured `prefs.widgetId`

#### Scenario: Managing an active widget from Settings
- **WHEN** the user long-presses **Widgets** in `SettingsFragment` while `prefs.widgetId != -1`
- **THEN** Olauncher SHALL open the widget resize/remove dialog to adjust `widgetHeightDp` or remove the active widget
