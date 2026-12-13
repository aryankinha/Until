# Until — UX audit (current state, v1.3.0)

> **1.3.0 status (current):** P1.1 empty widget, P1.3 weeks/months zero, P1.4 text/option targets, P1.2 widget size, P1.5 type/contrast/corners, P2.1 rotation config, P2.2 2×2 date/time, P2.4 past "ago", P2.3 eyebrow, and the selected post-date/preset/pin/delete features are fixed/implemented. P1.4 is partial: calendar 44 dp and 320 dp exception remain. Strings/RTL/localization, tall bucket/SizeF, transparent scrim, config 2.0/320 and selected-day contrast remain open or deferred. See `docs/changelog-and-next-steps.md` and `docs/research/06-gap-debt.md`.

Merged from `docs/audit/01-codebase.md`, `02-apple.md`, `03-android.md`, `04-competitive.md`. Screenshots: `artifacts/store-*`, `artifacts/v12b-*`, `artifacts/audit/`.

## 1. What the app is today

A quiet, local-only countdown app: home list → detail → create/edit, plus a four-bucket RemoteViews widget with a live configurator. The visual language is already distinctive and coherent: warm paper, ink, Inter, one accent, hairlines, no cards or shadows. There is no onboarding, account, paywall, network permission, or analytics. That restraint is the product's advantage.

## 2. Screen map

| Screen | Job | State |
|---|---|---|
| Home list | See dates in order; add, open, place widget | strong; past rows ambiguous |
| Home empty | First-run explanation + CTA | good copy, no widget prompt |
| Detail | One number, date/time, edit/delete | strong; eyebrow tracking bug |
| Create/Edit | Title, six-week calendar, optional time, accent | strong; saveable |
| Delete dialog | Destructive confirmation | strong; silent |
| Widget config | Live preview + 11 rows | functionally rich; loses state on rotation; several 9–10 dp labels |
| Pin sheet | Pin a 4×2 widget | works; preview is 250×110, not actual size |
| Widget | 2×1, 2×2, 4×2, 4×4 | under-filled on large launchers; dead-end if the event is deleted |

## 3. Tokens (actual code, not the drifted spec)

Light `bg #F7F6F2`, `text #171714`, `secondary #5B5852`, `tertiary #6F6B64`. Dark `bg #0C0C0B`, `text #F3F2ED`, `secondary #ABA7A0`, `tertiary #8A867E`. Accent tones Clay/Moss/Ocean/Plum/Slate/Ochre; widget ink/muted/faint 100/70/60%. Type: 80 sp hero, 30 sp wordmark, 17/24 list, 10 sp eyebrow. Rows 84 dp; margins 24; buttons 52; radii 8/14/16/20. Motion: 320 ms push, 320 ms entrance + 35 ms stagger, 140/120 ms press. No haptics, no explicit reduced-motion branch. Docs `02-visual-system.md` drifted (dark `#111110`, hero 72, rows 80, radius 8/16) and need to be regenerated.

## 4. Ranked findings

### P1 — fix this pass

**P1.1 Empty widget is a dead end.** A widget bound to a deleted event renders `UNTIL` + `—`, and its tap opens the app without a way to rebind (`WidgetRenderer.kt:136, 485-501, 510-519`; `artifacts/audit/23-widget-empty-dark.png`). Fix: render “Choose a countdown” and open `WidgetConfigActivity` with the widget id. Keep the no-retarget rule.

**P1.2 Large widgets are under-filled.** The renderer reads only `OPTION_APPWIDGET_MIN_WIDTH/HEIGHT` (`WidgetRenderer.kt:90-91,107-108`); a 4×2 launcher card is ~361×217 dp but renders 50 sp, leaving ~60–75% of the width empty (`09-launcher-widget-dark.png`). Fix: use the current/max size estimate and a responsive numeral scale; clamp to content width.

**P1.3 Weeks and months floor to zero.** `ChronoUnit.WEEKS/MONTHS.between()` returns 0 for a future date under one unit (`Days.kt:77-78`), so 30 days out reads `0 mo` and 6 days reads `0 w`. Fix: ceiling for future dates, floor for past; keep 0 only for today.

