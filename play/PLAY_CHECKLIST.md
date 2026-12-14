# Play Store checklist

## Done in this repo

- [x] Dedicated upload key + Play-ready release signing (`play/SIGNING.md`)
- [x] Version bumped to 1.3.1 / versionCode 6
- [x] AAB built: `Until-1.3.1.aab` (signed); the local APK passes 16 KB alignment; six Play screenshots refreshed from 1.3.1 captures as 24-bit RGB PNG (no alpha)
- [x] Local APK: `Until-1.3.1.apk`
- [x] Privacy policy page: `docs/privacy.html`
- [x] Play icon 512×512: `play/icon-512.png`
- [x] Feature graphic 1024×500: `play/feature-1024x500.png`
- [x] In-app privacy policy screen (Home → Privacy) with contact email and online link
- [x] Six phone screenshots: `play/screenshots/` (1080×2400, 24-bit RGB PNG, no alpha)
- [x] Listing copy: `play/listing.md`
- [x] Data safety answers: `play/data-safety.md`
- [x] Content rating answers: `play/content-rating.md`
- [x] Release notes: `play/release-notes-6.txt`
- [x] Policy compliance sheet: `play/POLICY_COMPLIANCE.md`

## Still needs your account

- [x] Play Console account exists: personal account `aryankinha` (ID 5822936110590617619, non-trader; logged in 14 Dec 2026)
- [ ] Confirm identity verification is complete in Developer account / Play Console mobile app
- [ ] Device verification task (Play Console mobile app on a non-rooted Android 10+ phone, if Home shows it)
- [ ] Create the app: name **Until — Countdown Widget**, package `com.untilstudio.until`, default language en-US, free, app (not game)
- [ ] Enrol in Play App Signing and upload `Until-1.3.1.aab`
- [ ] Store listing: copy from `play/listing.md`, upload graphics with alt text, add support email, privacy URL `https://aryankinha.github.io/Until/privacy.html`
- [x] Live privacy page pushed and verified: 14 December 2026 + `aryankinha2@gmail.com` (GitHub Pages, 14 Dec 2026)
- [ ] App content: privacy policy, data safety (no collection), content rating, target audience 13+, ads = no, app access = no login, account deletion = no account creation, other declarations no, trader = non-trader
- [x] Brand/package set to **Until Studio** / `com.untilstudio.until`; app display name, support email, and developer name unchanged. Optional before upload: regenerate upload key subject under Until Studio (currently `O=Aryan Kinha`); package/app-signing identity becomes permanent after upload
- [ ] Verify identity and register package names in Manage account → Android developer verification
- [ ] Internal testing: optional sanity pass with the AAB
- [ ] Closed testing: **12 testers opted in continuously for 14 days** (personal account created after 13 Nov 2023). Recruit 15 to allow dropouts.
- [ ] Apply for Production access from the Dashboard; answer the closed-test questions; review usually ≤7 days
- [ ] Production rollout; first review typically 1–7 days
- [ ] Uninstall the debug-signed 1.2 from the phone, then install from Play

## Useful facts

| Item | Value |
|---|---|
| Package | `com.untilstudio.until` (permanent) |
| Version | 1.3.1 (6) |
| Min / target SDK | 26 / 36 |
| Size | ~8.2 MB AAB, ~8.6 MB APK |
| Permissions | `RECEIVE_BOOT_COMPLETED` only |
| Network | No `INTERNET` permission |
| Ads / analytics | None |
| Privacy | Local-only; policy at `/docs/privacy.html` |
| EU/UK trader | Non-trader (free, personal) |

## Commands

```bash
./gradlew bundleRelease
./gradlew testDebugUnitTest lintDebug
```

Play Console: <https://play.google.com/console>
