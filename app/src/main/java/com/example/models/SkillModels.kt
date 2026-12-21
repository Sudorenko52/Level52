package com.example.models

import androidx.compose.ui.graphics.Color

enum class SkillCategory(
    val id: String,
    val titleEn: String,
    val titleUk: String,
    val emoji: String,
    val colorHex: Long
) {
    ALL("all", "All", "Всі", "✦", 0xFF8D6EFD),
    LIFE("life", "Life", "Життя", "🌱", 0xFF10B981),
    SPORT("sport", "Sport", "Спорт", "⚡", 0xFFEF4444),
    MIND("mind", "Mind", "Розум", "🔮", 0xFF8B5CF6),
    KNOWLEDGE("knowledge", "Knowledge", "Знання", "📖", 0xFF3B82F6),
    CAREER("career", "Career", "Кар'єра", "💼", 0xFFF59E0B);

    val color: Color
        get() = Color(colorHex)
}

data class SkillPerk(
    val unlockLevel: Int,
    val titleEn: String,
    val titleUk: String,
    val descriptionEn: String,
    val descriptionUk: String,
    val iconEmoji: String = "⭐"
)

data class SkillTrainingRecord(
    val id: String,
    val skillId: String,
    val xpGained: Int,
    val minutes: Int,
    val timestamp: Long,
    val activityName: String = ""
)

data class Skill(
    val id: String,
    val nameEn: String,
    val nameUk: String,
    val category: SkillCategory,
    val linkedAttribute: AttributeType,
    val iconEmoji: String,
    val level: Int = 1,
    val currentXp: Int = 0,
    val maxXp: Int = 100,
    val totalXp: Int = 0,
    val practiceSessionsCount: Int = 0,
    val totalPracticeMinutes: Int = 0,
    val lastPracticedTimestamp: Long = 0L,
    val isCustom: Boolean = false,
    val descriptionEn: String = "",
    val descriptionUk: String = "",
    val tags: List<String> = emptyList(),
    val weeklyXp: Int = 0,
    val colorHex: Long = 0xFF8B3DFFL,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val parentSkillId: String? = null
) {
    val accentColor: Color
        get() = Color(colorHex)

    val displayCategories: List<String>
        get() = if (tags.isNotEmpty()) tags else listOf(category.titleEn)

    val progressFraction: Float
        get() = if (maxXp > 0) (currentXp.toFloat() / maxXp.toFloat()).coerceIn(0f, 1f) else 0f

    val xpNeeded: Int
        get() = (maxXp - currentXp).coerceAtLeast(0)

    val rankTitleEn: String
        get() = when {
            level >= 50 -> "Master"
            level >= 20 -> "Expert"
            level >= 10 -> "Adept"
            level >= 5 -> "Practitioner"
            level >= 3 -> "Apprentice"
            else -> "Novice"
        }

    val rankTitleUk: String
        get() = when {
            level >= 50 -> "Майстер"
            level >= 20 -> "Експерт"
            level >= 10 -> "Адепт"
            level >= 5 -> "Практик"
            level >= 3 -> "Учень"
            else -> "Новачок"
        }

    fun localizedName(isUk: Boolean): String = if (isUk) nameUk else nameEn
    fun localizedDescription(isUk: Boolean): String = if (isUk) descriptionUk else descriptionEn
    fun localizedRank(isUk: Boolean): String = if (isUk) rankTitleUk else rankTitleEn

    fun getPerks(): List<SkillPerk> = listOf(
        SkillPerk(
            unlockLevel = 3,
            titleEn = "Apprentice Focus",
            titleUk = "Фокус Учня",
            descriptionEn = "+5% XP boost during dedicated practice sessions",
            descriptionUk = "+5% бонус XP під час цілеспрямованих тренувань",
            iconEmoji = "⚡"
        ),
        SkillPerk(
            unlockLevel = 5,
            titleEn = "Dedicated Hunter",
            titleUk = "Відданий Мисливець",
            descriptionEn = "Enhanced stat growth for ${linkedAttribute.displayName}",
            descriptionUk = "Прискорений розвиток характеристики ${linkedAttribute.displayName}",
            iconEmoji = "🔥"
        ),
        SkillPerk(
            unlockLevel = 10,
            titleEn = "Adept Mastery",
            titleUk = "Майстерність Адепта",
            descriptionEn = "Unlocks advanced drills and challenges",
            descriptionUk = "Відкриття складних вправ та викликів",
            iconEmoji = "⚔️"
        ),
        SkillPerk(
            unlockLevel = 20,
            titleEn = "Expert Synergy",
            titleUk = "Експертна Синергія",
            descriptionEn = "Significant surge to Overall Character Power",
            descriptionUk = "Суттєвий приріст до Загальної Сили персонажа",
            iconEmoji = "👑"
        ),
        SkillPerk(
            unlockLevel = 50,
            titleEn = "Legendary Master",
            titleUk = "Легендарний Майстер",
            descriptionEn = "Supreme pinnacle mastery and honorary emblem",
            descriptionUk = "Найвища вершина майстерності та почесна емблема",
            iconEmoji = "🌟"
        )
    )
}
