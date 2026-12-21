package com.example.models

enum class RuleGroup(val displayNameEn: String, val displayNameUk: String, val accentHex: Long) {
    BODY_HEALTH("BODY & HEALTH", "ТІЛО ТА ЗДОРОВ'Я", 0xFF38BDF8L),
    MIND_DISCIPLINE("MIND & DISCIPLINE", "РОЗУМ ТА ДИСЦИПЛІНА", 0xFFA855F7L),
    NUTRITION("NUTRITION", "ХАРЧУВАННЯ", 0xFFF43F5EL),
    FINANCE("FINANCE", "ФІНАНСИ", 0xFF10B981L);

    companion object {
        fun fromNameOrNull(raw: String?): RuleGroup? {
            if (raw.isNullOrBlank()) return null
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
        }
    }
}

enum class DailyRuleStatus {
    NOT_RECORDED,
    IN_PROGRESS,
    COMPLETED,
    VIOLATED;

    companion object {
        fun fromNameOrDefault(raw: String?): DailyRuleStatus {
            if (raw.isNullOrBlank()) return NOT_RECORDED
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NOT_RECORDED
        }
    }
}

enum class CheckInStatus {
    NOT_RECORDED,
    COMPLETED,
    VIOLATED;

    companion object {
        fun fromNameOrDefault(raw: String?): CheckInStatus {
            if (raw.isNullOrBlank()) return NOT_RECORDED
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NOT_RECORDED
        }
    }
}

data class CheckInHistoryEntry(
    val status: CheckInStatus,
    val note: String = "",
    val changedAt: Long = System.currentTimeMillis()
)

data class ManualCheckIn(
    val id: String,
    val challengeId: String,
    val objectiveId: String,
    val ruleTitle: String,
    val localDate: String,
    val status: CheckInStatus,
    val note: String = "",
    val isPrivate: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val history: List<CheckInHistoryEntry> = emptyList()
)

data class ChallengeWeekPeriod(
    val weekNumber: Int,
    val startDate: String,
    val endDate: String,
    val isPartial: Boolean = false,
    val isCurrent: Boolean = false,
    val isCompleted: Boolean = false
)

data class WeeklyReviewStatsSnapshot(
    val workoutsCount: Int = 0,
    val tasksCompletedCount: Int = 0,
    val habitsCompletionPercent: Int = 0,
    val totalFocusMinutes: Int = 0,
    val readingMinutes: Int = 0,
    val czechMinutes: Int = 0,
    val wealthExpensesCzk: Double = 0.0,
    val winterArcCompliancePercent: Float = 0f,
    val sleepTargetDays: Int = 0,
    val socialMediaWithinLimitDays: Int = 0
)

data class WeeklyReview(
    val id: String,
    val challengeId: String,
    val weekNumber: Int,
    val periodStart: String,
    val periodEnd: String,
    val wentWell: String = "",
    val failedAndWhy: String = "",
    val bestAchievement: String = "",
    val shouldImprove: String = "",
    val nextWeekGoals: List<String> = listOf("", "", ""),
    val statsSnapshot: WeeklyReviewStatsSnapshot = WeeklyReviewStatsSnapshot(),
    val completedAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class SocialMediaLimitsConfig(
    val tiktokLimitMinutes: Int = 30,
    val instagramLimitMinutes: Int = 30,
    val combinedLimitMinutes: Int = 60,
    val dayCutoffHour: Int = 0
)

data class SocialMediaDailyUsage(
    val localDate: String,
    val tiktokMinutes: Int = 0,
    val instagramMinutes: Int = 0,
    val combinedMinutes: Int = tiktokMinutes + instagramMinutes,
    val source: String = "MANUAL", // USAGE_STATS, MANUAL, MIXED
    val limits: SocialMediaLimitsConfig = SocialMediaLimitsConfig(),
    val hasUsagePermission: Boolean = false,
    val status: DailyRuleStatus = DailyRuleStatus.NOT_RECORDED
)

data class ObjectivePeriodRecord(
    val id: String,
    val challengeId: String,
    val objectiveId: String,
    val periodKey: String, // e.g., YYYY-MM-DD or W1
    val periodStart: String,
    val periodEnd: String,
    val measuredValue: Double,
    val targetValue: Double,
    val status: DailyRuleStatus,
    val detailNote: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class SportWorkout(
    val id: String,
    val title: String,
    val durationMinutes: Int,
    val dateIso: String,
    val status: String = "COMPLETED", // COMPLETED, CANCELLED
    val createdAt: Long = System.currentTimeMillis()
)

data class WinterArcOverviewStats(
    val dayNumber: Int = 1,
    val totalDays: Int = 90,
    val calendarPercent: Float = 0f,
    val overallCompliancePercent: Float = 0f,
    val completedRulesToday: Int = 0,
    val inProgressRulesToday: Int = 0,
    val violatedRulesToday: Int = 0,
    val notRecordedRulesToday: Int = 0,
    val totalWorkouts: Int = 0,
    val workoutsTarget: Int = 40,
    val thisWeekExpensesCzk: Double = 0.0,
    val weeklyBudgetLimitCzk: Double = 2000.0,
    val currentWeekPeriod: ChallengeWeekPeriod? = null,
    val weeklyReviewCompletedThisWeek: Boolean = false,
    val weekStatsSnapshot: WeeklyReviewStatsSnapshot = WeeklyReviewStatsSnapshot()
)

enum class WinterArcActivityFilter {
    ALL,
    COMPLETED,
    VIOLATIONS,
    MANUAL_CHECKINS,
    WORKOUTS,
    LEARNING,
    FINANCE
}
