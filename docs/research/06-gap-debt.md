# 06 — Gap and debt: docs vs code

**Commit:** `c68cf97` · 1.2.1 (4). Code read at HEAD, `testDebugUnitTest` re-run (pass). No app files touched.

**Verdict.** Most of the December pass holds: 19 of 24 headline fixes verified. Five "fixed" claims do not. The report's debt table also omits three P1 findings from `docs/audit/07-accessibility.md`: transparent-widget contrast, widget font scaling, 44 dp targets. The highest-value open work is product and binding integrity, not polish.

## A. Audit items and debt

| Claim | Status | Evidence (file:line) | Impact | Next action |
|---|---|---|---|---|
| P1.1 Empty widget dead end | **Fixed** | `WidgetRenderer.kt:166,518-522,537-541` | No dead end; no auto-retarget | Keep; regression test |
| P1.2 Large widgets under-filled | **Fixed** | `WidgetRenderer.kt:113-137` reads MAX; aspect bucket `:561-571`; 50 × 361/250 ≈ 72 dp | 4×2 fills the card (`artifacts/audit/after-widget-4x2.png`) | Keep; exact clamp deferred |
| P1.3 Weeks/months read 0 | **Fixed** | `Days.kt:89-96` bumps only zero; today stays 0 | 6 d = 1 w, 30 d = 1 mo; 45 d still 1 mo | Add the missing test (`DaysTest.kt:106-120`) |
| P1.4 48 dp targets | **Partial** | TextAction `Components.kt:86`, UnderlineOptions `:371` fixed; swatch `:491` 44 dp; calendar row `MonthCalendar.kt:166` 44 dp; weekday 9 sp `:134` | Report §1's blanket "targets meet 48 dp" is false; a11y P1 #11/#10 open | Swatch 48 dp; calendar 48 at ≥360 |
| P1.5 Type floor, Frost, corners | **Partial** | Runtime 11 dp `WidgetRenderer.kt:443-475`; v31 radius `drawable-v31/widget_bg_frost.xml:5`; XML still 6/7/8/9.5 sp (`widget_compact.xml:48,72`) | Correct on device; static layouts stay sub-floor | Raise XML placeholders or delete |
| P2.1 Config lost on rotation | **Fixed** | `WidgetConfigActivity.kt:162-195` listSaver, `:209-211` | Settings survive; only dropdown open state is `remember` `:212` | Keep |
| P2.2 2×2 Date + time truncates | **Missing — falsely claimed fixed** | `widget_square.xml:129-131` still `maxLines="1"`, `ellipsize="end"` | Reference 2×2 still truncates; changelog:28 and design-system §11 say it wraps | Two-line footer or drop the time |
| P2.3 Eyebrow tracking | **Fixed** | `DetailScreen.kt:99-105` no `letterSpacing` override | Token wins | Keep |
| P2.4 Past rows use colour only | **Fixed** | `HomeScreen.kt:110` "d ago"; `WidgetRenderer.kt:547-548` | Direction is textual | Keep |
| P2.5 Details hint / "Hidden by extras" | **Missing** | `WidgetConfigActivity.kt:459-466` permanent hint; `:439-446` names no extra | Extra line under a 58 dp row; unclear what hid the date | Show on disabled tap; name the extra |
| P2.6 Extras TalkBack state | **Partial** | `WidgetConfigActivity.kt:728-732` sets `toggleableState` + "Selected"; no "1 of 3" | State readable; cap is visual only, contrary to report §10.1 | Put the cap in `stateDescription` |
| P2.7 Strings and date order | **Missing** | `values/strings.xml` has 2 entries; `Days.kt:27-43` hardcodes order | ~60 literals; en-US order everywhere | Extract; localized skeletons |
| P2.7b RTL | **Missing** | Back chevron fixed left `Components.kt:204-220`; push `UntilApp.kt:107-112`; "Left/Right" labels | `supportsRtl` is declared, not honoured | Mirror by layout direction |
| P2.8 Tall 2×4 falls into square | **Missing** | `WidgetRenderer.kt:566` `w < 200 → SQUARE` regardless of height | 2×4 wastes ~65 dp top/bottom | Add a tall bucket or clamp resize |
| P2.9 Placement shows no selection | **Missing** | Remap `WidgetRenderer.kt:178-185`; config offers only `WidgetConfigActivity.kt:490-494` | After large↔wide resize neither underline is selected while it renders Right | Normalize on bucket change |
| P2.10 Paper extras contrast | **Fixed** | `values/colors.xml:6` faint 65% | 5.41:1 on Paper | Keep |
| Haptics + reduced motion | **Fixed** | `Components.kt:133,179`; `Appear.kt:28-39` | Save/primary haptics; zero-duration gate | Keep |
| Preview stage gradient | **Partial** | Static preview is Frost `widget_preview.xml:5`; stage still a gradient `WidgetConfigActivity.kt:270-274` | Picker misrepresents a 72% translucent surface | Flat stage per design-system §6 |
| Pin preview 250×110 | **Missing** | `MainActivity.kt:74` | Sheet shows a 2.27:1 composition; placed 4×2 is ~1.66:1 | Build at current/max size |
| Pin confirmation | **Missing** | `MainActivity.kt:77-81` passes a null success callback | No "Placed" state; cancel leaves a 120 s pending pin | Add callback + placed confirmation |
| Delete dialog names widgets | **Missing** | `DetailScreen.kt:184` says only "cannot be undone" | One delete can blank several widgets with no warning | Count bound widgets; offer rebind |
| Config rows/top bar at 2.0/320 | **Missing** | Fixed 58 dp `WidgetConfigActivity.kt:597-601`; fixed 56 dp `Components.kt:158-162` | Label + control collide; Cancel/title/Save crowd | `heightIn`, label above control at ≥1.3 |
| Edit auto-focus steals TalkBack | **Missing** | `EditScreen.kt:85-87` requests focus unconditionally | Screen reader lands in the keyboard, not the header | Gate on a11y service / touch mode |
| Selected-day / today cues | **Missing** | `MonthCalendar.kt:215,217` = 12% tint / 22% ring; weekday 9 sp | State is near-invisible (1.19:1); report says 10% tint | Ring or dot ≥3:1; full weekday names |
| Calendar 44 dp | **Missing** | `MonthCalendar.kt:166`; 320 dp → ~39 dp wide | Below 48 dp; documented exception, still a fail | 48 dp at ≥360 |
| Months + smaller extras | **Missing** | `DisplayOptions.kt:57-63` has no MONTHS extra; `WidgetRenderer.kt:186-190` filters only the identical unit | `1 mo` + `740h` contradiction remains | Rank units; allow only smaller extras |
| Exact 40/48/56 steps, 2×1 count-only | **Missing** | `WidgetRenderer.kt:414-421` 18/24/25/50/58 | Interim curve, not the documented spec | Needs launcher matrix + clamp |
| P3 Baseline profile / minify | **Missing** | `app/build.gradle.kts:42`; no `baseline-prof.txt` | Cold start unmeasured, release unshrunk | Add after QA |
| P3 Dead tokens | **Missing** | `Theme.kt:122,173` (0 call sites) | Spec/code drift persists | Delete |
| P3 UI tests / CI | **Missing** | No `app/src/androidTest`, no `.github/` | Every layout regression is manual | Compose tests + Actions |
| P3 Lint warnings | **Not re-run** | Unit tests pass; lint not executed this pass | Unverified, low risk | Run in CI |
| P3 Monochrome / roundIcon | **Missing** | Manifest has no `roundIcon`; `mipmap-anydpi-v26/ic_launcher.xml` no monochrome | Themed icons fall back | Add both |
| `maxResize*` | **Missing** | `countdown_widget_info.xml` has min/target only | Launcher may exceed declared range | Add with `RemoteViews(Map)` later |

