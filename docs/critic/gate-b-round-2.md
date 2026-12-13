# Gate B — build review, round 2

Critic: same `opencode-go/glm-5.3` reviewer, read-only. Commit: `db0d7ac`.

```
SCORE: 9.5/10
DIMENSIONS:
- Product: 2/2 — All five features verified live at db0d7ac, including the previously broken pin binding: I pinned End Game from its detail page; the placed widget (id 15) renders "END GAME · 166 d · FRI 28 MAY 2027", prefs saved 15 → "future", pending pin cleared. Author's pin2-* captures corroborate (sheet → toast → home, OCR'd). Specs cite research evidence throughout.
- Design: 2/2 — No design changes this delta; round-1 verification stands (baseline/after discipline, token-consistent additions, small pixel deltas).
- Correctness: 1.5/2 — Full gate reproduced: BUILD SUCCESSFUL, 14/14 tests (10 Days + 2 preset + 2 geometry incl. boundaries), lint 0 errors. Artifacts are HEAD (classes.dex CRCs identical to my fresh build), 16 KB aligned, versionCode 5 / 1.3.0, no INTERNET, AAB manifest 1.3.0. Pin regression FIXED and verified on both paths: exact-ID save (code) and confirmed-fallback (live). Docked 0.5: the new pin state machine (confirmed flag, TTL refresh, maxOrNull pick) has zero unit coverage — it is live-verified twice but not regression-protected.
- Widget: 2/2 — Cancel path proven live with a bait pool: after cancelling the sheet, `pending_pin="future"` with `confirmed=false` persisted, and a forced updateAll with three unconfigured widgets (ids 11–13) on the launcher bound NOTHING. `confirmPendingPin` is called only from the success receiver (grep: single call site, WidgetRenderer.kt:105); `applyConfirmedPin` only from updateAll (:62). All round-1 robustness/battery/privacy checks still stand.
- Accessibility: 1/1 — Round-1 RTL gaps closed and re-verified in code (Chevron + MiniChevron mirror via LocalLayoutDirection; alignment labels now the enum's Start/Center/End, matching the docs claim); 2.0×, 320 dp, dark, 48 dp targets, stateDescriptions all verified live in round 1. Remaining strings/focus-steal items are disclosed roadmap scope for an en-US launch.
- Docs: 1/1 — The docs now state the launcher-dependent contract accurately ("binding uses the callback's EXTRA_APPWIDGET_ID when present; Pixel launchers omit it, so the confirmed callback binds the newest unconfigured widget once; a cancelled sheet never binds") — I reproduced exactly this behavior. Test count 14 correct, drift/selection fixed, Play screenshots genuinely 1.3.0, Gate B scorecards (including the FAIL) honestly recorded in docs/critic/ and decisions.md.
BLOCKING ISSUES:
1. None — the round-1 hard cap is cleared: the regression is fixed, and every docs claim I re-tested now matches observed behavior.
NON-BLOCKING ISSUES:
1. Pin state machine untested — add a small unit test for PendingPin confirm/TTL/clear and the fresh-id pick so the gate's core fix survives refactors.
2. Launcher ghost ids — this Pixel launcher allocates two ids per pin; maxOrNull binds the newest correctly, but the extra id stays unconfigured rendering the auto-bound first event. Launcher-driven, cosmetic; worth noting in the platform doc.
3. Residual 120 s confirmed window — a picker-placed widget within the TTL after a *confirmed* pin binds that countdown. Narrow, user-initiated, benign.
4. `docs/run/STATE.md` is modified but uncommitted — commit it with the round-2 record.
5. Carried roadmap items (disclosed): ~50 hardcoded English strings, EditScreen focus-steal, tall 2×4 bucket, Play upload process.
VERDICT: PASS
```

## Verification trail

- Full gate run twice-clean at `db0d7ac`; independent end-to-end pin (sheet → confirm → toast → placed card matches preview → prefs `15 → future` → pending cleared).
- Cancel test with live bait widgets: cancelled sheet leaves `confirmed=false`; a forced update with three unconfigured widgets binds nothing.
- Call-site grep: `confirmPendingPin` only from the success receiver; `applyConfirmedPin` only from `updateAll`.
- Artifact checks: dex CRC matches HEAD, 16 KB aligned, versionCode 5 / 1.3.0, no `INTERNET`.
- OCR of critic captures (`pin3-*`) and author captures (`pin2-*`).

Emulator-only side effects: pinned ids 14–15 and unconfigured ghost ids 11–13 on launcher pages; the OnePlus phone was not touched.
