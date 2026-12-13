# 02 — Apple HIG / WidgetKit research for an Android countdown widget

**Question:** what Apple publishes today, in numbers, and which rules survive a port to `RemoteViews`?

**Method.** Fetched 13 Dec 2026 from Apple's DocC JSON endpoints. [S] = stated; [obs] = spec-table value, not stated as a rule; [inf] = inference. The HIG is the iOS 26 / Liquid Glass revision, so parts of `docs/audit/02-apple.md` are stale — see §14.

**Sources.** HIG `https://developer.apple.com/design/human-interface-guidelines/`: **[W]** widgets, **[T]** typography, **[A]** accessibility, **[D]** dark-mode, **[M]** materials, **[L]** layout, **[Mo]** motion, **[LA]** live-activities. WidgetKit `https://developer.apple.com/documentation/widgetkit/`: **[K]** keeping-a-widget-up-to-date, **[DD]** displaying-dynamic-dates, **[AC]** optimizing-your-widget-for-accented-rendering-mode-and-liquid-glass, **[RM]** preparing-widgets-for-additional-contexts-and-appearances, **[CFG]** making-a-configurable-widget.

## 1. Families, sizes, hierarchy

Five system families: small, medium, large, extra large, extra-large portrait. Extra large is iPad/Mac/visionOS only; portrait is visionOS only. Accessories: circular, rectangular, inline (Lock Screen), corner (watchOS only) [S][W]. iPhone 393×852: small **158×158**, medium **338×158**, large **338×354** pt; 430×932: **170×170**, **364×170**, **364×382** [S][W].

Hierarchy is additive: small holds "a single piece of information", larger sizes add "additional layers of information", and every Calendar size stays "centered on events" [S][W]. One well-chosen size beats offering all sizes, and a smaller widget's content must not be inflated to fill a larger area [S][W].

## 2. Margins and corners

Standard widget margin **16 pt**; tight **11 pt**, only "to create content groupings for graphics, buttons, or background shapes" [S][W]. Margins shrink on Mac desktop and on the Lock Screen, "including in StandBy" [S][W].

Corner radius: **no number published**. The instruction is `ContainerRelativeShape`, a container supplying the host radius [S][W]; any dp value is a port decision. The layout page gives **no app-level iOS margin** [obs][L].

## 3. Typography

| Rule | iOS |
|---|---|
| Default / minimum text | **17 pt** / **11 pt** |
| Default / minimum control | **44×44 pt** / **28×28 pt** |
| Contrast ≤17 pt / ≥18 pt or bold | **4.5:1** / **3:1** |

[S][T][A]. For *custom* colours the HIG asks **7:1**, "especially in small text" [S][D] — palette guidance, not a second widget floor.

Widgets: "display text using fonts at 11 points or larger" [S][W]; custom fonts "sparingly", ideally large text only [S][W].

Dynamic Type, Large (default) [S][T]: 34, 28, 22, 20, 17 semibold, 17 body, 16, 15, 13, 12, 11 pt; body 17/22. Widgets support Large→**AX5** [S][W]; AX1 body **28**, caption **20** [S][T].

Tracking is non-monotonic, 1/1000 em [S][T]: 6 pt **+41**, 12 pt **0**, 17 pt **−26** (−0.43 pt), 24 pt **+3**, 30 pt **+14**, 80 pt **0**.

**Tabular numerals are never named in these HIG pages** [obs]; the API supports them and a ticking counter needs them [inf].

## 4. Appearance, tinting, Liquid Glass

Four appearances: light, dark, **clear**, **tinted**. Clear "desaturates the widget and adds translucency, highlights, and the Liquid Glass material"; tinted "desaturates the widget and its content, then applies a person's selected tint color" [S][W].

Rendering modes [S][W][RM]:
- **fullColor** — unchanged.
- **accented** — background removed, replaced by a tinted effect (tinted) or Liquid Glass (clear); views split into *accent* and *primary* groups, both tinted white on iPhone/iPad/Mac [S][W][AC].
- **vibrant** — Lock Screen and StandBy night; brighter grey = more contrast, full opacity, hierarchy from opaque greys "rather than opacities of white" [S][W].

