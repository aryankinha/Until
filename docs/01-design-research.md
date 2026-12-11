# Design Research — Until

## 1. Apple HIG foundations
- **Type scale (iOS, SF Pro, pt):** 34 largeTitle / 28 title1 / 22 title2 / 20 title3 / 17 body / 15 subheadline / 13 footnote / 12 caption1 / 11 caption2. Use three or four, never all.
- **Body:** 17pt (≈22pt line height). Tracking tightens as size grows; never letterspace lowercase body text. Small uppercase labels get +5–8% tracking (HIG Typography).
- **Grid:** 8pt grid; screen margins 16pt compact / 20pt regular; safe-area aware. Center optically, not mathematically (HIG Layout).
- **Hierarchy** comes from size, weight and opacity — not color, boxes or dividers.
- **Targets:** ≥44×44pt. **Color:** semantic label levels (label 100% / secondary 60% / tertiary 30% in dark), one accent, no decorative gradients, dark mode and Increase Contrast supported (HIG Color).
- **Motion:** 200–350ms, eased, purposeful, interruptible; animate only what changed; honor Reduce Motion (HIG Motion).

## 2. iOS Lock Screen widgets
- Families: `accessoryInline` (single line), `accessoryCircular` (≈72×72pt circle), `accessoryRectangular` (≈160×72pt, ≈2:1). Sizes are system-set; design for flexible frames (HIG Widgets / WidgetKit).
- Accessory widgets have **no background**: the system renders them vibrant/monochrome and tints them against the wallpaper. Design in luminance only — white at 100/60/30%.
- Anatomy: large numeral dominates (40–52pt), 11pt uppercase caption with +8% tracking, optional glyph. ~6–8pt inset inside the frame; 2pt optical clearance around glyph edges.
- Home-screen widgets: 16pt default content margins (opt out with `.contentMarginsDisabled()`), continuous system corner radius. Small/medium/large are fixed system sizes (≈170 / 360×170 / 360×380pt), not free-resizable.
- iOS 18+ tinted/dark widget modes flatten color, so information must survive monochrome — encode meaning in size and weight (HIG Widgets).

## 3. What makes Apple feel expensive
Few type sizes; one accent; generous negative space (30–40% of the screen empty) and a single focal point; monochrome surfaces; **tabular numerals** so values never jitter; hairline rules (0.5–1pt at 8–12% opacity) instead of cards; no shadows or gradients; optical alignment (cap-height centering, labels aligned to the numeral's edge rather than its bearing); restrained copy. Calm is a byproduct of subtraction.

## 4. Android app widgets (targetSdk 36, API 36)
**RemoteViews limits.** Only FrameLayout, LinearLayout, RelativeLayout, GridLayout, GridView, ListView, StackView, AdapterViewFlipper, ViewFlipper, AnalogClock, Button, Chronometer, ImageButton, ImageView, ProgressBar, TextView, ViewStub — plus collections via `RemoteCollectionItems` (API 31). No ConstraintLayout, Compose or custom views. Animation is limited to flipper auto-advance; cross-fades require successive `updateAppWidget` calls (avoid).

**Updates.** `updatePeriodMillis` minimum is 30 minutes, best-effort and skipped in Doze. Batch with `updateAppWidget(int[], RemoteViews)` / `partiallyUpdateAppWidget`; keep hierarchies shallow (Binder size limits). No async work in `onUpdate` — enqueue WorkManager and push.

**Sizing.** Legacy documented formula: `minWidth = 70n − 30dp`, `minHeight = 70m − 30dp` for n×m cells. Current docs note cell size varies by device; Pixel 4 portrait estimate is `73n − 16` × `118m − 16` dp. Prefer `targetCellWidth/targetCellHeight`, `minResize*/maxResize*` (API 31) and `RemoteViews(Map<SizeF, RemoteViews>)` + `onAppWidgetOptionsChanged` for responsive layouts (App widgets: layouts).

**Provider attributes:** minWidth/minHeight, min/maxResize, targetCell*, `updatePeriodMillis`, `initialLayout`, `previewLayout` (API 31; newer releases generate picker previews from it) with `previewImage` fallback, `description`, `resizeMode`, `widgetCategory`, `widgetFeatures="reconfigurable|configuration_optional"`, `configure`.

**Android 12+.** The system clips widgets to rounded corners: use `@android:dimen/system_app_widget_background_radius` (≈28dp) and `system_app_widget_inner_radius` for children; default inset is `@android:dimen/widget_default_padding`. Pinning via `requestPinAppWidget` + `isRequestPinAppWidgetSupported` (API 26).

**Per-widget state.** Key DataStore by `appWidgetId`; delete in `onDeleted`, remap in `onRestored`, re-read in `onUpdate`.

**Scheduling.** Android 14+ denies `SCHEDULE_EXACT_ALARM` by default on fresh installs targeting 33+; check `canScheduleExactAlarms()`. `USE_EXACT_ALARM` is restricted to alarm/calendar core function (Play policy). A countdown needs none of it: re-render at local midnight with an inexact `setWindow`, add a 24h WorkManager backstop, and register manifest receivers for `ACTION_DATE_CHANGED`, `ACTION_TIMEZONE_CHANGED`, `ACTION_TIME_CHANGED`, `ACTION_BOOT_COMPLETED`, `ACTION_MY_PACKAGE_REPLACED`. Derive remaining days from the stored target date at render time, so a missed update self-heals.

**Transparency.** Transparent root background, no elevation. Legibility must survive any wallpaper: 8% black text shadow, or an optional 12–25% scrim plate. Launchers may add their own padding/clipping — never assume edge-to-edge.

## 5. Design direction
1. One number, one label. Nothing else on the default face.
2. Countdown numeral: 96sp in app, 56–64sp in widget; Light/Regular, tabular figures, −2% tracking.
3. Labels: 11sp uppercase, +8% tracking, 55% opacity. Body 17sp, −1% tracking, 1.3 line height.
4. Maximum three type sizes and two weights (Regular, Medium) per screen.
5. 8dp grid; 24dp app margins; 16dp widget content inset; center by cap height.
6. One accent, only for "today" / final 24h. Everything else is label / secondary / tertiary at 100 / 60 / 38%.
7. Hairlines: 1dp at 8% opacity. No cards, boxes, shadows or gradients.
8. Widgets: transparent background, white type, 8% black shadow; scrim at 0/12/25% for bright wallpapers.
9. Motion: one 280ms ease-out fade; no loops or bounce; respect Reduce Motion.
10. Palette: #0B0B0C background, #F5F5F4 text, single warm accent #E8B04B; light mode inverts, never pure white.
11. Radii: 28dp outer / 16dp inner on Android (system dimens); 24pt continuous corners on iOS.
12. Copy: sentence case, "142 days", no punctuation, no exclamation.

Sources: Apple HIG — Typography, Layout, Color, Motion, Widgets; developer.android.com — App widgets overview, Widget layouts and sizing, App widget provider, Alarms & reminders.
