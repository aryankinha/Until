package com.untilstudio.until.data

import android.content.Context
import org.json.JSONObject

/** Settings for each placed widget, keyed by appWidgetId. */
class WidgetStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun get(id: Int): WidgetSettings {
        val raw = prefs.getString(KEY_WIDGETS, null) ?: return WidgetSettings()
        return runCatching {
            val o = JSONObject(raw).optJSONObject(id.toString()) ?: return WidgetSettings()
            WidgetSettings(
                countdownId = o.optString("countdown").takeIf { it.isNotBlank() && it != "null" },
                background = if (o.has("background")) {
                    WidgetBackground.from(o.optString("background"))
                } else {
                    WidgetBackground.FROST
                },
                align = WidgetAlign.from(o.optString("align")),
                scale = WidgetScale.from(o.optString("scale")),
                colorKey = o.optString("color", "auto"),
                showTitle = o.optBoolean("show_title", true),
                unit = CountdownUnit.from(o.optString("unit")),
                affix = AffixStyle.from(o.optString("affix")),
                details = WidgetDetails.from(o.optString("details")),
                extras = o.optString("extras")
                    .split(',')
                    .mapNotNull { ExtraUnit.from(it) }
                    .toSet(),
                extrasPlacement = ExtrasPlacement.from(
                    o.optString("extras_placement")
                ),
            )
        }.getOrDefault(WidgetSettings())
    }

    fun save(id: Int, settings: WidgetSettings) {
        val all = readAll()
        all.put(
            id.toString(),
            JSONObject()
                .put("countdown", settings.countdownId ?: JSONObject.NULL)
                .put("background", settings.background.key)
                .put("align", settings.align.key)
                .put("scale", settings.scale.key)
                .put("color", settings.colorKey)
                .put("show_title", settings.showTitle)
                .put("unit", settings.unit.key)
                .put("affix", settings.affix.key)
                .put("details", settings.details.key)
                .put("extras", settings.extras.joinToString(",") { it.key })
                .put("extras_placement", settings.extrasPlacement.key)
        )
        prefs.edit().putString(KEY_WIDGETS, all.toString()).apply()
    }

    fun delete(id: Int) {
        val all = readAll()
        if (all.has(id.toString())) {
            all.remove(id.toString())
            prefs.edit().putString(KEY_WIDGETS, all.toString()).apply()
        }
    }

    fun ids(): Set<Int> = readAll().keys().asSequence().mapNotNull { it.toIntOrNull() }.toSet()

    /** How many placed widgets point at this countdown. */
    fun countBoundTo(countdownId: String): Int =
        ids().count { get(it).countdownId == countdownId }

    /** The countdown chosen in the app when the user asked to pin a widget. */
    data class PendingPin(val countdownId: String?, val confirmed: Boolean = false)

    fun setPendingPin(countdownId: String?) {
        prefs.edit()
            .putString(KEY_PENDING_PIN, countdownId ?: "")
            .putLong(KEY_PENDING_PIN_AT, System.currentTimeMillis())
            .putBoolean(KEY_PENDING_PIN_CONFIRMED, false)
            .apply()
    }

    /** The launcher confirmed placement; allow one fresh widget to bind. */
    fun confirmPendingPin() {
        if (!prefs.contains(KEY_PENDING_PIN)) return
        prefs.edit()
            .putBoolean(KEY_PENDING_PIN_CONFIRMED, true)
            .putLong(KEY_PENDING_PIN_AT, System.currentTimeMillis())
            .apply()
    }

    fun peekPendingPin(): PendingPin? {
        if (!prefs.contains(KEY_PENDING_PIN)) return null
        val at = prefs.getLong(KEY_PENDING_PIN_AT, 0L)
        if (System.currentTimeMillis() - at > PENDING_PIN_TTL_MS) {
            clearPendingPin()
            return null
        }
        val raw = prefs.getString(KEY_PENDING_PIN, "") ?: ""
        return PendingPin(
            raw.ifBlank { null },
            prefs.getBoolean(KEY_PENDING_PIN_CONFIRMED, false),
        )
    }

    fun clearPendingPin() {
        prefs.edit()
            .remove(KEY_PENDING_PIN)
            .remove(KEY_PENDING_PIN_AT)
            .remove(KEY_PENDING_PIN_CONFIRMED)
            .apply()
    }

    private fun readAll(): JSONObject {
        val raw = prefs.getString(KEY_WIDGETS, null) ?: return JSONObject()
        return runCatching { JSONObject(raw) }.getOrDefault(JSONObject())
    }

    companion object {
        private const val PREFS = "until_widgets"
        private const val KEY_WIDGETS = "widgets"
        private const val KEY_PENDING_PIN = "pending_pin"
        private const val KEY_PENDING_PIN_AT = "pending_pin_at"
        private const val KEY_PENDING_PIN_CONFIRMED = "pending_pin_confirmed"
        private const val PENDING_PIN_TTL_MS = 120_000L
    }
}
