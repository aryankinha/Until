# Until — visual design system

One system for app + widget. Baseline = shipped code (v1.2.1: `Theme.kt`, `Components.kt`, `widget_*.xml`, drawables); where `docs/02-visual-system.md` disagrees, code wins. Identity: warm paper, one ink, hairlines, no cards, no shadows. No new libraries.

## 1. Drift reconciled

| Item | Doc | Code (authoritative) |
|---|---|---|
| Dark bg / surface | `#111110` / `#1A1917` | `#0C0C0B` / `#161615` |
| Hero numeral / list row / config row | 72 sp / 80 / 64 dp | 80/84 sp / 84 / 58 dp |
| Widget / button radius | 8 / 2 dp | 16 / 14 dp |
| 2×2 inset | 8 dp | 12 dp |
| Dead tokens | — | `screenTitle`, `heroPrefix` (0 call sites) |

Live type roles: 16, not 18. No haptics, no reduced-motion branch, no widget type floor.

## 2. Colour

Fixed brand, no dynamic colour; M3 roles stay mapped (`Theme.kt:268-294`) for system chrome only. Backgrounds `#F7F6F2`/`#0C0C0B`, surface `#FCFBF8`/`#161615`, raised `#FFFFFF`/`#1D1D1C`.

### 2.1 App tokens (CR on background / surface / raised)

| Token | Light | Dark | CR light | CR dark |
|---|---|---|---|---|
| text | `#171714` | `#F3F2ED` | 16.61 / 17.36 / 17.96 | 17.46 / 16.15 / 15.05 |
| secondary | `#5B5852` | `#ABA7A0` | 6.55 / 6.85 / 7.09 | 8.17 / 7.56 / 7.04 |
| **tertiary** | **`#66625A`** | **`#95918A`** | **5.61 / 5.87 / 6.07** | **6.24 / 5.77 / 5.38** |
| danger | `#A64533` | `#D98674` | 5.52 / 5.76 / 5.97 | 7.09 / 6.56 / 6.12 |
| hairline / fill | 10% / 6% ink | 12% / 8% white | decorative | decorative |
| accent / onAccent | `#171714` / `#F7F6F2` | `#F3F2ED` / `#0C0C0B` | 16.61 | 17.46 |

One change: tertiary `4.90/5.40 → 5.61/6.24`; it carries 10–13 sp labels and failed on `raised` in dark (4.65). `tertiary` is legal at ≥11 sp only; `danger` is text-only.

### 2.2 Accent set — six tones, CR on background

Ink `#171714`/`#F3F2ED` 16.61/17.46 · Slate `#46525F`/`#AFBBC7` 7.38/10.02 · Moss `#4E5D40`/`#AFBF9B` 6.55/10.02 · Clay `#8C4B34`/`#D8A28B` 6.12/8.82 · Ocean `#2F5A6E`/`#9DC2D4` 6.91/10.35 · Plum `#5B3E5D`/`#C8ACCA` 8.47/9.51, plus `auto` and `paper`. Accent tints prefix/suffix and swatches only — never the numeral or a fill.

### 2.3 Widget ink / muted / faint

| Token | Light | Night | Paper CR light / night |
|---|---|---|---|
| ink | `#FF171714` | `#FFF3F2ED` | 16.61 / 16.00 |
| muted | `#B3171714` 70% | `#B3F3F2ED` 70% | 6.40 / 8.27 |
| faint | `#A6171714` **65%** | `#A6F3F2ED` 65% | **5.41** / 7.28 |

Faint 60→65%: on Paper it composited to `#71706D`, 4.58:1, under AA.

### 2.4 Frost / Paper, composited

Frost is a 72% paper tint, not a material: RemoteViews cannot blur.

| Surface | Worst wallpaper | Composite | ink CR | muted CR |
|---|---|---|---|---|
| Frost light `#B8FFFFFF` | black | `#B8B8B8` | 9.06 | **4.69** |
| | white | `#FFFFFF` | 17.96 | 6.60 |
| Frost night `#B8000000` | white | `#474747` | 8.29 | **5.04** |
| | black | `#000000` | 18.73 | 8.94 |