Clear glass over bright content takes a **35% opacity dark dimming layer** [S][M]. **Liquid Glass is for controls and navigation: "Don't use Liquid Glass in the content layer"** [S][M]. In clear appearance the *host* supplies the widget's glass background; content stays glass-free [S][W]. Every widget must survive collapse to one hue [S][W].

## 5. Contexts

**StandBy** shows "two small system family widgets side-by-side, scaled up so they fill the Lock Screen", background removed; low light gives "a monochromatic look with a red tint". CarPlay reuses the same small widget, so the background must be markable as removable [S][W].

**Smart Stack** (watchOS) defaults to black; relevance signals "help the system show your widget when people need it most" [S][W]. No phone equivalent. **Always-On** renders at reduced luminance; greys must stay legible [S][W].

## 6. States, gallery, configuration

- **Placeholder:** static chrome plus "semi-opaque shapes … rectangles of different widths to suggest lines of text, and circles or squares in place of glyphs and images" [S][W].
- **Gallery:** real or "realistic simulated data"; all sizes under **one** description opening with an action verb; no "This widget shows…" [S][W].
- **Empty/signed-out:** say so — "Sign in to view reservations" [S][W]. Never a blank shell.
- **Configuration:** justified when the default would be wrong (Stocks: pick symbols), unnecessary when recency solves it (Podcasts) [S][W]. App Intents; non-optional parameters need defaults [S][CFG].
- **Anti-pattern:** "Avoid mirroring your widget's appearance within your app" [S][W].

## 7. Freshness

Widgets "don't support continuous, real-time updates" [S][W]. Budget: **40–70 refreshes per 24 h**, "roughly … every 15 to 60 minutes"; the window follows usage, not midnight [S][K]. Timeline entries should be "at least about **5 minutes** apart"; reloads are coalesced [S][K]. StandBy refreshes outside the budget [S][K].

The countdown escape hatch: SwiftUI text can show a date that "continues updating while your widget is visible" — relative, offset, or timer style — with no new timeline entries; timer counts down, then up after the date passes [S][DD]. Real-time belongs to Live Activities [S][W].

## 8. Motion

Widget and Live Activity transitions last "**up to two seconds**" [S][W][LA]. Motion must be purposeful, cancellable, and absent from frequent interactions [S][Mo]; Reduce Motion must cut automatic and repetitive animation [S][A]. Live Activities names the countdown case — "fade a timer in and out when it reaches zero" — and runs no animation on Always-On displays [S][LA].

## 9. Stated rules vs common practice

| Rule | Apple | Common practice | Until (code) |
|---|---|---|---|
| Widget margin | 16 pt / 11 tight [S] | 12–16, ad hoc | 12 dp (2×2), 20/12 (4×2), 24/20 (4×4) |
| Corner radius | container-owned [S] | cited as "28 pt" | system radius — correct |
| Text floor | 11 pt [S] | 9–10 frequent | 6, 7, 8, 9, 9.5, 10 sp all present |
| Size strategy | one beats all [S] | ship every family | four buckets, 2×2 reference |
| Refresh budget | 40–70/24 h [S] | request more | `updatePeriodMillis=0`, event-driven |

## 10. Portability to Android `RemoteViews`

