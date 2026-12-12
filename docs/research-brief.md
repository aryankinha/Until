# Until — merged research brief

Inputs: `docs/audit/02-apple.md`, `03-android.md`, `04-competitive.md`, `01-codebase.md`. Full source URLs are in those files. This brief keeps the facts that change decisions.

## 1. Apple: the numbers that matter

| Rule | Value | Source |
|---|---|---|
| Widget margin | 16 pt standard; 11 pt tight for groupings | [HIG Widgets](https://developer.apple.com/design/human-interface-guidelines/widgets) |
| Widget type floor | 11 pt minimum | [HIG Widgets](https://developer.apple.com/design/human-interface-guidelines/widgets) |
| Text contrast | 4.5:1 minimum; 7:1 for small custom text | [HIG Typography](https://developer.apple.com/design/human-interface-guidelines/typography), [Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility) |
| Touch target | 44×44 pt | HIG Accessibility |
| Corner radius | No number; `ContainerRelativeShape` follows the container | HIG Widgets |
| iPhone sizes (393×852) | small 158×158, medium 338×158, large 338×354 | HIG Widgets |
| Type scale (Large) | 34/28/22/20/17/13/11 pt; Body 17/22 | HIG Typography |
| Tracking | −26/1000 em at 17 pt; +14 at 30 pt; +41 at 6 pt | HIG Typography |
| Widget refresh | 40–70 per 24 h (~15–60 min) | [WidgetKit freshness](https://developer.apple.com/documentation/widgetkit/keeping-a-widget-up-to-date) |
| Widget transitions | Up to 2 s | HIG Widgets |
| Appearance | Full color, accented, vibrant; every widget must survive a single tint | [WidgetKit rendering modes](https://developer.apple.com/documentation/widgetkit/preparing-widgets-for-additional-contexts-and-appearances) |
| Materials | No glass/blur in the content layer | HIG Materials |

Apple's structural advice is size-minimalism: one well-chosen size beats four stretched ones; larger sizes add layers of the same subject, not more of the same layer. It also warns against app-specific appearance settings and against in-app widget lookalikes.

**Implications for Until**
1. 2×2 is the reference composition; 4×2/4×4 add secondary capacity, not scaled-up content.
2. Raise widget text to 11 pt/dp; 2×1 must become count-only or grow.
3. Test Frost and Paper forced to one hue; a background distinction that disappears in monochrome is decorative.
4. Keep the chrome/content split: no glass on content; Frost is tinted paper, not a material.
5. Design the zero/past state; the date is the emotional peak.
6. Haptics are in-app only; widgets cannot vibrate.

## 2. Android: the constraints that override

| Constraint | Consequence | Source |
|---|---|---|
| Launchers expose dp ranges, not families | Four buckets, responsive type; declare min/max resize | [Flexible layouts](https://developer.android.com/develop/ui/views/appwidgets/layouts) |
| RemoteViews cannot animate, blur, or sample wallpaper | Frost has no contrast guarantee; use near-opaque surfaces | [App widgets](https://developer.android.com/develop/ui/views/appwidgets) |
| System crops widget corners | Use `system_app_widget_background_radius` (≤28 dp) on 12+; 16 dp fallback | [Android 12 widgets](https://developer.android.com/about/versions/12/features/widgets) |
| Font scaling is non-linear to 200% | 9–10 sp labels cannot survive; 12 sp minimum is safer | [Android 14 font scaling](https://developer.android.com/about/versions/14/features) |
| Edge-to-edge enforced at target 35+ | Consume insets; no status-bar colour APIs | [Edge-to-edge](https://developer.android.com/develop/ui/views/layout/edge-to-edge) |
| Predictive back default at 36 | `BackHandler` required; `onBackPressed` dead | [Android 16 changes](https://developer.android.com/about/versions/16/behavior-changes-16) |
| Haptics are View-level | `HapticFeedbackConstants`; no `VIBRATE` permission | [Haptics](https://developer.android.com/develop/ui/views/haptics) |
| Doze throttles alarms | Midnight + `Chronometer` + broadcasts; never promise minute precision | [Doze](https://developer.android.com/training/monitoring-device-state/doze-standby) |
| Glance fonts are system-only | Keep RemoteViews; a Glance rewrite loses Inter | [Glance theme](https://developer.android.com/develop/ui/compose/glance/theme) |

**Implications for Until**
1. Widget corners: add `drawable-v31`/`drawable-night-v31` variants; keep 16 dp below 31.
2. Frost: raise to ~72% white (light) and ~45–55% black (night) or use Paper; verify composited contrast.
3. Widget type: 11 dp floor; 2×1 count-only; 2×2 suffix to 11; extras/date to 10.5–11.
4. Metadata: `minResizeHeight` ≥50 dp, `maxResize*`, `previewImage`; keep `reconfigurable`.
5. Accessibility: `strings.xml`, plurals, `importantForAccessibility="no"` on the ticking Chronometer.
6. Haptics: `CONFIRM` on save, `REJECT` on invalid, `VIRTUAL_KEY` on primary; respect touch-feedback setting.
7. Reduced motion: gate `Appear` on animator duration scale; remove the 35 ms delay.
8. Keep RemoteViews; do not migrate to Glance for this product.

## 3. Competitive: what to take, what to refuse

Observed at product pages on 13 Dec 2026 (details in `04-competitive.md`):
- **Widgetsmith** documents nine manual placement steps and a possible reboot. Until can call `requestPinAppWidget`; the pin is the activation.
- **Color Widgets** sells the artifact, not the form: rows of finished widgets at real aspect ratios.
- **Widgy/KWGT** are power tools; their capability ceiling is the approachability floor.
- **Brass** sells an aesthetic bundle; **Time Until** added wallpapers, habits, alarms. Both are the bloat case studies.
- **Prometheus Countdown** has 10M+ installs; **Time Until** 5M+. Restraint is the differentiator, not the backlog.

Take:
1. Preview-as-product: show the widget, not a list of labels.
2. Scope control: “this widget” vs “this event” at the point of change.
3. Free core; no slot limits, no paywall.
4. Calendar-shaped change (today, day after), not seasonal decoration.

Refuse:
1. Manual-placement help articles for a step Android can automate.
2. Marketplaces, icon packs, themes, weather, habits, alarms.
3. Paying to remove friction the app created.
4. A widget replica inside the app.

Gaps for Until:
- The widget is an object with its own bound event and settings, not an export.
- Nobody designs “today”, “1 day since”, and archive.
- Numerals are treated as a font list, not a fixed optical system.

## 4. Conflicts and decisions

| Conflict | Decision |
|---|---|
| Apple one size vs Android four | Four buckets; 2×2 reference; others add secondary capacity |
| Apple 16 pt vs code 12/20/24 | Keep 12 on 2×2, 20/12 on 4×2, 24/20 on 4×4; document 12 as tight |
| Apple 11 pt vs 9–10 dp widget text | Raise to 11 dp; keep dp for fixed layout; S/M/L is the accessibility control |
| Apple continuous corners vs 16 dp | System radius 12+; 16 fallback |
| Fixed brand vs Material You | Fixed paper/ink; M3 only for system chrome |
| Frost material vs contrast | Near-opaque Frost or Paper; no blur |
| Widget haptics vs Android | In-app haptics only |

## 5. What this pass adopts

- Empty widget → config activity; no auto-retarget.
- 48 dp action/option targets.
- Ceiling weeks/months for future dates.
- Responsive widget numeral at actual size; type floor; system corners; contrast-safe Frost.
- Rotation-safe config; eyebrow tracking; “ago”; extras checked state.
- Haptics on save/delete; reduced-motion branch.
- Docs regenerated from code; no new libraries.

## 6. Deliberately deferred

- Post-date archive model (Today / 1 day since / archived) — large product change; next pass.
- Pin-and-confirm onboarding sheet — needs launcher matrix testing.
- Presets above the config form — design system groundwork first.
- Optional support purchase — no paywall now; Play listing is free.
- `RemoteViews(Map<SizeF,…>)` bucket mapping — current responsive type fixes the symptom; revisit if resize jank appears.
- Localization beyond English — strings extraction first, translation later.
