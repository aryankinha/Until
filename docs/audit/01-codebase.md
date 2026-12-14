# Until 1.2.1 — Codebase & UI Audit

Read: all 26 Kotlin files, 4 widget layouts, drawables, theme/resources, six design docs. Live pass: Pixel 8 API 36 emulator, 1080×2400, 420 dpi (411×914 dp), light/dark, font scale 1.0/1.3, 320 dp. No app code changed. 23 captures in `artifacts/audit/`; `artifacts/store-*`/`v12b-*` reused for states no longer reproducible. Paths relative to `app/src/main/java/com/untilstudio/until/` unless prefixed `res/`.

## 1. Screen map

No Navigation-Compose. `UntilApp.kt:31-95` holds a saveable `mutableStateListOf<Screen>` with `Home`, `Detail(id)`, `Edit(id?)`; depth drives a 320 ms slide/fade and `BackHandler` pops. A widget tap arrives as `EXTRA_COUNTDOWN_ID` and rebuilds Home→Detail (`:83-91`). Widget config is a separate exported activity.

| Screen | Implementation | Purpose | Screenshot |
|---|---|---|---|
| Home list | `HomeScreen.kt:42` | Date, wordmark, add, 84 dp rows, widget link | `artifacts/store-home-light.png`; `artifacts/audit/13-home-dark-font130.png` |
| Home empty | `HomeScreen.kt:163` | Centred heading + CTA | `artifacts/audit/01-home-empty-light.png`; `artifacts/audit/25-home-empty2-dark.png` |
| Detail | `DetailScreen.kt:46` | Hero count, long date/time, pinned actions, delete | `artifacts/store-detail-light.png`; `artifacts/audit/05-detail-dark.png`; `artifacts/audit/16-detail-dark-320-font130.png` |
| Create/Edit | `EditScreen.kt:61` | Title, six-week calendar, optional time, accent | `artifacts/audit/02-edit-new-light.png`; `artifacts/audit/07-edit-dark.png`; `artifacts/audit/17-edit-dark-320-font130.png` |
| Delete dialog | `DetailScreen.kt:172` | Destructive confirmation | `artifacts/audit/18-delete-dialog-dark.png` |
| Widget config | `WidgetConfigActivity.kt:85` (`APPWIDGET_CONFIGURE`, reconfigurable) | Live preview + 11 rows | `artifacts/store-config-light.png`; `artifacts/audit/11-widget-config-dark.png`, `artifacts/audit/12-widget-config-dark-bottom.png` |
| Pin sheet | `MainActivity.kt:61` | Place 4×2 widget | `artifacts/audit/08-pin-sheet-dark.png`; `artifacts/audit/09-launcher-widget-dark.png` |
| Widget | `WidgetRenderer.kt:112` → 4 layouts | Counts at four sizes | `artifacts/audit/09-launcher-widget-dark.png`; empty `artifacts/audit/23-widget-empty-dark.png`; 4×4 `artifacts/v12b-large-right.png` |
| Debug lab | `app/src/debug/java/com/untilstudio/until/WidgetLabActivity.kt:51` (debug only) | All sizes over a wallpaper | `artifacts/v11-lab.png` |

## 2. Component inventory

| Primitive (file:line) | Spec / use |
|---|---|
| `Hairline` `ui/components/Components.kt:56` | 1 dp token rule; home/detail/config |
| `TextAction` `:66` | 14/18; 4 dp h + 15 dp v padding; 120 ms alpha |
| `PrimaryButton` `:102` | 52 dp, 14 dp radius, 0.985 press |
| `ModalTopBar` `:141` | 56 dp; Cancel/Save 48; centred title |
| `BackButton` `:177` | 48 dp target; 24 dp chevron, 1.6 dp |
| `PlusButton` `:214` | 48 dp; 19 dp glyph, 1.5 dp |
| `Chevron` `:252` | 48 dp; 18 dp glyph; 40% disabled |
| `QuietClickable` `:300` | `fill` press, no ripple, 140 ms |
| `SectionLabel` `:331` | 10 sp uppercase eyebrow |
| `UnderlineOptions` `:342` | Radio semantics, 48 dp high, intrinsic width, 1 dp underline |
| `ToneSwatches`/`SwatchSlot` `:400`/`:464` | 44×44 target, 16 dp dot, 1 dp ring |
| `DayCount` `:492` | Baseline number + suffix, 5 dp gap |
| `MonthCalendar` `ui/components/MonthCalendar.kt:59` | 100-year pager, 6×44 dp rows, 32 dp circle |
| `DayCell` `:186` | Full-cell target; localized date + "today" |
| `Appear` `ui/Appear.kt:21` | 320 ms fade + 6 dp rise |
| `ConfigRow`/`MenuConfigRow` `WidgetConfigActivity.kt:543`/`:564` | 58 dp, 94 dp label, dropdown |
| `ExtrasInline` `:634` | W D H M S, 48 dp, 1–3 cap |

