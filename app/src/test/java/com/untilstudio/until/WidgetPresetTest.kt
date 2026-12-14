package com.untilstudio.until

import com.untilstudio.until.data.AffixStyle
import com.untilstudio.until.data.CountdownUnit
import com.untilstudio.until.data.ExtraUnit
import com.untilstudio.until.data.WidgetBackground
import com.untilstudio.until.data.WidgetDetails
import com.untilstudio.until.data.WidgetPreset
import com.untilstudio.until.data.WidgetSettings
import com.untilstudio.until.data.WidgetScale
import com.untilstudio.until.data.applyPreset
import com.untilstudio.until.data.matchesPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetPresetTest {
    private val base = WidgetSettings(
        countdownId = "event",
        background = WidgetBackground.PAPER,
        scale = WidgetScale.LARGE,
        unit = CountdownUnit.HOURS,
        extras = setOf(ExtraUnit.MINUTES),
    )

    @Test
    fun presetsSetOnlyCompositionAndKeepTheBoundEvent() {
        val number = base.applyPreset(WidgetPreset.NUMBER)
        assertEquals("event", number.countdownId)
        assertEquals(WidgetBackground.PAPER, number.background)
        assertEquals(WidgetScale.LARGE, number.scale)
        assertEquals(CountdownUnit.HOURS, number.unit)
        assertEquals(false, number.showTitle)
        assertEquals(AffixStyle.NONE, number.affix)
        assertEquals(WidgetDetails.NONE, number.details)
        assertTrue(number.extras.isEmpty())

        val date = base.applyPreset(WidgetPreset.DATE)
        assertEquals(true, date.showTitle)
        assertEquals(AffixStyle.UNIT, date.affix)
        assertEquals(WidgetDetails.DATE, date.details)
        assertTrue(date.matchesPreset(WidgetPreset.DATE))
    }

    @Test
    fun customSettingsMatchNoPreset() {
        assertFalse(base.matchesPreset(WidgetPreset.NUMBER))
        assertFalse(base.matchesPreset(WidgetPreset.LABEL))
        assertFalse(base.matchesPreset(WidgetPreset.DATE))
    }
}
