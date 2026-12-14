package com.untilstudio.until

import android.os.Bundle
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.untilstudio.until.data.AppRepository
import com.untilstudio.until.data.WidgetAlign
import com.untilstudio.until.data.WidgetBackground
import com.untilstudio.until.data.WidgetDetails
import com.untilstudio.until.data.WidgetScale
import com.untilstudio.until.data.WidgetSettings
import com.untilstudio.until.ui.components.TextAction
import com.untilstudio.until.ui.theme.UntilTheme
import com.untilstudio.until.ui.theme.UntilType
import com.untilstudio.until.widget.WidgetRenderer

/** Debug-only visual QA surface. Never shipped in release. */
class WidgetLabActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UntilTheme {
                WidgetLab()
            }
        }
    }
}

private val captionStyle = UntilType.eyebrow.copy(
    color = Color.White,
    fontSize = 9.sp,
    letterSpacing = 0.16.sp,
    shadow = Shadow(Color.Black.copy(alpha = 0.65f), blurRadius = 8f),
)

@Composable
private fun WidgetLab() {
    val context = LocalContext.current
    val repository = remember { AppRepository(context) }
    val countdowns by repository.countdowns.collectAsStateWithLifecycle()
    val first = countdowns.firstOrNull()

    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.widget_lab_wallpaper),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Widget lab",
                    style = UntilType.heroTitle.copy(fontSize = 22.sp, lineHeight = 28.sp),
                    color = Color.White,
                )
                Spacer(Modifier.weight(1f))
                TextAction("Home", onClick = { (context as? ComponentActivity)?.finish() }, color = Color.White)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "${first?.title ?: "No countdown"} · light · days",
                style = captionStyle,
            )
            Spacer(Modifier.height(28.dp))

            WidgetBackground.entries.forEach { background ->
                Text(
                    background.label.uppercase(),
                    style = captionStyle.copy(fontSize = 10.sp, letterSpacing = 0.2.sp),
                )
                Spacer(Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    LabWidget(
                        settings = WidgetSettings(
                            countdownId = first?.id,
                            background = background,
                            align = WidgetAlign.START,
                            scale = WidgetScale.MEDIUM,
                        ),
                        widthDp = 130, heightDp = 102, caption = "2×1",
                    )
                    LabWidget(
                        settings = WidgetSettings(
                            countdownId = first?.id,
                            background = background,
                            align = WidgetAlign.START,
                            scale = WidgetScale.MEDIUM,
                        ),
                        widthDp = 130, heightDp = 220, caption = "2×2",
                    )
                }
                Spacer(Modifier.height(14.dp))
                LabWidget(
                    settings = WidgetSettings(
                        countdownId = first?.id,
                        background = background,
                        align = WidgetAlign.START,
                        scale = WidgetScale.MEDIUM,
                        details = WidgetDetails.DATE_TIME,
                    ),
                    widthDp = 130, heightDp = 220, caption = "2×2 date + time",
                )
                Spacer(Modifier.height(18.dp))
                LabWidget(
                    settings = WidgetSettings(
                        countdownId = first?.id,
                        background = background,
                        align = WidgetAlign.START,
                        scale = WidgetScale.MEDIUM,
                    ),
                    widthDp = 360, heightDp = 220, caption = "4×2",
                )
                Spacer(Modifier.height(18.dp))
                LabWidget(
                    settings = WidgetSettings(
                        countdownId = first?.id,
                        background = background,
                        align = WidgetAlign.START,
                        scale = WidgetScale.MEDIUM,
                    ),
                    widthDp = 360, heightDp = 455, caption = "4×4",
                )
                Spacer(Modifier.height(38.dp))
            }

            Text(
                "ALIGNMENT · CENTER / RIGHT",
                style = captionStyle.copy(fontSize = 10.sp, letterSpacing = 0.2.sp),
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LabWidget(
                    settings = WidgetSettings(
                        countdownId = first?.id,
                        background = WidgetBackground.FROST,
                        align = WidgetAlign.CENTER,
                        scale = WidgetScale.MEDIUM,
                    ),
                    widthDp = 130, heightDp = 220, caption = "2×2 center",
                )
                LabWidget(
                    settings = WidgetSettings(
                        countdownId = first?.id,
                        background = WidgetBackground.FROST,
                        align = WidgetAlign.END,
                        scale = WidgetScale.LARGE,
                    ),
                    widthDp = 130, heightDp = 220, caption = "2×2 right L",
                )
            }
            Spacer(Modifier.height(24.dp))
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun LabWidget(
    settings: WidgetSettings,
    widthDp: Int,
    heightDp: Int,
    caption: String,
) {
    val context = LocalContext.current
    val remoteViews = remember(settings, widthDp, heightDp) {
        WidgetRenderer.build(context, settings, widthDp, heightDp, 9000)
    }
    Column {
        Box(
            Modifier
                .width(widthDp.dp)
                .height(heightDp.dp)
        ) {
            AndroidView(
                factory = { ctx -> FrameLayout(ctx) },
                update = { root ->
                    root.removeAllViews()
                    root.addView(remoteViews.apply(context, root))
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(caption, style = captionStyle)
    }
}
