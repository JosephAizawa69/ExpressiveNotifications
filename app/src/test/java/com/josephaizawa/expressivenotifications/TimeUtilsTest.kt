package com.josephaizawa.expressivenotifications

import com.josephaizawa.expressivenotifications.util.TimeUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class TimeUtilsTest {

    @Test
    fun dayBucketLabelsTodayYesterdayAndOlder() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 26, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val sameDay = now - 2 * 60 * 60 * 1000L
        val yesterday = now - 24 * 60 * 60 * 1000L
        val earlierThisYear = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 10, 9, 30, 0)
        }.timeInMillis
        val previousYear = Calendar.getInstance().apply {
            set(2025, Calendar.JUNE, 15, 9, 30, 0)
        }.timeInMillis

        assertEquals("Today", TimeUtils.dayBucketLabel(sameDay, now, Locale.US))
        assertEquals("Yesterday", TimeUtils.dayBucketLabel(yesterday, now, Locale.US))
        assertEquals("Thu, Dec 10", TimeUtils.dayBucketLabel(earlierThisYear, now, Locale.US))
        assertEquals("Jun 15, 2025", TimeUtils.dayBucketLabel(previousYear, now, Locale.US))
    }

    @Test
    fun relativeTimeFormatsJustNowMinutesAndHours() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 26, 15, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertEquals("Just now", TimeUtils.relativeOrClockTime(now - 20_000L, now, Locale.US))
        assertEquals("5m ago", TimeUtils.relativeOrClockTime(now - 5 * 60_000L, now, Locale.US))
        assertEquals("2h ago", TimeUtils.relativeOrClockTime(now - 2 * 3_600_000L, now, Locale.US))
    }
}
