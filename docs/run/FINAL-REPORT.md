# Until — autonomous research, feature, and Play-readiness pass

December 2026. Current build: 1.3.1 (versionCode 6), package `com.untilstudio.until` (Until Studio). Branch `main`; pushed to GitHub. Not uploaded to Google Play or released.

## 1. Mission

Take Until — a quiet, local-first countdown for Android — through research, reusable skill encoding, evidence-based feature selection, implementation, independent critic gates, and shippable 1.3.0 / 1.3.1 builds without breaking its identity.

Hard constraints held throughout: no network, accounts, analytics, ads, backend, or new permissions; `targetSdk 36`; 16 KB page-size alignment; no foreground service, exact alarms, or per-second RemoteViews updates; existing countdowns and per-widget settings survive.

## 2. Research

Six reports under `docs/research/` (competitors, Apple design, Android platform, UX behaviour, quality readiness, gap/debt), synthesized in `00-synthesis.md`. The evidence base included Play review themes, Apple HIG/WidgetKit rules, Android widget APIs and launcher behaviour, and a code-level debt audit.

The central finding: countdown apps optimise the approach and go silent on the day itself and after it. Reviews ask for a widget that can say “Today”; post-trip and annual-rollover complaints confirm the gap. The second finding: the widget is the product, but placement is a manual tax — an inaccurate pin preview, no placed confirmation, and silent widget blanking on delete. Third: an eleven-row config form buries the first useful widget; three starting points get to a placed card faster.

The synthesis resolved Apple-vs-Android conflicts (fixed dp widget type floor, four Android size buckets, fixed paper/ink instead of Material You, 72%/80% Frost) and scored candidates by value and evidence over effort and identity risk.

## 3. Skills

Seven reusable skills were written and discovered in a fresh OpenCode session:

| Skill | Purpose |
|---|---|
| `until-design-system` | Tokens, hierarchy, and a pass/fail UI checklist for Until |
| `apple-widget-rulebook` | Apple HIG/WidgetKit rules with Android portability notes |
| `android-widget-engineering` | RemoteViews, sizing, scheduler, launcher matrix, battery |
| `countdown-semantics` | Date/time rules and required unit tests |
| `until-feature-spec` | Evidence-first spec template |
| `until-qa-verification` | Build, test, screenshot, font-scale, TalkBack loop |
| `play-release-readiness` | Version, AAB, Data safety, screenshots, notes |

The current long-running session could not hot-load the new agents/skills, so it read each `SKILL.md` directly and used the built-in `general` subagent for the researcher/critic roles. Fresh-session discovery was verified with `opencode debug agents` and a skill load.

## 4. Features selected

| Feature | Evidence | Why it shipped |
|---|---|---|
| Today / N days since / PAST | `04-ux-behavior`, `01-competitors`, GAP-2 | The day of and after are the category's biggest unclaimed surface |
| Delete dialog names bound widgets | `06-gap-debt` P1.1, `ux-flows` | Deleting an event silently blanked placed widgets |
| Widget presets: Number / Label / Date | `01`, `04`, ST-2 | Starting points beat an eleven-row form |
| True-size pin preview + placed confirmation | `03`, `06`, GAP-1 | Placement is the last mile; the old preview was 250×110 |
| 2×1 count-only + 2×2 date/time | `03`, `06`, P1.2/P1.5 | Small widgets were unreadable or ellipsized |

Deferred with reasons: date kinds (Since/Every year), export/import, quick-add, multi-day events, unit rollover, grouping, milestones, share-as-image, tall bucket, `SizeF` map, `setWidgetPreview`. Rejected outright: accounts, sync, notifications/alarms, ads, paywall, AI, lock-screen widgets.

Full specs: `docs/features/`; scoring: `docs/features/00-selection.md`.

## 5. What changed

