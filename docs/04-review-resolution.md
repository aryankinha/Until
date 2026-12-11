# Review resolution

The independent review in `03-review.md` raised no ship blockers. Every should-fix item was addressed before the final release build:

1. **Widget retargeting** — a widget with a stale explicit countdown id now renders its empty state (`UNTIL`, `—`) instead of silently adopting another event. Only a widget with no selection falls back to the soonest upcoming event.
2. **Widget colour/contrast** — the numeral is always theme ink; the configured accent colours the `D–` prefix. Accent tones use their theme-aware light/dark variants. The Paper swatch was removed, dark Frost is now a 30% black scrim, and widget label/date/numeral colours are theme resource colours. Auto follows the event's own accent.
3. **Rotation/draft loss** — the navigation stack is a `rememberSaveable` list of routes, and the widget intent extra is only consumed on a fresh launch. Rotation/theme recreation keeps the current screen, and an in-progress edit draft survived a landscape rotation in verification.
4. **2×1 alignment** — alignment is hidden for compact (one-row) widgets, where the layout is intentionally fixed as label left / count right.
5. **Selected calendar day** — now a 12% accent tint with an accent numeral drawn as a sibling of the circle, so large font scales do not clip it.
6. **Touch targets and semantics** — text actions, icons and chevrons are 48 dp; calendar cells 44 dp; swatches 44 dp. Inline options and swatches use `selectable`/`selectableGroup` so the active choice is announced, and the calendar day exposes its selected state.
7. **Night widget picker** — added `layout-night/widget_preview.xml` with light ink over the night paper background.
8. **Fixed top bars** — Cancel/Save stay outside the scroll area on both the editor and the widget configuration screen.
9. **TalkBack** — the event field has an accessible name; calendar descriptions use localized long dates and append "today".
10. **No-widget wakeup** — the scheduler returns early and cancels the midnight alarm when no widget is placed.
11. **Formatting/dead code** — `dayPrefix`/`dayNumber` are shared by the app and widget and covered by tests; the unreachable widget branch and unused `deleteAll` helpers were removed.
12. **Documentation drift** — `02-visual-system.md` now carries a Shipped v1.0 deltas section.

Re-verified after the fixes: debug/release builds, unit tests, lint, create/edit/delete, rotation draft retention, widget light/dark theme change, accent prefix, 2×2/4×2 layouts, midnight rollover, fixed top bars and compact alignment suppression.