| Rule | Exact value | Android translation | Verdict |
|---|---|---|---|
| Margins | 16 pt; 11 tight [W] | 16 dp; 12 dp floor on 2×2, 10–12 documented tight | **Portable** |
| Type | floor 11 pt; body 17/22 [W][T] | 11 sp floor, 17/22 sp, survives fontScale 2.0 | **Portable** |
| Contrast | 4.5:1 / 3:1 [A]; 7:1 custom [D] | same WCAG maths | **Portable** |
| Target | 44×44 default, 28×28 min [A] | 48×48 dp | **Portable**, stricter |
| Corners | container-relative [W] | system radius 31+, 16 dp fallback | **Needs hybrid** |
| Families | five fixed sizes; one beats all [W] | grid cells + `minResize*`; 2×2 reference | **Needs hybrid** |
| Tint / vibrant | one hue; opaque greys [W] | no system tint; monochrome + grey test | **Do not copy** mechanism |
| Liquid Glass | host glass, never content [M] | no blur in `RemoteViews` | **Do not copy** |
| Refresh budget | 40–70/24 h [K] | no budget API; `Chronometer` + midnight | **Do not copy** scheduler |
| Live date text | no reload needed [DD] | `Chronometer` countdown | **Portable** |
| 2 s transitions | ≤2 s [W][LA] | `RemoteViews` cannot animate | **Do not copy** |
| States / copy / config | skeleton, verb-led description, App Intents defaults [W] | `previewLayout`, same strings, `configure` activity | **Portable** |
| StandBy / Smart Stack | 2 small, bg removed, relevance [W] | no phone equivalent | **Do not copy** |
| In-app replica | avoid [W] | config preview is the editor | **Portable** |

## 11. Implications

1. **No scheduler — one native ticking view.** Apple's answer to real-time limits is self-updating date text [DD]; Android's `Chronometer` is the same contract. Shorter `updatePeriodMillis` or extra alarms regress both platforms.
2. **The 11 pt floor is the largest gap.** 2×1 carries 6–9 sp, 2×2 carries 8–10 sp. With Android's non-linear scaling to 200%, sub-10 sp is unreadable [W][inf].
3. **Margins meet Apple's number; consistency does not.** 12/20/24 dp against 16 pt means the same optical edge moves 12 dp between sizes.
4. **The corner rule is already satisfied.** `system_app_widget_background_radius` is the exact analogue of `ContainerRelativeShape`; keep it.
5. **One-hue survival is a gate, and zero needs a composition.** Android will not desaturate anything, but the test shows whether Frost/Paper and the accent are structure or decoration [W]. Apple also names the fade at zero [LA] and forbids a blank state [W]; Until renders `D–0`.

## 12. Ranked recommendations

1. **R1 — Keep the native tick.** No alarms, no `updatePeriodMillis`; document `Chronometer` as the port of dynamic date text. Cost: zero.
2. **R2 — Lift every string to ≥11 sp.** compact 6/7/9→11 (or delete), square 8/9/9.5/10→11, wide 9/10→11, large 9/10→11. Delete content before shrinking type; QA at fontScale 1.0/1.3/2.0.
3. **R3 — Normalise the outer margin to 16 dp** at 2×2 and 4×2, keep 20–24 dp at 4×4, 12 dp only for 2×1; leave corners and 48 dp targets alone.
4. **R4 — Run the one-hue test** on four buckets × two backgrounds: hierarchy must survive with hue removed.
5. **R5 — Port the state and copy rules:** skeleton placeholder, one verb-led gallery description, explicit zero/past composition.

## 13. Do NOT copy

- Liquid Glass, blur, translucency, or vibrancy on a content surface [M].
- Fixed families as fixed pixel sizes [W].
- The tinted/clear appearance pipeline; Android has no system widget tint.
- 2 s transitions; `RemoteViews` cannot honour them.
- StandBy's scaled-up, background-removed, red night presentation.
- Smart Stack relevance ranking; no phone equivalent.
- 44 pt verbatim — use 48 dp.
- An in-app widget replica [W].

## 14. Corrections to `docs/audit/02-apple.md`

- **Padding is stale.** Audit: 2×2 8, 4×2 12×8, 4×4 16. Code: 12, 20×12, 24×20. The 16 pt rule is met; implication #3 is obsolete.
- **Radius is stale.** Code already uses `system_app_widget_background_radius`; implication #4 is obsolete.
- **44×44 pt is the default, not the minimum.** Apple's minimum is 28×28 [A]; 48 dp is the stricter port.
- **Two additions:** dynamic date text [DD] is Apple's reload-free countdown; 7:1 is Dark Mode guidance, not a widget rule (4.5:1) [D][A].

**OPINION:** the most Apple-like move is not a visual effect. It is one dominant native-ticking numeral on generous margins with every secondary string ≥11 sp — also the cheapest port, because live time, corner masking, and per-widget configuration already exist on Android.
