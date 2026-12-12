# Until — Android platform rulebook

Scope: platform correctness for a minSdk 26 / targetSdk 36 app with XML RemoteViews widgets. Apple HIG is in `01-design-research.md`. **R** = requirement (platform behaviour or hard constraint). **r** = recommendation.

---

## 1. Widget sizing: buckets, not families

Android has no small/medium/large. A launcher gives a **dp range**, and grids vary. On a 5×4 phone grid: `(73n−16) × (118m−16)` dp portrait — 2×1 ≈ 130×102, 2×2 ≈ 130×220, 4×2 ≈ 276×220, 4×4 ≈ 276×455. [1]

- **R** Declare `targetCellWidth/Height` (12+) *and* `minWidth/minHeight` (fallback), plus `minResize*` and `maxResize*`.
- **R** Support every size in that range; the launcher may exceed max. No families.
- **r** Prefer 4 buckets via `RemoteViews(Map<SizeF, RemoteViews>)`: the launcher picks the best fit **without waking the app**, so resizing is smoother and cheaper than re-rendering in `onAppWidgetOptionsChanged`. [1]
- **r** `OPTION_APPWIDGET_MIN_WIDTH/HEIGHT` is a rough proxy; `OPTION_APPWIDGET_SIZES` only when buckets are infeasible. [1]
- Widget gestures are **touch and vertical swipe only**; horizontal swipes belong to the launcher. [2]
- `widgetCategory="keyguard"` exists in the API, but phone launchers don't host lock-screen widgets. Treat it as a tablet-only bonus, never a design target. [3]

## 2. Picker, preview, configuration

- **r** `previewLayout` (12+, scalable, same layout as the real widget with realistic values) **and** `previewImage` for ≤11. [4]
- **r** Android 15+: `setWidgetPreview()`; rate-limited to ~2 calls/hour, so set it on first launch or after data changes. [4]
- **R** Configure via `android:configure`; on ≤11 it launches on **every** add, so keep it fast and cancellable. On 12+ add `widgetFeatures="reconfigurable"` and consider `configuration_optional` for tap-to-add flows. [5]
- **r** Keep `description` (you do) and put `@android:id/background` on the root to enable the 12+ transition animation. No broadcast trampolines. [6]

## 3. RemoteViews: what is actually impossible

Supported: a fixed set of framework views (Frame/Linear/Relative/Grid layouts, `TextView`, `ImageView`, `Button`, `ProgressBar`, `Chronometer`, `ViewFlipper`/`AdapterViewFlipper`, collection views). No custom `View` subclasses. [2]

You cannot **animate** (`ViewFlipper` auto-advance and `Chronometer` ticks are the only live behaviour) [2][7], **blur** (no `RenderEffect`, no window blur — the launcher composites the widget), or **sample the wallpaper**, so translucent surfaces have unpredictable contrast. You cannot run Compose either: Glance translates composables into RemoteViews and "is restricted by the limitations of AppWidgets and RemoteViews". [7]

Glance buys responsive `SizeMode`, state and less boilerplate, but its `TextStyle.fontFamily` supports **system fonts only — custom app fonts are not supported**. [7] Decisive for Until: `res/font/inter_*` works in XML RemoteViews and would be lost in a Glance rewrite. Keep RemoteViews.

**R** Bitmap budget: `system_server` caps widget images at ~`6 × width × height` bytes (enforced from Android 17). [2] Irrelevant while text-only. Never use `partiallyUpdateAppWidget` for images — it appends actions and retains old allocations until the next full update.

## 4. Rounded corners and Material 3 surfaces

- **R** Android 12+ crops widget corners automatically; the radius is device/OEM controlled. Use `@android:dimen/system_app_widget_background_radius` (never larger than 28dp) for the container, with inner radius `systemRadius − widgetPadding`. Fall back to a custom attr in `values/`, system dimen in `values-v31/`. [7][8]
- **R** Keep content out of the crop zone; a hard-coded radius on the wrong launcher double-rounds or leaves a square corner behind a rounded crop. [6]
- **R** Opaque (or near-opaque) surface. Android gives no vibrancy/material guarantee over the wallpaper; a 58%-white frost over a dark photo is a contrast bug, not a style.
- **r** Material 3 is the current widget styling baseline (`Theme.Material3.*` in the widget root, `?attr/colorSurface`, `?attr/colorPrimaryContainer`). If the brand must stay fixed, set the M3 parent and override the specific roles — that keeps system-drawn parts (ripples, compound buttons, config Activity) consistent. [6][9]

