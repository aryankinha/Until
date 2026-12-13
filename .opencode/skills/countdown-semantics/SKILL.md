---
name: countdown-semantics
description: Use before changing date/time math, week/month units, extras, live seconds, or past states in Until. Lists the civil-date rules and the unit tests each change must add.
---

# Countdown semantics

Source: `domain/Days.kt`, `data/Countdown.kt`, `data/DisplayOptions.kt`; research `docs/research/04-ux-behavior.md`.

## Rules

- `Countdown.date` is a civil `LocalDate`; never convert a day count through hours. DST cannot change it.
- Days = `ChronoUnit.DAYS.between(today, date)`.
- Weeks/months = whole units; a future date that floors to 0 must read 1; today is 0; past keeps the signed value. Do not ceiling every value (8 days stays 1 w).
- Hours/minutes = duration to the event time if present, otherwise end of the event day.
- Seconds = residual within the current 24 h cycle (`remaining % 86_400_000`), only for the live `Chronometer`; never total seconds.
- Live clock rebase: at event time of day and midnight; no per-second alarms.
- Past: home/widget suffix `ago`; detail `since`; extras hidden when past.
- Sorting: upcoming soonest first, then past most recent first.
- 2×2 details: short date; date+time may wrap; time details require an event time.
- Extras: primary unit excluded; caps 3/1/0; no extras on 2×1; seconds subsumes live minutes/hours but not static totals.
- Missing time disables Time/Date+time details and hour/minute precision; widget config must drop invalid details.

## Required tests (JUnit)

1. Month boundary and leap year.
2. DST spring/fall; civil date unaffected.
3. Upcoming/today/past formatting; `ago`/`since`.
4. Weeks 0→1 for future; 8 days stays 1; past signed.
5. Months 0→1 for future; 30/45 days.
6. Hours/minutes to timed event; end-of-day fallback.
7. Residual seconds modulo 24 h; zero/past.
8. Extras formatting (no grouping), caps, primary exclusion.
9. Sort order.
10. Widget details with/without time.

## Do not

- Use `Instant`/`ZonedDateTime` for day counts.
- Add recurring events, notifications, or alarms.
- Show `0 mo`/`0 w` for a future date.
- Reset the live clock at the wrong local time.
