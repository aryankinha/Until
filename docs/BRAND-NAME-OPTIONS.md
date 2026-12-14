# Until Studio — brand and package decision

Status: **package/namespace changed to `com.untilstudio.until` on 14 December 2026.** The app's display name remains **Until**. The support email (`aryankinha2@gmail.com`) and Play developer name (`aryankinha`) are intentionally unchanged for now. Nothing has been uploaded to Play Console.

## What changed in this pass

- `applicationId` and source `namespace`: `com.aryankinha.until` → **`com.untilstudio.until`**
- All main/test/debug package paths and imports were moved to the new namespace.
- Widget config XML, README, Play checklist, policy compliance sheet, system report, and feature docs now refer to the new package.
- `Until-1.3.1.aab` / `Until-1.3.1.apk` were rebuilt, tested, and signed with the existing upload key.
- The app title shown in the launcher and in the app remains **Until**.

## What is public now

| Surface | Current value | Can it change after first upload? |
|---|---|---|
| Play package name | `com.untilstudio.until` | **No** — permanent once the first AAB is uploaded |
| Play URL | `play.google.com/store/apps/details?id=com.untilstudio.until` | Follows the package |
| Upload certificate subject | `CN=Until, O=Aryan Kinha, C=IN` | Upload key can be reset, but the app-signing identity is fixed after Play App Signing enrollment; changing the upload key before upload is cheaper |
| Public developer name/profile | `aryankinha` | Play profile settings can be updated, subject to Play verification |
| Developer/support email | `aryankinha2@gmail.com` | Yes |
| Website / repo | `github.com/aryankinha/Until` | Yes, with a brand domain/org |
| Privacy policy publisher | “Until is published by Aryan Kinha” | Can be updated to the public brand/trade name if the legal entity stays accurate |
| Legal name, address, tax/payment profile | Aryan Kinha / Delhi address | **No, and must stay accurate** — Google verifies identity; do not replace it with a fictional identity |

The only remaining personal reference in the technical package is the **upload certificate subject**. The package URL no longer contains `aryankinha`.

## Remaining choices

### 1. Upload key subject (optional, before first upload)

The current upload key still says `O=Aryan Kinha`. If you want the certificate to match Until Studio too, generate a fresh upload key with a subject such as `CN=Until Studio, O=Until Studio, C=IN`, update `play/SIGNING.md`, and rebuild the AAB/APK. Do this **before** the first Play upload and back up the new keystore/credentials. This pass deliberately kept the existing key because you asked to keep the developer name/email the same; it is a separate decision.

### 2. Public developer profile and support email

You asked to keep `aryankinha` and `aryankinha2@gmail.com`; that is what the docs and Play checklist currently say. If you later want a studio-facing profile, use a dedicated support address/domain and update the public developer profile in Play Console (legal identity remains as-is).

### 3. Organization account (only if needed)

An organization developer account gives the cleanest separation between the person and the publisher, but requires a legal entity/D-U-N-S, organization verification, and a fresh testing setup. A personal account with the Until Studio package is sufficient for now.

## Brand directions considered

**Until Studio** is selected for the package/internal brand. If you want a broader studio later, **Quiet Paper Studio** or **Paper & Ink Apps** fit the design language and can cover future utilities; check domain, GitHub handle, trademark, and Play developer-name availability before changing public-facing surfaces.

## Next steps

1. Decide whether to regenerate the upload key under Until Studio (optional; recommended if the certificate should not show the personal name).
2. Create the app in Play Console with name **Until — Countdown Widget**, package **`com.untilstudio.until`**, en-US, App, Free.
3. Confirm identity/device verification and Android developer verification package registration.
4. Complete App content and the store listing, including the six screenshots and policy URL.
5. Run the 12-tester × 14-day closed test, apply for production access, then upload `Until-1.3.1.aab`.

No Play Console settings, package registration, or upload have been performed.
