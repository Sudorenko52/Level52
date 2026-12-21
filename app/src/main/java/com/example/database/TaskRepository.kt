package com.example.database

import com.example.PriorityTask
import com.example.TaskStatus
import com.example.models.PlannerItemStatus
import com.example.utils.PlannerDateHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class TaskRepository(private val db: AppDatabase) {
    private val taskDao = db.taskDao()
    private val tagDao = db.tagDao()
    private val userDao = db.userDao()
    private val plannerDao = db.plannerDao()

    private fun TaskEntity.toDomain(): PriorityTask = PriorityTask(
        id = id,
        title = title,
        level = priority,
        iconName = iconName,
        completed = status == TaskStatus.COMPLETED || status == TaskStatus.ARCHIVED_COMPLETED,
        description = description,
        xpReward = xp,
        coinReward = coins,
        time = dueTime,
        date = dueDate,
        progress = progress,
        tags = if (repeatType.contains("|")) repeatType.split("|").filter { it.isNotEmpty() }.drop(1) else emptyList(),
        repeat = if (repeatType.contains("|")) repeatType.split("|").first() else repeatType,
        status = status,
        characterAttribute = characterAttribute,
        projectId = projectId,
        createdAt = PlannerDateHelper.resolveEffectiveCreatedAt(id, createdAt)
    )

    val allTasksFlow: Flow<List<PriorityTask>> = taskDao.getAllTasksFlow().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun getTaskById(id: String): PriorityTask? {
        return taskDao.getTaskById(id)?.toDomain()
    }

    suspend fun getAllTasksDirect(): List<PriorityTask> {
        return taskDao.getAllTasksDirect().map { it.toDomain() }
    }

    suspend fun insertTask(task: PriorityTask) {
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
        val tagsString = task.tags.joinToString("|")
        val normalizedDate = PlannerDateHelper.normalizeTaskDateForStorage(task.date)
        val createdTimestamp = if (task.createdAt > 0L) task.createdAt else System.currentTimeMillis()
        val resolvedStatus = when {
            task.status == TaskStatus.ARCHIVED_COMPLETED || task.status == TaskStatus.ARCHIVED_NOT_COMPLETED -> task.status
            task.completed -> TaskStatus.COMPLETED
            else -> TaskStatus.ACTIVE
        }

        val entity = TaskEntity(
            id = task.id.ifEmpty { UUID.randomUUID().toString() },
            userId = userId,
            title = task.title,
            description = task.description,
            priority = task.level,
            xp = task.xpReward,
            coins = task.coinReward,
            dueDate = normalizedDate,
            dueTime = task.time,
            repeatType = if (task.tags.isNotEmpty()) "${task.repeat}|$tagsString" else task.repeat,
            status = resolvedStatus,
            createdAt = createdTimestamp,
            completedAt = if (task.completed) System.currentTimeMillis() else null,
            progress = task.progress,
            iconName = task.iconName,
            characterAttribute = task.characterAttribute,
            projectId = task.projectId
        )
        taskDao.insertTask(entity)

        for (tagName in task.tags) {
            var tag = tagDao.getTagByName(tagName)
            if (tag == null) {
                tag = TagEntity(id = UUID.randomUUID().toString(), name = tagName, createdAt = System.currentTimeMillis())
                tagDao.insertTag(tag)
            }
            taskDao.insertTaskTag(TaskTagCrossRef(taskId = entity.id, tagId = tag.id))
        }

        syncTaskWithPlanner(task.copy(id = entity.id, date = normalizedDate, createdAt = createdTimestamp))
    }

    suspend fun updateTask(task: PriorityTask) {
        val user = userDao.getUserDirect()
        val userId = user?.id ?: "default_user_id"
        val existingEntity = taskDao.getTaskById(task.id)
        val tagsString = task.tags.joinToString("|")
        val preservedCreatedAt = existingEntity?.let {
            PlannerDateHelper.resolveEffectiveCreatedAt(it.id, it.createdAt)
        }?.takeIf { it > 0L }
            ?: PlannerDateHelper.resolveEffectiveCreatedAt(task.id, task.createdAt).takeIf { it > 0L }
            ?: System.currentTimeMillis()
        // If a legacy relative date ("Tomorrow") was not changed by the user, anchor normalization
        // to the original creation timestamp so updating progress doesn't push the due date forward.
        val anchorCreatedAt = if (existingEntity != null && task.date == existingEntity.dueDate) {
            preservedCreatedAt
        } else {
            0L
        }
        val normalizedDate = PlannerDateHelper.normalizeTaskDateForStorage(
            rawDate = task.date,
            createdAt = anchorCreatedAt
        )
        val resolvedStatus = when {
            task.completed -> if (task.status == TaskStatus.ARCHIVED_COMPLETED) {
                TaskStatus.ARCHIVED_COMPLETED
            } else {
                TaskStatus.COMPLETED
            }
            task.status == TaskStatus.ARCHIVED_NOT_COMPLETED -> {
                if (PlannerDateHelper.isOverdue(normalizedDate, preservedCreatedAt)) {
                    TaskStatus.ARCHIVED_NOT_COMPLETED
                } else {
                    TaskStatus.ACTIVE
                }
            }
            else -> TaskStatus.ACTIVE
        }

        val entity = TaskEntity(
            id = task.id,
            userId = userId,
            title = task.title,
            description = task.description,
            priority = task.level,
            xp = task.xpReward,
            coins = task.coinReward,
            dueDate = normalizedDate,
            dueTime = task.time,
            repeatType = if (task.tags.isNotEmpty()) "${task.repeat}|$tagsString" else task.repeat,
            status = resolvedStatus,
            createdAt = preservedCreatedAt,
            completedAt = if (task.completed) (existingEntity?.completedAt ?: System.currentTimeMillis()) else null,
            progress = task.progress,
            iconName = task.iconName,
            characterAttribute = task.characterAttribute,
            projectId = task.projectId
        )
        taskDao.updateTask(entity)

        taskDao.deleteTagsForTask(task.id)
        for (tagName in task.tags) {
            var tag = tagDao.getTagByName(tagName)
            if (tag == null) {
                tag = TagEntity(id = UUID.randomUUID().toString(), name = tagName, createdAt = System.currentTimeMillis())
                tagDao.insertTag(tag)
            }
            taskDao.insertTaskTag(TaskTagCrossRef(taskId = task.id, tagId = tag.id))
        }

        syncTaskWithPlanner(task.copy(date = normalizedDate, createdAt = preservedCreatedAt))
        com.example.services.challenges.ChallengeEventBus.emitTaskChanged(taskId = task.id, title = task.title)
    }

    suspend fun deleteTask(id: String) {
        taskDao.deleteTagsForTask(id)
        taskDao.deleteTaskById(id)
        plannerDao.deletePlannerItemByTaskId(id)
        val allItems = plannerDao.getAllPlannerItemsDirect()
        for (item in allItems) {
            if (item.id.startsWith("planner_task_${id}_") || item.id == "planner_task_$id" || item.taskId == id) {
                plannerDao.deletePlannerItemById(item.id)
            }
        }
        db.activityLogDao().deleteLogsForTask(id)
        com.example.services.challenges.ChallengeEventBus.emitTaskChanged(taskId = id, title = "Task deleted")
    }

    suspend fun deleteAllTasks() {
        taskDao.deleteAllTaskTags()
        taskDao.deleteAllTasks()
        plannerDao.deleteAllTaskPlannerItems()
        val allItems = plannerDao.getAllPlannerItemsDirect()
        for (item in allItems) {
            if (item.id.startsWith("planner_task_") || (!item.taskId.isNullOrBlank())) {
                plannerDao.deletePlannerItemById(item.id)
            }
        }
        db.activityLogDao().deleteTaskLogs()
        db.notificationDao().deleteTaskNotifications()
        com.example.services.challenges.ChallengeEventBus.emitTaskChanged(taskId = "all_tasks", title = "Tasks cleared")
    }

    suspend fun deleteCompletedTasks() {
        taskDao.deleteCompletedTasks()
        plannerDao.deleteCompletedTaskPlannerItems()
        val allItems = plannerDao.getAllPlannerItemsDirect()
        for (item in allItems) {
            if ((item.id.startsWith("planner_task_") || !item.taskId.isNullOrBlank()) && item.status == PlannerItemStatus.COMPLETED) {
                plannerDao.deletePlannerItemById(item.id)
            }
        }
        com.example.services.challenges.ChallengeEventBus.emitTaskChanged(taskId = "completed_tasks", title = "Completed tasks cleared")
    }

    private suspend fun syncTaskWithPlanner(task: PriorityTask) {
        // Requirement 7: Task with No Date must NOT appear in timeline, must not be attached to today/tomorrow.
        if (PlannerDateHelper.isNoDate(task.date)) {
            val existingItems = plannerDao.getAllPlannerItemsByTaskId(task.id)
            for (oldItem in existingItems) {
                plannerDao.deletePlannerItemById(oldItem.id)
            }
            return
        }

        val todayIso = PlannerDateHelper.getTodayIso()
        val repeat = task.repeat.split("|").firstOrNull()?.trim() ?: "None"
        val isRecurring = !repeat.equals("None", ignoreCase = true) && !repeat.equals("Once", ignoreCase = true) && repeat.isNotBlank()
        val cleanTime = if (PlannerDateHelper.isNoSpecificTime(task.time)) "" else task.time.trim()

        if (!isRecurring) {
            val targetDate = PlannerDateHelper.toIsoDate(task.date, todayIso)
            if (targetDate.isBlank()) {
                val existingItems = plannerDao.getAllPlannerItemsByTaskId(task.id)
                for (oldItem in existingItems) {
                    plannerDao.deletePlannerItemById(oldItem.id)
                }
                return
            }
            val targetId = "planner_task_${task.id}_$targetDate"
            val existing = plannerDao.getPlannerItemById(targetId)
            val status = if (task.completed) PlannerItemStatus.COMPLETED else PlannerItemStatus.PLANNED
            val startTime = cleanTime
            val endTime = if (existing != null && existing.endTime.isNotBlank() && existing.startTime == startTime) existing.endTime else ""

            // Clean up any old items on different dates for this non-recurring task
            val existingItems = plannerDao.getAllPlannerItemsByTaskId(task.id)
            for (oldItem in existingItems) {
                if (oldItem.id != targetId) {
                    plannerDao.deletePlannerItemById(oldItem.id)
                }
            }

            val item = PlannerItemEntity(
                id = targetId,
                title = task.title,
                date = targetDate,
                startTime = startTime,
                endTime = endTime,
                category = task.iconName.ifEmpty { "General" },
                colorHex = task.level.colorHex,
                iconName = task.iconName,
                description = task.description,
                status = status,
                taskId = task.id,
                habitId = null,
                createdAt = System.currentTimeMillis()
            )
            plannerDao.insertPlannerItem(item)
        } else {
            // Recurring task: sync instances across upcoming window
            for (offset in 0..14) {
                val d = PlannerDateHelper.addDays(todayIso, offset)
                val targetId = "planner_task_${task.id}_$d"
                val existing = plannerDao.getPlannerItemById(targetId)
                if (PlannerDateHelper.isTaskScheduledForDate(task.date, task.repeat, System.currentTimeMillis(), d, todayIso)) {
                    val status = existing?.status ?: (if (d == todayIso && task.completed) PlannerItemStatus.COMPLETED else PlannerItemStatus.PLANNED)
                    val startTime = cleanTime
                    val endTime = existing?.endTime ?: ""
                    val item = PlannerItemEntity(
                        id = targetId,
                        title = task.title,
                        date = d,
                        startTime = startTime,
                        endTime = endTime,
                        category = task.iconName.ifEmpty { "General" },
                        colorHex = task.level.colorHex,
                        iconName = task.iconName,
                        description = task.description,
                        status = status,
                        taskId = task.id,
                        habitId = null,
                        createdAt = System.currentTimeMillis()
                    )
                    plannerDao.insertPlannerItem(item)
                } else {
                    if (existing != null) {
                        plannerDao.deletePlannerItemById(targetId)
                    }
                }
            }
        }
    }
}
