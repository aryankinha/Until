# 04 — Competitive & Trend Research

**Question:** what should Until take from the best widget/customization products, and what should it refuse?

**Method.** Product pages and app listings were fetched directly. Claims are tagged **[obs]** (observed at the cited URL) or **[inf]** (informed: a pattern common across products, not verified here). Dribbble returned an empty 202, Behance 403, Mobbin a JS shell, so visual-trend claims are **[inf]** and few. Every number below was read off a listing on 13 Dec 2026.

---

## 1. Comparison

| Product | Platform | Model | Onboarding | Gallery / add flow | Editor | Verdict for Until |
|---|---|---|---|---|---|---|
| **Widgetsmith** | iOS | Free + small ad; Premium $1.99/mo or $19.99/yr, 7-day trial [obs](https://widgetsmith.app/widgetsmith-faq) | No tutorial; opens on widget slots by size, default widget already exists [inf] | Slots grouped by size; 9-step documented manual placement into jiggle mode [obs](https://widgetsmith.app/widgetsmith-faq) | Theme + "Customize Theme" (background, font, tint, border, artwork); "apply to this widget only / update theme everywhere"; 6 saved colors [obs](https://widgetsmith.app/widgetsmith-faq) | Best-in-class *scope control*, worst-in-class last mile. Countdown is one type among sixteen |
| **Color Widgets** | iOS | Free + Pro, 3-day trial then $2.50/mo billed yearly [obs](https://apps.apple.com/us/app/color-widgets/id1531594277) | Gallery-first: opens into scrolling rows of finished widgets [obs](https://colorwidgets.app/) | Preview-led picker; "15,000+ themes" with an artist program; per-theme widget + icons + wallpaper [obs](https://colorwidgets.app/) | Photo/style/font/color per widget; iOS 27 XL size shipped [obs](https://apps.apple.com/us/app/color-widgets/id1531594277) | Steal preview-as-product. Avoid the marketplace and icon packs |
| **Widgy** | iOS | Free; "optional in-app purchases unlock additional widget slots and features" [obs](https://apps.apple.com/us/app/widgy-widgets-home-lock-watch/id1524540481) | Community design first: import → personalize → or blank [obs](https://apps.apple.com/us/app/widgy-widgets-home-lock-watch) | Designs shared by QR, link or file; thumbnail library, iCloud sync [obs](https://apps.apple.com/us/app/widgy-widgets-home-lock-watch) | Layer editor, live result while editing, charts/gauges, JS for advanced cases [obs](https://apps.apple.com/us/app/widgy-widgets-home-lock-watch) | Right shape for a *gallery*, wrong shape for one number. Slot limits are the anti-pattern |
| **Brass** | iOS | Weekly or annual subscription; ad-watch as free currency [obs](https://apps.apple.com/us/app/brass-icon-themes-widgets/id1533158013) | Theme-led browse; pitch is "replace old and boring icons and widgets" [obs](https://apps.apple.com/us/app/brass-icon-themes-widgets/id1533158013) | Bundles icons + widgets + themes; apply in a few taps [obs](https://apps.apple.com/us/app/brass-icon-themes-widgets/id1533158013) | Light customizer under a heavy theme marketplace [obs](https://apps.apple.com/us/app/brass-icon-themes-widgets/id1533158013) | "Aesthetic home screen" is saturated and price-sensitive. Do not enter it |
| **KWGT** | Android | Free with ads; Pro key unlocks preset import, recover, no ads; 10M+ installs, 51.8K reviews [obs](https://play.google.com/store/apps/details?id=org.kustom.widget) | Blank canvas or starter skins; power-tool framing immediately [obs](https://play.google.com/store/apps/details?id=org.kustom.widget) | Preset library, community skins, `.kfile` import [obs](https://kustom.rocks/) | Full WYSIWYG: text/fonts/3D/curved text, shapes, layers, gradients, blur, formulas, touch actions, HTTP/RSS [obs](https://play.google.com/store/apps/details?id=org.kustom.widget) | The ceiling of capability, the floor of approachability. Until should look like its opposite |
| **Countdown Widget (Prometheus)** | Android | Free + IAP; 10M+ installs, 138K reviews, 4.7 [obs](https://play.google.com/store/apps/details?id=me.gira.widget.countdown) | Reminder-tool framing, not widget-first; features listed before any widget [obs](https://play.google.com/store/apps/details?id=me.gira.widget.countdown) | "Themes Gallery, set different themes for every countdown"; many sizes [obs](https://play.google.com/store/apps/details?id=me.gira.widget.countdown) | Colors, fonts, themes, recurrence, calendar import, share [obs](https://play.google.com/store/apps/details?id=me.gira.widget.countdown) | Closest direct competitor on Android. Wins on features, loses on restraint |
| **Time Until** | Android | Free + Premium; 5M+ installs, 51.5K reviews, 4.5 [obs](https://play.google.com/store/apps/details?id=com.brunoschalch.timeuntil) | Event-first, then upsell to live wallpaper [obs](https://play.google.com/store/apps/details?id=com.brunoschalch.timeuntil) | Sizes/layouts; Premium unlocks video backgrounds and text position [obs](https://play.google.com/store/apps/details?id=com.brunoschalch.timeuntil) | Typography and color, sold as a wallpaper upgrade [obs](https://play.google.com/store/apps/details?id=com.brunoschalch.timeuntil) | Dresses the countdown in wallpapers, alarms, habits. The bloat case study |

Reference points: **Countdown** (Find Appiness) 195,016 ratings, 4.81, free with Premium for filters, units and StandBy [obs](https://apps.apple.com/us/app/countdown/id1403367428) — the craft benchmark for a single-purpose countdown. **Days** 13,000 ratings, 4.76 [obs](https://apps.apple.com/us/app/days-countdown-widgets/id939368917) — the accepted grammar of swiping full-bleed event cards. **Nothing OS / Pixel At a Glance** pack widgets as *system identity*: one glanceable line, system type, no configuration [inf] — the ceiling on how few controls a widget can ship with.

**Where Until sits:** no onboarding, no permissions, no paywall, no account, and a live RemoteViews preview in the widget configurator — already ahead of Widgetsmith on the thing its users most complain about. The configurator is a seven-row form (`Countdown, Format, Prefix, Title, Details, Extras, Accent`) plus save, hiding rows for compact and square widgets: progressive disclosure by accident, not design.

---

## 2. Ten findings

### Steal

**ST-1. Scope-of-change as a first-class control.** Widgetsmith answers "does this apply to one widget or all of them?" in a single toggle right where the change is made — *apply to this widget only / update theme everywhere* [obs](https://widgetsmith.app/widgetsmith-faq). Until's equivalent question is *this widget instance vs this countdown*. Answer it in the same place, cheaply.

**ST-2. Show the artifact, not a form.** Color Widgets' entire site is rows of finished widgets at real aspect ratios, no chrome [obs](https://colorwidgets.app/); Widgy's library is thumbnails of real designs [obs](https://apps.apple.com/us/app/widgy-widgets-home-lock-watch/id1524540481). A picker that shows three true-to-scale renderings beats a picker with fourteen labels.

**ST-3. Free must be complete for the main use case.** KWGT's Pro key gates *import, recover, ads* — not the ability to make a working widget [obs](https://play.google.com/store/apps/details?id=org.kustom.widget). Every product that gates the core function (Widgy's extra slots, Time Until's text position) converts the user into a negotiator instead of a user.

**ST-4. A preview that lies is worse than no preview.** KWGT's own reviews report widgets "never in the same order even with options changed" and search that "only works if you know the exact name" [obs](https://play.google.com/store/apps/details?id=org.kustom.widget). The lesson is not "add search"; it is that each screen needs one obvious ordering and one obvious next action.

**ST-5. Seasonal change is a retention mechanic, not decoration.** Widgetsmith ships a dated cadence of small, themed releases — Holiday DigiPets, Gingerbread artwork, six new fonts, "Let Your Wallpaper Shine Through" [obs](https://widgetsmith.app/blog). For Until the honest version is *calendar-shaped*: the New Year rollover, the last day of a month, the day a countdown lands. Change that the calendar causes, not change a designer invents.

### Avoid

**AV-1. The manual-placement tax.** Widgetsmith documents nine steps to get one widget onto the home screen and warns the app may not even appear in the picker until you reboot or toggle a calendar setting [obs](https://widgetsmith.app/widgetsmith-faq). On Android Until can call `requestPinAppWidget` — the pin request *is* the activation event. Never write a help article for a step you could have automated.

**AV-2. Paying to remove friction you created.** Brass sells weekly/annual subscription or ad-watching as the free path [obs](https://apps.apple.com/us/app/brass-icon-themes-widgets/id1533158013); Widgetsmith's free tier carries an ad whose removal is a listed Premium benefit [obs](https://widgetsmith.app/premium). Ads inside a countdown app are a self-inflicted wound.

**AV-3. Growing the surface to justify the subscription.** Time Until added live wallpapers, count-up trackers, hourly/daily/weekly repeats, smart alarms and video backgrounds to a product whose job is one number [obs](https://play.google.com/store/apps/details?id=com.brunoschalch.timeuntil). Every added control is a permanent tax on the first-run screen.

**AV-4. A marketplace as a substitute for taste.** 15,000+ themes from 15,000 artists [obs](https://colorwidgets.app/) is a content business with moderation, ranking and a design language set by whoever uploaded most. Until's differentiator is that a designer made the decision.

**AV-5. Slot limits and file handoffs.** Widgy gates extra widget slots behind purchase; KWGT gates external preset import [obs](https://apps.apple.com/us/app/widgy-widgets-home-lock-watch/id1524540481) [obs](https://play.google.com/store/apps/details?id=org.kustom.widget). Both punish the invested user at the moment of highest engagement. Also avoid shipping an icon-pack/theme bundle `[inf]`: it turns a tool into a store.

---

## 3. Three gaps nobody fills

**GAP-1 — The widget is an export, never the object.** In every product the app is the product and the widget is a rendering of it. Config happens in-app, placement happens by hand, and the widget has no identity of its own beyond a name you must remember. Android's per-`appWidgetId` state makes the opposite possible: each placed widget is a *thing* with one bound event, configured at the moment of pinning, editable from the widget itself. Nobody does this. Until already stores settings per widget id — it is one decision away.

**GAP-2 — The day after nobody designed.** The entire category optimises the approach to a date and abandons the date. Countdown apps archive or delete past events [obs](https://apps.apple.com/us/app/countdown/id1403367428); widget engines fail into grey boxes, black boxes or stale numbers when data goes missing [obs](https://widgetsmith.app/widgetsmith-faq). Nothing treats *today* ("It's today"), the next morning ("1 day since") and the fade-out of a finished countdown as designed states with their own type, colour and copy. This is the emotional peak of the product and the emptiest screen in the market.

**GAP-3 — No one treats numerals as a craft.** Every competitor offers a *font list* — premium fonts, 3D text, curved text, gradient text [obs](https://widgetsmith.app/premium) [obs](https://play.google.com/store/apps/details?id=org.kustom.widget). None ships a fixed, optically corrected numeral system: tabular figures so the number does not jitter, cap-height centring rather than baseline centring, per-size optical scaling from 56sp in the widget to 96sp in the app. A font menu is a decision handed to the user; a corrected numeral is a decision made for them.

---

## 4. Five recommendations, ranked

Ranked by impact ÷ effort. Each is a change Until can make without adding a permission, an account or a marketplace.

| # | Recommendation | Impact | Effort | Why it wins | Signal |
|---|---|---|---|---|---|
| **1** | **Presets at the top of the widget configurator.** Three true-to-scale renderings: *Number only*, *Number + label*, *Number + date*. Picking one sets the existing seven fields; the rest moves behind "More options". | High | Low | A first-time user cannot tell which of seven rows matters. ST-2 + AV-3, and it reuses the existing preview and fields — no new state. | First-save completion; share who never open "More options" |
| **2** | **Pin-and-confirm onboarding.** After the first save, one sheet: real widget preview at real size, one "Add to home screen" action calling `requestPinAppWidget` with that countdown pre-bound, then a "Placed it" confirmation that deep-links to the widget's settings if the launcher refused. | High | Medium | Removes the 9-step manual tax (AV-1) and makes the widget the object (GAP-1). `onRequestWidget` already exists; missing is confirmation and per-instance naming. | Pin-success rate; time from save to pin |
| **3** | **Design the three post-date states.** `Today` (accent, no number), `1 day since` (secondary, count-up), then quiet archive. In the app, a collapsed "Past" section rather than deleting. | High | Medium | GAP-2 is the largest unclaimed surface and the date is the emotional peak. Renderer + copy + one archive flag; no new permissions. | Return rate on the date and the day after; archived vs deleted |
| **4** | **One-level undo and "reset to preset" in the editor.** A single snapshot per committed change, surfaced as *Undo* for a few seconds. No history stack. | Medium | Low | Customization without a safety net is why people abandon editors; a full history is why editors become IDEs. | Edit-session abandonment; reset usage |
| **5** | **No paywall. One optional "Support Until" purchase in Settings, shown after the third countdown.** Never gate the widget, sizes, presets, post-date states or countdown count. | Medium | Low | ST-3. Competitors gate the feature the user was just shown they need; a tip jar is the only monetization a single-purpose tool can wear without losing its voice. | Conversion per 1,000 installs; refunds; post-purchase uninstalls |

**Deliberately not building:** theme marketplace, icon packs, weather, live wallpapers, habits, alarms, notifications, accounts/sync, AI anything, slot limits. Each one appears in the table above and each one is the reason its owner's first-run screen is worse than Until's.

---

### Sources

Product pages and listings fetched 13 Dec 2026: widgetsmith.app/{,premium,widgetsmith-faq,blog}, colorwidgets.app, kustom.rocks, docs.kustom.rocks, apps.apple.com listings for Widgetsmith (1523682319), Color Widgets (1531594277), Brass (1533158013), Widgy (1524540481), Countdown (1403367428), Days (939368917), and play.google.com listings for KWGT (`org.kustom.widget`), Countdown Widget (`me.gira.widget.countdown`), Time Until (`com.brunoschalch.timeuntil`), Pretty Progress (`com.keinois.prettyprogress`). Rating counts and prices read from those listings on the same date. Dribbble, Behance and Mobbin could not be read (202-empty, 403, JS shell); visual-trend claims are marked **[inf]**.

Superseded docs remain authoritative for platform constraints: `01-design-research.md` (RemoteViews, sizing, scheduling), `02-visual-system.md` (type scale, palette).