Widgets: `res/layout/widget_compact.xml` (h<90, 2×1/4×1), `widget_square.xml` (w<200, h≥90 — also 2×3/2×4), `widget_wide.xml` (w≥200, 90≤h<170), `widget_large.xml` (w≥200, h≥170), `widget_preview.xml`; `widget_bg_frost/paper` + night. Path: `WidgetRenderer.build()` → `kindFor()` (`:521`) → text, visibility, gravity, background, tap, description.

## 3. Tokens

### Colour (`ui/theme/Theme.kt:51-83`)

| Token | Light | Dark | CR bg/surf (L · D) |
|---|---|---|---|
| background | `#F7F6F2` | `#0C0C0B` | — |
| surface | `#FCFBF8` | `#161615` | — |
| raised | `#FFFFFF` | `#1D1D1C` | — |
| text | `#171714` | `#F3F2ED` | 16.6/17.4 · 17.5/16.2 |
| secondary | `#5B5852` | `#ABA7A0` | 6.55/6.85 · 8.17/7.56 |
| tertiary | `#6F6B64` | `#8A867E` | 4.90/5.12 · 5.40/4.99 |
| hairline | `#1A171714` 10% | `#1FFFFFFF` 12% | decorative |
| fill | `#0F171714` 6% | `#14FFFFFF` 8% | press |
| accent/onAccent | `#171714`/`#F7F6F2` | `#F3F2ED`/`#0C0C0B` | — |
| danger | `#A64533` | `#D98674` | 5.52/5.76 · 7.09/6.56 |
| wallpaper stage | `#DED8CF`→`#B9BDBB` | `#23262A`→`#0F1112` | preview |

Tones (`:99-104`): Ink `#171714`/`#F3F2ED`, Slate `#46525F`/`#AFBBC7`, Moss `#4E5D40`/`#AFBF9B`, Clay `#8C4B34`/`#D8A28B`, Ocean `#2F5A6E`/`#9DC2D4`, Plum `#5B3E5D`/`#C8ACCA`; fixed = light. All ≥6.1:1 light, ≥8.8:1 dark on bg.

Widget (`res/values/colors.xml`): ink 100%, muted 70%, faint 60%; Frost light `#94FFFFFF` + 8% stroke, night `#4D000000` + `#24FFFFFF`; Paper `#F7F6F2`/`#171716` + 1 dp stroke; radius 16 dp.

### Type (`Theme.kt:113-262`)

| Style | sp/line | Wt | Tracking | Family |
|---|---|---|---|---|
| wordmark | 30/34 | 600 | −0.035 em | Inter Display |
| screenTitle* | 16/22 | 500 | −0.01 em | Inter |
| rowTitle | 17/22 | 500 | −0.015 em | Inter |
| rowMeta | 12.5/16 | 400 | +0.005 em | Inter |
| rowNumber | 24/28 | 500 | −0.04 em `tnum` | Inter Display |
| rowPrefix | 11/14 | 500 | +0.02 em `tnum` | Inter |
| heroNumber | 80/84 | 500 | −0.05 em `tnum` | Inter Display |
| heroPrefix* | 30/36 | 500 | −0.02 em | Inter Display |
| heroUnit | 18/24 | 500 | −0.01 em | Inter |
| heroTitle | 30/36 | 500 | −0.03 em | Inter Display |
| eyebrow | 10/14 | 500 | +0.13 em | Inter |
| field | 34/40 | 500 | −0.035 em | Inter Display |
| body | 15/21 | 400 | −0.005 em | Inter |
| action | 14/18 | 500 | −0.005 em | Inter |
| button | 15/20 | 500 | −0.005 em | Inter |
| option | 13/18 | 400 | 0 | Inter |
| calendarMonth | 16/22 | 500 | −0.015 em | Inter |
| calendarDay | 14/18 | 400 | 0 `tnum` | Inter |

