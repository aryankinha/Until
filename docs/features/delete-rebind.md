# Feature spec — delete dialog names bound widgets

## 1. Problem and evidence

Deleting an event silently blanks every widget bound to it; the user is not told which or how many. The widget then shows `TAP TO CHOOSE`, which is recoverable, but the loss is invisible at the moment of deletion. Evidence: `docs/audit/01-codebase.md` P1.1; `docs/ux-flows.md` delete journey; `docs/ux-audit.md` P1.1. The widget is the object; deleting an event must be honest about the objects it affects.

## 2. Identity fit

Strengthens “the widget is the object” without a new surface, card, or color. The dialog stays material/quiet; no warning color beyond the existing danger action.

## 3. User story and flow

As someone deleting an event, I want to know that two home-screen widgets will ask me to choose again, so I can decide before deleting.

- Detail → Delete → dialog body: “This removes the countdown from Until. It cannot be undone.” + if bound: “2 widgets will ask you to choose a countdown.”
- Confirm deletes; widgets show TAP TO CHOOSE; tapping opens config.
- Cancel closes; no change.
- If no widgets: existing copy.

## 4. UI states

| State | Copy |
|---|---|
| 0 widgets | Existing “This removes the countdown from Until. It cannot be undone.” |
| 1 widget | “1 widget will ask you to choose a countdown.” |
| N widgets | “N widgets will ask you to choose a countdown.” |

- Type: `body`/`rowMeta`; tertiary/secondary; no icon.
- The confirm button remains `Delete` in danger.
- TalkBack reads the count as part of the dialog.

## 5. Data and migration

Add `WidgetStore.countBoundTo(countdownId): Int` reading existing per-widget settings. No schema change, no migration, no new key.

## 6. Accessibility

Dialog text announces the count; buttons unchanged; 48 dp targets; 2.0× wraps.

## 7. Battery / privacy

No change; local read only.

## 8. Tests

- Unit/Android test for `countBoundTo` (or a pure helper if the store needs a Context).
- Manual: 0, 1, 2 widgets; delete; tap empty widget; config rebind.
- Regression: per-widget settings survive unrelated deletes.

## 9. Rollback

Remove the count sentence and helper; no data impact.