## 5. Dynamic color: when to use it

Dynamic Color (12+) derives a tonal scheme from the wallpaper via `DynamicColors.applyToActivitiesIfAvailable()` and `ThemeOverlay.Material3.DynamicColors.DayNight`; widgets opt in per-layout with `Theme.Material3.DynamicColors.DayNight` and `?attr/*` roles (`values-v31` opt-in, `values/` fallback). [9][6]

It is a **user expectation for M3 apps, not a mandate**. Monochrome ink-on-paper is a legitimate fixed brand, and Material 3 documents retaining brand colours (optionally harmonised). **R** still ship a real dark theme and use system roles for system-drawn chrome. **r** Offer "use system colours" for the accent/selection role only, leaving the paper intact.

## 6. Edge-to-edge, insets, nav, back

- **R** With targetSdk 35+ edge-to-edge is enforced on Android 15+, and at targetSdk 36 on Android 16 `windowOptOutEdgeToEdgeEnforcement` is **disabled**. Keep `enableEdgeToEdge()` for older devices. [10][11]
- **R** Consume insets, never magic padding: `systemBars()`, `displayCutout()`, `systemGestures()`. Bottom bars sit behind the nav bar; scrolling content draws behind it with `clipToPadding=false`. [10]
- **R** `statusBarColor`/`navigationBarColor` are no-ops on 35+. Drive icon appearance via `enableEdgeToEdge()`/`isAppearanceLightStatusBars`, not a static theme flag, if the theme can change at runtime.
- **R** Predictive back is default at targetSdk 36: `onBackPressed()` is never called and `KEYCODE_BACK` is not dispatched. Use `BackHandler`/`OnBackPressedDispatcher` (you do) or opt out temporarily with `android:enableOnBackInvokedCallback="false"`. [11][12]
- **R** Gesture nav reserves the screen edges; no required drag targets there.

## 7. Haptics and motion

- **R** Use `View.performHapticFeedback(HapticFeedbackConstants.*)` — `VIRTUAL_KEY`, `CONFIRM`, `REJECT`, `LONG_PRESS`. No **VIBRATE permission**, device-tuned primitives, honours the user's touch-feedback setting. [13]
- **R** Reserve `Vibrator`/`VibratorManager` + `VibrationEffect.createPredefined` for meaningful effects; never `createOneShot`/`createWaveform` for ordinary UI feedback (docs discourage: too loud). [13]
- **R** Reduced motion: gate custom animation on `ValueAnimator.areAnimatorsEnabled()` (system-wide, API 26+). Zero duration is a real setting, not an edge case. [14]
- **R** A widget tap **cannot** produce app-defined haptics — `RemoteViews` has no haptic API. Confirmation must happen in-app after launch; don't promise it on the widget.
- **r** Keep motion short (≈100–200ms), one property, no looping. Always-on ambient motion is not an Android idiom and costs frames on low-end devices.

## 8. Accessibility (hard gates)

- **R** Contrast: 4.5:1 below 18sp (or bold below 14sp); 3:1 for larger. Check composited widget surfaces, not the token in isolation. [15]
- **R** Touch targets ≥48×48dp — size the hit area, not the glyph. [15]
- **R** `contentDescription` states purpose and result, not visuals; decorative nodes get `null`/`importantForAccessibility="no"`. [15]
- **R** Font scaling: Android 14+ scales to 200% **non-linearly**. `sp` for text *and* line height, never `dp` line height, never arithmetic on `fontScale`/`scaledDensity`. [16]
- **R** RTL: `supportsRtl` + `start/end` (you do); mirror order, and drop positive `letterSpacing` for Arabic/Hebrew where tracking breaks joining scripts.
- **r** Localise `contentDescription`; a TalkBack user should not hear English in a Japanese locale. [15]

## 9. Performance, battery, Doze

