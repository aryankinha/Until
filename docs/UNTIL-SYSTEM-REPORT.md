# Until — system report

**Report date:** 14 December 2026  
**Product:** Until, a local-first countdown app and home-screen widget for Android  
**Version:** 1.3.1 (versionCode 6)  
**Repository:** `main` at the 1.3.1 Play-readiness commit · <https://github.com/aryankinha/Until>  
**Project path:** `/Users/aryankinha/Downloads/Until`

## 1.3.1 delta (Play readiness)

The 1.3.1 build closes the Play policy and asset gaps found while preparing the listing:

- **In-app privacy:** Home → Privacy opens a local, scrollable policy screen with what Until stores, what it does not collect, backup/device-transfer/deletion/permission sections, heading semantics, a direct contact email (`aryankinha2@gmail.com`) via canonical `ACTION_SENDTO`, and a link to the full online policy. The privacy link is available in both populated and empty Home states; no network or permission was added.
- **Policy page:** `docs/privacy.html` lists the contact email, a 14 December 2026 date, and the Android backup/device-transfer disclosure.
- **Play screenshots:** six 1080×2400 screenshots in `play/screenshots/` (home, detail, widget settings, dark home, privacy, privacy contact) are 24-bit RGB PNGs with no alpha, meeting Play's preview-asset requirement; all six are pixel-exact 1.3.1 captures.
- **Release:** 1.3.1 (6), `Until-1.3.1.aab` / `Until-1.3.1.apk`; listing, release notes (`play/release-notes-6.txt`), checklist, data-safety, content-rating, and signing docs updated.
- **Package identity:** `applicationId`/`namespace` are **`com.untilstudio.until`** (Until Studio), while the app display name remains Until. The support email and public developer name are unchanged. The upload-key subject remains `O=Aryan Kinha`; regeneration is optional before the first upload.
- **Verification:** 14 unit tests, lint, debug/release builds, emulator light/dark, 1.0×/2.0×, 320 dp, empty and populated Home privacy links, privacy scroll/contact links, and rotation. Three independent critics returned **9.5/10 PASS** each after re-review (`docs/critic/play-readiness-round-1.md`, `round-2.md`).

## 1.3.0 delta (research + feature pass)

The 1.3.0 build adds the features selected by the six-agent research pass:

- **Post-date states:** home and widget read `Today` on the day; after it, `N d since`; a `PAST` section separates history. No automatic deletion, no schema change.
- **Widget presets:** `START WITH` Number / Label / Date above the existing live preview; pure settings mapping.
- **Pin flow:** the sheet previews the current-size card (not 250×110); a success callback shows “Widget added” only after the launcher places it. Binding uses the callback's `EXTRA_APPWIDGET_ID` when present; Pixel launchers omit it, so the confirmed callback binds the newest unconfigured widget once, and a cancelled sheet never binds.
- **Delete binding warning:** the dialog names how many placed widgets will ask for another countdown.
- **2×1 count-only + 2×2 date/time:** the short strip hides title/date and fills with the count; the 2×2 date/time wraps to two 11 dp lines.
- **Quality prerequisites:** 2×2 footer fixed, extras `stateDescription` includes the cap, tone swatches 48 dp, corrupt rows skip individually, missing widget background defaults to Frost, seconds rebase resolves an auto-bound widget, XML type placeholders raised, 2.0× detail hero steps, RTL chevron/push, Start/End alignment labels, and pin binding only after the launcher's success callback, with a launcher-compatible fallback and boundary tests.
- **Docs/release:** 1.3.0 (5) AAB/APK; Play listing/release notes updated; screenshots refreshed from the 1.3.0 build.

Gate A (plan) scored **8.0/10 PASS**. Gate B (build) scored **9.5/10 PASS** after a launcher-compatibility correction to pin binding; both scorecards and the failed delta are in `docs/critic/`.

This is the whole-system report: product, UI, design system, widget runtime, data, scheduling, privacy, accessibility, performance, build/release, Play readiness, testing, known issues, and the next roadmap. It is based on the code at the commit above, the audit reports in `docs/audit/`, and hands-on verification on the Pixel 8 API 36 emulator.

## Contents

