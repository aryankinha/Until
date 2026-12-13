# Feature selection (Phase 3)

Scoring: `(user value × evidence strength) / (effort × identity risk)`, each 1–5. Selection must satisfy the hard constraints (no network/permissions/accounts; no "not building" item). Evidence refs point to `docs/research/*`.

## Candidate scorecard

| Candidate | Value | Evidence | Effort | Identity risk | Score | Decision |
|---|---:|---:|---:|---:|---:|---|
| Post-date states: Today / N days since / quiet archive | 5 | pending | 3 | 2 | — | — |
| Milestones (100 d, 1 y) | 3 | pending | 2 | 3 | — | — |
| Pin-and-confirm + true-size preview | 4 | pending | 3 | 1 | — | — |
| Widget presets (number / +label / +date) | 4 | pending | 2 | 1 | — | — |
| Delete dialog names bound widgets + rebind | 4 | pending | 1 | 1 | — | — |
| 2×1 count-only + tall bucket + SizeF map | 3 | pending | 3 | 1 | — | — |
| Quick-add | 2 | pending | 2 | 1 | — | — |
| Local JSON export/import | 3 | pending | 3 | 2 | — | — |
| Share-as-image | 2 | pending | 4 | 3 | — | — |
| Android 15 generated widget preview | 2 | pending | 1 | 1 | — | — |
| Lightweight grouping | 3 | pending | 4 | 3 | — | — |
| Strings/RTL/localization | 4 | pending | 3 | 1 | — | — |
| Baseline profile/R8/macrobenchmark | 2 | pending | 2 | 1 | — | — |

## Hard rejections (log, do not implement)

Accounts, sync, cloud, notifications/alarms, recurring events, calendar import, weather, habits, live wallpapers, theme marketplace, icon packs, ads, paywall, widget collections, AI, lock-screen widgets. Add to `docs/research/needs-user-decision.md` only if evidence is strong.

## Decision log

Pending research synthesis. Selected features will get `docs/features/<name>.md` specs.
