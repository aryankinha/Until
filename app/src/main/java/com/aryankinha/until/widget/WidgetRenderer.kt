package com.aryankinha.until.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.text.format.DateFormat
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.RemoteViews
import com.aryankinha.until.MainActivity
import com.aryankinha.until.R
import com.aryankinha.until.data.AffixStyle
import com.aryankinha.until.data.Countdown
import com.aryankinha.until.data.CountdownStore
import com.aryankinha.until.data.CountdownUnit
import com.aryankinha.until.data.WidgetAlign
import com.aryankinha.until.data.WidgetBackground
import com.aryankinha.until.data.WidgetDetails
import com.aryankinha.until.data.WidgetSettings
import com.aryankinha.until.data.WidgetStore
import com.aryankinha.until.domain.countdownAmount
import com.aryankinha.until.domain.formatCountValue
import com.aryankinha.until.domain.formatWidgetDetails
import com.aryankinha.until.domain.sortForDisplay
import com.aryankinha.until.domain.today
import com.aryankinha.until.domain.unitDescription
import com.aryankinha.until.ui.theme.Tone
import java.util.Locale
import kotlin.math.abs

/**
 * Single source of truth for what a widget shows. Everything is derived from the
 * stored event data at render time, so a missed alarm is self-healing.
 */
object WidgetRenderer {