Paper is opaque: ink 16.61/16.00, muted 6.40/8.27, faint 5.41/7.28 (§2.3).

1. **No faint on Frost** (3.65:1 at worst): `faint → muted`.
2. **No accent on Frost** — Clay 3.34, Moss 3.57, Slate 4.02 at worst: `accent → ink`. On Paper accents are safe (6.12–8.47 light, 8.08–9.48 night).
3. **72% is the floor** — 58% white gave muted 3.64; 30% black gave ink 1.89.

## 3. Type

### 3.1 App scale (size / line / weight / tracking)

| Role | Size | Line | Wt | Tracking |
|---|---|---|---|---|
| wordmark | 30 | 34 | 600 | −0.035 em |
| heroNumber | 80 | 84 | 500 | −0.05 em `tnum` |
| heroTitle | 30 | 36 | 500 | −0.03 em |
| heroUnit | 18 | 24 | 500 | −0.01 em |
| field | 34 | 40 | 500 | −0.035 em |
| rowTitle | 17 | 22 | 500 | −0.015 em |
| rowNumber | 24 | 28 | 500 | −0.04 em `tnum` |
| rowMeta | 12.5 | 16 | 400 | +0.005 em |
| rowPrefix | 11 | 14 | 500 | +0.02 em `tnum` |
| eyebrow | **11** | 14 | 500 | +0.13 em |
| body | 15 | 21 | 400 | −0.005 em |
| action | 14 | 18 | 500 | −0.005 em |
| button | 15 | 20 | 500 | −0.005 em |
| option | 13 | 18 | 400 | 0 |
| calendarMonth | 16 | 22 | 500 | −0.015 em |
| calendarDay | 14 | 18 | 400 | 0 `tnum` |

Changes: eyebrow 10→11 sp in `secondary` (a label, not a hint; line height unchanged). Delete `screenTitle`, `heroPrefix`. `DetailScreen.kt:101` drops `0.14.sp` — the token's `0.13.em` is the spec; `.sp` was a 10× error. Inter everywhere, Inter Display for the wordmark and numerals ≤34 sp; `tnum` on every changing number.

### 3.2 Widget scale — dp boxes, sp type, 11 sp floor

Launcher cells: 73–94 dp wide × 110–124 dp tall (5×4 low-density grid → 411 dp, 5 columns).

| Bucket | Box dp min / typ / max | Inset | Label | Numeral step | Suffix | Date | Extras |
|---|---|---|---|---|---|---|---|
| 2×1 | 130×94 / 152×102 / 172×108 | 12 / 8 | — (11 if w ≥ 160) | 40 / 48 / 56 | 11 | — | — |
| 2×2 | 130×204 / 152×220 / 172×232 | 12 | 11 | 40 / 48 / 56 | 12 | 11 | 11 |
| 4×2 | 276×204 / 320×220 / 360×232 | 20 / 12 | 12 | 64 / 72 / 80 | 13 | 11 | 11 |
| 4×4 | 276×424 / 320×456 / 360×480 | 24 / 20 | 12 (2 lines) | 72 / 80 / 88 | 15 | 12 | 12 |

Gaps: label→numeral 8, numeral→date 10, 4×4 numeral→extras 16, extras 6. Nothing under 11 sp; 2×1 is count-only. The numeral step is a ceiling — `WidgetType.numeralSp` (§7) clamps it to content width and height, so no digit overflows.

## 4. Space, radii, elevation

4 dp grid; 2 dp is the only sub-grid step (optical gaps inside a text row). Tokens: `Space` in §7.

Screen: 24 dp margin, max 560 dp, header 14, header→list 38 (snap 40), hero top 48. Config: row 58 (snap 56), label column 94. Calendar: cell 44, circle 32.

Targets are the fix, not the glyph: `TextAction` and `UnderlineOptions` get `widthIn(min = 48.dp)`; the underline keeps glyph width, so On/S/M/L/Save/Edit hit 48×48 without moving a baseline.

