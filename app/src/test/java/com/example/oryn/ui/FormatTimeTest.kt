package com.example.oryn.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatTimeTest {

    private fun assertTime(expected: String, minutes: Int) =
        assertEquals(expected.replace(' ', Typography.nbsp), formatTime(minutes))

    @Test fun timesUseAmAndPm() {
        assertTime("12:00 AM", 0)
        assertTime("8:05 AM", 8 * 60 + 5)
        assertTime("11:59 AM", 12 * 60 - 1)
        assertTime("12:00 PM", 12 * 60)
        assertTime("12:30 PM", 12 * 60 + 30)
        assertTime("6:00 PM", 18 * 60)
        assertTime("11:59 PM", 24 * 60 - 1)
    }
}
