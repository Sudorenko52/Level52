package com.example.viewmodels

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.example.BaseViewModel
import com.example.database.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

enum class NutritionTab(val label: String) {
    TODAY("Today"),
    HISTORY("History"),
    MEALS("Meals"),
    GOALS("Goals")
}

enum class HistoryPeriod(val label: String) {
    DAY("Day"),
    WEEK("Week"),
    MONTH("Month")
}

data class NutritionUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val currentTab: NutritionTab = NutritionTab.TODAY,
    val goals: NutritionGoalsEntity = NutritionGoalsEntity(),
    val meals: List<MealEntryEntity> = emptyList(),
    val waterLiters: Float = 0f,
    val waterGoalLiters: Float = 2.0f,
    val savedMeals: List<SavedMealEntity> = emptyList(),
    val foodCatalog: List<FoodItemEntity> = emptyList(),
    val historyPeriod: HistoryPeriod = HistoryPeriod.WEEK,
    val historyStats: PeriodAverageStats = PeriodAverageStats(),
    val isSettingsOpen: Boolean = false,
    val showGoalAchievedAnimation: Boolean = false,
    val recentlyAddedMealAnimation: Boolean = false
) {
    val totalCalories: Int = meals.sumOf { it.calories }
    val totalProtein: Int = meals.sumOf { it.protein }
    val totalCarbs: Int = meals.sumOf { it.carbs }
    val totalFat: Int = meals.sumOf { it.fat }

    val calorieGoal: Int = goals.calorieGoal
    val proteinGoal: Int = goals.proteinGoal
    val carbsGoal: Int = goals.carbsGoal
    val fatGoal: Int = goals.fatGoal

    val caloriesLeft: Int = (calorieGoal - totalCalories).coerceAtLeast(0)
    val proteinLeft: Int = (proteinGoal - totalProtein).coerceAtLeast(0)
    val carbsLeft: Int = (carbsGoal - totalCarbs).coerceAtLeast(0)
    val fatLeft: Int = (fatGoal - totalFat).coerceAtLeast(0)
    val waterLeftLiters: Float = (waterGoalLiters - waterLiters).coerceAtLeast(0f)

    val calorieProgress: Float = if (calorieGoal > 0) (totalCalories.toFloat() / calorieGoal).coerceIn(0f, 1f) else 0f
    val proteinProgress: Float = if (proteinGoal > 0) (totalProtein.toFloat() / proteinGoal).coerceIn(0f, 1f) else 0f
    val carbsProgress: Float = if (carbsGoal > 0) (totalCarbs.toFloat() / carbsGoal).coerceIn(0f, 1f) else 0f
    val fatProgress: Float = if (fatGoal > 0) (totalFat.toFloat() / fatGoal).coerceIn(0f, 1f) else 0f
    val waterProgress: Float = if (waterGoalLiters > 0f) (waterLiters / waterGoalLiters).coerceIn(0f, 1f) else 0f

    val isCalorieGoalReached: Boolean = totalCalories >= calorieGoal && calorieGoal > 0
    val isWaterGoalReached: Boolean = waterLiters >= waterGoalLiters && waterGoalLiters > 0f

    val formattedDateHeader: String = run {
        val dtf = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH)
        selectedDate.format(dtf)
    }

    val isToday: Boolean = selectedDate == LocalDate.now()
}

@OptIn(ExperimentalCoroutinesApi::class)
class NutritionViewModel(application: Application) : BaseViewModel(application) {

    private val repository = NutritionRepository(db.nutritionDao())

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _currentTab = MutableStateFlow(NutritionTab.TODAY)
    private val _historyPeriod = MutableStateFlow(HistoryPeriod.WEEK)
    private val _isSettingsOpen = MutableStateFlow(false)
    private val _showGoalAnimation = MutableStateFlow(false)
    private val _recentlyAddedAnimation = MutableStateFlow(false)

    private val _historyStats = MutableStateFlow(PeriodAverageStats())

    val goalsFlow = repository.goalsFlow.map { it ?: NutritionGoalsEntity() }
    val savedMealsFlow = repository.savedMealsFlow
    val foodCatalogFlow = repository.foodCatalogFlow

    private val _dateString = _selectedDate.map { it.format(DateTimeFormatter.ISO_LOCAL_DATE) }

    val mealsFlow = _dateString.flatMapLatest { date ->
        repository.getMealsForDate(date)
    }

    val waterFlow = _dateString.flatMapLatest { date ->
        repository.getWaterForDate(date).map { list ->
            val totalMl = list.sumOf { it.amountMl }
            totalMl / 1000f
        }
    }

    private data class NutritionViewState(
        val selectedDate: LocalDate,
        val currentTab: NutritionTab,
        val historyPeriod: HistoryPeriod,
        val isSettingsOpen: Boolean,
        val historyStats: PeriodAverageStats
    )

    private data class NutritionDataState(
        val goals: NutritionGoalsEntity,
        val meals: List<MealEntryEntity>,
        val waterLiters: Float,
        val savedMeals: List<SavedMealEntity>,
        val foodCatalog: List<FoodItemEntity>
    )

    private val viewStateFlow = combine(
        _selectedDate,
        _currentTab,
        _historyPeriod,
        _isSettingsOpen,
        _historyStats
    ) { date, tab, period, settingsOpen, histStats ->
        NutritionViewState(date, tab, period, settingsOpen, histStats)
    }

