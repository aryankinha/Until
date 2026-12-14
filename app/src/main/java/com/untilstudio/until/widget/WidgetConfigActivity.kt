package com.untilstudio.until.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.untilstudio.until.MainActivity
import com.untilstudio.until.data.AppRepository
import com.untilstudio.until.data.AffixStyle
import com.untilstudio.until.data.Countdown
import com.untilstudio.until.data.CountdownUnit
import com.untilstudio.until.data.ExtraUnit
import com.untilstudio.until.data.ExtrasPlacement
import com.untilstudio.until.data.WidgetAlign
import com.untilstudio.until.data.WidgetBackground
import com.untilstudio.until.data.WidgetDetails
import com.untilstudio.until.data.applyPreset
import com.untilstudio.until.data.matchesPreset
import com.untilstudio.until.data.WidgetPreset
import com.untilstudio.until.data.WidgetScale
import com.untilstudio.until.data.WidgetSettings
import com.untilstudio.until.data.WidgetStore
import com.untilstudio.until.domain.sortForDisplay
import com.untilstudio.until.domain.today
import com.untilstudio.until.ui.components.Hairline
import com.untilstudio.until.ui.components.ModalTopBar
import com.untilstudio.until.ui.components.QuietClickable
import com.untilstudio.until.ui.components.SectionLabel
import com.untilstudio.until.ui.components.TextAction
import com.untilstudio.until.ui.components.ToneSwatches
import com.untilstudio.until.ui.components.UnderlineOptions
import com.untilstudio.until.ui.theme.LocalUntilColors
import com.untilstudio.until.ui.theme.Tone
import com.untilstudio.until.ui.theme.UntilTheme
import com.untilstudio.until.ui.theme.UntilType

class WidgetConfigActivity : ComponentActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    private lateinit var repository: AppRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        repository = AppRepository(this)
        setResult(RESULT_CANCELED, resultIntent())

        enableEdgeToEdge()
        val presetId = intent?.getStringExtra(MainActivity.EXTRA_COUNTDOWN_ID)
        val saved = WidgetStore(this).get(appWidgetId)

        setContent {
            UntilTheme {
                val countdowns by repository.countdowns.collectAsStateWithLifecycle()
                val ordered = remember(countdowns) { sortForDisplay(countdowns, today()) }
                val initial = remember(ordered) {
                    val validSaved = saved.countdownId
                        ?.takeIf { id -> ordered.any { it.id == id } }
                    val validPreset = presetId
                        ?.takeIf { id -> ordered.any { it.id == id } }
                    saved.copy(
                        countdownId = validSaved
                            ?: validPreset
                            ?: ordered.firstOrNull()?.id
                    )
                }
                WidgetConfigScreen(
                    appWidgetId = appWidgetId,
                    initial = initial,
                    countdowns = ordered,
                    onCancel = { cancel() },
                    onSave = { settings -> save(settings) },
                    onOpenApp = { current ->
                        save(current)
                        startActivity(Intent(this, MainActivity::class.java))
                    },
                )
            }
        }
    }

    private fun cancel() {
        setResult(RESULT_CANCELED, resultIntent())
        finish()
    }

    private fun save(settings: WidgetSettings) {
        WidgetStore(this).save(appWidgetId, settings)
        WidgetRenderer.update(this, appWidgetId)
        WidgetScheduler.schedule(this)
        setResult(RESULT_OK, resultIntent())
        finish()
    }

    private fun resultIntent(): Intent =
        Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
}

