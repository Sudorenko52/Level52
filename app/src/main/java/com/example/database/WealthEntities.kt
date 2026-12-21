package com.example.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "wealth_accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // "BANK", "CRYPTO", "INVESTMENT", "CASH", "CREDIT_CARD", "OTHER"
    val currency: String, // "₴", "$", "€"
    val balance: Double,
    val initialBalance: Double,
    val iconName: String? = null
)

@Entity(tableName = "wealth_transactions")
data class WealthTransactionEntity(
    @PrimaryKey val id: String,
    val amount: Double,
    val type: String, // "INCOME", "EXPENSE", "TRANSFER", "GOAL_DEPOSIT"
    val category: String,
    val date: Long,
    val note: String,
    val goalId: String? = null,
    val accountId: String? = null,
    val toAccountId: String? = null,
    val targetAmount: Double? = null
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey val id: String,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val iconName: String,
    val imageUrl: String? = null
)

@Entity(tableName = "wealth_weekly_budgets")
data class WeeklyBudgetEntity(
    @PrimaryKey val id: String,
    val weekKey: String,
    val startDate: Long,
    val endDate: Long,
    val weekLabel: String,
    val budgetAmount: Double,
    val currency: String = "Kč",
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface WealthDao {
    @Query("SELECT * FROM wealth_accounts ORDER BY name ASC")
    fun getAllAccountsFlow(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM wealth_accounts ORDER BY name ASC")
    suspend fun getAllAccountsDirect(): List<AccountEntity>

    @Query("SELECT * FROM wealth_accounts WHERE id = :id")
    suspend fun getAccountById(id: String): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: AccountEntity)

    @Update
    suspend fun updateAccount(account: AccountEntity)

    @Query("DELETE FROM wealth_accounts WHERE id = :id")
    suspend fun deleteAccountById(id: String)

    @Query("SELECT * FROM wealth_transactions ORDER BY date DESC")
    fun getAllTransactionsFlow(): Flow<List<WealthTransactionEntity>>

    @Query("SELECT * FROM wealth_transactions ORDER BY date DESC")
    suspend fun getAllTransactionsDirect(): List<WealthTransactionEntity>

    @Query("SELECT * FROM wealth_transactions WHERE id = :id")
    suspend fun getTransactionById(id: String): WealthTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: WealthTransactionEntity)

    @Update
    suspend fun updateTransaction(transaction: WealthTransactionEntity)

    @Query("DELETE FROM wealth_transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: String)

    @Query("SELECT * FROM savings_goals")
    fun getAllGoalsFlow(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals")
    suspend fun getAllGoalsDirect(): List<SavingsGoalEntity>

    @Query("SELECT * FROM savings_goals WHERE id = :id")
    suspend fun getGoalById(id: String): SavingsGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: SavingsGoalEntity)

    @Update
    suspend fun updateGoal(goal: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteGoalById(id: String)

    @Query("SELECT * FROM wealth_weekly_budgets ORDER BY startDate DESC")
    fun getAllWeeklyBudgetsFlow(): Flow<List<WeeklyBudgetEntity>>

    @Query("SELECT * FROM wealth_weekly_budgets ORDER BY startDate DESC")
    suspend fun getAllWeeklyBudgetsDirect(): List<WeeklyBudgetEntity>

    @Query("SELECT * FROM wealth_weekly_budgets WHERE weekKey = :weekKey LIMIT 1")
    suspend fun getWeeklyBudgetByWeekKey(weekKey: String): WeeklyBudgetEntity?

    @Query("SELECT * FROM wealth_weekly_budgets WHERE startDate <= :timestamp AND endDate >= :timestamp LIMIT 1")
    suspend fun getWeeklyBudgetForTimestamp(timestamp: Long): WeeklyBudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyBudget(budget: WeeklyBudgetEntity)

    @Update
    suspend fun updateWeeklyBudget(budget: WeeklyBudgetEntity)

    @Query("DELETE FROM wealth_weekly_budgets WHERE id = :id")
    suspend fun deleteWeeklyBudgetById(id: String)
}
