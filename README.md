# Until

A quiet countdown for Android. One date, one number, and only the context you choose.

Until shows days, weeks, hours, minutes or months until the dates that matter — in the app and as a native home-screen widget that feels like part of the wallpaper, not an app advertisement. A fixed `D–` is gone: the number can stand alone, take a small unit suffix, or use an `In`, `D–` or `None` prefix. Optional secondary metrics put the same count in other units, quietly.

## Design

The visual direction is deliberately narrow: warm paper and ink, Inter with tabular numerals, hairline rules instead of cards, no shadows or gradients, and one restrained accent per countdown. A countdown's accent appears on the app's unit suffix (e.g. **112 days**) and on the widget's affix — the unit suffix or the prefix. Widget numerals always remain theme ink, so they are legible on every background.

- Type scale: 10–12sp tracked uppercase labels, 13–17sp supporting text, 24sp list numerals, 80sp detail numeral, 18sp unit suffix, 50–58sp widget numerals.
- Spacing: 24dp screen margins, 8dp rhythm, 84dp list rows, 8–10dp gaps inside widget content, centred groups instead of stranded lines.
- Motion: one 320ms entrance, 120–140ms press states, a short directional screen push. Nothing loops.
- Themes: warm `#F7F6F2` light and near-black `#0C0C0B` dark, following the system setting.

The research and token specification are in [`docs/01-design-research.md`](docs/01-design-research.md), [`docs/02-visual-system.md`](docs/02-visual-system.md), and the review notes in [`docs/03-review.md`](docs/03-review.md) / [`docs/04-review-resolution.md`](docs/04-review-resolution.md).

| Home | Detail | Phone widget |
| --- | --- | --- |
| ![Home](artifacts/phone/12-v11-app-home.png) | ![Detail](artifacts/v11-detail-units.png) | ![Widget](artifacts/phone/15-page-1.png) |

| Widget configuration | Time picker |
| --- | --- |
| ![Widget configuration](artifacts/v12-extras-right.png) | ![Time picker](artifacts/v11-time-picker.png) |

| Secondary metrics, Right | 2×2 with live seconds |
| --- | --- |
| ![Extras right](artifacts/v12-extras-right.png) | ![Extras square](artifacts/v12-extras-square.png) |

## What it does

- Create, edit and delete countdowns with an event name, date, optional time and accent.
- Count in **Days, Weeks, Hours, Minutes or Months**. Days, weeks and months are calendar-based; hours and minutes use the event time if set, otherwise the end of the event's day.
- **Secondary metrics** (off by default): show up to three other units — weeks, days, hours, minutes or seconds — as a quiet right rail, a split bottom-corner line, or a line below the number. The primary unit is excluded. A 2×2 shows one and replaces the details line; a 2×1 shows none. Seconds is a live residual clock; the rest are totals.
- **Show or hide the title.**
- **Prefix**: Unit (default — the number with a small `d`/`h`/`min`/`mo` suffix), None, In, or the optional `D–` style for day counts.
- **Details**: None, Date, Month, Time, or Date + time. The metadata line uses a shorter date on 2×2 widgets so it never truncates awkwardly.
- Widget backgrounds: None, Frost (default) or Paper. Frost is a 72% white tint in light mode and a 72% black scrim in dark mode, so the ink text stays readable on both light and dark wallpapers.
- Alignment on larger widgets, and text size S/M/L.
- The widget updates at local midnight for days/weeks/months, every 5 minutes for hours, and every minute for minutes (including when those units are extras); a seconds extra ticks without extra wakeups. Only for those opt-in formats. Date/time/timezone/theme/reboot/package-replace broadcasts and every app launch also refresh and re-arm it. The value is always recomputed from the event data, so a missed tick self-heals.
- **Post-date states**: the day itself reads `Today` in the app and widget; after it, `N days since` and a quiet `PAST` section. Nothing is deleted automatically.
- **Three starting points** in widget config: Number, Label, Date; the full form remains below.
- **Pin with a real preview**, and a confirmation Toast when the launcher places it.
- **Delete is honest**: the dialog names how many placed widgets will ask you to choose another countdown.
- **Privacy inside the app**: Home → Privacy explains what stays on the device, with a direct contact email and the full online policy.
- Local storage only: no account, backend, sync, analytics, ads or unnecessary permissions. Only permission: `RECEIVE_BOOT_COMPLETED`.
- No fixed `D–` in the app either: the home rows show `168 d`, and the detail reads `168 days`, with the unit in the event accent.