Radii: 8 text-action clip, 14 primary button, 16 widget fallback + config panel, 20 dialog, circle. **Corners come from the host:** `drawable-v31` uses `@android:dimen/system_app_widget_background_radius` (night too), inset = padding so inner = outer − inset, min 8; pre-31 fallback 16. Hand-drawing 20–28 dp leaves a square corner behind the crop. Elevation 0: dialogs sit flat on the M3 scrim, menus force tonal/shadow 0, press is a `fill` state layer, not a ripple.

## 5. Motion and haptics

`EaseStand` = `CubicBezierEasing(0.22f, 0.61f, 0.36f, 1f)`; other tweens use `FastOutSlowIn`.

| Name | Duration | Spec | Used for |
|---|---|---|---|
| instant | 0 | none | reduced motion |
| press | 140 scale / 120 alpha | 0.985, α 0.45 | buttons, text actions, quiet rows |
| standard | 240 | fade-through, no offset | content swap, clock/date change |
| emphasis | 320 | slide 1/10 width + fade | push/pop, entrance |

One spring, pinned: `pager = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)`.

Entrance: 320 ms fade + 6 dp rise, **stagger removed** — the 35 ms `delay()` was the only survivor of reduce-motion. Reduced motion keys off `LocalMotionDurationScale`: duration 0, no offset, navigation cuts, zero-state fade skipped.

Haptics via `LocalHapticFeedback`; no `VIBRATE`, no `Vibrator`.

| Event | Constant |
|---|---|
| Save new/edited countdown | `CONFIRM` |
| Save blocked (no title / no date) | `REJECT` |
| Delete confirmed | `LONG_PRESS` |
| +, Back, chevron, widget Apply, tone pick | `VIRTUAL_KEY` |
| Pager page, swatch preview | none |

A widget tap cannot vibrate; confirm in-app.

## 6. Icons, states, picker

Icons are drawn, not imported: Canvas strokes 1.5 dp, round caps, no fills, optical boxes 19 (plus), 24 (chevron 1.6, back), 18 (pager). Mirror by layout direction (back, pager chevrons); never mirror swatches or plus. Adaptive icon ships a `monochrome` layer and `roundIcon`.

States. Home empty: one heading, one CTA, one widget line. Deleted-event widget: keep the header, numeral replaced by "Choose a countdown" at 11 sp, tap opens `WidgetConfigActivity` with the widget id; no silent retarget. Zero: numeral `0`, suffix `d`, footer `TODAY`, ink unchanged — the day is the emotional peak, not a blank. Past: `134 d ago`, `muted` ink, suffix `secondary`, footer `ENDED 12 JAN`; "ago" is a word, never just grey. Zero transition: 240 ms numeral fade, skipped under reduced motion.

Picker. Flat stage, solid `#CFCAC2` light / `#191B1D` dark, no gradient (it misrepresents a 72% frost). Preview uses the real Frost default at actual dp, same layout, scaled only when the panel is narrower, with `previewLayout` + `previewImage` and one description for all four sizes. No widget replica in the app outside config — the config preview is the editing surface.

## 7. Kotlin tokens to add

Additive only.

```kotlin
// ui/theme/Tokens.kt
object Space { const val hair=2; const val xs=4; const val s=8; const val m=12
  const val l=16; const val xl=20; const val xxl=24; const val section=40
  const val tap=48; const val button=52; const val row=84 }

object Motion {
  const val pressMs=140; const val pressAlphaMs=120
  const val standardMs=240; const val emphasisMs=320; const val riseDp=6
  val easeStand = CubicBezierEasing(0.22f, 0.61f, 0.36f, 1f)
  val pager = spring<Float>(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
  @Composable fun enabled() = LocalMotionDurationScale.current.scaleFactor > 0f
}

object WidgetType {
  const val floorSp = 11f
  fun numeralSp(step: Float, contentW: Float, contentH: Float, digits: Int,
                suffixSp: Float, chromeH: Float, f: Float): Float {
    val fitW = (contentW - suffixSp * 1.4f * f - 6f) / (0.62f * digits * f)
    val fitH = (contentH - chromeH) / (1.05f * f)
    return minOf(step, fitW, fitH).coerceAtLeast(floorSp)
  }
}

// One place for the Frost rules.
enum class WidgetSurface { PAPER, FROST }
fun inkToken(surface: WidgetSurface, tier: Int): Int = when {
  surface == WidgetSurface.FROST && tier == 2 -> R.color.widget_muted   // faint → muted
  tier == 0 -> R.color.widget_ink
  tier == 1 -> R.color.widget_muted
  else -> R.color.widget_faint
}
```

