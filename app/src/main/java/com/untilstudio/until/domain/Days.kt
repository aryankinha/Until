package com.untilstudio.until.domain

import com.untilstudio.until.data.Countdown
import com.untilstudio.until.data.CountdownUnit
import com.untilstudio.until.data.ExtraUnit
import com.untilstudio.until.data.WidgetDetails
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

/** Calendar days between two civil dates. Never uses hours, so DST cannot skew it. */
fun daysBetween(from: LocalDate, to: LocalDate): Long = ChronoUnit.DAYS.between(from, to)

fun dayPrefix(days: Long): String = if (days >= 0) "D–" else "D+"

fun dayNumber(days: Long): String = kotlin.math.abs(days).toString()

fun formatDayCount(days: Long): String = dayPrefix(days) + dayNumber(days)

fun formatDateLong(date: LocalDate, locale: Locale = Locale.getDefault()): String =
    date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", locale))

fun formatDateShort(date: LocalDate, locale: Locale = Locale.getDefault()): String =
    date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale))

fun formatDateWidget(date: LocalDate, locale: Locale = Locale.getDefault()): String =
    date.format(DateTimeFormatter.ofPattern("EEE d MMM yyyy", locale)).uppercase(locale)

fun formatMonthWidget(date: LocalDate, locale: Locale = Locale.getDefault()): String =
    date.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)).uppercase(locale)

fun formatDateWidgetShort(date: LocalDate, locale: Locale = Locale.getDefault()): String =
    date.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)).uppercase(locale)

fun formatHeaderDate(date: LocalDate, locale: Locale = Locale.getDefault()): String =
    date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", locale)).uppercase(locale)

fun formatTimeShort(
    time: LocalTime,
    locale: Locale = Locale.getDefault(),
    is24Hour: Boolean = true,
): String = time.format(
    DateTimeFormatter.ofPattern(if (is24Hour) "HH:mm" else "h:mm a", locale)
)

fun formatListDate(
    date: LocalDate,
    time: LocalTime?,
    locale: Locale = Locale.getDefault(),
    is24Hour: Boolean = true,
): String = buildString {
    append(formatDateShort(date, locale))
    if (time != null) {
        append(" · ")
        append(formatTimeShort(time, locale, is24Hour))
    }
}

/**
 * The number the widget displays for a chosen unit.
 * Days and months are civil-date based. Hours and minutes use the event time if
 * set, otherwise the end of the event's day.
 */
fun countdownAmount(
    countdown: Countdown,
    unit: CountdownUnit,
    now: ZonedDateTime = ZonedDateTime.now(),
): Long = when (unit) {
    CountdownUnit.DAYS -> ChronoUnit.DAYS.between(now.toLocalDate(), countdown.date)
    CountdownUnit.WEEKS -> wholeFutureUnit(now, countdown, ChronoUnit.WEEKS)
    CountdownUnit.MONTHS -> wholeFutureUnit(now, countdown, ChronoUnit.MONTHS)
    CountdownUnit.HOURS -> Duration.between(now.toInstant(), endInstant(countdown, now.zone)).toHours()
    CountdownUnit.MINUTES -> Duration.between(now.toInstant(), endInstant(countdown, now.zone)).toMinutes()
}

/**
 * Whole weeks/months for a future date never read zero: a date six days out is
 * "1 w", not "0 w". Past dates keep their signed whole-unit value, and today is 0.
 * We bump only the zero case rather than ceiling every value, so eight days is
 * still "1 w" and does not jump to "2 w".
 */
private fun wholeFutureUnit(
    now: ZonedDateTime,
    countdown: Countdown,
    unit: ChronoUnit,
): Long {
    val value = unit.between(now.toLocalDate(), countdown.date)
    return if (value == 0L && countdown.date.isAfter(now.toLocalDate())) 1L else value
}

