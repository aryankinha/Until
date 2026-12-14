# Data safety declaration

Last verified: 14 December 2026 · version 1.3.1 (6). The policy is also readable inside the app at Home → Privacy.

Play Console → App content → Data safety.

| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **No** |
| Is all user data collected by your app encrypted in transit? | Not applicable — no data is collected |
| Do you provide a way for users to request deletion of their data? | Not applicable — no server-side data |
| Data types collected or shared | **None** |
| Privacy policy | `https://aryankinha.github.io/Until/privacy.html` — also inside the app at Home → Privacy |

Expected store badge: **No data collected**.

## Why

- Until has no account, no backend, no analytics, no ads, and no third-party SDKs that transmit data.
- The app does not request the `INTERNET` permission.
- Countdowns and widget settings are stored in the app's private storage on the device. On-device processing does not count as collection under Play's Data safety rules.
- Android's own backup service may copy app data to the user's Google account if the user enabled backup. That is an OS feature, not collection by Until; it is disclosed in the privacy policy.

## Deletion

The user deletes data by removing countdowns in the app, clearing app storage in Android settings, or uninstalling. There is no developer-held data to delete.
