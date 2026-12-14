package com.untilstudio.until.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.untilstudio.until.data.CountdownStore
import com.untilstudio.until.data.CountdownUnit
import com.untilstudio.until.data.ExtraUnit
import com.untilstudio.until.data.WidgetStore
import com.untilstudio.until.domain.sortForDisplay
import com.untilstudio.until.domain.today
import java.time.ZonedDateTime

/**
 * A countdown only changes at local midnight. An inexact, allow-while-idle alarm
 * is enough and needs no exact-alarm permission; manifest date/time broadcasts
 * plus a fresh render on every app launch make missed updates self-heal.
 */
object WidgetScheduler {

    const val ACTION_MIDNIGHT = "com.untilstudio.until.widget.MIDNIGHT"

    fun schedule(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(
            ComponentName(context, CountdownWidgetProvider::class.java)
        )
        if (ids.isEmpty()) {
            cancel(context)
            return
        }
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val store = WidgetStore(context)
        val settings = ids.map { store.get(it) }
        val needsMinute = settings.any {
            it.unit == CountdownUnit.MINUTES || it.extras.contains(ExtraUnit.MINUTES)
        }
        val needsHour = settings.any {
            it.unit == CountdownUnit.HOURS || it.extras.contains(ExtraUnit.HOURS)
        }
        val now = ZonedDateTime.now()
        val clockRebase = clockRebaseAt(context, settings, now)
        val next = when {
            needsMinute -> now.withSecond(0).withNano(0).plusMinutes(1)
                .toInstant().toEpochMilli()
            needsHour -> now.withSecond(0).withNano(0).plusMinutes(5)
                .toInstant().toEpochMilli()
            clockRebase != null -> clockRebase
            else -> midnight(now)
        }
        val pendingIntent = midnightIntent(context)
        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                next,
                pendingIntent
            )
        }
    }

    /**
     * The live seconds clock counts the residual to the event's time of day, so it
     * must re-base when that time passes as well as at midnight. Without a
     * minute/hour tick, the widget would otherwise sit at 00:00:00 until the next
     * daily refresh.
     */
    private fun clockRebaseAt(
        context: Context,
        settings: List<com.untilstudio.until.data.WidgetSettings>,
        now: ZonedDateTime,
    ): Long? {
        val store = CountdownStore(context)
        return settings
            .asSequence()
            .filter { ExtraUnit.SECONDS in it.extras }
            .mapNotNull { widget ->
                widget.countdownId?.let(store::find)
                    ?: sortForDisplay(store.countdowns.value, today()).firstOrNull()
            }
            .filter { countdown -> !countdown.date.isBefore(now.toLocalDate()) }
            .mapNotNull { countdown -> countdown.time }
            .map { time ->
                var candidate = now.toLocalDate().atTime(time).atZone(now.zone)
                if (!candidate.isAfter(now)) candidate = candidate.plusDays(1)
                candidate.plusSeconds(5).toInstant().toEpochMilli()
            }
            .minOrNull()
            ?.let { minOf(it, midnight(now)) }
    }

    private fun midnight(now: ZonedDateTime): Long = now.toLocalDate()
        .plusDays(1)
        .atStartOfDay(now.zone)
        .plusSeconds(15)
        .toInstant()
        .toEpochMilli()

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(midnightIntent(context))
    }

    private fun midnightIntent(context: Context): PendingIntent {
        val intent = Intent(context, CountdownWidgetProvider::class.java)
            .setAction(ACTION_MIDNIGHT)
        return PendingIntent.getBroadcast(
            context,
            4201,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
