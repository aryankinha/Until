# Review — Until 1.0

Reviewed the final source at `app/src/main`, the current docs, the rebuilt release APK, and the artifacts. I ran `./gradlew :app:assembleRelease --offline` (success), checked the existing unit-test and lint reports, and made no source changes. A few artifacts predate the last 18:17–18:20 edits (for example, `widget-config.png` shows eight swatches while the current config has six, and `delete-dialog-2.png` has older copy), so I treated source as the source of truth where they disagreed.

## Ship blockers

None. The release assembles, the four calendar-day tests pass, lint has 0 errors, and the core create/edit/delete/pin/resize flow is present and coherent.

## Should fix

### 1. A widget can silently switch to a different countdown

`WidgetRenderer.resolveCountdown()` falls back to the first countdown in stored order whenever the configured id is missing (`WidgetRenderer.kt:236-239`). Delete the event a widget is showing, and the widget immediately renders another event's title/date under the same settings and tap target. The same insertion-order fallback is used for a widget saved with no selection (`WidgetRenderer.kt:64-68`), which is reachable via the empty-state "Save" path; it will show the oldest event, not the soonest.

**Recommendation:** only fall back for `countdownId == null`, and choose the soonest upcoming item (`sortForDisplay`/`firstOrNull` by date), not insertion order. If a non-null id no longer exists, render the existing empty state (`UNTIL`, `—`) until the widget is reconfigured. Do not silently retarget a placed widget.

### 2. The widget colour model has no contrast guard and accents the whole count

`resolveColor()` returns fixed light-theme ink values regardless of night mode or background (`WidgetRenderer.kt:252-264`), and the value gets the full chosen colour (`WidgetRenderer.kt:135`) rather than only the `D–` glyph as the visual system specifies (§6). As a result:

- Light theme, `Paper` colour (`#F6F5F0`) on `Paper` background (`#F7F6F2`) is effectively invisible.
- Dark theme, `Paper` background (`drawable-night/widget_bg_paper.xml` = `#171716`) with `Ink` (`#171714`) is ~1:1; Clay/Moss/Ocean are roughly 2–3:1.
- Dark theme, default `Frost` is only 10% white (`drawable-night/widget_bg_frost.xml`). `auto` gives light text, so on a light wallpaper the default widget is near-white text on a near-white tint.

**Recommendation:** resolve the widget ink against the actual background and night mode: use theme primary/secondary on `Paper`, use `Tone.color(night)` for accent choices, and make the dark Frost a dark scrim (or make `Paper` the default) so `auto` text is legible over a light wallpaper. Also set the count numeral to theme ink and reserve the chosen accent for `widget_prefix`, per `docs/02-visual-system.md` §6.

### 3. Rotation (or any activity recreation) resets navigation and loses the edit draft

The screen stack is a plain `remember { mutableStateListOf(...) }` (`UntilApp.kt:54`). On rotation, a dark-mode change, or "Don't keep activities", the activity is recreated and the stack resets to Home. If the user is in `EditScreen`, the `rememberSaveable` title/date/accent state is removed with that screen, so an in-progress event is lost (`EditScreen.kt:60-64`).

**Recommendation:** store the current route (kind + id) in `rememberSaveable`/`SavedStateHandle` and rebuild the stack from it, so rotation and configuration changes keep the editor and its `rememberSaveable` fields alive.

### 4. The 2×1 Alignment option does nothing

`WidgetRenderer` only applies horizontal gravity for non-compact kinds; compact forces `Gravity.CENTER_VERTICAL` (`WidgetRenderer.kt:196-204`), while the config always offers Left/Center/Right (`WidgetConfigActivity.kt:324-333`). On a 2×1 widget, choosing any alignment produces the same left-label/right-number layout. The live preview makes this look like a broken control.

**Recommendation:** apply the selected horizontal gravity to the compact container/row (or hide the Alignment row when the widget is 2×1). Do not ship a setting that has no effect.

### 5. The selected calendar day contradicts the visual system and clips at large font scale

The selected day is a 100%-opacity accent circle with an inverse numeral (`MonthCalendar.kt:212-233`, especially `221` and `230`), whereas `docs/02-visual-system.md` §3 specifies a 10% accent tint with the numeral in accent, and limits accent pixels to ≤5%. In the screenshots the selected day is the loudest accent block on the screen. The same 32 dp box is clipped to a circle around every numeral (`MonthCalendar.kt:212-215`); at Android's 200% font scale the 14 sp numeral is ~34 dp tall and is visibly clipped by the 32 dp circle.

**Recommendation:** use the documented 10% tint with an accent numeral, and either scale the 32 dp circle with font scale or draw the circle as a background without clipping the text child.

### 6. Several controls miss the 48 dp target and radio-style options lack selected semantics

`TextAction` is 44 dp tall (`Components.kt:87`), Back/Plus/Chevron are 44 dp (`Components.kt:177`, `214`, `258`), and the config's underline options are ~34 dp tall (`Components.kt:349-357`); swatch slots are 34 dp (`Components.kt:453-462`). The design system asks for 48 dp targets (§9), and the small config targets are the ones users hit repeatedly. `UnderlineOptions` and `SwatchSlot` use `clickable(role = RadioButton)` but never set `selected`, so TalkBack cannot say which background/alignment/size/colour is active.

**Recommendation:** keep the drawn sizes but expand hit areas to at least 48 dp (`minimumInteractiveComponentSize()` or padding), and use `Modifier.selectable(selected = …, role = Role.RadioButton)` with `selectableGroup()` on the parents. Add the missing `selected` semantics so the visual underline/ring has an audible equivalent.

### 7. The widget picker preview is dark-on-dark in night mode