\* unused. Six static TTFs; Inter OFL in assets. Widget dp: label 8.5/10/10/11/12; value 16/24 compact, 25 square, 50 wide, 58 large; suffix 0.32× floored 7.5/9.5/11/12; extras 9/9.5/10; date 9.5/10.

### Spacing, radii, elevation

24 dp margins; max 560 dp; header 14 dp top; header→list 38; row 84; title→meta 5; hero top 48; section 40; field→rule 12; config row 58; label 94; cell 44 high; circle 32; button 52. Radii 8/14/16/20/circle. Menus force tonal and shadow 0; dialog forces tonal 0; no shadow tokens. Off-grid: 5, 6, 9, 10, 14, 22, 28, 30, 38, 58.

### Motion / haptics

| Behaviour | Duration |
|---|---|
| Push/pop | 320 ms slide width/10 in, /14 out + fade 240/180 (`UntilApp.kt:107-112`) |
| Entrance | 320 ms cubic(0.22,0.61,0.36,1), 6 dp rise; 35 ms stagger (`Appear.kt:34`, `HomeScreen.kt:75`) |
| Press | 140 ms fill/scale, 120 ms alpha |
| Calendar | default pager spring |

Easing: entrance `cubic-bezier(0.22, 0.61, 0.36, 1)`; other tweens use Compose's default FastOutSlowIn. No haptics. No explicit reduce-motion branch; Compose tweens follow animator scale, but `Appear`'s 35 ms `delay()` still runs.

## 4. Ranked issues

**No P0** (no crash, corruption or data loss in audited paths).

### P1

**P1.1 — A widget bound to a deleted event is permanently blank.** Evidence: `artifacts/audit/23-widget-empty-dark.png` (4×2 = `UNTIL` + 50 sp dash), `WidgetRenderer.kt:136,138-139`, `:510-519` (stale id never falls back), `:485-495` (tap opens `MainActivity` with no extra), `:497-501` (description says "Tap to add a countdown"). New events do not revive it. Impact: the main surface looks broken and the advertised tap leads nowhere. Fix: keep the no-retarget rule, but open `WidgetConfigActivity` with the widget id on tap, label `TAP TO CHOOSE`, and update the description; optionally clear the binding.

**P1.2 — Widgets are sized from `MIN_WIDTH/HEIGHT`, so they are under-filled on a real launcher.** Evidence: `WidgetRenderer.kt:90-91,107-108` read only min options; the 4×2 baseline is 250×110 and renders 50 sp type, while the launcher draws ~361×217 dp (`artifacts/audit/09-launcher-widget-dark.png`). `30 d` is ~75 dp of ~321 dp content (~23%); 2–3 digits leave 60–75% empty and ~50 dp above/below. `kindFor()` (`:521-530`) never sees the extra space; the pin preview hardcodes 250×110 (`MainActivity.kt:74`). Impact: the hero numeral reads as a caption on a large card. Fix: read `MAX_WIDTH/HEIGHT`, use a current-size estimate for bucket and numeral, and scale up short counts (4×2: 1–2 digits 72, 3 digits 64, 4–5 56, clamped to width − 4 dp).

**P1.3 — Months/weeks truncate to zero, and Months accepts contradictory extras.** Evidence: `artifacts/audit/21-config-months-dark.png` shows `0 mo` 30 days out; `artifacts/audit/22-config-months-extras-dark.png` shows `0 mo` + `740h`. `Days.kt:77-78` floors `ChronoUnit.WEEKS/MONTHS.between()` (6 days → `0 w`); `WidgetRenderer.kt:170` excludes only the identical unit; `DisplayOptions.kt:57-63` maps no extra to Months. Impact: a future date reads zero, and the two lines imply wildly different distances. Fix: ceiling months/weeks for future dates; rank units and allow only strictly smaller extras (Months → none, per `07-secondary-metrics-design.md`).

