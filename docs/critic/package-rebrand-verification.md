# Package rebrand verification

Date: 14 December 2026. Independent read-only verifier on commit `e6574c8` (pushed `main`).

**SCORE: 9.5/10 — VERDICT: PASS**

- `applicationId` and `namespace` are `com.untilstudio.until`; main/test/debug sources moved to `com/untilstudio/until`; zero stale old-package references in app code, manifest, or resources.
- Full gate: `assembleDebug testDebugUnitTest lintDebug bundleRelease` passed; 14/14 tests; lint 0 errors.
- Artifacts: package `com.untilstudio.until`, versionCode 6, 1.3.1, min 26 / target 36; v2 signature verifies with upload cert `03:A2:83:…:EF:A5`; no `INTERNET`; 16 KB alignment; all components resolve under the new package.
- Live emulator: new package installed and launched; privacy, widget config, pin toast, and bound widgets verified (`artifacts/after/48-52`).
- Docs/Play references: README, system report, final report, brand doc, checklist, and compliance sheet updated; old package remains only in intentional transition/history notes.
- No keystores or credentials tracked; no Play upload.

Non-blocking only: optional screenshot recapture (UI identical and no package visible), old debug package still installed on the emulator, and `STATE.md` was one line behind at review time (fixed after).
