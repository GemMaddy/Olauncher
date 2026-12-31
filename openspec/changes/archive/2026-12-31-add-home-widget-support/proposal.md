# Proposal: Add Home Screen Widget Support

## Summary
Add support for hosting a single Android AppWidget on Olauncher's home screen. Users can long-press the home screen to open Olauncher Settings, tap a new **Widgets** item in the **Home Screen** section to pick a widget via the Android system widget picker (`ACTION_APPWIDGET_PICK`), and interact with the placed widget on the home screen as usual, with long-press support (on the widget or in Settings) to resize or remove it.

## Motivation
Currently, Olauncher only supports 0–8 text-only app/shortcut slots on the home screen (`PinItemActivity` explicitly rejects `REQUEST_TYPE_APPWIDGET`). Allowing a single optional widget preserves Olauncher's minimal aesthetic while giving users access to essential live information (e.g., weather, calendar agenda, media, or tasks) directly on the home page.

## Scope
- **In Scope**:
  - New **Widgets** menu row in the **Home Screen** section of `SettingsFragment` (`fragment_settings.xml` and `layout-land/fragment_settings.xml`).
  - System Android widget picker flow (`AppWidgetManager.ACTION_APPWIDGET_PICK`, bind permission check via `ACTION_APPWIDGET_BIND` if needed, and `configure` activity launch if required by the widget provider).
  - Single `AppWidgetHostView` slot on `HomeFragment` (`fragment_home.xml` and `layout-land/fragment_home.xml`) positioned below the clock/date header and above the home app slots.
  - Persistence of `widgetId` and `widgetHeightDp` in `Prefs`.
  - Long-press on the placed widget (or long-press on **Widgets** in Settings) to resize widget height or remove the widget.
  - Unit tests for widget state management, validation, and height clamping.
- **Out of Scope**:
  - Multiple widgets or a scrollable widget stack on the home screen.
  - Custom in-app widget picker UI.
  - `PinItemActivity` `REQUEST_TYPE_APPWIDGET` external pinning.
