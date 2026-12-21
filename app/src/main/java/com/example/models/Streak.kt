package com.example.models

import com.example.utils.PlannerDateHelper
import java.util.Calendar

enum class StreakFrequencyType(val displayNameUk: String, val displayNameEn: String) {
    EVERY_DAY("Щодня", "Every day"),
    SPECIFIC_DAYS("Певні дні", "Specific days"),
    WEEKLY("Раз на тиждень", "Weekly")
}

enum class StreakStatus(val displayNameUk: String, val displayNameEn: String) {
    ACTIVE("ACTIVE", "ACTIVE"),
    AT_RISK("AT RISK", "AT RISK"),
    BROKEN("BROKEN", "BROKEN")
}

enum class StreakLinkedType {
    NONE,
    HABIT,
    TASK
}

data class StreakItem(
    val id: String,
    val name: String,
    val iconName: String = "Flame", // Flame, Workout, Reading, Meditation, Water, Sleep, Code, Running, Brain
    val colorHex: Long = 0xFF8B5CF6,
    val frequencyType: StreakFrequencyType = StreakFrequencyType.EVERY_DAY,
    val selectedDays: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7), // 1 = Mon, 7 = Sun
    val goalDescription: String = "Complete",
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalCompletions: Int = 0,
    val linkedType: StreakLinkedType = StreakLinkedType.NONE,
    val linkedId: String? = null,
    val streakStartDate: String? = null,
    val lastCompletedDate: String? = null,
    val completionDates: List<String> = emptyList(), // ISO dates: "YYYY-MM-DD"
    val tags: List<String> = emptyList(),
    val characterAttribute: String? = "discipline",
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Calculates the true consecutive streak ending at today (or yesterday if today is still pending).
     * Any MISSED scheduled day breaks the streak.
     */
    fun calculateCurrentStreak(todayIso: String = PlannerDateHelper.getTodayIso()): Int {
        val completedSet = (completionDates + listOfNotNull(lastCompletedDate)).toSet()
        val isDoneToday = isCompletedOn(todayIso)

        // If today is completed, continuous run starts at today.
        // If today is NOT completed yet: today is PENDING.
        // Check if yesterday was scheduled:
        // If yesterday was scheduled and NOT completed, yesterday was MISSED -> streak is 0 (broken)!
        val startDateIso = if (isDoneToday) {
            todayIso
        } else {
            val yesterdayIso = PlannerDateHelper.addDays(todayIso, -1)
            val yesterdayDow = PlannerDateHelper.getDayOfWeek1to7(yesterdayIso)
            val isYesterdayScheduled = frequencyType != StreakFrequencyType.SPECIFIC_DAYS || selectedDays.contains(yesterdayDow)
            if (isYesterdayScheduled && !isCompletedOn(yesterdayIso)) {
                return 0
            }
            yesterdayIso
        }

        var count = 0
        var checkDate = startDateIso

        for (i in 0 until 3650) {
            val dow = PlannerDateHelper.getDayOfWeek1to7(checkDate)
            val isScheduled = frequencyType != StreakFrequencyType.SPECIFIC_DAYS || selectedDays.contains(dow)

            if (isScheduled) {
                if (isCompletedOn(checkDate)) {
                    count++
                } else {
                    // Scheduled day was missed! Missed always breaks the continuous streak.
                    break
                }
            }
            checkDate = PlannerDateHelper.addDays(checkDate, -1)
        }

        return count
    }

    /**
     * Dynamically determines the status of this streak for today
     */
    fun getDynamicStatus(todayIso: String = PlannerDateHelper.getTodayIso()): StreakStatus {
        val isCompletedToday = isCompletedOn(todayIso)
        if (isCompletedToday) {
            return StreakStatus.ACTIVE
        }

        val yesterdayIso = PlannerDateHelper.addDays(todayIso, -1)
        val yesterdayDow = PlannerDateHelper.getDayOfWeek1to7(yesterdayIso)
        val isYesterdayScheduled = frequencyType != StreakFrequencyType.SPECIFIC_DAYS || selectedDays.contains(yesterdayDow)

        if (isYesterdayScheduled) {
            val isCompletedYesterday = isCompletedOn(yesterdayIso)
            return if (isCompletedYesterday) StreakStatus.AT_RISK else StreakStatus.BROKEN
        }

        // For non-daily schedules where yesterday was not scheduled, check previous scheduled day
        var checkDate = yesterdayIso
        var wasScheduledAndDone = false
        for (i in 0 until 14) {
            val dow = PlannerDateHelper.getDayOfWeek1to7(checkDate)
            if (selectedDays.contains(dow)) {
                wasScheduledAndDone = isCompletedOn(checkDate)
                break
            }
            checkDate = PlannerDateHelper.addDays(checkDate, -1)
        }

        return if (wasScheduledAndDone) StreakStatus.AT_RISK else StreakStatus.BROKEN
    }

    /**
     * Checks whether the action was completed on a specific ISO date
     */
    fun isCompletedOn(dateIso: String): Boolean {
        return completionDates.contains(dateIso) || lastCompletedDate == dateIso
    }

    /**
     * Formats frequency for display
     */
    fun formatFrequency(isUk: Boolean): String {
        return when (frequencyType) {
            StreakFrequencyType.EVERY_DAY -> if (isUk) "Щодня" else "Every day"
            StreakFrequencyType.WEEKLY -> if (isUk) "Раз на тиждень" else "Weekly"
            StreakFrequencyType.SPECIFIC_DAYS -> {
                if (selectedDays.size == 7) {
                    if (isUk) "Щодня" else "Every day"
                } else if (selectedDays == listOf(1, 2, 3, 4, 5)) {
                    if (isUk) "Будні (Пн-Пт)" else "Weekdays (Mon-Fri)"
                } else if (selectedDays == listOf(6, 7)) {
                    if (isUk) "Вихідні (Сб-Нд)" else "Weekends (Sat-Sun)"
                } else {
                    val dayNames = if (isUk) {
                        listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Нд")
                    } else {
                        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    }
                    selectedDays.sorted().mapNotNull { dayIndex ->
                        if (dayIndex in 1..7) dayNames[dayIndex - 1] else null
                    }.joinToString(", ")
                }
            }
        }
    }
}
