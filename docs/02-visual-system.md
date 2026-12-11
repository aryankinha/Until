# Until — Visual System

## Shipped v1.1 deltas

This document records the design intent. The shipped v1.1 implementation deliberately resolves the following points:

- The fixed `D–` is gone by default. The numeral can stand alone, or carry a small unit suffix (`d` / `h` / `min` / `mo`), an `In` prefix, or the optional legacy `D–` style for day counts. The app uses `168 d` in list rows and `168 days` on detail.
- Widgets can show or hide the title, choose **Days / Hours / Minutes / Months**, and add a details line: **None / Date / Month / Time / Date + time**. Time details require an optional event time. 2×2 details use a shorter date (`28 MAY 2027`) so they do not truncate.
- Widgets are vertically centred content groups with 8–10 dp gaps, not stranded label/number pairs. Corner radius **16 dp**, default background **Frost** (white tint in light, 30% black scrim in dark).
- A widget's chosen accent applies to the affix (unit suffix or prefix), never the whole numeral. The numeral is always theme ink. The widget accent picker offers Auto / Ink / Clay / Moss / Ocean. Auto follows the event's accent.
- Default widget content is title on, Days, Unit suffix, Date details. Existing widgets migrate to these defaults unless their saved settings override them.
- Detail hero is **80 sp** with an **18 sp unit suffix** in the event accent; list counts are 24 sp with a small `d`.
- The selected calendar day is a **12% accent tint circle with an accent numeral**; text is not clipped by the circle.
- Primary button **52 dp high, 14 dp radius**; home rows **84 dp**; screen margins 24 dp.
- Delete uses a confirmation dialog. Form top bars are fixed while content scrolls. Touch targets are 48 dp for actions and 44 dp for calendar cells/swatch targets.
- Widget text uses dp with S/M/L. Day/month widgets refresh at midnight; hours every five minutes; minutes every minute (opt-in).
- Widget label/date/numeral colours are theme resource colours, so a host theme change cannot leave dark-on-dark text.

Baseline: 360 × 800 dp, 4 dp grid. All measurements are dp/sp. Widget baselines: 110×40 (2×1), 110×110 (2×2), 250×110 (4×2), 250×250 (4×4). Type is Inter Variable with `tnum` on for every number and date. No shadows, no gradients, no cards.

## 1. Design principles

1. **One number, one line of context.** Hierarchy comes from scale and spacing, never from color or containers.
2. **Ink on paper.** Surfaces are flat and separated by 1 dp hairlines; elevation is always 0.
3. **Whitespace is the layout.** Margins and row rhythm carry the structure; nothing is boxed to compensate.
4. **Numerals are the interface.** Day counts are tabular, tight-tracked, and the largest element on every surface.
5. **Restraint is measurable.** One applied accent hue, three text weights maximum, exactly three motions.

## 2. Color

All text pairs below are measured WCAG ratios, not estimates. Body text passes AA (≥ 4.5:1) on both app background and surface in both themes. Hairline and selection are non-text tokens and are exempt.

### Core tokens

| Token | Light | Dark | Use | Light CR bg / surface | Dark CR bg / surface |
|---|---|---|---|---|---|
| `bg` | `#F7F6F2` | `#111110` | App background, detail, forms | — | — |
| `surface` | `#FFFFFF` | `#1A1917` | Dialogs, sheets, and any pressed plane that must lift off `bg` | — | — |
| `text-primary` | `#161513` | `#F3F1EC` | Titles, numerals, body, widget labels | 16.9 / 18.3 | 16.7 / 15.6 |
| `text-secondary` | `#5B5852` | `#ABA7A0` | Detail eyebrow, nav actions, supporting copy | 6.6 / 7.1 | 7.9 / 7.3 |
| `text-tertiary` | `#6F6B64` | `#8A867E` | Dates, captions, placeholders, widget dates | 4.9 / 5.3 | 5.2 / 4.85 |
| `hairline` | `#E3E1DA` | `#2B2A27` | Separators, field rules, widget borders | 1.2 | 1.3 |
| `selection` | `#ECEAE4` | `#232220` | Row press, config preview stage | — | — |

Rules:
- Never use `#000000` or `#FFFFFF` as app text.
- Only `text-primary` sits directly on `selection`; it measures 15.2:1 light / 14.1:1 dark.
- Hairlines are decorative. Any form boundary that must be perceivable also has a label and a 1 dp `text-primary` focus rule.

### Accent tones