/** Total value for a secondary unit. Seconds are live and have no total here. */
fun extraAmount(
    countdown: Countdown,
    extra: ExtraUnit,
    now: ZonedDateTime = ZonedDateTime.now(),
): Long? = extra.primaryUnit()?.let { countdownAmount(countdown, it, now) }

/** Format a secondary total with its small unit suffix. No grouping: at 10 dp
 * the comma is noise, and the compact form keeps the rail narrow. */
fun formatExtraValue(
    extra: ExtraUnit,
    amount: Long,
    locale: Locale = Locale.getDefault(),
): String = NumberFormat.getIntegerInstance(locale)
    .apply { isGroupingUsed = false }
    .format(abs(amount)) + extra.suffix

/**
 * The residual within the current 24-hour cycle, in milliseconds. Used by the
 * widget's live hh:mm:ss secondary clock so it stays compact.
 */
fun liveTimeResidualMillis(
    countdown: Countdown,
    now: ZonedDateTime = ZonedDateTime.now(),
): Long {
    val remaining = Duration.between(now.toInstant(), endInstant(countdown, now.zone)).toMillis()
    if (remaining <= 0L) return 0L
    return remaining % 86_400_000L
}

private fun endInstant(countdown: Countdown, zone: ZoneId) =
    (countdown.time?.let { countdown.date.atTime(it) }
        ?: countdown.date.plusDays(1).atStartOfDay())
        .atZone(zone)
        .toInstant()

fun formatCountValue(amount: Long, locale: Locale = Locale.getDefault()): String =
    NumberFormat.getIntegerInstance(locale).format(abs(amount))

fun formatWidgetDetails(
    countdown: Countdown,
    details: WidgetDetails,
    locale: Locale = Locale.getDefault(),
    is24Hour: Boolean = true,
    shortDate: Boolean = false,
): String? {
    val date = if (shortDate) {
        formatDateWidgetShort(countdown.date, locale)
    } else {
        formatDateWidget(countdown.date, locale)
    }
    return when (details) {
        WidgetDetails.NONE -> null
        WidgetDetails.DATE -> date
        WidgetDetails.MONTH -> formatMonthWidget(countdown.date, locale)
        WidgetDetails.TIME -> countdown.time?.let {
            formatTimeShort(it, locale, is24Hour).uppercase(locale)
        }
        WidgetDetails.DATE_TIME -> buildString {
            append(date)
            countdown.time?.let {
                append(" · ")
                append(formatTimeShort(it, locale, is24Hour).uppercase(locale))
            }
        }
    }
}

/** Spoken description for the widget's selected unit. */
fun unitDescription(amount: Long, unit: CountdownUnit): String {
    val n = abs(amount)
    val word = when (unit) {
        CountdownUnit.DAYS -> if (n == 1L) "day" else "days"
        CountdownUnit.WEEKS -> if (n == 1L) "week" else "weeks"
        CountdownUnit.HOURS -> if (n == 1L) "hour" else "hours"
        CountdownUnit.MINUTES -> if (n == 1L) "minute" else "minutes"
        CountdownUnit.MONTHS -> if (n == 1L) "month" else "months"
    }
    return if (amount >= 0) "$n $word remaining" else "$n $word since"
}

fun today(): LocalDate = LocalDate.now(ZoneId.systemDefault())

/**
 * Upcoming events first (soonest first), then past events (most recent first).
 * A date-only event sorts before a timed event on the same day.
 */
fun sortForDisplay(items: List<Countdown>, today: LocalDate): List<Countdown> {
    val (upcoming, past) = items.partition { !it.date.isBefore(today) }
    val byMoment = compareBy<Countdown>({ it.date }, { it.time ?: LocalTime.MIN })
    val byMomentDesc = compareByDescending<Countdown> { it.date }
        .thenByDescending { it.time ?: LocalTime.MIN }
    return upcoming.sortedWith(byMoment) + past.sortedWith(byMomentDesc)
}
