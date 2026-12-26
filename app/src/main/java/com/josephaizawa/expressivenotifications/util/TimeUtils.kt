package com.josephaizawa.expressivenotifications.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TimeUtils {

    fun dayBucketLabel(timestampMs: Long, nowMs: Long = System.currentTimeMillis(), locale: Locale = Locale.getDefault()): String {
        val calNow = Calendar.getInstance().apply { timeInMillis = nowMs }
        val calThen = Calendar.getInstance().apply { timeInMillis = timestampMs }

        return when {
            isSameDay(calNow, calThen) -> "Today"
            isYesterday(calNow, calThen) -> "Yesterday"
            calNow.get(Calendar.YEAR) == calThen.get(Calendar.YEAR) -> {
                SimpleDateFormat("EEE, MMM d", locale).format(Date(timestampMs))
            }
            else -> {
                SimpleDateFormat("MMM d, yyyy", locale).format(Date(timestampMs))
            }
        }
    }

    fun relativeOrClockTime(timestampMs: Long, nowMs: Long = System.currentTimeMillis(), locale: Locale = Locale.getDefault()): String {
        val diffMs = (nowMs - timestampMs).coerceAtLeast(0L)
        val minutes = diffMs / 60_000L
        val hours = minutes / 60L

        return when {
            minutes < 1L -> "Just now"
            minutes < 60L -> "${minutes}m ago"
            hours < 6L && isSameDay(timestampMs, nowMs) -> "${hours}h ago"
            else -> SimpleDateFormat("h:mm a", locale).format(Date(timestampMs))
        }
    }

    fun fullDateTime(timestampMs: Long, locale: Locale = Locale.getDefault()): String {
        return SimpleDateFormat("MMM d, yyyy • h:mm:ss a", locale).format(Date(timestampMs))
    }

    private fun isSameDay(aMs: Long, bMs: Long): Boolean {
        val a = Calendar.getInstance().apply { timeInMillis = aMs }
        val b = Calendar.getInstance().apply { timeInMillis = bMs }
        return isSameDay(a, b)
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(now: Calendar, then: Calendar): Boolean {
        val yesterday = (now.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return isSameDay(yesterday, then)
    }
}
