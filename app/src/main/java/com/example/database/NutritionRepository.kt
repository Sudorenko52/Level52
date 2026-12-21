package com.example.database

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

data class DailyNutritionSummary(
    val date: String,
    val totalCalories: Int,
    val totalProtein: Int,
    val totalCarbs: Int,
    val totalFat: Int,
    val totalWaterLiters: Float,
    val calorieGoal: Int,
    val proteinGoal: Int,
    val carbsGoal: Int,
    val fatGoal: Int,
    val waterGoalLiters: Float
) {
    val caloriesLeft: Int get() = (calorieGoal - totalCalories).coerceAtLeast(0)
    val proteinLeft: Int get() = (proteinGoal - totalProtein).coerceAtLeast(0)
    val carbsLeft: Int get() = (carbsGoal - totalCarbs).coerceAtLeast(0)
    val fatLeft: Int get() = (fatGoal - totalFat).coerceAtLeast(0)
    val waterLeftLiters: Float get() = (waterGoalLiters - totalWaterLiters).coerceAtLeast(0f)

    val calorieProgress: Float get() = if (calorieGoal > 0) (totalCalories.toFloat() / calorieGoal).coerceIn(0f, 1f) else 0f
    val proteinProgress: Float get() = if (proteinGoal > 0) (totalProtein.toFloat() / proteinGoal).coerceIn(0f, 1f) else 0f
    val carbsProgress: Float get() = if (carbsGoal > 0) (totalCarbs.toFloat() / carbsGoal).coerceIn(0f, 1f) else 0f
    val fatProgress: Float get() = if (fatGoal > 0) (totalFat.toFloat() / fatGoal).coerceIn(0f, 1f) else 0f
    val waterProgress: Float get() = if (waterGoalLiters > 0f) (totalWaterLiters / waterGoalLiters).coerceIn(0f, 1f) else 0f
}

data class PeriodAverageStats(
    val avgCalories: Int = 0,
    val avgProtein: Int = 0,
    val avgCarbs: Int = 0,
    val avgFat: Int = 0,
    val avgWaterLiters: Float = 0f,
    val goalCompletionPercent: Int = 0,
    val daysCount: Int = 0
)

class NutritionRepository(private val dao: NutritionDao) {

    val goalsFlow: Flow<NutritionGoalsEntity?> = dao.getGoalsFlow()
    val savedMealsFlow: Flow<List<SavedMealEntity>> = dao.getSavedMealsFlow()
    val foodCatalogFlow: Flow<List<FoodItemEntity>> = dao.getAllFoodItemsFlow()

    fun getMealsForDate(date: String): Flow<List<MealEntryEntity>> = dao.getMealsByDateFlow(date)

    fun getWaterForDate(date: String): Flow<List<WaterEntryEntity>> = dao.getWaterByDateFlow(date)

