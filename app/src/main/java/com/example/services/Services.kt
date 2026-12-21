package com.example.services

import android.content.Context
import com.example.UserStats
import com.example.PriorityTask
import com.example.Habit
import com.example.Quest
import com.example.QuestType
import com.example.QuestStatus
import com.example.RewardChest
import com.example.QuestProgressType
import com.example.QuestDateHelper
import com.example.database.TaskRepository
import com.example.database.HabitRepository
import com.example.database.QuestRepository
import com.example.database.UserRepository
import com.example.database.StatisticsRepository
import com.example.database.ActivityLogEntity
import com.example.ActivityLogType
import java.util.UUID

// =====================================================================================
// 1. XP SERVICE
// =====================================================================================
class XPService {
    fun calculateTaskXp(task: PriorityTask): Int {
        return task.xpReward
    }

    fun calculateHabitXp(habit: Habit): Int {
        return habit.xpReward
    }
}

// =====================================================================================
// 2. COIN SERVICE
// =====================================================================================
class CoinService {
    fun calculateTaskCoins(task: PriorityTask): Int {
        return task.coinReward
    }

    fun calculateHabitCoins(habit: Habit): Int {
        return habit.coinReward
    }

    fun calculateHabitPenalty(habit: Habit): Int {
        return if (habit.isPenaltyEnabled) habit.coinReward else 0
    }
}

// =====================================================================================
// 3. LEVEL SERVICE
// =====================================================================================
class LevelService {
    fun checkLevelUp(currentLevel: Int, currentXp: Int, xpGained: Int): Pair<Int, Int> {
        var nextXp = currentXp + xpGained
        var nextLevel = currentLevel
        val maxXp = 1000

        while (nextXp >= maxXp) {
            nextXp -= maxXp
            nextLevel += 1
        }
        while (nextXp < 0 && nextLevel > 1) {
            nextLevel -= 1
            nextXp += maxXp
        }
        if (nextXp < 0) {
            nextXp = 0
        }
        return Pair(nextLevel, nextXp)
    }
}

// =====================================================================================
// 4. STREAK SERVICE
// =====================================================================================
class StreakService {
    fun updateStreak(stats: UserStats, activityHappenedToday: Boolean): UserStats {
        // Simple streak logic: if an activity happened, we make sure streak is at least 1, or increment
        val currentStreak = stats.streak
        val nextStreak = if (activityHappenedToday) {
            if (currentStreak == 0) 1 else currentStreak
        } else {
            currentStreak
        }
        return stats.copy(streak = nextStreak)
    }

    fun incrementStreak(stats: UserStats): UserStats {
        return stats.copy(streak = stats.streak + 1)
    }
}

// =====================================================================================
// 5. ACHIEVEMENT SERVICE
// =====================================================================================
class AchievementService {
    fun checkAchievements(stats: UserStats, allTasks: List<PriorityTask>): UserStats {
        val completedCount = allTasks.count { it.completed }
        val titles = stats.unlockedTitles.toMutableList()
        val badges = stats.unlockedBadges.toMutableList()

        if (completedCount >= 1 && !badges.contains("First Steps")) {
            badges.add("First Steps")
        }
        if (completedCount >= 10 && !badges.contains("10 Tasks")) {
            badges.add("10 Tasks")
            if (!titles.contains("Task Master")) {
                titles.add("Task Master")
            }
        }
        if (stats.streak >= 7 && !badges.contains("7 Day Streak")) {
            badges.add("7 Day Streak")
            if (!titles.contains("Streak Warrior")) {
                titles.add("Streak Warrior")
            }
        }
        if (stats.level >= 5 && !titles.contains("High Leveler")) {
            titles.add("High Leveler")
        }

        return stats.copy(
            unlockedTitles = titles,
            unlockedBadges = badges
        )
    }
}

