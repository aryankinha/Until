# Feature spec — widget presets

## 1. Problem and evidence

The widget configurator has 11 rows; a first-time user cannot tell which rows matter. Presets are the lowest-effort way to make the object visible before the form. Evidence: `docs/audit/04-competitive.md` ST-2 (show the artifact), recommendation #1; `docs/ux-flows.md` config journey; `docs/ux-audit.md` config friction. No new widget state.

## 2. Identity fit

Presets are text actions above the existing live preview, not cards. They set the same seven fields; the preview remains the product. No new accent, no container.

## 3. User story and flow

As a first-time widget user, I want three obvious starting points — **Number**, **Label**, **Date** — so I can see the widget before reading eleven rows.

- Open config → preview → `START WITH` row → tap `Number` / `Label` / `Date`. The row sits between the preview and the Countdown row. The row sits between the preview and the Countdown row.
- Settings update immediately; preview changes; Save persists.
- The form remains available below; no “More options” collapse in this pass.
- Preset selection is derived from the current settings; no new stored field.

Definitions (preserve countdown, unit, background, alignment, scale, color, placement):

| Preset | showTitle | affix | details | extras |
|---|---|---|---|---|
| Number | off | None | None | empty |
| Label | on | Unit | None | empty |
| Date | on | Unit | Date | empty |

## 4. UI states

- Row label `START WITH`, 11 sp eyebrow.
- Three text options at 14 sp medium; selected = ink + 1 dp underline; unselected = secondary.
- No selection if the current combination matches none.
- 48 dp targets; row wraps at 320 dp.
- Dark and 2.0×: same text scale; no clip.
- No presets on 2×1? Config is hidden on 2×1 anyway; 2×2 gets presets, but Number/Label/Date all render in one line.

## 5. Data and migration

No model change. A pure `WidgetPreset`/`applyPreset` function can be unit-tested. Existing settings remain valid; presets only copy fields.

## 6. Accessibility

Radio group/selectable semantics; selected state; labels read `Number`, `Label`, `Date`; 48 dp; no color-only selection.

## 7. Battery / privacy

None; config only.

## 8. Tests

- Unit: preset → settings mapping; preserves countdown/unit/background.
- Manual: each preset updates preview; Save persists; reopen; rotation.
- Regression: extras/placement/details still work.

## 9. Rollback

Remove the preset row and pure function; no data impact.