`widget_preview.xml` hardcodes dark text (`#8A171714` label, `#171714` number) over `@drawable/widget_bg_paper` (`widget_preview.xml:5,20,43,53`). In night mode the drawable resolves to `drawable-night/widget_bg_paper.xml` (`#171716`), so the launcher's widget picker shows near-black text on a near-black card. `previewLayout` is used on API 31+, which is the target device.

**Recommendation:** add `res/layout-night/widget_preview.xml` with light ink (`#F3F2ED`) or base the preview colours on `@color` resources with a night variant. The static preview should mirror the default widget in both themes.

### 8. The Cancel/Save bar scrolls away on the two form screens

In both `EditScreen` and `WidgetConfigActivity`, `ModalTopBar` is inside the `verticalScroll` container (`EditScreen.kt:82-96`; `WidgetConfigActivity.kt:171-183`). On a phone the calendar, accent row, and helper copy exceed one screen, so scrolling to select a date moves Cancel and Save off-screen. The visual system says the top bar stays fixed while the content scrolls.

**Recommendation:** hoist the top bar out of the scroll: a `Column` with the 56 dp bar, then a weight(1f) scrollable content area. Keep `imePadding()` on the scroll area so the keyboard does not cover the field.

### 9. The event field and calendar days are poorly labelled for TalkBack

`BasicTextField` has no accessible label; the "Event name" placeholder is a separate `Text` in the decoration box (`EditScreen.kt:108-133`), so the focused field is announced as an unlabeled edit box. Calendar cells set `contentDescription = date.toString()` (`MonthCalendar.kt:199-203`), which reads as an ISO string ("2027-04-02"), and today is only a visual border with no semantic state.

**Recommendation:** add `Modifier.semantics { contentDescription = "Event name" }` (or merge the placeholder into the field), set each day's description to the localized long date (reuse `formatDateLong`), and append "today" when applicable. `selected` is already exposed; keep it.

## Nice to have

### 10. A daily wakeup is scheduled even when no widget exists

`MainActivity.onResume()` and `BootReceiver` always call `WidgetScheduler.schedule()` (`MainActivity.kt:49-53`, `BootReceiver.kt:8-14`), even with zero widgets. The alarm fires, `updateAll` returns early, and the provider reschedules it, so an unused app keeps a daily RTC_WAKEUP indefinitely.

**Recommendation:** have `WidgetScheduler.schedule()` return early when `getAppWidgetIds()` is empty (or gate the callers), and cancel when the last widget is removed. Small battery/noise win, no UI change.

### 11. Day formatting is implemented three times, and the tested one is not the shipped one

`formatDayCount()` (`Days.kt:13-14`) is only called from `DaysTest`; the UI builds the same string in `DayCount` (`Components.kt:481`) and in `WidgetRenderer` (`WidgetRenderer.kt:120-126`). A change to the format would update the tests while the two real surfaces keep the old behaviour. The `days == null` branch at `WidgetRenderer.kt:121-122` is also unreachable after the `countdown == null` branch. Minor dead code: the unused `label` properties in `WidgetSettings.kt:3-31`, `WidgetScale` labels duplicated by the config, and `deleteAll()` (`AppRepository.kt:35-38`).

**Recommendation:** centralize the `D–`/`D+`/`—` formatting in `Days.kt`, call it from both surfaces, and test that helper. Remove the unreachable branch and any helpers not planned for the next release.

### 12. `docs/02-visual-system.md` no longer describes the shipped app

Concrete divergences: widget radius 8 dp (§6) vs 16 dp in `drawable/widget_bg_*.xml`; primary button 2 dp (§5) vs 14 dp in `Components.kt:116`; home row 80 dp vs 84 dp in `HomeScreen.kt:80`; hero numeral 72 sp vs 80 sp in `Theme.kt:167`; 2×2 widget date and 4×4 progress rule (§6) vs neither in the layouts; inline delete confirm vs the `AlertDialog` in `DetailScreen.kt:156-183`; modal/top-bar rules and the selected-day tint from finding 5. Some of these are intentional product simplifications (the README already uses 84 dp and 80 sp), but keeping both specs makes every future review relitigate them.

**Recommendation:** make `docs/02` the shipped spec and update §3–§6 to the current values, or change the four visible deviations (radius, button shape, selected-day tint, widget accent scope) to match it. Do not add the 4×4 progress rule just to satisfy a stale document.

## What is working well

- **Date logic.** `Days.kt` uses `LocalDate`/`ChronoUnit` throughout, so DST and time zones cannot shift a count; `sortForDisplay` puts today and upcoming first and past events most-recent-first. The four tests cover month boundaries, DST-spanning ranges, formatting, and ordering.
- **Widget plumbing.** Settings are keyed per `appWidgetId`; `updateAll`, `onAppWidgetOptionsChanged`, `onRestored`, `onDeleted`, per-widget tap `PendingIntent`s, resize thresholds, and the pending-pin TTL all exist and are connected. Midnight is recomputed from the stored civil date (`WidgetRenderer.kt:117-126`), and date/time/timezone/reboot broadcasts plus every app launch re-render and re-arm, so a missed alarm self-heals.
- **Visual execution.** Light and dark themes are consistent and warm; the list gets hierarchy from scale and spacing rather than color; hairlines, margins, tabular numerals, and the muted past rows all hold up in the screenshots. The detail's accent is correctly limited to `D–`, and the widget config previews the real RemoteViews, not a mock.
- **Scope and build health.** No unnecessary dependencies, local-only storage, backup rules, and a small, readable codebase. Release assembly succeeds, unit tests pass 4/4, and lint shows 0 errors (only expected unused-attribute/icon warnings).
