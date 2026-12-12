# Until — UX flow maps and flow fixes

Current state v1.2.1. Journeys walked from source (`HomeScreen.kt`, `DetailScreen.kt`, `EditScreen.kt`, `WidgetConfigActivity.kt`, `MainActivity.kt`, `UntilApp.kt`, `WidgetRenderer.kt`) and the 23 captures in `artifacts/audit/`. Tap counts are the minimum for the happy path. No app code changed.

---

## 1. Current journeys

**First launch / empty.** Launch → Home empty (`HomeScreen.kt:53,163`). 0 taps. Feedback: "Nothing on the horizon." + body + one 52 dp CTA. Stuck: the body promises "It will live quietly on your home screen", but the widget action exists only in the non-empty branch (`HomeScreen.kt:120-129`), so a widget cannot be placed before an event exists. The header's `+` is hidden (`showAdd = false`), and there is no example date or paste-a-date path.

**Create countdown.** Home `+` → Edit → type → tap a day → Save. 3 taps + typing. Feedback: autofocus, placeholder, `Save` dims while the title is blank (`EditScreen.kt:81`). Stuck: date silently defaults to today + 30 (`EditScreen.kt:73`) with no "in 30 days" echo; Save is a ~40×48 target (`Components.kt:91`) and, when disabled, a tap does nothing and explains nothing (`save()` early-returns, `EditScreen.kt:89-93`). No confirmation on save; no undo.

**Browse / open.** Home row → Detail. 1 tap. Feedback: 320 ms push (`UntilApp.kt:107-112`), hero count, "days ago". Stuck: past rows read `134 d` with no "ago" (`HomeScreen.kt:107-112`, `Days.kt:23`), so only colour separates a past date from an upcoming one (`store-home-light.png`).

**Edit.** Detail `Edit` → Edit prefilled → Save. 2 taps. Feedback: `rememberSaveable` preserves the draft (`EditScreen.kt:71-76`). Stuck: Cancel discards instantly (`UntilApp.kt:140`) with no unsaved-changes guard and no undo; the `Edit` target is ~33×48 (`Components.kt:91`).

**Delete.** Detail `Delete` → dialog → `Delete`. 2 taps. Feedback: the dialog warns, then silence — no snackbar, no undo (`DetailScreen.kt:172-200`). Stuck: the copy ("This removes the countdown from Until") never mentions a bound widget, and deleting is what creates the empty widget (P1.1). This is the flow's only irreversible action.

**Add widget (pin).** Two doors: Detail `Add to Home screen` (binds that event) or Home `Add home screen widget` (binds `sorted.firstOrNull()`, `UntilApp.kt:123`). 1 tap → system pin sheet. Feedback: preview hardcoded to 250×110 (`MainActivity.kt:74`), so the sheet under-represents a 4×2 by ~30%. Unsupported launchers get a Toast telling the user to long-press (`MainActivity.kt:82-88`) — a one-line dead end with no action. Stuck: the Home door silently chooses the nearest event; after tapping "Add" there is no confirmation in the app, so a refused pin is invisible.

**Configure widget.** Pin → `WidgetConfigActivity` (mandatory, `APPWIDGET_CONFIGURE`). 1 tap to keep defaults. 11 rows, 7–9 visible by size. Feedback: live RemoteViews preview, `n/max` extras counter. Stuck: every edit is `remember`, not `rememberSaveable` (`:167`), so rotation reverts all settings and Save writes the revert (P2.1). The preview is sized from `MIN_WIDTH/HEIGHT`, not the placement. "Time details need an event time" is permanent and inert (`:405-412`); "Hidden by extras" names no extra (`:385-392`). Cancel is the only way out other than Save, and it removes the widget.

**Edit widget later.** Long-press widget → launcher's reconfig affordance (`19-config-reopen-dark.png`). 3–4 gestures. Stuck: the widget's own tap goes to the app (`WidgetRenderer.kt:485-495`), never to its settings, so the widget is not the object — it is a link.

