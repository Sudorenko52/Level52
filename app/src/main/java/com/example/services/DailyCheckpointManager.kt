package com.example.services

import android.content.Context
import android.content.SharedPreferences
import com.example.Habit
import com.example.PriorityTask
import com.example.TaskStatus
import com.example.database.AppDatabase
import com.example.database.HabitRepository
import com.example.database.TaskRepository
import com.example.database.UserRepository
import com.example.models.StreakFrequencyType
import com.example.models.StreakItem
import com.example.models.StreakLinkedType
import com.example.utils.PlannerDateHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class DailyHabitStatus {
    PENDING,
    COMPLETED,
    MISSED
}

data class HabitDailyCheckpoint(
    val habitId: String,
    val dateIso: String,
    val status: DailyHabitStatus,
    val currentValue: Float,
    val maxValue: Float,
    val timestamp: Long = System.currentTimeMillis()
)

class DailyCheckpointManager private constructor(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("levelup_daily_checkpoint_v2", Context.MODE_PRIVATE)

    private val scope = CoroutineScope(Dispatchers.IO)

    private val _checkpointMap = MutableStateFlow<Map<String, Map<String, HabitDailyCheckpoint>>>(emptyMap())
    val checkpointMap: StateFlow<Map<String, Map<String, HabitDailyCheckpoint>>> = _checkpointMap.asStateFlow()

    private val _lastRolloverDate = MutableStateFlow<String>("")
    val lastRolloverDate: StateFlow<String> = _lastRolloverDate.asStateFlow()

    init {
        loadCheckpoints()
        startMidnightMonitoring()
    }

    companion object {
        @Volatile
        private var instance: DailyCheckpointManager? = null

        fun getInstance(context: Context): DailyCheckpointManager {
            return instance ?: synchronized(this) {
                instance ?: DailyCheckpointManager(context.applicationContext).also { instance = it }
            }
        }
    }

    private fun loadCheckpoints() {
        val lastDate = prefs.getString("last_processed_date", null) ?: PlannerDateHelper.getTodayIso()
        _lastRolloverDate.value = lastDate

        val rawJson = prefs.getString("checkpoints_json", null)
        val loaded = mutableMapOf<String, MutableMap<String, HabitDailyCheckpoint>>()
        if (!rawJson.isNullOrEmpty()) {
            try {
                val root = JSONObject(rawJson)
                val keys = root.keys()
                while (keys.hasNext()) {
                    val habitId = keys.next()
                    val datesObj = root.getJSONObject(habitId)
                    val dateMap = mutableMapOf<String, HabitDailyCheckpoint>()
                    val dateKeys = datesObj.keys()
                    while (dateKeys.hasNext()) {
                        val dateIso = dateKeys.next()
                        val recordObj = datesObj.getJSONObject(dateIso)
                        val statusStr = recordObj.optString("status", DailyHabitStatus.PENDING.name)
                        val status = try {
                            DailyHabitStatus.valueOf(statusStr)
                        } catch (_: Exception) {
                            DailyHabitStatus.PENDING
                        }
                        dateMap[dateIso] = HabitDailyCheckpoint(
                            habitId = habitId,
                            dateIso = dateIso,
                            status = status,
                            currentValue = recordObj.optDouble("currentValue", 0.0).toFloat(),
                            maxValue = recordObj.optDouble("maxValue", 1.0).toFloat(),
                            timestamp = recordObj.optLong("timestamp", System.currentTimeMillis())
                        )
                    }
                    loaded[habitId] = dateMap
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        _checkpointMap.value = loaded
    }

    private fun saveCheckpoints() {
        try {
            val root = JSONObject()
            val current = _checkpointMap.value
            for ((habitId, datesMap) in current) {
                val datesObj = JSONObject()
                for ((dateIso, record) in datesMap) {
                    val obj = JSONObject()
                    obj.put("habitId", record.habitId)
                    obj.put("dateIso", record.dateIso)
                    obj.put("status", record.status.name)
                    obj.put("currentValue", record.currentValue.toDouble())
                    obj.put("maxValue", record.maxValue.toDouble())
                    obj.put("timestamp", record.timestamp)
                    datesObj.put(dateIso, obj)
                }
                root.put(habitId, datesObj)
            }
            prefs.edit()
                .putString("checkpoints_json", root.toString())
                .putString("last_processed_date", _lastRolloverDate.value)
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Records or updates progress for a habit on a given date.
     * PENDING -> COMPLETED only when actual completion happens.
     */
    fun recordHabitProgress(
        habitId: String,
        currentValue: Float,
        maxValue: Float,
        isCompleted: Boolean,
        dateIso: String = PlannerDateHelper.getTodayIso()
    ) {
        val status = if (isCompleted || (maxValue > 0 && currentValue >= maxValue)) {
            DailyHabitStatus.COMPLETED
        } else {
            DailyHabitStatus.PENDING
        }

        val record = HabitDailyCheckpoint(
            habitId = habitId,
            dateIso = dateIso,
            status = status,
            currentValue = currentValue,
            maxValue = maxValue,
            timestamp = System.currentTimeMillis()
        )

        _checkpointMap.update { current ->
            val updated = current.toMutableMap()
            val habitMap = (updated[habitId] ?: emptyMap()).toMutableMap()
            habitMap[dateIso] = record
            updated[habitId] = habitMap
            updated
        }
        saveCheckpoints()
    }

    /**
     * Returns the habit status for a specific date:
     * COMPLETED, PENDING, or MISSED.
     */
    fun getHabitStatus(habitId: String, dateIso: String): DailyHabitStatus {
        val todayIso = PlannerDateHelper.getTodayIso()
        val record = _checkpointMap.value[habitId]?.get(dateIso)

        return if (dateIso == todayIso) {
            record?.status ?: DailyHabitStatus.PENDING
        } else if (dateIso < todayIso) {
            // Past day: If marked COMPLETED, it is COMPLETED.
            // If it was PENDING or not recorded, at 00:00 it became MISSED!
            if (record?.status == DailyHabitStatus.COMPLETED) {
                DailyHabitStatus.COMPLETED
            } else {
                DailyHabitStatus.MISSED
            }
        } else {
            // Future day
            DailyHabitStatus.PENDING
        }
    }

    /**
     * History for past N days for this habit.
     */
    fun getHabitHistory(habitId: String, daysCount: Int = 14): List<HabitDailyCheckpoint> {
        val todayIso = PlannerDateHelper.getTodayIso()
        val list = mutableListOf<HabitDailyCheckpoint>()
        for (i in (daysCount - 1) downTo 0) {
            val dateIso = PlannerDateHelper.addDays(todayIso, -i)
            val existing = _checkpointMap.value[habitId]?.get(dateIso)
            val status = getHabitStatus(habitId, dateIso)
            list.add(
                existing?.copy(status = status) ?: HabitDailyCheckpoint(
                    habitId = habitId,
                    dateIso = dateIso,
                    status = status,
                    currentValue = 0f,
                    maxValue = 1f
                )
            )
        }
        return list
    }

    /**
     * Single unified point for midnight transition:
     * Closes yesterday (PENDING -> MISSED), resets today (currentValue -> 0),
     * archives tasks (Completed Archive vs Not Completed Archive),
     * and synchronizes streaks.
     */
    fun checkAndPerformRollover(): Boolean {
        val todayIso = PlannerDateHelper.getTodayIso()
        val lastDate = prefs.getString("last_processed_date", null)

        if (lastDate == null) {
            prefs.edit().putString("last_processed_date", todayIso).apply()
            _lastRolloverDate.value = todayIso
            return false
        }

        if (lastDate == todayIso) {
            return false // Already up to date for today
        }

        scope.launch {
            performFullRollover(lastDate, todayIso)
        }
        return true
    }

    private suspend fun performFullRollover(fromPastDate: String, todayIso: String) {
        val db = AppDatabase.getDatabase(context)
        val habitRepo = HabitRepository(db)
        val taskRepo = TaskRepository(db)
        val userRepo = UserRepository(db)
        val streakMgr = StreakManager.getInstance(context)

        // 1. Calculate missing dates from fromPastDate up to yesterday
        val datesToClose = mutableListOf<String>()
        var curDate = fromPastDate
        while (curDate < todayIso) {
            datesToClose.add(curDate)
            curDate = PlannerDateHelper.addDays(curDate, 1)
        }

        val allHabits = habitRepo.getAllHabitsDirect()
        val allTasks = taskRepo.getAllTasksDirect()

        // 2. Close each past date:
        // PENDING -> MISSED (PENDING cannot automatically become COMPLETED!)
        val updatedMap = _checkpointMap.value.toMutableMap()

        for (pastDate in datesToClose) {
            // HABITS CHECKPOINT:
            for (habit in allHabits) {
                val habitDates = (updatedMap[habit.id] ?: emptyMap()).toMutableMap()
                val existing = habitDates[pastDate]

                // If habit was completed on that day (or if it's fromPastDate and habit is marked completed in DB)
                val wasCompleted = if (existing != null) {
                    existing.status == DailyHabitStatus.COMPLETED
                } else if (pastDate == fromPastDate) {
                    habit.completed
                } else {
                    false
                }

                val finalStatus = if (wasCompleted) DailyHabitStatus.COMPLETED else DailyHabitStatus.MISSED
                habitDates[pastDate] = HabitDailyCheckpoint(
                    habitId = habit.id,
                    dateIso = pastDate,
                    status = finalStatus,
                    currentValue = if (wasCompleted) habit.maxValue else (existing?.currentValue ?: 0f),
                    maxValue = habit.maxValue,
                    timestamp = System.currentTimeMillis()
                )
                updatedMap[habit.id] = habitDates
            }

            // STREAKS CHECKPOINT for past date:
            val streaks = streakMgr.streaks.value
            for (streak in streaks) {
                if (streak.linkedType == StreakLinkedType.HABIT && streak.linkedId != null) {
                    val habitStatus = updatedMap[streak.linkedId]?.get(pastDate)?.status
                    if (habitStatus == DailyHabitStatus.COMPLETED) {
                        if (!streak.completionDates.contains(pastDate)) {
                            streakMgr.recordCompletion(streak.id, pastDate, awardXpIfAutonomous = false)
                        }
                    } else {
                        // Habit was missed -> Streak must be missed!
                        if (streak.completionDates.contains(pastDate)) {
                            streakMgr.uncompleteToday(streak.id, pastDate)
                        }
                    }
                }
            }

            // TASKS CHECKPOINT for past date:
            // Yesterday's tasks:
            // Completed -> ARCHIVED_COMPLETED
            // Not Completed -> ARCHIVED_NOT_COMPLETED (does NOT disappear!)
            for (task in allTasks) {
                val resolvedDateIso = PlannerDateHelper.resolveTaskDateIso(task.date, task.createdAt, todayIso)
                val matchesPastDate = resolvedDateIso == pastDate

                if (matchesPastDate && (task.status == TaskStatus.ACTIVE || task.status == TaskStatus.COMPLETED)) {
                    if (task.completed) {
                        val archivedTask = task.copy(
                            status = TaskStatus.ARCHIVED_COMPLETED,
                            date = pastDate
                        )
                        taskRepo.updateTask(archivedTask)
                    } else {
                        val uncompletedArchivedTask = task.copy(
                            status = TaskStatus.ARCHIVED_NOT_COMPLETED,
                            date = pastDate
                        )
                        taskRepo.updateTask(uncompletedArchivedTask)
                    }

                    // Recurring daily task: create a fresh instance for today!
                    if (task.repeat.contains("Daily", ignoreCase = true) || task.repeat.contains("Every Day", ignoreCase = true)) {
                        val newTaskForToday = PriorityTask(
                            id = UUID.randomUUID().toString(),
                            title = task.title,
                            level = task.level,
                            iconName = task.iconName,
                            completed = false,
                            description = task.description,
                            xpReward = task.xpReward,
                            coinReward = task.coinReward,
                            time = task.time,
                            date = todayIso,
                            progress = 0f,
                            tags = task.tags,
                            repeat = task.repeat,
                            status = TaskStatus.ACTIVE,
                            characterAttribute = task.characterAttribute,
                            projectId = task.projectId
                        )
                        taskRepo.insertTask(newTaskForToday)
                    }
                }
            }
        }

        // 3. NEW DAY (TODAY):
        // Habit values RESET TO 0!
        // Drink water 2.5/2.5 -> 0/2.5, Reading 20/20 -> 0/20, etc.
        for (habit in allHabits) {
            val resetHabit = habit.copy(
                currentValue = 0f,
                completed = false,
                subtitle = "0%"
            )
            habitRepo.updateHabit(resetHabit)

            // Today's checkpoint starts at PENDING
            val habitDates = (updatedMap[habit.id] ?: emptyMap()).toMutableMap()
            habitDates[todayIso] = HabitDailyCheckpoint(
                habitId = habit.id,
                dateIso = todayIso,
                status = DailyHabitStatus.PENDING,
                currentValue = 0f,
                maxValue = habit.maxValue,
                timestamp = System.currentTimeMillis()
            )
            updatedMap[habit.id] = habitDates
        }

        // Reset User's daily earned stats
        val userStats = userRepo.getUserStatsDirect()
        if (userStats != null) {
            userRepo.saveUserStats(
                userStats.copy(
                    todayXpEarned = 0,
                    todayCoinsEarned = 0
                )
            )
        }

        // Save updated checkpoints
        _checkpointMap.value = updatedMap
        _lastRolloverDate.value = todayIso
        saveCheckpoints()

        // Sync with planner for today
        try {
            db.plannerDao()
            val plannerRepo = com.example.database.PlannerRepository(db)
            plannerRepo.syncAllHabitsWithPlanner(todayIso)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Monitors time so that when 00:00 midnight strikes,
     * rollover triggers automatically even if user doesn't restart app.
     */
    private fun startMidnightMonitoring() {
        scope.launch {
            while (isActive) {
                try {
                    val currentToday = PlannerDateHelper.getTodayIso()
                    val lastDate = _lastRolloverDate.value
                    if (lastDate.isNotEmpty() && lastDate != currentToday) {
                        performFullRollover(lastDate, currentToday)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(30_000L) // check every 30 seconds
            }
        }
    }
}
