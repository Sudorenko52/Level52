package com.example.models

enum class ChallengeCategory(
    val displayName: String,
    val accentHex: Long,
    val iconKey: String
) {
    ALL("All", 0xFF8D6EFDL, "grid"),
    FITNESS("Fitness", 0xFFF97316L, "fitness"),
    DISCIPLINE("Discipline", 0xFF8B5CF6L, "shield"),
    PRODUCTIVITY("Productivity", 0xFF6366F1L, "check"),
    LEARNING("Learning", 0xFF38BDF8L, "book"),
    FINANCE("Finance", 0xFF10B981L, "wallet"),
    HEALTH("Health", 0xFFF43F5EL, "heart"),
    SKILLS("Skills", 0xFFA855F7L, "spark"),
    LIFESTYLE("Lifestyle", 0xFF14B8A6L, "sun"),
    SEASONAL("Seasonal", 0xFF00E5FFL, "snowflake"),
    CUSTOM("Custom", 0xFFF59E0BL, "star");

    companion object {
        fun fromNameOrDefault(name: String?): ChallengeCategory {
            if (name.isNullOrBlank()) return DISCIPLINE
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) || it.displayName.equals(name, ignoreCase = true) }
                ?: DISCIPLINE
        }

        val discoverFilterCategories: List<ChallengeCategory> = listOf(
            ALL, FITNESS, DISCIPLINE, PRODUCTIVITY, LEARNING, FINANCE, HEALTH, SKILLS, LIFESTYLE, CUSTOM
        )

        val selectableCategories: List<ChallengeCategory> = listOf(
            FITNESS, DISCIPLINE, PRODUCTIVITY, LEARNING, FINANCE, HEALTH, SKILLS, LIFESTYLE, SEASONAL, CUSTOM
        )
    }
}

enum class ChallengeDifficulty(val displayName: String, val colorHex: Long) {
    BEGINNER("Beginner", 0xFF10B981L),
    INTERMEDIATE("Intermediate", 0xFF38BDF8L),
    HARD("Hard", 0xFFF97316L),
    EXTREME("Extreme", 0xFFEF4444L);

    companion object {
        fun fromNameOrDefault(name: String?): ChallengeDifficulty {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: INTERMEDIATE
        }
    }
}

enum class ChallengeType(val displayName: String) {
    STANDARD("Standard"),
    SEASONAL("Seasonal"),
    CUSTOM("Custom");

    companion object {
        fun fromNameOrDefault(name: String?): ChallengeType {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: STANDARD
        }
    }
}

enum class ChallengeStatus(val displayName: String) {
    NOT_STARTED("Not Started"),
    UPCOMING("Starts Soon"),
    ACTIVE("In Progress"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    CANCELLED("Cancelled");

    companion object {
        fun fromNameOrDefault(name: String?): ChallengeStatus {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: NOT_STARTED
        }
    }
}

enum class ObjectiveType(val displayName: String) {
    COUNT("Count"),
    DAILY("Daily"),
    DAILY_CHECK_IN("Daily Check-In"),
    WEEKLY("Weekly"),
    STREAK("Streak"),
    VALUE("Value"),
    DURATION("Duration"),
    COMPLETION("Completion");

    companion object {
        fun fromNameOrDefault(name: String?): ObjectiveType {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: COUNT
        }
    }
}

enum class ChallengeSourceModule(val displayName: String, val accentHex: Long) {
    TASKS("Tasks", 0xFF6366F1L),
    HABITS("Habits", 0xFF8B5CF6L),
    STREAKS("Streaks", 0xFFFF6D00L),
    SPORT("Sport", 0xFF38BDF8L),
    FOCUS("Focus", 0xFF00E5FFL),
    WEALTH("Wealth", 0xFF10B981L),
    NUTRITION("Nutrition", 0xFFFF4365L),
    SKILLS("Skills", 0xFFA855F7L),
    MEDICAL("Medical", 0xFFF43F5EL),
    ANDROID_USAGE("Device Usage", 0xFFF472B6L),
    CHALLENGE("Challenge", 0xFF00E5FFL),
    MANUAL("Manual", 0xFFF59E0BL);

