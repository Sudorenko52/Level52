package com.example

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.example.database.AccountEntity
import com.example.database.WealthTransactionEntity
import com.example.database.SavingsGoalEntity
import com.example.database.WeeklyBudgetEntity
import com.example.features.wealth.WeekUtils
import com.example.features.wealth.WeeklyBudgetSummary
import com.example.features.wealth.WeeklyBudgetHistoryItem
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

import com.example.services.CurrencyService

data class WealthUiState(
    val accounts: List<AccountEntity> = emptyList(),
    val transactions: List<WealthTransactionEntity> = emptyList(),
    val goals: List<SavingsGoalEntity> = emptyList(),
    val weeklyBudgets: List<WeeklyBudgetEntity> = emptyList(),
    val currentWeeklyBudget: WeeklyBudgetSummary = WeeklyBudgetSummary(),
    val budgetHistory: List<WeeklyBudgetHistoryItem> = emptyList(),
    val wealthCurrency: String = "Kč",
    val selectedPeriod: String = "Month", // "Week", "Month", "Year", "All Time"
    val wealthLevel: Int = 1,
    val wealthXp: Int = 0,
    val wealthXpNextLevel: Int = 500,
    val financialRank: String = "E" // "E", "D", "C", "B", "A", "S"
) {
    fun convertToUah(amount: Double, currency: String?): Double {
        return CurrencyService.convertToUah(amount, currency)
    }

    val totalAssets: Double
        get() {
            val accountsAssets = accounts
                .filter { it.type != "CREDIT_CARD" && it.type != "LOAN" && it.type != "DEBT" && it.balance > 0 }
                .sumOf { convertToUah(it.balance, it.currency) }
            val goalsAssets = goals.sumOf { it.currentAmount }
            return accountsAssets + goalsAssets
        }

    val totalLiabilities: Double
        get() {
            val liabilityAccounts = accounts
                .filter { it.type == "CREDIT_CARD" || it.type == "LOAN" || it.type == "DEBT" }
                .sumOf { convertToUah(-it.balance, it.currency) }
            val negativeRegularAccounts = accounts
                .filter { it.type != "CREDIT_CARD" && it.type != "LOAN" && it.type != "DEBT" && it.balance < 0 }
                .sumOf { convertToUah(-it.balance, it.currency) }
            return liabilityAccounts + negativeRegularAccounts
        }

    val netWorth: Double
        get() = totalAssets - totalLiabilities

    // Income and expenses calculations based on transactions
    val totalIncome: Double
        get() = transactions.filter { it.type == "INCOME" }.sumOf { tx ->
            val acc = accounts.find { it.id == tx.accountId }
            convertToUah(tx.amount, acc?.currency)
        }

    val totalExpenses: Double
        get() = transactions.filter { it.type == "EXPENSE" }.sumOf { tx ->
            val acc = accounts.find { it.id == tx.accountId }
            convertToUah(tx.amount, acc?.currency)
        }

    val monthIncome: Double
        get() {
            val now = System.currentTimeMillis()
            val thirtyDaysAgo = now - (30L * 24 * 60 * 60 * 1000)
            return transactions.filter { it.type == "INCOME" && it.date >= thirtyDaysAgo }.sumOf { tx ->
                val acc = accounts.find { it.id == tx.accountId }
                convertToUah(tx.amount, acc?.currency)
            }
        }

    val monthExpenses: Double
        get() {
            val now = System.currentTimeMillis()
            val thirtyDaysAgo = now - (30L * 24 * 60 * 60 * 1000)
            return transactions.filter { it.type == "EXPENSE" && it.date >= thirtyDaysAgo }.sumOf { tx ->
                val acc = accounts.find { it.id == tx.accountId }
                convertToUah(tx.amount, acc?.currency)
            }
        }

    val monthSaved: Double
        get() = monthIncome - monthExpenses

    val changeThisMonth: Double
        get() = monthIncome - monthExpenses
}

class WealthViewModel(application: Application) : BaseViewModel(application) {

