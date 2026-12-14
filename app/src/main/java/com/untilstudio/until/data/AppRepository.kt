package com.untilstudio.until.data

import android.content.Context
import com.untilstudio.until.widget.WidgetRenderer
import com.untilstudio.until.widget.WidgetScheduler
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate
import java.time.LocalTime

class AppRepository(private val context: Context) {

    private val store = CountdownStore(context)
    val countdowns: StateFlow<List<Countdown>> = store.countdowns

    fun find(id: String?): Countdown? = store.find(id)

    fun save(
        id: String?,
        title: String,
        date: LocalDate,
        time: LocalTime?,
        colorKey: String,
    ): Countdown {
        val trimmed = title.trim()
        val existing = store.find(id)
        val countdown = Countdown(
            id = existing?.id ?: id ?: java.util.UUID.randomUUID().toString(),
            title = trimmed,
            date = date,
            time = time,
            colorKey = colorKey,
        )
        if (existing == null) store.add(countdown) else store.update(countdown)
        refreshWidgets()
        return countdown
    }

    fun delete(id: String) {
        store.delete(id)
        refreshWidgets()
    }

    private fun refreshWidgets() {
        WidgetRenderer.updateAll(context)
        WidgetScheduler.schedule(context)
    }
}
