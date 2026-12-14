# Until — 1.3.1 Play-readiness pass

December 2026. Version 1.3.1 (6). This section supersedes the 1.3.0 section below for the current build.

## What shipped

- **In-app privacy policy:** Home → Privacy now opens a local policy screen with the data practices, backup/device-transfer detail, heading semantics, a direct contact email via canonical `ACTION_SENDTO`, and a link to the full online policy. It is reachable from both populated and empty Home states. No network, account, permission, or SDK was added.
- **Policy page:** `docs/privacy.html` adds `aryankinha2@gmail.com` and updates the date to 14 December 2026.
- **Play screenshots:** six 1080×2400 24-bit RGB PNGs (no alpha) in `play/screenshots/`: home, detail, widget settings, dark home, privacy, privacy contact. All six are current 1.3.1 captures.
- **Version and docs:** 1.3.1 (6), `Until-1.3.1.aab` / `.apk`, updated listing, release notes 6, checklist, data safety, content rating, signing, system report, and feature spec.
- **Package identity:** `applicationId`/`namespace` changed from `com.aryankinha.until` to **`com.untilstudio.until`** (Until Studio); app display name, support email, and developer name remain unchanged. Existing sideload data is not migrated because the package is new.
- **Critic loop:** independent Play-compliance, UI/accessibility, and QA/release reviewers; their findings and fixes are recorded in `docs/critic/` and `docs/run/`.

## Verification

`./gradlew assembleDebug testDebugUnitTest lintDebug bundleRelease` pass with 14/14 tests and lint 0 errors. Emulator Pixel 8 API 36: Home → Privacy in light/dark, 1.0×/2.0×, 320 dp, empty and populated states, contact links, back navigation. Screenshots verified RGB 1080×2400.

---

# Until — 1.3.0 research + feature pass

December 2026. Version 1.3.0 (5). This section supersedes the 1.2.1 section below for the current build.

## What shipped

- **Post-date states** — home/detail/widget `Today`, then `N days since`, and a `PAST` section. No schema change, no auto-delete. Timed Hours/Minutes keep counting to the event time; affixes are hidden with Today. Evidence: `docs/research/04-ux-behavior.md`, `01-competitors.md`, competitive GAP-2.
- **Widget presets** — `START WITH` Number / Label / Date above the existing form; pure settings mapping, preview updates live. Evidence: `01/04`, competitive ST-2.
- **Pin flow** — current-size preview (not 250×110) and a placed confirmation Toast from a non-exported receiver; the countdown binds the exact widget ID when the launcher supplies it; Pixel launchers omit the extra, so the confirmed callback binds the newest unconfigured widget once. A cancelled sheet never binds. Evidence: `03`/`06`, competitive GAP-1.
- **Delete binding warning** — the confirmation names how many placed widgets will ask for another countdown. Evidence: `06` P1.1, `ux-flows`.
- **2×1 count-only + 2×2 date/time** — the short strip hides title/date; 2×2 date/time wraps to two 11 dp lines. Evidence: `03`, `06`.
- **Quality prerequisites** — extras cap in `stateDescription`, 48 dp swatches, corrupt-row tolerance, Frost default for old widgets, seconds rebase fallback, XML 11 dp floor, 2.0× detail hero steps, RTL chevron/push, Start/End alignment labels, and confirmed-pin binding.
- **Version/artifacts** — 1.3.0 (5), `Until-1.3.0.aab`/`.apk`, 16 KB aligned; Play listing/release notes updated; screenshots need refresh.

## Verification

`./gradlew assembleDebug testDebugUnitTest lintDebug bundleRelease` pass. Emulator Pixel 8 API 36: 1.0/2.0 font scale, light/dark, 320 dp, Today/past, presets, pin preview/toast, delete warning, widget lab at 130×102/130×220/360×220/360×455. Gate A **8.0/10 PASS**; Gate B in `docs/critic/`.

## Next

1. Refresh Play screenshots and upload 1.3.0 after the 12×14 test.
2. Date kinds (Since / Every year) and a real archive flag.
3. Export/import (SAF JSON).
4. Localization/RTL pass and 48 dp calendar at ≥360.
5. Tall bucket/SizeF map/generated preview after launcher evidence.
6. Compose UI tests + CI; baseline profile/R8.

---

# Until — design pass changelog

Version 1.2.1 (4), December 2026. Evidence and sources are in `docs/ux-audit.md`, `docs/research-brief.md`, `docs/design-system.md`, `docs/ux-flows.md`, and `docs/audit/`.

## What changed

### Widgets

