package com.example.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "nutrition_goals")
data class NutritionGoalsEntity(
    @PrimaryKey val id: String = "default_goals",
    val calorieGoal: Int = 2100,
    val proteinGoal: Int = 140,
    val carbsGoal: Int = 240,
    val fatGoal: Int = 70,
    val waterGoalLiters: Float = 2.0f,
    val waterCupMl: Int = 250,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "meal_entries")
data class MealEntryEntity(
    @PrimaryKey val id: String,
    val date: String, // "YYYY-MM-DD"
    val mealType: String, // "Breakfast", "Lunch", "Dinner", "Snacks"
    val name: String,
    val description: String = "",
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val time: String, // "HH:mm"
    val timestamp: Long = System.currentTimeMillis(),
    val iconKey: String = "food", // "breakfast", "chicken", "salad", "nuts", "apple", "shake"
    val photoUri: String? = null
)

@Entity(tableName = "water_entries")
data class WaterEntryEntity(
    @PrimaryKey val id: String,
    val date: String, // "YYYY-MM-DD"
    val amountMl: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_meals")
data class SavedMealEntity(
    @PrimaryKey val id: String,
    val name: String,
    val mealType: String = "Lunch",
    val description: String = "",
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val iconKey: String = "food",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String = "General",
    val caloriesPer100g: Int,
    val proteinPer100g: Float,
    val carbsPer100g: Float,
    val fatPer100g: Float,
    val defaultServingGrams: Int = 100,
    val isCustom: Boolean = false
)

@Dao
interface NutritionDao {
    // Goals
    @Query("SELECT * FROM nutrition_goals WHERE id = 'default_goals' LIMIT 1")
    fun getGoalsFlow(): Flow<NutritionGoalsEntity?>

    @Query("SELECT * FROM nutrition_goals WHERE id = 'default_goals' LIMIT 1")
    suspend fun getGoalsDirect(): NutritionGoalsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateGoals(goals: NutritionGoalsEntity)

    // Meal Entries
    @Query("SELECT * FROM meal_entries WHERE date = :date ORDER BY timestamp ASC")
    fun getMealsByDateFlow(date: String): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM meal_entries WHERE date = :date ORDER BY timestamp ASC")
    suspend fun getMealsByDateDirect(date: String): List<MealEntryEntity>

    @Query("SELECT * FROM meal_entries ORDER BY date DESC, timestamp DESC")
    fun getAllMealsFlow(): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM meal_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    suspend fun getMealsBetweenDates(startDate: String, endDate: String): List<MealEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntryEntity)

    @Update
    suspend fun updateMeal(meal: MealEntryEntity)

    @Query("DELETE FROM meal_entries WHERE id = :id")
    suspend fun deleteMealById(id: String)

    // Water Entries
    @Query("SELECT * FROM water_entries WHERE date = :date ORDER BY timestamp ASC")
    fun getWaterByDateFlow(date: String): Flow<List<WaterEntryEntity>>

    @Query("SELECT * FROM water_entries WHERE date = :date ORDER BY timestamp ASC")
    suspend fun getWaterByDateDirect(date: String): List<WaterEntryEntity>

    @Query("SELECT * FROM water_entries WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getWaterBetweenDates(startDate: String, endDate: String): List<WaterEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWater(water: WaterEntryEntity)

    @Query("DELETE FROM water_entries WHERE id = :id")
    suspend fun deleteWaterById(id: String)

    @Query("DELETE FROM water_entries WHERE date = :date")
    suspend fun clearWaterForDate(date: String)

    // Saved Meals
    @Query("SELECT * FROM saved_meals ORDER BY createdAt DESC")
    fun getSavedMealsFlow(): Flow<List<SavedMealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedMeal(meal: SavedMealEntity)

    @Query("DELETE FROM saved_meals WHERE id = :id")
    suspend fun deleteSavedMealById(id: String)

    // Food Catalog
    @Query("SELECT * FROM food_items ORDER BY name ASC")
    fun getAllFoodItemsFlow(): Flow<List<FoodItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItems(items: List<FoodItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItem(item: FoodItemEntity)

    @Query("DELETE FROM food_items WHERE id = :id")
    suspend fun deleteFoodItemById(id: String)
}
