package com.example.database

import com.example.TaskStatus
import com.example.models.PlannerItem
import com.example.models.PlannerItemStatus
import com.example.utils.PlannerDateHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class PlannerRepository(private val db: AppDatabase) {
    private val plannerDao = db.plannerDao()
    private val taskDao = db.taskDao()
    private val habitDao = db.habitDao()

    val allPlannerItemsFlow: Flow<List<PlannerItem>> = plannerDao.getAllPlannerItemsFlow().map { list ->
        list.map { it.toModel() }
    }

    fun getItemsForDateFlow(date: String): Flow<List<PlannerItem>> =
        plannerDao.getPlannerItemsForDateFlow(date).map { list ->
            list.map { it.toModel() }
        }

    suspend fun getItemById(id: String): PlannerItem? {
        return plannerDao.getPlannerItemById(id)?.toModel()
    }

    suspend fun insertItem(item: PlannerItem) {
        plannerDao.insertPlannerItem(item.toEntity())
        if (item.taskId != null) {
            syncTaskSchedule(item.taskId, item.date, item.startTime)
        }
    }

    suspend fun updateItem(item: PlannerItem) {
        plannerDao.updatePlannerItem(item.toEntity())
        if (item.taskId != null) {
            syncTaskSchedule(item.taskId, item.date, item.startTime)
        }
    }

    suspend fun deleteItem(id: String) {
        val existing = plannerDao.getPlannerItemById(id)
        plannerDao.deletePlannerItemById(id)
        if (existing?.taskId != null) {
            // If non-recurring task or deleted from planner, delete all related entries
            val task = taskDao.getTaskById(existing.taskId)
            val repeat = task?.repeatType?.split("|")?.firstOrNull()?.trim() ?: "None"
            val isRecurring = !repeat.equals("None", ignoreCase = true) && !repeat.equals("Once", ignoreCase = true) && repeat.isNotBlank()
            if (!isRecurring) {
                taskDao.deleteTagsForTask(existing.taskId)
                taskDao.deleteTaskById(existing.taskId)
                plannerDao.deletePlannerItemByTaskId(existing.taskId)
            }
        }
    }

    suspend fun setItemTime(plannerItemId: String, startTime: String, endTime: String = "") {
        val item = plannerDao.getPlannerItemById(plannerItemId) ?: return
        val updated = item.copy(startTime = startTime.trim(), endTime = endTime.trim())
        plannerDao.updatePlannerItem(updated)
        if (item.taskId != null) {
            val task = taskDao.getTaskById(item.taskId)
            if (task != null) {
                taskDao.updateTask(task.copy(dueTime = startTime.trim()))
            }
        }
        if (item.habitId != null) {
            val habit = habitDao.getHabitById(item.habitId)
            if (habit != null) {
                val cleanStart = startTime.trim()
                val cleanEnd = endTime.trim()
                val formattedReminder = if (cleanEnd.isNotBlank()) "$cleanStart - $cleanEnd" else cleanStart
                habitDao.updateHabit(habit.copy(reminderTime = formattedReminder.ifBlank { null }))

                // Keep all scheduled instances of this recurring habit aligned in Planner
                val allHabitItems = plannerDao.getAllPlannerItemsByHabitId(item.habitId)
                for (hItem in allHabitItems) {
                    plannerDao.updatePlannerItem(hItem.copy(startTime = cleanStart, endTime = cleanEnd))
                }
            }
        }
    }

    suspend fun setTaskTime(plannerItemId: String, newTime: String) {
        setItemTime(plannerItemId, newTime, "")
    }

    suspend fun syncTaskSchedule(taskId: String, newDate: String, newTime: String) {
        val task = taskDao.getTaskById(taskId) ?: return
        val taskDate = PlannerDateHelper.toTaskDate(newDate)
        val updatedTask = task.copy(
            dueDate = taskDate,
            dueTime = newTime.trim()
        )
        taskDao.updateTask(updatedTask)
    }

    suspend fun syncHabitSchedule(habitId: String, newTime: String, newEndTime: String = "") {
        val habit = habitDao.getHabitById(habitId) ?: return
        val cleanStart = newTime.trim()
        val cleanEnd = newEndTime.trim()
        val formattedReminder = if (cleanEnd.isNotBlank()) "$cleanStart - $cleanEnd" else cleanStart
        habitDao.updateHabit(habit.copy(reminderTime = formattedReminder.ifBlank { null }))

        val allHabitItems = plannerDao.getAllPlannerItemsByHabitId(habitId)
        for (hItem in allHabitItems) {
            plannerDao.updatePlannerItem(hItem.copy(startTime = cleanStart, endTime = cleanEnd))
        }
    }

    suspend fun syncTaskCompletion(taskId: String, completed: Boolean, targetDate: String = PlannerDateHelper.getTodayIso()) {
        val entity = plannerDao.getPlannerItemByTaskIdAndDate(taskId, targetDate)
            ?: plannerDao.getPlannerItemByTaskId(taskId)
            ?: return
        val newStatus = if (completed) PlannerItemStatus.COMPLETED else PlannerItemStatus.PLANNED
        plannerDao.updatePlannerItem(entity.copy(status = newStatus))
    }

    suspend fun syncHabitCompletion(habitId: String, completed: Boolean, targetDate: String = PlannerDateHelper.getTodayIso()) {
        val targetId = "planner_habit_${habitId}_$targetDate"
        val entity = plannerDao.getPlannerItemById(targetId)
            ?: plannerDao.getPlannerItemByHabitIdAndDate(habitId, targetDate)
            ?: plannerDao.getPlannerItemByHabitId(habitId)
            ?: return
        val newStatus = if (completed) PlannerItemStatus.COMPLETED else PlannerItemStatus.PLANNED
        plannerDao.updatePlannerItem(entity.copy(status = newStatus))
    }

    suspend fun rescheduleItem(id: String, newDate: String, newStartTime: String, newEndTime: String) {
        val item = plannerDao.getPlannerItemById(id) ?: return
        val oldDate = item.date
        val newTrimmedStart = newStartTime.trim()
        val newTrimmedEnd = newEndTime.trim()

        if (item.taskId != null) {
            val task = taskDao.getTaskById(item.taskId)
            val repeat = task?.repeatType?.split("|")?.firstOrNull()?.trim() ?: "None"
            val isRecurring = !repeat.equals("None", ignoreCase = true) && !repeat.equals("Once", ignoreCase = true) && repeat.isNotBlank()

            if (!isRecurring && task != null) {
                // Regular task: move task's dueDate and dueTime
                val updatedTask = task.copy(
                    dueDate = PlannerDateHelper.toTaskDate(newDate),
                    dueTime = newTrimmedStart
                )
                taskDao.updateTask(updatedTask)
            }

            // Remove old entry if date changed
            if (oldDate != newDate) {
                plannerDao.deletePlannerItemById(id)
            }
            val newId = "planner_task_${item.taskId}_$newDate"
            val updated = item.copy(
                id = newId,
                date = newDate,
                startTime = newTrimmedStart,
                endTime = newTrimmedEnd
            )
            plannerDao.insertPlannerItem(updated)
        } else if (item.habitId != null) {
            if (oldDate != newDate) {
                plannerDao.deletePlannerItemById(id)
            }
            val newId = "planner_habit_${item.habitId}_$newDate"
            val updated = item.copy(
                id = newId,
                date = newDate,
                startTime = newTrimmedStart,
                endTime = newTrimmedEnd
            )
            plannerDao.insertPlannerItem(updated)
        } else {
            // Standalone planner item
            val updated = item.copy(
                date = newDate,
                startTime = newTrimmedStart,
                endTime = newTrimmedEnd
            )
            plannerDao.updatePlannerItem(updated)
        }
    }

    /**
     * Clean up legacy items stored with single-key IDs like "planner_task_${taskId}"
     */
    suspend fun cleanupLegacyPlannerItems() {
        plannerDao.deleteSampleDuplicates()
        val allHabits = habitDao.getAllHabitsDirect().associateBy { it.id }
        val allItems = plannerDao.getAllPlannerItemsDirect()
        for (entity in allItems) {
            if (entity.taskId != null && entity.id == "planner_task_${entity.taskId}") {
                plannerDao.deletePlannerItemById(entity.id)
            }
            if (entity.habitId != null) {
                val habit = allHabits[entity.habitId]
                if (habit == null) {
                    plannerDao.deletePlannerItemById(entity.id)
                } else if (entity.id == "planner_habit_${entity.habitId}") {
                    plannerDao.deletePlannerItemById(entity.id)
                } else {
                    val (habitStart, habitEnd) = parseHabitTimes(habit.reminderTime)
                    val cleanStart = habitStart.trim()
                    val cleanEnd = habitEnd.trim()
                    if (cleanStart.isBlank() && entity.startTime.isNotBlank()) {
                        plannerDao.updatePlannerItem(entity.copy(startTime = "", endTime = ""))
                    } else if (cleanStart.isNotBlank() && (entity.startTime != cleanStart || entity.endTime != cleanEnd)) {
                        plannerDao.updatePlannerItem(entity.copy(startTime = cleanStart, endTime = cleanEnd))
                    }
                }
            }
        }
    }

    /**
     * Synchronizes tasks and habits for a specific [targetDate].
     * Items are only created or maintained on this date if they are explicitly scheduled for it.
     */
    suspend fun syncPlannerForDate(targetDate: String, todayDate: String = PlannerDateHelper.getTodayIso()) {
        val tasks = taskDao.getAllTasksDirect()
        for (task in tasks) {
            val isScheduled = PlannerDateHelper.isTaskScheduledForDate(
                taskDueDate = task.dueDate,
                repeatType = task.repeatType,
                createdAt = task.createdAt,
                targetDate = targetDate,
                todayIso = todayDate
            )
            val targetId = "planner_task_${task.id}_$targetDate"
            val existing = plannerDao.getPlannerItemById(targetId)

            if (isScheduled) {
                val repeat = task.repeatType.split("|").firstOrNull()?.trim() ?: "None"
                val isNonRecurring = repeat.equals("None", ignoreCase = true) || repeat.equals("Once", ignoreCase = true) || repeat.isBlank()
                val cleanTaskTime = if (PlannerDateHelper.isNoSpecificTime(task.dueTime)) "" else task.dueTime.trim()
                val startTime = if (existing != null && existing.startTime.isNotBlank()) existing.startTime else cleanTaskTime
                val endTime = existing?.endTime ?: ""

                val defaultStatus = if (isNonRecurring && task.status == TaskStatus.COMPLETED) {
                    PlannerItemStatus.COMPLETED
                } else if (existing != null) {
                    existing.status
                } else {
                    PlannerItemStatus.PLANNED
                }

                val itemEntity = PlannerItemEntity(
                    id = targetId,
                    title = task.title,
                    date = targetDate,
                    startTime = startTime,
                    endTime = endTime,
                    category = task.iconName.ifEmpty { "General" },
                    colorHex = task.priority.colorHex,
                    iconName = task.iconName,
                    description = task.description,
                    status = defaultStatus,
                    taskId = task.id,
                    habitId = null,
                    createdAt = task.createdAt
                )
                plannerDao.insertPlannerItem(itemEntity)
            } else {
                // If not scheduled for this date, ensure no phantom copy exists
                if (existing != null) {
                    plannerDao.deletePlannerItemById(targetId)
                }
            }
        }

        val habits = habitDao.getAllHabitsDirect()
        for (habit in habits) {
            val isScheduled = PlannerDateHelper.isHabitScheduledForDate(
                schedule = habit.schedule,
                targetDate = targetDate
            )
            val targetId = "planner_habit_${habit.id}_$targetDate"
            val existing = plannerDao.getPlannerItemById(targetId)

            if (isScheduled) {
                val (habitStart, habitEnd) = parseHabitTimes(habit.reminderTime)
                val cleanStart = habitStart.trim()
                val cleanEnd = habitEnd.trim()

                val status = if (targetDate == todayDate) {
                    if (habit.completed) PlannerItemStatus.COMPLETED else PlannerItemStatus.PLANNED
                } else if (existing != null) {
                    existing.status
                } else {
                    PlannerItemStatus.PLANNED
                }

                val itemEntity = PlannerItemEntity(
                    id = targetId,
                    title = habit.title,
                    date = targetDate,
                    startTime = cleanStart, // Never default to 18:00! If habit has no time, it is Unscheduled.
                    endTime = cleanEnd,
                    category = "Habit",
                    colorHex = habit.colorHex,
                    iconName = habit.icon,
                    description = habit.description,
                    status = status,
                    taskId = null,
                    habitId = habit.id,
                    createdAt = habit.createdAt
                )
                plannerDao.insertPlannerItem(itemEntity)

                // Remove any duplicate items for this habit on this targetDate
                val duplicates = plannerDao.getAllPlannerItemsByHabitId(habit.id).filter { it.date == targetDate && it.id != targetId }
                for (dup in duplicates) {
                    plannerDao.deletePlannerItemById(dup.id)
                }
            } else {
                if (existing != null) {
                    plannerDao.deletePlannerItemById(targetId)
                }
            }
        }
    }

    /**
     * Syncs a window of days around [centerDate].
     */
    suspend fun syncPlannerForWindow(centerDate: String, daysBefore: Int = 3, daysAfter: Int = 14) {
        cleanupLegacyPlannerItems()
        for (offset in -daysBefore..daysAfter) {
            val date = PlannerDateHelper.addDays(centerDate, offset)
            syncPlannerForDate(date, centerDate)
        }
    }

    suspend fun syncAllTasksWithPlanner(todayDate: String = PlannerDateHelper.getTodayIso()) {
        syncPlannerForWindow(todayDate)
    }

    suspend fun syncAllHabitsWithPlanner(todayDate: String = PlannerDateHelper.getTodayIso()) {
        syncPlannerForWindow(todayDate)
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

    suspend fun seedInitialItemsIfEmpty(todayDate: String) {
        cleanupLegacyPlannerItems()

        val existingMorning = plannerDao.getPlannerItemById("seed_morning_routine_$todayDate")
            ?: plannerDao.getPlannerItemById("seed_morning_routine")
        if (existingMorning == null) {
            val sampleItems = listOf(
                PlannerItem(
                    id = "seed_morning_routine_$todayDate",
                    title = "Morning routine",
                    date = todayDate,
                    startTime = "09:00",
                    endTime = "09:30",
                    category = "Routine",
                    colorHex = 0xFF4CAF50,
                    iconName = "Clean",
                    description = "Healthy breakfast, hydration, stretching",
                    status = PlannerItemStatus.COMPLETED
                ),
                PlannerItem(
                    id = "seed_work_$todayDate",
                    title = "Work",
                    date = todayDate,
                    startTime = "11:00",
                    endTime = "13:00",
                    category = "Work",
                    colorHex = 0xFF00F0FF,
                    iconName = "Work",
                    description = "Deep focus and daily priorities",
                    status = PlannerItemStatus.COMPLETED
                )
            )

            for (item in sampleItems) {
                plannerDao.insertPlannerItem(item.toEntity())
            }
        }

        // Sync tasks and habits for the active window
        syncPlannerForWindow(todayDate)
    }

    private fun PlannerItemEntity.toModel(): PlannerItem {
        return PlannerItem(
            id = id,
            title = title,
            date = date,
            startTime = startTime,
            endTime = endTime,
            category = category,
            colorHex = colorHex,
            iconName = iconName,
            description = description,
            status = status,
            taskId = taskId,
            habitId = habitId,
            createdAt = createdAt
        )
    }

    private fun PlannerItem.toEntity(): PlannerItemEntity {
        return PlannerItemEntity(
            id = id.ifEmpty { UUID.randomUUID().toString() },
            title = title,
            date = date,
            startTime = startTime,
            endTime = endTime,
            category = category,
            colorHex = colorHex,
            iconName = iconName,
            description = description,
            status = status,
            taskId = taskId,
            habitId = habitId,
            createdAt = createdAt
        )
    }
}
