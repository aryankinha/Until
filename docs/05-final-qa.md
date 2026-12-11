# Final QA — Until

Build reviewed: `Until-1.0.apk` (release, version 1.0, target SDK 36).
Device: Pixel 8 profile, Android 16 / API 36, 1080 × 2400, 420 dpi emulator.

## Screens checked
- Home, populated: light, dark, 320 dp width, system font scale 1.3.
- Home, empty: light, with no duplicate add affordance.
- Detail: light and dark, accent-prefix treatment, pinned bottom actions.
- Create/Edit: new and existing, calendar swiping, date selection, accent, keyboard, dark, 320 dp, font scale.
- Widget configuration: live RemoteViews preview, countdown menu, background, alignment, text size, colour, helper copy.
- Delete confirmation.
- App icon: app drawer at 1×.

## Widget verification
- Pin from the app: preview and successful placement.
- Pinned to a specific countdown: pending-pin matching applied the chosen event.
- Per-widget configuration retained when switching countdowns, background, alignment, colour.
- Resize 4×2 ↔ 2×2 on the launcher: layout switched from wide to square and reflowed correctly.
- 2×1 and 4×4 checked through the debug RemoteViews surface (`WidgetLabActivity`) at their nominal sizes, plus 2×2 and 4×2 on the launcher itself.
- Widget tap opened the correct detail screen.
- Midnight rollover: moved the device clock to 23:59; the placed widget changed from D–168 to D–167 after the alarm and rescheduled for the next midnight.
- All four widget backgrounds observed: transparent, frosted light/dark, paper light/dark.

## Issues found and fixed during QA
- Empty-state content overlapped because multiple children were placed in a Box; wrapped in a Column.
- Prefix disappeared in one widget configuration because the two-tone count was a single spannable; split into a baseline-aligned prefix + numeral view, which also made sizing explicit.
- Widget content overflowed the 4×2/4×4 nominal heights; reduced the type scale, converted widget type to dp, and centered the 4×2 block.
- Transparent ink over a dark wallpaper was unreadable; made Frost the default and added a wallpaper-contrast note when None is selected.
- Home header add button was accidentally hidden in the populated state; restored.
- Calendar chevrons pointed the wrong way; corrected, with separate previous/next semantics.
- Calendar height jumped between five- and six-row months; fixed to six rows for a stable form.
- Contrast of tertiary text was below AA; switched to the darker/lighter neutral pair.
- Widgets coloured the entire numeral, which could clash with Paper/Frost and ignored dark-mode colour variants; numeral is now theme ink with an accent affix (unit suffix or prefix), theme-aware accent variants, and theme resource colours for label/date/numeral.
- Dark Frost was a 10% white tint, leaving light ink illegible over light wallpapers; it is now a 30% black scrim.
- The widget picker preview used hard-coded dark text; it now uses theme resource colours, so it adapts without a separate night layout. The live config preview is keyed to settings so background/unit/title changes redraw immediately.
- Selected calendar day was a solid accent circle that clipped at large font scales; now a 12% accent tint with the numeral in accent, drawn outside the circle.
- Form top bars scrolled away; hoisted them above the scroll on editor and widget config.
- Rotation/theme recreation reset navigation and could lose an edit draft; the route stack is saved and the widget intent is only consumed on a fresh launch.
- A 2×1 widget offered an alignment control that had no effect; alignment is now hidden for one-row widgets.
- A deleted event silently rebound a widget to another event; a stale explicit selection now renders the empty widget state.
- The midnight alarm ran even with no widget placed; the scheduler now cancels/returns when there are none.
- Date cells had small hit areas; made the whole 44 dp cell clickable and added localized date descriptions.
- Text actions, icons and chevrons had sub-48 dp touch targets; raised to 48 dp, with 44 dp calendar cells and swatch targets. Inline options and swatches now expose selected state.
- Widget config preview is a live RemoteViews and could open the app when tapped; added an inert tap shield.
- Widget config initial selection could point at a deleted event; now validates and falls back to the nearest upcoming event.
- 320 dp previews/controls checked after the max-width work; no clipping in the tested 2×2 configuration.

## v1.1 display expansion

- Added optional event time with a native time picker; detail and list show the time, and widget Time/Date + time details use it.
- Added widget units Days / Hours / Minutes / Months, an optional title, an affix choice (Unit / None / In / optional D– for days), and details (None / Date / Month / Time / Date + time).
- Removed the fixed D– from the app: list rows read `168 d`, detail reads `168 days` with the event accent on the unit. Widget defaults are title + Days + unit suffix + Date.
- Reworked all four widget layouts into vertically centred groups with title/value/details and 8–10 dp gaps; 2×2 uses a shortened date.
- Added minute/hour scheduling for opt-in sub-day formats; verified a minutes widget ticking 160,634 → 160,633 with the next alarm one minute out.
- Fixed a real crash found while testing: `Duration.between(ZonedDateTime, Instant)` threw DateTimeException when switching a preview to Hours/Minutes. Both sides now use `Instant`; a regression unit test covers timed hours and minutes.
- Installed version 1.1 over 1.0 on the attached OnePlus CPH2585 without clearing data; verified the real 4×2 widget, the new configuration rows and the updated app list on the phone.

## Automated checks
- `./gradlew testDebugUnitTest` — passes (calendar-day counting, DST, ordering, timed hours/minutes, widget details, formatting).
- `./gradlew lintDebug` — passes with no errors.
- `./gradlew assembleRelease` — passes.

## Remaining limitations
- Verified on the actual OnePlus CPH2585 (Android 16) as well as the API 36 emulator; the APK is installed on the phone and ready for further sideloads.
- Inexact alarms may render shortly after the boundary on a sleeping device. Days/months wake at midnight; opt-in hours refresh every five minutes and minutes every minute. The count is always derived from the event, so it cannot become permanently wrong.
- Transparent widgets and text over arbitrary wallpaper cannot guarantee contrast; Paper is the only fully safe background.
- Widget type uses dp with S/M/L; the app itself follows system font scaling.
- Release build is signed with the local debug key for personal sideloading, not a store upload key.
