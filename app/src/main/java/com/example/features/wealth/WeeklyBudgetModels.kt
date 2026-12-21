package com.example.features.wealth

import com.example.database.WeeklyBudgetEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object WeekUtils {
    /**
     * Returns the start (Monday 00:00:00.000) and end (Sunday 23:59:59.999) timestamps
     * for the calendar week containing the given timestamp.
     */
    fun getWeekBounds(timestamp: Long = System.currentTimeMillis()): Pair<Long, Long> {
        val cal = Calendar.getInstance(Locale.getDefault())
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.timeInMillis = timestamp

        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val daysFromMonday = when (dayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
        cal.add(Calendar.DAY_OF_YEAR, -daysFromMonday)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startMillis = cal.timeInMillis

        cal.add(Calendar.DAY_OF_YEAR, 6)
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val endMillis = cal.timeInMillis

        return Pair(startMillis, endMillis)
    }

    /**
     * Formats a week range into a string like "Sep 14 – Sep 20"
     */
    fun formatWeekRange(startMillis: Long, endMillis: Long): String {
        val startMonthFormat = SimpleDateFormat("MMM d", Locale.ENGLISH)
        val endMonthFormat = SimpleDateFormat("MMM d", Locale.ENGLISH)
        return "${startMonthFormat.format(Date(startMillis))} – ${endMonthFormat.format(Date(endMillis))}"
    }

    /**
     * Generates a stable unique key for a week, e.g. "2026-W38"
     */
    fun getWeekKey(timestamp: Long = System.currentTimeMillis()): String {
        val (startMillis, _) = getWeekBounds(timestamp)
        val cal = Calendar.getInstance(Locale.ENGLISH)
        cal.timeInMillis = startMillis
        val year = cal.get(Calendar.YEAR)
        val weekOfYear = cal.get(Calendar.WEEK_OF_YEAR)
        return String.format(Locale.US, "%04d-W%02d", year, weekOfYear)
    }
}

data class WeeklyBudgetSummary(
    val budget: WeeklyBudgetEntity? = null,
    val weekKey: String = "",
    val weekLabel: String = "",
    val budgetAmount: Double = 0.0,
    val spentAmount: Double = 0.0,
    val remainingAmount: Double = 0.0,
    val progressPercent: Int = 0,
    val isOverBudget: Boolean = false,
    val overBudgetAmount: Double = 0.0,
    val currency: String = "Kč",
    val hasBudget: Boolean = false
)

data class WeeklyBudgetHistoryItem(
    val budget: WeeklyBudgetEntity,
    val weekLabel: String,
    val budgetAmount: Double,
    val spentAmount: Double,
    val progressPercent: Int,
    val isOverBudget: Boolean,
    val overBudgetAmount: Double,
    val currency: String
)
