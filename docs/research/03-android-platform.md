# Android platform reality check — widgets, launchers, scheduling

Scope: minSdk 26 / targetSdk 36, XML `RemoteViews` widgets. Prior source `docs/audit/03-android.md`, re-verified against primary docs; where it is wrong, this file says so. **FACT** = documented or visible in the API surface. **OPINION** = judgement.

## 1. Android 15/16 widget APIs

- **FACT** Generated previews are API 35+: `AppWidgetManager.setWidgetPreview(ComponentName, int categories, RemoteViews)`, plus `getWidgetPreview`, `removeWidgetPreview`, `AppWidgetProviderInfo.generatedPreviewCategories`. No callback — the app pushes; the guide quotes a default rate limit of "approximately two calls per hour"; the push notifies hosts via `onProvidersChanged`. [1][2]
- **FACT** `WIDGET_CATEGORY_NOT_KEYGUARD` is `data-version-added="36"` — Android 16's only new widget-category constant. `WIDGET_CATEGORY_KEYGUARD` and `initialKeyguardLayout` survive. [3]
- **FACT** `widgetFeatures` and `configuration_optional` are API 31. `configuration_optional` only makes sense with `reconfigurable`: the host may skip the config Activity, and the user can still reconfigure. [4]
- **FACT** `targetCell*` and `maxResize*` are API 31; `targetCell*` is used *instead of* `minWidth/minHeight` on 12+. `minResize*` "has no effect if it is greater than minHeight"; `maxResize*` has no effect if smaller than `min*`. [3]
- **FACT** A host may size a widget **larger** than `maxResize*`. Range declarations are hints. [5]
- **FACT** `RemoteViews(Map<SizeF, RemoteViews>)` (API 31) is resolved by the host: "the layout with the largest area that fits entirely in the provided size" wins with a 1 dp margin; otherwise the **smallest** area. Max **16** buckets (`MAX_INIT_VIEW_COUNT`) or `IllegalArgumentException`. [6]
- **FACT** Buckets exist so "the system doesn't have to wake up the app every time it displays the widget in a different size". [5]
- **FACT** `OPTION_APPWIDGET_SIZES` is a `List<SizeF>` in dp supplied by the host, and "might be empty or null" when the launcher doesn't support it. [5][7]
- **FACT** `requestPinAppWidget` needs a foreground activity/service, never launches the config Activity, and may be ignored. [7]
- **FACT** With a config Activity the system does **not** send `ACTION_APPWIDGET_UPDATE` on creation; the Activity must do the first update. [8]
- **FACT** Precedence: `setWidgetPreview` > `previewLayout` (API 31) > `previewImage`. [1][3]

## 2. RemoteViews vs Glance

- **FACT** Allowed layouts: `AdapterViewFlipper`, `FrameLayout`, `GridLayout`, `GridView`, `LinearLayout`, `ListView`, `RelativeLayout`, `StackView`, `ViewFlipper`. Widgets: `AnalogClock`, `Button`, `Chronometer`, `ImageButton`, `ImageView`, `ProgressBar`, `TextClock`, `TextView`, plus API 31 `CheckBox`/`RadioButton`/`RadioGroup`/`Switch`. "Descendants of these classes are not supported." [6]
- **FACT** Glance is "restricted by the limitations of `AppWidgets` and `RemoteViews`", and `TextStyle.fontFamily` supports system fonts only — "custom fonts in apps aren't supported". Inter would be lost in a Glance rewrite. [9]
- **FACT** Custom fonts do work in XML RemoteViews: the host inflates with the provider's resources, so `@font/inter_medium` resolves. Until already ships six Inter TTFs and uses them everywhere.
- **FACT** No animation API exists in `RemoteViews`. Live behaviour is `Chronometer`/`TextClock` ticks plus host-driven `autoAdvanceViewId`. [3][6]
- **FACT** No blur: `RemoteViews` exposes no `RenderEffect`/blur action, and the launcher cannot sample the wallpaper for the widget. [6]
- **FACT** Collections need `RemoteViewsService` + `RemoteViewsFactory`; Glance `LazyColumn` is a `ListView`, and snap scrolling needs `compileSdk 37` + Android 17. [9]
- **FACT** Images: `system_server` budgets `6 * width * height` bytes across every bucket. At target 37 it throws; at 36 and below it only logs. `partiallyUpdateAppWidget` appends image actions without evicting old ones. [10]
- **FACT** Resource IDs are preferred to inline bitmaps ("reduce the size of the final `RemoteViews` object"). URI images skip the IPC cap but decode at full resolution in the host heap. [9][10]
- **FACT** 16 KB: apps targeting 35+ must support 16 KB pages on 64-bit devices on Play, deadline **February 1, 2027** (not Nov 2025). Java/Kotlin-only apps comply — Until does not: `Until-1.2.1.apk` ships `libandroidx.graphics.path.so` on four ABIs. Verified: `zipalign -c -P 16` passes; every `LOAD` segment is `2**14`. [11]

