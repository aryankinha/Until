# Feature selection (Phase 3)

Formula: `(user value × evidence strength) / (effort × identity risk)`, each 1–5. Hard constraints: no network/permission/account; no “not building” item. Full reasoning: `docs/research/00-synthesis.md` §3.

| Candidate | Value | Evidence | Effort | Risk | Score | Decision |
|---|---:|---:|---:|---:|---:|---|
| Post-date states: Today / N days since / PAST | 5 | 5 | 2 | 2 | **6.25** | Selected |
| Delete dialog names bound widgets | 4 | 5 | 1 | 1 | **20** | Selected |
| Widget presets (Number / Label / Date) | 4 | 4 | 2 | 1 | **8** | Selected |
| Pin true-size preview + placed confirmation | 4 | 5 | 3 | 1 | **6.67** | Selected |
| Widget platform polish: 2×1 count-only + 2×2 date/time | 3 | 4 | 2 | 1 | **6** | Selected |
| Date kinds Since / Every year | 5 | 5 | 4 | 3 | 2.08 | Deferred |
| Quiet archive flag | 4 | 5 | 2 | 2 | 5 | Merged into PAST (no flag) |
| Export/import (SAF JSON) | 4 | 5 | 3 | 2 | 3.33 | Deferred |
| Quick-add “in N days” | 3 | 3 | 2 | 1 | 4.5 | Deferred |
| Multi-day events | 3 | 4 | 4 | 3 | 1 | Deferred |
| Unit rollover / “1 year” | 3 | 3 | 2 | 2 | 2.25 | Deferred |
| Grouping (People/Trips) | 3 | 3 | 4 | 3 | 0.75 | Rejected |
| Milestones/badges | 2 | 3 | 2 | 2 | 1.5 | Rejected |
| Share-as-image | 2 | 2 | 4 | 3 | 0.33 | Rejected |
| Strings/RTL/localization | 4 | 5 | 3 | 1 | 6.67 | Quality prerequisite |
| Accounts/sync/notifications/alarms | — | — | — | — | — | Hard reject |

## Selected specs

1. `docs/features/post-date-states.md`
2. `docs/features/delete-rebind.md`
3. `docs/features/widget-presets.md`
4. `docs/features/pin-confirm.md`
5. `docs/features/widget-platform-polish.md`

Tall buckets, `SizeF` maps, and `setWidgetPreview` are deferred (API 35 + launcher matrix).

## Quality prerequisites

2×2 date+time fix; extras toggle/cap semantics; swatch 48; widget font units; RTL chevron/labels; correct stale docs; pin/delete empty-state choice. Calendar 48 at ≥360 remains a documented P2 exception.

## Rejected / deferred

Date kinds, export/import, quick-add, multi-day, milestones, grouping, share — reasons in synthesis §3/§5. No owner decision is required for the selected set.
