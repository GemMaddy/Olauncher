# App Drawer

## Purpose
Defines the searchable app drawer (`AppDrawerFragment` and `AppDrawerAdapter`), including app/shortcut listing, diacritic-insensitive search, auto-launch, inline calculator, app management actions, and Android 15+ Private Space integration.

## Requirements

### Requirement: App and Pinned Shortcut Listing
The app drawer SHALL list launchable applications across active user profiles alongside pinned shortcuts, sorted alphabetically, with visual indicators for new apps and secondary profiles.

#### Scenario: New app and profile indicators
- **WHEN** an app row is bound in `AppDrawerAdapter`
- **THEN** newly installed apps (`isNew == true`) SHALL append `" ✦"` to their label, and items belonging to a non-primary `UserHandle` SHALL display `otherProfileIndicator`

#### Scenario: Drawer entry via hardware Menu key or external intent
- **WHEN** the user presses `KeyEvent.KEYCODE_MENU` on the home screen or launches `MainActivity` with action `${applicationId}.action.OPEN_APP_DRAWER`
- **THEN** Olauncher SHALL navigate directly to `AppDrawerFragment`

### Requirement: Search Filtering and Single-Match Auto-Launch
Typing in the drawer search bar SHALL filter apps using `appLabelMatches` (case-insensitive substring or NFD-normalized diacritic/separator-stripped matching) and SHALL auto-launch when exactly one item remains.

#### Scenario: Diacritic and separator-insensitive matching
- **WHEN** the user types `"cafe"` or `"googlemaps"`
- **THEN** `appLabelMatches` SHALL match `"Café"` and `"Google Maps"` respectively

#### Scenario: Auto-launch behavior and CJK IME guard
- **WHEN** `flag == FLAG_LAUNCH_APP`, the query is not a math expression, and the filtered list narrows to a single `AppModel`
- **THEN** `AppDrawerAdapter` SHALL automatically launch that app unless a CJK keyboard (`zh`, `ja`, `ko`) currently has an active composing span

#### Scenario: Web search submission fallback
- **WHEN** the user submits a query starting with `"!"`
- **THEN** Olauncher SHALL open `https://duck.co/?q=<query>` in the browser
- **WHEN** the user submits any other query and the filtered list has 0 items
- **THEN** Olauncher SHALL invoke `openSearch` with the trimmed query

### Requirement: Inline Arithmetic Calculator
When `flag == FLAG_LAUNCH_APP` and the search query satisfies `isCalculationInput` (contains at least one digit and one operator from `+-−*/×÷xX`, and only digits, whitespace, operators, or `.()=`), the drawer SHALL evaluate the expression using `Calculator` instead of auto-launching apps.

#### Scenario: Evaluating arithmetic expressions
- **WHEN** the user enters a valid expression (length `3..200`) such as `"1 / 3 * 3"` or `"12+5="`
- **THEN** `calculationResult` SHALL become visible with the `BigDecimal`-evaluated result (rounding repeating divisions only at final output so `1 / 3 * 3` renders as `"1"`)

#### Scenario: Copying calculation result
- **WHEN** the user taps `calculationResult` or submits the search query while `calculationResult` is visible
- **THEN** Olauncher SHALL copy the result string to the system clipboard

### Requirement: App Management Context Actions
Long-pressing an app or pinned shortcut row in the drawer SHALL reveal inline actions to rename, hide/unhide, view app info, or delete/remove the item.

#### Scenario: Renaming an app or shortcut
- **WHEN** the user long-presses a non-hidden item and taps Rename
- **THEN** an inline `EditText` (`etAppRename`) SHALL appear, scrolling into view above the IME if needed, and saving SHALL persist the custom label in `Prefs`

#### Scenario: Hiding and unhiding apps
- **WHEN** the user taps Hide on an `AppModel.App`
- **THEN** the `"<package>|<user>"` key SHALL be added to `prefs.hiddenApps`; on first hide, Olauncher SHALL show the Hidden Apps explanation dialog
- **WHEN** the user long-presses a `PinnedShortcut` and taps Hide
- **THEN** Olauncher SHALL show a toast stating pinned shortcuts cannot be hidden

#### Scenario: Deleting apps vs. removing pinned shortcuts
- **WHEN** the user taps Delete on a user-installed primary-profile app
- **THEN** Olauncher SHALL launch the system uninstall flow
- **WHEN** the user taps Delete on a system app or secondary-profile app
- **THEN** Olauncher SHALL open Android App Info instead
- **WHEN** the user taps Remove on a `PinnedShortcut` on API 25+
- **THEN** Olauncher SHALL delete the pinned shortcut via `deletePinnedShortcut`

### Requirement: Private Space Support (Android 15+)
On Android 15 (API 35) and higher, the app drawer SHALL integrate the device's Private Space profile when present.

#### Scenario: Locked and hidden-until-searched Private Space
- **WHEN** the Private Space is locked and `isPrivateSpaceHiddenWhenLocked` is `true`
- **THEN** `PrivateSpaceHeader` SHALL be hidden from the unfiltered drawer list and revealed only when the query matches `"Private space"` (or localized `private_space`) via `matchesPrivateSpaceLabel`

#### Scenario: Toggling Private Space lock state and settings
- **WHEN** the user taps `PrivateSpaceHeader` (or auto-launches it when locked)
- **THEN** `MainViewModel.setPrivateSpaceLocked` SHALL toggle quiet mode via `UserManager.requestQuietModeEnabled` while suppressing `backToHomeScreen()` during authentication
- **WHEN** the user long-presses `PrivateSpaceHeader`
- **THEN** Olauncher SHALL open Private Space settings

### Requirement: Keyboard and Overscroll Navigation
The app drawer SHALL optionally open the soft keyboard on entry (`autoShowKeyboard` default `true`) and close when overscrolled downward at the top of the list.

#### Scenario: Overscroll down to close drawer
- **WHEN** the user drags downward past the top of `recyclerView` (`overScroll < -10` while `SCROLL_STATE_DRAGGING`)
- **THEN** Olauncher SHALL pop `appListFragment` from the back stack and trigger `checkForMessages` if in `FLAG_LAUNCH_APP` mode
