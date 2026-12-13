# Play Store checklist

## Done in this repo

- [x] Dedicated upload key + Play-ready release signing (`play/SIGNING.md`)
- [x] Version bumped to 1.3.0 / versionCode 5
- [x] AAB built: `Until-1.3.0.aab` (signed); the local APK passes 16 KB alignment; Play screenshots refreshed from 1.3.0 captures
- [x] Local APK: `Until-1.3.0.apk`
- [x] Privacy policy page: `docs/privacy.html`
- [x] Play icon 512×512: `play/icon-512.png`
- [x] Feature graphic 1024×500: `play/feature-1024x500.png`
- [x] Four phone screenshots: `play/screenshots/`
- [x] Listing copy: `play/listing.md`
- [x] Data safety answers: `play/data-safety.md`
- [x] Content rating answers: `play/content-rating.md`
- [x] Release notes: `play/release-notes-5.txt`

## Still needs your account

- [ ] Play Console account ($25, 18+, government ID + card in your name)
- [ ] Device verification (Play Console mobile app on the OnePlus)
- [ ] Create the app: name **Until — Countdown Widget**, package `com.aryankinha.until`, default language en-US, free, app (not game)
- [ ] Enrol in Play App Signing and upload `Until-1.3.0.aab`
- [ ] Store listing: copy from `play/listing.md`, upload graphics, add support email, privacy URL `https://aryankinha.github.io/Until/privacy.html`
- [ ] App content: data safety, content rating, target audience 13+, ads = no, app access = no login, trader = non-trader
- [ ] Internal testing: optional sanity pass with the AAB
- [ ] Closed testing: **12 testers opted in continuously for 14 days** (personal account created after 13 Nov 2023). Recruit 15 to allow dropouts.
- [ ] Apply for Production access from the Dashboard; answer the closed-test questions; review usually ≤7 days
- [ ] Production rollout; first review typically 1–7 days
- [ ] Uninstall the debug-signed 1.2 from the phone, then install from Play

## Useful facts

| Item | Value |
|---|---|
| Package | `com.aryankinha.until` (permanent) |
| Version | 1.3.0 (5) |
| Min / target SDK | 26 / 36 |
| Size | ~8.2 MB AAB, ~8.5 MB APK |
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
