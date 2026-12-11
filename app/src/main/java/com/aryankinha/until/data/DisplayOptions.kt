package com.aryankinha.until.data

/** What the large numeral counts. */
enum class CountdownUnit(val key: String, val label: String, val suffix: String) {
    DAYS("days", "Days", "d"),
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