### Unlogged debt (not in the report's §14 table)

| Gap | Evidence | Impact |
|---|---|---|
| Transparent widget has no contrast control | `WidgetConfigActivity.kt:520-526` text warning only; no scrim | Ink follows the theme over any wallpaper; a11y P1 #17, omitted from the report |
| Widget ignores system font scale | `WidgetRenderer.kt:443-475` uses DIP; design-system says sp | S/M/L is a private ±10% control, not an accessibility path |
| Detail hero at 2.0 / 320 dp | `DetailScreen.kt:107-112` steps only at 4 digits | 80 sp × 2 exceeds the column |
| Corrupt row wipes the list | `CountdownStore.kt:48-75` all-or-nothing, `getOrDefault(emptyList())` | One bad date drops every countdown; the next write persists it |
| Background default mismatch | `WidgetSettings.kt` FROST; `WidgetBackground.from("")` → TRANSPARENT | A pre-key widget silently loses its surface |
| Seconds rebase needs a bound id | `WidgetScheduler.kt:76-79` filters `countdownId != null` | An auto-bound widget with Seconds sticks at 00:00:00 until midnight |
| Config preselects the first event | `WidgetConfigActivity.kt:119-128` | "TAP TO CHOOSE" opens with a silent choice; Save rebinds |