## 8. Exact changes

Colour
1. `Theme.kt:58` tertiary → `0xFF66625A`; `:75` → `0xFF95918A`.
2. `values/colors.xml` faint → `#A6171714`; `values-night` → `#A6F3F2ED`.
3. `widget_bg_frost.xml` → `#B8FFFFFF`; `drawable-night` → `#B8000000`.
4. `drawable-v31/` + night on the system corner dimen; 16 dp fallback.
5. `WidgetRenderer.kt:535-542`: Frost forces ink, ignoring tone.

Type
6. `Theme.kt:198-204` eyebrow 10→11 sp; delete `:122-128`, `:173-180`.
7. `DetailScreen.kt:101` remove `letterSpacing = 0.14.sp`.
8. `widget_compact.xml`: label 9→11, prefix 7→11, suffix 6→11, value 16→20, pad 5→8, hide label <160 dp.
9. `widget_square.xml`: suffix 8→12, date 9.5→11, extras 9→11, value 25→40.
10. `widget_wide.xml`: date 10→11, extras 9→11, suffix 15→13, value 50→64.
11. `widget_large.xml`: extras 9→11, extras-below 10→12, date 10→12, suffix 17→15, value 58→72.
12. `WidgetRenderer.kt:90-91,107-108` read max + current → `WidgetType.numeralSp`; `kindFor` (`:521`) gains the tall bucket.

Motion, composition, states
13. `Components.kt:81-98`, `:342-368`: `widthIn(min = 48.dp)`; underline stays glyph-width.
14. Press ms → `Motion`; `PrimaryButton.kt:111-115` scale via `Motion`.
15. `UntilApp.kt:107-112` → `Motion.emphasisMs` + `easeStand`.
16. `Appear.kt:34` → `Motion.emphasisMs`, drop the 35 ms delay, gate on `Motion.enabled()`.
17. `WidgetConfigActivity.kt:290,602` radius 16; `:167` `rememberSaveable`; `:216-220` flat stage + Frost default.
18. `WidgetRenderer.kt:136,485-501,510-519` stale id → "Choose a countdown" + config intent.
19. `countdown_widget_info.xml`: `minResizeHeight=50dp`, `maxResizeWidth/Height`, `previewImage`.
20. Haptics per §5; `Chronometer` `importantForAccessibility="no"`.

## 9. Conflicts resolved

| Conflict | Decision | Why |
|---|---|---|
| Apple 16 pt vs code 12/20/24 | 12 on 2×2, 20/12 on 4×2, 24/20 on 4×4 | 16 costs 6% of a 130 dp box; 12 beats Apple's tight 11 |
| Apple one size vs Android four | Four buckets, 2×2 reference; larger sizes add layers | 2×2 is the only box where label + numeral + date compose |
| Fixed brand vs Material You | Paper/ink fixed; M3 for system chrome only | — |
| dp widget type vs 200% scaling | sp everywhere; step from the box; numeral clamped by rendered dp | Fixed dp breaks accessibility; 11 sp survives 200% |
| Frost material vs contrast | 72% tint, no blur; no faint, no accent on Frost | Shipped 58%/30% gave 3.64 and 1.89 |
| Apple continuous corners vs 16 dp | System radius 12+, 16 fallback, inner = outer − inset | Double-rounding on 20–28 dp launchers |
| Apple 11 pt floor vs 9–10 dp shipped | 11 sp floor; 2×1 count-only; S/M/L is the override | A 2×1 cannot hold 22 sp label + numeral |

## 11. Shipped in the 1.2.1 design pass

The system above is the target. This pass implemented the highest-impact parts and deliberately kept the rest as next steps.

