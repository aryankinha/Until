---
name: apple-widget-rulebook
description: Use when translating Apple HIG/WidgetKit decisions to Until's Android widget or app chrome. Gives exact Apple numbers and a portability verdict per rule.
---

# Apple widget rulebook

Sources: `docs/research/02-apple-design.md`, `docs/audit/02-apple.md`. Apple pages are the source; this is a distilled port, not a copy.

## Numbers

- Widget margins: 16 pt standard; 11 pt tight only for groupings.
- Widget text floor: 11 pt.
- Contrast: 4.5:1 minimum; 7:1 for small custom text.
- Touch target: 44×44 pt.
- iPhone 393×852: small 158×158, medium 338×158, large 338×354.
- Type (Large): 34/28/22/20/17/13/11 pt; Body 17/22.
- Tracking: −26/1000 em at 17 pt, +14 at 30 pt, +41 at 6 pt. One value does not fit a ramp.
- Refresh: 40–70 per 24 h (~15–60 min); faster is Live Activity.
- Widget transition cap: 2 s.
- Appearances: full colour, accented, vibrant; every widget must survive a single tint.
- No Liquid Glass/blur in the content layer.

## Portability to Android RemoteViews

| Apple rule | Android translation | Verdict |
|---|---|---|
| 16 pt margins | 12 dp tight on 2×2, 20/12 on 4×2, 24/20 on 4×4 | Hybrid |
| 11 pt floor | 11 dp floor; S/M/L + responsive type | Hybrid |
| Container-relative corners | `system_app_widget_background_radius` 31+; 16 dp fallback | Portable |
| Material/vibrancy | No wallpaper sampling; near-opaque Frost or Paper | Do not copy |
| Full-colour-only | Tinted/accented collapse; test monochrome | Portable concept |
| One size beats four | Four Android buckets; 2×2 reference, others add capacity | Hybrid |
| 44 pt targets | 48 dp Android target | Portable, stricter |
| 40–70 refreshes | Midnight alarm + `Chronometer` + broadcasts | Portable concept |
| In-app widget lookalike | Config preview is the editing surface; no home-screen replica | Do not copy |

## Rules for Until

1. The 2×2 is the reference composition; 4×2/4×4 add secondary capacity, not scaled-up content.
2. No faint or accent on Frost; use muted/ink.
3. Widget text must be ≥11 dp; compact 2×1 is count-only or grows.
4. Keep the chrome/content split: no glass on content.
5. Design the zero/past state; the date is the emotional peak.
6. Haptics are in-app only.

## Do NOT copy

- `.ultraThinMaterial`/blur on widgets.
- Small/medium/large families as fixed sizes.
- Continuous 16 dp radius independent of host.
- Accessory/lock-screen widgets on phones.
- A widget replica inside the app.
