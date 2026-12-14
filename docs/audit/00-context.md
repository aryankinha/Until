# Until — design audit context

Filled from the repository, not from assumptions.

| Field | Value |
|---|---|
| Platform | Android |
| Min SDK | 26 (Android 8.0) |
| Target / compile SDK | 36 (Android 16) |
| Language / UI | Kotlin, Jetpack Compose |
| Widgets | XML RemoteViews (not Glance) |
| Project | `/Users/aryankinha/Downloads/Until` |
| Version | 1.2.1 (versionCode 4) |
| App id | `com.untilstudio.until` |
| Permissions | `RECEIVE_BOOT_COMPLETED` only; no `INTERNET` |
| Design reference | Apple HIG, WidgetKit, iOS 17/18/26 |
| Existing screenshots | `artifacts/` (store, phone, v12 widget states) |
| Design docs | `docs/01-design-research.md` … `docs/07-secondary-metrics-design.md` |
| Test device | Pixel 8 API 36 emulator, 1080×2400, 420 dpi |
| Physical phone | OnePlus CPH2585, Android 16, 1080×2376, 480 dpi (do not modify during audit) |

## Existing product shape

- App: home list, countdown detail, create/edit screen, date/time pickers, widget configuration.
- Widget: 2×1, 2×2, 4×2, 4×4 responsive RemoteViews; title, primary unit, prefix, details, background, alignment, text size; optional secondary metrics.
- Visual language: warm paper `#F7F6F2`, ink `#171714`, clay `#8C4B34`, Inter, hairline rules, no cards/shadows, one accent.
- Motion: screen push, press state, one entrance; no looping motion.

## Mission constraints

- Apple-grade polish without breaking Android correctness, performance, or accessibility.
- Incremental, reversible changes; no rewrite of working logic.
- No new libraries unless justified with size/alternative.
- Evidence + exact numbers; no placeholders in final output.
- Small, logical commits; build and verify after each major step.

## Phase 1 outputs

- `docs/audit/01-codebase.md`
- `docs/audit/02-apple.md`
- `docs/audit/03-android.md`
- `docs/audit/04-competitive.md`

Phase 2 will merge these into `docs/ux-audit.md` and `docs/research-brief.md`, resolving conflicts explicitly.
