# Home Screen

## Purpose
Defines the minimalist home screen interface of Olauncher (`HomeFragment`), including configurable app/shortcut slots, date/clock/battery display, screen time tracking, layout alignment, and gesture/accessibility navigation.

## Requirements

### Requirement: Configurable Home App and Shortcut Slots
The home screen SHALL support displaying between `0` and `8` text-only slots (`homeAppsNum`, default `4`), each capable of holding either a regular installed application or a pinned shortcut across any active user profile.

#### Scenario: Launching a configured home slot
- **WHEN** the user taps a configured home slot (`homeApp1` through `homeApp8`)
- **THEN** Olauncher SHALL launch the associated `AppModel.App` activity or `AppModel.PinnedShortcut` via `LauncherApps` using the stored `user` handle

#### Scenario: Missing or uninstalled home slot target
- **WHEN** the home screen populates and a configured slot's package or pinned shortcut no longer exists
- **THEN** Olauncher SHALL render the slot with empty text and set its accessibility `contentDescription` to prompt long-pressing to select an app

#### Scenario: Configuring or renaming a home slot
- **WHEN** the user long-presses any home slot (`homeApp1` through `homeApp8`)
- **THEN** Olauncher SHALL open `AppDrawerFragment` in slot-assignment mode (`FLAG_SET_HOME_APP_1`..`FLAG_SET_HOME_APP_8`) with `RENAME` enabled if the slot already has a label

### Requirement: Clock, Date, and Battery Display
The home screen SHALL display a clock and date/battery header controlled by `dateTimeVisibility` (`ON = 1` default, `OFF = 0`, `DATE_ONLY = 2`).

#### Scenario: Status bar hidden battery indicator
- **WHEN** `showStatusBar` is `false` and `dateTimeVisibility` is `ON` or `DATE_ONLY`
- **THEN** the date view SHALL append the current battery capacity percentage from `BatteryManager` to the formatted date (`EEE, d MMM`)

#### Scenario: Custom clock or calendar app launch and override
- **WHEN** the user taps the clock or date view
- **THEN** Olauncher SHALL launch the custom `clockAppPackage` or `calendarAppPackage` if set, or fall back to the system alarm/calendar app
- **WHEN** the user long-presses the clock or date view
- **THEN** Olauncher SHALL clear the stored custom app and open `AppDrawerFragment` with `FLAG_SET_CLOCK_APP` or `FLAG_SET_CALENDAR_APP`

### Requirement: Today's Screen Time Display
On Android 10 (API 29) and higher, the home screen SHALL display today's total foreground screen time when `PACKAGE_USAGE_STATS` permission is granted.

#### Scenario: Calculating and caching daily screen time
- **WHEN** `HomeFragment` populates on API 29+ with usage access granted and at least 1 minute has elapsed since `screenTimeLastUpdated` (or no value is cached)
- **THEN** `MainViewModel.getTodaysScreenTime()` SHALL query foreground events from midnight (`00:00:00.000`) to current time on `Dispatchers.IO` via `EventLogWrapper` and update `tvScreenTime`

#### Scenario: Tapping or long-pressing screen time
- **WHEN** the user taps `tvScreenTime`
- **THEN** Olauncher SHALL launch the custom `screenTimeAppPackage` if set, otherwise Google Digital Wellbeing or Samsung Digital Wellbeing
- **WHEN** the user long-presses `tvScreenTime`
- **THEN** Olauncher SHALL clear `screenTimeAppPackage` and open `AppDrawerFragment` with `FLAG_SET_SCREEN_TIME_APP`

### Requirement: Home Alignment and Bottom Positioning
The home screen SHALL align the date/time container and all home app slots horizontally according to `homeAlignment` (`Gravity.START` default, `Gravity.CENTER`, or `Gravity.END`), and vertically according to `homeBottomAlignment` (`false` = `Gravity.CENTER_VERTICAL`, `true` = `Gravity.BOTTOM`).

#### Scenario: Default launcher requirement for bottom alignment
- **WHEN** Olauncher is not the default launcher
- **THEN** `homeBottomAlignment` SHALL be reset to `false` and the home layout SHALL revert to vertical center alignment

### Requirement: Home Screen Touch Gestures and Accessibility Actions
The home screen SHALL respond to directional swipes, taps, double-taps, and long-presses via `OnSwipeTouchListener` and `ViewSwipeTouchListener`, and expose TalkBack accessibility actions on all home interactive views.