- **Post-date states.** Home and detail use `Today` as the single hero when the displayed amount is zero; after the date, `N days since`; a quiet `PAST` section separates history. Timed Hours/Minutes keep counting to the event time; affixes are hidden with Today. No schema change, no auto-delete. The widget speaks the same states and keeps its one-sentence content description.
- **Presets.** `START WITH` Number / Label / Date sits above the existing form. Presets are a pure composition mapping: they preserve event, unit, background, alignment, scale, colour, and placement, and clear only the fields they do not include. Unit tests cover the mapping.
- **Pin flow.** The pin sheet previews the current-size card, not a fixed 250×110 bitmap. The success callback shows “Widget added” only after the launcher places it. Binding uses the callback's exact `EXTRA_APPWIDGET_ID` when the launcher supplies it. Pixel launchers omit that extra, so the confirmed callback then binds the newest unconfigured widget exactly once; a cancelled sheet never binds. Both paths were exercised live: Pin from Today bound Today Event; Pin from End Game bound End Game.
- **Delete warning.** The confirmation names how many placed widgets will ask for another countdown.
- **2×1 and 2×2.** The short strip hides title/date and fills with the count; the 2×2 date + time wraps to two 11 dp lines instead of ellipsizing.
- **Correctness and accessibility prerequisites.** Extras cap included in `stateDescription`; 48 dp swatches and preset targets; corrupt rows skip individually; missing widget background defaults to Frost; seconds rebase resolves an auto-bound widget; XML type floors raised to 11 dp; 2.0× detail hero steps; RTL chevrons and Start/End alignment labels; real-launcher geometry extracted into a unit-tested `WidgetGeometry`.

## 6. Critic gates

- **Gate A (plan): 8.0/10 PASS**, round 1. Evidence: `docs/critic/gate-a-round-1.md`. Non-blocking notes were reconciled before building (feature-5 scope narrowed, transparent warning, corrupt-row/Frost/seconds fixes, Today timed edge, spec corrections).
- **Gate B round 1 (build): 9.0/10 PASS** on `eaa1826`; independent model `opencode-go/glm-5.3`, read-only. Evidence: `docs/critic/gate-b-round-1.md`. The critic reproduced the full build twice, 13 tests (the pre-delta count), lint, manifest/permissions, 16 KB alignment, storage compatibility, live widget lab, real widget id 9, and every claimed screenshot.
- Non-blocking Gate B items were closed in `948a2f0`: mirrored chevrons and Start/End labels, geometry boundary tests, and doc fixes.
- **Gate B delta re-check: 5/10 FAIL** on `948a2f0`. The exact-ID-only pin binding assumed `EXTRA_APPWIDGET_ID`, which Pixel launcher omits; pinning End Game placed Today Event. Fixed in `db0d7ac` by treating the success callback as confirmation and binding the newest unconfigured widget once, with the exact-ID path retained. Evidence: `docs/critic/gate-b-round-1-delta.md`; live re-test bound End Game and cleared pending.
- **Gate B round 2: 9.5/10 PASS** on `db0d7ac`. Evidence: `docs/critic/gate-b-round-2.md`. The critic re-ran the full gate, independently pinned End Game (widget 15, prefs `15 → future`, pending cleared), and proved a cancelled sheet binds nothing even with three unconfigured bait widgets. Docked 0.5 only because the pin state machine is live-verified but not unit-tested.

## 7. Verification

- `assembleDebug`, `testDebugUnitTest`, `lintDebug`, `bundleRelease`, `assembleRelease`: **BUILD SUCCESSFUL**.
- Unit tests: **14/14** — date semantics (10), preset mapping (2), geometry real sizes and boundaries (2).
- Release: `Until-1.3.0.aab` / `Until-1.3.0.apk`, versionCode 5, versionName 1.3.0, targetSdk 36, signed with the Play upload key, 16 KB `zipalign` verified.
- Emulator matrix (Pixel 8, API 36): light/dark, 1.0×/2.0× font scale, 320 dp width, Today and past states, presets, pin preview + Toast, delete warning, 2×1/2×2/4×2/4×4 widget lab at 130×102 / 130×220 / 360×220 / 360×455. The pin success callback was re-tested live after the binding change; the placed widget bound the event chosen in the sheet (Today Event, then End Game).
- Before/after evidence: `artifacts/baseline/` and `artifacts/after/`; critic captures under `artifacts/critic/`.
- Privacy: only `RECEIVE_BOOT_COMPLETED`; no `INTERNET`; no data collection. Widget store schema is compatible with 1.2.1, and settings survived reinstall in the critic's live test.

## 8. Deliverables

