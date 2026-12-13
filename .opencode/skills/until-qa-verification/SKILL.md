---
name: until-qa-verification
description: Use after every Until feature and before any critic/release. Runs the build, tests, lint, emulator matrix, screenshots, rotation, font scale, widget sizes, and TalkBack spot-check.
---

# Until QA loop

## Commands

```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/zulu-17.jdk/Contents/Home
./gradlew assembleDebug testDebugUnitTest lintDebug
./gradlew bundleRelease
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Lint must have 0 errors. Unit tests must all pass. AAB must build.

## Emulator matrix

- Pixel 8 API 36, 1080×2400, 420 dpi.
- Light and dark; font scale 1.0 and 2.0; 320 dp width.
- Screens: home, empty, detail, edit, widget config, pin sheet.
- Widgets: 2×1, 2×2, 4×2, 4×4; empty/stale; past event.
- Rotate the config and edit screens; confirm drafts/settings survive.
- Force-stop/relaunch; confirm widgets and countdowns persist.
- Delete a bound event; confirm widget shows TAP TO CHOOSE and opens config.

## Screenshots

- Baseline: `artifacts/baseline/`.
- After: `artifacts/after/` with the same names.
- Include before/after for every changed surface; without screenshots the critic must cap the score.
- No device frames or invented UI; actual app/widget only.

## TalkBack spot-check

- Home row reads title, date, count, past/today.
- Detail reads the count and date.
- Widget is one announcement, not a tree of numbers.
- Extras toggles read selected/not selected and the cap.
- Ticking Chronometer is not announced every second.

## Regression gates

- No new permissions/network; Data safety unchanged.
- Existing widget keys/settings survive; no retarget of deleted events.
- Scheduler cadence/seconds unchanged; no exact alarm/foreground service.
- `lintDebug` no errors; build/test pass.

## Report

Record commands and result, screenshot paths, device/emulator, and any deferred check. If a check cannot run, say so; do not claim it.