Six muted tones. Each is a text-safe accent on its theme; all pass AA against `bg` and `surface`. Default is Clay.

| Name | Light | Dark | Light CR | Dark CR | Where used |
|---|---|---|---|---|---|
| Clay | `#9C5236` | `#D08A6A` | 5.29 | 6.77 | D glyph; selected-day 10% tint; widget D; swatch |
| Moss | `#56653F` | `#A2AF8C` | 5.83 | 8.14 | D glyph; selected-day 10% tint; widget D; swatch |
| Fjord | `#3B5872` | `#92AEC5` | 6.87 | 8.17 | D glyph; selected-day 10% tint; widget D; swatch |
| Ochre | `#7A5A24` | `#C9A765` | 5.86 | 8.28 | D glyph; selected-day 10% tint; widget D; swatch |
| Plum | `#6A4A60` | `#B295AA` | 7.03 | 6.99 | D glyph; selected-day 10% tint; widget D; swatch |
| Slate | `#4F5559` | `#A9AFB3` | 7.00 | 8.52 | D glyph; selected-day 10% tint; widget D; swatch |

Applied accent is limited to three places, all with the same hue:
1. The **D** glyph of a count on Detail and in widgets.
2. The selected calendar day: `accent` at **10% over bg** as fill, numeral in accent. (10%, not 12%: Clay at 12% falls to 4.48:1; at 10% it is 4.63:1.)
3. The selected accent swatch dot in Create/Edit and Widget config.

Accent is stored per countdown; widgets choose their own accent in config. The six dots in the accent picker are palette samples, not applied accents; they are the only place where more than one accent hue may be visible. Home-list counts are 100% ink, no accent. Accent never fills a button, never colors a whole count, never exceeds 5% of screen pixels, and never applies more than one hue per screen.

## 3. Typography

Family: Inter Variable, weights 400 / 500 / 600 only. Bundle Regular, Medium, SemiBold (or the variable font). Set `fontFeatureSettings = "tnum"` on all counts and dates, `includeFontPadding = false`, and optical size `opsz = clamp(size, 14, 32)`. Do not use Inter Display on Android unless its tabular figures are verified; do not let Roboto substitute for numerals.

Tracking is `letterSpacing` in em; the table's percent is em × 100.

| Token | Size (sp) | Weight | Tracking | Line height (sp) | Use |
|---|---|---|---|---|---|
| `numeral-xl` | 72 | 600 | −3.5% | 76 | Detail hero, 3-digit count |
| `numeral-lg` | 56 | 600 | −3.5% | 59 | Detail fallback for 4-digit counts |
| `input-title` | 32 | 600 | −2% | 38 | Editable event title |
| `title-screen` | 28 | 600 | −1.5% | 34 | “Until”, empty-state heading |
| `title-section` | 20 | 500 | −0.5% | 26 | Calendar month, detail section |
| `item` | 17 | 500 | −0.2% | 24 | Event name in list, date value |
| `numeral-list` | 22 | 500 | −3% | 24 | Home row day count |
| `numeral-list-sm` | 18 | 500 | −2% | 20 | Home row 4-digit fallback |
| `numeral-cal` | 15 | 500 | 0 | 20 | Calendar day |
| `body` | 16 | 400 | 0 | 26 | Notes, form values |
| `action` | 15 | 500 | 0 | 22 | Back, Edit, Cancel, Save, Add |
| `meta` | 13 | 400 | 0 | 18 | Date under list name, detail date |
| `caption` | 12 | 400 | 0 | 16 | Helper text, inline validation |
| `eyebrow` | 11 | 500 | +8% | 13 | Uppercase event label, section and field labels |
| `micro` | 9 | 500 | +8% | 11 | Widget-only small label/date (dp, not sp) |

Uppercase is reserved for `eyebrow`, widget labels, and the fixed widget date formats. Body text is never tracked and never uppercase. App text is sp and honors font scale: display numerals (72/56) auto-size down to 56 if the line exceeds the content width at the current scale; every other text style wraps or grows rather than clipping.

### Numeral fit

Measured from Inter Variable: `D` = 0.7217 em, en dash (U+2013) = 0.5000 em, tabular digit = 0.6484 em. “D–168” is therefore:

`0.7217 + 0.5000 + 3 × 0.6484 = 3.1669 em`, minus 4 tracking gaps at −3% = **3.0469 em**.

