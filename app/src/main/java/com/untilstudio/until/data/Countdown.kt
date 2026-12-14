package com.untilstudio.until.data

import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

/** A single countdown. Dates are civil dates, so they are timezone-safe. */
data class Countdown(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val date: LocalDate,
    val time: LocalTime? = null,
    val colorKey: String = "ink",
)
