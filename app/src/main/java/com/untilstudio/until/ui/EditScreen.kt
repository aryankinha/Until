package com.untilstudio.until.ui

import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.untilstudio.until.data.Countdown
import com.untilstudio.until.domain.formatDateLong
import com.untilstudio.until.domain.formatTimeShort
import com.untilstudio.until.domain.today
import com.untilstudio.until.ui.components.Hairline
import com.untilstudio.until.ui.components.ModalTopBar
import com.untilstudio.until.ui.components.MonthCalendar
import com.untilstudio.until.ui.components.SectionLabel
import com.untilstudio.until.ui.components.TextAction
import com.untilstudio.until.ui.components.ToneSwatches
import com.untilstudio.until.ui.theme.LocalUntilColors
import com.untilstudio.until.ui.theme.Tone
import com.untilstudio.until.ui.theme.UntilType
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun EditScreen(
    initial: Countdown?,
    onCancel: () -> Unit,
    onSave: (title: String, date: LocalDate, time: LocalTime?, colorKey: String) -> Unit,
) {
    val colors = LocalUntilColors.current
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val isNew = initial == null

    var title by rememberSaveable { mutableStateOf(initial?.title.orEmpty()) }
    var dateEpochDay by rememberSaveable {
        mutableLongStateOf(initial?.date?.toEpochDay() ?: today().plusDays(30).toEpochDay())
    }
    var timeIso by rememberSaveable { mutableStateOf(initial?.time?.toString().orEmpty()) }
    var colorKey by rememberSaveable { mutableStateOf(initial?.colorKey ?: Tone.Ink.key) }
    val date = LocalDate.ofEpochDay(dateEpochDay)
    val time = timeIso.takeIf { it.isNotEmpty() }?.let(LocalTime::parse)
    val is24Hour = DateFormat.is24HourFormat(context)
    val accent = Tone.from(colorKey).color(colors.dark)
    val canSave = title.isNotBlank()

    val focusRequester = remember { FocusRequester() }
    var fieldFocused by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (isNew) focusRequester.requestFocus()
    }

    fun save() {
        if (!canSave) return
        focusManager.clearFocus()
        onSave(title, date, time, colorKey)
    }

    fun pickTime() {
        val base = time ?: LocalTime.of(9, 0)
        TimePickerDialog(
            context,
            { _, hour, minute -> timeIso = LocalTime.of(hour, minute).toString() },
            base.hour,
            base.minute,
            is24Hour,
        ).show()
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .fillMaxHeight(),
    ) {
        Spacer(Modifier.height(6.dp))
        ModalTopBar(
            title = if (isNew) "New countdown" else "Countdown",
            saveEnabled = canSave,
            onCancel = onCancel,
            onSave = { save() },
        )

        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
        ) {
        Spacer(Modifier.height(32.dp))

        Column(Modifier.padding(horizontal = 24.dp)) {
            SectionLabel("Event")
            Spacer(Modifier.height(10.dp))

            val underline by animateColorAsState(
                targetValue = if (fieldFocused) colors.text.copy(alpha = 0.55f) else colors.hairline,
                label = "fieldUnderline",
            )
            BasicTextField(
                value = title,
                onValueChange = { title = it.take(60) },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Event name" }
                    .focusRequester(focusRequester)
                    .onFocusChanged { fieldFocused = it.isFocused },
                textStyle = UntilType.field.copy(color = colors.text),
                singleLine = true,
                cursorBrush = SolidColor(accent),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                decorationBox = { inner ->
                    if (title.isEmpty()) {
                        Text(
                            text = "Event name",
                            style = UntilType.field,
                            color = colors.tertiary,
                        )
                    }
                    inner()
                },
            )
            Spacer(Modifier.height(12.dp))
            Hairline(color = underline)
            Spacer(Modifier.height(40.dp))

            SectionLabel("Date")
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatDateLong(date),
                    style = UntilType.body,
                    color = colors.secondary,
                    maxLines = 2,
                    modifier = Modifier.weight(1f),
                )
                TextAction(
                    text = if (time == null) "Add time" else formatTimeShort(time, is24Hour = is24Hour),
                    onClick = { pickTime() },
                )
                if (time != null) {
                    TextAction(
                        text = "Clear",
                        onClick = { timeIso = "" },
                        color = colors.tertiary,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            MonthCalendar(
                selected = date,
                accent = accent,
                onSelect = {
                    dateEpochDay = it.toEpochDay()
                    focusManager.clearFocus()
                },
            )

            Spacer(Modifier.height(40.dp))

            SectionLabel("Accent")
            Spacer(Modifier.height(14.dp))
            ToneSwatches(
                selectedKey = colorKey,
                onSelect = { colorKey = it },
            )

            Spacer(Modifier.height(56.dp))
        }
        }
    }
    }
}
