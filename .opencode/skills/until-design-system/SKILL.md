---
name: until-design-system
description: Use before ANY UI, widget layout, or visual change in Until. Gives the ink-on-paper tokens, six principles, and a pass/fail checklist.
---

# Until design system

Source of truth: code at the current commit. Research: `docs/research/02-apple-design.md`, `docs/design-system.md`, `docs/audit/01-codebase.md`, `docs/ux-audit.md`. Verify tokens against `ui/theme/Theme.kt` and `res/values*/colors.xml`; code wins.

## Six principles

1. One number, one line of context. Hierarchy from scale and spacing, not containers or colour.
2. Ink on paper: flat, 1 dp hairlines, zero elevation; no cards, shadows, gradients.
3. Whitespace is the layout: 24 dp screen margins, 4/8 dp rhythm.
4. Numerals are the interface: Inter, tabular figures, tight tracking, one dominant count.
5. Restraint: one applied accent, small type set, three motion behaviours, no loops.
6. The widget is the object: each widget keeps its own settings; never silently retarget a deleted event.

## Color (actual code)

| Token | Light | Dark |
|---|---|---|
| background | `#F7F6F2` | `#0C0C0B` |
| surface | `#FCFBF8` | `#161615` |
| raised | `#FFFFFF` | `#1D1D1C` |
| text | `#171714` | `#F3F2ED` |
| secondary | `#5B5852` | `#ABA7A0` |
| tertiary | `#66625A` | `#95918A` |
| hairline | 10% ink | 12% white |
| fill | 6% ink | 8% white |
| danger | `#A64533` | `#D98674` |

Tones: Ink, Slate, Moss, Clay, Ocean, Plum. Accent is only the unit suffix/prefix, the selected calendar day (10% tint), and the selected swatch. Never fill a button or a whole count. Accent on Frost is forbidden.

Widget: ink 100%, muted 70%, faint 65% in resources. Frost light `#B8FFFFFF` (72%), night `#B8000000` (72%); Paper opaque. No blur. No faint/accent on Frost; use muted/ink.

## Type

Inter / Inter Display only. All numerals `tnum`; `includeFontPadding = false`.

| Role | Size / line | Weight |
|---|---|---|
| heroNumber | 80/84 | 500 |
| wordmark | 30/34 | 600 |
| heroUnit | 18/24 | 500 |
| rowTitle | 17/22 | 500 |
| rowNumber | 24/28 | 500 |
| rowMeta | 12.5/16 | 400 |
| body | 15/21 | 400 |
| action | 14/18 | 500 |
| option | 13/18 | 400 |
| eyebrow | 11/15, +0.13 em | 500 |

Widget floor: 11 dp. Responsive curve: square base 25 ×1.18, wide 50 ×1.45, large 58 ×1.25; clamp by digit count. Suffix 11–20, label 11–16, date/extras 11–13. S/M/L is 0.9/1.0/1.10.

## Space and shape

- 4 dp base, 8 dp rhythm; 24 dp margins; max content 560 dp.
- Home row `heightIn(min=84.dp)` + 12 dp vertical padding; grows at font scale.
- Config row 58 dp; label 94 dp; top bar 56 dp; button 52 dp.
- Touch target ≥48 dp; underline stays glyph-width.
- Radii 8/14/16/20/circle; widget corners use `system_app_widget_background_radius` on 31+, 16 dp fallback. Elevation 0.

## Motion + haptics

- Entrance 320 ms cubic-bezier(0.22, 0.61, 0.36, 1), 6 dp rise; press 140/120 ms; screen 320 ms. Gate on `ValueAnimator.areAnimatorsEnabled()`.
- No looping motion. No per-row infinite animation.
- Haptics: `VIRTUAL_KEY` primary, `CONFIRM` save, `REJECT` blocked action; no VIBRATE permission; widgets cannot vibrate.

## Pass/fail checklist

- [ ] One dominant number; secondary metrics quieter.
- [ ] No cards/shadows/gradients; hairlines 1 dp; elevation 0.
- [ ] 24 dp margins; 4/8 rhythm; no off-grid one-offs without reason.
- [ ] Text ≥11 dp in widgets; app body ≥15 sp; no truncated critical text.
- [ ] 48 dp targets; TalkBack content descriptions/state; 2.0× font scale; light/dark.
- [ ] Accent ≤1 hue, ≤5% pixels; no accent on Frost.
- [ ] Widget 4×2/4×4 filled, not caption-sized; empty state actionable.
- [ ] Reduced motion; no new permissions/network; build/test/lint pass.