**Past date.** Calendar's 100-year pager accepts any past day with no warning. Home: past rows sink and sort desc (`Days.kt:170-176`). Detail: "134 days ago". Widget: `past` hides extras and appends " ago". Stuck: today renders `0 days` (`DetailScreen.kt:113-119`) — no "Today" state, so the emotional peak is a zero (`GAP-2`).

**Empty widget after delete.** Delete event → widget shows `UNTIL` + `—` (`WidgetRenderer.kt:136-139`, `showTitle` forced, `artifacts/audit/23-widget-empty-dark.png`). Tap → `MainActivity` with no extra → Home. 0 recovery taps available: `resolveCountdown` returns null for a stale id and never retargets (`:510-519`), so the widget is permanently blank until the user finds the launcher's reconfig path. This is the worst state in the product.

**Invalid input.** Blank/whitespace title → disabled Save, no message. 60-char cap truncates silently (`EditScreen.kt:140`). Past dates accepted silently. No error text, no `REJECT` haptic, no announcement.

**Rotation.** Home/Detail/Edit survive (`rememberSaveable`); config loses all 11 settings (P2.1).

---

## 2. Five flow fixes

### Fix 1 — Empty widget gets a door (P1.1)

**Before:** pin → delete event → `UNTIL` / `—` → tap → Home, no explanation → dead.

**After:** pin → delete event → widget shows `UNTIL` / **Choose a countdown** → tap → configurator opens with this widget's id and the countdown menu already open → pick → Save → widget live.

Spec: title slot keeps the eyebrow `UNTIL`; hero slot renders the words `Choose a countdown` at 20–24 dp, `muted` ink, no dash, no 50 sp numeral. Tap intent becomes `WidgetConfigActivity` with `EXTRA_APPWIDGET_ID` plus `EXTRA_REBIND = true`; the screen opens `menuOpen = true` once. Content description: "Until widget. No countdown chosen. Tap to choose one." No auto-retarget — the stale-id rule stays. Cancel still removes the widget, so the empty state must be reachable only via delete, not via Cancel.

### Fix 2 — Preview tells the truth, type grows with the card (P1.2)

**Before:** pin sheet and config both preview 250×110; a 4×2 (~361×217 dp) renders 50 sp, leaving ~70% empty (`09-launcher-widget-dark.png`); resizing changes the bucket but not the preview.

**After:** pin → sheet shows the widget at its real 4×2 proportions → config preview matches what sits on the launcher, labelled **Actual size** (`rowMeta`, tertiary, directly under the stage) → resize on the launcher → reopen config → preview reflects the new size.

Spec: read `OPTION_APPWIDGET_MIN_WIDTH/HEIGHT` *and* `MAX_*`; derive a current-size estimate and pass it to both `WidgetRenderer.build` and the preview frame; on resize, `onAppWidgetOptionsChanged` re-renders. Numeral scale for 4×2: 1–2 digits 72 dp, 3 digits 64, 4–5 56, clamped to content width − 4 dp. Preview stage: flat `wallpaperTop→Bottom`, no gradient gloss, preview capped at screen width − 48 dp. Make the config state `rememberSaveable` with a `listSaver` in the same change — rotation must not revert edits (`:167`). Keep the 120 s pending-pin contract and the 250×110 fallback for launchers that never report options.

### Fix 3 — Months and weeks stop reading zero (P1.3)

**Before:** 30 days out → `0 mo` (`21-config-months-dark.png`); 6 days → `0 w`. Future dates can read "now".

**After:** 30 days → `1 mo`; 6 days → `1 w`; today → `0` only when the target *is* today; past → floor (`1 mo ago`).

Spec: `ceil` for positive `ChronoUnit.WEEKS/MONTHS`, `floor` for negative, exact 0 only for today (`Days.kt:77-78`). Extras rank strictly below the primary unit: Months offers no smaller extra, so `0 mo · 740 h` cannot be composed (`22-config-months-extras-dark.png`). Suffix grammar unchanged (`mo`, `w`, ` ago`). Content description uses the same number, so TalkBack and the widget agree.

