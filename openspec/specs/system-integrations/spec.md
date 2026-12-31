# System Integrations

## Purpose
Defines Olauncher's system-level integrations and lifecycle behaviors, including pinned shortcut confirmation (`PinItemActivity`), Pro Launcher migration (`SetupProvider`), and user engagement dialogs.

## Requirements

### Requirement: Pinned Shortcut and Widget Request Handling
`PinItemActivity` SHALL handle system `LauncherApps.PinItemRequest` intents for pinning shortcuts and widgets.

#### Scenario: Accepting pinned shortcuts
- **WHEN** `PinItemActivity` receives a `REQUEST_TYPE_SHORTCUT` request with non-null `shortcutInfo`
- **THEN** it SHALL call `pinItemRequest.accept()`, display a confirmation or failure toast, and finish immediately

#### Scenario: Rejecting app widget requests
- **WHEN** `PinItemActivity` receives a `REQUEST_TYPE_APPWIDGET` request
- **THEN** it SHALL display `R.string.widgets_not_supported` and finish without pinning

### Requirement: Pro Launcher Setup Handoff Provider
`SetupProvider` SHALL expose a read-only `ContentProvider` (`${applicationId}.setup`) supporting the `"setup.v1"` `call()` method to migrate existing Olauncher configuration to `app.prolauncher`.

#### Scenario: Caller verification
- **WHEN** `SetupProvider.call("setup.v1", ...)` is invoked
- **THEN** it SHALL return `null` unless `callingPackage == "app.prolauncher"` AND either the caller shares Olauncher's signing signature (`SIGNATURE_MATCH`) or (on API 30+) `app.prolauncher` was initiated by system Play Store (`com.android.vending` with `ApplicationInfo.FLAG_SYSTEM`)

#### Scenario: Snapshot payload and size guard
- **WHEN** an authorized `app.prolauncher` caller requests `"setup.v1"` and `prefs.firstOpen` is `false`
- **THEN** `SetupProvider` SHALL return a `Bundle` containing `"setup"` JSON (`version: 1`, non-shortcut `home` slots, `hidden` apps across non-private profiles, custom `names`, `alignment`, `homeBottom`, `textSizeScale`, `boldFont`, `statusBar`, `dateTime`, `theme`, `dailyWallpaper`, `autoShowKeyboard`, and `swipeLeft`/`swipeRight`), returning `null` if the serialized JSON exceeds `120,000` characters

### Requirement: Lifecycle Prompts and Engagement State Machine
`MainActivity` SHALL evaluate seasonal greetings and `Prefs.userState` progression (`START` → `WALLPAPER` → `REVIEW` → `RATE` → `SHARE`) when `checkForMessages` is triggered.

#### Scenario: Seasonal New Year wishes
- **WHEN** `DAY_OF_YEAR` is `1` or `32` and differs from `prefs.shownOnDayOfYear`
- **THEN** Olauncher SHALL record `shownOnDayOfYear` and display the New Year greeting dialog

#### Scenario: User state progression prompts
- **WHEN** Olauncher is the default launcher and time/state thresholds are met (10 minutes for `WALLPAPER`, 1 hour for `REVIEW`, 7 days after 16:00 for `RATE`, 14+ days and 70-day cooldown after 16:00 for `SHARE`)
- **THEN** Olauncher SHALL post the corresponding `Constants.Dialog` event and advance `prefs.userState`
