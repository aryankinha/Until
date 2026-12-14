package com.untilstudio.until.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.untilstudio.until.domain.dayNumber
import com.untilstudio.until.ui.theme.LocalUntilColors
import com.untilstudio.until.ui.theme.Tone
import com.untilstudio.until.ui.Haptics
import com.untilstudio.until.ui.theme.UntilType

@Composable
fun Hairline(modifier: Modifier = Modifier, color: Color = LocalUntilColors.current.hairline) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color)
    )
}

@Composable
fun TextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = LocalUntilColors.current.text,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val alpha by animateFloatAsState(
        targetValue = if (pressed) 0.45f else 1f,
        animationSpec = tween(120),
        label = "textActionAlpha"
    )
    val base = if (enabled) color else LocalUntilColors.current.tertiary
    Box(
        modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 4.dp, vertical = 15.dp),
    ) {
        Text(
            text = text,
            style = UntilType.action,
            color = base.copy(alpha = if (enabled) alpha else 0.5f),
        )
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalUntilColors.current
    val view = LocalView.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(140),
        label = "buttonScale"
    )
    Box(
        modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .background(if (enabled) colors.text else colors.fill)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    Haptics.key(view)
                    onClick()
                },
            )
            .height(52.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = UntilType.button,
            color = if (enabled) colors.onAccent else colors.tertiary,
        )
    }
}