**P1.4 — Short text actions and option cells miss the touch minimum.** Evidence: `Components.kt:81-98` uses 4 dp horizontal padding; measured on device: `Edit` 25×17 dp text → ~33×48 dp target; `Save` ~40×48. `UnderlineOptions` (`:357-368`) sets only `heightIn(48.dp)` with intrinsic width: `On` ~21×48, `S` ~12×48, `M` ~16×48, `L` ~11×48. Impact: Save/Edit and every S/M/L / On/Off control is a sub-24 dp-wide tap. Fix: `widthIn(min = 48.dp)` or `minimumInteractiveComponentSize()` per action/option, keeping the underline at glyph width.

### P2

**P2.1 — Config edits are lost on rotation/theme change.** `WidgetConfigActivity.kt:167` uses `remember`, not `rememberSaveable`; recreation re-reads pre-edit values, discarding all 11 settings. `EditScreen.kt:71-76` does this correctly. Fix: a `Saver`/`listSaver` or draft save in `onSaveInstanceState`.

**P2.2 — 2×2 "Date + time" always truncates.** `res/layout/widget_square.xml:126-136` is one line, end-ellipsis; `WidgetRenderer.kt:140-147` passes a short date but appends `" · " + time`. Content is 86 dp; `TUE 12 JAN 2027 · 9:00 AM` at 9.5 dp is ≈115–120 dp. Fix: two-line footer, or omit the time on square.

**P2.3 — Detail eyebrow tracking unit bug.** `DetailScreen.kt:101` sets `letterSpacing = 0.14.sp` (0.014 em at 10 sp) instead of `0.13.em` (`Theme.kt:203`). `KYOTO` in `artifacts/store-detail-light.png` is visibly tighter than `SUNDAY, 13 DECEMBER` in `artifacts/store-home-light.png`. Fix: remove the override.

**P2.4 — Past rows are distinguishable only by grey.** `HomeScreen.kt:107-112` renders `abs(days)` with `"d"` in both directions, colour-only change; `Days.kt:23` is absolute. `artifacts/store-home-light.png` shows `One year in / 134 d` with no "ago". Impact: a past event can read as upcoming. Fix: `134 d ago` for `days < 0`.

**P2.5 — Permanent, non-actionable Details copy.** `WidgetConfigActivity.kt:405-412` always shows "Time details need an event time. Add one in Until." when no time exists, even with Details = Date and inside Until; it adds a full line below an already 58 dp row (`artifacts/audit/11-widget-config-dark.png`, `artifacts/audit/20-format-menu-dark.png`). Fix: show on tapping a disabled Time option, or link to that event's editor; make "Hidden by extras" (`:385-392`) name the extra.

**P2.6 — Extras are checkboxes without checked state.** `WidgetConfigActivity.kt:664-676` uses `QuietClickable(role = Checkbox)` with only `contentDescription`; no `toggleableState`/`selected`. TalkBack cannot report the 1/3 cap. Fix: `Modifier.toggleable(value = isSelected, role = Role.Checkbox)` plus `stateDescription`.

**P2.7 — All UI copy is hardcoded and date order is not localized.** `res/values/strings.xml` has only `app_name` and `widget_description`; ~50 strings live in Kotlin (`HomeScreen.kt:124`, `WidgetConfigActivity.kt:274,407,468,532`). `Days.kt:27-31,42-43` hardcode `"EEEE, d MMMM yyyy"`, so en-US shows `Friday, 2 April 2027` (`store-detail-light.png`). Fix: resources + `ofLocalizedDate(FormatStyle.FULL)` or a locale skeleton.

**P2.8 — Tall resizes fall into the square layout.** `WidgetRenderer.kt:521-530` maps any `w < 200` to square; a 2×4 (110×250) gets three centred lines and ~65 dp empty above/below, despite "Resize … for more room" (`:532`). Fix: a tall bucket (`w < 200 && h ≥ 170`) that raises the numeral, or clamp resize to the four shapes.