At 28 dp this is **85.3 dp**. 30 dp would be 91.4 dp; with only 2.6 dp headroom it is rejected for the 2×2. The app hero is 72 sp, not 96: at font scale 1.0, 96 measures ≈291 dp and fails the 272 dp content column on a 320 dp screen. Use the sizes below, measured at L with “D–168”.

| Widget | Content width | Numeral S / M / L | Width at L | Headroom |
|---|---|---|---|---|
| 2×1 | 94 | 13 / 15 / 17 | 51.8 | 42.2 |
| 2×2 | 94 | 22 / 25 / 28 | 85.3 | 8.7 |
| 4×2 | 226 | 40 / 50 / 60 | 182.8 | 43.2 |
| 4×4 | 218 | 48 / 56 / 64 | 195.0 | 23.0 |

Widget numerals are Medium 500, tracking −3%, line height 105%. Widget type is specified in dp, not sp, so launcher scaling cannot clip a fixed layout; S/M/L is the accessibility control.

Four-digit counts use “D–999+”. For widgets, choose the largest step whose measured width is ≤ content − 4 dp: 2×1 L stays at 17; 2×2 drops from 28 (103.0) to 22 (80.9); 4×2 L stays at 60 (220.7); 4×4 drops from 64 (235.4) to 56 (206.0). App detail uses 72 for 3-digit and 56 for “D–999+” (at 320 dp width, 72 would leave only 7.1 dp for the 4-digit string). Numerals never ellipsize.

Format: `D–168` (en dash, no spaces), `D–0` today, `D+3` past. No leading zeros. Dates use locale medium format in the app; widgets use `12 JUN 2027` and `SAT 12 JUN 2027`, uppercase with +8% tracking.

## 4. Spacing

Base unit 4; rhythm 8.

| Token | Value | Use |
|---|---|---|
| `space-1` | 4 | Numeral internal gaps, tight pairs |
| `space-2` | 8 | Label to value, control to its label |
| `space-3` | 12 | Eyebrow to numeral, field underline gap |
| `space-4` | 16 | Row top/bottom, control insets |
| `space-5` | 24 | Screen margin, section start |
| `space-6` | 32 | Between form fields, header to content |
| `space-7` | 40 | Between major detail blocks |
| `space-8` | 48 | Hero to progress, destructive action |
| `space-9` | 64 | Config row height |

- Screen margin: **24 dp** left/right. Content column max width 560 dp, centered on tablets.
- Top bar: **56 dp**, no divider, no elevation.
- Content begins **24 dp** below the top bar.
- Section gap: **40 dp**; label to content: **12 dp**.
- List row: **80 dp**, hairline at the bottom.
- Form field gap: **32 dp**; value to underline: **12 dp**.
- Calendar: month header 44, weekday row 28, each date cell 44 × (width/7), selected circle 32.
- Primary button: 52 high, 2 dp radius.
- Widget config control rows: 64; preview stage: 300.

## 5. App screens

Theme follows the system; there is no manual toggle in v1. All screens are edge-to-edge: status and navigation bars transparent, system icon appearance dark on light / light on dark, no scrim. All vertical coordinates start below the status-bar inset; bottom actions sit above the navigation-bar inset.

### Home list

- Safe top + 20: eyebrow date, e.g. `FRIDAY, 11 DECEMBER`, 11/500/+8%, tertiary, x=24.
- 8 below: “Until” at 28/600, primary. “New” at 15/500, primary, right edge x=W−24, baseline-aligned with the title; 48×48 hit target.
- 32 below the title: section label `UPCOMING`, 11/500/+8% tertiary, x=24. Count on the right, optional, 11 tertiary tabular.
- 12 below: list, no container.
- Row: 80 high at font scale 1.0 (minimum; grows to fit above 1.0). Event name at 17/500/24, x=24, y=+16, ending 16 dp before the count column; date at 13/400/18 tertiary, y=+44. Count `D–168` at 22/500, all ink, right-aligned at x=W−24, vertically centered, in a reserved 76 dp column. One line each; names end-ellipsis. A `D–999+` count drops to 18 in the list.
- Hairline 1 dp at the row bottom, x=24 to W−24. No hairline above the first row or below the last.
- Press fills the full 80 dp row edge-to-edge with `selection`, no radius; text colors do not change.
- Header scrolls away with content. No sticky bar, no elevation change, no FAB.
- Empty: “Nothing ahead.” 28/600 centered at 35% of screen height; “New countdown” 15/500 centered 16 below it. No illustration.

### Countdown detail