// =====================================================================================
// 6. QUEST ENGINE
// =====================================================================================
class QuestEngine(
    private val questRepository: QuestRepository,
    private val userRepository: UserRepository,
    private val statisticsRepository: StatisticsRepository,
    private val xpService: XPService,
    private val coinService: CoinService,
    private val levelService: LevelService,
    private val context: Context? = null
) {
    suspend fun triggerQuestEngineForTask(task: PriorityTask) {
        if (!task.completed) return
        val questsList = questRepository.getAllQuestsDirect()

        questsList.forEach { quest ->
            if (quest.status != QuestStatus.ACTIVE) return@forEach
            if (quest.type == QuestType.MAIN && !QuestDateHelper.isQuestForToday(quest)) return@forEach

            var increment = 0f
            val isTaskType = quest.progressTypeEnum == QuestProgressType.TASKS || quest.targetType.equals("Tasks", ignoreCase = true)

            if (isTaskType) {
                val allTaskTags = task.tags + task.iconName + task.title
                if (quest.tags.isEmpty() || allTaskTags.any { tag -> quest.tags.any { it.equals(tag, ignoreCase = true) } }) {
                    increment = 1f
                }
            } else if (quest.targetType.equals("XP Gained", ignoreCase = true)) {
                increment = task.xpReward.toFloat()
            } else if (quest.progressTypeEnum == QuestProgressType.DAYS) {
                increment = 1f
            } else {
                val allTaskTags = task.tags + task.iconName + task.title
                if (quest.tags.any { tag -> allTaskTags.any { it.equals(tag, ignoreCase = true) } } || quest.targetType.equals(task.iconName, ignoreCase = true)) {
                    increment = 1f
                }
            }

            if (increment > 0f) {
                applyQuestIncrement(quest, increment)
            }
        }
    }

    suspend fun triggerQuestEngineForHabit(habit: Habit, incrementedAmount: Float) {
        val questsList = questRepository.getAllQuestsDirect()

        questsList.forEach { quest ->
            if (quest.status != QuestStatus.ACTIVE) return@forEach
            if (quest.type == QuestType.MAIN && !QuestDateHelper.isQuestForToday(quest)) return@forEach

            var increment = 0f
            val isHabitType = quest.progressTypeEnum == QuestProgressType.HABITS || quest.targetType.equals("Habits", ignoreCase = true)

            if (isHabitType) {
                val allHabitTags = habit.tags + habit.iconName + habit.title
                if (quest.tags.isEmpty() || allHabitTags.any { tag -> quest.tags.any { it.equals(tag, ignoreCase = true) } }) {
                    if (habit.completed || incrementedAmount > 0f) {
                        increment = 1f
                    }
                }
            } else if (quest.targetType.equals("XP Gained", ignoreCase = true)) {
                if (habit.completed) {
                    increment = habit.xpReward.toFloat()
                }
            } else if (quest.targetType.equals(habit.iconName, ignoreCase = true) || quest.targetType.equals(habit.title, ignoreCase = true)) {
                increment = incrementedAmount
            } else {
                val allHabitTags = habit.tags + habit.iconName + habit.title
                if (quest.tags.any { tag -> allHabitTags.any { it.equals(tag, ignoreCase = true) } }) {
                    if (habit.completed) {
                        increment = 1f
                    }
                }
            }

            if (increment > 0f) {
                applyQuestIncrement(quest, increment)
            }
        }
    }

    suspend fun triggerQuestEngineForQuest(completedQuest: Quest) {
        val questsList = questRepository.getAllQuestsDirect()

        questsList.forEach { quest ->
            if (quest.status != QuestStatus.ACTIVE) return@forEach
            if (quest.id == completedQuest.id) return@forEach
            if (quest.type == QuestType.MAIN && !QuestDateHelper.isQuestForToday(quest)) return@forEach

            if (quest.progressTypeEnum == QuestProgressType.QUESTS) {
                val questTags = completedQuest.tags + (completedQuest.characteristic ?: "") + completedQuest.title
                if (quest.tags.isEmpty() || questTags.any { tag -> quest.tags.any { it.equals(tag, ignoreCase = true) } }) {
                    applyQuestIncrement(quest, 1f)
                }
            }
        }
    }

    suspend fun triggerQuestEngineForFocusTime(minutes: Int, sessionName: String = "") {
        if (minutes <= 0) return
        val questsList = questRepository.getAllQuestsDirect()

        questsList.forEach { quest ->
            if (quest.status != QuestStatus.ACTIVE) return@forEach
            if (quest.type == QuestType.MAIN && !QuestDateHelper.isQuestForToday(quest)) return@forEach

            if (quest.progressTypeEnum == QuestProgressType.FOCUS_TIME || quest.targetType.contains("Focus", ignoreCase = true) || quest.targetType.contains("Study", ignoreCase = true)) {
                if (quest.tags.isEmpty() || quest.tags.any { tag -> sessionName.contains(tag, ignoreCase = true) }) {
                    applyQuestIncrement(quest, minutes.toFloat())
                }
            }
        }
    }

    suspend fun triggerQuestEngineForXp(xpGained: Int, currentLevel: Int, currentStreak: Int) {
        val questsList = questRepository.getAllQuestsDirect()

        questsList.forEach { quest ->
            if (quest.status != QuestStatus.ACTIVE) return@forEach
            if (quest.type == QuestType.MAIN && !QuestDateHelper.isQuestForToday(quest)) return@forEach

            if (quest.targetType.equals("XP Gained", ignoreCase = true)) {
                if (xpGained > 0) {
                    applyQuestIncrement(quest, xpGained.toFloat())
                }
            } else if (quest.targetType.equals("Level", ignoreCase = true)) {
                val nextLvl = currentLevel.toFloat().coerceAtMost(quest.targetValue)
                val nextQuest = quest.copy(currentValue = nextLvl)
                questRepository.updateQuest(nextQuest)
            } else if (quest.progressTypeEnum == QuestProgressType.STREAK || quest.targetType.equals("Streak", ignoreCase = true)) {
                val nextStreak = if (quest.streakResetMode == "KEEP") {
                    maxOf(quest.currentValue, currentStreak.toFloat()).coerceAtMost(quest.targetValue)
                } else {
                    currentStreak.toFloat().coerceAtMost(quest.targetValue)
                }
                val nextQuest = quest.copy(currentValue = nextStreak)
                questRepository.updateQuest(nextQuest)
            }
        }
    }

    private suspend fun applyQuestIncrement(quest: Quest, increment: Float) {
        if (quest.status == QuestStatus.COMPLETED) return
        val nextValue = (quest.currentValue + increment).coerceAtMost(quest.targetValue)
        val nextQuest = quest.copy(currentValue = nextValue)
        questRepository.updateQuest(nextQuest)
    }
}