**P2.9 — Placement can show no selection after a resize.** `WidgetRenderer.kt:160-167` remaps `BELOW`→`RIGHT` (wide) and `CORNER`→`RIGHT` (large), but config offers only the remapped pair (`WidgetConfigActivity.kt:436-450`), so neither underline is selected while the widget renders Right. Fix: normalize and write back on bucket change, or include the stored value as a disabled selected option.

**P2.10 — Widget extras on Paper are below the stated contrast floor.** `#99171714` over `#F7F6F2` composites to `#71706D` = **4.58:1**, under the 4.9:1 in `docs/02-visual-system.md` §9, used at 9.5 dp for extras (and the date when no extras) (`colors.xml:7`, `widget_square.xml:133`). Fix: 65–68% faint or use muted for extras.

### P3

**P3.1 — Docs and tokens have drifted.** `02-visual-system.md` says dark `#111110`/`#1A1917` (code `#0C0C0B`/`#161615`), 72 sp hero (80), 80 dp rows (84), 64 dp config rows (58), 8 dp widget radius (16), 2 vs 14 dp button radius; `04-review-resolution.md` item 7 claims a night preview layout that does not exist; `screenTitle`/`heroPrefix` are unused (`Theme.kt:122,173`). Fix: regenerate the spec from code and delete dead tokens.

**P3.2 — Motion exceeds the documented three behaviours.** Five durations (320/240/180/140/120) plus a 35 ms stagger and 6 dp rise, versus 240/200, 90/140, 160 and no stagger; no explicit reduce-motion handling for the delay. Fix: three named specs, gate `Appear` on `MotionDurationScale`.

**P3.3 — RTL is declared but not implemented.** `Components.kt:196-207` always points the back chevron left; `WidgetSettings.kt:15-17` hardcodes "Left/Right" while the renderer uses `START/END`; `UntilApp.kt:107-112` always pushes from the right. Fix: mirror via `LocalLayoutDirection`, localize labels, multiply offsets.

**P3.4 — Preview/picker disagree with the shipped default.** `WidgetConfigActivity.kt:216-220` uses a gradient stage (the system forbids gradients); `widget_preview.xml:5,22,40` shows a static "END GAME 168" on Paper while the placed default is Frost. The adaptive icon has no `monochrome` layer and the manifest omits `roundIcon` despite round mipmaps. Fix: flat stage, Frost preview, monochrome/round icon.

## 5. Do not break

- `WidgetStore.get()` defaults and unknown-key tolerance; keys `countdown`, `background`, `align`, `scale`, `color`, `show_title`, `unit`, `affix`, `details`, `extras`, `extras_placement` (`data/WidgetStore.kt:12-35`).
- Pending pin: 120 s TTL, preview extra, unconfigured-id matching (`WidgetStore.kt:70-90`, `WidgetRenderer.kt:73-85`, `MainActivity.kt:61-89`).
- Stale-id rule: never silently retarget a bound widget (`WidgetRenderer.kt:510-519`) — fix P1.1 by action, not adoption.
- Scheduler: minute/hour cadence, seconds rebase, midnight + 15 s, cancel on last widget (`WidgetScheduler.kt:24-110`, provider `onDeleted`).
- Boot/package/date/time/timezone broadcasts (`CountdownWidgetProvider.kt:59-72`, `BootReceiver.kt`).
- Saveable navigation stack and rotation draft (except P2.1); widget intent consumed only on fresh launch (`UntilApp.kt:72-91`, `MainActivity.kt:32-36`).
- Widget tap → bound detail; root content description; calendar day descriptions.
- Civil-date days (DST-safe), end-of-day default for hours/minutes, `sortForDisplay` ordering.
- Extras invariants: off by default, caps 3/1/0, hidden when past, absent on 2×1.
- Four geometries, 16 dp corner, 30% night Frost, Paper/none, theme-aware ink/muted/faint.
- System theme only, no network permission, SharedPreferences storage, backup rules.
- Verified 320 dp/1.3 layouts (`15`–`17`), pin preview, 4×2↔2×2 resize, midnight rollover.