private val WidgetSettingsSaver = listSaver<WidgetSettings, Any>(
    save = { s ->
        listOf(
            s.countdownId ?: "",
            s.background.key,
            s.align.key,
            s.scale.key,
            s.colorKey,
            s.showTitle,
            s.unit.key,
            s.affix.key,
            s.details.key,
            s.extras.joinToString(",") { it.key },
            s.extrasPlacement.key,
        )
    },
    restore = { v ->
        WidgetSettings(
            countdownId = (v[0] as String).takeIf { it.isNotEmpty() },
            background = WidgetBackground.from(v[1] as String),
            align = WidgetAlign.from(v[2] as String),
            scale = WidgetScale.from(v[3] as String),
            colorKey = v[4] as String,
            showTitle = v[5] as Boolean,
            unit = CountdownUnit.from(v[6] as String),
            affix = AffixStyle.from(v[7] as String),
            details = WidgetDetails.from(v[8] as String),
            extras = (v[9] as String).split(",")
                .mapNotNull(ExtraUnit::from)
                .toSet(),
            extrasPlacement = ExtrasPlacement.from(v[10] as String),
        )
    },
)

@Composable
private fun WidgetConfigScreen(
    appWidgetId: Int,
    initial: WidgetSettings,
    countdowns: List<Countdown>,
    onCancel: () -> Unit,
    onSave: (WidgetSettings) -> Unit,
    onOpenApp: (WidgetSettings) -> Unit,
) {
    val colors = LocalUntilColors.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val configuration = LocalConfiguration.current
    var settings by rememberSaveable(stateSaver = WidgetSettingsSaver) {
        mutableStateOf(initial)
    }
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    val selected = countdowns.firstOrNull { it.id == settings.countdownId }

    val size = remember(appWidgetId) {
        val options = AppWidgetManager.getInstance(context).getAppWidgetOptions(appWidgetId)
        val width = options.getInt(
            AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH,
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
        )
        val height = options.getInt(
            AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
        )
        val screenWidth = configuration.screenWidthDp
        val capWidth = (screenWidth - 48).coerceAtLeast(200)
        (if (width <= 0) 250 else width).coerceAtMost(capWidth) to
            (if (height <= 0) 110 else height).coerceAtMost(360)
    }
    val previewViews = remember(settings, size) {
        WidgetRenderer.build(context, settings, size.first, size.second, appWidgetId)
    }
    val compactWidget = WidgetGeometry.kindFor(size.first, size.second) == WidgetGeometry.COMPACT
    val squareWidget = !compactWidget && size.first < 200
    val wideWidget = !compactWidget && !squareWidget &&
        size.second < size.first * 0.85f
    val maxExtras = when {
        compactWidget -> 0
        squareWidget -> 1
        else -> 3
    }
    val selectedHasTime = selected?.time != null

    BackHandler { onCancel() }

    Column(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        ModalTopBar(
            title = "Widget",
            saveEnabled = true,
            onCancel = onCancel,
            onSave = { onSave(settings) },
        )

        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
        // Wallpaper preview. The widget itself is real RemoteViews, not a mock.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((size.second + 112).dp.coerceIn(196.dp, 380.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(colors.wallpaperTop, colors.wallpaperBottom)
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            key(settings, size) {
            Box(
                Modifier
                    .width(size.first.dp)
                    .height(size.second.dp)
            ) {
                AndroidView(
                    factory = { ctx -> FrameLayout(ctx) },
                    update = { root ->
                        root.removeAllViews()
                        root.addView(
                            previewViews.apply(context, root),
                            FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT
                            )
                        )
                    },
                    modifier = Modifier.fillMaxSize(),
                )
                // The preview is a live RemoteViews tree; keep its tap intent inert here.
                Box(
                    Modifier
                        .matchParentSize()
                        .pointerInput(Unit) { detectTapGestures { } }
                )
            }
            }
        }

        Spacer(Modifier.height(10.dp))

        Column(
            Modifier
                .align(Alignment.CenterHorizontally)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            PresetsRow(
                selected = WidgetPreset.entries.firstOrNull { settings.matchesPreset(it) },
                onSelect = { settings = settings.applyPreset(it) },
            )
            Hairline()

            Box {
                QuietClickable(
                    onClick = { menuOpen = true },
                    modifier = Modifier.fillMaxWidth(),
                    role = androidx.compose.ui.semantics.Role.Button,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionLabel("Countdown")
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = selected?.title ?: "None",
                            style = UntilType.option.copy(fontWeight = FontWeight.Medium),
                            color = if (selected == null) colors.tertiary else colors.text,
                            maxLines = 1,
                        )
                        Spacer(Modifier.width(8.dp))
                        MiniChevron(colors.tertiary)
                    }
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = colors.surface,
                    shape = RoundedCornerShape(16.dp),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                ) {
                    countdowns.forEach { item ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = item.title,
                                    style = UntilType.option.copy(
                                        fontWeight = if (item.id == settings.countdownId) {
                                            FontWeight.Medium
                                        } else {
                                            FontWeight.Normal
                                        }
                                    ),
                                    color = colors.text,
                                )
                            },
                            onClick = {
                                val dropTimeDetails = settings.details == WidgetDetails.TIME ||
                                    settings.details == WidgetDetails.DATE_TIME
                                settings = settings.copy(
                                    countdownId = item.id,
                                    details = if (item.time == null && dropTimeDetails) {
                                        WidgetDetails.DATE
                                    } else {
                                        settings.details
                                    },
                                )
                                menuOpen = false
                            },
                        )
                    }
                    if (countdowns.isEmpty()) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "No countdowns yet",
                                    style = UntilType.option,
                                    color = colors.tertiary,
                                )
                            },
                            onClick = { menuOpen = false },
                        )
                    }
                }
            }
            Hairline()

            MenuConfigRow(
                label = "Format",
                value = settings.unit.label,
                options = CountdownUnit.entries.map { it to it.label },
                selected = settings.unit,
                onSelect = { unit ->
                    settings = settings.copy(
                        unit = unit,
                        extras = settings.extras
                            .filterNot { it.primaryUnit() == unit }
                            .toSet(),
                        affix = if (unit != CountdownUnit.DAYS &&
                            settings.affix == AffixStyle.D_DAY
                        ) AffixStyle.UNIT else settings.affix
                    )
                },
            )
            Hairline()

            MenuConfigRow(
                label = "Prefix",
                value = settings.affix.label,
                options = buildList {
                    add(AffixStyle.UNIT to AffixStyle.UNIT.label)
                    add(AffixStyle.NONE to AffixStyle.NONE.label)
                    add(AffixStyle.IN to AffixStyle.IN.label)
                    if (settings.unit == CountdownUnit.DAYS) {
                        add(AffixStyle.D_DAY to AffixStyle.D_DAY.label)
                    }
                },
                selected = settings.affix,
                onSelect = { settings = settings.copy(affix = it) },
            )
            Hairline()

            ConfigRow("Title") {
                UnderlineOptions(
                    options = listOf(true to "On", false to "Off"),
                    selected = settings.showTitle,
                    onSelect = { settings = settings.copy(showTitle = it) },
                )
            }
            Hairline()

            if (!compactWidget) {
                if (squareWidget && settings.extras.isNotEmpty()) {
                    ConfigRow("Details") {
                        Text(
                            text = "Hidden by extras",
                            style = UntilType.option.copy(fontWeight = FontWeight.Medium),
                            color = colors.tertiary,
                        )
                    }
                } else {
                    MenuConfigRow(
                        label = "Details",
                        value = settings.details.label,
                        options = WidgetDetails.entries.map { it to it.label },
                        selected = settings.details,
                        optionEnabled = { detail ->
                            selectedHasTime || (detail != WidgetDetails.TIME &&
                                detail != WidgetDetails.DATE_TIME)
                        },
                        onSelect = { settings = settings.copy(details = it) },
                    )
                    if (!selectedHasTime) {
                        Text(
                            text = "Time details need an event time. Add one in Until.",
                            style = UntilType.rowMeta,
                            color = colors.tertiary,
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                    }
                }
                Hairline()

                ExtrasInline(
                    selected = settings.extras,
                    primaryUnit = settings.unit,
                    max = maxExtras,
                    onToggle = { extra ->
                        val selectedExtras = settings.extras
                        settings = settings.copy(
                            extras = if (extra in selectedExtras) {
                                selectedExtras - extra
                            } else if (selectedExtras.size < maxExtras) {
                                selectedExtras + extra
                            } else {
                                selectedExtras
                            },
                        )
                    },
                )
                Hairline()

                if (!squareWidget) {
                    val placements = if (wideWidget) {
                        listOf(ExtrasPlacement.RIGHT, ExtrasPlacement.CORNER)
                    } else {
                        listOf(ExtrasPlacement.RIGHT, ExtrasPlacement.BELOW)
                    }
                    ConfigRow("Placement") {
                        UnderlineOptions(
                            options = placements.map { it to it.label },
                            selected = settings.extrasPlacement,
                            enabled = settings.extras.isNotEmpty(),
                            onSelect = {
                                settings = settings.copy(extrasPlacement = it)
                            },
                        )
                    }
                    Hairline()
                }
            }

            ConfigRow("Background") {
                UnderlineOptions(
                    options = listOf(
                        WidgetBackground.TRANSPARENT to "None",
                        WidgetBackground.FROST to "Frost",
                        WidgetBackground.PAPER to "Paper",
                    ),
                    selected = settings.background,
                    onSelect = { settings = settings.copy(background = it) },
                )
            }
            if (settings.background == WidgetBackground.TRANSPARENT) {
                Text(
                    text = "Contrast depends on your wallpaper.",
                    style = UntilType.rowMeta,
                    color = colors.tertiary,
                    modifier = Modifier.padding(bottom = 14.dp),
                )
            }
            Hairline()

            if (!compactWidget) {
                ConfigRow("Alignment") {
                    UnderlineOptions(
                        options = listOf(
                            WidgetAlign.START to WidgetAlign.START.label,
                            WidgetAlign.CENTER to WidgetAlign.CENTER.label,
                            WidgetAlign.END to WidgetAlign.END.label,
                        ),
                        selected = settings.align,
                        onSelect = { settings = settings.copy(align = it) },
                    )
                }
                Hairline()
            }

            ConfigRow("Text size") {
                UnderlineOptions(
                    options = listOf(
                        WidgetScale.SMALL to "S",
                        WidgetScale.MEDIUM to "M",
                        WidgetScale.LARGE to "L",
                    ),
                    selected = settings.scale,
                    onSelect = { settings = settings.copy(scale = it) },
                )
            }
            Hairline()

            Column(Modifier.padding(top = 20.dp, bottom = 4.dp)) {
                SectionLabel("Accent")
                Spacer(Modifier.height(14.dp))
                ToneSwatches(
                    selectedKey = settings.colorKey,
                    onSelect = { settings = settings.copy(colorKey = it) },
                    includeAuto = true,
                    tones = listOf(Tone.Ink, Tone.Clay, Tone.Moss, Tone.Ocean),
                )
            }

            if (countdowns.isEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "Create a countdown in Until and this widget will pick it up.",
                    style = UntilType.rowMeta,
                    color = colors.secondary,
                )
                Spacer(Modifier.height(4.dp))
                TextAction(
                    text = "Open Until",
                    onClick = { onOpenApp(settings) },
                    color = colors.text,
                )
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = "Resize the widget on your Home screen for more room.",
                style = UntilType.rowMeta,
                color = colors.tertiary,
            )
            Spacer(Modifier.height(40.dp))
        }
        }
    }
}

