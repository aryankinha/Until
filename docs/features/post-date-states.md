# Feature spec — post-date states

## 1. Problem and evidence

A countdown reaches zero and the product goes blank: home shows `0 d`, the detail hero shows `0 days`, and the next day it is just a grey `1 d ago`. The emotional peak is the day and the day after. The category abandons it; the app currently deletes the event on the user's command and never marks the moment.

Evidence:
- `docs/audit/04-competitive.md` GAP-2: “the day after the date is undesigned”; past events archive/delete or go grey (Widgetsmith, Countdown).
- `docs/ux-audit.md` P2.4: past rows differ only by colour; `One year in / 134 d` reads as upcoming.
- `docs/ux-flows.md` journey: past date has no emotional state.
- `docs/research/04-ux-behavior.md` §1–3: day-of review, post-date silence, count-up demand; `docs/research/01-competitors.md` §6: past-event widget complaints and memory keepers.
- Apple HIG: design the zero/today state and use a short, matching haptic; no looping motion.

## 2. Identity fit

Strengthens “one number, one line of context” by making the number meaningful at zero, and “the widget is the object” by carrying the state to the widget. No cards, shadows, second accent, or new surface. “Today” replaces the numeral as the single dominant element; it is not a second number.

## 3. User story and flow

As someone whose event is today, I want the app and widget to say **Today**, and tomorrow to say **1 day since**, so the date does not collapse into a meaningless zero.

- Home: upcoming count; at 0 the row reads `Today`; after 0 it reads `N d since` in secondary. A `PAST` section label separates the past.
- Detail: hero reads `Today` (56 sp) on the day; `N days since` after; the date remains.
- Widget: value `TODAY` on the day; `N d since` after; extras hidden when past; empty/bound rules unchanged.
- Cancel/back: none; no new flow.
- Before: `0 d` / `1 d ago`. After: `Today` / `1 d since`.

## 4. UI states

| Surface | Default | Empty | Today | Past | Compact | Dark | 2.0× |
|---|---|---|---|---|---|---|---|
| App home | count + d | empty CTA | `Today` | `N d since`, secondary, PAST label | same | same | row grows; no clip |
| Detail | hero count + days | n/a | `Today` 56 sp, date | `N days since` | n/a | same | 56 sp scales safely |
| 2×1 | count + d | TAP TO CHOOSE | `TODAY` small | `N d since` | no title | same | 11 dp floor |
| 2×2 | title/count/date | TAP TO CHOOSE | `TODAY` + date | `N d since` | one extra | same | 11 dp |
| 4×2 | title/count/date | TAP TO CHOOSE | `TODAY` + date | `N d since` | 3 extras hidden | same | 13 dp |
| 4×4 | title/count/date/extras | TAP TO CHOOSE | `TODAY` + date | `N d since` | 3 extras hidden | same | 13 dp |

- Copy: `Today`, `1 day since`, `N days since`, `PAST` (uppercase eyebrow).
- Type: `Today` uses `heroNumber.copy(fontSize = 56.sp, lineHeight = 64.sp)` in detail; widget value uses a smaller `TODAY` fit; past uses the normal numeral + suffix.
- Color: `Today` uses ink; the date/suffix remain muted; no accent added. Past is secondary, not a warning color.

## 4b. Timed events and affixes

- `TODAY` replaces the hero only when the displayed amount is 0. A Hours/Minutes widget with an 18:00 event at 09:00 still counts `9 h`; the word appears only when the time-of-day residual is 0 (or the event has no time and the civil date is today).
- When Today is active, prefix/suffix/affix are hidden; the title/date remain. `D–`/`In`/unit do not sit beside the word.
- Past timed units keep the normal suffix (`9 h since`), not `TODAY`.

## 5. Data and migration

No new field. Past events remain stored; no archive flag in this pass. `daysBetween` already returns a signed value; no migration. Widget settings unchanged. Existing past widgets render the new suffix. Backup unchanged.

## 6. Accessibility

- Content descriptions: “Today, {title}” / “{n} days since {title}” / “{n} days left, ends {date}”.
- TalkBack reads the past label as a heading; the row remains one focus target.
- 2.0×: detail `Today` 56 sp; home row grows; widget floor 11 dp.
- No color-only meaning: the word `Today`/`since` is explicit.

## 7. Battery / privacy

No new permissions, network, alarms, notifications, or foreground service. Widget update cadence unchanged; the midnight broadcast already re-renders. Data safety stays “no data collected”.

## 8. Tests

- Unit: `daysBetween` 0; `formatDayCount`/`unitDescription`; today/past widget detail.
- Widget: today and past render for 2×1/2×2/4×2/4×4 light/dark; extras hidden.
- Manual: home row at 0, today, past; detail; widget; 2.0×; 320 dp.
- Regression: upcoming rows and sorting unchanged.

## 9. Rollback

UI copy/states only; no schema. Revert the renderer/home/detail changes; data remains. The `PAST` label is presentation only.