1. [Executive summary](#1-executive-summary)
2. [Product definition](#2-product-definition)
3. [System architecture](#3-system-architecture)
4. [Data model and persistence](#4-data-model-and-persistence)
5. [Application UI](#5-application-ui)
6. [Design system](#6-design-system)
7. [Widget system](#7-widget-system)
8. [Countdown semantics](#8-countdown-semantics)
9. [Privacy, security, and permissions](#9-privacy-security-and-permissions)
10. [Accessibility](#10-accessibility)
11. [Performance and battery](#11-performance-and-battery)
12. [Build, release, and signing](#12-build-release-and-signing)
13. [Testing and QA](#13-testing-and-qa)
14. [Known issues and technical debt](#14-known-issues-and-technical-debt)
15. [Roadmap](#15-roadmap)
16. [File map](#16-file-map)
17. [Operational notes](#17-operational-notes)
18. [Bottom line](#18-bottom-line)

---

## 1. Executive summary

Until is a deliberately narrow Android app: one countdown list, one detail screen, one editor, and a responsive RemoteViews home-screen widget. It is built to feel like a quiet Apple widget on Android: warm paper, ink, Inter with tabular numerals, hairline rules, no cards, no shadows, one accent, and one dominant number.

The current build is **1.3.1 (6)**. It is functionally complete for its scope, Play-ready in its technical packaging, and locally signed with a dedicated upload key. It is **not published on Google Play yet**: the personal developer account, identity/device verification, the 12-tester × 14-day closed test, production access, and the console upload are still owner-side steps.

The December design pass fixed the most damaging UX defects found by the four-agent audit:

- Empty widgets are recoverable.
- Large widgets use their real card size.
- Weeks/months never read zero for a future date.
- Text actions, underline options and tone swatches meet 48 dp; calendar rows are 44 dp (documented 320 dp exception).
- Widget text has an 11 dp floor, contrast-safe Frost, and system corners.
- The home list survives 2.0× font scale without overlapping rows.
- Config edits survive rotation.
- Past rows read “d since”.
- Haptics and reduced-motion handling were added.

The main remaining product opportunity is the **post-date state**: Today, the day after, and a quiet archive. It is the emotional peak of a countdown and the emptiest screen in the category.

---

## 2. Product definition

### 2.1 What it does

- Create, edit, and delete countdowns with a title, date, optional time, and accent.
- See all countdowns sorted by soonest upcoming, then most recent past.
- Open a detail screen with a large day count and the full date/time.
- Place a home-screen widget for a chosen countdown, at four responsive sizes.
- Configure the widget live: countdown, format, prefix, title, details, secondary metrics, placement, background, alignment, and text size.
- Work offline and locally. No account, backend, sync, ads, analytics, or network permission.

### 2.2 Product principles

1. **One number, one line of context.** Hierarchy comes from scale and spacing, not containers or color.
2. **Ink on paper.** Flat surfaces, 1 dp hairlines, zero elevation.
3. **Whitespace is the layout.** Margins and rhythm carry structure.
4. **Numerals are the interface.** Tabular figures, tight tracking, and a single dominant count.
5. **Restraint is measurable.** One applied accent, a small type set, three motion behaviors, no decorative loops.
6. **The widget is the object.** Each placed widget keeps its own settings and bound countdown.

### 2.3 Scope boundaries

In scope: countdown CRUD, civil-date math, optional time, accent tones, system light/dark, responsive widget, widget config, pin flow, local backup behavior.

Out of scope by design: accounts, sync, cloud, notifications, alarms, recurring events, calendar import, habits, weather, live wallpapers, themes marketplace, icon packs, ads, analytics, paywall, widget collections, lock-screen widgets.

---

## 3. System architecture

```
┌──────────────────────────────────────────────────────────────────┐
│ MainActivity (singleTop, edge-to-edge)                           │
│   └─ UntilApp: saveable screen stack                             │
│        ├─ HomeScreen                                             │
│        ├─ DetailScreen                                           │
│        └─ EditScreen                                             │
│              └─ Components / MonthCalendar / Theme / Appear      │
│                                                                  │
│   AppRepository ──► CountdownStore (SharedPreferences "until")   │
│        │                    │                                    │
│        ├─ save/delete ──────┴─► WidgetRenderer.updateAll()       │
│        └──────────────────────► WidgetScheduler.schedule()       │
└──────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────┐
│ WidgetConfigActivity (APPWIDGET_CONFIGURE, reconfigurable)       │
│   └─ live RemoteViews preview + 11 setting rows                  │
│        └─ WidgetStore (SharedPreferences "until_widgets")        │
└──────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────┐
│ CountdownWidgetProvider (AppWidgetProvider)                      │
│   ├─ onUpdate / options / restore / delete / enable / disable    │
│   ├─ BootReceiver (BOOT_COMPLETED, MY_PACKAGE_REPLACED)          │
│   └─ WidgetScheduler (AlarmManager, allow-while-idle)            │
│        └─ midnight / minute / 5-min / seconds rebase             │
│                                                                  │
│ WidgetRenderer ──► RemoteViews ──► widget_compact/square/wide/   │
│                                   large layouts                  │
└──────────────────────────────────────────────────────────────────┘
```

### 3.1 Module map

| Package | Responsibility |
|---|---|
| `com.untilstudio.until` | `MainActivity`, `UntilApplication`, pin flow |
| `data` | `Countdown`, `CountdownStore`, `AppRepository`, display enums, `WidgetSettings`, `WidgetStore` |
| `domain` | Civil-date math, formatting, sorting, countdown amounts, extras, live residual |
| `ui` | Compose screens, components, theme, calendar, time, entrance, haptics |
| `ui.theme` | Colors, tones, type scale, Material 3 bridge |
| `ui.components` | Hairline, actions, buttons, top bar, chevrons, options, swatches, day count, calendar |
| `widget` | Provider, renderer, scheduler, config activity, boot receiver |

### 3.2 Navigation

There is no Navigation-Compose dependency. `UntilApp` keeps a saveable `mutableStateListOf<Screen>` (`Home`, `Detail(id)`, `Edit(id?)`). Depth drives a 320 ms slide/fade; `BackHandler` pops. A widget tap arrives as `EXTRA_COUNTDOWN_ID` and rebuilds `Home → Detail` only on a fresh launch. Rotation preserves the stack and the edit draft.

### 3.3 Application startup

`UntilApplication.onConfigurationChanged()` refreshes widgets on a theme change; `MainActivity.onResume()` refreshes widgets and re-arms the scheduler on launch/resume. `AppRepository.save/delete` does the same after local changes.

---

## 4. Data model and persistence

### 4.1 Countdown

```kotlin
data class Countdown(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val date: LocalDate,      // civil date, timezone-safe
    val time: LocalTime? = null,
    val colorKey: String = "ink",
)
```

Stored as a JSON array in `SharedPreferences("until")` under `countdowns`. Missing or corrupt data returns an empty list. There is no database, no migration framework, and no network.

### 4.2 Widget settings

`WidgetSettings` is stored per `appWidgetId` in `SharedPreferences("until_widgets")` under `widgets`, as a JSON object keyed by widget id.

| Field | Values | Default |
|---|---|---|
| `countdownId` | event id or null | null |
| `background` | `transparent` / `frost` / `paper` | `frost` |
| `align` | `start` / `center` / `end` | `start` |
| `scale` | `small` / `medium` / `large` | `medium` |
| `colorKey` | `auto` or fixed tone | `auto` |
| `showTitle` | boolean | true |
| `unit` | `days` / `weeks` / `hours` / `minutes` / `months` | `days` |
| `affix` | `unit` / `none` / `in` / `dday` | `unit` |
| `details` | `none` / `date` / `month` / `time` / `datetime` | `date` |
| `extras` | set of `weeks` / `days` / `hours` / `minutes` / `seconds` | empty |
| `extrasPlacement` | `right` / `below` / `corner` | `right` |

Unknown keys/values fall back to defaults. Existing widgets keep their saved settings.

### 4.3 Pending pin

When the app asks the launcher to pin a widget, it stores a pending pin for **120 seconds**. On the next widget update, a newly placed, unconfigured widget is matched to that countdown. The pending pin is then cleared. A widget explicitly bound to a deleted event never adopts another event automatically.

### 4.4 Backup

`allowBackup="true"`. `backup_rules.xml` and `data_extraction_rules.xml` include the `sharedpref` domain, so Android cloud backup or device transfer can carry countdowns and widget settings. This is an OS feature; the app itself transmits nothing. The privacy policy discloses it.

---

## 5. Application UI

### 5.1 Screen map

| Screen | File | Purpose | Evidence |
|---|---|---|---|
| Home list | `ui/HomeScreen.kt` | Header date, wordmark, add, 84 dp+ rows, widget link | `artifacts/store-home-light.png`, `final-home-1x.png` |
| Home empty | `ui/HomeScreen.kt` | “Nothing on the horizon.” + New countdown | `artifacts/audit/01-home-empty-light.png` |
| Detail | `ui/DetailScreen.kt` | 80 sp hero, full date/time, edit, add widget, delete | `artifacts/store-detail-light.png` |
| Create/Edit | `ui/EditScreen.kt` | Title, six-week calendar, optional time, accent | `artifacts/audit/02-edit-new-light.png` |
| Delete dialog | `ui/DetailScreen.kt` | Destructive confirmation | `artifacts/audit/18-delete-dialog-dark.png` |
| Widget config | `widget/WidgetConfigActivity.kt` | Live preview + 11 rows | `artifacts/audit/after-config-1x-v2.png` |
| Pin sheet | `MainActivity.kt` | System pin request with a 250×110 preview | `artifacts/audit/08-pin-sheet-dark.png` |
| Widget | `widget/WidgetRenderer.kt` | 2×1 / 2×2 / 4×2 / 4×4 | `artifacts/audit/after-widget-4x2.png` |
| Debug lab | `app/src/debug/.../WidgetLabActivity.kt` | All sizes over a wallpaper | `artifacts/v11-lab.png` |

### 5.2 Home list

- Top inset + 14 dp; eyebrow date; 30 sp wordmark; 48 dp plus button.
- 38 dp gap before the list.
- Rows: title 17/22 medium, meta 12.5/16, count 24/28 with a small `d`; 84 dp minimum height plus 12 dp vertical padding, so 2.0× font scale grows instead of clipping.
- Upcoming rows are ink; past rows are secondary and read `d ago`.
- 1 dp hairline between rows; 24 dp side margins; max width 560 dp.
- “Add home screen widget” text action below the list.
- Empty state: centered “Nothing on the horizon.”, explanatory copy, 52 dp primary button.

### 5.3 Detail

- Back + Edit top bar.
- Uppercase event eyebrow (11/15, +0.13 em).
- Hero count: 80 sp Inter Display Medium, −5% tracking, tabular; 18 sp accent unit (`days`); 64 sp fallback for four-digit counts.
- Long date and optional time.
- Pinned bottom actions: “Add to Home screen” and “Delete”; 1 dp hairline.
- Delete opens a Material 3 `AlertDialog` with Cancel/Delete; copy says it cannot be undone.
- Empty/missing event: `DetailScreen` gets null; the stack normally pops, so a deleted event cannot strand the screen.

### 5.4 Create/Edit

- Modal top bar: Cancel / title / Save; 56 dp; Save disabled until the title is nonblank.
- Event field: 34/40 Inter Display, 60-character cap; auto-focus on new.
- Date: custom `MonthCalendar`; 100-year pager (`100 * 12` months), six-week grid, 44 dp cells, 32 dp selected circle, localized date and “today” description.
- Optional time: platform `TimePickerDialog`, default 09:00; clearable.
- Accent: six tone swatches (44 dp target, 16 dp dot, 1 dp ring).
- Form values are `rememberSaveable`; rotation preserves the draft.
- Save returns to the previous screen; `AppRepository` refreshes widgets and scheduler.

### 5.5 Widget configuration

`WidgetConfigActivity` is an exported `APPWIDGET_CONFIGURE` activity and is `reconfigurable`. It shows a real `RemoteViews` preview at the widget's current size, then:

| Row | Values / behavior |
|---|---|
| Countdown | Dropdown of events; “No countdowns yet” when empty; choosing an event with no time drops Time/Date + time details |
| Format | Days, Weeks, Hours, Minutes, Months; changing format prunes invalid extras and D– |
| Prefix | Unit, None, In, D– (D– only for Days) |
| Title | On / Off |
| Details | None, Date, Month, Time, Date + time; time options disabled without an event time; hint shown |
| Extras | Inline W D H M S toggles; 3/3, 1/1 or 0/3 cap; primary unit and maxed units dimmed; selected = ink + underline; unavailable = 40% |
| Placement | Right/Corner on wide, Right/Below on large; hidden on 2×2; disabled when extras are empty |
| Background | None, Frost, Paper |
| Alignment | Left, Center, Right |
| Text size | S, M, L |
| Actions | Cancel / Save |

Config state uses `rememberSaveable` with a `listSaver`, so rotation/theme recreation does not discard edits. On a 2×2 with extras, the details line is replaced (`Hidden by extras`), and the single extra follows the hero’s alignment.

### 5.6 Pin flow

`MainActivity.requestWidgetPin(countdownId)` stores a pending pin, builds a 250×110 Frost preview for the pin sheet, and calls `AppWidgetManager.requestPinAppWidget`. If the launcher does not support pinning, a Toast explains the manual route. The pin sheet’s preview is still the 250×110 baseline; the placed widget uses the current/max size.

### 5.7 Component inventory

| Component | Role |
|---|---|
| `Hairline` | 1 dp separator |
| `TextAction` | Text button; 48 dp minimum target, 120 ms alpha press |
| `PrimaryButton` | 52 dp, 14 dp radius, 0.985 press, VIRTUAL_KEY haptic |
| `ModalTopBar` | 56 dp Cancel / title / Save; Save uses CONFIRM haptic |
| `BackButton` | 48 dp target, 24 dp chevron |
| `PlusButton` | 48 dp target, 19 dp glyph |
| `Chevron` | 48 dp target, 18 dp glyph |
| `QuietClickable` | Fill press, no ripple, 140 ms |
| `SectionLabel` | 11 sp uppercase tracked label |
| `UnderlineOptions` | Radio semantics, 48 dp minimum width, 1 dp underline at glyph width |
| `ToneSwatches` | 44 dp target, 16 dp dot, ring |
| `DayCount` | Baseline number + suffix |
| `MonthCalendar` | 100-year pager, six-week grid |
| `Appear` | 320 ms fade + 6 dp rise; reduced-motion aware |
| `ExtrasInline` | W D H M S toggles, 48 dp, checked state |

---

## 6. Design system

### 6.1 Color

| Token | Light | Dark | Use |
|---|---|---|---|
| background | `#F7F6F2` | `#0C0C0B` | App and form background |
| surface | `#FCFBF8` | `#161615` | Dialogs, menus, cards that must lift |
| raised | `#FFFFFF` | `#1D1D1C` | Raised surface |
| text | `#171714` | `#F3F2ED` | Titles, numerals, body |
| secondary | `#5B5852` | `#ABA7A0` | Nav, supporting copy |
| tertiary | `#66625A` | `#95918A` | Dates, captions, placeholders |
| hairline | 10% ink | 12% white | Decorative rules |
| fill | 6% ink | 8% white | Pressed rows |
| danger | `#A64533` | `#D98674` | Delete |
| accent | ink | ink | Default action text |

Accent tones (light/dark): Ink, Slate, Moss, Clay, Ocean, Plum. A tone is used on the unit suffix/prefix, the selected calendar day (10% tint), and the selected swatch. It never fills a button or a whole count, and never exceeds one hue per screen.

### 6.2 Type

Family: Inter and Inter Display, six bundled TTFs; all numerals use `tnum`; `includeFontPadding = false`; negative tracking on display sizes.

| Role | Size / line | Weight | Use |
|---|---|---|---|
| wordmark | 30/34 | 600 | “Until” |
| heroNumber | 80/84 | 500 | Detail count |
| heroUnit | 18/24 | 500 | “days” |
| heroTitle | 30/36 | 500 | Large headings |
| field | 34/40 | 500 | Event title field |
| rowTitle | 17/22 | 500 | Event name |
| rowNumber | 24/28 | 500 | Home count |
| rowMeta | 12.5/16 | 400 | Date under name |
| body | 15/21 | 400 | Copy |
| action | 14/18 | 500 | Back, Edit, Cancel, Save |
| option | 13/18 | 400 | Menu options |
| eyebrow | 11/15 | 500 | Uppercase labels, +0.13 em |
| calendarMonth | 16/22 | 500 | Month header |
| calendarDay | 14/18 | 400 | Day cell |

Widget type is in dp so the fixed RemoteViews layout stays stable; S/M/L and the 11 dp floor are the accessibility control. Current base sizes: compact 18, square 25, wide 50, large 58, with responsive factors up to 1.45/1.25 and clamps for digit count.

### 6.3 Spacing, radii, elevation

- 4 dp base grid, 8 dp rhythm; 24 dp screen margins; max content 560 dp.
- Home rows 84 dp minimum + 12 dp vertical padding; header 14 dp top; list gap 38 dp.
- Config rows 58 dp; label column 94 dp.
- Buttons 52 dp; top bar 56 dp; targets 48 dp minimum; calendar cells 44 dp (a deliberate 320 dp exception).
- Radii 8, 14, 16, 20, circle. Widget corners come from the system radius on Android 12+; 16 dp fallback. Elevation 0 everywhere; no shadows.

### 6.4 Motion

| Behavior | Duration | Easing |
|---|---|---|
| Screen push/pop | 320 ms | slide width/10–14 + fade 240/180 |
| Entrance | 320 ms | cubic-bezier(0.22, 0.61, 0.36, 1), 6 dp rise; 35 ms row stagger |
| Press | 140 ms / 120 ms | fill/scale / alpha |
| Calendar | Compose pager spring | default |

`Appear` checks `ValueAnimator.areAnimatorsEnabled()`; with animators off, duration and delay are 0. Screen transitions follow Compose’s motion scale. There is no looping motion.

### 6.5 Haptics

`Haptics.kt` uses platform primitives only, no `VIBRATE` permission:

- `VIRTUAL_KEY` on primary buttons and config apply.
- `CONFIRM` on modal Save (API 30+; VIRTUAL_KEY below).
- `REJECT`/LONG_PRESS is defined for future invalid actions.
- Widgets cannot vibrate; confirmation happens in-app after launch.

### 6.6 Iconography, fonts, dark mode

- Launcher icon: adaptive `U.` mark on paper, Clay dot; `ic_launcher`/`ic_launcher_round`; no monochrome layer yet.
- Fonts: Inter Regular/Medium/SemiBold, Inter Display Regular/Medium/SemiBold; OFL licence in assets.
- System light/dark only; no in-app appearance toggle. No pure black/white text.
- Paper/ink palette is fixed; Material You dynamic color is deliberately not used.

---

## 7. Widget system

### 7.1 Widget families / buckets

Android has no WidgetKit families. The provider declares a resizable 4×2 target and the renderer classifies the actual box:

| Bucket | Trigger | Layout | Base numeral | Padding | Extras |
|---|---|---|---|---|---|
| Compact | height < 90 dp | `widget_compact.xml` | 18 dp | 12 / 5 | none |
| Square | width < 200 dp | `widget_square.xml` | 25 dp ×1.18 (≈30) | 12 | 1 |
| Wide | width ≥ 200 and height < width × 0.85 | `widget_wide.xml` | 50 dp ×1.45 | 20 / 12 | 3 |
| Large | everything else | `widget_large.xml` | 58 dp ×1.25 | 24 / 20 | 3 |

A 4×2 on a 5×4 launcher is about **361×217 dp** and uses the wide layout, not the large one. The renderer reads `MAX_WIDTH/HEIGHT` with a min fallback, so a 4×2 no longer renders 50 dp in a 361 dp card. Real launcher sizes vary; the design uses ranges, not fixed families.

### 7.2 Content rules

- Title optional; default on.
- Primary unit: Days / Weeks / Hours / Minutes / Months.
- Prefix: Unit / None / In / D– (D– only for Days).
- Details: None / Date / Month / Time / Date + time; time requires an event time.
- Extras: Weeks, Days, Hours, Minutes, Seconds; primary unit excluded; caps 3 (wide/large), 1 (square), 0 (compact); hidden when the event is past.
- Seconds is a live residual `H:MM:SS` `Chronometer`, not total seconds and not a wall clock. The scheduler rebases it at the event’s time of day as well as midnight.
- Extras placement: Right rail (wide/large), Corner split footer (wide; square when extras), Below row (large). Square corners follow the hero alignment; large Corner degrades to Right.
- Backgrounds: None (transparent), Frost, Paper. Frost is 72% white / 72% black on Android 12+; Paper is opaque. No Frost accent, no faint text on Frost.
- Alignment: Start / Center / End; Corner split footer pins date left, extras right on wide.
- Text size: S = 0.9×, M = 1.0×, L = 1.10×; combined with the responsive size.
- Empty widget: `UNTIL / — / TAP TO CHOOSE`; tap opens the widget’s config. No auto-retarget.
- Tap: bound widget opens the event detail; empty widget opens config.

### 7.3 Widget configuration and picker

- `minWidth=250 dp`, `minHeight=110 dp`, `minResizeWidth=110 dp`, `minResizeHeight=50 dp`, targetCell 4×2, resize horizontal/vertical, `updatePeriodMillis=0`.
- `configure=WidgetConfigActivity`, `reconfigurable|configuration_optional`, `previewLayout=widget_preview`, `previewImage=widget_preview_image` (640×320).
- The config preview uses the current/max size, capped to the screen width minus 48 dp and 360 dp height; it is a real RemoteViews tree, not a mock.
- The pin sheet preview is still **250×110**, a known mismatch with the placed card.

### 7.4 Widget refresh and battery

| Trigger | Action |
|---|---|
| Provider `onUpdate` | Re-render all widgets; schedule |
| Resize / options | Re-render that widget |
| Restore / delete / enable / disable | Re-render or cancel |
| Midnight alarm | Re-render; schedule |
| `DATE_CHANGED`, `TIME_SET`, `TIMEZONE_CHANGED`, `MY_PACKAGE_REPLACED` | Re-render; schedule |
| Boot | Re-render; schedule |
| App launch / resume / save / delete | Re-render; schedule |
| Pending pin | Bind a newly placed unconfigured widget (120 s TTL) |

Scheduler: `setAndAllowWhileIdle`; minute cadence if any widget shows Minutes, else 5-minute cadence if any shows Hours, else the earlier of next midnight (+15 s) and the next seconds rebase. No exact alarms, no foreground service, no per-second wakeups. Doze can delay alarms; the next broadcast/self-heal recomputes from event data. `Chronometer` supplies live seconds without updates.

---

## 8. Countdown semantics

- Days: `ChronoUnit.DAYS.between(today, date)`, civil-date based; DST-safe.
- Weeks/months: whole units; a future date that would floor to 0 reads 1; today is 0; past dates keep their signed value.
- Hours/minutes: duration to the event time if set, otherwise the end of the event day.
- Seconds: residual within the current 24-hour cycle, modulo 86,400,000 ms; used only by the live clock.
- Formatting: long date in the app, short date on 2×2, uppercase widget dates with +8–10% tracking; a missing time removes time details and disables time/hour/minute precision.
- Sort: upcoming soonest first, then past most recent first.
- Past: home rows and widget suffixes read “ago”; detail uses “since”.

---

## 9. Privacy, security, and permissions

### 9.1 Data posture

- **No network permission.** The app cannot send data off-device.
- No account, backend, sync, analytics, ads, crash reporting, or third-party SDKs that collect data.
- Countdowns and widget settings are local `SharedPreferences`; the OS sandbox is the boundary.
- `allowBackup=true`; Android cloud backup/device transfer may copy app data if the user has it enabled. The app does not receive the backup. Privacy policy discloses this.

### 9.2 Permissions and components

| Item | Detail |
|---|---|
| `RECEIVE_BOOT_COMPLETED` | Only permission; restores widget schedules after reboot |
| `MainActivity` | Launcher, `singleTop`, exported |
| `WidgetConfigActivity` | `APPWIDGET_CONFIGURE`, exported, excluded from recents |
| `CountdownWidgetProvider` | Exported `AppWidgetProvider`; system actions |
| `BootReceiver` | Not exported; boot and package-replaced |
| PendingIntent | `FLAG_IMMUTABLE` |

No `INTERNET`, location, contacts, calendar, camera, microphone, storage, `VIBRATE`, exact-alarm, foreground-service, or notification permissions.

### 9.3 Secrets

- The Play upload keystore is at `~/keystores/until-upload.jks`, outside the repo; `keystore.properties` is gitignored.
- Upload certificate SHA-256: `03:A2:83:BF:B6:FE:27:F1:7A:5B:ED:09:71:39:95:FA:BF:6C:D7:61:7B:A0:06:6A:2E:38:DF:2C:0D:1E:EF:A5`.
- The public certificate is `play/upload-certificate.pem`; the credential file is `~/keystores/until-upload.credentials.txt`.
- The upload key is separate from the app signing key; Play App Signing will re-sign distribution builds.

### 9.4 Privacy policy

Published at <https://aryankinha.github.io/Until/privacy.html> (HTTP 200, GitHub Pages from `/docs`). It states no collection/sharing, local storage, Android backup/device-transfer behavior, deletion paths, children, permissions, and contact by email (`aryankinha2@gmail.com`) or GitHub issues. Store support email: `aryankinha2@gmail.com`.

---

## 10. Accessibility

### 10.1 Fixed in this pass

- 48 dp minimum hit width for text actions and underline options; underline stays glyph-width.
- Home rows grow with font scale (verified at 2.0); no overlap.
- Empty widget is actionable and labelled; widget children are hidden from TalkBack, root summary remains.
- Extras expose checked/unchecked state and the cap.
- Widget type floor 11 dp; no 6/7/8 sp text.
- Reduced motion gates the entrance.
- Past rows read “ago” instead of color-only difference.
- Frost contrast raised to 72%; faint raised to 65%; no faint/accent on Frost.
- Saved config survives rotation; no silent loss.
- Detail eyebrow tracking fixed.

### 10.2 Open

- ~50 strings are hardcoded in Kotlin; only `app_name` and `widget_description` are resources.
- RTL: back chevron, push direction, “Left/Right” labels, and hardcoded date patterns are not mirrored/localized.
- Calendar day cells are 44 dp high / ~39 dp wide at 320 dp (a documented exception to 48 dp).
- 2×1 exact count-only layout / 40–56 dp steps are deferred.
- Selected-day 10% tint is low contrast on its own; the numeral accent carries the meaning.
- No instrumentation UI tests or TalkBack regression suite.

---

## 11. Performance and battery

- 27 main Kotlin files (~4,600 lines), 3 test files, 1 debug-only lab file; 5 widget layouts; Compose BOM 2025.10.01; only core-ktx, activity-compose, lifecycle-runtime-compose, Compose UI/foundation/material3, JUnit.
- AAB 8.2 MB; APK 8.6 MB; no native libs beyond `androidx.graphics.path`; 16 KB page-size alignment verified on the APK.
- `updatePeriodMillis=0`; no continuous work; one allow-while-idle alarm; `Chronometer` for seconds; no per-second RemoteViews updates.
- Widget update receiver is short; no network, images, collections, or foreground service.
- No baseline profile, no R8/minify (`isMinifyEnabled=false`), no macrobenchmark. Cold start and low-end performance are not yet measured.
- Compose recomposition is localized; no obvious long lists (the home list is a `LazyColumn`).

---

## 12. Build, release, and signing

### 12.1 Toolchain

| Item | Value |
|---|---|
| Kotlin | 2.2.21 |
| AGP | 8.13.2 |
| Gradle | 8.14.3 |
| Java | 17 |
| compileSdk / targetSdk | 36 |
| minSdk | 26 |
| Compose BOM | 2025.10.01 |
| Application id | `com.untilstudio.until` |
| Version | 1.3.1 (6) |

### 12.2 Commands

```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/zulu-17.jdk/Contents/Home
./gradlew assembleDebug
./gradlew testDebugUnitTest lintDebug
./gradlew bundleRelease
# app/build/outputs/bundle/release/app-release.aab
```

### 12.3 Artifacts

| Artifact | Size | Status |
|---|---|---|
| `Until-1.3.1.aab` | 8.2 MB | signed with upload key; current Play-readiness build |
| `Until-1.3.1.apk` | 8.6 MB | sideload/test; signed with upload key |
| `play/icon-512.png` | 512×512 | Play icon |
| `play/feature-1024x500.png` | 1024×500 | feature graphic |
| `play/screenshots/01–06` | 1080×2400 | 1.3.1 phone screenshots, 24-bit RGB PNG no alpha (home, detail, widget settings, dark home, privacy, privacy contact) |

The GitHub release has no 1.3.1 assets yet; use the root AAB/APK. The 1.2.1 release predates the design pass. Re-upload before distribution. The **Play screenshot set** now comes from the 1.3.1 build.

### 12.4 Play readiness

| Item | Status |
|---|---|
| Package name | `com.untilstudio.until` (permanent) |
| Target API 36 | compliant with the Aug 2026 requirement |
| AAB + Play App Signing | `Until-1.3.1.aab` signed with upload key; console enrollment pending |
| 16 KB alignment | verified on APK |
| Privacy policy | live online and inside the app (Home → Privacy) |
| Data safety | no data collected/shared; answers in `play/data-safety.md` |
| Content rating | Everyone / 13+; answers in `play/content-rating.md` |
| Ads / login | none / none |
| DSA trader | non-trader (free personal app) |
| Support email | `aryankinha2@gmail.com` |
| Account | personal account logged in; check identity/device verification and Android developer verification before upload |
| Closed test | 12 testers × 14 continuous days, not started |
| Production access | not applied |
| Published | **no** |

The personal-account rule applies to accounts created after 13 Nov 2023: a closed test with at least 12 opted-in testers for 14 continuous days, then a production-access application (review usually ≤7 days), then first production review (typically 1–7 days). The phone currently has the debug-signed **1.2 (3)**; the Play build will have a different signature, so the phone must be uninstalled before installing from Play.

---

## 13. Testing and QA

### 13.1 Automated

- `testDebugUnitTest`: **14 tests**, all passing: 10 in `DaysTest.kt`, 2 preset-mapping tests, 2 geometry tests (real sizes and boundaries).
  1. Calendar days across month boundaries.
  2. DST unaffected.
  3. Upcoming/today/past formatting.
  4. Hours/minutes to a timed event.
  5. Widget details with missing time.
  6. Weeks/secondary metrics/live residual.
  7. Prefix + number parts.
  8. Sort order (upcoming soonest, past most recent).
  9. Future weeks/months never read zero; past signed; timed Today keeps counting.
  10. Presets keep event/unit/background, clear extras, match only their composition.
  11. Real launcher boxes choose compact/square/wide/large; 89/90/150 dp and 199/200 dp boundaries are stable.
- `lintDebug`: passes with **0 errors**; warnings remain.
- `assembleDebug`, `assembleRelease`, `bundleRelease`: pass.
- No instrumentation/UI tests, no screenshot regression suite, no CI workflow.

### 13.2 Manual

- Pixel 8 API 36 emulator, 1080×2400, 420 dpi: light/dark, 1.0/2.0 font scale, 320 dp, resize, pin, empty widget, config extras, midnight/minute semantics.
- OnePlus CPH2585, Android 16, 1080×2376, 480 dpi: v1.2 sideload and home widget; 1.3.1 not installed on the phone.
- Screenshots: `artifacts/audit/`, `artifacts/store-*`, `artifacts/phone/`.

---

## 14. Known issues and technical debt

| Severity | Issue | Status / next |
|---|---|---|
| P1 (release) | GitHub v1.2.1 release assets predate the design pass | Re-upload current AAB/APK |
| P1 (release) | Phone still on debug-signed 1.2 | Uninstall before Play; accept data loss/backup |
| P2 | Placement can show no selected option after a resize | Normalize/write back on bucket change |
| P2 | Tall resizes (2×4) fall into the square layout | Add a tall bucket |
| P2 | Config preview stage uses a gradient, not a flat stage | Align with design system |
| P2 | ~50 hardcoded strings; date order not localized | Extract + localized skeletons (deferred) |
| P2 | Config rows/top bar can crowd at 2.0 on 320 dp | Deferred; use `heightIn`/wrap |
| P2 | RTL: chevron/push and Start/End labels fixed; strings/date formatting remain English/LTR | Extract strings + localized dates |
| P2 | Edit auto-focus can steal TalkBack focus on first launch | Gate auto-focus on accessibility/touch mode |
| P2 | Selected-day 10% tint is low contrast on its own | Add a ring or rely on numeral accent consciously |
| P2 | Calendar cells 44 dp / ~39 dp at 320 dp | 48 dp at ≥360; documented exception |
| P2 | Extras “Months” no smaller-extra rule | Deferred product decision |
| P3 | No baseline profile, no minify, no benchmark | Add profile + R8 after QA |
| P3 | `screenTitle`/`heroPrefix` unused; docs drift partly remains | Delete dead tokens |
| P3 | No instrumentation/UI tests or CI | Add Compose UI tests + GitHub Actions |
| P3 | Lint warnings | Triage; no errors |
| P3 | Launcher icon has no monochrome layer / manifest roundIcon | Add monochrome + roundIcon |

---

## 15. Roadmap

### Highest value

1. **Date kinds** — Since / Every year / memorial, with a safe rollover sequence.
2. **Export/import** — SAF JSON; local-first needs a trust exit.
3. **Localization and RTL** — strings, plurals, localized date skeletons, calendar 48 dp.
4. **Widget platform** — tall bucket, `SizeF` map, generated `setWidgetPreview`, complete resize metadata.
5. **CI and instrumentation** — Compose UI tests, screenshot regression, baseline profile, R8.

### Then

6. String resources, plurals, localized date skeletons, RTL.
7. Calendar 48 dp at ≥360 dp.
8. `RemoteViews(Map<SizeF,…>)`, complete resize metadata, launcher matrix.
9. One-level undo / reset to preset.
10. Baseline profile, R8, macrobenchmark, CI + Compose UI tests.

### Deliberately not building

Accounts, sync, cloud, notifications/alarms, recurring events, calendar import, weather, habits, live wallpapers, theme marketplace, icon packs, ads, paywall, slot limits, widget collections, AI.

---

## 16. File map

### 16.1 Kotlin (24 files, ~4,223 lines)

| File | Role |
|---|---|
| `MainActivity.kt` | Edge-to-edge host, pin flow, widget refresh |
| `UntilApplication.kt` | App startup refresh |
| `data/Countdown.kt` | Countdown model |
| `data/CountdownStore.kt` | SharedPreferences JSON store |
| `data/AppRepository.kt` | Save/delete + widget refresh |
| `data/DisplayOptions.kt` | Units, affix, details, extras, placement |
| `data/WidgetSettings.kt` | Per-widget settings |
| `data/WidgetStore.kt` | Widget settings/pending pin store |
| `domain/Days.kt` | Date math, formatting, amounts, residual |
| `ui/UntilApp.kt` | Saveable screen stack + transitions |
| `ui/HomeScreen.kt` | List, empty state, header |
| `ui/DetailScreen.kt` | Hero detail, delete dialog |
| `ui/EditScreen.kt` | Create/edit form, calendar, time, accent |
| `ui/Appear.kt` | Entrance motion |
| `ui/Haptics.kt` | Platform haptic vocabulary |
| `ui/Time.kt` | `rememberToday` |
| `ui/theme/Theme.kt` | Colors, tones, type scale, M3 bridge |
| `ui/components/Components.kt` | Shared UI primitives |
| `ui/components/MonthCalendar.kt` | 100-year calendar pager |
| `widget/WidgetRenderer.kt` | RemoteViews renderer, sizing, empty state |
| `widget/WidgetConfigActivity.kt` | Live widget config |
| `widget/WidgetScheduler.kt` | Alarm cadence |
| `widget/CountdownWidgetProvider.kt` | AppWidgetProvider |
| `widget/BootReceiver.kt` | Boot/package refresh |

### 16.2 Resources

- `res/layout/`: `widget_compact`, `widget_square`, `widget_wide`, `widget_large`, `widget_preview`.
- `res/drawable/` + `drawable-night/`: Frost/Paper fallback; `drawable-v31` + `drawable-night-v31` system-radius variants; `drawable-nodpi/widget_preview_image.png`.
- `res/font/`: six Inter/Inter Display TTFs.
- `res/values/`: colors, theme; `values-night/`: colors, theme.
- `res/xml/`: widget provider info, backup rules, data extraction.
- `res/mipmap-*`: adaptive/legacy/round launcher icons.

### 16.3 Documentation

| File | Contents |
|---|---|
| `docs/01-design-research.md` | Initial research |
| `docs/02-visual-system.md` | Visual intent (partly drifted) |
| `docs/03-review.md` / `04-review-resolution.md` / `05-final-qa.md` | v1.1 reviews |
| `docs/07-secondary-metrics-design.md` | Extras design + shipped deltas |
| `docs/ux-audit.md` | Merged current-state audit, P1–P3 |
| `docs/research-brief.md` | Apple/Android/competitive synthesis |
| `docs/design-system.md` | Target system, tokens, shipped deltas |
| `docs/ux-flows.md` | Journey maps, before/after flows |
| `docs/audit/01-codebase.md` | Codebase/UI audit |
| `docs/audit/02-apple.md` | Apple HIG/WidgetKit rulebook |
| `docs/audit/03-android.md` | Android platform rulebook |
| `docs/audit/04-competitive.md` | Competitive research |
| `docs/audit/07-accessibility.md` | Accessibility checklist |
| `docs/changelog-and-next-steps.md` | Design pass changelog + top 10 |
| `docs/privacy.html` | Published privacy policy |
| `docs/UNTIL-SYSTEM-REPORT.md` | This report |

### 16.4 Play / release

- `play/listing.md` — title, short/full description, category, contact, privacy URL.
- `play/data-safety.md` — no collection/sharing.
- `play/content-rating.md` — Everyone/13+, declarations.
- `play/SIGNING.md` — upload key, AAB, Play App Signing, phone signature.
- `play/PLAY_CHECKLIST.md` — owner-side steps.
- `play/icon-512.png`, `play/feature-1024x500.png`, `play/screenshots/`.
- `play/upload-certificate.pem`; `keystore.properties.example`; `.gitignore` protects the key.
- `Until-1.3.1.aab`, `Until-1.3.1.apk`; the GitHub release still holds 1.2.1 artifacts.

---

## 17. Operational notes

- **Signing:** release builds use `keystore.properties`; without it they fall back to debug and log a warning. Never distribute a debug-signed build.
- **Play App Signing:** enroll on the first console upload; the upload key is separate from the app signing key. Back up `~/keystores/until-upload.jks` and credentials.
- **Phone migration:** the Play build is re-signed; uninstall the sideloaded app first. Local countdowns may be lost; Android backup may restore them.
- **Scheduler:** allow-while-idle is inexact; Doze may delay minute/hour updates. Values are recomputed, so they self-heal.
- **Privacy:** no network permission; if that ever changes, update the privacy policy and Data safety before shipping.
- **Report freshness:** refresh this document after any version bump, Play upload, or architecture change.

---

## 18. Bottom line

Until is a small, coherent, local-first product with a distinctive visual language and a genuinely useful widget. The 1.3.1 pass adds the in-app privacy policy, compliant Play screenshots, and updated release assets. The remaining work is operational (Play account, closed test, production rollout) and the disclosed roadmap. The codebase is lean enough to keep improving without a rewrite: 27 main Kotlin files, five widget layouts, three test files (14 tests), no network, no analytics, no debt-heavy abstractions.
