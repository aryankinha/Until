# 01 — Competitors and unmet needs

**Question:** what do countdown/widget users actually complain about, and which unmet needs should Until own?

**Method.** Apple review feeds were read on 13 Dec 2026 (pages 1–5, 1–3★ only): Widgetsmith 100 reviews/23 low, Color Widgets 250/78, Days 250/89, Countdown 250/54, Days Matter 200/23. Play renders three reviews server-side; full review pages are JS-only. Reddit was read in-browser; web search returned HTTP 402, so direct fetch and DuckDuckGo were used. **FACT** = observed at a cited URL. **OPINION** = inference. Pixel/Samsung/Nothing claims are **INFERRED**: official pages were 404 or JS-only.

## Feature matrix

All product facts below are from the linked listing/FAQ; "—" means not verified, not absent.

| Product | Countdown purpose | Widget sizes | Customization | Onboarding | Paywall | Sync | Ads | Past / archive | Milestones | A11y |
|---|---|---|---|---|---|---|---|---|---|---|
| [Widgetsmith](https://apps.apple.com/us/app/widgetsmith/id1523682319) 4.61★/785K | One widget type in a studio | S/M/L/XL | Deep: theme, font, tint, border, artwork | None; 9-step placement [FAQ](https://widgetsmith.app/widgetsmith-faq) | $1.99/mo or $19.99/yr, 7-day trial [FAQ](https://widgetsmith.app/widgetsmith-faq) | — | Small in-app ad, removed by Premium [FAQ](https://widgetsmith.app/widgetsmith-faq) | — | — | — |
| [Color Widgets](https://apps.apple.com/us/app/color-widgets/id1531594277) 4.60★/531K | Aesthetic date/time; countdown is a style | S/M/L/XL | Photo, font, colour, themes | Gallery-first, but "not enough instructions" [review](https://itunes.apple.com/us/rss/customerreviews/page=1/id=1531594277/sortby=mostrecent/json) | 3-day trial, then $2.50/mo billed yearly [listing](https://apps.apple.com/us/app/color-widgets/id1531594277) | — | Yes; reviewer reports ads added to a formerly ad-free app | — | — | — |
| [Days](https://apps.apple.com/us/app/days-countdown-widgets/id939368917) 4.76★/13K | Event countdown with photos | — | Photos/backgrounds | Simple | 5-event free cap [review](https://itunes.apple.com/us/rss/customerreviews/page=1/id=939368917/sortby=mostrecent/json) | — | Ad reported on the countdown widget | Past events cannot be widgetised [review](https://itunes.apple.com/us/rss/customerreviews/page=1/id=939368917/sortby=mostrecent/json) | Repeat/weekday/360-day requests | — |
| [Days Matter](https://play.google.com/store/apps/details?id=com.clover.daysmatter) 3.9★/1M+ | Countdown **and** count-up, lunar dates, anniversaries | 4×2 list widget (review) | List format; colours/icons requested | Default books cannot be removed (review) | Premium + backup prompts | iCity cloud sync [listing](https://apps.apple.com/us/app/id406170251) | Contains ads [Play](https://play.google.com/store/apps/details?id=com.clover.daysmatter) | Count-up supported [listing](https://apps.apple.com/us/app/id406170251); archive unclear | Lunar/anniversary | UI "looks like 2010"; no language switch |
| [Time Since](https://play.google.com/store/apps/details?id=com.copur.dayssince) 4.6★/10K+ | Count-up tracker ("days since") | — | Minimal | Simple | IAP | — | "Very few ads" (review) | Count-up is the product | User-made streaks | — |
| [Event Countdown](https://play.google.com/store/apps/details?id=uk.co.beyondlearning.eventcountdown) 4.6★/1M+ | Event countdown incl. lock screen | Lock screen + home | — | Account sign-in | "Decent widgets are locked" (review) | Account-based; events lost on sign-in failure | Contains ads | — | — | — |
| [KWGT](https://play.google.com/store/apps/details?id=org.kustom.widget) 3.9★/10M+ | Build any widget; countdown via formulas | Any, resizable | Unlimited canvas, layers, formulas, packs | Power-tool framing; no guidance | Pro key for import/recovery/no ads | Local export | Contains ads (free) | Formula-dependent | Formula-dependent | Visual canvas; weak for screen readers (OPINION) |
| **Until** | One date, units D/W/H/M/mo | 4 layouts (compact/square/wide/large), 4×2 min [xml](app/src/main/res/xml/countdown_widget_info.xml) | Unit, prefix, title, details, extras, accent, background, alignment, size [README](README.md) | Add + pin, no tutorial [MainActivity](app/src/main/java/com/untilstudio/until/MainActivity.kt) | None | None | None | Count-up "d ago", past sorted last [Days.kt](app/src/main/java/com/untilstudio/until/domain/Days.kt); permanent delete, no archive | None | Content descriptions on controls; widget a11y unverified |
| Pixel / Samsung / Nothing | No user-authored day countdown; system glance surfaces | System-fixed | None/limited | None | None | System | None | System-controlled | — | System-level | **INFERRED** |

## What users actually say

Quotes below are **FACT** (observed at the cited URL); implications are **OPINION**.

### 1. "The widget is the paywall" — the core function is gated

Countdown (Find Appiness, 4.81★/195K) now charges for the widget, and its newest 1★ reviews are almost entirely about that:

> "I only download countdown timers to use widgets. You HAVE to pay to use ANY of their widgets." — 1★, 29 Nov 2026, [feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=1403367428/sortby=mostrecent/json)

Days users report the same shift plus a cap: "any new countdown event just prompts for subscription payment" (1★, 10 Nov 2026) and "you can only have five events at one time unless you get premium" (3★, 12 Jul 2026), [feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=939368917/sortby=mostrecent/json). Event Countdown's review is blunter: "I only wanted something on my lockscreen but the actually decent widgets are locked." ([Play](https://play.google.com/store/apps/details?id=uk.co.beyondlearning.eventcountdown))

**Implication:** the category trained users to expect a bait-and-switch. A free widget is not a feature; it is the positioning.

### 2. "The widget lies" — preview works, home screen doesn't

> "Whenever I preview it in the app, it displays it perfectly fine, but as soon as I put it on my homescreen it's broken." — r/Widgetsmith, [thread](https://www.reddit.com/r/Widgetsmith/comments/xo608v/is_anyone_elses_countdown_broken_as_well/)

> "Photo Countdown ... shows permanent blue screen of death" — multiple "Same here" replies, r/Widgetsmith, [thread](https://www.reddit.com/r/Widgetsmith/comments/1wyih4a/large_widget_not_working/)

Days Matter Android: "the 4 x 2 widget does not update automatically ... You have to cycle to another category and back every day"; "widget data keeps disappearing every day" ([Play](https://play.google.com/store/apps/details?id=com.clover.daysmatter)). Time Since: "the widget tends to freeze" ([Play](https://play.google.com/store/apps/details?id=com.copur.dayssince)). Days: "two countdowns for the same day. This app is a day off" ([feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=939368917/sortby=mostrecent/json)).

**Implication:** trust is the product; one wrong number means deletion. Until's recompute-from-date scheduler is right; the work is proof (launcher/reboot/timezone tests), not more settings.

### 3. Setup is a scavenger hunt

Widgetsmith documents nine manual steps — jiggle mode, "+", search, pick size, add, tap, choose widget ([FAQ](https://widgetsmith.app/widgetsmith-faq)). Color Widgets: "Not enough instructions hard to use and confusing" (2★, 23 Nov 2026, [feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=1531594277/sortby=mostrecent/json)). A Widgetsmith reviewer calls navigation "confusing" and specific widgets "hard to get" (3★, 25 Nov 2026, [feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=1523682319/sortby=mostrecent/json)).

**Implication:** the first-run job is "see your number on the home screen," not "create an event." Android's pin request collapses the last mile.

### 4. Ads appear where the number should be

> "Having an add pop up on my widget countdown is insane." — Days, 1★, 1 May 2026, [feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=939368917/sortby=mostrecent/json)

Countdown reviewers call ads "loud" and "annoying" and deleted over one pop-up ([feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=1403367428/sortby=mostrecent/json)). Color Widgets reviewers report ads added later: "an ad thrown at your face every time you open the app" ([feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=1531594277/sortby=mostrecent/json)).

### 5. Accounts and sync are a data-loss vector

Event Countdown: "it is not signing me in ... All my events are lost." ([Play](https://play.google.com/store/apps/details?id=uk.co.beyondlearning.eventcountdown)). Days Matter iOS: a phone change plus a changed login method wiped data; others reported the same ([feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=406170251/sortby=mostrecent/json)). It also nags paid users for iCity backup: still popping up "really hurts the experience" (translated, 3★, 7 Nov 2025, same feed).

**Implication:** local-first is a trust claim Until can make plainly: no account, no server, no migration event.

### 6. The day after is undesigned

Days' 1★: "Does not create a widget with a countdown of a past event." ([feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=939368917/sortby=mostrecent/json)). Countdown's 5★ reviews show deliberate memory-keeping: "I also track past dates like wedding anniversaries, the dates my parents passed, the day I stopped drinking" ([feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=1403367428/sortby=mostrecent/json)).

**Implication:** past is not trash. Until counts up and sorts past last, but deletes permanently and has no designed "Today" state. Archive + "1 day since" is the cheapest emotional feature here.

### Requests worth noting

- **Per-event time zone:** "it would be nice to have the option to choose a different time zone for an event (for example a release of something ... holidays from other countries)" — Days Matter, [Play](https://play.google.com/store/apps/details?id=com.clover.daysmatter).
- **Recurrence:** weekday sets, 360-day cycles, birthday age ([Days feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=939368917/sortby=mostrecent/json)). Real, but a scope trap (OPINION).
- **Accessibility:** a blind Widgy user says the widget "isn't blind accessible" ([feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=1524540481/sortby=mostrecent/json)); a Color Widgets reviewer cites help for "people who have autism or are dyslexic" ([feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=1531594277/sortby=mostrecent/json)). No competitor markets it.

## Ranked unmet needs for Until

| # | Need | Impact | Effort | Evidence → move |
|---|---|---|---|---|
| 1 | **A widget that is always true** | High | Medium | Blue screens, frozen counters, day-off bugs. Keep compute-from-date; add launcher/reboot/timezone/date-rollover tests; no optimistic cache. |
| 2 | **Free core, permanently** | High | Low | Paywall backlash above. Never gate widget, units or count. Say it on the listing; optional tip only. |
| 3 | **Today + past states + archive** | High | Medium | "Past event" failure vs. deliberate memory-keeping. Add `Today`, `1 day since`, non-destructive archive. |
| 4 | **One-flow first widget** | High | Medium | Nine-step placement, "no instructions," locked lock-screen widgets. Preset → pin → placement confirmation. |
| 5 | **Accessible by default** | Medium | Low | Blind reviewer; autism/dyslexia comment; category silence. TalkBack descriptions, 1.3×/2× font-scale checks, no colour-only meaning. |
| 6 | Per-event time zone | Medium | Medium | Explicit Days Matter request. Useful for releases/travel; only if date semantics stay testable. |
| 7 | Recurrence / milestones | Medium | High | Repeated Days requests; conflicts with "one date" restraint. Later experiment, not v1. |
| 8 | Export / import | Low | Low | Account-loss fear. A one-file JSON export is cheap trust; no cloud. |

## Five things to steal

1. **Scope-of-change toggle** — Widgetsmith's "this widget only / update everywhere" pattern ([FAQ](https://widgetsmith.app/widgetsmith-faq)) maps to *this widget instance vs. this countdown*.
2. **Show the artifact, not the form** — Color Widgets' gallery-first listing sells the finished object ([App Store](https://apps.apple.com/us/app/color-widgets/id1531594277)). Until's configurator should open on three real-size presets.
3. **Past events are content** — Countdown users keep memorial and sobriety dates; archive beats delete.
4. **Count-up as a first-class mode** — Days Matter's countdown/count-up duality ([listing](https://apps.apple.com/us/app/id406170251)) is already half-built in Until's "d ago."
5. **System-widget restraint** — Pixel/Samsung/Nothing glance surfaces show one line, no configuration (INFERRED). Compact should be Until's default.

## Five things to avoid

1. **Paywalling the widget.** The most repeated 1★ theme here.
2. **Ads in the app or on the widget.** "Insane"; it destroys a quiet product.
3. **Accounts, sign-in, or sync as a requirement.** Every data-loss story involves one.
4. **Event or widget caps.** "Only five events" is quoted as a reason to uninstall.
5. **Marketplaces, packs, canvas editors.** KWGT's ordering/search fails; Color Widgets' Pro wall dominates low-star reviews.

## Do NOT copy

- Widgetsmith's nine-step placement article and ad-supported free tier ([FAQ](https://widgetsmith.app/widgetsmith-faq)).
- Days Matter's backup nags and login-method migration ([reviews](https://itunes.apple.com/us/rss/customerreviews/page=1/id=406170251/sortby=mostrecent/json)).
- Event Countdown's sign-in wall around lock-screen widgets ([Play](https://play.google.com/store/apps/details?id=uk.co.beyondlearning.eventcountdown)).
- KWGT's formula canvas and pack economy as first-run ([Play](https://play.google.com/store/apps/details?id=org.kustom.widget)).
- Color Widgets' 3-day trial → $2.50/mo subscription and theme marketplace ([listing](https://apps.apple.com/us/app/color-widgets/id1531594277)).
- Countdown's recent decision to put the widget behind "pay now enjoy forever" — its own reviewers now call it a scam ([feed](https://itunes.apple.com/us/rss/customerreviews/page=1/id=1403367428/sortby=mostrecent/json)).

## What this means for Until

Until already holds the hardest promises: no paywall/account/ads, and per-widget settings that recompute from the date. The gap is **proof and finish**: prove the number on every launcher, design the day after, collapse setup into one pin. Recurrence, sync, themes or a marketplace would move Until toward the products quoted above.

**Confidence:** high on App Store patterns; medium on Play (three visible reviews); low on ecosystems.
