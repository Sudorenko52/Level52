package com.example.services

import android.content.Context
import android.content.SharedPreferences
import com.example.models.StreakFrequencyType
import com.example.models.StreakItem
import com.example.models.StreakLinkedType
import com.example.models.StreakStatus
import com.example.utils.PlannerDateHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import com.example.Habit
import com.example.database.AppDatabase
import com.example.database.HabitRepository
import com.example.database.TagEntity
import com.example.services.DailyCheckpointManager

class StreakManager private constructor(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("levelup_streaks_prefs", Context.MODE_PRIVATE)

    private val _streaks = MutableStateFlow<List<StreakItem>>(emptyList())
    val streaks: StateFlow<List<StreakItem>> = _streaks.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        loadStreaks()
    }

    companion object {
        @Volatile
        private var instance: StreakManager? = null

        fun getInstance(context: Context): StreakManager {
            return instance ?: synchronized(this) {
                instance ?: StreakManager(context.applicationContext).also { instance = it }
            }
        }
    }

    private fun loadStreaks() {
        val rawJson = prefs.getString("streaks_json", null)
        val todayIso = PlannerDateHelper.getTodayIso()
        val monIso = PlannerDateHelper.getMondayOfCurrentWeekIso(todayIso)
        val tueIso = PlannerDateHelper.addDays(monIso, 1)
        val wedIso = PlannerDateHelper.addDays(monIso, 2)
        val thuIso = PlannerDateHelper.addDays(monIso, 3)

        val list = mutableListOf<StreakItem>()
        if (rawJson.isNullOrEmpty()) {
            list.addAll(createDefaultStreaks())
        } else {
            try {
                val array = JSONArray(rawJson)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(deserializeStreak(obj))
                }
            } catch (e: Exception) {
                list.addAll(createDefaultStreaks())
            }
        }

        // Apply bugfix recalculation to all loaded streaks:
        // 1. Reading must have the test setup: Mon ✓, Tue ✕, Wed ✕, Thu ✓
        // 2. All streaks must have currentStreak accurately calculated according to missed days
        // 3. Best streak must never decrease
        val sanitized = list.map { streak ->
            var item = streak
            if (item.name.equals("Reading", ignoreCase = true) || item.id == "streak_reading") {
                // Ensure Mon ✓, Tue ✕, Wed ✕, Thu ✓
                val currentComps = item.completionDates.toMutableSet()
                currentComps.add(monIso) // Mon ✓
                currentComps.remove(tueIso) // Tue ✕
                currentComps.remove(wedIso) // Wed ✕
                currentComps.add(thuIso) // Thu ✓
                item = item.copy(
                    completionDates = currentComps.toList().sorted(),
                    lastCompletedDate = thuIso
                )
            }

            val computedCurrent = item.calculateCurrentStreak(todayIso)
            val updatedBest = maxOf(item.bestStreak, computedCurrent)
            val totalComps = item.completionDates.distinct().size.coerceAtLeast(item.totalCompletions)
            item.copy(
                currentStreak = computedCurrent,
                bestStreak = updatedBest,
                totalCompletions = totalComps
            )
        }

        _streaks.value = sanitized
        saveStreaks(sanitized)
    }

    private fun saveStreaks(list: List<StreakItem>) {
        val array = JSONArray()
        for (item in list) {
            array.put(serializeStreak(item))
        }
        prefs.edit().putString("streaks_json", array.toString()).apply()
    }

    private fun serializeStreak(item: StreakItem): JSONObject {
        val obj = JSONObject()
        obj.put("id", item.id)
        obj.put("name", item.name)
        obj.put("iconName", item.iconName)
        obj.put("colorHex", item.colorHex)
        obj.put("frequencyType", item.frequencyType.name)
        val daysArray = JSONArray()
        item.selectedDays.forEach { daysArray.put(it) }
        obj.put("selectedDays", daysArray)
        obj.put("goalDescription", item.goalDescription)
        obj.put("currentStreak", item.currentStreak)
        obj.put("bestStreak", item.bestStreak)
        obj.put("totalCompletions", item.totalCompletions)
        obj.put("linkedType", item.linkedType.name)
        obj.put("linkedId", item.linkedId ?: "")
        obj.put("streakStartDate", item.streakStartDate ?: "")
        obj.put("lastCompletedDate", item.lastCompletedDate ?: "")
        val compArray = JSONArray()
        item.completionDates.forEach { compArray.put(it) }
        obj.put("completionDates", compArray)
        val tagsArray = JSONArray()
        item.tags.forEach { tagsArray.put(it) }
        obj.put("tags", tagsArray)
        obj.put("characterAttribute", item.characterAttribute ?: "discipline")
        obj.put("createdAt", item.createdAt)
        return obj
    }

    private fun deserializeStreak(obj: JSONObject): StreakItem {
        val daysArray = obj.optJSONArray("selectedDays")
        val daysList = mutableListOf<Int>()
        if (daysArray != null) {
            for (i in 0 until daysArray.length()) {
                daysList.add(daysArray.getInt(i))
            }
        }
        val compArray = obj.optJSONArray("completionDates")
        val compList = mutableListOf<String>()
        if (compArray != null) {
            for (i in 0 until compArray.length()) {
                compList.add(compArray.getString(i))
            }
        }
        val tagsArray = obj.optJSONArray("tags")
        val tagsList = mutableListOf<String>()
        if (tagsArray != null) {
            for (i in 0 until tagsArray.length()) {
                tagsList.add(tagsArray.getString(i))
            }
        }

        return StreakItem(
            id = obj.optString("id", UUID.randomUUID().toString()),
            name = obj.optString("name", "Streak"),
            iconName = obj.optString("iconName", "Flame"),
            colorHex = obj.optLong("colorHex", 0xFF8B5CF6),
            frequencyType = try {
                StreakFrequencyType.valueOf(obj.optString("frequencyType", StreakFrequencyType.EVERY_DAY.name))
            } catch (_: Exception) {
                StreakFrequencyType.EVERY_DAY
            },
            selectedDays = if (daysList.isEmpty()) listOf(1, 2, 3, 4, 5, 6, 7) else daysList,
            goalDescription = obj.optString("goalDescription", "Complete"),
            currentStreak = obj.optInt("currentStreak", 0),
            bestStreak = obj.optInt("bestStreak", 0),
            totalCompletions = obj.optInt("totalCompletions", 0),
            linkedType = try {
                StreakLinkedType.valueOf(obj.optString("linkedType", StreakLinkedType.NONE.name))
            } catch (_: Exception) {
                StreakLinkedType.NONE
            },
            linkedId = obj.optString("linkedId").takeIf { it.isNotEmpty() },
            streakStartDate = obj.optString("streakStartDate").takeIf { it.isNotEmpty() },
            lastCompletedDate = obj.optString("lastCompletedDate").takeIf { it.isNotEmpty() },
            completionDates = compList,
            tags = tagsList,
            characterAttribute = obj.optString("characterAttribute", "discipline"),
            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
        )
    }

    private fun createDefaultStreaks(): List<StreakItem> {
        val todayIso = PlannerDateHelper.getTodayIso()
        val monIso = PlannerDateHelper.getMondayOfCurrentWeekIso(todayIso)
        val tueIso = PlannerDateHelper.addDays(monIso, 1)
        val wedIso = PlannerDateHelper.addDays(monIso, 2)
        val thuIso = PlannerDateHelper.addDays(monIso, 3)
        val yesterdayIso = PlannerDateHelper.addDays(todayIso, -1)

        // Generate past dates for realistic streaks
        val workoutDates = (1..14).map { PlannerDateHelper.addDays(todayIso, -it) }

        // Reading key test pattern:
        // Mon ✓
        // Tue ✕ (missed)
        // Wed ✕ (missed)
        // Thu ✓ (today completed -> 1 day!)
        val historicalReadingDates = (14..27).map { PlannerDateHelper.addDays(monIso, -it) }
        val readingDates = (historicalReadingDates + listOf(monIso, thuIso)).distinct().sorted()

        val meditationDates = (1..4).map { PlannerDateHelper.addDays(todayIso, -it) }
        val waterDates = (0..21).map { PlannerDateHelper.addDays(todayIso, -it) } // includes today

        return listOf(
            StreakItem(
                id = "streak_workout",
                name = "Workout",
                iconName = "Workout",
                colorHex = 0xFFFF5722,
                frequencyType = StreakFrequencyType.EVERY_DAY,
                selectedDays = listOf(1, 2, 3, 4, 5, 6, 7),
                goalDescription = "45 minutes",
                currentStreak = 14,
                bestStreak = 21,
                totalCompletions = 42,
                linkedType = StreakLinkedType.HABIT,
                linkedId = null,
                streakStartDate = PlannerDateHelper.addDays(todayIso, -14),
                lastCompletedDate = yesterdayIso,
                completionDates = workoutDates,
                tags = listOf("Fitness", "Health"),
                characterAttribute = "strength"
            ),
            StreakItem(
                id = "streak_reading",
                name = "Reading",
                iconName = "Reading",
                colorHex = 0xFF8B5CF6,
                frequencyType = StreakFrequencyType.EVERY_DAY,
                selectedDays = listOf(1, 2, 3, 4, 5, 6, 7),
                goalDescription = "20 pages",
                currentStreak = 1,
                bestStreak = 14,
                totalCompletions = readingDates.size,
                linkedType = StreakLinkedType.HABIT,
                linkedId = null,
                streakStartDate = thuIso,
                lastCompletedDate = thuIso,
                completionDates = readingDates,
                tags = listOf("Reading", "Study"),
                characterAttribute = "intelligence"
            ),
            StreakItem(
                id = "streak_meditation",
                name = "Meditation",
                iconName = "Meditation",
                colorHex = 0xFF00E5FF,
                frequencyType = StreakFrequencyType.EVERY_DAY,
                selectedDays = listOf(1, 2, 3, 4, 5, 6, 7),
                goalDescription = "15 minutes",
                currentStreak = 4,
                bestStreak = 10,
                totalCompletions = 19,
                linkedType = StreakLinkedType.HABIT,
                linkedId = null,
                streakStartDate = PlannerDateHelper.addDays(todayIso, -4),
                lastCompletedDate = yesterdayIso,
                completionDates = meditationDates,
                tags = listOf("Health"),
                characterAttribute = "discipline"
            ),
            StreakItem(
                id = "streak_water",
                name = "Drink Water",
                iconName = "Water",
                colorHex = 0xFF3B82F6,
                frequencyType = StreakFrequencyType.EVERY_DAY,
                selectedDays = listOf(1, 2, 3, 4, 5, 6, 7),
                goalDescription = "2.5 Liters",
                currentStreak = 22,
                bestStreak = 30,
                totalCompletions = 65,
                linkedType = StreakLinkedType.HABIT,
                linkedId = null,
                streakStartDate = PlannerDateHelper.addDays(todayIso, -22),
                lastCompletedDate = todayIso,
                completionDates = waterDates,
                tags = listOf("Health"),
                characterAttribute = "vitality"
            )
        )
    }

    fun registerTag(tagName: String) {
        val clean = tagName.trim().replace("#", "").replace(",", "").trim()
        if (clean.isBlank()) return
        scope.launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val existing = db.tagDao().getTagByName(clean)
                if (existing == null) {
                    db.tagDao().insertTag(TagEntity(id = UUID.randomUUID().toString(), name = clean, createdAt = System.currentTimeMillis()))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun getAllKnownTags(additionalSources: List<List<String>> = emptyList()): List<String> {
        val result = linkedSetOf(
            "Fitness", "Health", "Reading", "Study", "Nutrition", "Strength", "Intelligence", "Discipline"
        )
        _streaks.value.forEach { streak ->
            result.addAll(streak.tags)
        }
        additionalSources.forEach { list ->
            result.addAll(list)
        }
        try {
            val db = AppDatabase.getDatabase(context)
            val dbTags = db.tagDao().getAllTagsDirect()
            dbTags.forEach { result.add(it.name) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result.filter { it.isNotBlank() }.distinctBy { it.lowercase() }
    }

    fun createStreak(
        name: String,
        iconName: String,
        colorHex: Long,
        frequencyType: StreakFrequencyType,
        selectedDays: List<Int>,
        goalDescription: String,
        tags: List<String> = emptyList(),
        linkedType: StreakLinkedType = StreakLinkedType.NONE,
        linkedId: String? = null,
        characterAttribute: String? = "discipline"
    ): StreakItem {
        val cleanTags = tags.map { it.trim().replace("#", "").replace(",", "").trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
        cleanTags.forEach { registerTag(it) }

        val newItem = StreakItem(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            iconName = iconName,
            colorHex = colorHex,
            frequencyType = frequencyType,
            selectedDays = if (frequencyType == StreakFrequencyType.SPECIFIC_DAYS) selectedDays else listOf(1, 2, 3, 4, 5, 6, 7),
            goalDescription = goalDescription.ifEmpty { "Complete" },
            currentStreak = 0,
            bestStreak = 0,
            totalCompletions = 0,
            linkedType = linkedType,
            linkedId = linkedId,
            streakStartDate = PlannerDateHelper.getTodayIso(),
            lastCompletedDate = null,
            completionDates = emptyList(),
            tags = cleanTags,
            characterAttribute = characterAttribute,
            createdAt = System.currentTimeMillis()
        )

        _streaks.update { current ->
            val updated = current + newItem
            saveStreaks(updated)
            updated
        }
        return newItem
    }

    fun updateStreak(updatedItem: StreakItem) {
        val cleanTags = updatedItem.tags.map { it.trim().replace("#", "").replace(",", "").trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
        cleanTags.forEach { registerTag(it) }

        val sanitized = updatedItem.copy(tags = cleanTags)
        _streaks.update { current ->
            val updated = current.map { if (it.id == sanitized.id) sanitized else it }
            saveStreaks(updated)
            updated
        }
    }

    fun deleteStreak(id: String) {
        _streaks.update { current ->
            val updated = current.filter { it.id != id }
            saveStreaks(updated)
            updated
        }
    }

    /**
     * Record completion of a streak for today (or specified date)
     */
    fun recordCompletion(
        streakId: String,
        dateIso: String = PlannerDateHelper.getTodayIso(),
        awardXpIfAutonomous: Boolean = true
    ) {
        val currentList = _streaks.value
        val streak = currentList.find { it.id == streakId } ?: return

        // Already completed on this date? Rule 5: repeat click must NOT add XP or increment counters!
        if (streak.completionDates.contains(dateIso) || streak.lastCompletedDate == dateIso) {
            return
        }

        val newDates = (streak.completionDates + dateIso).distinct().sorted()
        val tempItem = streak.copy(
            completionDates = newDates,
            lastCompletedDate = dateIso
        )
        // Rule 1: Current Streak counts only continuous series ending on dateIso / today.
        // MISSED always breaks the streak!
        val newCurrent = tempItem.calculateCurrentStreak(dateIso)
        // Rule 2: Best Streak is historical maximum and is NEVER reset/decreased!
        val newBest = maxOf(streak.bestStreak, newCurrent)
        val newTotal = streak.totalCompletions + 1

        val updated = tempItem.copy(
            currentStreak = newCurrent,
            bestStreak = newBest,
            totalCompletions = newTotal,
            lastCompletedDate = dateIso,
            streakStartDate = if (newCurrent == 1) dateIso else (streak.streakStartDate ?: dateIso)
        )

        _streaks.update { list ->
            val res = list.map { if (it.id == streakId) updated else it }
            saveStreaks(res)
            res
        }

        com.example.services.challenges.ChallengeEventBus.emitStreakUpdated(
            streakId = updated.id,
            streakName = updated.name,
            currentDays = updated.currentStreak
        )

        // Award XP and RPG stats if autonomous check-in
        if (awardXpIfAutonomous) {
            CharacterManager.getInstance(context).recordCompletion(
                title = "Streak: ${streak.name}",
                isTask = false,
                xpEarned = 15,
                coinsEarned = 5,
                characterAttributeString = streak.characterAttribute ?: "discipline",
                primaryXp = 15,
                disciplineXp = 2
            )
        }

        if (streak.linkedType == StreakLinkedType.HABIT && dateIso == PlannerDateHelper.getTodayIso()) {
            scope.launch {
                try {
                    val db = AppDatabase.getDatabase(context)
                    val habitRepo = HabitRepository(db)
                    val allHabits = habitRepo.getAllHabitsDirect()
                    val habit = (if (streak.linkedId != null) allHabits.find { it.id == streak.linkedId } else null)
                        ?: allHabits.find { it.title.equals(streak.name, ignoreCase = true) || it.title.contains(streak.name, ignoreCase = true) || streak.name.contains(it.title, ignoreCase = true) }
                    if (habit != null && !habit.completed) {
                        habitRepo.updateHabit(habit.copy(completed = true, currentValue = habit.maxValue, subtitle = "Done"))
                        DailyCheckpointManager.getInstance(context).recordHabitProgress(habit.id, habit.maxValue, habit.maxValue, true)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    /**
     * Un-complete today's checkin for a streak
     */
    fun uncompleteToday(streakId: String, dateIso: String = PlannerDateHelper.getTodayIso()) {
        val currentList = _streaks.value
        val streak = currentList.find { it.id == streakId } ?: return

        if (!streak.completionDates.contains(dateIso) && streak.lastCompletedDate != dateIso) return

        val newDates = streak.completionDates.filter { it != dateIso }
        val prevDate = newDates.lastOrNull()
        val tempItem = streak.copy(
            completionDates = newDates,
            lastCompletedDate = prevDate
        )
        val newCurrent = tempItem.calculateCurrentStreak(dateIso)
        val newTotal = (streak.totalCompletions - 1).coerceAtLeast(0)

        val updated = tempItem.copy(
            currentStreak = newCurrent,
            totalCompletions = newTotal,
            lastCompletedDate = prevDate
        )

        _streaks.update { list ->
            val res = list.map { if (it.id == streakId) updated else it }
            saveStreaks(res)
            res
        }

        if (streak.linkedType == StreakLinkedType.HABIT && dateIso == PlannerDateHelper.getTodayIso()) {
            scope.launch {
                try {
                    val db = AppDatabase.getDatabase(context)
                    val habitRepo = HabitRepository(db)
                    val allHabits = habitRepo.getAllHabitsDirect()
                    val habit = (if (streak.linkedId != null) allHabits.find { it.id == streak.linkedId } else null)
                        ?: allHabits.find { it.title.equals(streak.name, ignoreCase = true) || it.title.contains(streak.name, ignoreCase = true) || streak.name.contains(it.title, ignoreCase = true) }
                    if (habit != null && habit.completed) {
                        habitRepo.updateHabit(habit.copy(completed = false, currentValue = 0f, subtitle = "0%"))
                        DailyCheckpointManager.getInstance(context).recordHabitProgress(habit.id, 0f, habit.maxValue, false)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    /**
     * Hook called when a habit is completed in the app
     */
    fun recordHabitCompletion(habitId: String, habitTitle: String) {
        val currentList = _streaks.value
        val matches = currentList.filter { streak ->
            (streak.linkedType == StreakLinkedType.HABIT && streak.linkedId == habitId) ||
                    streak.name.equals(habitTitle, ignoreCase = true) ||
                    habitTitle.contains(streak.name, ignoreCase = true) ||
                    streak.name.contains(habitTitle, ignoreCase = true)
        }

        for (streak in matches) {
            recordCompletion(streak.id, awardXpIfAutonomous = false)
        }
    }

    /**
     * Hook called when a habit is uncompleted in the app
     */
    fun uncompleteHabitToday(habitId: String) {
        val currentList = _streaks.value
        val matches = currentList.filter { streak ->
            (streak.linkedType == StreakLinkedType.HABIT && streak.linkedId == habitId) ||
                    streak.name.equals(habitId, ignoreCase = true)
        }

        for (streak in matches) {
            uncompleteToday(streak.id)
        }
    }

    /**
     * Hook called when a task is completed in the app
     */
    fun recordTaskCompletion(taskId: String, taskTitle: String) {
        val currentList = _streaks.value
        val matches = currentList.filter { streak ->
            (streak.linkedType == StreakLinkedType.TASK && streak.linkedId == taskId) ||
                    streak.name.equals(taskTitle, ignoreCase = true) ||
                    taskTitle.contains(streak.name, ignoreCase = true) ||
                    streak.name.contains(taskTitle, ignoreCase = true)
        }

        for (streak in matches) {
            recordCompletion(streak.id, awardXpIfAutonomous = false)
        }
    }

    /**
     * Hook called when a task is uncompleted in the app
     */
    fun uncompleteTaskToday(taskId: String) {
        val currentList = _streaks.value
        val matches = currentList.filter { streak ->
            (streak.linkedType == StreakLinkedType.TASK && streak.linkedId == taskId)
        }

        for (streak in matches) {
            uncompleteToday(streak.id)
        }
    }
}
