package com.example

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.example.utils.PlannerDateHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HabitUiState(
    val habits: List<Habit> = emptyList(),
    val showHabitDialog: Boolean = false,
    val habitToEditId: String? = null,
    val showDeleteDialog: Boolean = false,
    val habitToDeleteId: String? = null
)

class HabitViewModel(application: Application) : BaseViewModel(application) {

    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState: StateFlow<HabitUiState> = _uiState.asStateFlow()

    private var hasSeededHabits = false

    fun resetAll() {
        hasSeededHabits = false
        val prefs = getApplication<Application>().getSharedPreferences("habit_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().putBoolean("test_habits_v2_seeded", false).apply()
        seedDefaultHabits()
        _uiState.update { HabitUiState() }
    }

    init {
        viewModelScope.launch {
            val prefs = getApplication<Application>().getSharedPreferences("habit_prefs", android.content.Context.MODE_PRIVATE)
            val seeded = prefs.getBoolean("test_habits_v2_seeded", false)
            if (!seeded) {
                seedDefaultHabits()
                prefs.edit().putBoolean("test_habits_v2_seeded", true).apply()
            }
            habitRepository.allHabitsFlow.collect { list ->
                if (list.size < 5 && !hasSeededHabits) {
                    seedDefaultHabits()
                } else {
                    _uiState.update { it.copy(habits = list) }
                }
            }
        }
    }

    private fun seedDefaultHabits() {
        if (hasSeededHabits) return
        hasSeededHabits = true
        viewModelScope.launch {
            val defaults = listOf(
                Habit(
                    id = "h1",
                    title = "Water intake",
                    iconName = "Water",
                    colorHex = 0xFF00F0FF,
                    currentValue = 1250f,
                    maxValue = 2500f,
                    unit = "ml",
                    subtitle = "50%",
                    completed = false,
                    incrementStep = 250f,
                    description = "Stay hydrated, 2.5L daily target",
                    repeat = "Every Day",
                    xpReward = 15,
                    coinReward = 3,
                    isPenaltyEnabled = true,
                    tags = listOf("Health", "Hydration"),
                    createdAt = System.currentTimeMillis() - 5000,
                    characterAttribute = "vitality"
                ),
                Habit(
                    id = "h2",
                    title = "Daily reading",
                    iconName = "Book",
                    colorHex = 0xFF8D6EFD,
                    currentValue = 15f,
                    maxValue = 30f,
                    unit = "mins",
                    subtitle = "50%",
                    completed = false,
                    incrementStep = 5f,
                    description = "Expand your horizons with self-growth reading",
                    repeat = "Every Day",
                    xpReward = 20,
                    coinReward = 4,
                    isPenaltyEnabled = false,
                    tags = listOf("Learning"),
                    createdAt = System.currentTimeMillis() - 4000,
                    characterAttribute = "intelligence"
                ),
                Habit(
                    id = "h3",
                    title = "Sleeping hours",
                    iconName = "Sleep",
                    colorHex = 0xFFFF70A6,
                    currentValue = 7.5f,
                    maxValue = 8.0f,
                    unit = "hours",
                    subtitle = "Good",
                    completed = false,
                    incrementStep = 0.5f,
                    description = "Aim for consistent 8h sleep schedule",
                    repeat = "Every Day",
                    xpReward = 20,
                    coinReward = 5,
                    isPenaltyEnabled = true,
                    tags = listOf("Health", "Consistency"),
                    createdAt = System.currentTimeMillis() - 3000,
                    characterAttribute = "vitality"
                ),
                Habit(
                    id = "h4",
                    title = "Morning workout",
                    iconName = "Exercise",
                    colorHex = 0xFFFF9F43,
                    currentValue = 30f,
                    maxValue = 45f,
                    unit = "mins",
                    subtitle = "67%",
                    completed = false,
                    incrementStep = 15f,
                    description = "High intensity functional training",
                    repeat = "Every Day",
                    xpReward = 25,
                    coinReward = 6,
                    isPenaltyEnabled = false,
                    tags = listOf("Fitness", "Strength"),
                    createdAt = System.currentTimeMillis() - 2000,
                    characterAttribute = "strength"
                ),
                Habit(
                    id = "h5",
                    title = "Mindful meditation",
                    iconName = "Meditate",
                    colorHex = 0xFF54A0FF,
                    currentValue = 10f,
                    maxValue = 15f,
                    unit = "mins",
                    subtitle = "67%",
                    completed = false,
                    incrementStep = 5f,
                    description = "Clear thoughts and focus the mind",
                    repeat = "Every Day",
                    xpReward = 15,
                    coinReward = 4,
                    isPenaltyEnabled = false,
                    tags = listOf("Mind", "Focus"),
                    createdAt = System.currentTimeMillis() - 1000,
                    characterAttribute = "discipline"
                )
            )
            val current = habitRepository.getAllHabitsDirect()
            for (h in defaults) {
                if (current.none { it.id == h.id }) {
                    habitRepository.insertHabit(h)
                }
            }
        }
    }

    fun incrementHabit(id: String) {
        viewModelScope.launch {
            gamificationService.incrementHabit(id)
        }
    }

    fun toggleHabitCompletion(id: String, completed: Boolean) {
        viewModelScope.launch {
            gamificationService.toggleHabitCompletion(id, completed)
        }
    }

    fun addHabit(
        title: String,
        iconName: String,
        colorHex: Long,
        maxValue: Float,
        unit: String,
        incrementStep: Float,
        description: String,
        repeat: String,
        xpReward: Int,
        coinReward: Int,
        isPenaltyEnabled: Boolean,
        tags: List<String>,
        characterAttribute: String? = null,
        reminderTime: String? = null
    ) {
        val newId = "h_" + System.currentTimeMillis() + "_" + (1..1000).random()
        val formattedReminder = reminderTime?.trim()?.ifEmpty { null }
        val newHabit = Habit(
            id = newId,
            title = title,
            iconName = iconName,
            colorHex = colorHex,
            currentValue = 0f,
            maxValue = maxValue,
            unit = unit,
            subtitle = "0%",
            completed = false,
            incrementStep = incrementStep,
            description = description,
            repeat = repeat,
            xpReward = xpReward,
            coinReward = coinReward,
            isPenaltyEnabled = isPenaltyEnabled,
            tags = tags,
            createdAt = System.currentTimeMillis(),
            characterAttribute = characterAttribute,
            reminderTime = formattedReminder
        )
        viewModelScope.launch {
            gamificationService.addHabit(newHabit)
            plannerRepository.syncAllHabitsWithPlanner(PlannerDateHelper.getTodayIso())
        }
    }

    fun updateHabit(
        id: String,
        title: String,
        iconName: String,
        colorHex: Long,
        currentValue: Float,
        maxValue: Float,
        unit: String,
        incrementStep: Float,
        description: String,
        repeat: String,
        xpReward: Int,
        coinReward: Int,
        isPenaltyEnabled: Boolean,
        tags: List<String>,
        completed: Boolean,
        characterAttribute: String? = null,
        reminderTime: String? = null
    ) {
        viewModelScope.launch {
            val habit = _uiState.value.habits.find { it.id == id } ?: return@launch
            val isNowCompleted = completed || (currentValue >= maxValue)
            val percent = if (maxValue > 0) ((currentValue / maxValue) * 100).toInt() else 0
            val nextSubtitle = when (iconName) {
                "Sleep" -> if (currentValue >= 7.0f) "Good" else "Tired"
                "Creatine" -> if (isNowCompleted) "Done" else "Missed"
                else -> if (isNowCompleted) "Done" else "$percent%"
            }

            val formattedReminder = reminderTime?.trim()?.ifEmpty { null }

            val updated = habit.copy(
                title = title,
                iconName = iconName,
                colorHex = colorHex,
                currentValue = currentValue,
                maxValue = maxValue,
                unit = unit,
                incrementStep = incrementStep,
                subtitle = nextSubtitle,
                completed = isNowCompleted,
                description = description,
                repeat = repeat,
                xpReward = xpReward,
                coinReward = coinReward,
                isPenaltyEnabled = isPenaltyEnabled,
                tags = tags,
                characterAttribute = characterAttribute,
                reminderTime = formattedReminder
            )
            gamificationService.updateHabitDetails(updated, habit)
            plannerRepository.syncAllHabitsWithPlanner(PlannerDateHelper.getTodayIso())
        }
    }

    fun deleteHabit(id: String) {
        viewModelScope.launch {
            habitRepository.deleteHabit(id)
            db.plannerDao().deletePlannerItemByHabitId(id)
        }
    }

    fun moveHabitUp(id: String) {
        val list = _uiState.value.habits
        val index = list.indexOfFirst { it.id == id }
        if (index <= 0) return
        val itemA = list[index]
        val itemB = list[index - 1]

        viewModelScope.launch {
            habitRepository.updateHabit(itemA.copy(createdAt = itemB.createdAt))
            habitRepository.updateHabit(itemB.copy(createdAt = itemA.createdAt))
        }
    }

    fun moveHabitDown(id: String) {
        val list = _uiState.value.habits
        val index = list.indexOfFirst { it.id == id }
        if (index < 0 || index >= list.size - 1) return
        val itemA = list[index]
        val itemB = list[index + 1]

        viewModelScope.launch {
            habitRepository.updateHabit(itemA.copy(createdAt = itemB.createdAt))
            habitRepository.updateHabit(itemB.copy(createdAt = itemA.createdAt))
        }
    }

    fun openHabitDialog(habitId: String? = null) {
        _uiState.update { it.copy(showHabitDialog = true, habitToEditId = habitId) }
    }

    fun closeHabitDialog() {
        _uiState.update { it.copy(showHabitDialog = false, habitToEditId = null) }
    }

    fun openDeleteDialog(id: String) {
        _uiState.update { it.copy(showDeleteDialog = true, habitToDeleteId = id) }
    }

    fun closeDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = false, habitToDeleteId = null) }
    }
}
