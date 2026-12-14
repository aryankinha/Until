# Play readiness: in-app privacy and store assets

Date: 14 December 2026. Target: 1.3.1 (versionCode 6).

## 1. Problem and evidence

- **Problem:** Until has no privacy policy link or text inside the app, and the Play screenshot set uses RGBA PNGs with an alpha channel.
- **Evidence:**
  - Google Play **User Data** policy: every app must post a privacy policy in Play Console **and** a link or text within the app itself, even when no data is collected. Google Play Help, "Prepare your app for review", repeats the same requirement.
  - Google Play Help, "Add preview assets to showcase your app": phone screenshots must be JPEG or 24-bit PNG with **no alpha**.
  - Code: `app/src/main` had no reference to the policy URL or contact email (grep on 14 Dec 2026).
- **Who feels it:** the reviewer and every new user who wants to know what stays on the device.

## 2. Identity fit

- Strengthens principle 6 (local-first honesty) and the quiet ink-on-paper system.
- Adds no cards, shadows, accents, network, accounts, or permissions. The privacy surface is a quiet text screen reached from a footer link, plus a link/text in the empty state.

## 3. User story and flow

- As a user, I want to read how Until handles my data inside the app, so that I can trust it without hunting for a website.
- Entry: Home footer `Privacy` (populated and empty states), one tap. Back returns to Home.
- Success: policy summary, last-updated date, support email link, online policy link.
- Empty/error: no network needed; the summary is local text. Tapping the online link opens the system browser; tapping the email opens the mail app. Cancel/back returns.
- Journey: Home → Privacy → Back. One tap to entry, one tap to leave.

## 4. UI states (app + widget)

| Surface | Default | Empty | Past/Today | Compact | Dark | 2.0× |
|---|---|---|---|---|---|---|
| Home | `Privacy` footer below `Add home screen widget` | `Privacy` footer under empty-state copy | same | n/a | paper/ink flip via tokens | wraps, 48 dp target |
| Privacy screen | Eyebrow `PRIVACY`, title, policy sections, contact links | n/a (static local text) | n/a | n/a | same tokens | scrolls, no truncation |
| Widgets | unchanged | unchanged | unchanged | unchanged | unchanged | unchanged |

- Type: existing `eyebrow`, `heroTitle` (32/38), `rowTitle`, `body`, `action`; no new tokens.
- Colors: `text`, `secondary`, `tertiary`, `hairline`; link text uses `text` with underline or `action`.
- Spacing: 24 dp margins, max width 560 dp, 8 dp rhythm, 48 dp touch targets.
- Widget impact: none.

## 5. Data and migration

- No new data fields, prefs keys, schema, or migrations.
- `docs/privacy.html` adds a direct contact email; policy date updated to 14 December 2026.
- No export/backup change.

## 6. Accessibility

- `TextAction`/clickable rows use role Button and ≥48 dp targets.
- Privacy screen is a single scrollable reading column; headings are text, reading order top-to-bottom.
- Links have descriptive labels: `Email aryankinha2@gmail.com`, `Open the full policy online`.
- Supports 2.0× font scale, 320 dp width, RTL (no directional glyphs), dark theme, reduced motion.

## 7. Battery / privacy

- No network calls, permissions, SDKs, or background work added.
- The online policy opens the browser through the system `ACTION_VIEW` handler; the app itself still has no `INTERNET` permission.
- Data safety remains "No data collected or shared".

## 8. Tests

- Unit tests: existing 14 pass unchanged.
- Manual emulator: Home → Privacy in light/dark, 1.0×/2.0×, 320 dp, empty/populated; Back returns; online link opens the browser; email link resolves via canonical `ACTION_SENDTO` to the system mail app; rotated screen preserves the route.
- Screenshots: `artifacts/after/20-…34-…` captures and six `play/screenshots/` as 24-bit RGB PNGs; verify 2–8 phone screenshots, 1080×2400, no alpha.
- Critic review: Play compliance, UI/accessibility, QA/release.

## 9. Rollback

- Remove the `Privacy` footer link and `PrivacyScreen` route; no stored data is touched.
- Revert policy email/date and screenshot conversions independently.
