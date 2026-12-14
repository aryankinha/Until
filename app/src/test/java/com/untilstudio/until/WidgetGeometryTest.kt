package com.untilstudio.until

import com.untilstudio.until.widget.WidgetGeometry
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetGeometryTest {
    @Test
    fun realLauncherSizesPickTheRightLayout() {
        assertEquals(WidgetGeometry.COMPACT, WidgetGeometry.kindFor(130, 102))
        assertEquals(WidgetGeometry.SQUARE, WidgetGeometry.kindFor(130, 220))
        assertEquals(WidgetGeometry.WIDE, WidgetGeometry.kindFor(361, 217))
        assertEquals(WidgetGeometry.LARGE, WidgetGeometry.kindFor(361, 455))
        assertEquals(WidgetGeometry.COMPACT, WidgetGeometry.kindFor(110, 40))
    }

    @Test
    fun boundariesAreStable() {
        assertEquals(WidgetGeometry.COMPACT, WidgetGeometry.kindFor(130, 89))
        assertEquals(WidgetGeometry.COMPACT, WidgetGeometry.kindFor(130, 90))
        assertEquals(WidgetGeometry.COMPACT, WidgetGeometry.kindFor(199, 149))
        assertEquals(WidgetGeometry.SQUARE, WidgetGeometry.kindFor(130, 150))
        assertEquals(WidgetGeometry.SQUARE, WidgetGeometry.kindFor(199, 220))
        assertEquals(WidgetGeometry.WIDE, WidgetGeometry.kindFor(200, 100))
        assertEquals(WidgetGeometry.WIDE, WidgetGeometry.kindFor(250, 212))
        assertEquals(WidgetGeometry.LARGE, WidgetGeometry.kindFor(200, 200))
        assertEquals(WidgetGeometry.WIDE, WidgetGeometry.kindFor(0, 0))
    }
}
