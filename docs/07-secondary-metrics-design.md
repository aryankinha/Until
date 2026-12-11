# Until — Secondary Metrics (widget extras)

v1.2, widget-only. Supersedes the first pass: remainders not totals, weeks in Format, seconds as a clock, split-footer corner, inline config letters.

**Decisions.** Off by default; `None` is byte-identical to v1.1. Extras are `D H M S`, remainders below the primary; weeks is a Format. Caps 3 / 1 / 0 for 4×2·4×4, 2×2, 2×1; `Right` default, plus `Below` and `Corner`. Type 10 dp/500/+6 %/12 (9/11 on 2×2), value secondary, unit tertiary, never accent.

*Marginalia*, a right column, wins: it fills the 4×2's dead right side without a new layer. A ticker bar is rejected as a container.

## Model

- Extras are **only smaller units** than the hero: Days → `H M S`; Weeks → `D H M S`; Hours → `M S`; Minutes → `S`; Months → none.
- Each value is the **remainder after every larger displayed unit**, including the primary: 112 d 06:22:15 reads `112` + `6H · 22M · 15S`, never beside `16W`.
- The primary is excluded by construction; no unit repeats. Zeros are omitted; past events hide extras and restore v1.1.
- Weeks ships as Format `w`; as an extra it would always be 0 or a restatement.

## Anatomy

Tokens `extra` 10/500/+6 %/12 and `extra-sm` 9/500/+6 %/11, tabular, no zero-padding. Value `text-secondary`, unit and separator `text-tertiary`. Uppercase gains one domain: micro-unit letters.

| Size | Content | Max | Right | Below | Corner |
|---|---|---|---|---|---|
| 2×1 | 94×32 | 0 | — | — | — |
| 2×2 | 94×94 | 1 | — | ✓ | — |
| 4×2 | 226×94 | 3 | ✓ | — | ✓ |
| 4×4 | 218×218 | 3 | ✓ | ✓ | ✓ |

Rejected cells are absent, never degraded: 2×2 Right leaves ~30 dp for a 25 dp numeral; 4×2 Below needs 116 dp of 94; 2×2 Corner leaves 3 dp.

**Right (4×2).** 56 dp column at x = 170…226; hero aligns inside 0…154. Values right-aligned at 216, units left-aligned at 218 in an 8 dp gutter, clock flush at 226. Rows on a 12 dp pitch (1 = 12, 2 = 24, 3 = 36), centred on the hero's line box, 16 dp clear. No separators; the column is fixed, so the hero never moves. **4×4:** 64 dp column (x = 154…218), centred in 13…188.

**Below.** 4×4: one row at y = 170, ` · ` with 6 dp either side, hero centred in 13…164, date at 205. 2×2: label 12 / 6 / hero 25 / 6 / extras 11 / 6 / date 11, centred. Count changes width, never height.

**Corner.** Bottom-right, sharing the details line as a split footer: details left, extras right, baselines aligned, alignment ignored. 4×2 y = 82, 4×4 y = 205. Width 174 of 226; 179 of 218, so the date never truncates.

**2×1.** No extras or rows; stored selections never render.

**Hero shift.** Right and Corner never resize the numeral. Below steps it down `×0.86`, even dp, floored at S: 2×2 22/22/24, 4×4 48/48/56. 4×2 has no Below and stays 40/46/52.

## Live seconds

**A residual clock: `H:MM:SS`, `MM:SS` under an hour. Never total seconds.** Nine million seconds is seven digits; `2,692:15:22` is the same failure with colons. Anchored to the largest unit, its hour field is 0–23 (0–167 only for Weeks without Days) and never wider than three digits.

Not a wall clock: never the top row, 10 dp, secondary not ink, no leading hour zero, counting down, resetting daily at the event's time-of-day. Use `Chronometer`, `countDown`, base = `elapsedRealtime + residual`; zero extra wakes. Re-base at the target's time-of-day too, or it sits at `00:00:00` until the next day. Seconds and Hours/Minutes never coexist.

## Config

Two rows after Details, hidden when irrelevant; the default keeps nine.

**EXTRAS** — 64 dp row, `D H M S` at 15/500, 44×44 targets butted. Selected = primary + 1 dp underline 3 dp below, glyph width; unselected tertiary; unavailable 30 % and inert. The primary's letter is **absent**. At cap the label reads `EXTRAS · 3/3`. `Months` and 2×1 hide the row.

**PLACEMENT** — `Right / Below / Corner`, same underline pattern as Background, filtered by size; hidden on 2×2 and whenever extras are None. Changing Format clears selections no longer smaller than the primary. Resizing 4×4 → 2×2 keeps three stored, renders the first, shows `1/1`.

## Anti-clutter rules

1. Four layers is the ceiling: label, hero, details, extras.
2. Never accent, weight 600, or a size above 10 dp.
3. No pill, plate, divider, or shadow. Quiet is spacing.
4. No word after a value; one letter, one clock.
5. No restated totals; decomposition reads as one sentence.
6. Extras off must look exactly like v1.1.

## QA

1. None: pixel diff vs v1.1 is 0.
2. Type 10/12 or 9/11, 500, +6 %, tabular.
3. Worst-case row ≤ 67 dp; Corner footer untruncated.
4. Right column: edges within 0.5 dp, flush right, 56/64 dp fixed.
5. Below: numeral = 0.86 × token ±1 dp, never below S.
6. Clock width varies < 0.5 dp at 59/09/00 seconds.
7. Zero accent pixels; extras ≥ 4.9:1 on Paper.
8. ≤ 3 extras, ≤ 22 % width, ≤ 5 text elements.
9. Config: 9 rows at None, 11 max, targets ≥ 44×44.
10. Months, 2×1, past: no extras; no `0` printed.



## Shipped deltas (v1.2)

The product brief, not this exploration, decided two semantics: extras are **totals of the same count**, not remainders, and **weeks is both a Format and an extra**. Everything else follows the anatomy with these size rules:

- 2×2: one extra on a single footer line; it replaces the details line, follows the hero's alignment, and uses 10 dp text-secondary because it is the only secondary. The placement row is hidden, with a permanent one-line caption.
- 4×2: up to three, Right rail or Corner split footer. Below is not offered because the card has no vertical room.
- 4×4: up to three, Right rail or Below row. Corner degrades to Right if a stored setting arrives from a resize.
- Extras are `text-faint`; when they appear the date steps up to `text-muted` so the date still outranks the residual. The Right rail is right-aligned as one column, with no grouping commas (`6766h`) and a 4 dp gap above the clock.
- Config is an inline `W D H M S` row with a `3/3` cap, not a popup; Placement is always reserved and dims when Extras is empty.
- Live seconds is a `Chronometer` residual in the largest selected unit, not a wall clock; it never appears in the 2×1. A rebase alarm is armed at the event's time of day as well as midnight.
- Past events keep the primary `… ago` line and hide extras, so no figure reads as a future count.