    private val prefs = application.getSharedPreferences("wealth_prefs", android.content.Context.MODE_PRIVATE)
    private val _uiState = MutableStateFlow(WealthUiState())
    val uiState: StateFlow<WealthUiState> = _uiState.asStateFlow()

    private var isSeeding = false

    init {
        val savedLevel = prefs.getInt("wealth_level", 1)
        val savedXp = prefs.getInt("wealth_xp", 0)
        val savedCurrency = prefs.getString("wealth_currency", "Kč") ?: "Kč"
        _uiState.update { 
            it.copy(
                wealthLevel = savedLevel,
                wealthXp = savedXp,
                wealthXpNextLevel = 500,
                wealthCurrency = savedCurrency
            )
        }
        observeData()
        checkAndSeedInitialBudgets()
    }

    private fun checkAndSeedInitialBudgets() {
        viewModelScope.launch {
            if (wealthRepository.getWeeklyBudgetsDirect().isEmpty() && !isSeeding) {
                seedInitialBudgets()
            }
        }
    }

    fun awardXp(amount: Int) {
        _uiState.update { state ->
            var newXp = state.wealthXp + amount
            var newLevel = state.wealthLevel
            val nextLevelXp = 500
            while (newXp >= nextLevelXp) {
                newXp -= nextLevelXp
                newLevel += 1
            }
            
            prefs.edit()
                .putInt("wealth_level", newLevel)
                .putInt("wealth_xp", newXp)
                .apply()

            state.copy(
                wealthXp = newXp,
                wealthLevel = newLevel
            )
        }
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                wealthRepository.allAccounts,
                wealthRepository.allTransactions,
                wealthRepository.allGoals,
                wealthRepository.allWeeklyBudgets
            ) { accounts, txs, goals, budgets ->
                val wealthCurrency = prefs.getString("wealth_currency", "Kč") ?: "Kč"
                val (currStart, currEnd) = WeekUtils.getWeekBounds()
                val currKey = WeekUtils.getWeekKey()
                val currLabel = WeekUtils.formatWeekRange(currStart, currEnd)

                val activeBudget = budgets.find { it.weekKey == currKey }
                val currentWeeklySummary = if (activeBudget != null) {
                    val weekExpenses = txs.filter { tx ->
                        tx.type == "EXPENSE" && tx.date in currStart..currEnd
                    }
                    val spent = weekExpenses.sumOf { tx ->
                        val acc = accounts.find { it.id == tx.accountId }
                        CurrencyService.convert(tx.amount, acc?.currency ?: activeBudget.currency, activeBudget.currency)
                    }
                    val remaining = (activeBudget.budgetAmount - spent).coerceAtLeast(0.0)
                    val pct = if (activeBudget.budgetAmount > 0) ((spent / activeBudget.budgetAmount) * 100).toInt() else 0
                    val isOver = spent > activeBudget.budgetAmount
                    val overAmount = if (isOver) spent - activeBudget.budgetAmount else 0.0
                    WeeklyBudgetSummary(
                        budget = activeBudget,
                        weekKey = currKey,
                        weekLabel = activeBudget.weekLabel,
                        budgetAmount = activeBudget.budgetAmount,
                        spentAmount = spent,
                        remainingAmount = remaining,
                        progressPercent = pct,
                        isOverBudget = isOver,
                        overBudgetAmount = overAmount,
                        currency = activeBudget.currency,
                        hasBudget = true
                    )
                } else {
                    val weekExpenses = txs.filter { tx ->
                        tx.type == "EXPENSE" && tx.date in currStart..currEnd
                    }
                    val spent = weekExpenses.sumOf { tx ->
                        val acc = accounts.find { it.id == tx.accountId }
                        CurrencyService.convert(tx.amount, acc?.currency ?: wealthCurrency, wealthCurrency)
                    }
                    WeeklyBudgetSummary(
                        budget = null,
                        weekKey = currKey,
                        weekLabel = currLabel,
                        budgetAmount = 0.0,
                        spentAmount = spent,
                        remainingAmount = 0.0,
                        progressPercent = 0,
                        isOverBudget = false,
                        overBudgetAmount = 0.0,
                        currency = wealthCurrency,
                        hasBudget = false
                    )
                }

                val historyItems = budgets.filter { it.weekKey != currKey }.sortedByDescending { it.startDate }.map { b ->
                    val spent = txs.filter { tx ->
                        tx.type == "EXPENSE" && tx.date in b.startDate..b.endDate
                    }.sumOf { tx ->
                        val acc = accounts.find { it.id == tx.accountId }
                        CurrencyService.convert(tx.amount, acc?.currency ?: b.currency, b.currency)
                    }
                    val pct = if (b.budgetAmount > 0) ((spent / b.budgetAmount) * 100).toInt() else 0
                    val isOver = spent > b.budgetAmount
                    WeeklyBudgetHistoryItem(
                        budget = b,
                        weekLabel = b.weekLabel,
                        budgetAmount = b.budgetAmount,
                        spentAmount = spent,
                        progressPercent = pct,
                        isOverBudget = isOver,
                        overBudgetAmount = if (isOver) spent - b.budgetAmount else 0.0,
                        currency = b.currency
                    )
                }

                _uiState.update { state ->
                    state.copy(
                        accounts = accounts, 
                        transactions = txs, 
                        goals = goals,
                        weeklyBudgets = budgets,
                        currentWeeklyBudget = currentWeeklySummary,
                        budgetHistory = historyItems,
                        wealthCurrency = wealthCurrency,
                        financialRank = calculateFinancialRank(accounts, goals)
                    ) 
                }

                if (accounts.isEmpty() && txs.isEmpty() && goals.isEmpty() && !isSeeding) {
                    seedDefaultData()
                }
            }.collect()
        }
    }

    private fun calculateFinancialRank(accounts: List<AccountEntity>, goals: List<SavingsGoalEntity>): String {
        // Calculate dynamic financial rank based on net worth
        val tempState = WealthUiState(accounts = accounts, goals = goals)
        val uahNetWorth = tempState.netWorth

        return when {
            uahNetWorth >= 500000 -> "S"
            uahNetWorth >= 250000 -> "A"
            uahNetWorth >= 100000 -> "B"
            uahNetWorth >= 50000 -> "C"
            uahNetWorth >= 10000 -> "D"
            else -> "E"
        }
    }

    private fun seedDefaultData() {
        isSeeding = true
        viewModelScope.launch {
            // 1. Seed Accounts
            val acc1 = AccountEntity(
                id = "acc_mono",
                name = "Monobank",
                type = "BANK",
                currency = "₴",
                balance = 12500.0,
                initialBalance = 12500.0,
                iconName = "🏦"
            )
            val acc2 = AccountEntity(
                id = "acc_binance",
                name = "Binance",
                type = "CRYPTO",
                currency = "$",
                balance = 2450.0,
                initialBalance = 2450.0,
                iconName = "🟠"
            )
            val acc3 = AccountEntity(
                id = "acc_ib",
                name = "Interactive Brokers",
                type = "INVESTMENT",
                currency = "€",
                balance = 6300.0,
                initialBalance = 6300.0,
                iconName = "📈"
            )
            val acc4 = AccountEntity(
                id = "acc_cash",
                name = "Cash",
                type = "CASH",
                currency = "₴",
                balance = 1250.0,
                initialBalance = 1250.0,
                iconName = "💵"
            )
            val acc5 = AccountEntity(
                id = "acc_credit",
                name = "Privat Credit",
                type = "CREDIT_CARD",
                currency = "₴",
                balance = -15000.0,
                initialBalance = -15000.0,
                iconName = "💳"
            )
            val acc6 = AccountEntity(
                id = "acc_loan",
                name = "Car Loan",
                type = "LOAN",
                currency = "$",
                balance = -8000.0,
                initialBalance = -8000.0,
                iconName = "🚗"
            )
            val acc7 = AccountEntity(
                id = "acc_debt",
                name = "Debt to Friend",
                type = "DEBT",
                currency = "₴",
                balance = -2000.0,
                initialBalance = -2000.0,
                iconName = "🤝"
            )
            val acc8 = AccountEntity(
                id = "acc_czk",
                name = "Česká spořitelna",
                type = "BANK",
                currency = "CZK",
                balance = 20000.0,
                initialBalance = 20000.0,
                iconName = "🇨🇿"
            )

            wealthRepository.insertAccount(acc1)
            wealthRepository.insertAccount(acc2)
            wealthRepository.insertAccount(acc3)
            wealthRepository.insertAccount(acc4)
            wealthRepository.insertAccount(acc5)
            wealthRepository.insertAccount(acc6)
            wealthRepository.insertAccount(acc7)
            wealthRepository.insertAccount(acc8)

            // 2. Seed Goals
            val goal1 = SavingsGoalEntity(
                id = "goal_gaming_pc",
                name = "Gaming PC",
                targetAmount = 75000.0,
                currentAmount = 46500.0,
                iconName = "computer"
            )
            val goal2 = SavingsGoalEntity(
                id = "goal_vacation",
                name = "Vacation",
                targetAmount = 30000.0,
                currentAmount = 8400.0,
                iconName = "flight"
            )
            val goal3 = SavingsGoalEntity(
                id = "goal_emergency",
                name = "Emergency Fund",
                targetAmount = 200000.0,
                currentAmount = 82000.0,
                iconName = "shield"
            )

            wealthRepository.insertGoal(goal1)
            wealthRepository.insertGoal(goal2)
            wealthRepository.insertGoal(goal3)

            // 3. Seed Transactions
            val now = System.currentTimeMillis()
            val oneHour = 60 * 60 * 1000L
            val oneDay = 24 * 60 * 60 * 1000L

            val txs = listOf(
                WealthTransactionEntity(
                    id = "tx_salary",
                    amount = 12500.0,
                    type = "INCOME",
                    category = "Salary",
                    date = now - oneHour,
                    note = "Monthly salary payment",
                    accountId = "acc_mono"
                ),
                WealthTransactionEntity(
                    id = "tx_mcd",
                    amount = 320.0,
                    type = "EXPENSE",
                    category = "Food",
                    date = now - oneDay,
                    note = "Dinner at McDonald's",
                    accountId = "acc_mono"
                ),
                WealthTransactionEntity(
                    id = "tx_crypto_buy",
                    amount = 150.0,
                    type = "INCOME",
                    category = "Investments",
                    date = now - 2 * oneDay,
                    note = "Sold some Altcoins",
                    accountId = "acc_binance"
                ),
                WealthTransactionEntity(
                    id = "tx_uber",
                    amount = 420.0,
                    type = "EXPENSE",
                    category = "Transport",
                    date = now - 3 * oneDay,
                    note = "Ride home",
                    accountId = "acc_credit"
                ),
                WealthTransactionEntity(
                    id = "tx_netflix",
                    amount = 250.0,
                    type = "EXPENSE",
                    category = "Entertainment",
                    date = now - 4 * oneDay,
                    note = "Netflix subscription",
                    accountId = "acc_mono"
                )
            )

            for (tx in txs) {
                wealthRepository.insertTransaction(tx)
            }
            isSeeding = false
        }
    }

    // --- Accounts CRUD ---
    fun addAccount(name: String, type: String, currency: String, initialBalance: Double, iconName: String?) {
        viewModelScope.launch {
            val adjustedBalance = if ((type == "CREDIT_CARD" || type == "LOAN" || type == "DEBT") && initialBalance > 0) {
                -initialBalance
            } else {
                initialBalance
            }
            val account = AccountEntity(
                id = UUID.randomUUID().toString(),
                name = name,
                type = type,
                currency = currency,
                balance = adjustedBalance,
                initialBalance = adjustedBalance,
                iconName = iconName ?: when (type) {
                    "BANK" -> "🏦"
                    "CRYPTO" -> "🟠"
                    "INVESTMENT" -> "📈"
                    "CASH" -> "💵"
                    "CREDIT_CARD" -> "💳"
                    "LOAN" -> "🚗"
                    "DEBT" -> "🤝"
                    else -> "💼"
                }
            )
            wealthRepository.insertAccount(account)
            awardXp(50)
        }
    }

    fun updateAccount(account: AccountEntity) {
        viewModelScope.launch {
            wealthRepository.updateAccount(account)
        }
    }

    fun deleteAccount(id: String) {
        viewModelScope.launch {
            wealthRepository.deleteAccount(id)
        }
    }

    // --- Financial Operations ---
    fun addIncome(amount: Double, category: String, date: Long, note: String, accountId: String) {
        viewModelScope.launch {
            val account = wealthRepository.getAccountById(accountId) ?: return@launch
            val tx = WealthTransactionEntity(
                id = UUID.randomUUID().toString(),
                amount = amount,
                type = "INCOME",
                category = category,
                date = date,
                note = note,
                accountId = accountId
            )
            wealthRepository.insertTransaction(tx)

            // Update account balance
            val updatedAccount = account.copy(balance = account.balance + amount)
            wealthRepository.updateAccount(updatedAccount)
            awardXp(15)
        }
    }

    fun addExpense(amount: Double, category: String, date: Long, note: String, accountId: String) {
        viewModelScope.launch {
            val account = wealthRepository.getAccountById(accountId) ?: return@launch
            val tx = WealthTransactionEntity(
                id = UUID.randomUUID().toString(),
                amount = amount,
                type = "EXPENSE",
                category = category,
                date = date,
                note = note,
                accountId = accountId
            )
            wealthRepository.insertTransaction(tx)

            // Update account balance
            val updatedAccount = account.copy(balance = account.balance - amount)
            wealthRepository.updateAccount(updatedAccount)
            awardXp(15)
        }
    }

    fun makeTransfer(fromAccountId: String, toAccountId: String, amount: Double) {
        viewModelScope.launch {
            val fromAccount = wealthRepository.getAccountById(fromAccountId) ?: return@launch
            val toAccount = wealthRepository.getAccountById(toAccountId) ?: return@launch

            // Convert amount if currencies differ using CurrencyService
            val targetAmount = CurrencyService.convert(amount, fromAccount.currency, toAccount.currency)

            // Write transaction
            val tx = WealthTransactionEntity(
                id = UUID.randomUUID().toString(),
                amount = amount,
                type = "TRANSFER",
                category = "Transfer",
                date = System.currentTimeMillis(),
                note = "Transfer from ${fromAccount.name} to ${toAccount.name}",
                accountId = fromAccountId,
                toAccountId = toAccountId,
                targetAmount = targetAmount
            )
            wealthRepository.insertTransaction(tx)

            // Deduct from sender
            val updatedFrom = fromAccount.copy(balance = fromAccount.balance - amount)
            wealthRepository.updateAccount(updatedFrom)

            // Add to receiver
            val updatedTo = toAccount.copy(balance = toAccount.balance + targetAmount)
            wealthRepository.updateAccount(updatedTo)
            awardXp(10)
        }
    }

    fun addGoal(name: String, targetAmount: Double, initialAmount: Double, iconName: String) {
        viewModelScope.launch {
            val goalId = UUID.randomUUID().toString()
            val goal = SavingsGoalEntity(
                id = goalId,
                name = name,
                targetAmount = targetAmount,
                currentAmount = initialAmount,
                iconName = iconName
            )
            wealthRepository.insertGoal(goal)
            awardXp(50)
        }
    }

    fun updateGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch {
            wealthRepository.updateGoal(goal)
        }
    }

    fun deleteGoal(id: String) {
        viewModelScope.launch {
            wealthRepository.deleteGoal(id)
        }
    }

    fun fundGoalFromAccount(goalId: String, amount: Double, accountId: String) {
        viewModelScope.launch {
            val goal = wealthRepository.getGoalById(goalId) ?: return@launch
            val account = wealthRepository.getAccountById(accountId) ?: return@launch

            // Deduct from account (specify amount in account's currency)
            val updatedAccount = account.copy(balance = account.balance - amount)
            wealthRepository.updateAccount(updatedAccount)

            // Convert to goal currency (UAH) using CurrencyService
            val uahAmount = CurrencyService.convertToUah(amount, account.currency)

            // Add to goal
            val updatedGoal = goal.copy(currentAmount = goal.currentAmount + uahAmount)
            wealthRepository.updateGoal(updatedGoal)

            // Log Transaction
            val tx = WealthTransactionEntity(
                id = UUID.randomUUID().toString(),
                amount = uahAmount,
                type = "GOAL_DEPOSIT",
                category = "Savings",
                date = System.currentTimeMillis(),
                note = "Funded goal '${goal.name}' from ${account.name}",
                accountId = accountId,
                goalId = goalId
            )
            wealthRepository.insertTransaction(tx)
            awardXp(30)
        }
    }

    fun setPeriod(period: String) {
        _uiState.update { it.copy(selectedPeriod = period) }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            wealthRepository.deleteTransaction(id)
        }
    }

    // --- Weekly Budget CRUD ---
    fun createWeeklyBudget(amount: Double, currency: String? = null) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val (start, end) = WeekUtils.getWeekBounds(now)
            val weekKey = WeekUtils.getWeekKey(now)
            val weekLabel = WeekUtils.formatWeekRange(start, end)
            val activeCurrency = currency ?: _uiState.value.wealthCurrency
            val budget = WeeklyBudgetEntity(
                id = "budget_$weekKey",
                weekKey = weekKey,
                startDate = start,
                endDate = end,
                weekLabel = weekLabel,
                budgetAmount = amount,
                currency = activeCurrency
            )
            wealthRepository.insertWeeklyBudget(budget)
            awardXp(25)
        }
    }

    fun updateWeeklyBudget(budget: WeeklyBudgetEntity, newAmount: Double) {
        viewModelScope.launch {
            val updated = budget.copy(budgetAmount = newAmount)
            wealthRepository.updateWeeklyBudget(updated)
        }
    }

    fun updateCurrentWeeklyBudgetAmount(newAmount: Double) {
        val active = _uiState.value.currentWeeklyBudget.budget
        if (active != null) {
            updateWeeklyBudget(active, newAmount)
        } else {
            createWeeklyBudget(newAmount)
        }
    }

    fun deleteWeeklyBudget(id: String) {
        viewModelScope.launch {
            wealthRepository.deleteWeeklyBudget(id)
        }
    }

    fun setWealthCurrency(currency: String) {
        prefs.edit().putString("wealth_currency", currency).apply()
        _uiState.update { it.copy(wealthCurrency = currency) }
    }

    private suspend fun seedInitialBudgets() {
        val now = System.currentTimeMillis()
        val oneDay = 24 * 60 * 60 * 1000L
        val (currStart, currEnd) = WeekUtils.getWeekBounds(now)
        val currKey = WeekUtils.getWeekKey(now)
        val currLabel = WeekUtils.formatWeekRange(currStart, currEnd)

        // Previous week 1 (7 days ago)
        val prev1Time = currStart - (2 * oneDay)
        val (prev1Start, prev1End) = WeekUtils.getWeekBounds(prev1Time)
        val prev1Key = WeekUtils.getWeekKey(prev1Time)
        val prev1Label = WeekUtils.formatWeekRange(prev1Start, prev1End)

        // Previous week 2 (14 days ago)
        val prev2Time = prev1Start - (2 * oneDay)
        val (prev2Start, prev2End) = WeekUtils.getWeekBounds(prev2Time)
        val prev2Key = WeekUtils.getWeekKey(prev2Time)
        val prev2Label = WeekUtils.formatWeekRange(prev2Start, prev2End)

        val budgetCurr = WeeklyBudgetEntity(
            id = "budget_$currKey",
            weekKey = currKey,
            startDate = currStart,
            endDate = currEnd,
            weekLabel = currLabel,
            budgetAmount = 2000.0,
            currency = "Kč"
        )
        val budgetPrev1 = WeeklyBudgetEntity(
            id = "budget_$prev1Key",
            weekKey = prev1Key,
            startDate = prev1Start,
            endDate = prev1End,
            weekLabel = prev1Label,
            budgetAmount = 2000.0,
            currency = "Kč"
        )
        val budgetPrev2 = WeeklyBudgetEntity(
            id = "budget_$prev2Key",
            weekKey = prev2Key,
            startDate = prev2Start,
            endDate = prev2End,
            weekLabel = prev2Label,
            budgetAmount = 2000.0,
            currency = "Kč"
        )
        wealthRepository.insertWeeklyBudget(budgetCurr)
        wealthRepository.insertWeeklyBudget(budgetPrev1)
        wealthRepository.insertWeeklyBudget(budgetPrev2)

        val czkAccount = wealthRepository.getAccountsDirect().find {
            it.currency.contains("CZK", ignoreCase = true) || it.currency == "Kč"
        }
        val accId = czkAccount?.id ?: "acc_czk"

        // Add sample transactions for current week (850 + 400 = 1250 Kč spent) if none exist
        val existingCurrExpenses = wealthRepository.getTransactionsDirect().filter {
            it.type == "EXPENSE" && it.date in currStart..currEnd
        }
        if (existingCurrExpenses.isEmpty()) {
            wealthRepository.insertTransaction(
                WealthTransactionEntity(
                    id = "tx_czk_groceries_${System.currentTimeMillis()}",
                    amount = 850.0,
                    type = "EXPENSE",
                    category = "Food",
                    date = currStart + oneDay + (10 * 3600 * 1000L),
                    note = "Supermarket groceries",
                    accountId = accId
                )
            )
            wealthRepository.insertTransaction(
                WealthTransactionEntity(
                    id = "tx_czk_cafe_${System.currentTimeMillis()}",
                    amount = 400.0,
                    type = "EXPENSE",
                    category = "Food",
                    date = currStart + (2 * oneDay) + (14 * 3600 * 1000L),
                    note = "Lunch & Coffee",
                    accountId = accId
                )
            )
        }

        // Previous week 1 sample expenses (1920 Kč spent -> 96%)
        val prev1Expenses = wealthRepository.getTransactionsDirect().filter {
            it.type == "EXPENSE" && it.date in prev1Start..prev1End
        }
        if (prev1Expenses.isEmpty()) {
            wealthRepository.insertTransaction(
                WealthTransactionEntity(
                    id = "tx_czk_prev1_${System.currentTimeMillis()}",
                    amount = 1920.0,
                    type = "EXPENSE",
                    category = "Shopping",
                    date = prev1Start + (3 * oneDay),
                    note = "Weekly shopping & expenses",
                    accountId = accId
                )
            )
        }

        // Previous week 2 sample expenses (2150 Kč spent -> 108%, +150 Kč over budget)
        val prev2Expenses = wealthRepository.getTransactionsDirect().filter {
            it.type == "EXPENSE" && it.date in prev2Start..prev2End
        }
        if (prev2Expenses.isEmpty()) {
            wealthRepository.insertTransaction(
                WealthTransactionEntity(
                    id = "tx_czk_prev2_${System.currentTimeMillis()}",
                    amount = 2150.0,
                    type = "EXPENSE",
                    category = "Bills",
                    date = prev2Start + (2 * oneDay),
                    note = "Utilities & Dining",
                    accountId = accId
                )
            )
        }
    }

    fun resetAll() {
        prefs.edit().clear().apply()
        _uiState.update { 
            WealthUiState(
                wealthLevel = 1,
                wealthXp = 0,
                wealthXpNextLevel = 500
            )
        }
        isSeeding = false
    }
}
