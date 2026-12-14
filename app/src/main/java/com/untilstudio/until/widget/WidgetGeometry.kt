package com.untilstudio.until.widget

/** Pure size classification so the widget layout choice is unit-testable. */
internal object WidgetGeometry {
    const val COMPACT = 0
    const val SQUARE = 1
    const val WIDE = 2
    const val LARGE = 3

    fun kindFor(widthDp: Int, heightDp: Int): Int {
        val w = if (widthDp <= 0) 250 else widthDp
        val h = if (heightDp <= 0) 110 else heightDp
        return when {
            h < 90 -> COMPACT
            // A real 2×1 on a 5×4 launcher is ~130×102. Treat the short strip
            // as compact; a 2×2 is ~130×220 and stays square.
            w < 200 && h < 150 -> COMPACT
            w < 200 -> SQUARE
            h < w * 0.85f -> WIDE
            else -> LARGE
        }
    }
}
