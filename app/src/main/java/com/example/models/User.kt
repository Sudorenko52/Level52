package com.example

data class UserStats(
    val name: String = "Anton",
    val level: Int = 1,
    val xp: Int = 0,
    val maxXp: Int = 1000,
    val coins: Int = 0,
    val streak: Int = 0,
    val selectedTitle: String = "",
    val unlockedTitles: List<String> = emptyList(),
    val unlockedBadges: List<String> = emptyList(),
    val totalXp: Int = 0,
    val avatarId: Int = 0,
    val customAvatarUri: String? = null,
    val todayXpEarned: Int = 0,
    val todayCoinsEarned: Int = 0,
    val lastShownLevel: Int = 1
)

enum class ActivityLogType {
    TASK, HABIT, QUEST, ACHIEVEMENT, FOCUS
}

enum class AppTab {
    HOME, TASKS, QUESTS, PROGRESS, PROFILE
}
