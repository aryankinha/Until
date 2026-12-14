# Until — Google Play policy compliance sheet

Last verified: 14 December 2026 · app version 1.3.1 (6) · package `com.untilstudio.until`.

This sheet maps each relevant Google Play requirement to Until's behavior and to the evidence in this repository. It is a working compliance checklist, not legal advice.

## 1. App identity and technical requirements

| Requirement | Until | Evidence |
|---|---|---|
| Target API | Android 16 / API 36 — meets the 31 Aug 2026 new-app requirement | `app/build.gradle.kts` |
| Min SDK | 26 (Android 8.0) | `app/build.gradle.kts` |
| App bundle | `Until-1.3.1.aab`, versionCode 6, versionName 1.3.1 | root artifact; `aapt dump badging` |
| Signing | Upload-key signed AAB/APK; Play App Signing enrolled on first upload; back up upload keystore + credentials | `play/SIGNING.md` |
| 16 KB page alignment | Verified on `Until-1.3.1.apk` | `zipalign -c -P 16 -v 4` |
| Permissions | Requests only `RECEIVE_BOOT_COMPLETED`; no `INTERNET`, location, contacts, camera, microphone, storage, or advertising permissions. AndroidX adds its own non-exported receiver permission, not a user-facing request. | `AndroidManifest.xml`; `aapt dump permissions` |
| Network / SDKs | No network permission, no analytics, no ads, no third-party data SDKs | manifest; `play/data-safety.md` |
| Developer verification | Identity verification and Play package-name registration required by 30 Sep 2026; Google attempts auto-registration for Play apps, check Manage account → Android developer verification after upload | Play Console Requirements policy; `play/PLAY_CHECKLIST.md` |
| Device verification | New personal accounts may need Play Console mobile app verification on a non-rooted Android 10+ phone | Play Console Help, "Device verification requirements" |

## 2. Privacy and user data

| Requirement | Until | Evidence |
|---|---|---|
| Privacy policy online | Active HTTPS page, publicly readable, no login, non-editable, names Until and developer, states practices, contact email and issue tracker, 14 Dec 2026 date; live page re-verified after push | <https://aryankinha.github.io/Until/privacy.html>; `docs/privacy.html` |
| Privacy policy in app | Home → Privacy (also in the empty state) opens a local policy screen with the policy summary, contact email link, and online policy link | `ui/PrivacyScreen.kt`, `ui/HomeScreen.kt` |
| Data safety form | **No data collected or shared**; on-device storage is not collection | `play/data-safety.md`; `docs/research/05-quality-readiness.md` |
| Data handling | Countdowns and widget settings stay in private SharedPreferences; Android backup disclosed and controlled by the OS | `data/*.kt`, `docs/privacy.html` |
| Account deletion | No account creation, so the account-deletion URL requirement does not apply; local deletion paths are documented | `docs/privacy.html`; `play/data-safety.md` |
| Prominent disclosure/consent | No personal/sensitive data collection requiring a runtime consent flow | manifest; code audit |
| Children/Families | Not directed to children under 13; target audience 13+; do not opt into Families | `play/content-rating.md`; privacy policy |

## 3. Content and store listing

| Requirement | Until | Evidence |
|---|---|---|
| Restricted content | No violence, sexual content, gambling, illegal activity, UGC, health/financial claims, blockchain, or AI-generated content | app code; `play/content-rating.md` |
| Ads / monetization | Free app, no ads, no in-app purchases/subscriptions, no ad SDKs | app code; `play/data-safety.md` |
| App access | All functionality works without login or special access | app code |
| Content rating | Utility/Productivity; all content answers No → expected Everyone / PEGI 3 | `play/content-rating.md` |
| Target audience | Ages 13–15, 16–17, 18+; no under-13 groups | `play/content-rating.md` |
| Metadata | Honest title/short/full description, no ranking/price/CTA/keyword stuffing, no emojis or repeated special characters | `play/listing.md`; feature graphic/icon reviewed |
| Store assets | Icon 512×512 32-bit PNG opaque; feature 1024×500 24-bit RGB; six phone screenshots 1080×2400 24-bit RGB PNG, no alpha, ≤8 MB, actual UI | `play/icon-512.png`, `play/feature-1024x500.png`, `play/screenshots/` |
| Preview screenshots | 2–8 phone screenshots; 1080×2400 ratio 2.22 < 2.3 hard limit; 9:16 1080×1920 is the optional recommendation for promo surfaces | `play/screenshots/` |
| Other declarations | News: No. Government: No. Financial features: No. Health: No. | `play/content-rating.md` |
| Trader status | Non-trader (free personal app, no monetization); already set in Developer account | Play Console account page |
| Account state | Personal developer account `aryankinha` (ID 5822936110590617619) exists; identity/device verification status still to confirm, app creation and upload remain | Live Play Console, 14 Dec 2026 |

## 4. Policy agreements and console steps

- At app creation: confirm **Developer Program Policies**, accept **Play App Signing Terms of Service**, accept **US export laws**.
- **Play App Signing:** choose Google-generated app signing key on first upload; upload key stays local and backed up.
- **Permissions Declaration Form:** not expected — only `RECEIVE_BOOT_COMPLETED`, not a high-risk permission.
- **App content:** Privacy policy → Ads (No) → App access (all available without special access) → Target audience (13+) → Content rating → Data safety (No collection). Complete before closed testing.
- **Store presence:** Productivity category; support email `aryankinha2@gmail.com`; website; listing copy; graphics.
- **Release:** internal testing optional; closed testing with at least 12 testers opted in continuously for 14 days (personal account created after 13 Nov 2023); apply for production access; production review and rollout.
- **Android developer verification:** after upload check Manage account → Android developer verification; register `com.untilstudio.until` if not auto-registered. The page states all Play packages must be registered by 30 September 2026.

## 5. Open owner-side items before first upload

1. **Brand/package decision.** Package and source namespace are now **`com.untilstudio.until`** (Until Studio); app display name remains Until. Developer profile `aryankinha` and support email `aryankinha2@gmail.com` are intentionally unchanged. The upload-key subject is still `O=Aryan Kinha`; regenerating it under Until Studio is optional but must happen before the first upload. After the first upload the package and app-signing identity are permanent. See `docs/BRAND-NAME-OPTIONS.md`.
2. **Play Console form.** Create the app with name `Until — Countdown Widget`, package `com.untilstudio.until`, en-US, App, Free, and the three declarations.
3. **Account checks.** Confirm identity verification, device verification if prompted, and Android developer verification registration.
4. **Closed testing.** Recruit 15–20 testers, run 14 continuous days, apply for production access.
5. **Play signing backup.** Keep `~/keystores/until-upload.jks` and its credentials backed up outside the repo.

## Sources verified (14 December 2026)

- Google Play Developer Program Policies — User Data, Metadata, Ads, Target API Level, Play Console Requirements.
- Play Console Help: Create and set up your app; Prepare your app for review; Add preview assets to showcase your app; Data safety; Content rating; Target audience; App testing requirements for new personal developer accounts; Device verification; Registering Play package names; Target API level requirements.
- Live Play Console account and Create app page, 14 December 2026.