## 3. Scheduling, Doze, alarms, foreground services

- **FACT** `updatePeriodMillis` cannot go below 30 minutes; `0` disables it. `onUpdate` runs in a `BroadcastReceiver` with a ~10 s ANR budget. [5][12]
- **FACT** Doze defers *all* standard alarms including `setExact`/`setWindow` and stops JobScheduler/WorkManager. `setAndAllowWhileIdle` "can[not] fire alarms more than once per nine minutes, per app". [13]
- **FACT** Exact alarms need `SCHEDULE_EXACT_ALARM` (user-granted, not pre-granted to fresh installs targeting 33+) or `USE_EXACT_ALARM` (auto-granted, Play-restricted). Neither fits "no new permissions". [14]
- **FACT** `startForegroundService` from `onReceive`/`onUpdate` throws `ForegroundServiceStartNotAllowedException`. [12]
- **FACT** `ACTION_DATE_CHANGED` is **not** on the implicit-broadcast exemption list; `TIME_SET` and `TIMEZONE_CHANGED` **are**. A manifest `DATE_CHANGED` receiver is therefore not guaranteed on targetSdk 26+. [15]
- **FACT** `Chronometer` base "should be based off of `SystemClock.elapsedRealtime()`". [6] It self-ticks in the host, needs no alarm, and stops advancing visually when not drawn.
- **OPINION** Until's minute/hour `setAndAllowWhileIdle` branch is the weakest part of the model: minute precision is unachievable in Doze, and 1,440 alarms/day is a battery and review smell.
- **OPINION (derived)** `Chronometer` counts on the elapsed-realtime base while the target is wall-clock. A clock or timezone change moves the target without moving the base, so re-rendering on `TIME_SET`/`TIMEZONE_CHANGED` is correctness, not polish.

## 4. Form factors, lock screen, launcher variance

- **FACT** Exact-size layouts are "typically two sizes for phones and four sizes for foldables"; `displayMetrics` can report an inactive display, so the memory budget should use `WindowMetrics` (API 30+). [5][10]
- **FACT** Corner radius is device-controlled: `system_app_widget_background_radius` is "never larger than 28 dp", inner radius = `systemRadius − widgetPadding`; dimensions "may vary across devices". [16]
- **FACT** Android 16 ignores `screenOrientation`, `resizeableActivity`, and aspect limits on `sw>=600dp` at target 36 (opt-out dies at 37), and removes the edge-to-edge opt-out. This hits the config Activity and previews, not the widget. [17]
- **OPINION** On phones there is no third-party keyguard widget surface in current Pixel or Samsung builds; tablets are the only place `keyguard` is worth testing. Declare `NOT_KEYGUARD` on API 36+ only if a host offers it.
- **OPINION** Launcher variance is undocumented and not cosmetic: whether a host supplies `OPTION_APPWIDGET_SIZES`, its grid snapping, its radius, and whether it shows generated previews change what users see. Test on hardware, not the emulator.

## 5. Launcher test matrix

Per row: add, resize through the full range, rotate, reboot, force-stop and relaunch the launcher, read `adb shell dumpsys appwidget`, then test font scale 2.0 and TalkBack.

| Host | Why | Verify | Pass |
|---|---|---|---|
| Pixel Launcher, Pixel 8 / API 36 | Reference host | Preview source; bucket at 2×1, 4×2, 4×4 | Right layout per size, preview not stretched |
| Pixel 9 / API 36 QPR | Current Pixel | Same; `NOT_KEYGUARD` ignored | Identical |
| Samsung One UI (S24/S25) | 4×6 grid, hard snap | Cell height at 2×1; radius vs 16 dp drawable; size list | No clipping, no double-rounded corner |
| OnePlus CPH2585 (OxygenOS 15/16) | Owner's device | Reported sizes; reconfigure entry; preview source | Reconfigure works; fallback documented |
| Nothing OS (Phone 2a/3) | Custom launcher | Preview legibility; resize steps; padding | Text legible at minimum size |
| Nova Launcher | Subgrid sizing | Empty size list? buckets still sane? | Smallest fallback readable |
| Lawnchair / Niagara | AOSP-adjacent vs list host | Niagara: no free resize. Lawnchair: size list | No crash, no zero-size layout |
| Pixel 9 Pro Fold / Z Fold 6 | Inner and outer dp sizes | Outer vs inner bucket; `WindowMetrics` budget | No stale layout after fold |
| Pixel Tablet, API 36 | Only keyguard surface | Keyguard add, `initialKeyguardLayout` | Absent on phones, present here |

## 6. Implications for Until

