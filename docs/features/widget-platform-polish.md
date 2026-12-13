# Feature spec — widget platform polish (2×1 count-only, 2×2 date/time)

## 1. Problem and evidence

Two real launcher states are wrong:

- A 2×1 is ~130×102 dp on a 5×4 grid; it currently falls into the square layout and wastes the strip with a title/date composition built for a square. Evidence: `docs/research/03-android-platform.md` §5/§6; `docs/research/06-gap-debt.md` P1.5.
- The 2×2 date+time still has `maxLines="1"`/`ellipsize="end"` in `widget_square.xml`; the report/changelog claim it wraps. Evidence: `docs/research/06-gap-debt.md` P2.2.

A count-only 2×1 and a two-line 2×2 are the smallest honest fixes. Tall buckets, `SizeF` maps, and generated previews are deferred (see synthesis).

## 2. Identity fit

The 2×1 becomes one number + unit, the purest expression of the identity. The 2×2 gets two lines only when the user chose Date + time; no new container or colour. No cards/shadows.

## 3. User story and flow

As someone using a narrow widget, I want the count to fill the strip, not a title/date miniature. As someone using a 2×2 with Date + time, I want the full line readable.

- 2×1: hide title/date; show the numeral + prefix/suffix at a larger size; extras none.
- 2×2: date/time wraps to two 11 dp lines; the footer height grows; no ellipsis for normal en-US.
- Empty 2×1: `TAP TO CHOOSE` tap target still config.
- No new flow.

## 4. UI states

| Surface | Default | Empty | Past/Today | Dark | 2.0× |
|---|---|---|---|---|---|
| 2×1 | count + d, no title/date | TAP TO CHOOSE (compact) | count + since/Today | same | floor 11, no clip |
| 2×2 | title + count + date/time (two lines at 11 dp runtime; XML placeholder 11 sp) | TAP TO CHOOSE | Today/since | same | 11 dp, wraps |
| 4×2/4×4 | unchanged | unchanged | feature 1 states | unchanged | unchanged |

- 2×1 value base 36 (responsive 1.0) instead of 18; suffix 11–14. 3 digits + suffix must fit content width; clamp.
- `kindFor`: compact when `w < 200 && h < 150`; square when `w < 200` (2×2/2×4); wide/large unchanged. This makes a real 2×1 compact; a 2×4 remains square for now. The 130×102 estimate traces to `docs/audit/03-android.md` §1 (5×4 grid), not the Android platform report.
- 2×2 date: `layout_width=match_parent`, `maxLines=2`, `ellipsize=end`, 11 sp; `formatWidgetDetails(shortDate=true)` unchanged.

## 5. Data and migration

No schema. `WidgetSettings` unchanged. Existing 2×1 widgets get the new composition; 2×2 date/time becomes readable. Per-widget settings survive.

## 6. Accessibility

- 2×1 content description includes the count and event; tap opens detail/config.
- 2×2 two-line date at 11 dp; TalkBack root summary already hides children.
- 2.0×: 2×1 floor 11; 2×2 date wraps; S/M/L remains.
- No color-only state.

## 7. Battery / privacy

No new permission/network/alarms. Renderer only.

## 8. Tests

- Unit: 2×1 kind selection at 130×102; 2×2 at 130×220; wide/large unchanged.
- Widget screenshots: 2×1, 2×2 date+time, light/dark, 1.0/2.0; 4×2/4×4 regression.
- Manual: resize 2×1↔2×2; empty state; TalkBack.

## 9. Rollback

Revert `kindFor` threshold, compact sizes, and square XML; no data impact.
