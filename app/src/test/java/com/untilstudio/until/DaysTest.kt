package com.untilstudio.until

import com.untilstudio.until.data.Countdown
import com.untilstudio.until.data.CountdownUnit
import com.untilstudio.until.data.ExtraUnit
import com.untilstudio.until.data.WidgetDetails
import com.untilstudio.until.domain.dayNumber
import com.untilstudio.until.domain.dayPrefix
import com.untilstudio.until.domain.countdownAmount
import com.untilstudio.until.domain.daysBetween
import com.untilstudio.until.domain.extraAmount
import com.untilstudio.until.domain.formatExtraValue
import com.untilstudio.until.domain.liveTimeResidualMillis
import com.untilstudio.until.domain.formatWidgetDetails
import com.untilstudio.until.domain.formatDayCount
import com.untilstudio.until.domain.sortForDisplay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

class DaysTest {

    private val today = LocalDate.of(2026, 12, 11)

    @Test
    fun countsCalendarDaysAcrossMonthBoundaries() {
        assertEquals(168, daysBetween(today, LocalDate.of(2027, 5, 28)))
        assertEquals(1, daysBetween(today, LocalDate.of(2026, 12, 12)))
        assertEquals(0, daysBetween(today, today))
        assertEquals(-189, daysBetween(today, LocalDate.of(2026, 6, 5)))
    }

    @Test
    fun countingIsUnaffectedByDaylightSaving() {
        // A spring-forward and an autumn-back date in the same civil year.
        assertEquals(203, daysBetween(LocalDate.of(2027, 3, 1), LocalDate.of(2027, 9, 20)))
        assertEquals(203, daysBetween(LocalDate.of(2027, 10, 1), LocalDate.of(2028, 4, 21)))
    }

    @Test
    fun formatsUpcomingTodayAndPast() {
        assertEquals("D–168", formatDayCount(168))
        assertEquals("D–0", formatDayCount(0))
        assertEquals("D+3", formatDayCount(-3))
    }

    @Test
    fun countsHoursAndMinutesToATimedEvent() {
        val now = ZonedDateTime.of(2026, 12, 11, 12, 0, 0, 0, ZoneId.of("Asia/Kolkata"))
        val event = Countdown(
            title = "End Game",
            date = LocalDate.of(2027, 5, 28),
            time = LocalTime.of(18, 30),
        )
        assertEquals(4038, countdownAmount(event, CountdownUnit.HOURS, now))
        assertEquals(242_310, countdownAmount(event, CountdownUnit.MINUTES, now))
        assertEquals(168, countdownAmount(event, CountdownUnit.DAYS, now))
        assertEquals(5, countdownAmount(event, CountdownUnit.MONTHS, now))
    }

    @Test
    fun formatsWidgetDetailsAndRespectsMissingTimes() {
        val timed = Countdown(
            title = "Summer",
            date = LocalDate.of(2027, 6, 12),
            time = LocalTime.of(18, 30),
            colorKey = "clay",
        )
        val locale = Locale.US

        assertEquals(
            "SAT 12 JUN 2027",
            formatWidgetDetails(timed, WidgetDetails.DATE, locale)
        )
        assertEquals(
            "JUNE 2027",
            formatWidgetDetails(timed, WidgetDetails.MONTH, locale)
        )
        assertEquals(
            "6:30 PM",
            formatWidgetDetails(timed, WidgetDetails.TIME, locale, is24Hour = false)
        )
        assertEquals(
            "SAT 12 JUN 2027 · 6:30 PM",
            formatWidgetDetails(timed, WidgetDetails.DATE_TIME, locale, is24Hour = false)
        )
        assertEquals(
            "12 JUN 2027",
            formatWidgetDetails(timed, WidgetDetails.DATE, locale, shortDate = true)
        )
        assertNull(
            formatWidgetDetails(
                timed.copy(time = null),
                WidgetDetails.TIME,
                locale,
                is24Hour = false,
            )
        )
    }

    @Test
    fun countsWeeksAndFormatsSecondaryMetrics() {
        val now = ZonedDateTime.of(2026, 12, 11, 12, 0, 0, 0, ZoneId.of("Asia/Kolkata"))
        val event = Countdown(
            title = "End Game",
            date = LocalDate.of(2027, 5, 28),
            time = LocalTime.of(18, 30),
        )
        assertEquals(24, countdownAmount(event, CountdownUnit.WEEKS, now))
        assertEquals(24L, extraAmount(event, ExtraUnit.WEEKS, now))
        assertEquals(168L, extraAmount(event, ExtraUnit.DAYS, now))
        assertEquals("24w", formatExtraValue(ExtraUnit.WEEKS, 24))
        assertEquals("4038h", formatExtraValue(ExtraUnit.HOURS, 4038))
        assertEquals(23_400_000L, liveTimeResidualMillis(event, now))
    }

    @Test
    fun futureWeeksAndMonthsNeverReadZero() {
        val now = ZonedDateTime.of(2026, 12, 11, 12, 0, 0, 0, ZoneId.of("Asia/Kolkata"))
        fun event(daysAhead: Long) = Countdown(
            title = "Event",
            date = now.toLocalDate().plusDays(daysAhead),
        )

        assertEquals(1L, countdownAmount(event(6), CountdownUnit.WEEKS, now))
        assertEquals(1L, countdownAmount(event(8), CountdownUnit.WEEKS, now))
        assertEquals(1L, countdownAmount(event(30), CountdownUnit.MONTHS, now))
        assertEquals(1L, countdownAmount(event(45), CountdownUnit.MONTHS, now))
        assertEquals(0L, countdownAmount(event(0), CountdownUnit.WEEKS, now))
        assertEquals(0L, countdownAmount(event(0), CountdownUnit.MONTHS, now))
        assertEquals(-1L, countdownAmount(event(-8), CountdownUnit.WEEKS, now))
    }

    @Test
    fun timedTodayStillCountsToTheEventTime() {
        val now = ZonedDateTime.of(2026, 12, 11, 9, 0, 0, 0, ZoneId.of("Asia/Kolkata"))
        val event = Countdown(
            title = "Dinner",
            date = now.toLocalDate(),
            time = LocalTime.of(18, 0),
        )
        assertEquals(9L, countdownAmount(event, CountdownUnit.HOURS, now))
        assertEquals(0L, countdownAmount(event, CountdownUnit.DAYS, now))
    }

    @Test
    fun exposesThePrefixAndNumberBothSurfacesRender() {
        assertEquals("D–", dayPrefix(168))
        assertEquals("168", dayNumber(168))
        assertEquals("D+", dayPrefix(-3))
        assertEquals("3", dayNumber(-3))
        assertEquals("D–0", dayPrefix(0) + dayNumber(0))
    }

    @Test
    fun sortsUpcomingSoonestFirstThenPastMostRecentFirst() {
        fun event(id: String, date: String) =
            Countdown(id = id, title = id, date = LocalDate.parse(date))

        val items = listOf(
            event("past-old", "2025-01-01"),
            event("later", "2027-09-01"),
            event("today", "2026-12-11"),
            event("past-recent", "2026-12-01"),
            event("soon", "2027-01-02"),
        )

        assertEquals(
            listOf("today", "soon", "later", "past-recent", "past-old"),
            sortForDisplay(items, today).map { it.id }
        )
    }
}
