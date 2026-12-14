# Until 1.2.1 — Accessibility & quality audit

Scope: Compose screens/components, `WidgetRenderer`, four layouts, drawables, theme, resources; live pass on Pixel 8 API 36 (411×914 dp, 420 dpi) at font_scale 1.0 and 2.0, plus a placed 4×2 widget and its pin sheet. No app code changed. Paths are relative to `app/src/main/java/com/untilstudio/until/`, or to `app/src/main/res/` for XML resources.

**Verdict.** Type is disciplined: every Compose style uses `sp` for size *and* line height, the palette clears 4.5:1, and `selectable`/`BackHandler` are correct. Failures cluster in two places — **widget surfaces whose ink follows the system theme rather than the surface** (worst case 1.49:1), and **widget settings, whose controls are 12–44 dp wide and ignore font scale**. Three P0, fifteen P1, six P2.

## Method

WCAG 2.1 relative luminance on sRGB, `(Lhi+0.05)/(Llo+0.05)`. Targets: **4.5:1** below 18 sp, **3:1** at ≥18 sp or ≥14 sp bold, **3:1** non-text. Compositing is straight sRGB alpha, `c = α·fg + (1−α)·bg`; widget surfaces must be checked composited.

Light Frost over black: surface `0.58·255 = 148` (`#949494`, L 0.3005); muted `0.70·23 + 0.30·148 = 61` (L 0.0463) → `0.3505/0.0963 = **3.64:1**`. Night Frost over white: `178` (`#B2B2B2`, L 0.4479) with `#F3F2ED` (L 0.8963) → `0.9463/0.4979 = **1.90:1**`.

## Contrast — every pair that carries text

| Pair | Ratio | Min | Verdict |
|---|---|---|---|
| text `#171714` / bg `#F7F6F2` | 16.6 | 4.5 | pass |
| secondary / bg · tertiary (`#6F6B64`) / bg | 6.55 · 4.90 | 4.5 | pass; tertiary by only 0.40 |
| tertiary / surface · danger / bg · surface | 5.12 · 5.52 · 5.76 | 4.5 | pass |
| dark text · secondary · tertiary / `#161615` | 17.5 · 8.17 · 4.99 | 4.5 | pass |
| **Paper** ink · muted · faint | 16.6 · 6.48 · **4.58** | 4.5 / own 4.9 floor | faint passes AA, misses the 4.9 spec |
| **Paper night** ink · muted · faint | 16.0 · 8.34 · 6.38 | 4.5 | pass |
| **Frost light** over `#000` | 5.92 · **3.64** · **2.97** | 4.5 at 8.5–11 dp | muted and faint fail |
| Frost light over `#949494` | 11.9 · 5.43 · **4.04** | 4.5 | faint fails on most photos |
| **Frost night** over `#FFFFFF` | **1.89 · 1.59 · 1.49** | 4.5 | catastrophic |
| Frost night over `#E8E4DC` | **2.35 · 1.87 · 1.73** | 4.5 | catastrophic |
| Accents on Paper (Slate…Plum) | 6.12–8.47 | 4.5 | pass |
| **Accents on Frost@58 %/black** Ink · Plum · Slate · Ocean · Moss · Clay | 5.92 · 3.02 · 2.63 · 2.46 · 2.34 · **2.18** | 4.5 / 3.0 | only Ink survives |
| hairline 10 % ink / bg | 1.23 | 3.0 | decorative |
| selected tint 12 % · today ring 22 % | 1.19 · 1.60 | 3.0 | state invisible |

By the numbers: **light** Frost needs ≥72 % white (muted 4.69); faint stays 3.65 even at 90 %, so faint must become 70 % ink. **Night** Frost needs ≥80 % black (faint 5.18) or 70 % plus faint→muted. `widget_faint` 60→65 % fixes Paper (5.23) only.

## Checklist

