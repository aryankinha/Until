# Doc drift

Verified against code at the 1.3.0 feature pass (post-Gate B).

- `docs/02-visual-system.md` still says dark `#111110`, hero 72, rows 80, config rows 64, widget radius 8/16. Code is dark `#0C0C0B`, hero 80, rows 84 min, config 58, system radius on 31+.
- `docs/UNTIL-SYSTEM-REPORT.md` is current for 1.3.0 (5); re-verify after further feature work.
- `docs/design-system.md` target vs shipped is marked in §11.
- `docs/07-secondary-metrics-design.md` remains design intent + shipped deltas, not full implementation detail.

- `docs/00-*`/`01-*`/`02-visual-system.md` remain design-history documents; `docs/design-system.md` and the system report are the current shippable references.
