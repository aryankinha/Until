package com.untilstudio.until

import android.app.Application
import android.content.res.Configuration
import com.untilstudio.until.widget.WidgetRenderer
import com.untilstudio.until.widget.WidgetScheduler

/**
 * Widget text colours are theme-aware resource colours now, but the accent
 * prefix is a runtime colour. Refresh placed widgets when the system theme
 * changes so the accent follows light/dark immediately.
 */
class UntilApplication : Application() {
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        WidgetRenderer.updateAll(this)
        WidgetScheduler.schedule(this)
    }
}