| Area | Location |
|---|---|
| Research + synthesis | `docs/research/` |
| Skills | `.opencode/skills/` |
| Feature specs + selection | `docs/features/` |
| Critic scorecards | `docs/critic/` |
| System report | `docs/UNTIL-SYSTEM-REPORT.md` |
| Design system | `docs/design-system.md` |
| Changelog / next steps | `docs/changelog-and-next-steps.md` |
| Run state / decisions / drift | `docs/run/` |
| Baseline / after screenshots | `artifacts/baseline/`, `artifacts/after/` |
| Release artifacts | `Until-1.3.1.aab`, `Until-1.3.1.apk` |
| Play pack | `play/` (listing, policy compliance, checklist, signing, 1.3.1 screenshots) |
| Brand decision | `docs/BRAND-NAME-OPTIONS.md` |

## 9. 1.3.1 Play-readiness pass

The 1.3.1 build closes the Play policy and asset gaps found while preparing the submission:

- **In-app privacy:** Home → Privacy is reachable from populated and empty Home states. It contains the policy summary, heading semantics, canonical `ACTION_SENDTO` email link, online policy link, backup/device-transfer disclosure, and last-updated date. No network, account, permission, or SDK was added.
- **Live policy:** `docs/privacy.html` was pushed; the live GitHub Pages URL was re-fetched and shows 14 December 2026, `aryankinha2@gmail.com`, and the same backup/transfer wording as the app.
- **Store assets:** six Play screenshots are 1080×2400 24-bit RGB PNGs with no alpha, showing home, detail, widget settings, dark home, privacy, and contact; the icon and feature graphic meet their specs. Listing copy, release notes, alt text, data safety, content rating, checklist, and compliance sheet are current.
- **Version:** 1.3.1 (6), `Until-1.3.1.aab` / `.apk`, upload-key signed, 16 KB aligned, no `INTERNET`.
- **Critic loop:** three independent reviewers initially scored 9/10 PASS, 8.5 FAIL, 8.5 FAIL; after fixing the live deploy, account-state drift, screenshot/copy details, and re-checking, all three returned **9.5/10 PASS**. A separate final verifier then scored the final commit **9.6/10 PASS**. Scorecards: `docs/critic/play-readiness-round-1.md`, `play-readiness-round-2.md`, `play-readiness-final-verifier.md`.
- **Brand decision implemented:** applicationId/namespace is now **`com.untilstudio.until`** (Until Studio), with the app display name still **Until**, support email `aryankinha2@gmail.com`, and public developer name `aryankinha` unchanged. The upload-key subject still reads `O=Aryan Kinha`; regenerating it under Until Studio is optional before the first upload. A separate package-rebrand verifier scored **9.5/10 PASS**; see `docs/critic/package-rebrand-verification.md`.

## 10. Residual risks and next steps

- **Not published.** Account, identity/device verification, 12-tester × 14-day closed test, production access, and console upload remain owner-side. The GitHub release still holds 1.2.1 assets.
- **Phone install.** The OnePlus still has debug-signed 1.2; a Play install will not update over it. Uninstall first, with possible local-data loss.
- **RTL/localization.** Chevrons, push animation, and alignment labels are direction-aware, but ~50 strings remain hardcoded English and date formatting is not localized.
- **Accessibility exceptions.** Calendar rows remain 44 dp on narrow screens; the config top bar can crowd at 2.0× on 320 dp.
- **Widget sizes.** Tall resizes (2×4) still use the square composition; no `SizeF` map or generated preview yet.
- **Pin state machine.** The confirmed-flag/TTL/fresh-id path is live-verified twice but has no unit test; add one to protect it from refactors.
- **Launcher ghost IDs.** The Pixel launcher sometimes allocates two IDs per pin; the newest binds correctly, while the extra can render the auto-bound first event until configured. Launcher-driven and cosmetic.
- **Verification depth.** No Compose UI/instrumentation tests, screenshot regression suite, baseline profile, R8, or CI workflow yet.

Next: decide the public brand/package/key before the first upload, then create the app, complete App content and listing, run the 12-tester × 14-day closed test, apply for production access, and roll out. Product roadmap: date kinds/export-import, strings/RTL/localized dates, taller widget bucket/generated previews, Compose UI tests and CI.
