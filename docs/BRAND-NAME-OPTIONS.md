# Brand and name options (for the first Play upload)

Status: **decision needed before the first AAB upload**, not a code blocker. The current build is `com.aryankinha.until` and the upload key subject is `O=Aryan Kinha`. Those are visible in the package URL/certificate and are the only places the personal name leaks publicly.

## What is public now

| Surface | Current value | Can it change after first upload? |
|---|---|---|
| Play package name | `com.aryankinha.until` | **No** — it is permanent once the first AAB is uploaded |
| Play URL | `play.google.com/store/apps/details?id=com.aryankinha.until` | Follows the package |
| Upload certificate subject | `CN=Until, O=Aryan Kinha, C=IN` | Upload key can be reset, but the app-signing identity is fixed after enrollment; changing the upload key before upload is cheaper |
| Public developer name/profile | `aryankinha` | Play profile settings can be updated, subject to Play verification |
| Developer/support email | `aryankinha2@gmail.com` | Yes |
| Website / repo | `github.com/aryankinha/Until` | Yes, with a brand domain/org |
| Privacy policy publisher | “Until is published by Aryan Kinha” | Yes, if the public publishing entity/brand is consistently updated |
| Legal name, address, tax/payment profile | Aryan Kinha / Delhi address | **No, and must stay accurate** — Google verifies identity; do not replace it with a fictional identity |

The app name itself is **Until**; the Play listing name is `Until — Countdown Widget`. The listing title can change. The package is the irreversible piece.

## Options

### A. Brand-only change (lowest effort)

Keep `com.aryankinha.until` and the existing upload key, but change the public surfaces:

- Public developer name to a brand such as **Until Studio** or **Quiet Paper Studio**.
- Support email to a dedicated address/domain, e.g. `hello@untilstudio.app`.
- Website to a brand site/GitHub organization.
- Privacy policy publisher/contact to the brand + support email (keep the legal entity accurate where required).

**Result:** the store profile and support look like a studio, but the package and certificate still expose `aryankinha`/Aryan Kinha to anyone who looks at the URL/certificate. This is acceptable if the goal is a tidy public profile, not full anonymity.

### B. Brand + neutral package + fresh upload key (recommended before upload)

Do this **now, before the first Play upload**, while nothing is published:

- Choose a neutral package, e.g. `app.untilstudio.until` or `com.quietpaper.until` (verify domain ownership and uniqueness).
- Change `applicationId` and the source `namespace` in `app/build.gradle.kts`, then update imports/package paths (`com.aryankinha.until` → the chosen namespace). The source package and application ID should match to avoid internal/technical leakage.
- Generate a new upload keystore with a brand subject (e.g. `CN=Until Studio, O=Until Studio, C=IN`), rebuild the AAB/APK, update `play/SIGNING.md`, and back up the new key/credentials.
- Update the privacy policy, README, and Play docs to the chosen public brand/support email.
- Play App Signing still uses a Google-generated app-signing key; the upload key is separate and can be brand-owned.

**Result:** the Play URL, certificate subject, and public profile no longer contain the personal name. The Google account still needs the real legal identity for verification/tax; that information is not the same as the public brand.

**Caveat:** an application-ID change is a code change and must be done before upload; existing sideload installs would be a different app. No Play data exists yet, so this is the cheapest moment.

### C. Organization developer account (full separation)

Create/operate through an organization account with its own legal entity/D-U-N-S and public organization profile. This gives the cleanest separation between the person and the publisher, but it is a heavier route: new account verification, organization documents, testing requirements, and a fresh Play setup. Do it only if publishing becomes a real studio/business; a sole proprietor can still use a trade name with a personal developer account.

## Suggested public brand directions

Check domain, GitHub handle, trademark, and Play developer-name availability before committing. These are directions, not legal clearances.

| Direction | Why it fits | Trade-off |
|---|---|---|
| **Until Studio** | Directly connected to the app; short; easy support email | “Until” is generic; may be harder to own as an umbrella brand |
| **Quiet Paper Studio** | Matches warm paper/ink, calm typography, and a multi-app studio | Longer; needs a domain/handle |
| **Paper & Ink Apps** | Clear design identity; works for future utility apps | Slightly more generic |
| **Northlight Studio** | Neutral, memorable, can cover more than countdowns | Less directly tied to Until |
| **Slow Days Studio** | Fits the product’s tone; room for adjacent apps | Could sound like a lifestyle brand rather than utilities |

Recommended low-risk choice for this app: **Until Studio** with a dedicated support email/domain. Recommended if planning several apps: **Quiet Paper Studio** or **Paper & Ink Apps**.

## Recommended sequence

1. Pick a public brand and support email; check domain/handle/trademark.
2. Set the public developer name/profile and support email in Play Console (do not change the verified legal identity).
3. If full separation is wanted, choose the neutral package and brand upload key now, before the first upload; otherwise keep the current package and accept the visible handle.
4. Rebuild 1.3.1 (or 1.3.2 if a code/package change is made) and re-verify tests, signature, and screenshots.
5. Update `play/SIGNING.md`, `play/PLAY_CHECKLIST.md`, privacy policy, and this document with the final choice.
6. Upload the AAB only after the package/key/name decision is locked.

No package, keystore, or Play Console setting has been changed by this pass; this document records the decision and the irreversible points.
