package com.example.ui.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateFormatters {

    fun formatRelativeTimestamp(epochMillis: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - epochMillis
        return when {
            diff < 60_000L -> "Just now"
            diff < 3_600_000L -> "${diff / 60_000L}m ago"
            isSameDay(epochMillis, now) -> {
                SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(epochMillis))
            }
            else -> {
                SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(epochMillis))
            }
        }
    }

    fun formatDueDateLabel(dueUtcMidnightMillis: Long): DueDateDisplay {
        val todayLocalMidnightUtc = localTodayAsUtcMidnightMillis()
        val oneDayMillis = 86_400_000L
        return when {
            dueUtcMidnightMillis < todayLocalMidnightUtc -> {
                val formatted = formatUtcDate(dueUtcMidnightMillis)
                DueDateDisplay(text = formatted, isOverdue = true, isToday = false)
            }
            dueUtcMidnightMillis == todayLocalMidnightUtc -> {
                DueDateDisplay(text = "Today", isOverdue = false, isToday = true)
            }
            dueUtcMidnightMillis == todayLocalMidnightUtc + oneDayMillis -> {
                DueDateDisplay(text = "Tomorrow", isOverdue = false, isToday = false)
            }
            else -> {
                DueDateDisplay(
                    text = formatUtcDate(dueUtcMidnightMillis),
                    isOverdue = false,
                    isToday = false
                )
            }
        }
    }

    fun formatUtcDate(utcMillis: Long): String {
        val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        return formatter.format(Date(utcMillis))
    }

    private fun localTodayAsUtcMidnightMillis(): Long {
        val localCal = Calendar.getInstance()
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH)
            )
        }
        return utcCal.timeInMillis
    }

    private fun isSameDay(a: Long, b: Long): Boolean {
        val calA = Calendar.getInstance().apply { timeInMillis = a }
        val calB = Calendar.getInstance().apply { timeInMillis = b }
        return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
            calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
    }
}

data class DueDateDisplay(
    val text: String,
    val isOverdue: Boolean,
    val isToday: Boolean
)
