package com.aryankinha.until.data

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
    START("start", "Left"),
    CENTER("center", "Center"),
    END("end", "Right");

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
