# Until — quality and release readiness

Scope: `main` `c68cf97` (1.2.1 / 4), `Until-1.2.1.apk`, the debug lint report, `docs/audit/07-accessibility.md`, `docs/UNTIL-SYSTEM-REPORT.md`, and `play/`. No app code was changed.

**Verdict.** Until is publishable but not yet defensible: the widget ignores font scale in half its text, the app has no localization scaffolding, and the safety net is 8 unit tests with no CI. The release blockers are operational, not architectural.

Three corrections to the shop docs. First, the contrast P0 is **fixed**: `drawable-night/widget_bg_frost.xml` is now 80 % black (`#CC000000`, 72 % in `-v31`) and accents are suppressed on Frost (`WidgetRenderer.kt:244`). Second, `UntilApplication` does **not** refresh widgets on cold start — it only overrides `onConfigurationChanged`, contrary to system report §3.3. Third, widget children are already `importantForAccessibility="no"` in all four layouts, so the widget is one TalkBack node; audit item 8 is closed except for the English description.

## 1. Accessibility

Verified state, not the 1.2 audit's.

| Area | Current | Verdict |
|---|---|---|
| Contrast, Frost | light `#B8FFFFFF` (72 %), night `#CC000000`/`#B8000000`; muted only, accent suppressed | pass |
| Home rows at 2.0 | `heightIn(min = 84.dp)` + growing column (`HomeScreen.kt:85`) | pass |
| Text actions | `.widthIn(min = 48.dp).heightIn(min = 48.dp)` (`Components.kt:371`) | pass |
| Reduced motion | `Appear` reads `ValueAnimator.areAnimatorsEnabled()` | pass, entrance only |
| Widget a11y tree | `importantForAccessibility="no"` on every child; root `setContentDescription` | pass, unlocalized |
| **Extras toggles** | `role = Role.Checkbox` on `QuietClickable`; `stateDescription`/`toggleableState` on a **child** Column (`WidgetConfigActivity.kt:721-731`) | **P1** |
| **RTL** | `supportsRtl="true"`; chevron drawn at fixed fractions (`Components.kt:196-208`), push from fixed sign (`UntilApp.kt:107`), "Left/Right" labels | **P1** |
| **Touch targets** | swatches `44.dp` (`Components.kt:491`); calendar `.height(44.dp)` and ~39 dp wide at 320 dp (`MonthCalendar.kt:166`) | **P1** |
| **Widget font scale** | hero/prefix/suffix/label/date set in `COMPLEX_UNIT_DIP` (`WidgetRenderer.kt:437-471`); extras, clock, empty state still `sp` in XML | **P1** |
| Semantics depth | no `heading()`, `liveRegion`, `collectionInfo`; auto-focus on new (`EditScreen.kt:86`) ungated | P2 |
| Descriptions | "Back", "New countdown", "Previous", "Next" hardcoded English | P1 with localization |

Two things the audit got wrong and one it missed.

The audit's widget fix (`capped(fontScale, 1.35)`) contradicts platform guidance. Android 14+ scales non-linearly and the docs say not to hardcode equations from `Configuration.fontScale`, which is no longer a scalar ([non-linear font scaling](https://developer.android.com/about/versions/14/features)). **OPINION:** use `COMPLEX_UNIT_SP` with a documented clamp or `autoSizeTextType`, not a multiplier.

The mixed-unit problem is worse than "ignores font scale". The numeral is frozen at 11–58 dp while the extras rail, clock and empty state grow with the setting. At 200 % the wide layout's extras overflow a card whose hero did not move. That is a layout bug, not a preference.

The missed item: the widget's `contentDescription` is built from English literals (`WidgetRenderer.kt:536-541`), and because children are hidden, that string is the **entire** TalkBack experience of the widget.

## 2. Localization

Measured: 2 strings (`app_name`, `widget_description`), **0** `<plurals>`, **0** `values-*` locales, **no** `localeConfig`, ~57 user-visible literals in Kotlin, 8 `HardcodedText` in XML (lint), and five fixed date patterns in `Days.kt:27-43`. `MonthCalendar.kt:80` uses `"MMMM yyyy"`, so the month header is month-first in every locale. Dates are `uppercase(locale)`d, wrong for languages without case.

Required work, in order:

1. Extract all literals; add plurals for the five units and `ago`. English needs `one`/`other`; Polish needs five categories — the mechanism matters more than the first translation ([localization guide](https://developer.android.com/guide/topics/resources/localization)).
2. Replace patterns with `DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)` and `DateFormat.getBestDateTimePattern(locale, skeleton)`; drop or gate `uppercase`.
3. Add `res/xml/locales_config.xml` + `android:localeConfig`; AGP 8.1+ generates it from resources, so this becomes free after step 1 ([per-app languages](https://developer.android.com/about/versions/14/features)).
4. Verify with `@Preview(locale = "ar")` and a pseudo-locale pass: `adb shell setprop persist.sys.locale en-XA`.

**OPINION:** ship English-only for 1.0. The cost is not translation but the RTL and plural rework of every screen plus the widget. Doing steps 1–3 now (mechanical) and translations later is the right split; shipping `ar` before the chevron mirrors would be worse than not shipping it.

## 3. Performance

| Item | State | Impact |
|---|---|---|
| `isMinifyEnabled` | `false` (`app/build.gradle.kts`) | 8.6 MB APK; R8 typically removes 20–35 % of code here |
| Baseline profile | no `app/src/main/baseline-prof.txt`, no `profileinstaller` dependency; `assets/dexopt/baseline.prof` is dependency-merged only | Until's own startup path is interpreted on first run |
| Macrobenchmark | absent | cold start, jank, low-end behaviour all unmeasured |
| Compose stability | `Countdown` holds `LocalDate`/`LocalTime`; only `UntilColors` is `@Immutable` | `Countdown` is inferred **unstable**, so list rows recompose on any parent change |
| Startup work | `updateAll()` runs synchronously on the main thread on every configuration change (`WidgetRenderer.kt:55-66`) | theme switch rebuilds every widget before the first frame |

The cheapest real win is `@Immutable` on `Countdown` (one annotation), then R8. A Baseline Profile is worth ~30 % on first launch by Google's number ([Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/overview)) but needs a `com.android.test` module and a benchmark variant. **OPINION:** R8 now, profile after the 12×14 test, benchmark only if a low-end device feels slow. Macrobenchmark must run on hardware; emulator numbers are not representative ([Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)). One cold-start run on the OnePlus is enough.

## 4. Play policy for a local-only app

| Item | Status | Source |
|---|---|---|
| Data safety | "No data collected" is **correct**: on-device processing is explicitly out of scope | [Data safety](https://support.google.com/googleplay/android-developer/answer/10787469) |
| Privacy policy | **mandatory** even with zero collection, and must also be linked in-app | [Prepare for review](https://support.google.com/googleplay/android-developer/answer/9859455) |
| Target API 36 | compliant; new apps and updates must target 36 from **31 Aug 2026** | [Target API](https://developer.android.com/google/play/requirements/target-sdk) |
| 16 KB pages | verified: `zipalign -c -P 16` passes; `libandroidx.graphics.path.so` present in 4 ABIs. Play blocks non-compliant **updates from 1 Feb 2027** | [16 KB](https://developer.android.com/guide/practices/page-sizes) |
| Widgets | no widget-specific Play policy; widgets fall under core app quality (touch targets, contrast, descriptions, startup) and "functional reliability" at production review | [Core app quality](https://developer.android.com/docs/quality-guidelines/core-app-quality) |
| DSA trader | must be declared by **1 Feb 2027**; non-trader is defensible for a free, unmonetized app, but users in EEA/UK are then told consumer rights do not apply | [Trader status](https://support.google.com/googleplay/android-developer/answer/17594752) |
| Personal account 12/14 | **not started**; 12 testers opted in continuously for 14 days, then production access | [App testing](https://support.google.com/googleplay/android-developer/answer/14151465) |
| Artifacts | `play/screenshots/*` predate the design pass; GitHub release assets older than the local AAB | `PLAY_CHECKLIST.md` |

**OPINION:** the privacy policy requirement is the one most often assumed away for local-only apps — it is not optional, and Until already satisfies it. The real critical path is the 12×14 test, which can run in parallel with every engineering item. Recruit 15+.

## 5. Testing strategy without bloat

Today: 8 JVM tests in `DaysTest.kt`, 66 lint warnings and 0 errors (26 are `SmallSp` in widget XML), zero instrumentation, zero previews, zero `testTag`, no CI.

Add four layers, cheapest first.

1. **Widget contract tests (instrumented, 1 class, ~4 cases).** Build `RemoteViews`, `apply()` onto a `FrameLayout`, assert hero text, content description, and that the empty state is tappable. This catches the class of bug the audit found and needs no production code.
2. **Compose UI tests (~5 cases).** `createAndroidComposeRule`: home row at 200 % does not overlap; chevron mirrors under `ar`; extras toggle reports checked state; delete dialog traps focus; empty state exposes one labelled action. Add `ui-test-junit4` and `testTag` on the four nodes the tests need.
3. **Screenshot tests (6 previews × light/dark × font 1.0/2.0).** There are currently **no** `@Preview` composables, so this starts with six previews. Tooling is in flux: the standalone screenshot plugin is deprecated for AGP 9.5 test suites ([screenshot testing](https://developer.android.com/studio/preview/compose-screenshot-testing)). On AGP 8.13, either wait or use Roborazzi. **OPINION:** add the previews now; wire the runner after the AGP upgrade.
4. **CI (one GitHub Actions workflow).** `assembleDebug`, `testDebugUnitTest`, `lintDebug`, `bundleRelease` on tags, failing on new lint warnings via a baseline. No device farm.

Device matrix: Pixel 8 API 36 (exists), one API 33 AVD (linear font scaling, different widget radius), 320 dp width, and the OnePlus for widget reality. Play's pre-launch report adds a free sweep on every upload.

## 6. Prioritized plan

**P0 — before the closed test (days).**
1. Regenerate `play/screenshots/` and release assets; bump `versionCode`.
2. Extras semantics: `Modifier.toggleable(value, role = Role.Checkbox, onValueChange = …)` on the clickable, label on the same node.
3. RTL: mirror the chevron with `LocalLayoutDirection`, mirror push direction, relabel Start/End.
4. `@Immutable` on `Countdown`; `isMinifyEnabled = true` + `shrinkResources`; re-check alignment.

**P1 — before production access (weeks).**
5. Extract strings + plurals; localized date skeletons; widget content description from resources.
6. Widget typography in `sp` with a documented clamp, so 200 % cannot overflow.
7. 48 dp: swatches, calendar cells at ≥360 dp.
8. Widget contract tests + 5 Compose UI tests, in CI.
9. Baseline profile + one cold-start benchmark on hardware (only if low-end feels slow).

**P2 — after 1.0.**
10. `localeConfig`, translations, pseudo-locale pass.
11. `heading()`/`liveRegion`/`collectionInfo`; gate auto-focus on touch-exploration off.
12. Screenshot test runner; `WidgetLabActivity` parity with release.

## 7. Verification commands

```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/zulu-17.jdk/Contents/Home
cd ~/Downloads/Until

# Build + unit + lint (baseline gate)
./gradlew clean assembleDebug testDebugUnitTest lintDebug
grep -c "Error:" app/build/reports/lint-results-debug.txt     # expect 0
grep -c "Warning:" app/build/reports/lint-results-debug.txt   # record the number

# Release bundle, then prove 16 KB alignment and no debug cert
./gradlew bundleRelease
SDK=$(grep sdk.dir local.properties | cut -d= -f2)
"$SDK/build-tools/35.0.0/zipalign" -c -P 16 -v 4 Until-1.2.1.apk | tail -1   # "Verification succesful"
unzip -l Until-1.2.1.apk | grep -E "lib/.*\.so$"                              # alignment scope
"$SDK/build-tools/35.0.0/apksigner" verify --print-certs Until-1.2.1.apk | head -3

# Font scale sweep (app + widget)
adb shell settings put system font_scale 2.0
adb shell am force-stop com.untilstudio.until
adb shell am start -n com.untilstudio.until/.MainActivity
adb exec-out screencap -p > artifacts/after/home-font200.png
adb shell settings put system font_scale 1.0

# RTL + pseudo-locale
adb shell setprop persist.sys.locale ar
adb shell am force-stop com.untilstudio.until && adb shell am start -n com.untilstudio.until/.MainActivity
adb shell setprop persist.sys.locale en-XA   # then re-check truncation
adb shell setprop persist.sys.locale en-US

# Reduced motion
adb shell settings put global animator_duration_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global window_animation_scale 0

# TalkBack tree dump (widget + config)
adb shell settings put secure enabled_accessibility_services com.google.android.marvin.talkback/com.google.android.marvin.talkback.TalkBackService
adb shell uiautomator dump /sdcard/ui.xml && adb pull /sdcard/ui.xml

# Cold start (3 runs, release build on hardware)
adb shell am start -W -n com.untilstudio.until/.MainActivity | grep TotalTime
```

Do not run the font-scale and locale commands against the OnePlus; project rules reserve it for manual widget checks.

## Sources

- [Target API level requirements](https://developer.android.com/google/play/requirements/target-sdk)
- [16 KB page sizes](https://developer.android.com/guide/practices/page-sizes)
- [Data safety](https://support.google.com/googleplay/android-developer/answer/10787469) · [Prepare your app for review](https://support.google.com/googleplay/android-developer/answer/9859455)
- [Personal-account testing](https://support.google.com/googleplay/android-developer/answer/14151465) · [Trader status](https://support.google.com/googleplay/android-developer/answer/17594752)
- [Core app quality](https://developer.android.com/docs/quality-guidelines/core-app-quality)
- [Non-linear font scaling](https://developer.android.com/about/versions/14/features) · [Compose semantics](https://developer.android.com/develop/ui/compose/accessibility/semantics)
- [Localization](https://developer.android.com/guide/topics/resources/localization)
- [Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/overview) · [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
- [Compose screenshot testing](https://developer.android.com/studio/preview/compose-screenshot-testing)