- Top bar 56: “Back” 15/500 secondary at x=24; “Edit” 15/500 primary at W−24. 48×48 targets. No divider.
- 24 below bar: event eyebrow, 11/500/+8%, secondary, max 2 lines, end-ellipsis.
- 12 below: `D–168` at 72/600, primary; `D` in accent, remainder ink. 4-digit fallback 56.
- 24 below: full date, 13/400/18 tertiary.
- 48 below: progress block. Header row at 11/500/+8% tertiary: start date left, `168 DAYS LEFT` right. 12 below: 1 dp hairline track, 1 dp primary fill from x=24 to x=24+width×elapsed. Omit if no start date.
- 32 below: notes, 16/400/26, max width 480, primary. Paragraph gap 16.
- 48 below: “Delete countdown” 15/500 tertiary, 48-high target. Tapping changes the label in place to “Confirm delete” 15/500 primary for 4 seconds; a second tap deletes. No modal, no red fill, no animation.
- Content below the 56 dp bar scrolls; the bar stays fixed.

### Create / Edit

- Top bar 56: “Cancel” 15/500 secondary left; “Save” 15/500 primary right at 100% when valid, 35% when disabled. No title in the bar.
- 24 below: title input, 32/600/38, primary, single line, horizontal scroll. Placeholder “Event name” tertiary. 12 below: 1 dp rule, full content width — hairline at rest, primary when focused.
- 32 below: `DATE` eyebrow; 8 below: selected date, 17/500/24, primary. 24 below: calendar.
- Calendar spans x=24 to W−24, seven equal columns, no gaps.
  - Month header 44: month + year, 20/500, left; `‹` and `›` 20/500 at right, each 48×48 target, 12 apart. No month dropdown.
  - Weekday row 28: `M T W T F S S`, 11/500/+8%, tertiary, centered in each column.
  - Six rows × 44. Day numeral 15/500/20, tabular, centered. Out-of-month cells are empty.
  - Selected: 32 dp circle, accent 10% fill, numeral accent. Today: 1 dp × 12 dp primary underline, 4 below the numeral. If today is selected, suppress the underline; only the circle remains.
  - Month change crossfades the grid; no slide, no page curl.
- 32 below: `ACCENT` eyebrow; 8 below: six 20 dp dots, each in a 44×44 target, targets butted edge-to-edge (no gap), each with a content description of its tone name. Selected dot gets a 1 dp primary ring at 3 dp offset. No checkmark.
- 32 below: `NOTES` eyebrow; 8 below: multiline 16/400/26, primary, min height 96, no box.
- 24 bottom inset plus IME. The whole form scrolls; the top bar does not.

### Widget config

- Top bar 56: “Cancel” 15/500 secondary left; no right action. The only commit is the bottom “Add widget” button.
- Preview stage: full-bleed, 300 high, `selection` fill, 1 dp hairlines top and bottom. The selected widget is drawn at actual size, centered. For Transparent only, add a 1 dp preview-boundary guide at `text-primary` 12% — config screen only, never in the widget.
- 24 below stage: controls, x=24 to W−24, each row 64 high with a bottom hairline.
  - Order: Size, Background, Alignment, Text size, Accent.
  - Label 16/400/26 primary on the left; control right-aligned.
  - Size: `2×1 2×2 4×2 4×4`, 15/500. Selected primary with a 1 dp underline 3 below; unselected tertiary.
  - Background: `Clear · Frost · Paper` (maps to Transparent / Frosted / Paper), 15/500, same selection treatment.
  - Alignment: three 44×44 targets, each containing a 12×1 dp bar at left/center/right of a 24 dp box. Selected bar primary, others tertiary. No rings.
  - Text size: `S M L`, 15/500, same underline treatment.
  - Accent: six 20 dp dots on 44×44 targets, butted edge-to-edge, selected ring as in Create.
  - Every dot and alignment bar has a content description with its tone name or alignment.
- 16 above the bottom: “Add widget” 15/500, 52 high, full content width, 2 dp radius, `text-primary` fill, `bg` label. It launches the launcher pin request; no shadow, no gradient.
- Preview text updates with the 160 ms crossfade; background, size, and alignment change immediately.

## 6. Widget anatomy

| Widget | Outer | Padding (h × v) | Content | Label | Numeral S/M/L | Date |
|---|---|---|---|---|---|---|
| 2×1 | 110×40 | 8 × 4 | 94×32 | 9 | 13 / 15 / 17 | — |
| 2×2 | 110×110 | 8 × 8 | 94×94 | 10 | 22 / 25 / 28 | 9 |
| 4×2 | 250×110 | 12 × 8 | 226×94 | 11 | 40 / 50 / 60 | — |
| 4×4 | 250×250 | 16 × 16 | 218×218 | 11 | 48 / 56 / 64 | 11 |

