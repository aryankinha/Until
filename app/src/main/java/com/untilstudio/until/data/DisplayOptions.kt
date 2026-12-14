package com.untilstudio.until.data

/** What the large numeral counts. */
enum class CountdownUnit(val key: String, val label: String, val suffix: String) {
    DAYS("days", "Days", "d"),
    WEEKS("weeks", "Weeks", "w"),
    HOURS("hours", "Hours", "h"),
    MINUTES("minutes", "Minutes", "min"),
    MONTHS("months", "Months", "mo");

    companion object {
        fun from(key: String?): CountdownUnit =
            entries.firstOrNull { it.key == key } ?: DAYS
    }
}

/** What sits beside the numeral instead of a permanent "D–". */
enum class AffixStyle(val key: String, val label: String) {
    UNIT("unit", "Unit"),
    NONE("none", "None"),
    IN("in", "In"),
    D_DAY("dday", "D–");

    companion object {
        fun from(key: String?): AffixStyle =
            entries.firstOrNull { it.key == key } ?: UNIT
    }
}

/** The optional small line under the numeral. */
enum class WidgetDetails(val key: String, val label: String) {
    NONE("none", "None"),
    DATE("date", "Date"),
    MONTH("month", "Month"),
    TIME("time", "Time"),
    DATE_TIME("datetime", "Date + time");

    companion object {
        fun from(key: String?): WidgetDetails =
            entries.firstOrNull { it.key == key } ?: DATE
    }
}

/** Optional secondary metrics shown in a compact cluster. */
enum class ExtraUnit(
    val key: String,
    val label: String,
    val suffix: String,
    val letter: String,
) {
    WEEKS("weeks", "Weeks", "w", "W"),
    DAYS("days", "Days", "d", "D"),
    HOURS("hours", "Hours", "h", "H"),
    MINUTES("minutes", "Minutes", "min", "M"),
    SECONDS("seconds", "Seconds", "s", "S");

    fun primaryUnit(): CountdownUnit? = when (this) {
        WEEKS -> CountdownUnit.WEEKS
        DAYS -> CountdownUnit.DAYS
        HOURS -> CountdownUnit.HOURS
        MINUTES -> CountdownUnit.MINUTES
        SECONDS -> null
    }

    companion object {
        fun from(key: String?): ExtraUnit? = entries.firstOrNull { it.key == key }
    }
}

enum class ExtrasPlacement(val key: String, val label: String) {
    RIGHT("right", "Right"),
    BELOW("below", "Below"),
    CORNER("corner", "Corner");

    companion object {
        fun from(key: String?): ExtrasPlacement =
            entries.firstOrNull { it.key == key } ?: RIGHT
    }
}
