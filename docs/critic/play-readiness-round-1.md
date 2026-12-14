# Play-readiness critic round 1

Date: 14 December 2026. Review commit: `0ae1ff6` (1.3.1 / 6). Three independent read-only critics, `opencode-go/glm-5.3`, run as `general` with fixed briefs. No critic edited tracked files or submitted anything to Play.

## Scores

| Critic | Score | Verdict | Blocking finding |
|---|---:|---|---|
| QA / release / security | **9/10** | PASS | Live privacy URL still served the pre-push 13 Dec policy (owner-side deploy); no code defect |
| Play compliance / privacy | **8.5/10** | FAIL | Live policy stale + `POLICY_COMPLIANCE.md`/checklist account-state contradiction |
| UI / accessibility | **8.5/10** | FAIL | Live policy stale; one deploy action from passing |

## What all three independently verified

- `assembleDebug testDebugUnitTest lintDebug bundleRelease` passed; 14/14 tests; lint 0 errors.
- `Until-1.3.1.aab`/`.apk`: versionCode 6, 1.3.1, target 36, upload-key signature `03:A2:83:…:EF:A5`, 16 KB `zipalign` pass, no `INTERNET`.
- Only `RECEIVE_BOOT_COMPLETED` request plus AndroidX's self-defined non-exported receiver permission; no analytics/ads/network.
- In-app Home → Privacy exists in populated and empty states, routes/back correctly, and matches the policy copy; no new permission/SDK.
- Six Play screenshots are 1080×2400 24-bit RGB (no alpha), within 2–8, pixel-identical to real 1.3.1 captures; icon/feature specs valid.
- Data safety “No data collected”, content answers, target API/testing facts, and personal-name exposure are documented honestly.

## Blockers and fixes

1. **Publish the live policy page.** The updated `docs/privacy.html` was unpushed. Fixed by pushing `main` (`4dabb53`) and verifying the live URL shows 14 December 2026, the email, and the backup/device-transfer disclosure (`c209ff8`).
2. **Reconcile account state and the compliance sheet.** `play/PLAY_CHECKLIST.md` now records the existing personal account (ID 5822936110590617619, non-trader, logged in 14 Dec 2026), lists remaining identity/device verification, and the live-page checklist item is checked. `play/POLICY_COMPLIANCE.md` matches the console state.

## Non-blocking changes made

- `mailto:` now uses canonical `ACTION_SENDTO`; the title/section labels expose `heading()` semantics; 7/6 dp optical gaps became 8 dp.
- Android backup copy explicitly covers device-to-device transfer in both the app and HTML policy.
- Home footer entrance no longer inherits the row stagger.
- Store category clarified (Productivity) vs IARC questionnaire category (Utility); release notes remove the meta bullet; six alt-text entries added; account-deletion declaration added; doc Kotlin-file/test-file counts corrected.
- Fresh screenshots and artifacts were captured after the copy changes; the final policy URL was re-fetched after deployment.

## Round 2

See `play-readiness-round-2.md` for the independent re-review scores and final verdict.