All labels are uppercase, Medium 500, +8% tracking, 100% primary. Dates are tertiary. The count is `D–168`, Medium 500, −3%, 105% line height; `D` is accent, `–168` ink. No content sits outside the stated padding.

Insets are app-controlled; launcher host padding sits outside them and is never compensated with negative margins. Coordinates below are **inside the content box**: (0,0) is the padded top-left; add the widget padding for absolute positions. Common alignment: left = content x=0; center = centered in content width; right = content right edge. Every line is aligned independently; a long label never shifts the numeral. On 4×4 the progress rule is always full content width, regardless of alignment.

### 2×1 — 94×32
- At L, block 30 high, vertically centered: label line 10 at y=1; 2 gap; numeral line 18, y=13, ends y=31. S/M center their shorter block in the same 32 dp.
- Label: one line, end-ellipsis at 94. Fallback “COUNTDOWN”.
- No date. Numeral may not ellipsize; 4-digit rule applies.
- Left/center/right shifts label and numeral together. Nothing else in the widget.

### 2×2 — 94×94
- Label at y=0, line 12, one line, end-ellipsis.
- Date at bottom: line 11, y=83, format `12 JUN 2027`.
- Numeral is centered in the remaining band y=12…83: at L (line 29) top = 33.0.
- Align all three lines to the chosen edge; center alignment centers each line.
- No progress rule, no extra caption.

### 4×2 — 226×94
- At L, block 82 high, vertically centered: label y=6, line 13; 6 gap; numeral y=25, line 63, ends y=88; 6 bottom. S/M center their shorter block.
- No date; the wide format belongs to the numeral.
- Label one line, end-ellipsis. At L the numeral leaves 43.2 dp width headroom.
- Alignment applies to label and numeral. The label stays 11 dp at every alignment; it cannot collide with the numeral because both remain in the padded box.

### 4×4 — 218×218
- Label at y=0, line 13, one line, end-ellipsis.
- Numeral centered between label bottom (13) and progress top (188): at L (line 67) top = 67.0.
- Progress rule at y=188: 1 dp full-width tertiary hairline, 1 dp primary fill by elapsed fraction.
- Date at y=205, line 13, format `SAT 12 JUN 2027`, aligned with the text block.
- If no start date, omit the progress rule and center the numeral between 13 and date top 205: top = 75.5 at L; date stays at the bottom.
- This is the only size with a date and progress; do not add a second caption or a “days” unit.

### Backgrounds

- **Paper**: opaque `bg` (`#F7F6F2` / `#1A1917`), 1 dp border at `text-primary` 8%, 8 dp radius.
- **Frosted**: dark = `#FFFFFF` at 10% + 1 dp border `#FFFFFF` at 8%; light = `#FFFFFF` at 58% + 1 dp border `text-primary` at 8%. Flat tint only. Do not depend on blur; if API 31 host blur exists it may be added at 20 dp, but the flat tint must look correct alone.
- **Transparent**: no fill, no border, no scrim, no shadow. Theme ink is used as-is; contrast over wallpaper is not guaranteed, which is the user's explicit choice.

On Frost and Transparent, text contrast depends on wallpaper and cannot be guaranteed; Paper is the only AA-safe widget background.

Corner radius is 8 dp for Paper/Frost. Android 12+ hosts may clip to the system widget radius (≈28 dp); draw 8 dp, keep the fill full-bleed, and add no inner radius or shadow — the host mask is the only curve. No elevation. On all backgrounds, label/numeral are `text-primary`, date is `text-tertiary`, `D` is the chosen accent. Text never sits closer than the padding to any edge.

Truncation summary: labels end-ellipsis on one line; dates use the fixed abbreviations above and never ellipsize; numerals never truncate — they step down a size for “D–999+”. Fallback label is “COUNTDOWN”. Content description: “{label}, {n} days left”.

## 7. Motion

Exactly three interactions. No decorative motion.