    suspend fun initializeDefaultsIfNeeded(todayDate: String) = withContext(Dispatchers.IO) {
        // Initialize goals
        var goals = dao.getGoalsDirect()
        if (goals == null) {
            goals = NutritionGoalsEntity(
                id = "default_goals",
                calorieGoal = 2100,
                proteinGoal = 140,
                carbsGoal = 240,
                fatGoal = 70,
                waterGoalLiters = 2.0f,
                waterCupMl = 250
            )
            dao.insertOrUpdateGoals(goals)
        }

        // Initialize food catalog if empty
        val existingFoods = dao.getAllFoodItemsFlow().firstOrNull() ?: emptyList()
        if (existingFoods.isEmpty()) {
            dao.insertFoodItems(defaultFoodCatalog)
        }

        // Initialize saved meals if empty
        val existingSavedMeals = dao.getSavedMealsFlow().firstOrNull() ?: emptyList()
        if (existingSavedMeals.isEmpty()) {
            dao.insertSavedMeal(
                SavedMealEntity(
                    id = UUID.randomUUID().toString(),
                    name = "My Chicken & Bulgur",
                    mealType = "Lunch",
                    description = "Bulgur, chicken breast, steamed vegetables",
                    calories = 620,
                    protein = 48,
                    carbs = 65,
                    fat = 18,
                    iconKey = "chicken"
                )
            )
            dao.insertSavedMeal(
                SavedMealEntity(
                    id = UUID.randomUUID().toString(),
                    name = "Power Breakfast Bowl",
                    mealType = "Breakfast",
                    description = "Rolled oats, banana, scoop of whey protein",
                    calories = 420,
                    protein = 32,
                    carbs = 58,
                    fat = 8,
                    iconKey = "breakfast"
                )
            )
        }

        // Initialize sample meals for today if user has no meals recorded yet
        val existingMealsToday = dao.getMealsByDateDirect(todayDate)
        if (existingMealsToday.isEmpty()) {
            dao.insertMeal(
                MealEntryEntity(
                    id = UUID.randomUUID().toString(),
                    date = todayDate,
                    mealType = "Breakfast",
                    name = "Breakfast",
                    description = "Oats with banana",
                    calories = 420,
                    protein = 16,
                    carbs = 62,
                    fat = 12,
                    time = "08:30",
                    iconKey = "breakfast"
                )
            )
            dao.insertMeal(
                MealEntryEntity(
                    id = UUID.randomUUID().toString(),
                    date = todayDate,
                    mealType = "Lunch",
                    name = "Lunch",
                    description = "Chicken, rice, vegetables",
                    calories = 520,
                    protein = 45,
                    carbs = 58,
                    fat = 14,
                    time = "13:20",
                    iconKey = "chicken"
                )
            )
            dao.insertMeal(
                MealEntryEntity(
                    id = UUID.randomUUID().toString(),
                    date = todayDate,
                    mealType = "Dinner",
                    name = "Dinner",
                    description = "Bulgur, cheese, cucumbers",
                    calories = 380,
                    protein = 24,
                    carbs = 50,
                    fat = 10,
                    time = "19:10",
                    iconKey = "salad",
                    photoUri = null
                )
            )
            dao.insertMeal(
                MealEntryEntity(
                    id = UUID.randomUUID().toString(),
                    date = todayDate,
                    mealType = "Snacks",
                    name = "Snacks",
                    description = "Nuts, protein bar",
                    calories = 100,
                    protein = 7,
                    carbs = 12,
                    fat = 4,
                    time = "21:30",
                    iconKey = "nuts",
                    photoUri = null
                )
            )
        }

        // Initialize initial water for today (1400 ml = 1.4 L) if empty
        val existingWaterToday = dao.getWaterByDateDirect(todayDate)
        if (existingWaterToday.isEmpty()) {
            dao.insertWater(
                WaterEntryEntity(
                    id = UUID.randomUUID().toString(),
                    date = todayDate,
                    amountMl = 1400
                )
            )
        }
    }

    suspend fun insertMeal(meal: MealEntryEntity) = withContext(Dispatchers.IO) {
        dao.insertMeal(meal)
        com.example.services.challenges.ChallengeEventBus.emitMealLogged(meal.id, meal.description.ifBlank { meal.name })
    }

    suspend fun updateMeal(meal: MealEntryEntity) = withContext(Dispatchers.IO) {
        dao.updateMeal(meal)
    }

    suspend fun deleteMeal(id: String) = withContext(Dispatchers.IO) {
        dao.deleteMealById(id)
        com.example.services.challenges.ChallengeEventBus.emitMealLogged("del_$id", "Meal removed")
    }

    suspend fun addWater(date: String, amountMl: Int) = withContext(Dispatchers.IO) {
        val waterId = UUID.randomUUID().toString()
        dao.insertWater(
            WaterEntryEntity(
                id = waterId,
                date = date,
                amountMl = amountMl
            )
        )
        com.example.services.challenges.ChallengeEventBus.emitWaterLogged(waterId, amountMl)
    }

    suspend fun clearWaterForDate(date: String) = withContext(Dispatchers.IO) {
        dao.clearWaterForDate(date)
    }

    suspend fun saveGoals(goals: NutritionGoalsEntity) = withContext(Dispatchers.IO) {
        dao.insertOrUpdateGoals(goals)
    }

    suspend fun saveCustomMeal(meal: SavedMealEntity) = withContext(Dispatchers.IO) {
        dao.insertSavedMeal(meal)
    }

    suspend fun deleteSavedMeal(id: String) = withContext(Dispatchers.IO) {
        dao.deleteSavedMealById(id)
    }

    suspend fun addSavedMealToDate(savedMeal: SavedMealEntity, date: String, time: String) = withContext(Dispatchers.IO) {
        val mealId = UUID.randomUUID().toString()
        dao.insertMeal(
            MealEntryEntity(
                id = mealId,
                date = date,
                mealType = savedMeal.mealType,
                name = savedMeal.mealType,
                description = savedMeal.name,
                calories = savedMeal.calories,
                protein = savedMeal.protein,
                carbs = savedMeal.carbs,
                fat = savedMeal.fat,
                time = time,
                iconKey = savedMeal.iconKey
            )
        )
        com.example.services.challenges.ChallengeEventBus.emitMealLogged(mealId, savedMeal.name)
    }

