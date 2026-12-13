---
name: play-release-readiness
description: Use when preparing an Until Play build or release checklist. Covers versioning, AAB signing, Data safety, screenshots, release notes, and the personal-account gate.
---

# Play release readiness

Source: `play/SIGNING.md`, `play/PLAY_CHECKLIST.md`, `play/data-safety.md`, `play/content-rating.md`, `docs/UNTIL-SYSTEM-REPORT.md`.

## Before build

- Version bump: versionCode +1, versionName visible. Update `app/build.gradle.kts`.
- `keystore.properties` exists locally; never commit it or the `.jks`.
- Data safety still "no data collected"; privacy policy URL live.
- No new permission/network/account/analytics.
- `targetSdk 36`; 16 KB alignment; min 26.
- Refresh Play screenshots if the UI changed; update listing copy.
- Update `docs/UNTIL-SYSTEM-REPORT.md` and `docs/changelog-and-next-steps.md`.

## Build

```bash
./gradlew testDebugUnitTest lintDebug bundleRelease
cp app/build/outputs/bundle/release/app-release.aab Until-<version>.aab
```

Verify upload certificate SHA-256, versionCode/Name, 16 KB alignment of the APK, and AAB signature. Never upload a debug-signed build.

## Console

- Personal account: $25, ID + device verification; account created after 13 Nov 2023 → 12 testers × 14 continuous days before production access.
- Create app: name, package, en-US, free, app.
- Play App Signing: Google-generated key; upload key signs uploads.
- Store listing: title ≤30, short ≤80, full ≤4000, 512 icon, 1024×500 feature, 2–8 phone screenshots.
- App content: Data safety no collection, privacy URL, content rating Everyone/13+, no ads/login/news/government/financial/health, DSA non-trader.
- Closed test → production access (≤7 days) → production review (1–7 days).
- Uninstall any sideloaded debug build before installing from Play (signature change).

## Release notes

One short paragraph + 3–5 bullets; no promo language, no "best/#1". Mention user-visible changes only.

## Do not

Push git, publish a GitHub release, upload to Play, or commit the keystore in an automated run.