## Install

The ready-to-sideload APK is at the project root:

```
Until-1.3.1.apk
```

```bash
adb install -r Until-1.3.1.apk
```

Version 6 / 1.3.1 is signed with the dedicated Play upload key, not the debug key. It does not install over the debug-signed 1.2; uninstall the old copy first. See [`play/SIGNING.md`](play/SIGNING.md). Minimum Android 8.0 (API 26), target API 36.

## Play Store

The Play bundle is `Until-1.3.1.aab` (versionCode 6, package `com.untilstudio.until`), signed with the upload key. The local APK passes 16 KB page-size alignment. The privacy policy is published at <https://aryankinha.github.io/Until/privacy.html>.

Everything that can be prepared outside Play Console is in [`play/`](play/): listing copy, 512 px icon, 1024×500 feature graphic, six phone screenshots (24-bit RGB PNG, no alpha), data-safety and content-rating answers, the policy compliance sheet (`play/POLICY_COMPLIANCE.md`), signing notes, and the publishing checklist. The remaining steps need the developer account: $25 registration, identity and device verification, the 12-tester/14-day closed test for new personal accounts, production access, and rollout.

To build it yourself:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
./gradlew assembleRelease
# app/build/outputs/apk/release/app-release.apk
```

Open Until, add your first countdown, then either tap **Add home screen widget** under the list or long-press the home screen → **Widgets** → **Until**. Long-press the placed widget → **Change widget settings** to set its unit, title, prefix, details, background, accent, alignment and text size. Add a time in the editor to enable the Time/Date + time sub-lines and precise hour/minute counts.

## Verification

Built and tested on:

- **OnePlus CPH2585**, Android 16, 1080×2376 at 480 dpi — the real phone install and widget screenshots are in `artifacts/phone/`.
- **Pixel 8 API 36** emulator, 1080×2400 at 420 dpi — layout, 320 dp width, 1.3× font scale, rotation and draft retention.

Checks:

- `testDebugUnitTest` — calendar days, weeks, DST, ordering, hours/minutes to a timed event, widget detail formats, prefix/number parts. All pass.
- `lintDebug` — zero errors.
- `assembleRelease` / `bundleRelease` — succeeds; version 1.3.1 (6) is signed with the upload key.
- End-to-end: create/edit/delete, time picker and clearing, title on/off, prefix Unit/None/In, formats Days/Weeks/Hours/Minutes/Months, details Date/Month/Time/Date + time, background None/Frost/Paper, accent, alignment, S/M/L, live preview updates, 4×2 ↔ 2×2 resize, widget tap, midnight rollover, and a **minute tick** on a minutes-formatted widget (observed 160,634 → 160,633 with the next alarm scheduled a minute out).
- A sub-day formatting crash (DateTimeException on a ZonedDateTime/Instant mix) was caught during emulator testing and fixed before the release; the regression is covered by a unit test.

### Intentional limitations

- Minute/hour formats need more frequent wakeups. Minutes update every minute and hours every five minutes; Android Doze can delay an update while the screen is off. The count is always recomputed from the event, so it never becomes permanently wrong.
- Transparent widgets cannot guarantee contrast over arbitrary wallpaper. Frost is the default; Paper is the safest. The config previews the choice.
- Widget numerals use dp plus the S/M/L control so launcher resizing cannot clip the layout. The app UI follows the system font scale.
- Time details require an event time; the config shows a note when the selected event has none.
- The app has no manual theme override; it follows the system light/dark setting.

## Project map

```
app/src/main/java/com/untilstudio/until/
  MainActivity.kt            edge-to-edge host, widget pinning
  data/                      countdown/time models, display options, SharedPreferences stores
  domain/Days.kt             civil-date maths, units, details, formatting, ordering
  ui/                        Compose screens, calendar, components, theme
  widget/                    RemoteViews renderer, provider, scheduler, config screen
app/src/main/res/layout/     four responsive widget layouts + picker preview
docs/                        design research, visual system, review, QA
artifacts/                   emulator and OnePlus screenshots from the build/review
scripts/                     emulator and screenshot helpers, icon generator
```

Inter (SIL Open Font License) is bundled; the licence is in `app/src/main/assets/licenses/Inter-OFL.txt`.

The debug-only widget lab uses a free-to-use Unsplash photograph (`app/src/debug/res/drawable/widget_lab_wallpaper.jpg`). It is excluded from release builds.