| Interaction | Duration | Easing | Movement |
|---|---|---|---|
| Screen push / pop | 240 in / 200 out | `cubic-bezier(0.2, 0, 0, 1)` | 16 dp horizontal translation from the right + opacity 0→1; pop reverses. No shared elements. |
| Press / selection | 90 down / 140 up | linear | `selection` fill fades in/out. No ripple, no scale, no haptic on scroll. |
| Value change | 160 | `cubic-bezier(0.2, 0, 0, 1)` | Crossfade old→new: day count after edit, calendar month grid, widget preview text in config. No slide, count-up, or flip. |

Home-screen widgets update statically at midnight (RemoteViews cannot crossfade). Reduce-motion: all durations become 0; transitions cut, no other change. Nothing else animates — no stagger, parallax, spring, bounce, or ambient motion.

## 8. Avoid / generic-risk flags

1. **Material defaults.** Dynamic color, tonal surfaces, purple/blue accents, and `surface-container` tints break the monochrome system.
2. **Cards.** Elevated containers, 12 dp+ radii, shadows, and outlined cards turn this into a stock Android app.
3. **FABs, bottom navigation, icon-per-event rows.** Navigation is text; rows are typography and hairlines.
4. **Filled pill segmented controls and chips.** Selection is text weight plus a 1 dp underline; accent never fills a control.
5. **Decorative effect.** Gradients, glows, glassmorphism, illustrations, confetti, count-up and flip-clock numerals.
6. **Over-tracked everything.** Uppercase + 8% tracking belongs to 9–11 sp/dp labels only; body copy stays sentence case and untracked.

Generic-risk flags:
- A 16 dp radius on Paper widgets plus a shadow will read as a card. Keep 8 dp, 1 dp border, zero elevation.
- Cold off-white (`#FAFAFA`) or pure black reads “tech template.” Use the warm `#F7F6F2` / `#111110` pair.
- Accent creep is the fastest way to lose the direction: one hue, D only, 10% calendar tint, tiny swatch. Never a colored button or full count.

## 9. Final visual QA

1. **Contrast:** all text ≥ 4.5:1 on `bg` and `surface` in both themes. Expected: light primary 16.9/18.3, secondary 6.6/7.1, tertiary 4.9/5.3; dark 16.7/15.6, 7.9/7.3, 5.2/4.85; every accent on bg ≥ 5.29 light and ≥ 6.77 dark; selected-day accent on its 10% tint ≥ 4.63 light and ≥ 5.73 dark. Zero exceptions.
2. **Numeral fit:** at L, “D–168” measures 51.8 (2×1), 85.3 (2×2), 182.8 (4×2), 195.0 (4×4) dp against content 94/94/226/218. No ellipsis, no clipped ascender, ≥ 4 dp side headroom. 30 dp on 2×2 must not ship.
3. **Tabular proof:** “111” and “888” occupy identical width within 0.5 dp; right edges align within 0.5 dp across all list rows.
4. **Flatness:** elevation 0 everywhere; zero shadows, gradients, or blur-dependent visuals; filled areas are limited to the primary button, pressed row/option, selected-day 10% tint, config preview stage, and widget backgrounds. Hairlines exactly 1 dp, inset 24, using the token values.
5. **Margins:** 24 dp left/right at 360 dp; screen-level text left edges align within 0.5 dp; all spacing values come from the scale and land on the 4 dp grid; list rows exactly 80 dp at font scale 1.0, never clipped above it.
6. **Type discipline:** only the app scale table’s sizes/weights, with widget type per §6; ≤ 3 weights per screen (400/500/600); body 16/26; no app text below 9 sp or widget text below 9 dp; uppercase only on eyebrows, widget labels, and widget dates; at font scale 1.3 nothing clips (long labels may end-ellipsis), and display numerals auto-size down to 56.
7. **Accent discipline:** ≤ 1 applied accent hue per screen (the six picker samples are the only exception); accent pixels ≤ 5%; only the D glyph, the 10% selected-day fill, and the selected swatch dot. No accent button, full count, or large fill.
8. **Targets:** every non-calendar target ≥ 48×48; calendar day cells 44×44 at the 360 dp baseline, with the full cell tappable (documented exception); seven columns with no horizontal scroll; list row count and controls all hit-test correctly.
9. **Widget geometry:** content boxes 94×32, 94×94, 226×94, 218×218; padding 8/4, 8, 12/8, 16; radius 8; Transparent has exactly 0 fill and 0 border; Paper/Frost match the stated alphas and 1 dp border.
10. **Motion audit:** exactly three animated behaviors with 240/200, 90/140, and 160 ms timings; no ripple, scale, spring, stagger, parallax, or ambient motion; reduce-motion sets every duration to 0.
