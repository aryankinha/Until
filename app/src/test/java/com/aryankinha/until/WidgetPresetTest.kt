package com.aryankinha.until

import com.aryankinha.until.data.AffixStyle
import com.aryankinha.until.data.CountdownUnit
import com.aryankinha.until.data.ExtraUnit
import com.aryankinha.until.data.WidgetBackground
import com.aryankinha.until.data.WidgetDetails
import com.aryankinha.until.data.WidgetPreset
import com.aryankinha.until.data.WidgetSettings
import com.aryankinha.until.data.WidgetScale
import com.aryankinha.until.data.applyPreset
import com.aryankinha.until.data.matchesPreset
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