    private val dataStateFlow = combine(
        goalsFlow,
        mealsFlow,
        waterFlow,
        savedMealsFlow,
        foodCatalogFlow
    ) { goals, meals, water, saved, catalog ->
        NutritionDataState(goals, meals, water, saved, catalog)
    }

    val uiState: StateFlow<NutritionUiState> = combine(
        viewStateFlow,
        dataStateFlow
    ) { vs, ds ->
        NutritionUiState(
            selectedDate = vs.selectedDate,
            currentTab = vs.currentTab,
            goals = ds.goals,
            meals = ds.meals,
            waterLiters = ds.waterLiters,
            waterGoalLiters = ds.goals.waterGoalLiters,
            savedMeals = ds.savedMeals,
            foodCatalog = ds.foodCatalog,
            historyPeriod = vs.historyPeriod,
            historyStats = vs.historyStats,
            isSettingsOpen = vs.isSettingsOpen
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        NutritionUiState()
    )

    init {
        viewModelScope.launch {
            val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            repository.initializeDefaultsIfNeeded(todayStr)
            loadHistoryStats(HistoryPeriod.WEEK)
        }
    }

    fun selectTab(tab: NutritionTab) {
        _currentTab.value = tab
        if (tab == NutritionTab.HISTORY) {
            loadHistoryStats(_historyPeriod.value)
        }
    }

    fun setHistoryPeriod(period: HistoryPeriod) {
        _historyPeriod.value = period
        loadHistoryStats(period)
    }

    fun toggleSettings(open: Boolean) {
        _isSettingsOpen.value = open
    }

    fun previousDay() {
        _selectedDate.value = _selectedDate.value.minusDays(1)
    }

    fun nextDay() {
        _selectedDate.value = _selectedDate.value.plusDays(1)
    }

    fun goToToday() {
        _selectedDate.value = LocalDate.now()
    }

    fun setDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun addFood(
        mealType: String,
        name: String,
        description: String,
        calories: Int,
        protein: Int,
        carbs: Int,
        fat: Int,
        time: String = java.time.LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),
        iconKey: String = "food",
        photoUri: String? = null
    ) {
        viewModelScope.launch {
            val dateStr = _selectedDate.value.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val meal = MealEntryEntity(
                id = UUID.randomUUID().toString(),
                date = dateStr,
                mealType = mealType,
                name = name,
                description = description,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat,
                time = time,
                timestamp = System.currentTimeMillis(),
                iconKey = iconKey,
                photoUri = photoUri
            )
            repository.insertMeal(meal)
            _recentlyAddedAnimation.value = true
        }
    }

    fun updateMealPhoto(meal: MealEntryEntity, photoUri: String?) {
        viewModelScope.launch {
            repository.updateMeal(meal.copy(photoUri = photoUri))
        }
    }

    fun editMeal(meal: MealEntryEntity) {
        viewModelScope.launch {
            repository.updateMeal(meal)
        }
    }

    fun deleteMeal(mealId: String) {
        viewModelScope.launch {
            repository.deleteMeal(mealId)
        }
    }

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            val dateStr = _selectedDate.value.format(DateTimeFormatter.ISO_LOCAL_DATE)
            repository.addWater(dateStr, amountMl)
        }
    }

    fun clearWater() {
        viewModelScope.launch {
            val dateStr = _selectedDate.value.format(DateTimeFormatter.ISO_LOCAL_DATE)
            repository.clearWaterForDate(dateStr)
        }
    }

    fun updateGoals(
        calorieGoal: Int,
        proteinGoal: Int,
        carbsGoal: Int,
        fatGoal: Int,
        waterGoalLiters: Float
    ) {
        viewModelScope.launch {
            val updated = NutritionGoalsEntity(
                id = "default_goals",
                calorieGoal = calorieGoal,
                proteinGoal = proteinGoal,
                carbsGoal = carbsGoal,
                fatGoal = fatGoal,
                waterGoalLiters = waterGoalLiters,
                updatedAt = System.currentTimeMillis()
            )
            repository.saveGoals(updated)
        }
    }

    fun createSavedMeal(
        name: String,
        mealType: String,
        description: String,
        calories: Int,
        protein: Int,
        carbs: Int,
        fat: Int,
        iconKey: String = "food"
    ) {
        viewModelScope.launch {
            val saved = SavedMealEntity(
                id = UUID.randomUUID().toString(),
                name = name,
                mealType = mealType,
                description = description,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat,
                iconKey = iconKey
            )
            repository.saveCustomMeal(saved)
        }
    }

    fun deleteSavedMeal(id: String) {
        viewModelScope.launch {
            repository.deleteSavedMeal(id)
        }
    }

    fun addSavedMealToToday(savedMeal: SavedMealEntity) {
        viewModelScope.launch {
            val dateStr = _selectedDate.value.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val timeStr = java.time.LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
            repository.addSavedMealToDate(savedMeal, dateStr, timeStr)
        }
    }

    private fun loadHistoryStats(period: HistoryPeriod) {
        viewModelScope.launch {
            val today = LocalDate.now()
            val dtf = DateTimeFormatter.ISO_LOCAL_DATE
            val (start, end) = when (period) {
                HistoryPeriod.DAY -> today to today
                HistoryPeriod.WEEK -> today.minusDays(6) to today
                HistoryPeriod.MONTH -> today.minusDays(29) to today
            }
            val stats = repository.calculatePeriodStats(start.format(dtf), end.format(dtf))
            _historyStats.value = stats
        }
    }
}
