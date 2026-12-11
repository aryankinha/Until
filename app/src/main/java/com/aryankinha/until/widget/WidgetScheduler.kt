package com.aryankinha.until.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.aryankinha.until.data.CountdownUnit
import com.aryankinha.until.data.WidgetStore
import java.time.ZonedDateTime

/**
 * A countdown only changes at local midnight. An inexact, allow-while-idle alarm
 * is enough and needs no exact-alarm permission; manifest date/time broadcasts
 * plus a fresh render on every app launch make missed updates self-heal.
 */
object WidgetScheduler {

    const val ACTION_MIDNIGHT = "com.aryankinha.until.widget.MIDNIGHT"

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
        val units = ids.map { store.get(it).unit }
        val now = ZonedDateTime.now()
        val next = when {
            units.any { it == CountdownUnit.MINUTES } ->
                now.withSecond(0).withNano(0).plusMinutes(1)
            units.any { it == CountdownUnit.HOURS } ->
                now.withSecond(0).withNano(0).plusMinutes(5)
            else -> now.toLocalDate()
                .plusDays(1)
                .atStartOfDay(now.zone)
                .plusSeconds(15)
        }
        val pendingIntent = midnightIntent(context)
        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                next.toInstant().toEpochMilli(),
                pendingIntent
            )
        }
    }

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