@Composable
private fun ConfigRow(label: String, content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .padding(horizontal = 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label.uppercase(),
            style = UntilType.eyebrow,
            color = LocalUntilColors.current.tertiary,
            modifier = Modifier.width(94.dp),
        )
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            content()
        }
    }
}

@Composable
private fun <T> MenuConfigRow(
    label: String,
    value: String,
    options: List<Pair<T, String>>,
    selected: T?,
    onSelect: (T) -> Unit,
    optionEnabled: (T) -> Boolean = { true },
) {
    val colors = LocalUntilColors.current
    var open by remember { mutableStateOf(false) }
    Box {
        QuietClickable(
            onClick = { open = true },
            modifier = Modifier.fillMaxWidth(),
            role = androidx.compose.ui.semantics.Role.Button,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionLabel(label)
                Spacer(Modifier.weight(1f))
                Text(
                    text = value,
                    style = UntilType.option.copy(fontWeight = FontWeight.Medium),
                    color = colors.text,
                    maxLines = 1,
                )
                Spacer(Modifier.width(8.dp))
                MiniChevron(colors.tertiary)
            }
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            containerColor = colors.surface,
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            options.forEach { (item, text) ->
                val enabled = optionEnabled(item)
                DropdownMenuItem(
                    enabled = enabled,
                    text = {
                        Text(
                            text = text,
                            style = UntilType.option.copy(
                                fontWeight = if (item == selected) {
                                    FontWeight.Medium
                                } else {
                                    FontWeight.Normal
                                }
                            ),
                            color = if (enabled) colors.text else colors.tertiary,
                        )
                    },
                    onClick = {
                        onSelect(item)
                        open = false
                    },
                )
            }
        }
    }
}

