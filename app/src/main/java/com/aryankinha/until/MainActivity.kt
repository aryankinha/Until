package com.aryankinha.until

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aryankinha.until.ui.UntilApp
import com.aryankinha.until.ui.theme.UntilTheme
import com.aryankinha.until.widget.CountdownWidgetProvider
import com.aryankinha.until.widget.WidgetRenderer
import com.aryankinha.until.widget.WidgetScheduler
import com.aryankinha.until.data.WidgetBackground
import com.aryankinha.until.data.WidgetSettings
import com.aryankinha.until.data.WidgetStore

class MainActivity : ComponentActivity() {

    private var pendingCountdownId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Only a genuinely new launch should force-open a widget's countdown;
        // a rotation must preserve the restored navigation stack and any draft.
        pendingCountdownId = if (savedInstanceState == null) {
            intent?.getStringExtra(EXTRA_COUNTDOWN_ID)
        } else {
            null
        }

        setContent {
            UntilTheme {
                UntilApp(
                    openCountdownId = pendingCountdownId,
                    onOpenHandled = { pendingCountdownId = null },
                    onRequestWidget = ::requestWidgetPin,
                )
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingCountdownId = intent.getStringExtra(EXTRA_COUNTDOWN_ID)
    }

    override fun onResume() {
        super.onResume()
        WidgetRenderer.updateAll(this)
        WidgetScheduler.schedule(this)
    }

    private fun requestWidgetPin(countdownId: String?) {
        val manager = AppWidgetManager.getInstance(this)
        if (manager.isRequestPinAppWidgetSupported) {
            WidgetStore(this).setPendingPin(countdownId)
            val extras = Bundle().apply {
                if (countdownId != null) putString(EXTRA_COUNTDOWN_ID, countdownId)
                // Give the pin sheet a real preview of the countdown being pinned.
                val previewSettings = WidgetSettings(
                    countdownId = countdownId,
                    background = WidgetBackground.FROST,
                )
                putParcelable(
                    AppWidgetManager.EXTRA_APPWIDGET_PREVIEW,
                    WidgetRenderer.build(this@MainActivity, previewSettings, 250, 110, 0),
                )
            }
            manager.requestPinAppWidget(
                ComponentName(this, CountdownWidgetProvider::class.java),
                extras,
                null,
            )
        } else {
            Toast.makeText(
                this,
                "Long-press your Home screen, then choose Widgets.",
                Toast.LENGTH_LONG,
            ).show()
        }
    }

    companion object {
        const val EXTRA_COUNTDOWN_ID = "countdown_id"
    }
}