- **R** `updatePeriodMillis` minimum is 30 minutes; `0` disables it. A midnight countdown needs neither. [2][17]
- **R** Doze defers **all** standard alarms (`setExact`, `setWindow`) and stops `JobScheduler`/WorkManager; `setAndAllowWhileIdle`/`setExactAndAllowWhileIdle` fire at most once per 9 minutes per app. Design for "late, then self-heals". [18]
- **R** WorkManager periodic minimum is 15 minutes, under the same deferrals. [18][19]
- **R** `onReceive` has a 10s budget: `goAsync()` or WorkManager beyond that; never `startForegroundService` from `onUpdate`. [2][17]
- **r** `Chronometer` is the correct live-seconds mechanism — no alarms, no wakeups, no per-second RemoteViews. [2]
- **r** Compose: scope recomposition (`derivedStateOf`, stable lambdas, `key` in lists); add a Baseline Profile so cold start and first-frame paths are AOT-compiled at install. [20]

---

## Where copying iOS literally breaks

| iOS idiom | Why it breaks on Android | Hybrid |
|---|---|---|
| `.ultraThinMaterial` / blur | Widgets can't blur or sample the wallpaper; contrast becomes wallpaper-dependent | Near-opaque surface + hairline border; blur only inside the app |
| Small/medium/large families | Launchers expose arbitrary dp ranges and grids | 4 dp buckets, content added by area |
| Continuous 16dp corner | OEM radius up to 28dp, launcher crops again | System radius + proportional inner radius |
| Accessory (lock-screen) widgets | Phones don't host them | Home screen only |
| Bare deep-link tap | 48dp minimum; long-press belongs to launcher | Full-widget PendingIntent + ≥48dp controls |
| Timeline reload budget | Doze, 30-min update floor, 9-min alarm floor | Midnight alarm + `Chronometer` + broadcast self-heal |
| `UIImpactFeedbackGenerator` | Widgets can't vibrate; haptics are View-level | In-app only, `HapticFeedbackConstants` |
| Reduce Motion toggle | Animator duration scale | `ValueAnimator.areAnimatorsEnabled()` |
| Per-VC status bar styling | Enforced edge-to-edge, deprecated colour APIs | Insets + icon appearance |
| Back swipe | Predictive back default at SDK 36 | `BackHandler`/`OnBackPressedDispatcher` |
| SF Pro everywhere | Custom fonts allowed, 200% non-linear scaling is not | `res/font` + `sp` + layout surviving 200% |

---

## Ten implications for Until

1. **Widget corners are wrong today.** `widget_bg_frost.xml` / `widget_bg_paper.xml` hard-code `android:radius="16dp"`. **R** add `drawable-v31/` variants using `@android:dimen/system_app_widget_background_radius` (≤28dp) with inner radius = `system − padding`. Otherwise launchers with 20–28dp crops double-round and content sits in the crop zone. [7][8]
2. **The frost surface fails contrast on dark wallpapers.** `#94FFFFFF` is 58% white; over a dark photo (`#949494`) `widget_muted` (70% ink) lands at ≈3.6:1 and `widget_faint` (60% ink) at ≈3.0:1 — under 4.5:1 for 9–11sp text. **R** raise the surface to ≈72% and use ≥92% or solid tokens for 9sp captions; confirm with Accessibility Scanner. [15]
3. **Type is below the legibility floor.** `widget_compact.xml` uses 6sp/7sp prefix/suffix and 9sp labels; at 200% scaling they blow the 40dp height or clip. **R** 12sp minimum for any text, drop prefix/suffix in the compact bucket instead of shrinking, `sp` line heights, test at font scale 2.0. [16]
4. **Sizing metadata is incomplete.** `countdown_widget_info.xml` lacks `maxResize*` and `previewImage`, and `minResizeHeight="40dp"` is below one landscape cell (51dp) — a 2×1 can get a height your content cannot fit. **R** `minResizeHeight≥50dp`, add `maxResize*` and `previewImage`; **r** `configuration_optional` so tap-to-add skips the config Activity on 12+. [1][4][5]
5. **Resize re-renders through the app.** `onAppWidgetOptionsChanged` → `WidgetRenderer.update()` wakes the process on every resize event, keyed on `OPTION_APPWIDGET_MIN_WIDTH/HEIGHT`. **r** use `RemoteViews(Map<SizeF, RemoteViews>)` with the four existing layouts so the launcher picks locally; keep the callback only for exact sizes. [1]
6. **The scheduling model is right — keep it.** `updatePeriodMillis="0"`, `setAndAllowWhileIdle`, midnight + `DATE_CHANGED`/`TIME_SET`/`TIMEZONE_CHANGED`, boot re-render, cancel on last widget. **R** never promise minute precision under Doze (allow-while-idle throttles to ≈1/9 min); the next broadcast self-heals. [18]
7. **`Chronometer` is the right answer for live seconds.** **R** keep it and never schedule per-second alarms or RemoteViews updates. If images arrive later, respect the `6×w×h` ceiling and avoid partial image updates. [2]
8. **Accessibility strings are hard-coded English.** `WidgetRenderer` builds `"${title}, ${unitDescription(...)}. Tap to open Until."`; Compose uses literal `"Back"`, `"New countdown"`, `"Previous"`. **R** move to `strings.xml` with plurals, describe the outcome ("42 days left, ends 24 Jan"), and set the ticking `Chronometer` `importantForAccessibility="no"` so TalkBack doesn't announce every minute. [15]
9. **Haptics belong in the app.** `CONFIRM` on save, `REJECT` on invalid input, `VIRTUAL_KEY` on primary taps via `LocalHapticFeedback` — no `VIBRATE` permission, no `Vibrator` call. [13]
10. **Navigation is compliant; verify the Android 16 changes.** `enableEdgeToEdge()` + `BackHandler` are correct, but at SDK 36 `onBackPressed`/`KEYCODE_BACK` are dead — test the back-to-home preview on an API 36 device, and drive status-bar icons from the controller rather than static `windowLightStatusBar` in `themes.xml`. [10][11][12]

