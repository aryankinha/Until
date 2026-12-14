package com.untilstudio.until.ui

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.untilstudio.until.data.Countdown
import com.untilstudio.until.data.WidgetStore
import com.untilstudio.until.domain.daysBetween
import com.untilstudio.until.domain.formatDateLong
import com.untilstudio.until.domain.formatTimeShort
import com.untilstudio.until.ui.components.BackButton
import com.untilstudio.until.ui.components.DayCount
import com.untilstudio.until.ui.components.Hairline
import com.untilstudio.until.ui.components.TextAction
import com.untilstudio.until.ui.theme.LocalUntilColors
import com.untilstudio.until.ui.theme.Tone
import com.untilstudio.until.ui.theme.UntilType
import java.time.LocalDate

@Composable
fun DetailScreen(
    countdown: Countdown?,
    today: LocalDate,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddWidget: () -> Unit,
) {
    val colors = LocalUntilColors.current
    val context = LocalContext.current
    val is24Hour = DateFormat.is24HourFormat(context)
    val fontScale = LocalDensity.current.fontScale
    var confirmDelete by remember { mutableStateOf(false) }

    if (countdown == null) {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            BackButton(onClick = onBack)
            Spacer(Modifier.height(40.dp))
            Text("This countdown is gone.", style = UntilType.heroTitle, color = colors.text)
        }
        return
    }

    val days = daysBetween(today, countdown.date)
    val accent = Tone.from(countdown.colorKey).color(colors.dark)
    val boundWidgets = remember(countdown.id) {
        WidgetStore(context).countBoundTo(countdown.id)
    }

    Box(Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 104.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 0.dp, end = 4.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.padding(start = 0.dp)) {
                BackButton(onClick = onBack)
            }
            Spacer(Modifier.weight(1f))
            TextAction(text = "Edit", onClick = onEdit)
        }

        Spacer(Modifier.height(48.dp))

        Appear {
            Column {
                Text(
                    text = countdown.title.uppercase(),
                    style = UntilType.eyebrow,
                    color = colors.tertiary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(12.dp))
                val digits = Math.abs(days).toString().length
                val heroSize = when {
                    fontScale >= 1.8f -> if (digits >= 4) 38.sp else 44.sp
                    fontScale >= 1.3f -> if (digits >= 4) 44.sp else 56.sp
                    digits >= 4 -> 64.sp
                    else -> 80.sp
                }
                val numberStyle = UntilType.heroNumber.copy(
                    fontSize = heroSize,
                    lineHeight = heroSize * 1.05f,
                )
                if (days == 0L) {
                    val todaySize = when {
                        fontScale >= 1.8f -> 40.sp
                        fontScale >= 1.3f -> 48.sp
                        else -> 56.sp
                    }
                    Text(
                        text = "Today",
                        style = UntilType.heroNumber.copy(
                            fontSize = todaySize,
                            lineHeight = todaySize * 1.08f,
                        ),
                        color = colors.text,
                    )
                } else {
                    val unitSuffix = when {
                        days == 1L -> "day"
                        days > 1L -> "days"
                        days == -1L -> "day since"
                        else -> "days since"
                    }
                    DayCount(
                        days = days,
                        suffix = unitSuffix,
                        numberStyle = numberStyle,
                        suffixStyle = UntilType.heroUnit,
                        color = colors.text,
                        suffixColor = accent,
                    )
                }
                Spacer(Modifier.height(14.dp))
                val timeSuffix = countdown.time?.let {
                    "  ·  " + formatTimeShort(it, is24Hour = is24Hour)
                } ?: ""
                Text(
                    text = formatDateLong(countdown.date) + timeSuffix,
                    style = UntilType.body,
                    color = colors.secondary,
                )
            }
        }

        Spacer(Modifier.height(32.dp))
    }

    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .background(colors.background),
    ) {
        Hairline(Modifier.padding(horizontal = 24.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextAction(
                text = "Add to Home screen",
                onClick = onAddWidget,
                color = colors.secondary,
            )
            Spacer(Modifier.weight(1f))
            TextAction(
                text = "Delete",
                onClick = { confirmDelete = true },
                color = colors.danger,
            )
        }
    }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = colors.surface,
            titleContentColor = colors.text,
            textContentColor = colors.secondary,
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 0.dp,
            title = {
                Text("Delete this countdown?", style = UntilType.heroTitle.copy(fontSize = 20.sp, lineHeight = 26.sp))
            },
            text = {
                val widgetWarning = when {
                    boundWidgets == 1 -> "\n\n1 widget will ask you to choose another countdown."
                    boundWidgets > 1 -> "\n\n$boundWidgets widgets will ask you to choose another countdown."
                    else -> ""
                }
                Text(
                    "This removes the countdown from Until. It cannot be undone." + widgetWarning,
                    style = UntilType.body,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) {
                    Text("Delete", style = UntilType.action, color = colors.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancel", style = UntilType.action, color = colors.secondary)
                }
            },
        )
    }
}