    companion object {
        fun fromNameOrDefault(name: String?): ChallengeSourceModule {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: MANUAL
        }
    }
}

enum class ChallengeSourceMetric(
    val displayName: String,
    val defaultModule: ChallengeSourceModule,
    val defaultType: ObjectiveType,
    val defaultUnit: String
) {
    TASK_COMPLETED("Tasks Completed", ChallengeSourceModule.TASKS, ObjectiveType.COMPLETION, "tasks"),
    HABIT_COMPLETED("Habits Completed", ChallengeSourceModule.HABITS, ObjectiveType.DAILY, "days"),
    DAILY_HABIT_COMPLETION("All Daily Habits", ChallengeSourceModule.HABITS, ObjectiveType.DAILY, "days"),
    WORKOUT_COMPLETED("Workouts Completed", ChallengeSourceModule.SPORT, ObjectiveType.COUNT, "workouts"),
    FOCUS_SESSION_COMPLETED("Focus Sessions", ChallengeSourceModule.FOCUS, ObjectiveType.COUNT, "sessions"),
    FOCUS_MINUTES("Focus Time", ChallengeSourceModule.FOCUS, ObjectiveType.DURATION, "min"),
    READING_TIME("Reading Time", ChallengeSourceModule.FOCUS, ObjectiveType.DAILY, "days"),
    READING_DURATION("Reading Daily (15m)", ChallengeSourceModule.FOCUS, ObjectiveType.DAILY, "days"),
    CZECH_LEARNING_DURATION("Czech Learning Daily", ChallengeSourceModule.FOCUS, ObjectiveType.DAILY, "days"),
    STREAK_DAYS("Streak Maintained", ChallengeSourceModule.STREAKS, ObjectiveType.STREAK, "days"),
    MONEY_SAVED("Money Saved", ChallengeSourceModule.WEALTH, ObjectiveType.VALUE, "Kč"),
    WEEKLY_EXPENSES("Weekly Budget Limit", ChallengeSourceModule.WEALTH, ObjectiveType.WEEKLY, "weeks"),
    MEAL_LOGGED("Meals Logged", ChallengeSourceModule.NUTRITION, ObjectiveType.COUNT, "meals"),
    WATER_LITERS("Water Intake", ChallengeSourceModule.NUTRITION, ObjectiveType.DAILY, "days"),
    SKILL_XP_GAINED("Skill XP Gained", ChallengeSourceModule.SKILLS, ObjectiveType.VALUE, "XP"),
    SKILL_LEVEL_UP("Skill Level Ups", ChallengeSourceModule.SKILLS, ObjectiveType.COUNT, "levels"),
    SLEEP_LOGGED("Sleep Routine", ChallengeSourceModule.MEDICAL, ObjectiveType.DAILY, "days"),
    SLEEP_DURATION("Sleep 7+ Hours", ChallengeSourceModule.MEDICAL, ObjectiveType.DAILY, "days"),
    SOCIAL_MEDIA_LIMITS("Social Media Limits", ChallengeSourceModule.ANDROID_USAGE, ObjectiveType.DAILY, "days"),
    WEEKLY_REVIEW_COMPLETED("Weekly Review", ChallengeSourceModule.CHALLENGE, ObjectiveType.WEEKLY, "weeks"),
    NO_SUGAR_COMPLIANCE("No Sugar", ChallengeSourceModule.MANUAL, ObjectiveType.DAILY_CHECK_IN, "days"),
    NO_FAST_FOOD_COMPLIANCE("No Fast Food", ChallengeSourceModule.MANUAL, ObjectiveType.DAILY_CHECK_IN, "days"),
    NO_NNN_COMPLIANCE("No NNN", ChallengeSourceModule.MANUAL, ObjectiveType.DAILY_CHECK_IN, "days"),
    MANUAL_PROGRESS("Custom Progress", ChallengeSourceModule.MANUAL, ObjectiveType.COUNT, "units");

    companion object {
        fun fromNameOrDefault(name: String?): ChallengeSourceMetric {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: MANUAL_PROGRESS
        }

        fun metricsForModule(module: ChallengeSourceModule): List<ChallengeSourceMetric> {
            return entries.filter { it.defaultModule == module }.ifEmpty { listOf(MANUAL_PROGRESS) }
        }
    }
}

enum class ChallengeRewardType(val displayName: String) {
    XP("XP"),
    COINS("Coins"),
    TITLE("Title"),
    BADGE("Badge"),
    SKILL_XP("Skill XP");