**Where RemoteViews is right:** four fixed buckets, text + `Chronometer`, no images, no collection, no state, no network. A Glance migration would cost the Inter font (`TextStyle` is system-font only), add the Compose runtime to a zero-network app, and buy nothing you need. Revisit only for a scrolling list (Glance 1.3 snap-scroll) or stateful controls. [7]

---

## Sources

1. Flexible widget layouts — https://developer.android.com/develop/ui/views/appwidgets/layouts
2. Create a basic widget — https://developer.android.com/develop/ui/views/appwidgets
3. `AppWidgetProviderInfo` — https://developer.android.com/reference/android/appwidget/AppWidgetProviderInfo
4. Widget picker previews — https://developer.android.com/develop/ui/views/appwidgets/previews
5. Configure widgets — https://developer.android.com/develop/ui/views/appwidgets/configuration
6. Enhance your widget — https://developer.android.com/develop/ui/views/appwidgets/enhance
7. Glance: create a widget / build UI / theme — https://developer.android.com/develop/ui/compose/glance/create-app-widget , https://developer.android.com/develop/ui/compose/glance/build-ui , https://developer.android.com/develop/ui/compose/glance/theme
8. Android 12 widget improvements — https://developer.android.com/about/versions/12/features/widgets
9. Dynamic color — https://developer.android.com/develop/ui/views/theming/dynamic-colors
10. Edge-to-edge (Views) — https://developer.android.com/develop/ui/views/layout/edge-to-edge
11. Android 16 behaviour changes — https://developer.android.com/about/versions/16/behavior-changes-16
12. Predictive back — https://developer.android.com/guide/navigation/custom-back/predictive-back-gesture
13. Haptics — https://developer.android.com/develop/ui/views/haptics , https://developer.android.com/develop/ui/views/haptics/haptic-feedback
14. `ValueAnimator.areAnimatorsEnabled` — https://developer.android.com/reference/android/animation/ValueAnimator
15. Make apps more accessible — https://developer.android.com/guide/topics/ui/accessibility/apps
16. Non-linear font scaling (Android 14) — https://developer.android.com/about/versions/14/features
17. Advanced widgets (update types, 10s budget) — https://developer.android.com/develop/ui/views/appwidgets/advanced
18. Doze and App Standby — https://developer.android.com/training/monitoring-device-state/doze-standby
19. WorkManager periodic work — https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work
20. Baseline Profiles — https://developer.android.com/topic/performance/baselineprofiles/overview
