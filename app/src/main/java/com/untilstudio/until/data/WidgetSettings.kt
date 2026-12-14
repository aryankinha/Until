package com.untilstudio.until.data

enum class WidgetBackground(val key: String, val label: String) {
    TRANSPARENT("transparent", "None"),
    FROST("frost", "Frost"),
    PAPER("paper", "Paper");

    companion object {
        fun from(key: String?): WidgetBackground =
            entries.firstOrNull { it.key == key } ?: TRANSPARENT
    }
}

enum class WidgetAlign(val key: String, val label: String) {
    START("start", "Start"),
    CENTER("center", "Center"),
    END("end", "End");

    companion object {
        fun from(key: String?): WidgetAlign = entries.firstOrNull { it.key == key } ?: START
    }
}

enum class WidgetScale(val key: String, val label: String, val factor: Float) {
    SMALL("small", "S", 0.9f),
    MEDIUM("medium", "M", 1f),
    LARGE("large", "L", 1.10f);

    companion object {
        fun from(key: String?): WidgetScale = entries.firstOrNull { it.key == key } ?: MEDIUM
    }
}

data class WidgetSettings(
    val countdownId: String? = null,
    val background: WidgetBackground = WidgetBackground.FROST,
    val align: WidgetAlign = WidgetAlign.START,
    val scale: WidgetScale = WidgetScale.MEDIUM,
    /** "auto" uses the event accent; otherwise a fixed tone. */
    val colorKey: String = "auto",
    val showTitle: Boolean = true,
    val unit: CountdownUnit = CountdownUnit.DAYS,
    val affix: AffixStyle = AffixStyle.UNIT,
    val details: WidgetDetails = WidgetDetails.DATE,
    val extras: Set<ExtraUnit> = emptySet(),
    val extrasPlacement: ExtrasPlacement = ExtrasPlacement.RIGHT,
)

/** Three starting points in the widget configurator. They set composition only;
 * countdown, unit, background, alignment, scale, colour and placement are kept. */
enum class WidgetPreset(val key: String, val label: String) {
    NUMBER("number", "Number"),
    LABEL("label", "Label"),
    DATE("date", "Date"),
}

fun WidgetSettings.applyPreset(preset: WidgetPreset): WidgetSettings = when (preset) {
    WidgetPreset.NUMBER -> copy(
        showTitle = false,
        affix = AffixStyle.NONE,
        details = WidgetDetails.NONE,
        extras = emptySet(),
    )
    WidgetPreset.LABEL -> copy(
        showTitle = true,
        affix = AffixStyle.UNIT,
        details = WidgetDetails.NONE,
        extras = emptySet(),
    )
    WidgetPreset.DATE -> copy(
        showTitle = true,
        affix = AffixStyle.UNIT,
        details = WidgetDetails.DATE,
        extras = emptySet(),
    )
}

fun WidgetSettings.matchesPreset(preset: WidgetPreset): Boolean = when (preset) {
    WidgetPreset.NUMBER -> !showTitle && affix == AffixStyle.NONE &&
        details == WidgetDetails.NONE && extras.isEmpty()
    WidgetPreset.LABEL -> showTitle && affix == AffixStyle.UNIT &&
        details == WidgetDetails.NONE && extras.isEmpty()
    WidgetPreset.DATE -> showTitle && affix == AffixStyle.UNIT &&
        details == WidgetDetails.DATE && extras.isEmpty()
}
