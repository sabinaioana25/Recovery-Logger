package com.example.recoverylogger.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.TimeZone

class DateTimeUtilTest {

    @Test
    fun `date has no day padding and a two digit time`() {
        assertEquals("Thu, Jan 1, 2026 09:05", formatDate(1_767_258_300_000, TimeZone.UTC))
    }
}