1. Metadata is incomplete: no `maxResize*`; `minResizeHeight=50dp` works only because it is below `minHeight=110dp`; `previewImage` is a fallback below 31 only.
2. Resize re-renders through the app (`onAppWidgetOptionsChanged` → `WidgetRenderer.update()`) — the wakeup buckets exist to avoid.
3. `DATE_CHANGED` is probably dead; the midnight alarm and app-launch render keep the count correct.
4. The minute path cannot deliver minute precision under Doze and runs 1,440 alarms/day awake.
5. 7sp/9sp text (15 uses of 9sp) cannot survive font scale 2.0 inside 40–110 dp heights.
6. 16 KB is not free: Compose pulls a `.so`. It passes today and must be re-checked per release.
7. No `@android:id/background` on the root means the Android 12 launch transition is not enabled. [18]

## 7. Ranked recommendations

1. **Ship `setWidgetPreview`** (API 35+, guarded, on first launch and after the active countdown changes). Cheapest picker win; no permission, no dependency. Keep `previewLayout`/`previewImage` for 26–34.
2. **Adopt the `SizeF` map** with the four existing layouts: buckets ≤ real dp size, aspect-matched, ≤16; keep `onAppWidgetOptionsChanged` as the ≤30 / exact-size path.
3. **Delete the minute/hour alarm branch.** Keep midnight + `TIME_SET`/`TIMEZONE_CHANGED` + `Chronometer` seconds; render minute text at update time and accept Doze staleness, or express sub-hour values through `Chronometer`.
4. **Fix resize metadata and type**: add `maxResize*`, 12sp floor, drop 7sp/9sp prefixes at small buckets, add `@android:id/background`.
5. **Verify `configuration_optional` first paint** on device — if the host skips config, confirm the widget renders instead of showing `initialLayout`.
6. **Add a 16 KB + `.so` release check** (`zipalign -c -P 16`, `llvm-objdump -p | grep LOAD`).
7. **Do not migrate to Glance.** Revisit only for a scrolling collection or stateful control.

## 8. Do NOT copy

- **Do not copy "Android 15 rate-limits previews to 2/hour" as a hard limit** — it is the documented default, absent from the API reference.
- **Do not copy `minResizeHeight≥50dp` alone.** `minResize*` above `min*` silently does nothing, and the host may exceed `maxResize*`.
- **Do not copy "add a v31 drawable" as the whole corner fix.** The radius is OEM-controlled up to 28 dp and the host may crop again.
- **Do not copy "4 buckets" as a target.** Selection is area-based with a 1 dp fit margin and a smallest-area fallback; a wrong bucket is worse than none.
- **Do not copy "16 KB is a non-issue for a Kotlin app".** This APK ships native libraries.
- **Do not copy "use WorkManager for updates".** It adds a dependency, has a 15-minute floor, and Doze defers it like an alarm.
- **Do not copy exact-alarm or foreground-service patterns** from generic countdown-widget advice; both are excluded by product constraints and Play policy.
- **Do not copy iOS "widget families" or accessory widgets.** Android exposes dp ranges and a `keyguard` category phones don't host.

## Sources

1. Widget previews — https://developer.android.com/develop/ui/views/appwidgets/previews
2. Android 15 features — https://developer.android.com/about/versions/15/features
3. `AppWidgetProviderInfo` — https://developer.android.com/reference/android/appwidget/AppWidgetProviderInfo
4. Glance configuration — https://developer.android.com/develop/ui/compose/glance/configuration
5. Flexible widget layouts — https://developer.android.com/develop/ui/views/appwidgets/layouts
6. `RemoteViews` — https://developer.android.com/reference/android/widget/RemoteViews
7. `AppWidgetManager` — https://developer.android.com/reference/android/appwidget/AppWidgetManager
8. Configure widgets — https://developer.android.com/develop/ui/views/appwidgets/configuration
9. Glance build UI — https://developer.android.com/develop/ui/compose/glance/build-ui
10. Android 17 widget memory limit — https://developer.android.com/about/versions/17/behavior-changes-17#memory-limit-widget
11. 16 KB page sizes — https://developer.android.com/guide/practices/page-sizes
12. Create a basic widget — https://developer.android.com/develop/ui/views/appwidgets
13. Doze and App Standby — https://developer.android.com/training/monitoring-device-state/doze-standby
14. Alarms — https://developer.android.com/develop/background-work/services/alarms/schedule
15. Implicit broadcast exceptions — https://developer.android.com/guide/components/broadcast-exceptions
16. Android 12 widgets — https://developer.android.com/about/versions/12/features/widgets
17. Android 16 behaviour changes — https://developer.android.com/about/versions/16/behavior-changes-16
18. Enhance your widget — https://developer.android.com/develop/ui/views/appwidgets/enhance
