package com.untilstudio.until.widget

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

/** The launcher calls this only after it has actually placed the pinned widget. */
class PinResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_PINNED) return
        WidgetRenderer.bindPinned(
            context,
            intent.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID,
            ),
        )
        Toast.makeText(
            context,
            "Widget added. Long-press it to change settings.",
            Toast.LENGTH_LONG,
        ).show()
    }

    companion object {
        const val ACTION_PINNED = "com.untilstudio.until.widget.PINNED"
    }
}
