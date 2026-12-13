package com.aryankinha.until

import com.aryankinha.until.widget.WidgetGeometry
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
}
