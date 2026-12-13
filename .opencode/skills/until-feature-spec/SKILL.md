---
name: until-feature-spec
description: Use before coding any Until feature. Produces the required spec covering problem, evidence, states, widget impact, migration, accessibility, battery, privacy, tests, and rollback.
---

# Until feature spec template

Write the filled spec to `docs/features/<kebab-name>.md` before touching code. No section may be empty; say "none" with a reason.

## 1. Problem and evidence

- User problem in one sentence.
- Evidence: 2+ sources (research URL, review quote, measurable audit issue, code file:line). No evidence = reject or defer.
- Who feels it: new user / returning user / widget-on-home user.

## 2. Identity fit

- Which of the six principles does it strengthen?
- Does it add a card, shadow, second accent, engagement bait, or a new surface? If yes, stop.

## 3. User story and flow

- `As a …, I want …, so that …`
- Entry, success, empty, loading, error, past/today, cancel, back.
- Before/after journey map; tap count.

## 4. UI states (app + widget)

| Surface | Default | Empty | Past/Today | Compact | Dark | 2.0× |
|---|---|---|---|---|---|---|
| App | | | | | | |
| 2×1 | | | | | | |
| 2×2 | | | | | | |
| 4×2 | | | | | | |
| 4×4 | | | | | | |

- Exact copy, type role, color token, spacing.
- Widget: content priority, extras, placement, empty-state tap, content description.

## 5. Data and migration

- New fields/defaults; old settings must deserialize.
- Store keys; pending pin; per-widget vs per-event scope.
- Export/backup impact.

## 6. Accessibility

- TalkBack label/state/role; reading order; 48 dp targets; 2.0×; reduced motion; RTL.

## 7. Battery / privacy

- Network/permissions: must stay none.
- Widget update cadence; no foreground service/exact alarm/per-second RemoteViews.
- Data safety: no collection.

## 8. Tests

- Unit tests for domain rules (countdown-semantics).
- Compose/UI tests or manual steps.
- Widget screenshots at 2×1/2×2/4×2/4×4, light/dark, 1.0/2.0.

## 9. Rollback

- How to disable/remove without data loss; migration back-out.