## B. "Shipped" claims that do not hold

| Claim | Status | Evidence |
|---|---|---|
| `UntilApplication.onCreate()` refreshes widgets (report §3.3) | **False** | `UntilApplication.kt:14-21` only overrides `onConfigurationChanged`; startup refresh is `MainActivity.onResume:55-59` |
| Four-digit hero falls back to 56 sp (report §5.3) | **False** | `DetailScreen.kt:109` is 64 sp |
| 2×2 Date + time wraps (changelog:28, design-system §11) | **False** | `widget_square.xml:129-131` is single-line |
| "Touch targets meet 48 dp" (report §1) | **Overstated** | Swatches 44 dp, calendar rows 44 dp |
| Extras expose "state and the cap" (report §10.1) | **Overstated** | State yes, cap no (`WidgetConfigActivity.kt:730`) |
| Play screenshots are current | **False** | `play/screenshots/01-home.png` (02:05) shows `One year in / 134 d`, before the "ago" fix and the 04:09 build |
| GitHub v1.2.1 assets predate the pass | **Unverified** | Owner/network claim; local AAB/APK are 04:09, 8.2/8.6 MB as stated |
| 8 tests pass; 24 files / 4,223 lines | **Verified** | `testDebugUnitTest` pass; counts match |
| Config preview uses the real box | **Fixed** | `WidgetConfigActivity.kt:215-231`, capped to screen−48 |

**Doc drift:** `docs/run/doc-drift.md:6` calls the system report "current"; §3.3, §5.3 and the 2×2 claim disprove it. `design-system.md` §3.2/§9 says sp while the renderer is dp. `ux-audit.md:34` prescribes a ceiling; `Days.kt:95` only bumps zero, so the changelog is right. Report §6.1 says 10% tint; code is 12%. Night Frost is 72% only in `drawable-night-v31` (pre-31 is 80%).

## C. Do not redo

Verified shipped — repeating these wastes a pass:

1. Empty-widget recovery, config intent, no auto-retarget (`WidgetRenderer.kt:166,518-522`).2. MAX-size box reading, aspect-ratio bucket, 4×2 ≈72 dp (`:113-137,561-571`).
3. System-radius drawables, 72% v31 frost, 65% faint, no accent/faint on Frost.
4. Runtime 11 dp widget floor and 11–20 suffix / 11–16 label clamps.
5. 48 dp hit areas for `TextAction` and `UnderlineOptions`, underline at glyph width.
6. Rotation-safe config via `listSaver`.
7. Home rows `heightIn(min = 84.dp)` + 12 dp padding at 2.0.
8. "d ago" on home and widget suffixes; "days ago" in detail.
9. Eyebrow token and tracking fix.
10. Reduced-motion gate and save/primary haptics.
11. Weeks/months zero bump (do not ceiling everything — that changes 8 d to 2 w).
12. `minResizeHeight`, `previewImage`, `configuration_optional`; Chronometer hidden from TalkBack.
13. The new UI copy, but not the 2×2 footer (not fixed).

Also do not migrate to Glance (loses Inter), add `maxResize*` without `RemoteViews(Map)`, change scheduler cadence, or add `VIBRATE`.

## D. Top 10 real gaps

1. **2×2 footer truncation** — the one false "fixed" a user sees on the reference widget. One-line layout change.
2. **Post-date states** — absent. Today is `0 days`, tomorrow is `1 days ago`; no archive. Roadmap #1, untouched.
3. **Binding integrity** — delete is silent about widgets; config preselects the first event, so "choose" can retarget silently.
4. **Transparent widget contrast** — a P1 from the a11y audit that never reached the debt table. Add a scrim or confirmation.
5. **Widget font scale** — dp type ignores 200%; pick sp with clamps or a stated cap.
6. **Remaining 44 dp targets** — swatches, calendar rows, 9 sp weekdays.
7. **Resize normalization** — placement and tall 2×4 disagree with the rendered widget.
8. **Data integrity** — per-row parse tolerance; make the background default consistent.
9. **Strings, plurals, localized dates, RTL** — the largest platform gap, unchanged.
10. **Release truth** — recapture Play screenshots (proof above), re-upload GitHub assets, uninstall the debug-signed phone build.