**Shipped**
- Tertiary `#66625A` / `#95918A`; eyebrow 11/15; detail eyebrow tracking bug removed.
- Widget faint 65%; light Frost 72% (`#B8FFFFFF`); night Frost 72% (`#B8000000`); `drawable-v31` + `drawable-night-v31` with `system_app_widget_background_radius`.
- No faint and no accent on Frost; secondary text falls back to `widget_muted`.
- Responsive widget type from the actual/max box: 2×2 base 25, 4×2 50, 4×4 58, scaled to 1.45/1.25/1.25; 11 dp floor, 11–20 dp suffix, 11–16 dp label, 11–13 dp date/extras. A 4×2 on a 5×4 launcher renders ~72 dp, not 50.
- `minResizeHeight=50dp`, `previewImage` (640×320), `configuration_optional`, static preview now Frost.
- Empty widget opens `WidgetConfigActivity` with the widget id; “TAP TO CHOOSE”.
- 48 dp minimum hit width for `TextAction` and `UnderlineOptions`; underline stays glyph-width.
- Primary/save haptics (`VIRTUAL_KEY`/`CONFIRM`), no VIBRATE permission.
- `Appear` gates duration and delay on `ValueAnimator.areAnimatorsEnabled()`.
- Rotation/theme-safe widget config (`rememberSaveable`); extras expose `toggleableState` and `stateDescription`.
- Home rows use `heightIn(min = 84.dp)` + 12 dp vertical padding, so 2.0 font scale grows instead of overlapping.
- Weeks/months never read zero for a future date; 0 only today.
- Past home rows read “d since”; 2×2 date + time wraps to two lines at 11 dp.

**Deferred**
- The exact 40/48/56 widget steps (2×1 count-only, 2×2 40, 4×4 72) — needs a launcher matrix and a width/height clamp; the current responsive curve is the interim.
- Delete dialog naming bound widgets; pin-and-confirm confirmation sheet; presets; post-date archive; per-instance widget sheet; undo.
- `RemoteViews(Map<SizeF,…>)` bucket mapping; `maxResize*` values.
- Full string extraction, RTL mirroring, calendar 48 dp exception, `maxResize` and 2×1 layout decision.


## 12. 1.3.0 feature delta

- **Today / since / Past:** `Today` replaces the hero when the displayed amount is 0; after the date, `N days since` with a `PAST` section. Affixes hidden with Today; timed Hours/Minutes keep counting to the time.
- **Presets:** `START WITH` Number / Label / Date above the Countdown row; composition-only, preserves event/unit/background/align/scale/colour/placement.
- **Pin:** current-size preview (min(screen−48, 360) × 220) and a placed confirmation Toast via a non-exported receiver.
- **Delete:** names the number of bound widgets in the confirmation.
- **2×1 / 2×2:** 2×1 is count-only (title/date hidden) with a 24/36 dp numeral by height; 2×2 date+time is two 11 dp lines.
- **Quality:** extras cap in `stateDescription`; swatches 48 dp; corrupt-row tolerance; Frost default for old widgets; seconds rebase fallback; XML type floor 11; 2.0× detail hero steps; RTL chevron/push; Start/End alignment labels; pin binds only after the success callback: exact ID when supplied, otherwise the newest unconfigured widget.


## 13. 1.3.1 Play-readiness delta

- **Home footer:** `Privacy` sits under `Add home screen widget` in the list and at the bottom of the empty state. It is a quiet `TextAction` with a 48 dp target, `secondary` ink, and no new container.
- **Privacy screen:** back chevron, eyebrow `PRIVACY`, 32/38 hero title with `heading()` semantics, existing `body` and `SectionLabel` roles (section labels are headings), 24 dp margins, 560 dp max width, hairline before contact. Sections cover storage, non-collection, Android backup/device transfer, deletion, children, permissions, changes, email link (`ACTION_SENDTO`), online policy link, and date. No cards, shadows, accents, or new tokens.
- **Play screenshot spec:** `play/screenshots/` uses 1080×2400 24-bit RGB PNG (no alpha), six files.