    private const val KIND_COMPACT = 0
    private const val KIND_SQUARE = 1
    private const val KIND_WIDE = 2
    private const val KIND_LARGE = 3

    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(
            ComponentName(context, CountdownWidgetProvider::class.java)
        )
        if (ids.isEmpty()) return
        val store = WidgetStore(context)
        applyPendingPin(context, store, ids)
        ids.forEach { id ->
            manager.updateAppWidget(id, build(context, id, store.get(id)))
        }
    }

    /**
     * A pinned widget is created asynchronously by the launcher, and the pin
     * flow does not run the configuration screen. Match the countdown that was
     * on screen to any newly placed, unconfigured widget.
     */
    private fun applyPendingPin(context: Context, store: WidgetStore, ids: IntArray) {
        val pending = store.peekPendingPin() ?: return
        val configured = store.ids()
        val fresh = ids.filterNot { configured.contains(it) }
        if (fresh.isEmpty()) return
        val preset = pending.countdownId
            ?: sortForDisplay(CountdownStore(context).countdowns.value, today())
                .firstOrNull()?.id
        fresh.forEach { id ->
            store.save(id, WidgetSettings(countdownId = preset))
        }
        store.clearPendingPin()
    }

    fun update(context: Context, appWidgetId: Int) {
        val manager = AppWidgetManager.getInstance(context)
        val options = runCatching { manager.getAppWidgetOptions(appWidgetId) }.getOrDefault(Bundle())
        val width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
        val height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
        update(context, appWidgetId, width, height)
    }

    fun update(context: Context, appWidgetId: Int, widthDp: Int, heightDp: Int) {
        val manager = AppWidgetManager.getInstance(context)
        manager.updateAppWidget(
            appWidgetId,
            build(context, WidgetStore(context).get(appWidgetId), widthDp, heightDp, appWidgetId)
        )
    }

    fun build(context: Context, appWidgetId: Int, settings: WidgetSettings): RemoteViews {
        val options = runCatching {
            AppWidgetManager.getInstance(context).getAppWidgetOptions(appWidgetId)
        }.getOrDefault(Bundle())
        val widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
        val heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
        return build(context, settings, widthDp, heightDp, appWidgetId)
    }

    fun build(
        context: Context,
        settings: WidgetSettings,
        widthDp: Int,
        heightDp: Int,
        appWidgetId: Int,
    ): RemoteViews {
        val kind = kindFor(widthDp, heightDp)
        val layout = when (kind) {
            KIND_COMPACT -> R.layout.widget_compact
            KIND_SQUARE -> R.layout.widget_square
            KIND_WIDE -> R.layout.widget_wide
            else -> R.layout.widget_large
        }
        val night = context.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        val ink = if (night) 0xFFF3F2ED.toInt() else 0xFF171714.toInt()
        val locale = Locale.getDefault()
        val is24Hour = DateFormat.is24HourFormat(context)

        val countdown = resolveCountdown(context, settings)
        val amount = countdown?.let { countdownAmount(it, settings.unit) }
        val past = (amount ?: 0L) < 0
        val valueText = amount?.let { formatCountValue(it, locale) } ?: "—"
        val titleText = countdown?.title?.uppercase(locale) ?: "UNTIL"
        val showTitle = settings.showTitle || countdown == null
        val detailsText = countdown?.let {
            formatWidgetDetails(
                it,
                settings.details,
                locale,
                is24Hour,
                shortDate = kind == KIND_SQUARE,
            )
        }

        val (prefixText, suffixText) = when {
            countdown == null -> "" to ""
            settings.affix == AffixStyle.UNIT -> "" to unitSuffix(settings.unit, past)
            settings.affix == AffixStyle.NONE -> "" to ""
            settings.affix == AffixStyle.IN -> (if (past) "Since" else "In") to ""
            settings.affix == AffixStyle.D_DAY && settings.unit == CountdownUnit.DAYS ->
                (if (past) "D+" else "D–") to ""
            else -> "" to unitSuffix(settings.unit, past)
        }

        val views = RemoteViews(context.packageName, layout)
        views.setTextViewText(R.id.widget_label, titleText)
        views.setViewVisibility(
            R.id.widget_label,
            if (showTitle) View.VISIBLE else View.GONE
        )
        views.setTextViewText(R.id.widget_value, valueText)
        views.setTextViewText(R.id.widget_prefix, prefixText)
        views.setViewVisibility(
            R.id.widget_prefix,
            if (prefixText.isEmpty()) View.GONE else View.VISIBLE
        )
        views.setTextViewText(R.id.widget_suffix, suffixText)
        views.setViewVisibility(
            R.id.widget_suffix,
            if (suffixText.isEmpty()) View.GONE else View.VISIBLE
        )

        val accent = resolveAccent(settings.colorKey, countdown, night, ink)
        val countdownTone = countdown?.let { Tone.from(it.colorKey) }
        val hasVisibleAccent = when {
            settings.colorKey == "auto" -> countdownTone != null && countdownTone != Tone.Ink
            settings.colorKey == "ink" || settings.colorKey == "paper" -> false
            else -> true
        }
        if (hasVisibleAccent) {
            if (prefixText.isNotEmpty()) {
                views.setTextColor(R.id.widget_prefix, accent)
            } else if (suffixText.isNotEmpty()) {
                views.setTextColor(R.id.widget_suffix, accent)
            }
        }

        if (kind != KIND_COMPACT) {
            val detailsVisible = detailsText != null
            views.setTextViewText(R.id.widget_date, detailsText.orEmpty())
            views.setViewVisibility(
                R.id.widget_date,
                if (detailsVisible) View.VISIBLE else View.GONE
            )
        }

        val compactWide = kind == KIND_COMPACT && widthDp >= 200
        val valueBase = when {
            compactWide -> 24f
            kind == KIND_COMPACT -> 16f
            kind == KIND_SQUARE -> 25f
            kind == KIND_WIDE -> 50f
            else -> 58f
        }
        val labelBase = when {
            compactWide -> 10f
            kind == KIND_COMPACT -> 8.5f
            kind == KIND_SQUARE -> 10f
            kind == KIND_WIDE -> 11f
            else -> 12f
        }
        val digits = amount?.let { abs(it).toString().length } ?: 1
        val fit = when {
            digits <= 3 -> 1f
            digits == 4 -> 0.8f
            else -> 0.7f
        }
        val hasAffix = prefixText.isNotEmpty() || suffixText.isNotEmpty()
        val affixFit = if (hasAffix) 0.95f else 1f
        val scale = settings.scale.factor
        val valueSize = valueBase * scale * fit * affixFit
        views.setTextViewTextSize(
            R.id.widget_value,
            TypedValue.COMPLEX_UNIT_DIP,
            valueSize
        )
        views.setTextViewTextSize(
            R.id.widget_prefix,
            TypedValue.COMPLEX_UNIT_DIP,
            valueSize * 0.42f
        )
        val suffixSize = when (kind) {
            KIND_COMPACT -> (valueSize * 0.32f).coerceAtLeast(7.5f)
            KIND_SQUARE -> (valueSize * 0.32f).coerceAtLeast(9.5f)
            KIND_WIDE -> (valueSize * 0.32f).coerceAtLeast(11f)
            else -> (valueSize * 0.32f).coerceAtLeast(12f)
        }
        views.setTextViewTextSize(
            R.id.widget_suffix,
            TypedValue.COMPLEX_UNIT_DIP,
            suffixSize
        )
        views.setTextViewTextSize(
            R.id.widget_label,
            TypedValue.COMPLEX_UNIT_DIP,
            (labelBase * scale).coerceAtMost(labelBase + 2f)
        )
        if (kind != KIND_COMPACT) {
            views.setTextViewTextSize(
                R.id.widget_date,
                TypedValue.COMPLEX_UNIT_DIP,
                (if (kind == KIND_SQUARE) 9.5f else 10f) * scale
                    .coerceAtMost(1.12f)
            )
        }

        val gravity = when (settings.align) {
            WidgetAlign.START -> Gravity.START
            WidgetAlign.CENTER -> Gravity.CENTER_HORIZONTAL
            WidgetAlign.END -> Gravity.END
        }
        if (kind != KIND_COMPACT) {
            views.setInt(R.id.widget_label, "setGravity", gravity)
            views.setInt(R.id.widget_value_row, "setGravity", gravity)
            views.setInt(R.id.widget_date, "setGravity", gravity)
        } else {
            views.setInt(R.id.widget_container, "setGravity", Gravity.CENTER_VERTICAL)
        }

        val background = when (settings.background) {
            WidgetBackground.TRANSPARENT -> 0
            WidgetBackground.FROST -> R.drawable.widget_bg_frost
            WidgetBackground.PAPER -> R.drawable.widget_bg_paper
        }
        views.setInt(R.id.widget_root, "setBackgroundResource", background)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            countdown?.let { putExtra(MainActivity.EXTRA_COUNTDOWN_ID, it.id) }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

        val description = if (countdown != null && amount != null) {
            "${countdown.title}, ${unitDescription(amount, settings.unit)}. Tap to open Until."
        } else {
            "Countdown widget. Tap to add a countdown."
        }
        views.setContentDescription(R.id.widget_root, description)

        return views
    }

    private fun unitSuffix(unit: CountdownUnit, past: Boolean): String =
        if (past) "${unit.suffix} ago" else unit.suffix

    private fun resolveCountdown(context: Context, settings: WidgetSettings): Countdown? {
        val store = CountdownStore(context)
        val id = settings.countdownId ?: return sortForDisplay(
            store.countdowns.value,
            today()
        ).firstOrNull()
        // A widget explicitly bound to an event must not silently adopt another
        // event if that one is deleted; it shows its empty state until reconfigured.
        return store.find(id)
    }

    private fun kindFor(widthDp: Int, heightDp: Int): Int {
        val w = if (widthDp <= 0) 250 else widthDp
        val h = if (heightDp <= 0) 110 else heightDp
        return when {
            h < 90 -> KIND_COMPACT
            w < 200 -> KIND_SQUARE
            h < 170 -> KIND_WIDE
            else -> KIND_LARGE
        }
    }

    private fun resolveAccent(
        key: String,
        countdown: Countdown?,
        night: Boolean,
        fallback: Int,
    ): Int = when (key) {
        // Auto gently follows the event's own accent.
        "auto" -> countdown?.let { Tone.from(it.colorKey).color(night).toArgb() } ?: fallback
        // Paper was an older option; keep old widgets readable.
        "paper" -> fallback
        else -> Tone.from(key).color(night).toArgb()
    }

    private fun androidx.compose.ui.graphics.Color.toArgb(): Int = Color.argb(
        (alpha * 255).toInt(),
        (red * 255).toInt(),
        (green * 255).toInt(),
        (blue * 255).toInt()
    )
}
