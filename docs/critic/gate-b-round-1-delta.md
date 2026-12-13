# Gate B — delta re-check (failed)

Critic: same `opencode-go/glm-5.3` reviewer, read-only. Commit: `948a2f0`.

```
SCORE: 5/10 (hard cap applied; dimensional sum 7.5)
VERDICT: FAIL
```

**New blocking issue (verified live on the project's own QA target):**

1. **Pin binding regressed — `bindPinned` never binds on the Pixel-family launcher.** — Evidence: full gate passes at 948a2f0 (BUILD SUCCESSFUL, 14/14 tests, lint 0 errors, artifacts verified: dex CRCs match HEAD, 16 KB aligned, no INTERNET). But I drove the pin flow end-to-end on the Pixel 8 API 36 emulator (nexuslauncher): pinned "End Game" from its detail page → the sheet previewed "END GAME · 166 d" → confirmed → the "Widget added" toast fired, yet the placed widget (id 13) shows **"TODAY EVENT"** (auto-bind fallback), no prefs entry was saved, and `pending_pin="future"` was never cleared. `dumpsys activity broadcasts` shows the PINNED intents delivered with **no extras** (835 other broadcasts in the same dump do print `(has extras)`), so `bindPinned` exits at the `INVALID_APPWIDGET_ID` guard. The documented contract promises `EXTRA_APPWIDGET_ID`, but the reference launcher doesn't send it — while the eaa1826 sweep demonstrably bound pins correctly on this same launcher (ids 9/10 prefs are sweep-saved defaults). Pinning from Home only *appears* to work because the fallback coincides with first-upcoming; pinning from a detail page silently places the wrong event — exactly the "no silent retargeting" principle this project forbids. The changelog's new claim "the countdown binds only the widget ID the launcher confirms" is a claimed behavior I cannot reproduce. — Fix: keep the confirmed-ID path, but reinstate a TTL-guarded fallback on the next `APPWIDGET_UPDATE` (unconfigured fresh id + live pending pin → bind + clear, e.g. inside `CountdownWidgetProvider.onUpdate`), and soften the docs claim to note launcher-dependent callback extras.

Also verified in this delta (all pass): `bindPinned` guard/cleanup logic as written, `Chevron`/`MiniChevron` RTL mirroring, `Start/Center/End` alignment labels now matching the docs claim, the 9 boundary asserts in `WidgetGeometryTest` (all consistent with `kindFor`), report test count 14, doc-drift/selection-prerequisite fixes, and the refreshed Play screenshots are genuinely 1.3.0 content (OCR'd). No new permissions; settings/countdown storage untouched; no push (still ahead 9).

Note: live pin tests placed widget ids 11–13 on the **emulator only** (the sanctioned automated-run target; the OnePlus phone was not touched); artifacts under `artifacts/critic/`. The prior 9.0/10 PASS stands for `eaa1826`; `948a2f0` must be fixed before Gate B can pass.
