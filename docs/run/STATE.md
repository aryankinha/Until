# Until run state

- Run: research → skills → features → critic gates → build → report
- Status: **1.3.1 package rebrand verification**
- Critic gate A: **8.0/10 PASS** (round 1)
- Critic gate B: **9.5/10 PASS** (round 2, `db0d7ac`); round 1 9.0 at `eaa1826`; delta at `948a2f0` failed 5.0 and was fixed
- Version: 1.3.1 (6); package/namespace **`com.untilstudio.until`** (Until Studio); AAB/APK rebuilt; 16 KB alignment pass
- Features: Today/since/PAST; presets; true-size pin preview + launcher-compatible confirmed binding; delete binding warning; 2×1 count-only + 2×2 date/time
- QA: assembleDebug/test/lint/bundleRelease pass; 14 unit tests; emulator light/dark, 1.0/2.0, 320 dp, real pin both paths, cancelled-sheet test
- Play-readiness critics round 2: QA **9.5/10 PASS**, Play compliance **9.5/10 PASS**, UI/accessibility **9.5/10 PASS**; final independent verifier **9.6/10 PASS**
- In-app privacy screen, six RGB Play screenshots, live policy page verified 14 Dec 2026 + email
- Docs: `docs/run/FINAL-REPORT.md`; Gate A/B scorecards; Play readiness spec/compliance sheet
- Package rebrand: `com.untilstudio.until`; app display name, support email, and developer name unchanged; upload-key subject still `O=Aryan Kinha` (optional regeneration before upload)
- Rebrand QA: build/test/lint/bundleRelease pass; 14 tests; new package installed and launched; privacy/config/pin flow tested; artifacts rebuilt
- Branch main; package-rebrand commit pending push; no Play upload or release