@Composable
private fun PresetsRow(
    selected: WidgetPreset?,
    onSelect: (WidgetPreset) -> Unit,
) {
    val colors = LocalUntilColors.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 6.dp)
    ) {
        SectionLabel("Start with")
        Spacer(Modifier.height(2.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            WidgetPreset.entries.forEach { preset ->
                val isSelected = preset == selected
                QuietClickable(
                    onClick = { onSelect(preset) },
                    role = androidx.compose.ui.semantics.Role.RadioButton,
                    modifier = Modifier.widthIn(min = 48.dp),
                ) {
                    Column(
                        Modifier
                            .heightIn(min = 48.dp)
                            .semantics {
                                stateDescription = if (isSelected) "Selected" else "Not selected"
                                contentDescription = preset.label
                            }
                            .padding(top = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = preset.label,
                            style = UntilType.option,
                            color = if (isSelected) colors.text else colors.secondary,
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            Modifier
                                .height(1.dp)
                                .width(28.dp)
                                .background(
                                    if (isSelected) colors.text else Color.Transparent
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExtrasInline(
    selected: Set<ExtraUnit>,
    primaryUnit: CountdownUnit,
    max: Int,
    onToggle: (ExtraUnit) -> Unit,
) {
    val colors = LocalUntilColors.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 6.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel("Extras")
            Spacer(Modifier.weight(1f))
            Text(
                text = "${selected.size}/$max",
                style = UntilType.rowMeta,
                color = colors.tertiary,
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            ExtraUnit.entries.forEach { extra ->
                val isSelected = extra in selected
                val isPrimary = extra.primaryUnit() == primaryUnit
                val enabled = isSelected || (!isPrimary && selected.size < max)
                QuietClickable(
                    onClick = { onToggle(extra) },
                    enabled = enabled,
                    role = androidx.compose.ui.semantics.Role.Checkbox,
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .semantics {
                                contentDescription = extra.label
                                stateDescription = if (isSelected) "Selected, ${selected.size} of $max" else "Not selected, ${selected.size} of $max"
                                toggleableState = ToggleableState(isSelected)
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = extra.letter,
                            style = UntilType.option.copy(
                                fontWeight = if (isSelected) {
                                    FontWeight.Medium
                                } else {
                                    FontWeight.Normal
                                }
                            ),
                            color = when {
                                isSelected -> colors.text
                                enabled -> colors.tertiary
                                else -> colors.tertiary.copy(alpha = 0.4f)
                            },
                            modifier = Modifier.padding(bottom = 6.dp),
                        )
                        Box(
                            Modifier
                                .height(1.dp)
                                .width(16.dp)
                                .background(
                                    if (isSelected) colors.text else Color.Transparent
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniChevron(color: Color) {
    val mirror = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    Canvas(Modifier.size(12.dp).scale(scaleX = mirror, scaleY = 1f)) {
        val w = size.width
        drawLine(
            color = color,
            start = Offset(w * 0.36f, w * 0.22f),
            end = Offset(w * 0.64f, w * 0.5f),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(w * 0.64f, w * 0.5f),
            end = Offset(w * 0.36f, w * 0.78f),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
