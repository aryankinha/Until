# 04 — How people use countdowns

**Verdict.** Until is designed for the *approach* to a date. Users also live on the date, the morning after, and the yearly return — where every product, Until included, goes silent. The highest-value work: three date *kinds* (until / since / every year), a real Today state, an archive that never deletes. Not badges or sharing.

## Method

FACT: ~1,400 recent reviews from public Apple feeds (Countdown [`id1403367428`](https://itunes.apple.com/us/rss/customerreviews/page=1/id=1403367428/sortby=mostrecent/json): 441; four others ~245 each), keyword-screened, plus [Countdown Star](https://apps.apple.com/us/app/countdown-star/id576177593), [DayCount](https://apps.apple.com/us/app/daycount/id1121088244), [I Am Sober](https://apps.apple.com/us/app/i-am-sober/id672904239) and [Prometheus](https://play.google.com/store/apps/details?id=me.gira.widget.countdown) listings. Two papers; one real-world convention. Until verified at `d246aed`.

OPINION: reviews are written at peak emotion; the *shape* of complaints is reliable, frequencies indicative.

## 1. What people actually count

1. **Trips and occasions.** "Love getting excited for upcoming trips and events!" ([review](https://itunes.apple.com/us/review?id=14415277010&type=Purple%20Software)). The widget is the pleasure: "I'm getting euphoria by just looking at the widget" ([review](https://itunes.apple.com/us/review?id=14602903818&type=Purple%20Software)).
2. **People.** The dominant cluster and the most semantically broken. "Birthdays show the current age, not the age the person will be on their birthday" ([review](https://itunes.apple.com/us/review?id=14222042335&type=Purple%20Software)); a Days reviewer asks the same ([review](https://itunes.apple.com/us/review?id=10543362070&type=Purple%20Software)).
3. **Exams, deadlines, graduations.** Short horizon, high stakes, often time-blindness: "a countdown to how much longer she has to work on a task" ([review](https://itunes.apple.com/us/review?id=13912846467&type=Purple%20Software)).
4. **Birth and medical.** One object, both directions: "countdown to and from my grandsons' birth days and to and from a series of surgeries" ([review](https://itunes.apple.com/us/review?id=5537152879&type=Purple%20Software)).
5. **Military.** "Could not have survived deployment without this app" ([review](https://itunes.apple.com/us/review?id=14740822029&type=Purple%20Software)); [Soldier Cowntdown](https://apps.apple.com/us/app/soldier-cowntdown-pro/id1049397874) productises the need.
6. **Sobriety.** Count-up, not countdown: "proof of how far I've come. On days I feel like going back, I come here and see how long it's been" ([review](https://itunes.apple.com/us/review?id=14853275473&type=Purple%20Software)).
7. **Grief.** "The dates my parents passed, the day I stopped drinking" — count-up as keepsake and reference ([review](https://itunes.apple.com/us/review?id=14893112850&type=Purple%20Software)). "Deathaversaries" is an established user word ([review](https://itunes.apple.com/us/review?id=14251060211&type=Purple%20Software)).
8. **"Days since" as identity.** Age, a quit, a move, a loss. Countdown Star sells "count up from the day you were born" ([listing](https://apps.apple.com/us/app/countdown-star/id576177593)).

**OPINION:** Until models all eight as one object — a future deadline. Right for 1 and 3, half-right for 2 and 4, wrong for 6, 7 and 8.

## 2. Four moments, and who owns them

| Moment | Users expect | Products do |
|---|---|---|
| **Before** | A number that shrinks | Well served; Until's widget leads |
| **Day of** | The app should *know* | Almost nobody; Countdown auto-advances |
| **Day after** | Acknowledged, then resolved | Stale "ago", silent drop, manual cleanup |
| **Return** | Comes back without re-entry | Manual re-entry, or nothing |

**FACT — the day of fails.** "On the day of the event I can't get the widget to say 'today'. Instead it begins the new countdown. Can't even find a way to force it" ([review](https://itunes.apple.com/us/review?id=14835942714&type=Purple%20Software)). The competitor's roll *deletes the day*; Until shows `0 days`, arithmetically true and emotionally absent (`DetailScreen.kt:113-119`).

**FACT — the day after is a chore.** "Would be nice if past events automatically dropped off the widget. I need to select the widget and then they're refreshed/removed" ([review](https://itunes.apple.com/us/review?id=14084075039&type=Purple%20Software)). The low afterwards is recognised: post-travel depression ([Wikipedia](https://en.wikipedia.org/wiki/Post-vacation_blues)). Anticipation also carries much of the happiness — vacationers are happier *before* a trip than after ([Nawijn et al., 2010](https://doi.org/10.1007/s11482-009-9091-9)). Until optimises the peak and hands the trough to the user.

**FACT — the annual return is manual.** "I wish the app would automatically restart after the specified date has happened like for birthdays. I have to redo it every year" ([Countdown Star](https://itunes.apple.com/us/review?id=14610480033&type=Purple%20Software)); same on Countdown — "make it where the events… restart its self after the day it happened" ([review](https://itunes.apple.com/us/review?id=14514448317&type=Purple%20Software)).

**FACT — milestones are a real ritual.** AA and similar programmes issue chips at 24 hours, 30/60/90 days and yearly intervals ([Sobriety coin](https://en.wikipedia.org/wiki/Sobriety_coin)); I Am Sober productises that cadence ([listing](https://apps.apple.com/us/app/i-am-sober/id672904239)). **OPINION:** the lesson is not "add badges". The 1-year chip exists because *365 is hard to read as a year* — a typography problem, not a reward problem. Temporal landmarks motivate behaviour change ([Dai, Milkman & Riis, 2014](https://doi.org/10.1287/mnsc.2014.1901)), so the date needs no decoration.

## 3. Until's journeys vs. the moments users expect

FACT, verified in code at `d246aed`:

| # | Gap | Where | User expects |
|---|---|---|---|
| G1 | **Today is a zero** — `0` + `days`; widget `0 d` | `DetailScreen.kt:113-119`; `WidgetRenderer.kt:153` | The day to be named |
| G2 | **Day after is permanent "since"** — a birthday widget counts up from last year's date all year; extras hidden | `WidgetRenderer.kt:153,191,547-548` | Next occurrence, or a deliberate since-date |
| G3 | **No date kind** — one model: title, date, time, colour | `Countdown.kt` | A memorial is not a deadline |
| G4 | **Delete is the only exit** — removes the row, blanks bound widgets | `AppRepository.kt:38-41` | "Keep it, quietly" |
| G5 | **No yearly repeat** — birthdays re-entered annually | `Countdown.kt` | Set once |
| G6 | **No multi-day** — a 3-day trip reads `0` then `ago` while still happening | `Countdown.kt` | "Day 2 of 5" |
| G7 | **No export/import** — local-only; `allowBackup` only covers OS backup | `AndroidManifest.xml:8-10`; no `ACTION_SEND` | Dates survive a phone |
| G8 | **Date-picker only** — no "in 17 days"; blocked Save explains nothing | `EditScreen.kt:73,81` | Fast capture |

**FACT — G7 is real.** Users describe loss in grief terms: "On the 2nd anniversary of the death of a family member, this app destroyed 2 years of tracking a date" ([DayCount](https://itunes.apple.com/us/review?id=14125191173&type=Purple%20Software)); "Almost a decade of events are now gone" ([Countdown Star](https://itunes.apple.com/us/review?id=14338656735&type=Purple%20Software)). Local-first without export is local-only.

**FACT — G6 is requested.** "Setting a countdown for a weekend event that lasts 2-3 days… an optional secondary timer that becomes available after the initial countdown" ([review](https://itunes.apple.com/us/review?id=10266516923&type=Purple%20Software)).

**FACT — "since" is already first-class.** "It also counts up! I use it to keep track of how long it's been since something happened" ([review](https://itunes.apple.com/us/review?id=14654034128&type=Purple%20Software)); "it will save your countdowns that have already passed if you still want them" ([review](https://itunes.apple.com/us/review?id=14652446984&type=Purple%20Software)).

## 4. Ranked features

OPINION — by value ÷ effort, filtered for identity fit.

| # | Feature | Value | Fit | Effort | Risk |
|---|---|---|---|---|---|
| 1 | **Today state** in app and widget | The peak stops being a zero | High | S | Word vs numeral |
| 2 | **Date kinds: Until / Since / Every year** | One fix covers clusters 2, 6, 7 | High | M | Rollover can erase the day |
| 3 | **Quiet archive** — collapsed Past, never auto-delete | Removes the only destructive exit | High | S | Clutter if uncollapsed |
| 4 | **Export / import** (SAF, JSON) | Trust | High | M | Format drift |
| 5 | **Quick-add "in N days"** | Faster capture | High | S | Off-by-one |
| 6 | **Multi-day** ("Day 2 of 5") | Trips are the top fun case | Medium | L | Model complexity |
| 7 | **Unit rollover / ordinal** ("1 year", "4th") | Milestones legible without badges | High | S | Copy sensitivity |
| 8 | **Grouping** (People / Trips / Deadlines) | Scales past ~15 rows | Medium | M | Taxonomy burden |

The count-up, multi-day and repeat reviews above supply evidence for rows 2, 6 and 7; 3 is the [pause-not-delete review](https://itunes.apple.com/us/review?id=14892518695&type=Purple%20Software); 5 the [17-days review](https://itunes.apple.com/us/review?id=14612173276&type=Purple%20Software).

**Specs for the top three.**

- **Today.** Word `Today` in the hero slot at 0.5–0.6× numeral size, same optical centre, accent unchanged. Unit slot disappears; the date moves up one line. Same in all four widget buckets. Midnight-local, no sound, no animation.
- **Kinds.** One enum: `UNTIL`, `SINCE`, `YEARLY`. `UNTIL` → Today on the civil date → archived next day (or "keep counting" → Since); `SINCE` → always count-up, never archives; `YEARLY` → Today → next occurrence, ordinal in Detail. **Order matters: Today precedes rollover, or Until repeats the competitor's error.**
- **Archive.** One collapsed `Past` header below the spine. Rows dim, keep their number, open normally, restore in one tap. Delete names bound widgets. No modal, no "are you over it".

## 5. Delight vs. engagement bait

**OPINION — the test:** delight acknowledges a fact; bait invents a reason to return.

| Delight | Bait |
|---|---|
| `Today` on the day | Confetti, fireworks, balloons at zero |
| `1 year` instead of `365` | A badge for `1 year` |
| `Day 2 of 5` mid-trip | A "trip complete!" card |
| The archive still holding a date | "You haven't opened Until in 4 days" |
| The ordinal in Detail ("4th") | A share prompt on the anniversary |
| A widget that simply updates | A streak that punishes a missed open |

FACT: users ask for the bait — "when your countdown ends… fake confetti" ([review](https://itunes.apple.com/us/review?id=6976173580&type=Purple%20Software)). Countdown Star ships it ([listing](https://apps.apple.com/us/app/countdown-star/id576177593)). Until's answer is the quieter version: notice the day. **OPINION:** in type, not particles.

## 6. Do NOT build

- **Streaks, badges, levels, trophies.** They convert a date into a performance and punish grief. I Am Sober's reset care ("it's okay to cave", [review](https://itunes.apple.com/us/review?id=14816956171&type=Purple%20Software)) shows the bar.
- **Confetti / fireworks / sound at zero.** Requested, wrong for funerals, deployments and surgery.
- **Daily check-ins, pledges, mood logs.** A behaviour-change product with a different retention model; needs notifications Until cannot ship.
- **Notification nudges.** Banned by constraints; they turn a widget into an app.
- **Auto-converting every past event to count-up.** A missed deadline is not a milestone; require an explicit kind.
- **"On this day" feed / memory resurfacing.** Intrusive for grief; the yearly kind returns the date in place.
- **Share-as-image (now).** Medium effort, and it turns a private date into content. The widget is the artifact; revisit only for sending one date to one person.
- **Free-text notes / journal.** Violates "one line of context"; invites a diary the app cannot maintain.
- **Grouping before ~15 events.** Premature taxonomy is a permanent tax.
- **Any paywall on Today, archive or export.** Charging to keep a memorial is the category's worst behaviour.

## 7. Owner decisions (OPINION)

1. **Today typography:** word replaces the numeral, or `0` stays and the unit becomes `today`? Braver vs safer; neither is a default.
2. **Auto-archive:** after the day after, or only on request? Auto is cleaner; manual kinder. Evidence favours auto with undo.
3. **`SINCE` on the widget:** allowed as a primary binding, or app-only? It already renders "Since"; may a widget be permanently count-up?

---

*OPINION: if only one thing ships, ship Today. Smallest change that turns the product's emotional peak from a zero into a moment — and makes the widget feel alive on the only day that matters.*
