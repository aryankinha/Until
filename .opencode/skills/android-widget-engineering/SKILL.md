---
name: android-widget-engineering
description: Use before changing Until's widget renderer, layouts, appwidget metadata, scheduler, or launcher behavior. Covers RemoteViews limits, sizing, battery, and the launcher test matrix.
---

# Android widget engineering

Sources: `docs/research/03-android-platform.md`, `docs/audit/03-android.md`, current `widget/` code.

## Non-negotiables

- RemoteViews only; no Compose/Glance rewrite (Glance loses Inter; RemoteViews keeps custom fonts).
- No animation, blur, wallpaper sampling, or custom views.
- No `updatePeriodMillis`; use `setAndAllowWhileIdle` for the midnight/minute/5-min cadence.
- No exact alarms, foreground services, per-second updates. `Chronometer` is the live-seconds mechanism.
- 16 KB page-size alignment; no new permissions.
- Widgets cannot haptic; confirm in-app.

## Sizing model

`kindFor(width, height)`:

- `height < 90` → compact (`widget_compact`)
- `width < 200` → square (`widget_square`)
- `height < width * 0.85` → wide (`widget_wide`)
- else large (`widget_large`)

Read `MAX_WIDTH/HEIGHT` with min fallback; a 4×2 on a 5×4 launcher is ~361×217 and must render wide. Do not use iOS families. Responsive type: square ×1.18, wide ×1.45, large ×1.25; S/M/L 0.9/1.0/1.10; clamp by digit count. 11 dp floor.

## Layout rules

- 2×1: 12/5 padding; no extras; title/unit only if it fits.
- 2×2: 12 dp; one extra max; date/time may wrap to two lines; extras replace the details line.
- 4×2: 20/12; Right rail or Corner footer; Below not offered.
- 4×4: 24/20; Right rail or Below; Corner degrades to Right.
- Use `system_app_widget_background_radius` via `drawable-v31`; 16 dp fallback. Content must stay inside the host crop.
- Root content description is the single TalkBack announcement; child TextViews/Chronometers `importantForAccessibility="no"`.

## Metadata

`countdown_widget_info.xml`: targetCell 4×2; `minWidth 250`, `minHeight 110`, `minResizeWidth 110`, `minResizeHeight 50`; `resizeMode horizontal|vertical`; `configure`, `reconfigurable|configuration_optional`; `previewLayout` + `previewImage`; `updatePeriodMillis=0`; `widgetCategory=home_screen`.

## Battery / scheduling

- Minute cadence if any widget shows Minutes; 5-min if any Hours; else midnight+15 s; seconds rebase at event time.
- Broadcasts: `DATE_CHANGED`, `TIME_SET`, `TIMEZONE_CHANGED`, `MY_PACKAGE_REPLACED`, boot.
- Doze throttles allow-while-idle to ~1/9 min; values recompute, so late is self-healing.
- Pending pin TTL 120 s; never retarget a deleted event.

## Launcher test matrix

| Launcher / device | Test |
|---|---|
| Pixel 8 API 36, 5×4 | 2×1, 2×2, 4×2, 4×4; resize; pin; dark/light |
| Samsung One UI | 4×2/4×4 crop radius; resize handles; widget picker preview |
| OnePlus CPH2585 | 4×2 actual 361×217; pin sheet; dark wallpaper |
| Nothing OS | monochrome/tinted appearance; preview |
| Tablet/foldable | 4×4, tall bucket, font scale 1.3/2.0 |
| 320 dp | no clipping; date/time wrap; config scroll |

## Verify

`./gradlew assembleDebug testDebugUnitTest lintDebug`; install on emulator; add 4×2; toggle light/dark; font 1.0/2.0; delete bound event; tap empty widget; resize; check TalkBack.
