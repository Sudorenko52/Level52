package com.example.database

import kotlinx.coroutines.flow.Flow

class WealthRepository(private val db: AppDatabase) {
    private val wealthDao = db.wealthDao()

    val allAccounts: Flow<List<AccountEntity>> = wealthDao.getAllAccountsFlow()
    val allTransactions: Flow<List<WealthTransactionEntity>> = wealthDao.getAllTransactionsFlow()
    val allGoals: Flow<List<SavingsGoalEntity>> = wealthDao.getAllGoalsFlow()
    val allWeeklyBudgets: Flow<List<WeeklyBudgetEntity>> = wealthDao.getAllWeeklyBudgetsFlow()

    suspend fun getAccountsDirect(): List<AccountEntity> = wealthDao.getAllAccountsDirect()
    suspend fun getAccountById(id: String): AccountEntity? = wealthDao.getAccountById(id)
    suspend fun insertAccount(account: AccountEntity) = wealthDao.insertAccount(account)
    suspend fun updateAccount(account: AccountEntity) = wealthDao.updateAccount(account)
    suspend fun deleteAccount(id: String) = wealthDao.deleteAccountById(id)

    suspend fun getTransactionsDirect(): List<WealthTransactionEntity> = wealthDao.getAllTransactionsDirect()
    suspend fun getGoalsDirect(): List<SavingsGoalEntity> = wealthDao.getAllGoalsDirect()

    suspend fun insertTransaction(transaction: WealthTransactionEntity) {
        wealthDao.insertTransaction(transaction)
        com.example.services.challenges.ChallengeEventBus.emitWealthChanged(
            transactionId = transaction.id,
            amount = transaction.amount,
            type = transaction.type,
            note = transaction.note
        )
    }

    suspend fun updateTransaction(transaction: WealthTransactionEntity) {
        wealthDao.updateTransaction(transaction)
        com.example.services.challenges.ChallengeEventBus.emitWealthChanged(
            transactionId = transaction.id,
            amount = transaction.amount,
            type = transaction.type,
            note = transaction.note
        )
    }

    suspend fun deleteTransaction(id: String) {
        wealthDao.deleteTransactionById(id)
        com.example.services.challenges.ChallengeEventBus.emitWealthChanged(
            transactionId = id,
            amount = 0.0,
            type = "DELETED",
            note = "Transaction removed"
        )
    }

    suspend fun insertGoal(goal: SavingsGoalEntity) {
        wealthDao.insertGoal(goal)
        com.example.services.challenges.ChallengeEventBus.emitWealthChanged(
            transactionId = goal.id,
            amount = goal.currentAmount,
            type = "GOAL_DEPOSIT",
            note = goal.name
        )
    }

    suspend fun updateGoal(goal: SavingsGoalEntity) {
        wealthDao.updateGoal(goal)
        com.example.services.challenges.ChallengeEventBus.emitWealthChanged(
            transactionId = goal.id,
            amount = goal.currentAmount,
            type = "GOAL_DEPOSIT",
            note = goal.name
        )
    }

    suspend fun getGoalById(id: String): SavingsGoalEntity? = wealthDao.getGoalById(id)

    suspend fun deleteGoal(id: String) {
        wealthDao.deleteGoalById(id)
        com.example.services.challenges.ChallengeEventBus.emitWealthChanged(
            transactionId = id,
            amount = 0.0,
            type = "DELETED",
            note = "Goal removed"
        )
    }

    suspend fun getWeeklyBudgetsDirect(): List<WeeklyBudgetEntity> = wealthDao.getAllWeeklyBudgetsDirect()
    suspend fun getWeeklyBudgetByWeekKey(weekKey: String): WeeklyBudgetEntity? = wealthDao.getWeeklyBudgetByWeekKey(weekKey)
    suspend fun getWeeklyBudgetForTimestamp(timestamp: Long): WeeklyBudgetEntity? = wealthDao.getWeeklyBudgetForTimestamp(timestamp)
    suspend fun insertWeeklyBudget(budget: WeeklyBudgetEntity) = wealthDao.insertWeeklyBudget(budget)
    suspend fun updateWeeklyBudget(budget: WeeklyBudgetEntity) = wealthDao.updateWeeklyBudget(budget)
    suspend fun deleteWeeklyBudget(id: String) = wealthDao.deleteWeeklyBudgetById(id)
}
