package com.untilstudio.until.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.os.SystemClock
import android.text.format.DateFormat
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.RemoteViews
import com.untilstudio.until.MainActivity
import com.untilstudio.until.R
import com.untilstudio.until.data.AffixStyle
import com.untilstudio.until.data.Countdown
import com.untilstudio.until.data.CountdownStore
import com.untilstudio.until.data.CountdownUnit
import com.untilstudio.until.data.ExtraUnit
import com.untilstudio.until.data.ExtrasPlacement
import com.untilstudio.until.data.WidgetAlign
import com.untilstudio.until.data.WidgetBackground
import com.untilstudio.until.data.WidgetDetails
import com.untilstudio.until.data.WidgetSettings
import com.untilstudio.until.data.WidgetStore
import com.untilstudio.until.domain.countdownAmount
import com.untilstudio.until.domain.extraAmount
import com.untilstudio.until.domain.formatExtraValue
import com.untilstudio.until.domain.liveTimeResidualMillis
import com.untilstudio.until.domain.formatCountValue
import com.untilstudio.until.domain.formatWidgetDetails
import com.untilstudio.until.domain.sortForDisplay
import com.untilstudio.until.domain.today
import com.untilstudio.until.domain.unitDescription
import com.untilstudio.until.ui.theme.Tone
import java.time.ZonedDateTime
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
        applyConfirmedPin(context, store, ids)
        ids.forEach { id ->
            manager.updateAppWidget(id, build(context, id, store.get(id)))
        }
    }

    /**
     * Some launchers call the pin success callback without the new widget ID
     * (Pixel launcher does). The callback is still the confirmation signal:
     * bind the newest unconfigured widget once, and never a widget placed after
     * a cancelled sheet.
     */
    private fun applyConfirmedPin(context: Context, store: WidgetStore, ids: IntArray) {
        val pending = store.peekPendingPin() ?: return
        if (!pending.confirmed) return
        val configured = store.ids()
        val freshId = ids.filterNot { configured.contains(it) }.maxOrNull() ?: return
        val preset = pending.countdownId
            ?: sortForDisplay(CountdownStore(context).countdowns.value, today())
                .firstOrNull()?.id
        store.save(freshId, WidgetSettings(countdownId = preset))
        store.clearPendingPin()
    }

    /**
     * Called from the pin success callback, with the ID the launcher just
     * placed. Binding only after confirmation means a cancelled pin sheet can
     * never retarget an unrelated widget placed a moment later.
     */
    fun bindPinned(context: Context, appWidgetId: Int) {
        val store = WidgetStore(context)
        val pending = store.peekPendingPin() ?: return
        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            val preset = pending.countdownId
                ?: sortForDisplay(CountdownStore(context).countdowns.value, today())
                    .firstOrNull()?.id
            store.save(appWidgetId, WidgetSettings(countdownId = preset))
            store.clearPendingPin()
            update(context, appWidgetId)
            return
        }
        // Reference launchers may omit EXTRA_APPWIDGET_ID. Treat the callback
        // as confirmation and let the next update bind one fresh widget.
        store.confirmPendingPin()
        updateAll(context)
    }

    fun update(context: Context, appWidgetId: Int) {
        val manager = AppWidgetManager.getInstance(context)
        val options = runCatching { manager.getAppWidgetOptions(appWidgetId) }.getOrDefault(Bundle())
        val width = options.getInt(
            AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH,
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
        )
        val height = options.getInt(
            AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
        )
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
        val widthDp = options.getInt(
            AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH,
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
        )
        val heightDp = options.getInt(
            AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
        )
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
        val responsive = when (kind) {
            KIND_COMPACT -> 1f
            KIND_SQUARE -> (widthDp / 110f).coerceIn(1f, 1.25f)
            KIND_WIDE -> (widthDp / 250f).coerceIn(1f, 1.45f)
            else -> (widthDp / 250f).coerceIn(1f, 1.25f)
        }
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

        val now = ZonedDateTime.now()
        val countdown = resolveCountdown(context, settings)
        val amount = countdown?.let { countdownAmount(it, settings.unit, now) }
        val past = (amount ?: 0L) < 0
        val isToday = countdown != null && amount == 0L
        val valueText = when {
            amount == null -> "—"
            isToday -> "TODAY"
            else -> formatCountValue(amount, locale)
        }
        val digits = amount?.let { abs(it).toString().length } ?: 1
        val fitDigits = if (isToday) 4 else digits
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
        } ?: "TAP TO CHOOSE"

        val (prefixText, suffixText) = when {
            countdown == null || isToday -> "" to ""
            settings.affix == AffixStyle.UNIT -> "" to unitSuffix(settings.unit, past)
            settings.affix == AffixStyle.NONE -> "" to ""
            settings.affix == AffixStyle.IN -> (if (past) "Since" else "In") to ""
            settings.affix == AffixStyle.D_DAY && settings.unit == CountdownUnit.DAYS ->
                (if (past) "D+" else "D–") to ""
            else -> "" to unitSuffix(settings.unit, past)
        }

        val effectivePlacement = when {
            kind == KIND_SQUARE -> ExtrasPlacement.CORNER
            kind == KIND_WIDE && settings.extrasPlacement == ExtrasPlacement.BELOW ->
                ExtrasPlacement.RIGHT
            kind == KIND_LARGE && settings.extrasPlacement == ExtrasPlacement.CORNER ->
                ExtrasPlacement.RIGHT
            else -> settings.extrasPlacement
        }
        val maxExtras = if (kind == KIND_SQUARE) 1 else 3
        val selectedExtras = settings.extras
            .filter { it.primaryUnit() != settings.unit }
            .sortedBy { it.ordinal }
            .take(maxExtras)
        val hasExtras = selectedExtras.isNotEmpty() && kind != KIND_COMPACT && !past
        val showSideExtras = hasExtras && effectivePlacement == ExtrasPlacement.RIGHT
        val showCornerExtras = hasExtras && effectivePlacement == ExtrasPlacement.CORNER
        val splitFooter = showCornerExtras && kind != KIND_SQUARE
        val showBelowExtras = hasExtras &&
            effectivePlacement == ExtrasPlacement.BELOW &&
            kind == KIND_LARGE
        val staticExtras = selectedExtras
            .filter { it != ExtraUnit.SECONDS }
            .mapNotNull { extra ->
                countdown?.let { c ->
                    extraAmount(c, extra, now)?.let { formatExtraValue(extra, it, locale) }
                }
            }
        val stackText = staticExtras.joinToString("\n")
        val inlineText = staticExtras.joinToString(" · ")
        val showLiveSeconds = hasExtras &&
            selectedExtras.contains(ExtraUnit.SECONDS) &&
            countdown != null &&
            !past

        // A six-digit square count cannot keep the unit in the hero without
        // dropping below the 20 dp floor; the unit joins the eyebrow instead.
        val compactValueUnit = kind == KIND_SQUARE && digits >= 6 && suffixText.isNotEmpty()
        val labelText = if (compactValueUnit) {
            "$titleText · ${suffixText.uppercase(locale)}"
        } else {
            titleText
        }
        val showSuffix = suffixText.isNotEmpty() && !compactValueUnit

        val views = RemoteViews(context.packageName, layout)
        views.setTextViewText(R.id.widget_label, labelText)
        views.setViewVisibility(
            R.id.widget_label,
            if (showTitle && kind != KIND_COMPACT) View.VISIBLE else View.GONE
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
            if (showSuffix) View.VISIBLE else View.GONE
        )

        val accent = resolveAccent(settings.colorKey, countdown, night, ink)
        val countdownTone = countdown?.let { Tone.from(it.colorKey) }
        val hasVisibleAccent = when {
            // A tinted accent on the translucent Frost surface can fall to 3:1.
            settings.background == WidgetBackground.FROST -> false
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
            val squareWithExtras = kind == KIND_SQUARE && hasExtras
            // A 110 dp design-baseline 2x2 cannot hold TODAY + a date; the real
            // 130x220 launcher card can. Hide the date only in the tiny box.
            val hideTodayDetails = isToday && kind == KIND_SQUARE && heightDp < 150
            val detailsVisible = detailsText != null && !squareWithExtras && !hideTodayDetails
            views.setViewVisibility(
                R.id.widget_footer,
                if (detailsVisible || showCornerExtras) View.VISIBLE else View.GONE
            )
            views.setTextViewText(R.id.widget_date, detailsText.orEmpty())
            views.setViewVisibility(
                R.id.widget_date,
                if (detailsVisible) View.VISIBLE else View.GONE
            )
            // When extras are present the date steps up so it outranks them; the
            // default (no extras) stays pixel-identical to v1.1.
            views.setTextColor(
                R.id.widget_date,
                context.getColor(
                    if (settings.background == WidgetBackground.FROST || hasExtras) {
                        R.color.widget_muted
                    } else {
                        R.color.widget_faint
                    }
                )
            )
            views.setViewVisibility(
                R.id.widget_footer_spacer,
                if (splitFooter) View.VISIBLE else View.GONE
            )

            views.setViewVisibility(
                R.id.widget_extras_side,
                if (showSideExtras) View.VISIBLE else View.GONE
            )
            views.setTextViewText(R.id.widget_extras_side_text, stackText)
            views.setViewVisibility(
                R.id.widget_extras_side_text,
                if (showSideExtras && stackText.isNotEmpty()) View.VISIBLE else View.GONE
            )
            views.setViewVisibility(
                R.id.widget_extras_side_clock,
                if (showSideExtras && showLiveSeconds) View.VISIBLE else View.GONE
            )

            views.setViewVisibility(
                R.id.widget_extras_bottom,
                if (showCornerExtras) View.VISIBLE else View.GONE
            )
            views.setTextViewText(R.id.widget_extras_bottom_text, inlineText)
            views.setViewVisibility(
                R.id.widget_extras_bottom_text,
                if (showCornerExtras && inlineText.isNotEmpty()) View.VISIBLE else View.GONE
            )
            views.setViewVisibility(
                R.id.widget_extras_bottom_separator,
                if (showCornerExtras && inlineText.isNotEmpty() && showLiveSeconds) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            )
            views.setViewVisibility(
                R.id.widget_extras_bottom_clock,
                if (showCornerExtras && showLiveSeconds) View.VISIBLE else View.GONE
            )

            if (kind == KIND_LARGE) {
                views.setViewVisibility(
                    R.id.widget_extras_below,
                    if (showBelowExtras) View.VISIBLE else View.GONE
                )
                views.setTextViewText(R.id.widget_extras_below_text, inlineText)
                views.setViewVisibility(
                    R.id.widget_extras_below_text,
                    if (showBelowExtras && inlineText.isNotEmpty()) View.VISIBLE else View.GONE
                )
                views.setViewVisibility(
                    R.id.widget_extras_below_separator,
                    if (showBelowExtras && inlineText.isNotEmpty() && showLiveSeconds) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                )
                views.setViewVisibility(
                    R.id.widget_extras_below_clock,
                    if (showBelowExtras && showLiveSeconds) View.VISIBLE else View.GONE
                )
            }

            val clockBase = if (showLiveSeconds && countdown != null) {
                SystemClock.elapsedRealtime() + liveTimeResidualMillis(countdown, now)
            } else {
                0L
            }
            val clockIds = buildList {
                add(R.id.widget_extras_side_clock)
                add(R.id.widget_extras_bottom_clock)
                if (kind == KIND_LARGE) add(R.id.widget_extras_below_clock)
            }
            clockIds.forEach { clockId ->
                views.setChronometer(clockId, clockBase, "%s", showLiveSeconds)
                views.setChronometerCountDown(clockId, true)
            }

            val extrasTextSize = when {
                showCornerExtras -> 11f
                kind == KIND_SQUARE -> 11f
                else -> (11f * responsive.coerceAtMost(1.2f)).coerceAtMost(13f)
            }
            listOf(
                R.id.widget_extras_side_text,
                R.id.widget_extras_bottom_text,
                R.id.widget_extras_side_clock,
                R.id.widget_extras_bottom_clock,
            ).forEach { textId ->
                views.setTextViewTextSize(
                    textId,
                    TypedValue.COMPLEX_UNIT_DIP,
                    extrasTextSize
                )
            }
            if (kind == KIND_LARGE) {
                listOf(
                    R.id.widget_extras_below_text,
                    R.id.widget_extras_below_clock,
                ).forEach { textId ->
                    views.setTextViewTextSize(
                        textId,
                        TypedValue.COMPLEX_UNIT_DIP,
                        extrasTextSize
                    )
                }
            }
            if (settings.background == WidgetBackground.FROST) {
                // Faint text on a translucent surface is below 4.5:1 over a dark
                // wallpaper; use muted for every secondary line on Frost.
                val frostSecondary = context.getColor(R.color.widget_muted)
                listOf(
                    R.id.widget_extras_side_text,
                    R.id.widget_extras_side_clock,
                    R.id.widget_extras_bottom_text,
                    R.id.widget_extras_bottom_clock,
                    R.id.widget_date,
                ).forEach { views.setTextColor(it, frostSecondary) }
                if (kind == KIND_LARGE) {
                    views.setTextColor(R.id.widget_extras_below_text, frostSecondary)
                    views.setTextColor(R.id.widget_extras_below_clock, frostSecondary)
                }
            } else if (kind == KIND_SQUARE && hasExtras) {
                // On 2x2 the extras line is the only secondary line, so it can
                // carry the date's old weight instead of dropping to faint.
                val squareExtrasColor = context.getColor(R.color.widget_muted)
                views.setTextColor(R.id.widget_extras_bottom_text, squareExtrasColor)
                views.setTextColor(R.id.widget_extras_bottom_clock, squareExtrasColor)
            }
        }

        val compactWide = kind == KIND_COMPACT && widthDp >= 200
        val valueBase = when {
            compactWide -> 24f
            kind == KIND_COMPACT -> if (heightDp < 70) 24f else 36f
            kind == KIND_SQUARE -> 25f
            kind == KIND_WIDE -> 50f
            else -> 58f
        }
        val labelBase = when {
            compactWide -> 11f
            kind == KIND_COMPACT -> 11f
            kind == KIND_SQUARE -> 11f
            kind == KIND_WIDE -> 11f
            else -> 12f
        }
        val fit = when {
            fitDigits <= 3 -> 1f
            fitDigits == 4 -> 0.8f
            else -> 0.7f
        }
        val hasAffix = prefixText.isNotEmpty() || showSuffix
        val affixFit = if (hasAffix) 0.95f else 1f
        val scale = settings.scale.factor
        val rawValueSize = valueBase * scale * fit * affixFit * responsive
        val valueSize = when {
            isToday && kind == KIND_SQUARE -> rawValueSize.coerceAtMost(if (widthDp < 120) 16f else 20f)
            kind == KIND_SQUARE && digits >= 5 -> rawValueSize.coerceAtLeast(20f)
            else -> rawValueSize
        }
        views.setTextViewTextSize(
            R.id.widget_value,
            TypedValue.COMPLEX_UNIT_DIP,
            valueSize
        )
        views.setTextViewTextSize(
            R.id.widget_prefix,
            TypedValue.COMPLEX_UNIT_DIP,
            (valueSize * 0.36f).coerceIn(11f, 24f)
        )
        val suffixSize = (valueSize * 0.30f).coerceIn(11f, 20f)
        views.setTextViewTextSize(
            R.id.widget_suffix,
            TypedValue.COMPLEX_UNIT_DIP,
            suffixSize
        )
        views.setTextViewTextSize(
            R.id.widget_label,
            TypedValue.COMPLEX_UNIT_DIP,
            (labelBase * scale * responsive.coerceAtMost(1.2f)).coerceIn(11f, 16f)
        )
        if (kind != KIND_COMPACT) {
            views.setTextViewTextSize(
                R.id.widget_date,
                TypedValue.COMPLEX_UNIT_DIP,
                if (showCornerExtras || kind == KIND_SQUARE) {
                    11f
                } else {
                    (11f * scale.coerceAtMost(1.12f) * responsive.coerceAtMost(1.2f))
                        .coerceIn(11f, 13f)
                }
            )
        }

        val gravity = when (settings.align) {
            WidgetAlign.START -> Gravity.START
            WidgetAlign.CENTER -> Gravity.CENTER_HORIZONTAL
            WidgetAlign.END -> Gravity.END
        }
        if (kind != KIND_COMPACT) {
            views.setInt(R.id.widget_label, "setGravity", gravity)
            views.setInt(
                R.id.widget_primary_row,
                "setGravity",
                gravity or Gravity.CENTER_VERTICAL
            )
            views.setInt(
                R.id.widget_value_row,
                "setGravity",
                gravity or Gravity.CENTER_VERTICAL
            )
            views.setInt(R.id.widget_date, "setGravity", gravity)
            views.setInt(
                R.id.widget_footer,
                "setGravity",
                (if (splitFooter) Gravity.START else gravity) or Gravity.CENTER_VERTICAL
            )
            if (kind == KIND_LARGE) {
                views.setInt(
                    R.id.widget_extras_below,
                    "setGravity",
                    gravity or Gravity.CENTER_VERTICAL
                )
            }
        } else {
            views.setInt(R.id.widget_container, "setGravity", Gravity.CENTER_VERTICAL)
        }

        val background = when (settings.background) {
            WidgetBackground.TRANSPARENT -> 0
            WidgetBackground.FROST -> R.drawable.widget_bg_frost
            WidgetBackground.PAPER -> R.drawable.widget_bg_paper
        }
        views.setInt(R.id.widget_root, "setBackgroundResource", background)

        val tapIntent = if (countdown == null) {
            Intent(context, WidgetConfigActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
        } else {
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_COUNTDOWN_ID, countdown.id)
            }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

        val description = if (countdown != null && amount != null && isToday) {
            "${countdown.title}, today. Tap to open Until."
        } else if (countdown != null && amount != null) {
            "${countdown.title}, ${unitDescription(amount, settings.unit)}. Tap to open Until."
        } else {
            "Countdown widget. Tap to choose a countdown."
        }
        views.setContentDescription(R.id.widget_root, description)

        return views
    }

    private fun unitSuffix(unit: CountdownUnit, past: Boolean): String =
        if (past) "${unit.suffix} since" else unit.suffix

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

    private fun kindFor(widthDp: Int, heightDp: Int): Int =
        WidgetGeometry.kindFor(widthDp, heightDp)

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
