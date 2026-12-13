# 00 — Research synthesis

Inputs: `01-competitors.md`, `02-apple-design.md`, `03-android-platform.md`, `04-ux-behavior.md`, `05-quality-readiness.md`, `06-gap-debt.md`. Code verified at `d246aed` / 1.2.1 (4). Research first; this file resolves conflicts and selects features.

## 1. Top insights

1. **The day of and the day after are the product gap.** Countdown apps optimise the approach and go silent at the peak. Evidence: `04` (441+ reviews; “can't get the widget to say today”, post-trip low, annual rollover requests), `01` pending, competitive gap. This is the highest-value feature.
2. **The widget is the object, but the object has no last mile.** Placement is a manual tax; the pin preview is 250×110 while the card is ~361×217; there is no “placed” confirmation; deleting an event blanks widgets silently. Evidence: `03` (requestPinAppWidget), `06` (pin preview, delete dialog), `04` (widget-first use).
3. **Starting points beat an 11-row form.** Presets (Number / Label / Date) reuse the existing fields and preview; competitors sell the artifact, not the form. Evidence: `04` (first-run), `01` pending, prior competitive gap.
4. **Platform correctness is now the differentiator, not more features.** Generated previews (`setWidgetPreview`), `SizeF` maps, resize metadata, 2×1/tall buckets, font-scale consistency, RTL, strings. Evidence: `03`, `05`, `06`.
5. **Local-first needs a trust exit.** Export/import is repeatedly requested and data loss is described in grief terms (`04`). It is not in this run’s top 5, but it belongs in the roadmap; no permission is needed with SAF.
6. **Milestones are a unit/typography problem, not a badge problem.** 365 days is hard to read as a year; the 1-year chip is a real-world ritual. Do not add badges/streaks. Evidence: `04`.

## 2. Conflicts resolved

| Conflict | Decision | Why |
|---|---|---|
| Apple 16 pt widget margins vs current 12/20/24 | Keep 12 on 2×2, 20/12 on 4×2, 24/20 on 4×4 | 12 dp is safe inside the 28 dp host crop; 16 would shrink the 2×2 numeral below the content width |
| Apple 11 pt floor vs fixed dp widget layout | Keep the 11 dp floor; keep dp for fixed RemoteViews layout; S/M/L is the explicit accessibility control | A 2×1 cannot survive 200% at 22 sp; mixed sp/dp is the actual bug. Standardize widget text to dp and document the exception; do not fake `fontScale × 1.35` (Android 14 non-linear) |
| Apple one size vs Android four buckets | Four buckets; 2×2 reference; 4×2/4×4 add secondary capacity | Launchers expose ranges; 2×2 is the cleanest composition |
| Fixed paper/ink vs Material You | Fixed palette; M3 only for system chrome | Dynamic color breaks the one-accent system |
| Frost 72% vs pre-31 80% | Keep 72% on v31, 80% fallback; no faint/accent on Frost | Host crop/translucency; fallback needs more contrast |
| StandBy/Smart Stack/Lock Screen | Out of scope on phones | No third-party phone keyguard widget surface; tablet-only experiment |
| “Quote” countdowns / milestones | Defer badges; Today/since first | Evidence supports the date states, not gamification |
| 2×2 date+time | Fix the single-line/ellipsize false claim | Current XML still `maxLines=1`; the report/changelog claim is false (`06`) |

## 3. Candidate scorecard

`(value × evidence) / (effort × identity risk)`, 1–5. Constraints: no network/permission/account; no “not building” item.

| Candidate | Value | Evidence | Effort | Risk | Score | Decision |
|---|---:|---:|---:|---:|---:|---|
| Today / N days since / PAST section | 5 | 5 | 2 | 2 | 6.25 | **Selected** |
| Delete dialog names bound widgets | 4 | 5 | 1 | 1 | 20 | **Selected** |
| Widget presets (Number / Label / Date) | 4 | 4 | 2 | 1 | 8 | **Selected** |
| Pin true-size preview + placed confirmation | 4 | 5 | 3 | 1 | 6.67 | **Selected** |
| Widget platform polish: 2×1 count-only + 2×2 date/time | 3 | 4 | 2 | 1 | 6 | **Selected** |
| Date kinds: Since / Every year | 5 | 5 | 4 | 3 | 2.08 | Deferred (model + rollover; larger than this run) |
| Quiet archive with archived flag | 4 | 5 | 2 | 2 | 5 | Merged into Today/PAST without a new flag |
| Export/import (SAF JSON) | 4 | 5 | 3 | 2 | 3.33 | Deferred (trust win; next run) |
| Quick-add “in N days” | 3 | 3 | 2 | 1 | 4.5 | Deferred |
| Multi-day events | 3 | 4 | 4 | 3 | 1 | Deferred |
| Unit rollover / “1 year” | 3 | 3 | 2 | 2 | 2.25 | Deferred |
| Grouping (People/Trips) | 3 | 3 | 4 | 3 | 0.75 | Rejected: taxonomy burden |
| Milestones/badges | 2 | 3 | 2 | 2 | 1.5 | Rejected: engagement bait; the 1-year copy is a unit problem |
| Share-as-image | 2 | 2 | 4 | 3 | 0.33 | Rejected: new surface/export |
| Accounts/sync/notifications/alarms | — | — | — | — | — | Hard reject: “not building” |
| Strings/RTL/localization | 4 | 5 | 3 | 1 | 6.67 | Quality prerequisite, not a feature; fix the widget/strings in this pass as time allows |

## 4. Selected features (this run)

1. **Post-date states** — Today, N days since, PAST section. App home, detail, widget. No schema change.
2. **Delete names bound widgets** — count bound widgets in the confirmation; widgets remain recoverable via config.
3. **Widget presets** — Number / Label / Date above the existing form; pure settings mapping.
4. **Pin true-size preview + confirmation** — current-size RemoteViews preview; success callback + Toast; no custom sheet.
5. **Widget platform polish** — 2×1 count-only and the 2×2 date-time fix. Tall buckets, `SizeF` maps, and `setWidgetPreview` are deferred: API 35 validation and a real launcher matrix are needed; they are not safe to claim from this run.

## 5. Rejected / deferred with reasons

- **Date kinds Since/Every year:** the strongest long-term semantic feature, but requires a repeat model, rollover sequence, and a “next occurrence” definition. Not enough room to do it safely this run. Log in roadmap.
- **Quiet archive flag:** the PAST section gives the quiet archive without a migration; a persisted archive can wait.
- **Export/import:** high value, no permission, but a new file surface + format tests. Next run.
- **Quick-add, multi-day, grouping, milestones, share:** lower score or identity risk; keep out.
- **Tall bucket / `SizeF` map / `setWidgetPreview`:** deferred; needs API 35 validation and real launcher evidence.
- **Transparent widget contrast:** not solved by the renderer because “None” must remain transparent; add an explicit config warning (prerequisite), do not fake a scrim.
- **Resize placement normalization:** deferred; document the current remap (Right/Corner) rather than adding write-back now.
- **Details hint / months-extras ranking:** deferred; copy/product decisions, not blockers.
- **Corrupt-row tolerance / background default / seconds rebase:** fix as small correctness prerequisites; one bad row must not wipe the list, missing background must default Frost, and an auto-bound seconds widget must still rebase.
- **Owner decisions:** none required for the selected set. Today uses the word, not a numeral; recorded in `docs/run/decisions.md`.

## 6. Quality prerequisites (must fix during implementation)

From `05`/`06`, before or with the features:

- 2×2 date+time is still single-line/ellipsized; fix and correct the false docs.
- Extras toggle state/cap: use `toggleable`/`stateDescription` including “n of max”.
- Swatches 44→48 dp; calendar 44→48 at ≥360 dp, documented 320 exception.
- Widget font units: standardize on dp (hero + extras + clock + empty) or sp with a safe clamp; no mixed 200% overflow.
- RTL: back chevron/push/labels; strings extraction and localized date skeletons are a larger quality project; fix the chevron and Start/End labels if time.
- Transparent background: keep the existing “Contrast depends on your wallpaper.” warning; do not add a scrim that changes “None”.
- Correctness prerequisites: per-row JSON tolerance, Frost default when the key is absent, seconds rebase for auto-bound widgets.
- Pin/delete empty events: config preselects the first event silently; the empty state should open with a clear choice (not silent binding).
- Docs: correct system report §3.3 (UntilApplication), §5.3 (64 sp), 2×2 claim, and “48 dp” overstatement.

## 7. Competitor validation

`01-competitors.md` confirms the selection: its top needs are a widget that is always true, free core, Today/past/archive, one-flow first widget, and accessibility. It also documents the category’s paywall/ads backlash and the manual-placement tax. The selected features map to needs #3 (post-date), #4 (presets → pin), and the binding integrity gap; the 2×1 fix supports #5. Export/import is a trust need but remains deferred.
