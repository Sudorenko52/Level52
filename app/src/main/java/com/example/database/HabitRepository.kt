package com.example.database

import com.example.Habit
import com.example.HabitStatus
import com.example.models.PlannerItemStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class HabitRepository(private val db: AppDatabase) {
    private val habitDao = db.habitDao()
    private val tagDao = db.tagDao()
    private val userDao = db.userDao()
    private val plannerDao = db.plannerDao()

    val allHabitsFlow: Flow<List<Habit>> = habitDao.getAllHabitsFlow().map { list ->
        list.map { entity ->
            val tagParts = if (entity.schedule.contains("|")) entity.schedule.split("|") else listOf(entity.schedule)
            val sched = tagParts.firstOrNull() ?: "Every Day"
            val tagsList = if (tagParts.size > 1) tagParts[1].split(",").filter { it.isNotEmpty() } else emptyList()

            Habit(
                id = entity.id,
                title = entity.title,
                iconName = entity.icon,
                colorHex = entity.colorHex,
                currentValue = entity.currentValue,
                maxValue = entity.maxValue,
                unit = entity.unit,
                subtitle = entity.subtitle,
                completed = entity.completed,
                incrementStep = entity.incrementStep,
                description = entity.description,
                repeat = sched,
                xpReward = entity.xp,
                coinReward = entity.coins,
                isPenaltyEnabled = entity.isPenaltyEnabled,
                tags = tagsList,
                createdAt = entity.createdAt,
                reminderTime = entity.reminderTime,
                characterAttribute = entity.characterAttribute,
                status = entity.status
            )
        }
    }

    suspend fun getHabitById(id: String): Habit? {
        val entity = habitDao.getHabitById(id) ?: return null
        val tagParts = if (entity.schedule.contains("|")) entity.schedule.split("|") else listOf(entity.schedule)
        val sched = tagParts.firstOrNull() ?: "Every Day"
        val tagsList = if (tagParts.size > 1) tagParts[1].split(",").filter { it.isNotEmpty() } else emptyList()

        return Habit(
            id = entity.id,
            title = entity.title,
            iconName = entity.icon,
            colorHex = entity.colorHex,
            currentValue = entity.currentValue,
            maxValue = entity.maxValue,
            unit = entity.unit,
            subtitle = entity.subtitle,
            completed = entity.completed,
            incrementStep = entity.incrementStep,
            description = entity.description,
            repeat = sched,
            xpReward = entity.xp,
            coinReward = entity.coins,
            isPenaltyEnabled = entity.isPenaltyEnabled,
            tags = tagsList,
            createdAt = entity.createdAt,
            reminderTime = entity.reminderTime,
            characterAttribute = entity.characterAttribute,
            status = entity.status
        )
    }

    suspend fun getAllHabitsDirect(): List<Habit> {
        return habitDao.getAllHabitsDirect().map { entity ->
            val tagParts = if (entity.schedule.contains("|")) entity.schedule.split("|") else listOf(entity.schedule)
            val sched = tagParts.firstOrNull() ?: "Every Day"
            val tagsList = if (tagParts.size > 1) tagParts[1].split(",").filter { it.isNotEmpty() } else emptyList()

            Habit(
                id = entity.id,
                title = entity.title,
                iconName = entity.icon,
                colorHex = entity.colorHex,
                currentValue = entity.currentValue,
                maxValue = entity.maxValue,
                unit = entity.unit,
                subtitle = entity.subtitle,
                completed = entity.completed,
                incrementStep = entity.incrementStep,
                description = entity.description,
                repeat = sched,
                xpReward = entity.xp,
                coinReward = entity.coins,
                isPenaltyEnabled = entity.isPenaltyEnabled,
                tags = tagsList,
                createdAt = entity.createdAt,
                reminderTime = entity.reminderTime,
                characterAttribute = entity.characterAttribute,
                status = entity.status
            )
        }
    }

    suspend fun insertHabit(habit: Habit) {
        var user = userDao.getUserDirect()
        if (user == null) {
            val defaultUser = UserEntity(
                id = "default_user_id",
                name = "Hunter",
                avatar = "0",
                level = 1,
                xp = 0,
                coins = 0,
                currentStreak = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                selectedTitle = "「Novice」",
                unlockedTitlesJson = "「Novice」",
                unlockedBadgesJson = "",
                totalXp = 0
            )
            userDao.insertUser(defaultUser)
            user = defaultUser
        }
        val userId = user.id
        val tagsJoined = habit.tags.joinToString(",")
        val scheduleWithTags = "${habit.repeat}|$tagsJoined"

        val entity = HabitEntity(
            id = habit.id.ifEmpty { UUID.randomUUID().toString() },
            userId = userId,
            title = habit.title,
            icon = habit.iconName,
            schedule = scheduleWithTags,
            xp = habit.xpReward,
            coins = habit.coinReward,
            coinPenalty = if (habit.isPenaltyEnabled) habit.coinReward else 0,
            status = habit.status,
            createdAt = habit.createdAt,
            lastCompletedAt = if (habit.completed) System.currentTimeMillis() else null,
            colorHex = habit.colorHex,
            currentValue = habit.currentValue,
            maxValue = habit.maxValue,
            unit = habit.unit,
            subtitle = habit.subtitle,
            completed = habit.completed,
            incrementStep = habit.incrementStep,
            isPenaltyEnabled = habit.isPenaltyEnabled,
            description = habit.description,
            reminderTime = habit.reminderTime,
            characterAttribute = habit.characterAttribute
        )
        habitDao.insertHabit(entity)

        for (tagName in habit.tags) {
            var tag = tagDao.getTagByName(tagName)
            if (tag == null) {
                tag = TagEntity(id = UUID.randomUUID().toString(), name = tagName, createdAt = System.currentTimeMillis())
                tagDao.insertTag(tag)
            }
            habitDao.insertHabitTag(HabitTagCrossRef(habitId = entity.id, tagId = tag.id))
        }

        syncHabitWithPlanner(habit.copy(id = entity.id))
    }

    suspend fun updateHabit(habit: Habit) {
        val user = userDao.getUserDirect()
        val userId = user?.id ?: "default_user_id"
        val tagsJoined = habit.tags.joinToString(",")
        val scheduleWithTags = "${habit.repeat}|$tagsJoined"

        val entity = HabitEntity(
            id = habit.id,
            userId = userId,
            title = habit.title,
            icon = habit.iconName,
            schedule = scheduleWithTags,
            xp = habit.xpReward,
            coins = habit.coinReward,
            coinPenalty = if (habit.isPenaltyEnabled) habit.coinReward else 0,
            status = habit.status,
            createdAt = habit.createdAt,
            lastCompletedAt = if (habit.completed) System.currentTimeMillis() else null,
            colorHex = habit.colorHex,
            currentValue = habit.currentValue,
            maxValue = habit.maxValue,
            unit = habit.unit,
            subtitle = habit.subtitle,
            completed = habit.completed,
            incrementStep = habit.incrementStep,
            isPenaltyEnabled = habit.isPenaltyEnabled,
            description = habit.description,
            reminderTime = habit.reminderTime,
            characterAttribute = habit.characterAttribute
        )
        habitDao.updateHabit(entity)

        habitDao.deleteTagsForHabit(habit.id)
        for (tagName in habit.tags) {
            var tag = tagDao.getTagByName(tagName)
            if (tag == null) {
                tag = TagEntity(id = UUID.randomUUID().toString(), name = tagName, createdAt = System.currentTimeMillis())
                tagDao.insertTag(tag)
            }
            habitDao.insertHabitTag(HabitTagCrossRef(habitId = habit.id, tagId = tag.id))
        }

        syncHabitWithPlanner(habit)
        com.example.services.challenges.ChallengeEventBus.emitHabitChanged(habit.id, habit.title)
    }

    suspend fun deleteHabit(id: String) {
        habitDao.deleteTagsForHabit(id)
        habitDao.deleteHabitById(id)
        plannerDao.deletePlannerItemByHabitId(id)
        val allItems = plannerDao.getAllPlannerItemsDirect()
        for (item in allItems) {
            if (item.id.startsWith("planner_habit_${id}_") || item.id == "planner_habit_$id" || item.habitId == id) {
                plannerDao.deletePlannerItemById(item.id)
            }
        }
        com.example.services.challenges.ChallengeEventBus.emitHabitChanged(id, "Habit deleted")
    }

    suspend fun syncHabitWithPlanner(habit: Habit) {
        val todayIso = com.example.utils.PlannerDateHelper.getTodayIso()
        val (habitStart, habitEnd) = parseHabitTimes(habit.reminderTime)
        val cleanStart = habitStart.trim()
        val cleanEnd = habitEnd.trim()

        for (offset in -3..14) {
            val d = com.example.utils.PlannerDateHelper.addDays(todayIso, offset)
            val isScheduled = com.example.utils.PlannerDateHelper.isHabitScheduledForDate(
                schedule = habit.repeat,
                targetDate = d
            )
            val targetId = "planner_habit_${habit.id}_$d"
            val existing = plannerDao.getPlannerItemById(targetId)

            if (isScheduled) {
                val status = if (d == todayIso) {
                    if (habit.completed) PlannerItemStatus.COMPLETED else PlannerItemStatus.PLANNED
                } else if (existing != null) {
                    existing.status
                } else {
                    PlannerItemStatus.PLANNED
                }

                val item = PlannerItemEntity(
                    id = targetId,
                    title = habit.title,
                    date = d,
                    startTime = cleanStart,
                    endTime = cleanEnd,
                    category = "Habit",
                    colorHex = habit.colorHex,
                    iconName = habit.iconName,
                    description = habit.description,
                    status = status,
                    taskId = null,
                    habitId = habit.id,
                    createdAt = habit.createdAt
                )
                plannerDao.insertPlannerItem(item)
            } else {
                if (existing != null) {
                    plannerDao.deletePlannerItemById(targetId)
                }
            }
        }

        // Clean up any extra or duplicate planner items for this habit
        val existingItems = plannerDao.getAllPlannerItemsByHabitId(habit.id)
        for (item in existingItems) {
            val isScheduled = com.example.utils.PlannerDateHelper.isHabitScheduledForDate(
                schedule = habit.repeat,
                targetDate = item.date
            )
            val expectedId = "planner_habit_${habit.id}_${item.date}"
            if (!isScheduled || item.id != expectedId) {
                plannerDao.deletePlannerItemById(item.id)
            }
        }
    }

    private fun parseHabitTimes(rawReminder: String?): Pair<String, String> {
        if (rawReminder.isNullOrBlank()) return "" to ""
        val trimmed = rawReminder.trim()
        return if (trimmed.contains("-") || trimmed.contains("–")) {
            val parts = trimmed.split(Regex("[-–]"))
            val start = parts.getOrElse(0) { "" }.trim()
            val end = parts.getOrElse(1) { "" }.trim()
            start to end
        } else {
            trimmed to ""
        }
    }
}