    companion object {
        fun fromNameOrDefault(name: String?): ChallengeRewardType {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: XP
        }
    }
}

data class ChallengeObjective(
    val id: String,
    val challengeId: String,
    val title: String,
    val description: String = "",
    val type: ObjectiveType = ObjectiveType.COUNT,
    val sourceModule: ChallengeSourceModule = ChallengeSourceModule.TASKS,
    val sourceMetric: ChallengeSourceMetric = ChallengeSourceMetric.TASK_COMPLETED,
    val targetValue: Double = 10.0,
    val currentValue: Double = 0.0,
    val unit: String = "",
    val frequency: String = "TOTAL", // TOTAL, DAILY, WEEKLY
    val weight: Float = 1f,
    val completed: Boolean = false,
    val dailyThreshold: Double = 1.0, // e.g., 20 min/day for READING_TIME or 4 workouts/week for WEEKLY
    val currency: String = "",
    val skillId: String? = null,
    val iconName: String = "target",
    val detailNote: String = "",
    val ruleGroup: RuleGroup? = null,
    val isPrivate: Boolean = false,
    val dailyStatus: DailyRuleStatus = DailyRuleStatus.NOT_RECORDED,
    val statusBadgeText: String = ""
) {
    val progressRatio: Float
        get() = if (targetValue <= 0.0) 0f else (currentValue / targetValue).toFloat().coerceIn(0f, 1f)

    fun formattedProgress(): String {
        val cur = formatNumber(currentValue)
        val tgt = formatNumber(targetValue)
        val suffix = when {
            currency.isNotBlank() -> " $currency"
            unit.isNotBlank() -> " $unit"
            else -> ""
        }
        return "$cur / $tgt$suffix"
    }

    private fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.1f", value)
        }
    }
}

data class ChallengeRule(
    val id: String,
    val iconName: String,
    val title: String,
    val description: String,
    val linkedObjectiveId: String? = null,
    val progressText: String = "",
    val isCompleted: Boolean = false,
    val ruleGroup: RuleGroup? = null,
    val isPrivate: Boolean = false,
    val dailyStatus: DailyRuleStatus = DailyRuleStatus.NOT_RECORDED
)

data class ChallengeReward(
    val id: String,
    val type: ChallengeRewardType,
    val value: String, // numeric string for XP/COINS/SKILL_XP, or title/badge name
    val label: String = "",
    val claimed: Boolean = false,
    val skillId: String? = null
) {
    val numericValue: Int
        get() = value.toIntOrNull() ?: 0

    fun displayBadgeText(): String = when (type) {
        ChallengeRewardType.XP -> "+$value XP"
        ChallengeRewardType.COINS -> "+$value Coins"
        ChallengeRewardType.TITLE -> "Title: $value"
        ChallengeRewardType.BADGE -> "Badge: $value"
        ChallengeRewardType.SKILL_XP -> "+$value ${label.ifBlank { "Skill" }} XP"
    }
}

data class ChallengeActivityEntry(
    val id: String,
    val eventId: String,
    val challengeId: String,
    val title: String,
    val subtitle: String,
    val deltaText: String,
    val dateIso: String,
    val timestamp: Long,
    val sourceModule: ChallengeSourceModule,
    val sourceMetric: ChallengeSourceMetric
)

data class Challenge(
    val id: String,
    val userId: String = "default_user_id",
    val templateId: String? = null,
    val title: String,
    val description: String,
    val icon: String = "trophy",
    val coverImage: String = "", // e.g. "img_winter_arc_banner" or gradient preset key
    val category: ChallengeCategory = ChallengeCategory.DISCIPLINE,
    val tags: List<String> = emptyList(),
    val difficulty: ChallengeDifficulty = ChallengeDifficulty.INTERMEDIATE,
    val type: ChallengeType = ChallengeType.STANDARD,
    val startDate: String, // ISO yyyy-MM-dd (local device date)
    val endDate: String,   // ISO yyyy-MM-dd (local device date)
    val durationDays: Int = 30,
    val status: ChallengeStatus = ChallengeStatus.NOT_STARTED,
    val objectives: List<ChallengeObjective> = emptyList(),
    val rules: List<ChallengeRule> = emptyList(),
    val rewards: List<ChallengeReward> = emptyList(),
    val progress: Float = 0f, // 0f..1f calculated by ChallengeEngine
    val accentColorHex: Long = category.accentHex,
    val linkedAttribute: String? = null,
    val notificationsEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val joinedAt: Long? = null,
    val completedAt: Long? = null,
    val rewardClaimed: Boolean = false,
    val isFeatured: Boolean = false,
    val isTemplate: Boolean = false,
    val allowRestart: Boolean = true,
    val notifiedMilestones: Set<String> = emptySet(),
    val timezone: String = java.util.TimeZone.getDefault().id
) {
    val xpRewardTotal: Int
        get() = rewards.filter { it.type == ChallengeRewardType.XP }.sumOf { it.numericValue }

    val coinRewardTotal: Int
        get() = rewards.filter { it.type == ChallengeRewardType.COINS }.sumOf { it.numericValue }

    val titleReward: String?
        get() = rewards.firstOrNull { it.type == ChallengeRewardType.TITLE }?.value

    val badgeReward: String?
        get() = rewards.firstOrNull { it.type == ChallengeRewardType.BADGE }?.value
}

data class ChallengeDashboardStats(
    val activeCount: Int = 0,
    val totalCompletedCount: Int = 0,
    val currentChallengeStreakDays: Int = 0
)