**P1.4 Touch targets below 48 dp.** `Edit` ≈33×48, `Save` ≈40×48, `On` ≈21×48, `S` ≈12×48, `M` ≈16×48 (`Components.kt:81-98, 342-368`). Fix: 48 dp minimum hit width, underline stays at glyph width.

**P1.5 Widget legibility and corners.** 2×1 label/suffix are 9/7/6 sp; 2×2 suffix 8 sp; extras/date 9–10 dp. Frost is 58% white, so muted text over a dark photo drops to ~3.6:1. Backgrounds hard-code a 16 dp radius while Android 12+ crops to the launcher’s 20–28 dp (`widget_bg_frost/paper.xml`, `widget_compact.xml`, `widget_square.xml`). Fix: 11 dp floor, compact count-only variant, raise Frost to ~72% (or use Paper), `drawable-v31` with `system_app_widget_background_radius`.

### P2 — next pass

- Config edits lost on rotation/theme change (`remember`, `WidgetConfigActivity.kt:167`).
- 2×2 Date + time always ellipsizes (`widget_square.xml:126-136`).
- Detail eyebrow uses `0.14.sp` instead of `0.13.em` (`DetailScreen.kt:101`).
- Past rows lack “ago” (`HomeScreen.kt:107-112`); a past date reads as upcoming.
- Details hint is permanent and non-actionable; “Hidden by extras” does not name the extra.
- Extras checkboxes have no checked state for TalkBack (`WidgetConfigActivity.kt:664-676`).
- ~50 strings hardcoded; date order not localized.
- Tall resizes (2×4) fall into the square layout.
- Placement can show no selection after a resize.
- Paper extras are 4.58:1, under the 4.9 floor.
- No haptics; no reduced-motion branch; back chevron does not mirror in RTL.
- Preview/picker use a gradient stage and a static Paper default, unlike the shipped Frost.

### P3 — polish

- Docs/token drift; unused styles; five motion durations vs the documented three.
- Adaptive icon has no monochrome layer; manifest omits `roundIcon`.
- Widget `maxResize`/`previewImage`/`minResizeHeight` metadata incomplete.

## 5. Conflicts resolved

| Conflict | Decision | Why |
|---|---|---|
| Apple: one size beats four vs Android: four buckets | Keep four buckets; 2×2 is the reference composition, 4×2/4×4 add secondary capacity, not stretched content | Android launchers expose ranges; 2×2 is the only size where title + numeral + date compose cleanly |
| Apple: 16 pt margins vs code 12/20/24 | Keep 2×2 at 12, 4×2 at 20 horizontal/12 vertical, 4×4 at 24/20 | 12 is the tight-but-safe case for a 28 dp host radius; 16 would shrink the 2×2 numeral |
| Apple: 11 pt floor vs fixed-dp widget type | Raise the floor to 11 dp; keep dp for layout integrity, use S/M/L as the widget accessibility control | 2×1 at 200% font scale cannot hold 22 sp; the S/M/L control is the deliberate alternative |
| Fixed brand vs Material You | Keep paper/ink; use M3 roles only for system-drawn chrome | Dynamic color would break the one-hue system and the product's identity |
| Frost material vs contrast | Near-opaque Frost (~72%) or Paper; no blur | RemoteViews cannot guarantee contrast over a wallpaper |
| Apple continuous corners vs 16 dp | Use the system radius on 12+, keep 16 fallback | Avoid double-rounding on OEM launchers |

## 6. Do not break

Widget storage keys/migration, 120 s pending pin, stale-id no-retarget (fix by action), scheduler cadence/seconds rebase, boot/date/time/timezone broadcasts, saveable navigation stack and edit drafts, widget tap → bound detail, civil-date day math, extras invariants (off by default, 3/1/0, hidden when past), four geometries, system theme, local-only storage.

## 7. This pass

1. Empty widget → config activity (P1.1).
2. 48 dp targets (P1.4).
3. Weeks/months ceiling (P1.3).
4. Responsive widget type + actual-size preview (P1.2).
5. Widget type floor, Frost contrast, system corners (P1.5).
6. Rotation-safe config, eyebrow fix, “ago”, extras semantics (P2 where time allows).

Every step builds; before/after screenshots and a11y checks follow.
