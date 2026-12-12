# 02 — Apple Rulebook

**Question:** what does Apple actually specify for iOS 17/18/26 widgets and app chrome, in numbers, and what does that force on an Android countdown app?

**Method.** All pages fetched 13 Dec 2026. HIG pages are client-rendered SPAs and the design catalog's `tutorials/data/*.json` 404s, so pages were read through a text renderer. Tags: **[S]** = stated on the cited Apple page; **[obs]** = observed in Apple's spec tables but not stated as a rule; **[inf]** = informed practice, unsourced. Two fetches failed and were recovered (`haptics` is a 404; correct path `playing-haptics`; the accented/Liquid-Glass article needed the DocC JSON endpoint).

Sources: HIG [widgets](https://developer.apple.com/design/human-interface-guidelines/widgets), [typography](https://developer.apple.com/design/human-interface-guidelines/typography), [color](https://developer.apple.com/design/human-interface-guidelines/color), [materials](https://developer.apple.com/design/human-interface-guidelines/materials), [layout](https://developer.apple.com/design/human-interface-guidelines/layout), [motion](https://developer.apple.com/design/human-interface-guidelines/motion), [haptics](https://developer.apple.com/design/human-interface-guidelines/playing-haptics), [dark mode](https://developer.apple.com/design/human-interface-guidelines/dark-mode), [accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility), [SF Symbols](https://developer.apple.com/design/human-interface-guidelines/sf-symbols), [live activities](https://developer.apple.com/design/human-interface-guidelines/live-activities); WidgetKit [rendering modes](https://developer.apple.com/documentation/widgetkit/preparing-widgets-for-additional-contexts-and-appearances), [accented/Liquid Glass](https://developer.apple.com/documentation/widgetkit/optimizing-your-widget-for-accented-rendering-mode-and-liquid-glass), [reload budget](https://developer.apple.com/documentation/widgetkit/keeping-a-widget-up-to-date).

## 1. Families and dimensions

Five system families: `systemSmall`, `systemMedium`, `systemLarge`, `systemExtraLarge`, `systemExtraLargePortrait` — extra large is iPad/Mac/visionOS only, portrait extra large visionOS only. Accessories: circular, rectangular and inline on the Lock Screen; corner is watchOS-only [S]. iPhone, portrait points [S]:

| Screen | Small | Medium | Large | Circular | Rectangular | Inline |
|---|---|---|---|---|---|---|
| 430×932 | 170×170 | 364×170 | 364×382 | 76×76 | 172×76 | 257×26 |
| 393×852 | 158×158 | 338×158 | 338×354 | 72×72 | 160×72 | 234×26 |
| 320×568 | 141×141 | 292×141 | 292×311 | N/A | N/A | N/A |

iPad gives *canvas* (draw at) and *device* (downscaled) per size [S] — on 768×1024, small is 141×141 / 120×120. "The system renders your widget at a large size before scaling it down" [S].

**Apple's structural advice is size-minimalism:** "It's more important to create one widget in the size that best represents the content than providing the widget in all sizes," and "avoid expanding a smaller widget's content to simply fill a larger area" [S]. Small holds "a single piece of information"; larger sizes add *layers* of the same subject, and every Calendar size stays "centered on events" [S].

## 2. Margins and corners

- **Standard widget margin: 16 pt.** Tight variant **11 pt**, only "to create content groupings for graphics, buttons, or background shapes" [S]. Margins shrink on Mac and the Lock Screen [S].
- **Corner radius: no number published.** The instruction is procedural: "Coordinate the corner radius of your content with the corner radius of the widget… use a SwiftUI container" (`ContainerRelativeShape`) [S]. It is a continuous squircle owned by the container, not a constant a designer picks — any dp value in a spec is a port decision [inf].

## 3. Appearances and materials

Three rendering modes [S]: `fullColor` (unchanged); `accented` (system **removes the background**, splits the tree into *accent* and *primary* groups, tints both to solid colors — white on iOS); `vibrant` (Lock Screen; desaturates to monochrome, luminance becomes contrast).

Four Home Screen appearances: light, dark, **clear**, **tinted**. Clear "desaturates the widget and adds translucency, highlights, and the Liquid Glass material"; tinted "desaturates the widget and its content, then applies a person's selected tint color" [S]. Consequence: **every widget must survive collapse to one hue plus a background.** A widget that only works in full color is unfinished.

Vibrant mode: "Brighter gray values provide more contrast, and darker values provide less"; render at **full opacity**; build hierarchy with darker *opaque grays*, "rather than opacities of white" [S]. Clear glass over bright content takes a **35% opacity dark dimming layer** [S].

**Liquid Glass is for controls and navigation only** — "Don't use Liquid Glass in the content layer" [S]. Content separates through standard materials (blur, vibrancy, blending). The most portable rule: chrome may be material, content may not.

## 4. Typography

| | iOS/iPadOS |
|---|---|
| Default size | **17 pt** |
| Minimum size | **11 pt** |
| Any control's target | **44×44 pt** |
| Contrast | **4.5:1** min; **7:1** for small custom text |

All four from [typography](https://developer.apple.com/design/human-interface-guidelines/typography), [accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility), [dark mode](https://developer.apple.com/design/human-interface-guidelines/dark-mode) [S]. Widgets add a hard floor: "display text using fonts at **11 points or larger**… smaller than 11 points can be too hard for many people to read" [S]. Font policy: "**If you use a custom font, do so sparingly**… It often works well to use a custom font for the large text in a widget and SF Pro for the smaller text" [S].

Default Dynamic Type styles, Large [S] (HIG serves these behind a client-side picker; xSmall and AX1 were read directly, the default column is the same table):

| Style | Weight | Size / leading |
|---|---|---|
| Large Title | Regular | 34 / 41 |
| Title 1 | Regular | 28 / 34 |
| Title 2 | Regular | 22 / 28 |
| Title 3 | Regular | 20 / 25 |
| Headline | Semibold | 17 / 22 |
| Body | Regular | 17 / 22 |
| Footnote | Regular | 13 / 18 |
| Caption 2 | Regular | 11 / 13 |

AX1 tops out at Body 28 / Caption 2 20 [S] — a 2.6× Body increase, and not a uniform scale: "Prioritize important content when responding to text-size changes… they don't always want to increase the size of every word" [S].

Tracking is size-dependent and **not monotonic** [S, 1/1000 em]: 12 pt = 0; 17 pt = **−26** (−0.43 pt); 24 pt = **+3**; 30 pt = **+14** (+0.40 pt); 80 pt+ = 0. Below 12 pt it turns *positive* (+41 at 6 pt), so one fixed value across a ramp is wrong at one end.

Weights: "avoid Ultralight, Thin, and Light… prefer Regular, Medium, Semibold, or Bold"; hierarchy from weight, size **and** color; minimize typeface count [S]. Tabular numerals are never named in the HIG [obs]. Support is API-level (`monospacedDigit()`), and a live timer or a right-aligned count column is unusable without them [inf].

## 5. Color

- Work in light, dark, **and increased contrast**; shipping one appearance still means supplying both variants. Never hard-code system values — they drift between releases [S].
- Dynamic colors are semantic: `separator` is not a text color, `secondaryLabel` is not a background [S].
- **"Avoid offering an app-specific appearance setting"** — it makes people think the app is broken when it ignores the system [S].
- Don't encode meaning in hue alone; dark mode is *not* an inversion — brighter foregrounds, dimmer backgrounds, greater perceptual contrast [S].

## 6. Symbols, motion, haptics

**SF Symbols.** Four rendering modes — monochrome, hierarchical, palette, multicolor — driven by primary/secondary/tertiary layers; symbols match text weight exactly, which is why they sit *with* type rather than beside it [S]. Symbols are barred from app icons and logos [S].

**Motion.** Purposeful, optional, never the sole carrier of information, brief and precise; "generally avoid adding motion to UI interactions that occur frequently" [S]. One hard number: widget transitions run "**up to two seconds**" to announce a data update [S]. Live Activities names the countdown case: "**fade a timer in and out when it reaches zero**" [S].

**Haptics.** Documented patterns for their documented meaning only, with a visible causal link; intensity matched to the animation; "Avoid overusing haptics"; short events for discrete states; optional [S]. Apple's ideal: "the best haptic experience is one that people may not be conscious of, but miss when it's turned off" [S].

## 7. States, gallery, configuration, freshness

- **Placeholder:** static chrome plus "semi-opaque shapes that stand in for dynamic content — rectangles of different widths to suggest lines of text" [S]. Structural, not faux content.
- **Gallery preview:** real data, or "realistic simulated data" if slow. Group sizes, **one** description for all, opening with an action verb, no "This widget shows…", sentence-style capitalization [S].
- **Configuration** is justified when the default would be wrong (Stocks: pick symbols), unnecessary when recency solves it (Podcasts) [S]. Keep interactivity glanceable — "avoid creating app-like layouts in your widgets" [S].
- **Freshness:** widgets "don't support continuous, real-time updates." Budget is **40–70 refreshes per 24 h** per widget — roughly **every 15–60 minutes** for one you view often [S]. Faster is Live Activities [S].
- **Anti-pattern:** "Avoid mirroring your widget's appearance within your app… an element in your app that looks like your widget but doesn't behave like it can confuse people" [S].

## 8. Stated vs. common practice

| Claim | Status |
|---|---|
| Widget margin 16 pt / tight 11 pt | [S] |
| Widget corner radius = a specific dp | **Not stated** — `ContainerRelativeShape` only [S]; any dp is a port decision [inf] |
| Widget text below 11 pt | [S] forbidden |
| 4.5:1 min, 7:1 small text, 44×44 pt targets | [S] |
| Tabular numerals required for counters | [inf] — HIG silent; API support only |
| One size beats four stretched sizes | [S] |
| A widget must survive desaturation to one tint | [S] — system-imposed, not opt-in |
| Blur/glass on content surfaces | [S] — forbidden in the content layer |

---

## 9. Ten implications for Until

1. **Ship one size, not four.** Apple ranks one well-chosen size above a stretched family [S]. Until's 2×2 is the only size where label + numeral + date compose without a second caption: make it the reference design, the rest adaptations.

2. **Fix the 9 dp micro type.** Apple's widget floor is 11 pt [S]. `micro` (9) and the 2×1 label (9) violate it, and 2×1 at 8×4 padding cannot comply. Delete the 2×1, or raise its label to 11 and accept a taller minimum.

3. **Raise widget padding toward 16.** 4×4 already uses 16 — Apple's standard [S]. 4×2 (12×8) and 2×2 (8×8) sit below even Apple's *tight* 11. Move 2×2 to 12, keep 4×4 at 16, document 2×1 as the deliberate tight case.

4. **Declare the 8 dp radius a port decision.** Apple publishes no widget radius and mandates container-relative continuous corners [S]. Until draws 8 inside a host mask of ~28. Defensible — record the rationale (crisp print edge, no card read) rather than presenting 8 as an iOS value.

5. **Test every widget forced to one hue.** Apple desaturates all widgets and removes the background in accented/tinted/clear modes [S]. Restricting accent to `D` is already correct; now run a monochrome pass — if `Frost` and `Paper` collapse to one grey, the distinction is decorative, not structural.

6. **Hold the chrome/content split.** Apple forbids glass in the content layer [S]; "no cards, hairline separation, accent never fills a control" is the same rule in ink. The exception is `Frost` — a 58% white tint behaving as a material on a content surface. Call it tinted paper or drop it.

7. **Raise tertiary text past AA.** Apple asks 4.5:1 minimum and 7:1 "especially in small text" [S]. `text-tertiary` at 4.9/4.85 clears AA but carries 9–13 pt labels and dates. Darken to ≥ 5.5:1 or restrict it to ≥ 13 pt.

8. **Design the zero state, add one haptic.** Apple names the moment — "fade a timer in and out when it reaches zero" [S] — and pairs state changes with a short, optional, matching haptic [S]. Today the count reads `D–0` and the delete confirmation is silent.

9. **Rewrite the picker copy.** Action verb, one description for the whole group, no "This widget shows…" [S]. Four size labels read as four products; one line ("See how many days remain until the dates you care about") plus grouping fixes it.

10. **Never add a widget replica to the app.** Apple warns against in-app elements that look like a widget but don't behave like one [S]. The config preview is legitimate — it *is* the editing surface, at actual size; a "preview card" on Home or Detail would be the anti-pattern.

**Carry-forward conflicts.** (a) Inter everywhere vs Apple's "custom font for the large text only" [S] — a deliberate port; state it. (b) 24 dp screen margin is free choice, not compliance: Apple publishes no app-level margin number [obs]. (c) 8 dp widget radius vs continuous-corner container [S] — see #4.