### Fix 4 — Every action gets a 48 dp box (P1.4)

**Before:** `Edit` ≈33×48, `Save` ≈40×48, `On` ≈21×48, `S` ≈12×48, `M` ≈16×48, `L` ≈11×48. Thumbs miss; TalkBack users get a sliver.

**After:** each label sits in a 48 dp-wide target, underline stays at glyph width, and the visual rhythm holds. `UnderlineOptions` switches from `spacedBy(22)` to a 48 dp min width with 8 dp gaps — the underline and text position look unchanged, only the hit area grows. `TextAction` gets `widthIn(min = 48.dp)` and keeps 15 dp vertical padding (already 48 tall). Add `CONFIRM` haptic on save and `REJECT` on a blocked save, gated on the system touch-feedback setting.

### Fix 5 — Deleting names the widget it breaks

**Before:** "Delete this countdown?" → "This removes the countdown from Until. It cannot be undone." → delete → widget blanks silently.

**After:** if any widget is bound, the dialog reads **"Delete this countdown?" / "This also blanks 2 widgets on your Home screen. You can point them at another countdown later."** → Delete → snackbar **"Deleted · 2 widgets need a countdown"** with a **Choose** action for 8 s. No snackbar when nothing is bound.

Spec: count `WidgetStore` entries whose `countdownId` matches before showing the dialog; body copy pluralizes 1/2+. The snackbar action opens `WidgetConfigActivity` for the first stale widget id, or the Home "Add home screen widget" path if none. Undo is out of scope this pass — the audit's "do not break" list has no undo model, and a half-built undo is worse than naming the consequence. Keep the existing no-retarget rule.

---

## 3. Future flow: the widget is the object

Three screens, no account, no paywall, no new permission.

**Pin and confirm.** Save an event → one sheet, not a toast: true-size preview of the 2×2 default, title **"Keep it on your Home screen"**, one primary **Add to Home screen** (`requestPinAppWidget`, pre-bound to this id), one text action **Not now**. Pin dialog → return to a confirmation: **"Placed. Tap it any time to adjust."** If the launcher refuses, the sheet stays and shows **"Your launcher didn't add it"** + **How to add manually** (three lines, no article link). The pin is the activation event.

**Widget tap opens the widget.** Tap → a small sheet owned by that `appWidgetId`, not the event's Detail: **This widget** (size, background, format, extras) and **This countdown** (title, date, edit event). One question — *this widget or this countdown?* — answered where the change is made (ST-1). The event's Detail stays one level in, reachable from "This countdown".

**Rebind later.** The countdown row in that sheet is a picker, so moving a widget to another event is two taps. Because the sheet is per-instance, "rebind" needs no separate concept: it is the same row that configured it. Empty state reuses Fix 1's copy.

**Phase 2:** a quiet `Widgets` section at the bottom of Home listing placed instances by bound event (**"2×2 · Kyoto"**), tap → the same sheet. Needs `getAppWidgetIds` enumeration and a deleted-event filter.

---

## 4. Defer, and why

- **Presets above the config form.** The brief's #1 recommendation, but it changes the configurator's information architecture. Fix 2 rebuilds that screen; presets on top of a dishonest preview would encode the wrong default. Next pass, after the preview is true.
- **Post-date archive (Today / 1 day since / archived).** The right fix for GAP-2, but it needs a data flag, sorting rules, and a Home section. Fix 3 only corrects the arithmetic; a zero that reads `1` is not a designed "today".
- **Undo in the editor and on delete.** One snapshot is easy to fake and hard to get right across a saveable nav stack. Fix 5 names the consequence instead.
- **Per-instance naming and a widget gallery.** Only meaningful once the widget sheet exists.
- **`RemoteViews(Map<SizeF,…>)` bucket mapping.** Responsive type fixes the symptom; revisit only if resize jank appears.
- **Launcher matrix testing beyond the Pixel 8.** Ship the fallback copy, test three launchers, then extend.
- **Localization, monetization, themes.** Strings extraction is a prerequisite; a paywall contradicts the free-core decision; themes are the bloat case study.
