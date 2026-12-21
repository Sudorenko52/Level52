package com.example.models

import androidx.compose.ui.graphics.Color

enum class AttributeType(
    val id: String,
    val displayName: String,
    val defaultLevel: Int,
    val defaultXp: Int,
    val defaultMaxXp: Int,
    val defaultTodayXp: Int,
    val defaultWeekXp: Int,
    val defaultAllTimeXp: Int,
    val colorHex: Long,
    val description: String,
    val primaryIconEmoji: String
) {
    STRENGTH(
        id = "strength",
        displayName = "Strength",
        defaultLevel = 1,
        defaultXp = 0,
        defaultMaxXp = 100,
        defaultTodayXp = 0,
        defaultWeekXp = 0,
        defaultAllTimeXp = 0,
        colorHex = 0xFFFF3B30, // Red
        description = "Represents your physical power and ability.",
        primaryIconEmoji = "💪"
    ),
    INTELLIGENCE(
        id = "intelligence",
        displayName = "Intelligence",
        defaultLevel = 1,
        defaultXp = 0,
        defaultMaxXp = 100,
        defaultTodayXp = 0,
        defaultWeekXp = 0,
        defaultAllTimeXp = 0,
        colorHex = 0xFF007AFF, // Blue
        description = "Represents your knowledge, learning and mental growth.",
        primaryIconEmoji = "🧠"
    ),
    DISCIPLINE(
        id = "discipline",
        displayName = "Discipline",
        defaultLevel = 1,
        defaultXp = 0,
        defaultMaxXp = 100,
        defaultTodayXp = 0,
        defaultWeekXp = 0,
        defaultAllTimeXp = 0,
        colorHex = 0xFFFFCC00, // Gold
        description = "Represents your self-control, consistency and willpower.",
        primaryIconEmoji = "🎯"
    ),
    VITALITY(
        id = "vitality",
        displayName = "Vitality",
        defaultLevel = 1,
        defaultXp = 0,
        defaultMaxXp = 100,
        defaultTodayXp = 0,
        defaultWeekXp = 0,
        defaultAllTimeXp = 0,
        colorHex = 0xFF34C759, // Green
        description = "Represents your health, energy and overall well-being.",
        primaryIconEmoji = "❤️"
    ),
    WEALTH(
        id = "wealth",
        displayName = "Wealth",
        defaultLevel = 1,
        defaultXp = 0,
        defaultMaxXp = 100,
        defaultTodayXp = 0,
        defaultWeekXp = 0,
        defaultAllTimeXp = 0,
        colorHex = 0xFFFF9500, // Orange
        description = "Represents your financial knowledge and management.",
        primaryIconEmoji = "💰"
    ),
    CHARISMA(
        id = "charisma",
        displayName = "Charisma",
        defaultLevel = 1,
        defaultXp = 0,
        defaultMaxXp = 100,
        defaultTodayXp = 0,
        defaultWeekXp = 0,
        defaultAllTimeXp = 0,
        colorHex = 0xFFAF52DE, // Purple
        description = "Represents your social skills and ability to connect.",
        primaryIconEmoji = "✨"
    );

    val color: Color
        get() = Color(colorHex)

    val emoji: String
        get() = primaryIconEmoji
}

data class CharacterAttributeState(
    val type: AttributeType,
    val level: Int = type.defaultLevel,
    val currentXp: Int = type.defaultXp,
    val maxXp: Int = type.defaultMaxXp,
    val todayXp: Int = type.defaultTodayXp,
    val weekXp: Int = type.defaultWeekXp,
    val allTimeXp: Int = type.defaultAllTimeXp
) {
    val progressFraction: Float
        get() = if (maxXp > 0) (currentXp.toFloat() / maxXp.toFloat()).coerceIn(0f, 1f) else 0f

    val xpNeededForNextLevel: Int
        get() = (maxXp - currentXp).coerceAtLeast(0)

    val color: Color
        get() = Color(type.colorHex)
}

data class IncreaseActivity(
    val id: String,
    val title: String,
    val emoji: String,
    val primaryXpGain: Int = 8,
    val secondaryXpGain: Int = 2
)

object AttributeActivities {
    fun getActivitiesFor(type: AttributeType): List<IncreaseActivity> {
        return when (type) {
            AttributeType.STRENGTH -> listOf(
                IncreaseActivity("str_gym", "Gym Workouts", "🏋️", 10, 2),
                IncreaseActivity("str_calis", "Calisthenics", "🤸", 8, 2),
                IncreaseActivity("str_boxing", "Boxing / Martial Arts", "🥊", 12, 3),
                IncreaseActivity("str_tasks", "Strength Tasks", "📋", 6, 2)
            )
            AttributeType.INTELLIGENCE -> listOf(
                IncreaseActivity("int_read", "Reading", "📚", 8, 2),
                IncreaseActivity("int_course", "Courses / Learning", "🎓", 10, 2),
                IncreaseActivity("int_prog", "Programming", "💻", 12, 3),
                IncreaseActivity("int_focus", "Focus Sessions", "🎯", 10, 3),
                IncreaseActivity("int_lang", "Language Learning", "🅰️", 8, 2)
            )
            AttributeType.DISCIPLINE -> listOf(
                IncreaseActivity("disc_tasks", "Complete Tasks", "☑️", 8, 2),
                IncreaseActivity("disc_habits", "Build Habits", "🔄", 10, 2),
                IncreaseActivity("disc_streaks", "Maintain Streaks", "🔥", 12, 3),
                IncreaseActivity("disc_quests", "Daily / Weekly Quests", "🚩", 10, 2),
                IncreaseActivity("disc_main", "Main Quest Progress", "🎯", 15, 5)
            )
            AttributeType.VITALITY -> listOf(
                IncreaseActivity("vit_sleep", "Sleep", "🌙", 10, 2),
                IncreaseActivity("vit_nutr", "Healthy Nutrition", "🍎", 8, 2),
                IncreaseActivity("vit_water", "Drink Water", "💧", 6, 1),
                IncreaseActivity("vit_cardio", "Cardio / Steps", "🏃", 10, 2),
                IncreaseActivity("vit_recov", "Recovery", "🍃", 8, 2)
            )
            AttributeType.WEALTH -> listOf(
                IncreaseActivity("wlt_expenses", "Track Expenses", "📊", 8, 2),
                IncreaseActivity("wlt_budget", "Budgeting", "👛", 10, 2),
                IncreaseActivity("wlt_save", "Save Money", "🐷", 12, 3),
                IncreaseActivity("wlt_invest", "Investing", "📈", 15, 3),
                IncreaseActivity("wlt_goals", "Financial Goals", "🎯", 10, 2)
            )
            AttributeType.CHARISMA -> listOf(
                IncreaseActivity("cha_meet", "Meet People", "👥", 10, 2),
                IncreaseActivity("cha_network", "Networking", "🤝", 12, 3),
                IncreaseActivity("cha_speak", "Public Speaking", "🎤", 15, 4),
                IncreaseActivity("cha_help", "Help Others", "🩵", 8, 2),
                IncreaseActivity("cha_tasks", "Social Tasks", "💬", 6, 2)
            )
        }
    }
}