@Composable
fun ModalTopBar(
    title: String,
    saveEnabled: Boolean,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    saveLabel: String = "Save",
) {
    val colors = LocalUntilColors.current
    val view = LocalView.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        TextAction(
            text = "Cancel",
            onClick = onCancel,
            color = colors.secondary,
            modifier = Modifier.align(Alignment.CenterStart),
        )
        Text(
            text = title,
            style = UntilType.action,
            color = colors.secondary,
        )
        TextAction(
            text = saveLabel,
            onClick = {
                if (saveEnabled) Haptics.confirm(view)
                onSave()
            },
            enabled = saveEnabled,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}

@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = LocalUntilColors.current.text
    val mirror = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    Box(
        modifier
            .size(48.dp)
            .semantics { contentDescription = "Back" }
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(24.dp).scale(scaleX = mirror, scaleY = 1f)) {
            val w = size.width
            val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            drawLine(
                color = color,
                start = Offset(w * 0.62f, w * 0.22f),
                end = Offset(w * 0.36f, w * 0.5f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = color,
                start = Offset(w * 0.36f, w * 0.5f),
                end = Offset(w * 0.62f, w * 0.78f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun PlusButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = LocalUntilColors.current.text
    Box(
        modifier
            .size(48.dp)
            .semantics { contentDescription = "New countdown" }
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(19.dp)) {
            val c = size.width / 2f
            val inset = size.width * 0.12f
            val stroke = 1.5.dp.toPx()
            drawLine(
                color = color,
                start = Offset(inset, c),
                end = Offset(size.width - inset, c),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = color,
                start = Offset(c, inset),
                end = Offset(c, size.height - inset),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun Chevron(
    direction: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String = if (direction < 0) "Previous" else "Next",
) {
    val colors = LocalUntilColors.current
    val mirror = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    Box(
        modifier
            .size(48.dp)
            .semantics { this.contentDescription = contentDescription }
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(18.dp).scale(scaleX = mirror, scaleY = 1f)) {
            val w = size.width
            val color = if (enabled) colors.secondary else colors.tertiary.copy(alpha = 0.4f)
            val stroke = 1.5.dp.toPx()
            val apex = if (direction < 0) 0.36f else 0.64f
            val outer = if (direction < 0) 0.64f else 0.36f
            drawLine(
                color = color,
                start = Offset(w * outer, w * 0.2f),
                end = Offset(w * apex, w * 0.5f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = color,
                start = Offset(w * apex, w * 0.5f),
                end = Offset(w * outer, w * 0.8f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

/** A quilted press state instead of a material ripple: quiet and flat. */
@Composable
fun QuietClickable(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    role: Role = Role.Button,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = LocalUntilColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = if (pressed) colors.fill else Color.Transparent,
        animationSpec = tween(140),
        label = "pressBackground"
    )
    Box(
        modifier
            .background(background)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = role,
                onClick = onClick,
            )
    ) {
        content()
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = UntilType.eyebrow,
        color = LocalUntilColors.current.tertiary,
        modifier = modifier,
    )
}

/** Inline text switch with a hairline underline on the active option. */
@Composable
fun <T> UnderlineOptions(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalUntilColors.current
    Row(
        modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val interaction = remember { MutableInteractionSource() }
            Box(
                Modifier
                    .widthIn(min = 48.dp)
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = isSelected,
                        enabled = enabled,
                        interactionSource = interaction,
                        indication = null,
                        role = Role.RadioButton,
                    ) { onSelect(value) },
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    Modifier
                        .width(IntrinsicSize.Max)
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = label,
                        style = UntilType.option.copy(
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                        ),
                        color = when {
                            !enabled -> colors.tertiary.copy(alpha = 0.4f)
                            isSelected -> colors.text
                            else -> colors.secondary
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 7.dp, start = 2.dp, end = 2.dp),
                    )
                    Box(
                        Modifier
                            .height(1.dp)
                            .fillMaxWidth()
                            .background(
                                if (enabled && isSelected) colors.text else Color.Transparent
                            )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToneSwatches(
    selectedKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    includeAuto: Boolean = false,
    includePaper: Boolean = false,
    tones: List<Tone> = Tone.entries,
) {
    val colors = LocalUntilColors.current
    FlowRow(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        if (includeAuto) {
            SwatchSlot(
                selected = selectedKey == "auto",
                description = "Automatic",
                onClick = { onSelect("auto") },
            ) {
                Canvas(Modifier.size(22.dp).clip(CircleShape)) {
                    drawCircle(color = Color(0xFF171714))
                    drawArc(
                        color = Color(0xFFF6F5F0),
                        startAngle = -90f,
                        sweepAngle = 180f,
                        useCenter = true,
                    )
                }
            }
        }
        tones.forEach { tone ->
            SwatchSlot(
                selected = tone.key == selectedKey,
                description = tone.label,
                onClick = { onSelect(tone.key) },
            ) {
                Box(
                    Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(tone.color(colors.dark))
                )
            }
        }
        if (includePaper) {
            SwatchSlot(
                selected = selectedKey == "paper",
                description = "Paper",
                onClick = { onSelect("paper") },
            ) {
                Box(
                    Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF6F5F0))
                        .border(1.dp, colors.text.copy(alpha = 0.18f), CircleShape)
                )
            }
        }
    }
}

@Composable
private fun SwatchSlot(
    selected: Boolean,
    description: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val colors = LocalUntilColors.current
    Box(
        Modifier
            .size(48.dp)
            .semantics { contentDescription = description }
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(Modifier.size(34.dp).border(1.dp, colors.text, CircleShape))
        }
        content()
    }
}

@Composable
fun DayCount(
    days: Long,
    modifier: Modifier = Modifier,
    suffix: String = "d",
    numberStyle: androidx.compose.ui.text.TextStyle = UntilType.rowNumber,
    suffixStyle: androidx.compose.ui.text.TextStyle = UntilType.rowPrefix,
    color: Color = LocalUntilColors.current.text,
    suffixColor: Color = LocalUntilColors.current.secondary,
) {
    Row(modifier, verticalAlignment = Alignment.Bottom) {
        Text(
            text = dayNumber(days),
            style = numberStyle,
            color = color,
            modifier = Modifier.alignByBaseline(),
        )
        Text(
            text = suffix,
            style = suffixStyle,
            color = suffixColor,
            modifier = Modifier
                .padding(start = 5.dp)
                .alignByBaseline(),
        )
    }
}