    suspend fun calculatePeriodStats(startDate: String, endDate: String): PeriodAverageStats = withContext(Dispatchers.IO) {
        val meals = dao.getMealsBetweenDates(startDate, endDate)
        val waters = dao.getWaterBetweenDates(startDate, endDate)
        val goals = dao.getGoalsDirect() ?: NutritionGoalsEntity()

        val mealsByDate = meals.groupBy { it.date }
        val watersByDate = waters.groupBy { it.date }

        val start = LocalDate.parse(startDate)
        val end = LocalDate.parse(endDate)
        val dates = mutableListOf<String>()
        var curr = start
        val dtf = DateTimeFormatter.ISO_LOCAL_DATE
        while (!curr.isAfter(end)) {
            dates.add(curr.format(dtf))
            curr = curr.plusDays(1)
        }

        if (dates.isEmpty()) return@withContext PeriodAverageStats()

        var totalCal = 0
        var totalProt = 0
        var totalCarbs = 0
        var totalFat = 0
        var totalWaterMl = 0
        var goalsMetDays = 0

        for (d in dates) {
            val dayMeals = mealsByDate[d] ?: emptyList()
            val dayWater = watersByDate[d]?.sumOf { it.amountMl } ?: 0

            val c = dayMeals.sumOf { it.calories }
            val p = dayMeals.sumOf { it.protein }
            val cb = dayMeals.sumOf { it.carbs }
            val f = dayMeals.sumOf { it.fat }

            totalCal += c
            totalProt += p
            totalCarbs += cb
            totalFat += f
            totalWaterMl += dayWater

            if (c in (goals.calorieGoal - 200)..(goals.calorieGoal + 200) || c >= goals.calorieGoal) {
                goalsMetDays++
            }
        }

        val count = dates.size
        PeriodAverageStats(
            avgCalories = totalCal / count,
            avgProtein = totalProt / count,
            avgCarbs = totalCarbs / count,
            avgFat = totalFat / count,
            avgWaterLiters = (totalWaterMl.toFloat() / (count * 1000f)),
            goalCompletionPercent = ((goalsMetDays.toFloat() / count) * 100).toInt().coerceIn(0, 100),
            daysCount = count
        )
    }

    companion object {
        val defaultFoodCatalog = listOf(
            FoodItemEntity("f_oats", "Rolled Oats", "Grains", 389, 16.9f, 66.3f, 6.9f, 60),
            FoodItemEntity("f_chicken", "Chicken Breast (Cooked)", "Meat", 165, 31.0f, 0.0f, 3.6f, 150),
            FoodItemEntity("f_rice", "White Rice (Cooked)", "Grains", 130, 2.7f, 28.2f, 0.3f, 150),
            FoodItemEntity("f_bulgur", "Bulgur (Cooked)", "Grains", 83, 3.1f, 18.6f, 0.2f, 150),
            FoodItemEntity("f_banana", "Banana", "Fruit", 89, 1.1f, 22.8f, 0.3f, 120),
            FoodItemEntity("f_egg", "Whole Egg", "Dairy & Eggs", 143, 12.6f, 0.7f, 9.5f, 60),
            FoodItemEntity("f_salmon", "Atlantic Salmon", "Fish", 208, 20.4f, 0.0f, 13.4f, 150),
            FoodItemEntity("f_yogurt", "Greek Yogurt 0%", "Dairy & Eggs", 59, 10.0f, 3.6f, 0.4f, 200),
            FoodItemEntity("f_whey", "Whey Protein Powder", "Supplements", 400, 80.0f, 6.0f, 5.0f, 30),
            FoodItemEntity("f_almonds", "Almonds", "Nuts", 579, 21.2f, 21.6f, 49.9f, 30),
            FoodItemEntity("f_apple", "Apple", "Fruit", 52, 0.3f, 13.8f, 0.2f, 150),
            FoodItemEntity("f_avocado", "Avocado", "Fruit", 160, 2.0f, 8.5f, 14.7f, 80),
            FoodItemEntity("f_cottage", "Cottage Cheese 2%", "Dairy & Eggs", 86, 12.0f, 3.4f, 2.3f, 150),
            FoodItemEntity("f_broccoli", "Broccoli (Cooked)", "Vegetables", 35, 2.4f, 7.2f, 0.4f, 100),
            FoodItemEntity("f_tuna", "Tuna in Springwater", "Fish", 116, 26.0f, 0.0f, 1.0f, 120),
            FoodItemEntity("f_bread", "Whole Grain Bread", "Bakery", 247, 13.0f, 41.0f, 3.4f, 50),
            FoodItemEntity("f_peanut_butter", "Peanut Butter", "Nuts", 588, 25.0f, 20.0f, 50.0f, 30),
            FoodItemEntity("f_sweet_potato", "Sweet Potato (Baked)", "Vegetables", 90, 2.0f, 20.7f, 0.1f, 150),
            FoodItemEntity("f_protein_bar", "Protein Bar", "Snacks", 350, 30.0f, 35.0f, 10.0f, 60),
            FoodItemEntity("f_olive_oil", "Extra Virgin Olive Oil", "Oils", 884, 0.0f, 0.0f, 100.0f, 14)
        )
    }
}