#### Scenario: Directional swipe gestures
- **WHEN** the user swipes up on the home screen or a home slot
- **THEN** Olauncher SHALL navigate to `AppDrawerFragment` in launch mode (`FLAG_LAUNCH_APP`)
- **WHEN** the user swipes down
- **THEN** Olauncher SHALL expand the system notification drawer
- **WHEN** the user swipes left or right and `swipeLeftEnabled` / `swipeRightEnabled` is `true`
- **THEN** Olauncher SHALL launch the configured swipe app/shortcut, or fall back to Camera (swipe left) or Dialer (swipe right)

#### Scenario: Double-tap to lock and long-press for settings
- **WHEN** the user double-taps the home screen background while `lockModeOn` is `true`
- **THEN** Olauncher SHALL trigger `binding.lock.performClick()` (Accessibility Service on API 28+) or `DevicePolicyManager.lockNow()` (API < 28)
- **WHEN** the user long-presses the home screen background
- **THEN** Olauncher SHALL navigate to `SettingsFragment`

#### Scenario: TalkBack accessibility actions
- **WHEN** accessibility services inspect the home screen background, clock, date, screen time, or home slots
- **THEN** each target SHALL expose custom accessibility actions for opening `all_apps` and `settings`

### Requirement: Single Home Screen Widget Slot
The home screen (`HomeFragment`) SHALL support hosting a single Android `AppWidgetHostView` inside `homeWidgetContainer` as a direct child of `mainLayout` (`FrameLayout`), persisted via `Prefs.widgetId` (default `-1`), `Prefs.widgetX` / `Prefs.widgetY` (default `-1`), `Prefs.widgetWidthDp` (default `0` = full available width), and `Prefs.widgetHeightDp` (default `180`, clamped to `80..400`).

#### Scenario: Rendering an active home widget
- **WHEN** `HomeFragment` starts or resumes and `prefs.widgetId != -1` resolves to a valid `AppWidgetProviderInfo`
- **THEN** `HomeFragment` SHALL start `AppWidgetHost` listening, position `homeWidgetContainer` at `(prefs.widgetX, prefs.widgetY)` (or default margins if `-1`) with width `prefs.widgetWidthDp` (or available width if `0`) and height `prefs.widgetHeightDp.dpToPx()`, pass a mutable `Bundle()` to `updateAppWidgetSize(...)`, make `homeWidgetContainer` visible, and forward normal tap/scroll interactions to the widget

#### Scenario: Cleaning up an uninstalled or invalid widget
- **WHEN** `prefs.widgetId != -1` but `AppWidgetManager.getAppWidgetInfo(prefs.widgetId)` returns `null`
- **THEN** `HomeFragment` SHALL call `appWidgetHost.deleteAppWidgetId(prefs.widgetId)`, reset `prefs.widgetId` to `-1`, reset position/width preferences, and hide `homeWidgetContainer`

#### Scenario: Resizing or removing a placed widget via long-press
- **WHEN** the user long-presses `homeWidgetContainer` while a widget is placed
- **THEN** Olauncher SHALL display a dialog allowing the user to resize `widgetWidthDp` (`120..maxWidthDp` in `20` dp steps), resize `widgetHeightDp` (`80..400` dp in `20` dp steps), enter drag-to-move mode, or remove the widget (deleting the `appWidgetId` and resetting `prefs.widgetId = -1`)

#### Scenario: Moving a placed widget on the home screen
- **WHEN** the user activates drag-to-move mode from the widget options dialog
- **THEN** `HomeFragment` SHALL highlight `homeWidgetContainer`, display `widgetMoveDone`, allow dragging the widget anywhere within `mainLayout` bounds (clamped to screen edges), persist `prefs.widgetX` and `prefs.widgetY`, and exit move mode when `widgetMoveDone` is tapped

### Requirement: Widget Lifecycle Diagnostic Logging
Olauncher SHALL record structured diagnostic log entries (`OlauncherWidget`) for every widget picker, bind, configure, activity-lifecycle, and home-hosting step into both Android `Log.d` and a bounded `Prefs.widgetDebugLog` ring buffer (max 50 lines).

#### Scenario: Logging widget selection and lifecycle events
- **WHEN** the user opens the widget picker, selects a widget, triggers bind/configure, or returns to `HomeFragment`
- **THEN** `WidgetLogger` SHALL append a timestamped line describing the step, IDs, and result codes to `Prefs.widgetDebugLog` (retaining the latest 50 lines) and emit it to `Log.d("OlauncherWidget", ...)`

#### Scenario: Copying the widget diagnostic log
- **WHEN** the user long-presses **Widgets** in `SettingsFragment` while no widget is active (`prefs.widgetId == -1`)
- **THEN** Olauncher SHALL copy `prefs.widgetDebugLog` to the system clipboard and display a confirmation toast