| # | Item | Current | Required | Sev | Evidence | Fix |
|---|---|---|---|---|---|---|
| 1 | Night widget on a light wallpaper | numeral 1.89, label 1.59, faint 1.49 | ≥4.5 composited | **P0** | `drawable-night/widget_bg_frost.xml:5`; `values-night/colors.xml:6-7`; `WidgetRenderer.kt:126-128` | Ink from the surface, not `uiMode`; ≥80 % black; default dark to Paper |
| 2 | Extras toggle state | `role = Checkbox` on a clickable, description on a child, no state or cap | state determinable | **P0** | `WidgetConfigActivity.kt:664-676`; dump shows a nested desc node in an unlabelled clickable | `toggleable(value, role = RadioButton)` + `stateDescription = "Weeks, 1 of 3"` |
| 3 | Home rows at 2.0 | 35 + 5 + 62 = **102 dp** in an 84 dp row; clickable grew to **125.7 dp**, overlapping the next target | no clip or overlap | **P0** | `HomeScreen.kt:84,97-112`; `artifacts/audit/26-home-font200.png` | `heightIn(min = 84.dp)`; two-line date/time |
| 4 | Light Frost secondary | muted 3.64, faint 2.97 on a dark wallpaper | ≥4.5 | **P1** | `drawable/widget_bg_frost.xml:5`; `colors.xml:6-7` | ≥72 % white; muted never faint below 12 dp; `drawable-v31` radius |
| 5 | Accent prefix/suffix on Frost | Clay 2.18 … Slate 2.63 | ≥4.5 under 18 dp | **P1** | `WidgetRenderer.kt:229-235` | Darken widget tones to ≥4.5 on the lightest Frost, or accent only the hero |
| 6 | Widget type floor | 6/7.5/8.5/9/9.5/10 dp | ≥11 dp | **P1** | `widget_compact.xml:24,47,69`; `widget_square.xml:77,131`; `WidgetRenderer.kt:337-430` | Raise the floor; drop prefix/suffix on 2×1, do not shrink |
| 7 | Widget vs font scale | `COMPLEX_UNIT_DIP` sizes; S/M/L spans 0.90–1.10 (**+10 %**) | honour 200 % non-linear | **P1** | `WidgetRenderer.kt:337-442`; `WidgetSettings.kt:24-32` | `capped(fontScale, 1.35)`; XML `autoSizeTextType`; state the cap |
| 8 | Widget a11y tree | root description **plus** children: "Kyoto, 110 days remaining…", then `KYOTO`, `110`, `d`, `FRI 2 APR 2027`; clock exposed | one node, clock silent | **P1** | `WidgetRenderer.kt:497-502`; `widget_square.xml:104,173`; pin-sheet dump | `NO_HIDE_DESCENDANTS` on children; hide clock and `" · "`; localize |
| 9 | On/Off, S/M/L, None/Frost/Paper, Align | `heightIn(48)` + intrinsic width: On ≈21, S ≈12, M ≈16, L ≈11 dp | ≥48×48 | **P1** | `Components.kt:342-396`; `01-codebase.md` §P1.4 | `widthIn(min = 48.dp)` per cell; underline at glyph width; `FlowRow` |
| 10 | Calendar day cells | **52 × 44.2 dp** at 411 dp; **38.9 dp** wide at 320 dp; 6×44 dp in a 264 dp pager | ≥48×48 | **P1** | `MonthCalendar.kt:111,163-167`; uiautomator | 48 dp rows or padding that grows the hit area |
| 11 | Tone swatches | 44×44 dp | ≥48×48 | **P1** | `Components.kt:472` | 48 dp slot, 16 dp dot |
| 12 | RTL navigation | chevron at fixed left coordinates; push from the right; "Left/Right" on start/end gravity | mirrored | **P1** | `Components.kt:196-208`; `UntilApp.kt:107-112`; `WidgetSettings.kt:15-17`; `DisplayOptions.kt:71` | Mirror chevron and slide via `LocalLayoutDirection`; relabel Start/End |
| 13 | Date order, reader strings | `"EEEE, d MMMM yyyy"` hardcoded; "Back", "Previous", "Tap to open Until" in Kotlin | locale-ordered, localized | **P1** | `Days.kt:27-43`; `Components.kt:182,219,257`; `strings.xml` (2 entries) | `ofLocalizedDate(FULL)`; strings + plurals; `localeConfig` |
| 14 | Past rows | same `"d"` suffix; only colour differs | text carries direction | **P1** | `HomeScreen.kt:92,107-112`; `Days.kt:23` | `134 d ago` |
| 15 | Entrance motion | `delay(50 + index·35)` on every lazy composition; not gated by reduced motion | no invisible content | **P1** | `Appear.kt:28-40`; `HomeScreen.kt:75` | Cap the list delay ≈120 ms; skip it when animators are off |
| 16 | 2×2 footer | `Date + time` in one 9.5 dp line, ~115 dp of text in ≤106 dp | no truncation | **P1** | `widget_square.xml:126-136`; `WidgetRenderer.kt:140-147` | Two-line footer, or omit the time |
| 17 | No-background widget | ink on an arbitrary wallpaper; warning is text only | controllable contrast | **P1** | `WidgetRenderer.kt:478-483`; `WidgetConfigActivity.kt:466-473` | 1 dp outline + ≥40 % scrim, or confirmation |
| 18 | Widget preview size | 250×110 min-size box, not the placed size | actual dimensions | **P1** | `WidgetConfigActivity.kt:171-176,215`; `MainActivity.kt:74` | Max-size mid-point; show the size label |
| 19 | Haptics and press | no `LocalHapticFeedback`; alpha-only feedback, ripples suppressed | confirmation | **P2** | `Components.kt:75-79,110-115,310-314` | `CONFIRM` on save, `REJECT` on blank, `VIRTUAL_KEY` on taps |
| 20 | Fixed chrome at 2.0/320 dp | config rows 58 dp with 94 dp labels; top bar Cancel 82 + title 200 + Save 61 = **343 dp** | reflow | **P2** | `WidgetConfigActivity.kt:543-561`; `Components.kt:141-173` | Label above control at ≥1.3; `heightIn(min = 58.dp)` |
| 21 | Detail at 2.0 | 80 sp hero stepped only for 4 digits; actions ≈410 dp at 320 dp | width-aware | **P2** | `DetailScreen.kt:107-112,151-168` | Autosize; stack actions when they do not fit |
| 22 | Selection cues | selected day is a 1.19:1 tint; today ring 1.60:1; single-letter weekday nodes | non-colour cue, grid semantics | **P2** | `MonthCalendar.kt:126-141,196-232` | Dot or ring ≥3:1; `collectionInfo`; full weekday names |
| 23 | Focus and announcements | auto-focus + IME on new countdown; no `heading()`; no live region after save/delete | predictable focus | **P2** | `EditScreen.kt:85-87`; `HomeScreen.kt:142-152`; `UntilApp.kt:131-135` | No auto-focus with an a11y service; headings; `liveRegion` |
| 24 | Widget metadata and picker preview | `minResizeHeight = 40 dp`; preview hardcodes 250×110 Paper in `sp`, default is Frost | valid range, honest preview | **P2** | `countdown_widget_info.xml:7`; `widget_preview.xml:3-4,41` | ≥50 dp; `maxResize*`; preview from the real layout |

## Regression tests

1. **Contrast probe** — widget over `#000000`, `#949494`, `#E8E4DC`, `#FFFFFF`, light and dark; label/extras ≥4.5, numeral ≥3.0; Accessibility Scanner on the app.
2. **Font sweep** — 1.0/1.3/2.0 × 320/411/600 dp on API 33 and 36: no clipped actions, overlapping rows, or config collisions.
3. **Touch targets** — every clickable ≥48×48 dp, including day cells, swatches, On/Off, S/M/L.
4. **TalkBack** — widget is one node, seconds silent; extras announce state and cap; a row announces its label with its value.
5. **RTL** — `ar`: chevron right, push from the left, Start/End labels, date order.
6. **Reduce motion** — `animator_duration_scale = 0`: no blank rows, no delayed entrance.
7. **Rotation** — config rows and edit draft survive; a reconfigure is not lost.
8. **Long content** — 1/3/5 digits × S/M/L × extras × four sizes: no ellipsis or clip.