- **Empty widgets are recoverable.** A widget whose event was deleted now reads `UNTIL / — / TAP TO CHOOSE`; tapping opens `WidgetConfigActivity` with that widget id. No auto-retarget; the stale-id safety rule is intact. `WidgetRenderer.kt`.
- **Widgets use their real box.** The renderer reads `MAX_WIDTH/HEIGHT` with a min fallback, classifies 4×2 by aspect ratio (a 361×217 card is wide, not large), and scales the numeral 1.45/1.25/1.25. A 4×2 now renders ~72 dp instead of 50. `WidgetRenderer.kt`, `WidgetConfigActivity.kt`, `CountdownWidgetProvider.kt`.
- **Type floor and legibility.** 2×1 label 11/18; 2×2 suffix 11; date/extras 11–13; label 11–16; suffix 11–20. No 6/7/8 sp text remains in the renderer.
- **Contrast.** Light Frost 58%→72%; night Frost 30%→72%; faint 60%→65%; no faint and no tinted accent on Frost; secondary text falls back to muted. `widget_bg_frost.xml`, `values*/colors.xml`, `WidgetRenderer.kt`.
- **System corners.** `drawable-v31`/`drawable-night-v31` use `system_app_widget_background_radius`; 16 dp remains the pre-12 fallback.
- **Picker metadata.** `minResizeHeight=50dp`, `previewImage` 640×320, `configuration_optional`; static preview is now Frost.
- **TalkBack.** Child widget nodes are `importantForAccessibility="no"`; the root summary is the single announcement. The ticking Chronometer is not exposed.

### App

- **48 dp targets.** `TextAction` and `UnderlineOptions` get a 48 dp minimum hit width; the underline stays glyph-width. `Components.kt`.
- **Font scale 2.0.** Home rows use `heightIn(min=84.dp)` + 12 dp vertical padding; the date meta wraps instead of overlapping the next row. Verified at 2.0.
- **Haptics.** Primary buttons use `VIRTUAL_KEY`; modal Save uses `CONFIRM`; no VIBRATE permission. `Haptics.kt`, `Components.kt`.
- **Reduced motion.** `Appear` zeroes duration and delay when animators are disabled.
- **Past rows.** Home reads `134 d ago`, not `134 d`.
- **Tracking.** Detail eyebrow uses the shared `eyebrow` token (the `0.14.sp` bug is gone).
- **Rotation-safe widget config.** `WidgetSettings` is saved with `listSaver`; menu state is saveable.
- **Extras semantics.** Each letter exposes checked/unchecked state and the 1/3 cap remains visible.
- **Weeks/months.** A future date never reads 0; 6 days is `1 w`, 30 days is `1 mo`, today is 0. Past dates keep their signed value.
- **2×2 details.** Date + time can wrap to two lines instead of always ellipsizing.
- **Tokens.** Tertiary `#66625A` / `#95918A`; eyebrow 11/15.

## Before / after highlights

| Surface | Before | After |
|---|---|---|
| 4×2 widget on a real launcher | 50 dp numeral in a 361 dp card (~23% width) | ~72 dp numeral, content fills the card |
| Empty widget | `UNTIL —`, tap opens the app with no fix | `TAP TO CHOOSE`, tap opens the widget's config |
| Night Frost | 30% black; light wallpaper gives ~1.9:1 | 72% black; secondary muted, no accent |
| 2×2 details | `DATE + TIME` always ellipsized | wraps to two 11 dp lines |
| Home at 2.0 | 102 dp content in an 84 dp row, overlap | row grows; no overlap |
| Save / On / Off / S M L | 21–40 dp wide targets | 48 dp minimum |
| Past row | `134 d` | `134 d ago` |
| Config rotation | edits discarded | edits restored |

## Verification

- `./gradlew assembleDebug` pass.
- `./gradlew testDebugUnitTest` pass.
- `./gradlew lintDebug` pass.
- Emulator, 1080×2400, 420 dpi: 1.0 and 2.0 font scale; light/dark; 4×2 launcher widget; config with 3 extras; empty widget rebind.
- Screenshots: `artifacts/audit/after-home-2x-fixed.png`, `after-config-1x-v2.png`, `after-config-extras-1x.png`, `after-widget-4x2.png`, `after-empty-widget.png`; before: `artifacts/audit/26-home-font200.png`, `09-launcher-widget-dark.png`, `23-widget-empty-dark.png`.

## Deferred

- Post-date states (`Today`, `1 day since`, archive) — the largest product opportunity; needs a model decision.
- Pin-and-confirm sheet with true-size preview; delete dialog naming bound widgets; per-instance “this widget / this event” sheet.
- Presets above the config form; one-level undo; support tip jar.
- Exact 40/48/56 widget type steps and `WidgetType.numeralSp` clamp; `RemoteViews(Map<SizeF,…>)` bucket mapping.
- `maxResize*`; 2×1 count-only or removal; full string extraction; RTL mirroring; calendar 48 dp exception.

## Top 10 next improvements

1. Design the post-date states: `Today` (accent, no number), `1 day since` (count-up), quiet archive.
2. Add pin-and-confirm: one true-size preview, `requestPinAppWidget`, “Placed” confirmation, rebind fallback.
3. Put three presets (number only / number + label / number + date) above the config form; keep “More options”.
4. Finish the responsive numeral clamp and a 2×1 count-only variant at 11 dp floor.
5. Delete dialog: name the bound widget and offer “Choose event” to rebind.
6. String resources + plurals + localized date skeletons; RTL mirroring.
7. Calendar 48 dp target at ≥360 dp; keep 44 only at 320 dp with a documented exception.
8. `RemoteViews(Map<SizeF,…>)` and complete resize metadata; test Widgetsmith-style launcher variance.
9. One-level undo and reset-to-preset in the editor.
10. Baseline profile + first-frame trace; verify widget update cost on a low-end device.
