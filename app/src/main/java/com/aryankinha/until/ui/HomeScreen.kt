package com.aryankinha.until.ui

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aryankinha.until.data.Countdown
import com.aryankinha.until.domain.daysBetween
import com.aryankinha.until.domain.formatListDate
import com.aryankinha.until.domain.formatHeaderDate
import com.aryankinha.until.ui.components.DayCount
import com.aryankinha.until.ui.components.Hairline
import com.aryankinha.until.ui.components.PlusButton
import com.aryankinha.until.ui.components.PrimaryButton
import com.aryankinha.until.ui.components.QuietClickable
import com.aryankinha.until.ui.components.SectionLabel
import com.aryankinha.until.ui.components.TextAction
import com.aryankinha.until.ui.theme.LocalUntilColors
import com.aryankinha.until.ui.theme.UntilType
import java.time.LocalDate

@Composable
fun HomeScreen(
    countdowns: List<Countdown>,
    today: LocalDate,
    onNew: () -> Unit,
    onOpen: (String) -> Unit,
    onAddWidget: () -> Unit,
    onPrivacy: () -> Unit,
) {
    val colors = LocalUntilColors.current
    val context = LocalContext.current
    val is24Hour = DateFormat.is24HourFormat(context)
    val firstPastIndex = countdowns.indexOfFirst { daysBetween(today, it.date) < 0 }

    if (countdowns.isEmpty()) {
        EmptyHome(today = today, onNew = onNew, onPrivacy = onPrivacy)
        return
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .fillMaxHeight(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 40.dp),
    ) {
        item {
            Appear {
                HomeHeader(today = today, onNew = onNew)
            }
        }
        item { Spacer(Modifier.height(38.dp)) }
        itemsIndexed(countdowns, key = { _, item -> item.id }) { index, countdown ->
            val days = daysBetween(today, countdown.date)
            val past = days < 0
            if (index == firstPastIndex) {
                Column {
                    Spacer(Modifier.height(14.dp))
                    SectionLabel("Past")
                    Spacer(Modifier.height(2.dp))
                }
            }
            Appear(delayMillis = 50 + index * 35) {
                QuietClickable(
                    onClick = { onOpen(countdown.id) },
                    modifier = Modifier.fillMaxWidth(),
                    role = androidx.compose.ui.semantics.Role.Button,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 84.dp)
                            .padding(top = 12.dp, bottom = 12.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f).padding(end = 16.dp)) {
                            Text(
                                text = countdown.title,
                                style = UntilType.rowTitle,
                                color = if (past) colors.secondary else colors.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = formatListDate(
                                    countdown.date,
                                    countdown.time,
                                    is24Hour = is24Hour,
                                ),
                                style = UntilType.rowMeta,
                                color = colors.tertiary,
                            )
                        }
                        if (days == 0L) {
                            Text(
                                text = "Today",
                                style = UntilType.rowNumber,
                                color = colors.text,
                            )
                        } else {
                            DayCount(
                                days = days,
                                suffix = if (past) "d since" else "d",
                                color = if (past) colors.secondary else colors.text,
                                suffixColor = colors.tertiary,
                            )
                        }
                    }
                }
            }
            if (index < countdowns.lastIndex) {
                Hairline(Modifier.padding(top = 0.dp))
            }
        }
        item {
            Spacer(Modifier.height(28.dp))
            Appear(delayMillis = 90 + countdowns.size * 35) {
                Column {
                    TextAction(
                        text = "Add home screen widget",
                        onClick = onAddWidget,
                        color = colors.secondary,
                    )
                    TextAction(
                        text = "Privacy",
                        onClick = onPrivacy,
                        color = colors.secondary,
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun HomeHeader(today: LocalDate, onNew: () -> Unit, showAdd: Boolean = true) {
    val colors = LocalUntilColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = formatHeaderDate(today),
                style = UntilType.eyebrow,
                color = colors.tertiary,
            )
            Spacer(Modifier.height(9.dp))
            Text(
                text = "Until",
                style = UntilType.wordmark,
                color = colors.text,
            )
        }
        if (showAdd) {
            Box(Modifier.padding(bottom = 2.dp)) {
                PlusButton(onClick = onNew)
            }
        }
    }
}

@Composable
private fun EmptyHome(today: LocalDate, onNew: () -> Unit, onPrivacy: () -> Unit) {
    val colors = LocalUntilColors.current
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 24.dp),
        ) {
            Appear {
                HomeHeader(today = today, onNew = onNew, showAdd = false)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
            ) {
                Appear(delayMillis = 40) {
                    Column {
                        Text(
                            text = "Nothing on\nthe horizon.",
                            style = UntilType.heroTitle.copy(fontSize = 32.sp, lineHeight = 38.sp),
                            color = colors.text,
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Pick a date worth counting toward.\nIt will live quietly on your home screen.",
                            style = UntilType.body,
                            color = colors.secondary,
                        )
                        Spacer(Modifier.height(30.dp))
                        PrimaryButton(text = "New countdown", onClick = onNew)
                    }
                }
            }
            Box(Modifier.padding(bottom = 4.dp)) {
                TextAction(
                    text = "Privacy",
                    onClick = onPrivacy,
                    color = colors.secondary,
                )
            }
        }
    }
}
