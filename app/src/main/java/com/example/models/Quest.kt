package com.example

data class MainQuest(
    val id: String = "",
    val title: String = "Study CZ",
    val description: String = "Complete today's study goal",
    val progress: Float = 0f,
    val xpReward: Int = 500,
    val coinReward: Int = 200,
    val isAnimShown: Boolean = false,
    val status: QuestStatus = QuestStatus.ACTIVE,
    val targetDate: String? = null
)

enum class QuestType(val displayName: String) {
    MAIN("Main Quest"),
    WEEKLY("Weekly Quest"),
    MONTHLY("Monthly Quest"),
    SPECIAL("Special Quest")
}

enum class QuestStatus {
    ACTIVE, COMPLETED, EXPIRED
}

enum class RewardChest {
    NONE, SILVER, GOLD, EPIC
}

enum class QuestProgressType(
    val id: String,
    val title: String,
    val emoji: String,
    val description: String,
    val isAuto: Boolean,
    val defaultUnit: String
) {
    TASKS("TASKS", "Tasks", "📋", "Progress increases for completed Tasks", true, "Tasks"),
    HABITS("HABITS", "Habits", "🔥", "Progress increases for completed Habits", true, "Habits"),
    QUESTS("QUESTS", "Quests", "⚔️", "Progress increases for completed Quests", true, "Quests"),
    DAYS("DAYS", "Days", "📅", "Progress measured in completed/active days", true, "Days"),
    STREAK("STREAK", "Streak", "🔥", "Progress depends on continuous streak", true, "Days"),
    FOCUS_TIME("FOCUS_TIME", "Focus Time", "⏱", "Progress from time in Focus sessions", true, "min"),
    QUANTITY("QUANTITY", "Quantity", "🔢", "Universal numeric progress with units", false, "Times"),
    MANUAL("MANUAL", "Manual", "✋", "Manual progress management with +/- controls", false, "");

    fun localizedTitle(isUk: Boolean = false): String = when (this) {
        TASKS -> if (isUk) "Завдання" else "Tasks"
        HABITS -> if (isUk) "Звички" else "Habits"
        QUESTS -> if (isUk) "Квести" else "Quests"
        DAYS -> if (isUk) "Дні" else "Days"
        STREAK -> if (isUk) "Серія" else "Streak"
        FOCUS_TIME -> if (isUk) "Час фокусу" else "Focus Time"
        QUANTITY -> if (isUk) "Кількість" else "Quantity"
        MANUAL -> if (isUk) "Вручну" else "Manual"
    }

    fun localizedDescription(isUk: Boolean = false): String = when (this) {
        TASKS -> if (isUk) "Прогрес зростає за виконані завдання" else "Progress increases for completed Tasks"
        HABITS -> if (isUk) "Прогрес зростає за виконані звички" else "Progress increases for completed Habits"
        QUESTS -> if (isUk) "Прогрес зростає за виконані квести" else "Progress increases for completed Quests"
        DAYS -> if (isUk) "Прогрес вимірюється в активних днях" else "Progress measured in completed/active days"
        STREAK -> if (isUk) "Прогрес залежить від безперервної серії" else "Progress depends on continuous streak"
        FOCUS_TIME -> if (isUk) "Прогрес від проведеного часу в сесіях фокусу" else "Progress from time in Focus sessions"
        QUANTITY -> if (isUk) "Числовий прогрес із власними одиницями" else "Universal numeric progress with units"
        MANUAL -> if (isUk) "Керування прогресом кнопками +/-" else "Manual progress management with +/- controls"
    }

    companion object {
        fun fromString(progressType: String?, targetType: String? = null): QuestProgressType {
            val key = progressType?.uppercase()?.trim()
            if (!key.isNullOrEmpty()) {
                values().find { it.name == key || it.id == key }?.let { return it }
            }
            // Fallback for legacy targetType strings
            val legacy = targetType?.lowercase()?.trim() ?: ""
            return when {
                legacy == "tasks" -> TASKS
                legacy == "habits" -> HABITS
                legacy == "quests" -> QUESTS
                legacy == "days" -> DAYS
                legacy == "streak" -> STREAK
                legacy.contains("focus") || legacy.contains("study") -> FOCUS_TIME
                legacy == "water" || legacy == "book" || legacy == "gym" || legacy == "sleep" || legacy == "reading" -> QUANTITY
                legacy == "manual" -> MANUAL
                else -> TASKS
            }
        }
    }
}

data class Quest(
    val id: String,
    val title: String,
    val type: QuestType,
    val description: String = "",
    val targetValue: Float,
    val currentValue: Float = 0f,
    val xpReward: Int,
    val coinReward: Int,
    val chest: RewardChest = RewardChest.NONE,
    val status: QuestStatus = QuestStatus.ACTIVE,
    val targetType: String = "Tasks", // Legacy compatibility
    val progressType: String = "TASKS", // "TASKS", "HABITS", "QUESTS", "DAYS", "STREAK", "FOCUS_TIME", "QUANTITY", "MANUAL"
    val unit: String? = null,
    val streakResetMode: String = "RESET", // "RESET" or "KEEP"
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val durationText: String = "No limit",
    val isAnimShown: Boolean = false,
    val characteristic: String? = null,
    val targetDate: String? = null
) {
    val progressTypeEnum: QuestProgressType
        get() = QuestProgressType.fromString(progressType, targetType)

    val displayUnit: String
        get() = when (progressTypeEnum) {
            QuestProgressType.TASKS -> "Tasks"
            QuestProgressType.HABITS -> "Habits"
            QuestProgressType.QUESTS -> "Quests"
            QuestProgressType.DAYS -> "Days"
            QuestProgressType.STREAK -> "Days"
            QuestProgressType.FOCUS_TIME -> "min"
            QuestProgressType.QUANTITY -> unit?.ifBlank { "Times" } ?: "Times"
            QuestProgressType.MANUAL -> unit?.takeIf { it.isNotBlank() } ?: ""
        }

    val isReadyToComplete: Boolean
        get() = status == QuestStatus.ACTIVE && currentValue >= targetValue && targetValue > 0
}

object QuestDateHelper {
    private val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)

    fun getTodayDate(): String {
        return dateFormat.format(java.util.Date())
    }

    fun getTomorrowDate(): String {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
        return dateFormat.format(cal.time)
    }

    fun isQuestForToday(quest: Quest): Boolean {
        if (quest.type != QuestType.MAIN) return true
        val today = getTodayDate()
        return if (quest.targetDate != null) {
            quest.targetDate == today
        } else {
            val createdDate = dateFormat.format(java.util.Date(quest.createdAt))
            createdDate == today
        }
    }

    fun isQuestForTomorrow(quest: Quest): Boolean {
        if (quest.type != QuestType.MAIN) return false
        val tomorrow = getTomorrowDate()
        return quest.targetDate == tomorrow
    }

    fun isQuestExpired(quest: Quest): Boolean {
        if (quest.type != QuestType.MAIN) return false
        val today = getTodayDate()
        val questDate = quest.targetDate ?: dateFormat.format(java.util.Date(quest.createdAt))
        return questDate < today
    }
}
