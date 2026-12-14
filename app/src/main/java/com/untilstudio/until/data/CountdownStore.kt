package com.untilstudio.until.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime

/**
 * Local-only persistence. A single JSON array in SharedPreferences is more than
 * enough for a personal list of countdowns, and keeps the app dependency-free.
 */
class CountdownStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private val _countdowns = MutableStateFlow(load())
    val countdowns: StateFlow<List<Countdown>> = _countdowns.asStateFlow()

    fun find(id: String?): Countdown? = _countdowns.value.firstOrNull { it.id == id }

    fun add(countdown: Countdown): Countdown {
        write(_countdowns.value + countdown)
        return countdown
    }

    fun update(countdown: Countdown) {
        write(_countdowns.value.map { if (it.id == countdown.id) countdown else it })
    }

    fun delete(id: String) {
        write(_countdowns.value.filterNot { it.id == id })
    }

    private fun write(items: List<Countdown>) {
        val array = JSONArray()
        items.forEach { c ->
            array.put(
                JSONObject()
                    .put("id", c.id)
                    .put("title", c.title)
                    .put("date", c.date.toString())
                    .put("time", c.time?.toString() ?: JSONObject.NULL)
                    .put("color", c.colorKey)
            )
        }
        prefs.edit().putString(KEY_COUNTDOWNS, array.toString()).apply()
        _countdowns.value = items
    }

    private fun load(): List<Countdown> {
        val raw = prefs.getString(KEY_COUNTDOWNS, null) ?: return emptyList()
        val array = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                // One malformed row must not erase every other countdown.
                val row = runCatching {
                    val o = array.getJSONObject(i)
                    Countdown(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        date = LocalDate.parse(o.optString("date")),
                        time = o.optString("time")
                            .takeIf { it.isNotBlank() && it != "null" }
                            ?.let(LocalTime::parse),
                        colorKey = o.optString("color", "ink"),
                    )
                }.getOrNull()
                row?.let(::add)
            }
        }
    }

    companion object {
        private const val PREFS = "until"
        private const val KEY_COUNTDOWNS = "countdowns"
    }
}
