package com.example.recoverylogger.util

import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime

private val entryDateFormat = LocalDateTime.Format {
    dayOfWeek(DayOfWeekNames.ENGLISH_ABBREVIATED)
    chars(", ")
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    char(' ')
    day(Padding.NONE)
    chars(", ")
    year()
    char(' ')
    hour()
    char(':')
    minute()
}

/** Formats epoch milliseconds like "Thu, Jan 1, 2026 09:05". */
fun formatDate(
    timestamp: Long,
    timeZone: TimeZone = TimeZoneContext.System.currentTimeZone()
): String = entryDateFormat.format(Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(timeZone))
