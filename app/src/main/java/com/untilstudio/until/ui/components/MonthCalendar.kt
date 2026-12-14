package com.untilstudio.until.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.untilstudio.until.domain.formatDateLong
import com.untilstudio.until.ui.theme.LocalUntilColors
import com.untilstudio.until.ui.theme.UntilType
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

private const val START_YEAR = 2000
private const val PAGE_COUNT = 100 * 12

/**
 * A quiet inline month calendar with horizontal swiping (the Apple Calendar
 * gesture) plus chevrons for precision.
 */
@Composable
fun MonthCalendar(
    selected: LocalDate,
    accent: Color,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalUntilColors.current
    val locale = Locale.getDefault()
    val initialPage = remember {
        ((selected.year - START_YEAR) * 12 + selected.monthValue - 1)
            .coerceIn(0, PAGE_COUNT - 1)
    }
    val pagerState = rememberPagerState(initialPage = initialPage) { PAGE_COUNT }
    val scope = rememberCoroutineScope()
    val month by remember {
        derivedStateOf { YearMonth.of(START_YEAR, 1).plusMonths(pagerState.currentPage.toLong()) }
    }

    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = month.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy", locale)),
                style = UntilType.calendarMonth,
                color = colors.text,
                modifier = Modifier.weight(1f),
            )
            Chevron(
                direction = -1,
                enabled = pagerState.currentPage > 0,
                contentDescription = "Previous month",
                onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } }
            )
            Spacer(Modifier.size(2.dp))
            Chevron(
                direction = 1,
                enabled = pagerState.currentPage < PAGE_COUNT - 1,
                contentDescription = "Next month",
                onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } }
            )
        }

        Spacer(Modifier.height(14.dp))

        WeekdayHeader(locale)

        Spacer(Modifier.height(4.dp))

        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .fillMaxWidth()
                .height(264.dp),
        ) { page ->
            val pageMonth = YearMonth.of(START_YEAR, 1).plusMonths(page.toLong())
            MonthGrid(
                month = pageMonth,
                selected = selected,
                accent = accent,
                locale = locale,
                onSelect = onSelect,
            )
        }
    }
}

@Composable
private fun WeekdayHeader(locale: Locale) {
    val colors = LocalUntilColors.current
    val firstDay = WeekFields.of(locale).firstDayOfWeek
    Row(Modifier.fillMaxWidth()) {
        repeat(7) { index ->
            val day = firstDay.plus(index.toLong())
            Text(
                text = day.getDisplayName(TextStyle.NARROW, locale).uppercase(locale),
                style = UntilType.eyebrow.copy(fontSize = 9.sp, letterSpacing = 0.08.em),
                color = colors.tertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    selected: LocalDate,
    accent: Color,
    locale: Locale,
    onSelect: (LocalDate) -> Unit,
) {
    val colors = LocalUntilColors.current
    val firstDay = WeekFields.of(locale).firstDayOfWeek
    val offset = (month.atDay(1).dayOfWeek.value - firstDay.value + 7) % 7
    val cells = 42
    val today = LocalDate.now()

    Column(Modifier.fillMaxWidth()) {
        for (week in 0 until cells / 7) {
            Row(Modifier.fillMaxWidth()) {
                for (column in 0 until 7) {
                    val index = week * 7 + column
                    val dayNumber = index - offset + 1
                    Box(
                        Modifier
                            .weight(1f)
                            .height(44.dp),
                    ) {
                        if (dayNumber in 1..month.lengthOfMonth()) {
                            val date = month.atDay(dayNumber)
                            DayCell(
                                date = date,
                                selected = date == selected,
                                isToday = date == today,
                                accent = accent,
                                onClick = { onSelect(date) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    selected: Boolean,
    isToday: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val colors = LocalUntilColors.current
    Box(
        Modifier
            .fillMaxSize()
            .semantics {
                contentDescription = formatDateLong(date) + if (isToday) ", today" else ""
            }
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected || isToday) {
            Box(
                Modifier
                    .size(32.dp)
                    .then(
                        if (selected) {
                            Modifier.background(accent.copy(alpha = 0.12f), CircleShape)
                        } else {
                            Modifier.border(1.dp, colors.text.copy(alpha = 0.22f), CircleShape)
                        }
                    )
            )
        }
        Text(
            text = date.dayOfMonth.toString(),
            style = UntilType.calendarDay.copy(
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
            ),
            color = when {
                selected -> accent
                isToday -> colors.text
                else -> colors.secondary
            },
        )
    }
}
