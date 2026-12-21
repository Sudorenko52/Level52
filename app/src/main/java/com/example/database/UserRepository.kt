package com.example.database

import com.example.UserStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepository(private val db: AppDatabase) {
    private val userDao = db.userDao()
    private val settingsDao = db.settingsDao()
    private val achievementDao = db.achievementDao()

    val userStatsFlow: Flow<UserStats?> = userDao.getUserFlow().map { entity ->
        entity?.let {
            UserStats(
                name = it.name,
                level = it.level,
                xp = it.xp,
                maxXp = 1000,
                coins = it.coins,
                streak = it.currentStreak,
                selectedTitle = it.selectedTitle,
                unlockedTitles = if (it.unlockedTitlesJson.isEmpty()) emptyList() else it.unlockedTitlesJson.split("|"),
                unlockedBadges = if (it.unlockedBadgesJson.isEmpty()) emptyList() else it.unlockedBadgesJson.split("|"),
                totalXp = it.totalXp,
                avatarId = if (it.avatar.toIntOrNull() != null) it.avatar.toInt() else -1,
                customAvatarUri = if (it.avatar.toIntOrNull() == null) it.avatar else null,
                todayXpEarned = it.todayXpEarned,
                todayCoinsEarned = it.todayCoinsEarned,
                lastShownLevel = it.lastShownLevel
            )
        }
    }

    suspend fun getUserStatsDirect(): UserStats? {
        val entity = userDao.getUserDirect() ?: return null
        return UserStats(
            name = entity.name,
            level = entity.level,
            xp = entity.xp,
            maxXp = 1000,
            coins = entity.coins,
            streak = entity.currentStreak,
            selectedTitle = entity.selectedTitle,
            unlockedTitles = if (entity.unlockedTitlesJson.isEmpty()) emptyList() else entity.unlockedTitlesJson.split("|"),
            unlockedBadges = if (entity.unlockedBadgesJson.isEmpty()) emptyList() else entity.unlockedBadgesJson.split("|"),
            totalXp = entity.totalXp,
            avatarId = if (entity.avatar.toIntOrNull() != null) entity.avatar.toInt() else -1,
            customAvatarUri = if (entity.avatar.toIntOrNull() == null) entity.avatar else null,
            todayXpEarned = entity.todayXpEarned,
            todayCoinsEarned = entity.todayCoinsEarned,
            lastShownLevel = entity.lastShownLevel
        )
    }

    private fun checkAndAwardLevelTitles(stats: UserStats): UserStats {
        val levelTitles = mapOf(
            5 to "「Awakened」",
            10 to "「Hunter」",
            20 to "「Pathfinder」",
            35 to "「Relentless」",
            50 to "「Limit Breaker」",
            65 to "「Abyss Walker」",
            80 to "「World Ascendant」",
            100 to "「The Honoured One」"
        )
        val currentTitles = stats.unlockedTitles.filter { it.isNotEmpty() }.toMutableList()
        var coinsAwarded = 0
        for ((milestoneLevel, title) in levelTitles) {
            if (stats.level >= milestoneLevel && !currentTitles.contains(title)) {
                currentTitles.add(title)
                coinsAwarded += 500
            }
        }
        return if (coinsAwarded > 0) {
            stats.copy(
                unlockedTitles = currentTitles,
                coins = stats.coins + coinsAwarded,
                todayCoinsEarned = stats.todayCoinsEarned + coinsAwarded
            )
        } else {
            stats.copy(unlockedTitles = currentTitles)
        }
    }

    suspend fun saveUserStats(stats: UserStats) {
        val processedStats = checkAndAwardLevelTitles(stats)
        val existing = userDao.getUserDirect()
        val userId = existing?.id ?: "default_user_id"
        val entity = UserEntity(
            id = userId,
            name = processedStats.name,
            avatar = processedStats.customAvatarUri ?: processedStats.avatarId.toString(),
            level = processedStats.level,
            xp = processedStats.xp,
            coins = processedStats.coins,
            currentStreak = processedStats.streak,
            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            selectedTitle = processedStats.selectedTitle,
            unlockedTitlesJson = processedStats.unlockedTitles.joinToString("|"),
            unlockedBadgesJson = processedStats.unlockedBadges.joinToString("|"),
            totalXp = processedStats.totalXp,
            todayXpEarned = processedStats.todayXpEarned,
            todayCoinsEarned = processedStats.todayCoinsEarned,
            lastShownLevel = processedStats.lastShownLevel
        )
        if (existing != null) {
            userDao.updateUser(entity)
        } else {
            userDao.insertUser(entity)
        }
    }

    suspend fun updateLastShownLevel(level: Int) {
        val existing = getUserStatsDirect() ?: return
        saveUserStats(existing.copy(lastShownLevel = level))
    }

    val settingsFlow: Flow<SettingsEntity?> = settingsDao.getSettingsFlow()

    suspend fun saveSettings(settings: SettingsEntity) {
        settingsDao.insertSettings(settings)
    }

    val allAchievementsFlow: Flow<List<AchievementEntity>> = achievementDao.getAllAchievementsFlow()

    suspend fun updateAchievement(achievement: AchievementEntity) {
        achievementDao.updateAchievement(achievement)
    }

    suspend fun insertAchievements(achievements: List<AchievementEntity>) {
        achievementDao.insertAchievements(achievements)
    }
}