// =====================================================================================
// 7. GAMIFICATION SERVICE (COORDINATOR)
// =====================================================================================
class GamificationService(
    private val context: Context,
    private val taskRepository: TaskRepository,
    private val habitRepository: HabitRepository,
    private val questRepository: QuestRepository,
    private val userRepository: UserRepository,
    private val statisticsRepository: StatisticsRepository,
    private val xpService: XPService,
    private val coinService: CoinService,
    private val levelService: LevelService,
    private val streakService: StreakService,
    private val achievementService: AchievementService,
    private val questEngine: QuestEngine
) {
    private suspend fun saveStatsAndNotify(oldStats: UserStats, newStats: UserStats) {
        userRepository.saveUserStats(newStats)
        if (newStats.level > oldStats.level) {
            NotificationHelper.triggerLevelUpNotification(context, newStats.level)
        }
        val newBadges = newStats.unlockedBadges.filter { !oldStats.unlockedBadges.contains(it) }
        newBadges.forEach { badge ->
            NotificationHelper.triggerAchievementNotification(context, badge, 100)
        }
        NotificationHelper.scheduleAllReminders(context)
    }

    suspend fun toggleTask(id: String) {
        val task = taskRepository.getTaskById(id) ?: return
        val updatedCompleted = !task.completed
        val updatedProgress = if (updatedCompleted) 1.0f else 0.0f
        val updatedTask = task.copy(completed = updatedCompleted, progress = updatedProgress)
        taskRepository.updateTask(updatedTask)

        val stats = userRepository.getUserStatsDirect() ?: UserStats()
        
        val xpChange = if (updatedCompleted) xpService.calculateTaskXp(task) else -task.xpReward
        val coinChange = if (updatedCompleted) coinService.calculateTaskCoins(task) else -task.coinReward

        val (newLvl, newXp) = levelService.checkLevelUp(stats.level, stats.xp, xpChange)
        
        var tempStats = stats.copy(
            level = newLvl,
            xp = newXp,
            coins = (stats.coins + coinChange).coerceAtLeast(0),
            totalXp = stats.totalXp + xpChange,
            todayXpEarned = (stats.todayXpEarned + xpChange).coerceAtLeast(0),
            todayCoinsEarned = (stats.todayCoinsEarned + coinChange).coerceAtLeast(0)
        )

        if (updatedCompleted) {
            tempStats = streakService.updateStreak(tempStats, true)
            statisticsRepository.insertLog(
                ActivityLogEntity(
                    id = UUID.randomUUID().toString(),
                    type = ActivityLogType.TASK,
                    referenceId = task.id,
                    xpChange = xpChange,
                    coinChange = coinChange,
                    createdAt = System.currentTimeMillis()
                )
            )
        }

        val finalStats = achievementService.checkAchievements(tempStats, emptyList())
        saveStatsAndNotify(stats, finalStats)

        if (updatedCompleted) {
            // Trigger quest progress updates (now that user stats are saved and up to date)
            questEngine.triggerQuestEngineForTask(updatedTask)
            questEngine.triggerQuestEngineForXp(xpChange, newLvl, tempStats.streak)

            // Trigger Character Attribute XP & Reward Summary
            com.example.services.CharacterManager.getInstance(context).recordCompletion(
                title = task.title,
                isTask = true,
                xpEarned = xpChange,
                coinsEarned = coinChange,
                characterAttributeString = task.characterAttribute,
                primaryXp = task.xpReward,
                disciplineXp = if (task.level == com.example.PriorityLevel.CRITICAL) 4 else 2
            )
            com.example.services.StreakManager.getInstance(context).recordTaskCompletion(task.id, task.title)
            com.example.services.challenges.ChallengeEventBus.emitTaskCompleted(task.id, task.title)
        } else {
            com.example.services.StreakManager.getInstance(context).uncompleteTaskToday(task.id)
            com.example.services.challenges.ChallengeEventBus.emitTaskChanged(task.id, task.title)
        }
    }

    suspend fun updateTaskProgress(id: String, progress: Float) {
        val task = taskRepository.getTaskById(id) ?: return
        val wasCompleted = task.completed
        val isNowCompleted = progress >= 1.0f
        val coercedProgress = progress.coerceIn(0f, 1f)

        if (wasCompleted == isNowCompleted && task.progress == coercedProgress) return

        val xpChange = if (isNowCompleted && !wasCompleted) task.xpReward else if (!isNowCompleted && wasCompleted) -task.xpReward else 0
        val coinChange = if (isNowCompleted && !wasCompleted) task.coinReward else if (!isNowCompleted && wasCompleted) -task.coinReward else 0

        val updatedTask = task.copy(progress = coercedProgress, completed = isNowCompleted)
        taskRepository.updateTask(updatedTask)

        val stats = userRepository.getUserStatsDirect() ?: UserStats()
        val (newLvl, newXp) = levelService.checkLevelUp(stats.level, stats.xp, xpChange)

        var tempStats = stats.copy(
            level = newLvl,
            xp = newXp,
            coins = (stats.coins + coinChange).coerceAtLeast(0),
            totalXp = stats.totalXp + xpChange,
            todayXpEarned = (stats.todayXpEarned + xpChange).coerceAtLeast(0),
            todayCoinsEarned = (stats.todayCoinsEarned + coinChange).coerceAtLeast(0)
        )

        if (isNowCompleted && !wasCompleted) {
            tempStats = streakService.updateStreak(tempStats, true)
            statisticsRepository.insertLog(
                ActivityLogEntity(
                    id = UUID.randomUUID().toString(),
                    type = ActivityLogType.TASK,
                    referenceId = task.id,
                    xpChange = xpChange,
                    coinChange = coinChange,
                    createdAt = System.currentTimeMillis()
                )
            )
        }

        val finalStats = achievementService.checkAchievements(tempStats, emptyList())
        saveStatsAndNotify(stats, finalStats)

        if (isNowCompleted && !wasCompleted) {
            questEngine.triggerQuestEngineForTask(updatedTask)
            questEngine.triggerQuestEngineForXp(xpChange, newLvl, tempStats.streak)

            com.example.services.CharacterManager.getInstance(context).recordCompletion(
                title = task.title,
                isTask = true,
                xpEarned = xpChange,
                coinsEarned = coinChange,
                characterAttributeString = task.characterAttribute,
                primaryXp = task.xpReward,
                disciplineXp = if (task.level == com.example.PriorityLevel.CRITICAL) 4 else 2
            )
            com.example.services.StreakManager.getInstance(context).recordTaskCompletion(task.id, task.title)
            com.example.services.challenges.ChallengeEventBus.emitTaskCompleted(task.id, task.title)
        } else if (!isNowCompleted && wasCompleted) {
            com.example.services.challenges.ChallengeEventBus.emitTaskChanged(task.id, task.title)
        }
    }

    suspend fun incrementHabit(id: String) {
        val habit = habitRepository.getHabitById(id) ?: return
        val nextValue = (habit.currentValue + habit.incrementStep).coerceAtMost(habit.maxValue)
        val isCompleted = nextValue >= habit.maxValue
        val wasCompleted = habit.completed

        val updatedHabit = habit.copy(
            currentValue = nextValue,
            completed = isCompleted,
            subtitle = if (isCompleted) "Done" else "${(nextValue / habit.maxValue * 100).toInt()}%"
        )
        habitRepository.updateHabit(updatedHabit)

        val stats = userRepository.getUserStatsDirect() ?: UserStats()

        var xpChange = 0
        var coinChange = 0

        if (isCompleted && !wasCompleted) {
            xpChange = xpService.calculateHabitXp(habit)
            coinChange = coinService.calculateHabitCoins(habit)
        }

        val (newLvl, newXp) = levelService.checkLevelUp(stats.level, stats.xp, xpChange)
        var tempStats = stats.copy(
            level = newLvl,
            xp = newXp,
            coins = (stats.coins + coinChange).coerceAtLeast(0),
            totalXp = stats.totalXp + xpChange,
            todayXpEarned = (stats.todayXpEarned + xpChange).coerceAtLeast(0),
            todayCoinsEarned = (stats.todayCoinsEarned + coinChange).coerceAtLeast(0)
        )

        if (isCompleted && !wasCompleted) {
            tempStats = streakService.updateStreak(tempStats, true)
            statisticsRepository.insertLog(
                ActivityLogEntity(
                    id = UUID.randomUUID().toString(),
                    type = ActivityLogType.HABIT,
                    referenceId = habit.id,
                    xpChange = xpChange,
                    coinChange = coinChange,
                    createdAt = System.currentTimeMillis()
                )
            )
        }

        val finalStats = achievementService.checkAchievements(tempStats, emptyList())
        saveStatsAndNotify(stats, finalStats)

        if (isCompleted && !wasCompleted) {
            com.example.services.CharacterManager.getInstance(context).recordCompletion(
                title = habit.title,
                isTask = false,
                xpEarned = xpChange,
                coinsEarned = coinChange,
                characterAttributeString = habit.characterAttribute,
                primaryXp = habit.xpReward,
                disciplineXp = 2
            )
            com.example.services.StreakManager.getInstance(context).recordHabitCompletion(habit.id, habit.title)
            com.example.services.challenges.ChallengeEventBus.emitHabitCompleted(habit.id, habit.title)
        }

        questEngine.triggerQuestEngineForHabit(updatedHabit, habit.incrementStep)
        if (xpChange > 0) {
            questEngine.triggerQuestEngineForXp(xpChange, newLvl, tempStats.streak)
        }
        com.example.services.DailyCheckpointManager.getInstance(context).recordHabitProgress(
            habitId = updatedHabit.id,
            currentValue = nextValue,
            maxValue = habit.maxValue,
            isCompleted = isCompleted
        )
    }

    suspend fun toggleHabitCompletion(id: String, completed: Boolean) {
        val habit = habitRepository.getHabitById(id) ?: return
        val wasCompleted = habit.completed
        if (wasCompleted == completed) return

        val updatedHabit = habit.copy(
            completed = completed,
            currentValue = if (completed) habit.maxValue else 0f,
            subtitle = if (completed) "Done" else "0%"
        )
        habitRepository.updateHabit(updatedHabit)

        val stats = userRepository.getUserStatsDirect() ?: UserStats()
        
        val xpChange = if (completed) xpService.calculateHabitXp(habit) else -habit.xpReward
        val coinScale = if (completed) coinService.calculateHabitCoins(habit) else -habit.coinReward
        val coinPenalty = if (!completed && habit.isPenaltyEnabled) coinService.calculateHabitPenalty(habit) else 0
        val coinChange = coinScale - coinPenalty

        val (newLvl, newXp) = levelService.checkLevelUp(stats.level, stats.xp, xpChange)
        var tempStats = stats.copy(
            level = newLvl,
            xp = newXp,
            coins = (stats.coins + coinChange).coerceAtLeast(0),
            totalXp = stats.totalXp + xpChange,
            todayXpEarned = (stats.todayXpEarned + xpChange).coerceAtLeast(0),
            todayCoinsEarned = (stats.todayCoinsEarned + coinChange).coerceAtLeast(0)
        )

        if (completed) {
            tempStats = streakService.updateStreak(tempStats, true)
            statisticsRepository.insertLog(
                ActivityLogEntity(
                    id = UUID.randomUUID().toString(),
                    type = ActivityLogType.HABIT,
                    referenceId = habit.id,
                    xpChange = xpChange,
                    coinChange = coinChange,
                    createdAt = System.currentTimeMillis()
                )
            )
        }

        val finalStats = achievementService.checkAchievements(tempStats, emptyList())
        saveStatsAndNotify(stats, finalStats)

        if (completed) {
            questEngine.triggerQuestEngineForHabit(updatedHabit, habit.maxValue - habit.currentValue)
            questEngine.triggerQuestEngineForXp(xpChange, newLvl, tempStats.streak)

            com.example.services.CharacterManager.getInstance(context).recordCompletion(
                title = habit.title,
                isTask = false,
                xpEarned = xpChange,
                coinsEarned = coinChange,
                characterAttributeString = habit.characterAttribute,
                primaryXp = habit.xpReward,
                disciplineXp = 2
            )
            com.example.services.StreakManager.getInstance(context).recordHabitCompletion(habit.id, habit.title)
            com.example.services.challenges.ChallengeEventBus.emitHabitCompleted(habit.id, habit.title)
        } else {
            com.example.services.StreakManager.getInstance(context).uncompleteHabitToday(habit.id)
        }

        com.example.services.DailyCheckpointManager.getInstance(context).recordHabitProgress(
            habitId = updatedHabit.id,
            currentValue = if (completed) habit.maxValue else 0f,
            maxValue = habit.maxValue,
            isCompleted = completed
        )
        com.example.services.challenges.ChallengeEventBus.emitHabitChanged(habit.id, habit.title)
    }

    suspend fun claimQuest(id: String) {
        val quest = questRepository.getQuestById(id) ?: return
        if (quest.status != QuestStatus.COMPLETED) {
            val stats = userRepository.getUserStatsDirect() ?: UserStats()
            
            val xpReward = quest.xpReward
            val coinReward = quest.coinReward

            val (newLvl, newXp) = levelService.checkLevelUp(stats.level, stats.xp, xpReward)
            val playerLevelUp = newLvl > stats.level
            val updatedStats = stats.copy(
                level = newLvl,
                xp = newXp,
                coins = stats.coins + coinReward,
                totalXp = stats.totalXp + xpReward,
                todayXpEarned = stats.todayXpEarned + xpReward,
                todayCoinsEarned = stats.todayCoinsEarned + coinReward
            )
            saveStatsAndNotify(stats, updatedStats)

            val updatedQuest = quest.copy(
                currentValue = quest.targetValue,
                status = QuestStatus.COMPLETED,
                completedAt = System.currentTimeMillis(),
                isAnimShown = true
            )
            questRepository.updateQuest(updatedQuest)

            statisticsRepository.insertLog(
                ActivityLogEntity(
                    id = UUID.randomUUID().toString(),
                    type = ActivityLogType.QUEST,
                    referenceId = quest.id,
                    xpChange = xpReward,
                    coinChange = coinReward,
                    createdAt = System.currentTimeMillis()
                )
            )

            com.example.services.CharacterManager.getInstance(context).recordQuestCompletion(
                questId = quest.id,
                title = quest.title,
                xpEarned = xpReward,
                coinsEarned = coinReward,
                chest = quest.chest,
                characteristicString = quest.characteristic,
                playerLevelUp = playerLevelUp,
                newPlayerLevel = newLvl
            )

            questEngine.triggerQuestEngineForXp(xpReward, newLvl, updatedStats.streak)
            questEngine.triggerQuestEngineForQuest(updatedQuest)
        }
    }

    suspend fun addTask(task: PriorityTask) {
        taskRepository.insertTask(task)
        if (task.completed) {
            val stats = userRepository.getUserStatsDirect() ?: UserStats()
            val xpGained = xpService.calculateTaskXp(task)
            val coinsGained = coinService.calculateTaskCoins(task)
            val (lvl, xp) = levelService.checkLevelUp(stats.level, stats.xp, xpGained)
            var tempStats = stats.copy(
                level = lvl,
                xp = xp,
                coins = stats.coins + coinsGained,
                totalXp = stats.totalXp + xpGained,
                todayXpEarned = stats.todayXpEarned + xpGained,
                todayCoinsEarned = stats.todayCoinsEarned + coinsGained
            )
            tempStats = streakService.updateStreak(tempStats, true)
            statisticsRepository.insertLog(
                ActivityLogEntity(
                    id = UUID.randomUUID().toString(),
                    type = ActivityLogType.TASK,
                    referenceId = task.id,
                    xpChange = xpGained,
                    coinChange = coinsGained,
                    createdAt = System.currentTimeMillis()
                )
            )

            val finalStats = achievementService.checkAchievements(tempStats, emptyList())
            saveStatsAndNotify(stats, finalStats)

            questEngine.triggerQuestEngineForTask(task)
            questEngine.triggerQuestEngineForXp(xpGained, lvl, tempStats.streak)
        }
    }

    suspend fun updateTask(updatedTask: PriorityTask, oldTask: PriorityTask) {
        val wasCompleted = oldTask.completed
        val isNowCompleted = updatedTask.completed
        
        val xpDiff = if (isNowCompleted && !wasCompleted) {
            xpService.calculateTaskXp(updatedTask)
        } else if (!isNowCompleted && wasCompleted) {
            -oldTask.xpReward
        } else {
            0
        }
        val coinDiff = if (isNowCompleted && !wasCompleted) {
            coinService.calculateTaskCoins(updatedTask)
        } else if (!isNowCompleted && wasCompleted) {
            -oldTask.coinReward
        } else {
            0
        }
        
        taskRepository.updateTask(updatedTask)
        
        if (xpDiff != 0 || coinDiff != 0) {
            val stats = userRepository.getUserStatsDirect() ?: UserStats()
            val (lvl, xp) = levelService.checkLevelUp(stats.level, stats.xp, xpDiff)
            var tempStats = stats.copy(
                level = lvl,
                xp = xp,
                coins = (stats.coins + coinDiff).coerceAtLeast(0),
                totalXp = stats.totalXp + xpDiff,
                todayXpEarned = (stats.todayXpEarned + xpDiff).coerceAtLeast(0),
                todayCoinsEarned = (stats.todayCoinsEarned + coinDiff).coerceAtLeast(0)
            )
            
            if (isNowCompleted && !wasCompleted) {
                tempStats = streakService.updateStreak(tempStats, true)
                statisticsRepository.insertLog(
                    ActivityLogEntity(
                        id = UUID.randomUUID().toString(),
                        type = ActivityLogType.TASK,
                        referenceId = updatedTask.id,
                        xpChange = xpDiff,
                        coinChange = coinDiff,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }

            val finalStats = achievementService.checkAchievements(tempStats, emptyList())
            saveStatsAndNotify(stats, finalStats)

            if (isNowCompleted && !wasCompleted) {
                questEngine.triggerQuestEngineForTask(updatedTask)
                questEngine.triggerQuestEngineForXp(xpDiff, lvl, tempStats.streak)
            }
        }
    }

    suspend fun addHabit(habit: Habit) {
        habitRepository.insertHabit(habit)
    }

    suspend fun updateHabitDetails(updatedHabit: Habit, oldHabit: Habit) {
        val wasCompleted = oldHabit.completed
        val isNowCompleted = updatedHabit.completed

        val xpDiff = if (isNowCompleted && !wasCompleted) {
            xpService.calculateHabitXp(updatedHabit)
        } else if (!isNowCompleted && wasCompleted) {
            -oldHabit.xpReward
        } else {
            0
        }

        val coinsDiff = if (isNowCompleted && !wasCompleted) {
            coinService.calculateHabitCoins(updatedHabit)
        } else if (!isNowCompleted && wasCompleted) {
            val coinsToSubtract = if (oldHabit.isPenaltyEnabled) -oldHabit.coinReward else 0
            coinsToSubtract
        } else {
            0
        }

        habitRepository.updateHabit(updatedHabit)

        if (xpDiff != 0 || coinsDiff != 0) {
            val stats = userRepository.getUserStatsDirect() ?: UserStats()
            val (lvl, xp) = levelService.checkLevelUp(stats.level, stats.xp, xpDiff)
            var tempStats = stats.copy(
                level = lvl,
                xp = xp,
                coins = (stats.coins + coinsDiff).coerceAtLeast(0),
                totalXp = stats.totalXp + xpDiff,
                todayXpEarned = (stats.todayXpEarned + xpDiff).coerceAtLeast(0),
                todayCoinsEarned = (stats.todayCoinsEarned + coinsDiff).coerceAtLeast(0)
            )

            if (isNowCompleted && !wasCompleted) {
                tempStats = streakService.updateStreak(tempStats, true)
                statisticsRepository.insertLog(
                    ActivityLogEntity(
                        id = UUID.randomUUID().toString(),
                        type = ActivityLogType.HABIT,
                        referenceId = updatedHabit.id,
                        xpChange = xpDiff,
                        coinChange = coinsDiff,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }

            val finalStats = achievementService.checkAchievements(tempStats, emptyList())
            saveStatsAndNotify(stats, finalStats)

            if (isNowCompleted && !wasCompleted) {
                questEngine.triggerQuestEngineForHabit(updatedHabit, updatedHabit.currentValue - oldHabit.currentValue)
                questEngine.triggerQuestEngineForXp(xpDiff, lvl, tempStats.streak)
            }
        }
    }

    suspend fun addQuest(quest: Quest, allQuests: List<Quest>) {
        val currentQuests = questRepository.getAllQuestsDirect()
        if (quest.type == QuestType.MAIN) {
            val questDate = quest.targetDate ?: QuestDateHelper.getTodayDate()
            currentQuests.filter { 
                it.type == QuestType.MAIN && 
                it.id != quest.id && 
                (it.targetDate ?: QuestDateHelper.getTodayDate()) == questDate
            }.forEach {
                questRepository.updateQuest(it.copy(type = QuestType.SPECIAL))
            }
        }
        questRepository.insertQuest(quest)
    }

    suspend fun updateQuestDetails(updatedQuest: Quest, oldQuest: Quest, allQuests: List<Quest>) {
        val wasCompleted = oldQuest.status == QuestStatus.COMPLETED
        val isNowCompleted = updatedQuest.status == QuestStatus.COMPLETED

        if (updatedQuest.type == QuestType.MAIN) {
            val questDate = updatedQuest.targetDate ?: QuestDateHelper.getTodayDate()
            allQuests.filter { 
                it.type == QuestType.MAIN && 
                it.id != updatedQuest.id && 
                (it.targetDate ?: QuestDateHelper.getTodayDate()) == questDate
            }.forEach {
                questRepository.updateQuest(it.copy(type = QuestType.SPECIAL))
            }
        }

        questRepository.updateQuest(updatedQuest)

        if (isNowCompleted && !wasCompleted) {
            val stats = userRepository.getUserStatsDirect() ?: UserStats()
            val (newLvl, newXp) = levelService.checkLevelUp(stats.level, stats.xp, updatedQuest.xpReward)
            val playerLevelUp = newLvl > stats.level
            val updatedStats = stats.copy(
                level = newLvl,
                xp = newXp,
                coins = stats.coins + updatedQuest.coinReward,
                totalXp = stats.totalXp + updatedQuest.xpReward,
                todayXpEarned = stats.todayXpEarned + updatedQuest.xpReward,
                todayCoinsEarned = stats.todayCoinsEarned + updatedQuest.coinReward
            )
            saveStatsAndNotify(stats, updatedStats)

            statisticsRepository.insertLog(
                ActivityLogEntity(
                    id = UUID.randomUUID().toString(),
                    type = ActivityLogType.QUEST,
                    referenceId = updatedQuest.id,
                    xpChange = updatedQuest.xpReward,
                    coinChange = updatedQuest.coinReward,
                    createdAt = System.currentTimeMillis()
                )
            )

            com.example.services.CharacterManager.getInstance(context).recordQuestCompletion(
                questId = updatedQuest.id,
                title = updatedQuest.title,
                xpEarned = updatedQuest.xpReward,
                coinsEarned = updatedQuest.coinReward,
                chest = updatedQuest.chest,
                characteristicString = updatedQuest.characteristic,
                playerLevelUp = playerLevelUp,
                newPlayerLevel = newLvl
            )

            questEngine.triggerQuestEngineForXp(updatedQuest.xpReward, newLvl, updatedStats.streak)
        }
    }

    suspend fun forceCompleteAndClaimQuest(
        id: String,
        title: String,
        description: String,
        targetValue: Float,
        xpReward: Int,
        coinReward: Int,
        chest: RewardChest,
        characteristic: String? = null
    ) {
        val quest = questRepository.getQuestById(id) ?: return
        val wasCompleted = quest.status == QuestStatus.COMPLETED
        val updatedQuest = quest.copy(
            title = title,
            description = description,
            targetValue = targetValue,
            currentValue = targetValue,
            xpReward = xpReward,
            coinReward = coinReward,
            chest = chest,
            status = QuestStatus.COMPLETED,
            completedAt = System.currentTimeMillis(),
            isAnimShown = true,
            characteristic = characteristic ?: quest.characteristic
        )
        questRepository.updateQuest(updatedQuest)
        
        if (!wasCompleted) {
            val stats = userRepository.getUserStatsDirect() ?: UserStats()
            val (newLvl, newXp) = levelService.checkLevelUp(stats.level, stats.xp, updatedQuest.xpReward)
            val playerLevelUp = newLvl > stats.level
            val updatedStats = stats.copy(
                level = newLvl,
                xp = newXp,
                coins = stats.coins + updatedQuest.coinReward,
                totalXp = stats.totalXp + updatedQuest.xpReward,
                todayXpEarned = stats.todayXpEarned + updatedQuest.xpReward,
                todayCoinsEarned = stats.todayCoinsEarned + updatedQuest.coinReward
            )
            saveStatsAndNotify(stats, updatedStats)

            statisticsRepository.insertLog(
                ActivityLogEntity(
                    id = UUID.randomUUID().toString(),
                    type = ActivityLogType.QUEST,
                    referenceId = updatedQuest.id,
                    xpChange = updatedQuest.xpReward,
                    coinChange = updatedQuest.coinReward,
                    createdAt = System.currentTimeMillis()
                )
            )

            com.example.services.CharacterManager.getInstance(context).recordQuestCompletion(
                questId = updatedQuest.id,
                title = updatedQuest.title,
                xpEarned = updatedQuest.xpReward,
                coinsEarned = updatedQuest.coinReward,
                chest = updatedQuest.chest,
                characteristicString = updatedQuest.characteristic,
                playerLevelUp = playerLevelUp,
                newPlayerLevel = newLvl
            )

            questEngine.triggerQuestEngineForXp(updatedQuest.xpReward, newLvl, updatedStats.streak)
        }
    }
}
