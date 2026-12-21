@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.features.wealth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.database.AccountEntity
import com.example.database.SavingsGoalEntity
import com.example.database.WealthTransactionEntity
import com.example.WealthViewModel
import com.example.WealthUiState
import java.text.SimpleDateFormat
import java.util.*

import com.example.services.CurrencyService
import com.example.services.SupportedCurrency

// Formatter function to match exactly the screenshot: "109 920 ₴"
fun formatCurrencyUah(amount: Double): String {
    return CurrencyService.formatUah(amount)
}

// Reusable micro-animation click modifier
@Composable
fun Modifier.animateClick(onClick: () -> Unit): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "bounceScale"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            onClick = onClick
        )
}

fun formatCurrencyCustom(amount: Double, currency: String): String {
    return CurrencyService.format(amount, currency)
}

@Composable
fun WealthScreen(
    viewModel: WealthViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Dialog & bottom sheet state
    var showAddIncomeDialog by remember { mutableStateOf(false) }
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var showTransferDialog by remember { mutableStateOf(false) }
    var showNewGoalDialog by remember { mutableStateOf(false) }
    var showAddAccountDialog by remember { mutableStateOf(false) }
    var showEditAccountDialog by remember { mutableStateOf<AccountEntity?>(null) }
    var showFundGoalDialog by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var showEditGoalDialog by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var showExchangeRatesDialog by remember { mutableStateOf(false) }
    var showCreateBudgetDialog by remember { mutableStateOf(false) }
    var showEditBudgetDialog by remember { mutableStateOf(false) }
    var showAllTransactionsSheet by remember { mutableStateOf(false) }
    var showNetWorthBreakdownBottomSheet by remember { mutableStateOf(false) }
    var showAccountsBottomSheet by remember { mutableStateOf(false) }
    var showAccountActionsBottomSheet by remember { mutableStateOf<AccountEntity?>(null) }
    var showAccountDetailsBottomSheet by remember { mutableStateOf<AccountEntity?>(null) }
    var showDeleteConfirmationDialog by remember { mutableStateOf<AccountEntity?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        containerColor = Color(0xFF090A0F),
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                windowInsets = WindowInsets.displayCutout,
                title = {
                    Text(
                        text = "Wealth",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("wealth_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showExchangeRatesDialog = true },
                        modifier = Modifier.testTag("exchange_rates_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CurrencyExchange,
                            contentDescription = "Exchange Rates",
                            tint = Color(0xFF8D6EFD)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF090A0F)
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Net Worth Hero Card
            NetWorthCard(
                uiState = uiState,
                onAccountsClick = { showAccountsBottomSheet = true },
                onBreakdownClick = { showNetWorthBreakdownBottomSheet = true },
                onCurrencyClick = { showExchangeRatesDialog = true }
            )

            // 2. Wealth Level Card (scrollable with content, non-sticky)
            WealthLevelCard(
                wealthLevel = uiState.wealthLevel,
                wealthXp = uiState.wealthXp,
                wealthXpNextLevel = uiState.wealthXpNextLevel,
                financialRank = uiState.financialRank
            )

            // 3. Weekly Budget Section
            WeeklyBudgetSection(
                weeklyBudget = uiState.currentWeeklyBudget,
                budgetHistory = uiState.budgetHistory,
                onCreateBudget = { showCreateBudgetDialog = true },
                onEditBudget = { showEditBudgetDialog = true }
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 2.dp),
                color = Color(0xFF1D1F30),
                thickness = 1.dp
            )

            // 4. Quick Actions Vertical Card List
            QuickActionsSection(
                onAddIncome = { showAddIncomeDialog = true },
                onAddExpense = { showAddExpenseDialog = true },
                onTransfer = { showTransferDialog = true },
                onNewGoal = { showNewGoalDialog = true },
                onManageAccounts = { showAddAccountDialog = true }
            )

            // 4. Accounts Overview Section
            AccountsOverviewSection(
                uiState = uiState,
                onAccountClick = { showAccountActionsBottomSheet = it },
                onAddAccount = { showAddAccountDialog = true }
            )

            // 5. Grid/Quad Cards (Income, Expenses, Saved, Goals)
            FinancialQuadGrid(uiState = uiState)

            // 4. Savings Goals
            SavingsGoalsSection(
                goals = uiState.goals,
                accounts = uiState.accounts,
                onEditGoal = { showEditGoalDialog = it },
                onFundGoal = { showFundGoalDialog = it }
            )

            // 5. Statistics (Income vs Expenses Bar Chart, Donut Spend Category Chart)
            StatisticsSection(uiState = uiState)

            // 6. Recent Transactions
            RecentTransactionsSection(
                transactions = uiState.transactions,
                accounts = uiState.accounts,
                onViewAllClick = {
                    showAllTransactionsSheet = true
                }
            )

            Spacer(modifier = Modifier.height(110.dp))
        }
    }

    // --- Dialogs & Modal Forms (LevelUP Design System) ---

    if (showExchangeRatesDialog) {
        ExchangeRatesModal(
            onDismiss = { showExchangeRatesDialog = false }
        )
    }

    if (showCreateBudgetDialog) {
        WeeklyBudgetModal(
            isEditing = false,
            initialAmount = null,
            currentWeekLabel = uiState.currentWeeklyBudget.weekLabel,
            currency = uiState.wealthCurrency,
            onDismiss = { showCreateBudgetDialog = false },
            onSave = { amount ->
                viewModel.createWeeklyBudget(amount)
                showCreateBudgetDialog = false
            }
        )
    }

    if (showEditBudgetDialog) {
        WeeklyBudgetModal(
            isEditing = true,
            initialAmount = uiState.currentWeeklyBudget.budgetAmount.takeIf { it > 0 },
            currentWeekLabel = uiState.currentWeeklyBudget.weekLabel,
            currency = uiState.currentWeeklyBudget.currency.ifBlank { uiState.wealthCurrency },
            onDismiss = { showEditBudgetDialog = false },
            onSave = { amount ->
                viewModel.updateCurrentWeeklyBudgetAmount(amount)
                showEditBudgetDialog = false
            }
        )
    }

    if (showAddIncomeDialog) {
        AddTransactionModal(
            isIncome = true,
            accounts = uiState.accounts,
            onDismiss = { showAddIncomeDialog = false },
            onSave = { amount, category, note, accountId ->
                viewModel.addIncome(amount, category, System.currentTimeMillis(), note, accountId)
                showAddIncomeDialog = false
            }
        )
    }

    if (showAddExpenseDialog) {
        AddTransactionModal(
            isIncome = false,
            accounts = uiState.accounts,
            onDismiss = { showAddExpenseDialog = false },
            onSave = { amount, category, note, accountId ->
                viewModel.addExpense(amount, category, System.currentTimeMillis(), note, accountId)
                showAddExpenseDialog = false
            }
        )
    }

    if (showTransferDialog) {
        TransferModal(
            accounts = uiState.accounts,
            onDismiss = { showTransferDialog = false },
            onSave = { fromAccountId, toAccountId, amount ->
                viewModel.makeTransfer(fromAccountId, toAccountId, amount)
                showTransferDialog = false
            }
        )
    }

    if (showNewGoalDialog) {
        CreateSavingsGoalModal(
            onDismiss = { showNewGoalDialog = false },
            onSave = { name, target, initial ->
                viewModel.addGoal(name, target, initial, "computer")
                showNewGoalDialog = false
            }
        )
    }

    if (showAddAccountDialog) {
        AddAccountModal(
            onDismiss = { showAddAccountDialog = false },
            onSave = { name, type, currency, balance, icon ->
                viewModel.addAccount(name, type, currency, balance, icon.ifBlank { null })
                showAddAccountDialog = false
            }
        )
    }

    showEditAccountDialog?.let { account ->
        EditAccountModal(
            account = account,
            onDismiss = { showEditAccountDialog = null },
            onSave = { updated ->
                viewModel.updateAccount(updated)
                showEditAccountDialog = null
            },
            onDelete = {
                viewModel.deleteAccount(account.id)
                showEditAccountDialog = null
            }
        )
    }

    showFundGoalDialog?.let { goal ->
        FundGoalModal(
            goal = goal,
            accounts = uiState.accounts,
            onDismiss = { showFundGoalDialog = null },
            onSave = { amount, accountId ->
                viewModel.fundGoalFromAccount(goal.id, amount, accountId)
                showFundGoalDialog = null
            }
        )
    }

    showEditGoalDialog?.let { goal ->
        EditGoalModal(
            goal = goal,
            onDismiss = { showEditGoalDialog = null },
            onSave = { updated ->
                viewModel.updateGoal(updated)
                showEditGoalDialog = null
            },
            onDelete = {
                viewModel.deleteGoal(goal.id)
                showEditGoalDialog = null
            }
        )
    }

    if (showNetWorthBreakdownBottomSheet) {
        NetWorthBreakdownBottomSheet(
            uiState = uiState,
            onDismiss = { showNetWorthBreakdownBottomSheet = false }
        )
    }

    if (showAllTransactionsSheet) {
        AllTransactionsBottomSheet(
            transactions = uiState.transactions,
            accounts = uiState.accounts,
            onDismiss = { showAllTransactionsSheet = false }
        )
    }

    if (showAccountsBottomSheet) {
        AccountsBottomSheet(
            uiState = uiState,
            onDismiss = { showAccountsBottomSheet = false },
            onAddAccount = { showAddAccountDialog = true },
            onAccountClick = { showAccountActionsBottomSheet = it }
        )
    }

    showAccountActionsBottomSheet?.let { account ->
        AccountActionsBottomSheet(
            account = account,
            onDismiss = { showAccountActionsBottomSheet = null },
            onViewDetails = { showAccountDetailsBottomSheet = account },
            onEdit = { showEditAccountDialog = account },
            onDelete = { showDeleteConfirmationDialog = account }
        )
    }

    showAccountDetailsBottomSheet?.let { account ->
        AccountDetailsBottomSheet(
            account = account,
            transactions = uiState.transactions,
            allAccounts = uiState.accounts,
            onDismiss = { showAccountDetailsBottomSheet = null }
        )
    }

    showDeleteConfirmationDialog?.let { account ->
        DeleteConfirmationModal(
            title = "Delete Account?",
            message = "Are you sure you want to delete ${account.name}? This will permanently remove the account and its transaction history.",
            onDismiss = { showDeleteConfirmationDialog = null },
            onConfirm = {
                viewModel.deleteAccount(account.id)
                showDeleteConfirmationDialog = null
            }
        )
    }
}

@Composable
fun NetWorthSparkline(
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFF8D6EFD)
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val points = listOf(
            0.6f, 0.65f, 0.62f, 0.70f, 0.68f, 0.72f, 0.69f, 0.75f, 0.71f, 0.78f, 0.74f, 0.82f, 0.80f, 0.88f, 0.85f, 0.95f
        )
        val path = Path()
        val stepX = width / (points.size - 1)

        points.forEachIndexed { index, value ->
            val x = index * stepX
            val y = height - (value * height)
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                val prevX = (index - 1) * stepX
                val prevY = height - (points[index - 1] * height)
                val controlX1 = prevX + (stepX / 2)
                val controlY1 = prevY
                val controlX2 = prevX + (stepX / 2)
                val controlY2 = y
                path.cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
            }
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )

        val fillPath = Path().apply {
            addPath(path)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.35f), Color.Transparent),
                startY = 0f,
                endY = height
            )
        )
    }
}

// ==========================================================
// 1. Net Worth Hero Card Component
// ==========================================================
@Composable
fun NetWorthCard(
    uiState: WealthUiState,
    onAccountsClick: () -> Unit,
    onBreakdownClick: () -> Unit,
    onCurrencyClick: () -> Unit
) {
    val animatedNetWorth by animateFloatAsState(
        targetValue = uiState.netWorth.toFloat(),
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "animatedNetWorth"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateClick(onClick = onBreakdownClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
        border = BorderStroke(1.dp, Color(0xFF1D1F30))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Net Worth",
                    color = Color(0xFF9CA3AF),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Surface(
                    onClick = onCurrencyClick,
                    color = Color(0xFF161722),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFF1D1F30))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "UAH",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color(0xFF9CA3AF),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = formatCurrencyUah(animatedNetWorth.toDouble()),
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            // Net Worth Growth info: ↑ 12.5% this month
            val changeVal = uiState.changeThisMonth
            val prevNetWorth = uiState.netWorth - changeVal
            val pctStr = if (prevNetWorth > 0) {
                val pct = (changeVal / prevNetWorth) * 100
                val sign = if (pct >= 0) "+" else ""
                String.format(Locale.US, "%s%.1f%%", sign, pct)
            } else if (changeVal > 0) {
                "+12.5%"
            } else "0.0%"

            val hasGrowth = changeVal >= 0
            val trendIndicator = if (hasGrowth) "↑" else "↓"
            val trendColor = if (hasGrowth) Color(0xFF34C759) else Color(0xFFFF3B30)

            Text(
                text = "$trendIndicator $pctStr this month",
                color = trendColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Sparkline Graph
            NetWorthSparkline(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            )
        }
    }
}

// ==========================================================
// 2. Financial Quad Grid Component
// ==========================================================
@Composable
fun FinancialQuadGrid(uiState: WealthUiState) {
    var prevIncome by remember { mutableDoubleStateOf(uiState.monthIncome) }
    var incomeHighlight by remember { mutableStateOf(false) }

    var prevExpenses by remember { mutableDoubleStateOf(uiState.monthExpenses) }
    var expenseHighlight by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.monthIncome) {
        if (uiState.monthIncome > prevIncome) {
            incomeHighlight = true
            kotlinx.coroutines.delay(1200)
            incomeHighlight = false
        }
        prevIncome = uiState.monthIncome
    }

    LaunchedEffect(uiState.monthExpenses) {
        if (uiState.monthExpenses > prevExpenses) {
            expenseHighlight = true
            kotlinx.coroutines.delay(1200)
            expenseHighlight = false
        }
        prevExpenses = uiState.monthExpenses
    }

    val animatedIncome by animateFloatAsState(
        targetValue = uiState.monthIncome.toFloat(),
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "animIncome"
    )

    val animatedExpenses by animateFloatAsState(
        targetValue = uiState.monthExpenses.toFloat(),
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "animExpenses"
    )

    val animatedSaved by animateFloatAsState(
        targetValue = uiState.monthSaved.toFloat(),
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "animSaved"
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Income
            QuadCard(
                title = "Income",
                value = formatCurrencyUah(animatedIncome.toDouble()),
                footer = "This month",
                iconColor = Color(0xFF34C759),
                highlightColor = if (incomeHighlight) Color(0xFF34C759) else null,
                icon = Icons.Default.ArrowDownward, // green downward
                modifier = Modifier.weight(1f)
            )

            // Expenses
            QuadCard(
                title = "Expenses",
                value = formatCurrencyUah(animatedExpenses.toDouble()),
                footer = "This month",
                iconColor = Color(0xFFFF3B30),
                highlightColor = if (expenseHighlight) Color(0xFFFF3B30) else null,
                icon = Icons.Default.ArrowUpward, // red upward
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Saved (Monthly Savings)
            QuadCard(
                title = "Monthly Savings",
                value = formatCurrencyUah(animatedSaved.toDouble()),
                footer = "This month",
                iconColor = Color(0xFF00F0FF),
                icon = Icons.Default.Savings, // Piggy bank equivalent
                modifier = Modifier.weight(1f)
            )

            // Goals
            val activeGoals = uiState.goals.count { it.currentAmount < it.targetAmount }
            QuadCard(
                title = "Goals",
                value = "$activeGoals Active Goals",
                footer = "In progress",
                iconColor = Color(0xFFFFB100),
                icon = Icons.Default.TrackChanges, // Bullseye equivalent
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun QuadCard(
    title: String,
    value: String,
    footer: String,
    iconColor: Color,
    icon: ImageVector,
    highlightColor: Color? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val animatedBorderColor by animateColorAsState(
        targetValue = highlightColor ?: Color(0xFF1D1F30),
        animationSpec = tween(400),
        label = "borderColorAnim"
    )

    val animatedBgColor by animateColorAsState(
        targetValue = highlightColor?.copy(alpha = 0.15f) ?: Color(0xFF12131F),
        animationSpec = tween(400),
        label = "bgColorAnim"
    )

    Card(
        modifier = modifier.animateClick(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = animatedBgColor),
        border = BorderStroke(1.dp, animatedBorderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = Color(0xFF9CA3AF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(iconColor.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Text(
                text = value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = footer,
                color = Color(0xFF9CA3AF).copy(alpha = 0.7f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ==========================================================
// 3. Quick Actions Component
// ==========================================================
@Composable
fun QuickActionsSection(
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onTransfer: () -> Unit,
    onNewGoal: () -> Unit,
    onManageAccounts: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Actions",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = onManageAccounts,
                modifier = Modifier.testTag("action_add_account_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    tint = Color(0xFF8D6EFD),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30))
        ) {
            Column {
                ActionItemRow(
                    title = "Add Income",
                    desc = "Track your income",
                    icon = Icons.Default.TrendingUp,
                    iconTint = Color(0xFF34C759),
                    onClick = onAddIncome,
                    testTag = "action_income"
                )
                Divider(color = Color(0xFF1D1F30), thickness = 1.dp)

                ActionItemRow(
                    title = "Transfer",
                    desc = "Move money",
                    icon = Icons.Default.SwapHoriz,
                    iconTint = Color(0xFF00F0FF),
                    onClick = onTransfer,
                    testTag = "action_transfer"
                )
                Divider(color = Color(0xFF1D1F30), thickness = 1.dp)

                ActionItemRow(
                    title = "Add Expense",
                    desc = "Track your spending",
                    icon = Icons.Default.ElectricBolt,
                    iconTint = Color(0xFFFF3B30),
                    onClick = onAddExpense,
                    testTag = "action_expense"
                )
                Divider(color = Color(0xFF1D1F30), thickness = 1.dp)

                ActionItemRow(
                    title = "New Goal",
                    desc = "Create savings goal",
                    icon = Icons.Default.TrackChanges,
                    iconTint = Color(0xFFFFB100),
                    onClick = onNewGoal,
                    testTag = "action_new_goal"
                )
            }
        }
    }
}

@Composable
fun ActionItemRow(
    title: String,
    desc: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .animateClick { onClick() }
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(iconTint.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = desc,
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp
                )
            }
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color(0xFF9CA3AF).copy(alpha = 0.5f),
            modifier = Modifier.size(18.dp)
        )
    }
}

// ==========================================================
// 4. Savings Goals Component
// ==========================================================
@Composable
fun SavingsGoalsSection(
    goals: List<SavingsGoalEntity>,
    accounts: List<AccountEntity>,
    onEditGoal: (SavingsGoalEntity) -> Unit,
    onFundGoal: (SavingsGoalEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Savings Goals",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        if (goals.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
                border = BorderStroke(1.dp, Color(0xFF1D1F30))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No active savings goals.",
                        color = Color(0xFF9CA3AF),
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            goals.forEach { goal ->
                GoalListItem(
                    goal = goal,
                    accountsExist = accounts.isNotEmpty(),
                    onEditClick = { onEditGoal(goal) },
                    onFundClick = { onFundGoal(goal) }
                )
            }
        }
    }
}

@Composable
fun GoalListItem(
    goal: SavingsGoalEntity,
    accountsExist: Boolean,
    onEditClick: () -> Unit,
    onFundClick: () -> Unit
) {
    val progressPercent = if (goal.targetAmount > 0) {
        ((goal.currentAmount / goal.targetAmount) * 100).coerceIn(0.0, 100.0).toInt()
    } else 0

    val progressFraction = if (goal.targetAmount > 0) {
        (goal.currentAmount / goal.targetAmount).coerceIn(0.0, 1.0).toFloat()
    } else 0f

    val animatedFraction by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "goalProgress"
    )

    val currentFormatted = formatCurrencyUah(goal.currentAmount)
    val targetFormatted = formatCurrencyUah(goal.targetAmount)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
        border = BorderStroke(1.dp, Color(0xFF1D1F30))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF8D6EFD).copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (goal.iconName.lowercase()) {
                                "computer", "laptop" -> Icons.Default.Computer
                                "flight", "plane", "vacation" -> Icons.Default.Flight
                                "shield", "emergency" -> Icons.Default.Shield
                                else -> Icons.Default.Star
                            },
                            contentDescription = null,
                            tint = Color(0xFF8D6EFD),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column {
                        Text(
                            text = goal.name,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$currentFormatted / $targetFormatted",
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$progressPercent%",
                        color = Color(0xFF8D6EFD),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = Color(0xFF9CA3AF),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0A0B10))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .fillMaxHeight()
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFF8D6EFD), Color(0xFF00F0FF))
                            )
                        )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val remaining = (goal.targetAmount - goal.currentAmount).coerceAtLeast(0.0)
                Text(
                    text = if (remaining > 0) "Remaining: ${formatCurrencyUah(remaining)}" else "Goal Achieved! 🎉",
                    color = if (remaining > 0) Color(0xFF9CA3AF) else Color(0xFF34C759),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                if (accountsExist && goal.currentAmount < goal.targetAmount) {
                    Button(
                        onClick = onFundClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF8D6EFD).copy(alpha = 0.15f),
                            contentColor = Color(0xFF8D6EFD)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.defaultMinSize(minWidth = 1.dp, minHeight = 32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Add Money", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================================
// 5. Statistics Components (Paired Bar & Category Donut Charts)
// ==========================================================
@Composable
fun StatisticsSection(uiState: WealthUiState) {
    val monthExpensesTransactions = remember(uiState.transactions) {
        val now = System.currentTimeMillis()
        val thirtyDaysAgo = now - (30L * 24 * 60 * 60 * 1000)
        uiState.transactions.filter { it.type == "EXPENSE" && it.date >= thirtyDaysAgo }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Statistics",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            // Period selector dropdown mockup
            Box(
                modifier = Modifier
                    .background(Color(0xFF161722), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFF1D1F30), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Month",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        // 2x2 Grid of Statistics Blocks
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val growthUah = uiState.monthSaved
                val netWorthPrev = uiState.netWorth - growthUah
                val growthPct = if (netWorthPrev > 0) (growthUah / netWorthPrev) * 100 else 0.0
                val pctSign = if (growthPct >= 0) "+" else ""
                val pctStr = String.format(Locale.US, "%.1f", growthPct)
                
                StatMetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Net Worth Growth",
                    value = (if (growthUah >= 0) "+" else "") + formatCurrencyUah(growthUah),
                    subValue = "$pctSign$pctStr% this month",
                    icon = Icons.Default.TrendingUp,
                    iconColor = Color(0xFF30D158)
                )
                StatMetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Monthly Income",
                    value = formatCurrencyUah(uiState.monthIncome),
                    subValue = "Last 30 days",
                    icon = Icons.Default.ArrowUpward,
                    iconColor = Color(0xFF30D158)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Monthly Expenses",
                    value = formatCurrencyUah(uiState.monthExpenses),
                    subValue = "Last 30 days",
                    icon = Icons.Default.ArrowDownward,
                    iconColor = Color(0xFFFF2D55)
                )
                val surplusPrefix = if (uiState.monthSaved >= 0) "Surplus" else "Deficit"
                StatMetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Monthly Savings",
                    value = formatCurrencyUah(uiState.monthSaved),
                    subValue = surplusPrefix,
                    icon = Icons.Default.Savings,
                    iconColor = Color(0xFF00F0FF)
                )
            }
        }

        // --- A. Income vs Expenses Paired Bar Chart ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Income vs Expenses",
                    color = Color(0xFF9CA3AF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = formatCurrencyUah(uiState.monthIncome),
                        color = Color(0xFF34C759),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "vs",
                        color = Color(0xFF9CA3AF).copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                    Text(
                        text = formatCurrencyUah(uiState.monthExpenses),
                        color = Color(0xFFFF3B30),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Render beautiful custom paired vertical bar chart to replicate Screenshot 3
                PairedBarChart(transactions = uiState.transactions)
            }
        }

        // --- B. Spending by Category Donut Chart ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Spending by Category",
                    color = Color(0xFF9CA3AF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Donut Ring Chart with center total amount
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        DonutPieChart(
                            expenses = monthExpensesTransactions,
                            totalExpense = uiState.monthExpenses
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = formatCurrencyUah(uiState.monthExpenses),
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Total",
                                color = Color(0xFF9CA3AF),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }

                    // Right: Category Legend list
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CategoryLegendRows(
                            expenses = monthExpensesTransactions,
                            totalExpense = uiState.monthExpenses
                        )
                    }
                }
            }
        }
    }
}

fun getCategoryColor(category: String): Color {
    return when (category) {
        "Food" -> Color(0xFF30D158) // green
        "Shopping" -> Color(0xFFFF2D55) // pink
        "Transport" -> Color(0xFF5AC8FA) // cyan
        "Entertainment" -> Color(0xFFBF5AF2) // purple
        "Education" -> Color(0xFF007AFF) // blue
        "Sport" -> Color(0xFFFFCC00) // yellow
        "Salary" -> Color(0xFF34C759) // green
        "Freelance" -> Color(0xFF00F0FF) // cyan
        "Investments" -> Color(0xFF8D6EFD) // indigo
        "Gifts" -> Color(0xFFFFB100) // amber
        else -> Color(0xFF8D6EFD) // default fallback violet
    }
}

@Composable
fun PairedBarChart(transactions: List<WealthTransactionEntity>) {
    val heightsRatio = remember(transactions) {
        val calendar = Calendar.getInstance()
        val monthlyStats = List(12) { index ->
            val monthsAgo = 11 - index
            val calStart = Calendar.getInstance().apply {
                add(Calendar.MONTH, -monthsAgo)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val calEnd = Calendar.getInstance().apply {
                add(Calendar.MONTH, -monthsAgo)
                set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            val startMs = calStart.timeInMillis
            val endMs = calEnd.timeInMillis

            val monthIncomes = transactions.filter { it.type == "INCOME" && it.date in startMs..endMs }.sumOf { it.amount }
            val monthExpenses = transactions.filter { it.type == "EXPENSE" && it.date in startMs..endMs }.sumOf { it.amount }

            Pair(monthIncomes, monthExpenses)
        }

        val maxAmount = monthlyStats.flatMap { listOf(it.first, it.second) }.maxOrNull() ?: 1.0
        val maxVal = if (maxAmount > 0.0) maxAmount else 1.0

        val hasAnyRealData = monthlyStats.any { it.first > 0.0 || it.second > 0.0 }
        if (hasAnyRealData) {
            monthlyStats.map { (inc, exp) ->
                Pair(
                    (inc / maxVal).toFloat().coerceIn(0.02f, 1f),
                    (exp / maxVal).toFloat().coerceIn(0.02f, 1f)
                )
            }
        } else {
            listOf(
                Pair(0.12f, 0.25f),
                Pair(0.38f, 0.10f),
                Pair(0.24f, 0.24f),
                Pair(0.48f, 0.20f),
                Pair(0.58f, 0.32f),
                Pair(0.18f, 0.18f),
                Pair(0.24f, 0.12f),
                Pair(0.32f, 0.28f),
                Pair(0.36f, 0.36f),
                Pair(0.42f, 0.15f),
                Pair(0.52f, 0.22f),
                Pair(0.78f, 0.40f)
            )
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .padding(top = 10.dp)
    ) {
        val width = size.width
        val height = size.height

        val barCount = heightsRatio.size
        val gap = 12.dp.toPx()
        val totalSpacing = gap * (barCount - 1)
        val spaceForBarPairs = width - totalSpacing
        val barPairWidth = spaceForBarPairs / barCount
        val singleBarWidth = barPairWidth * 0.42f
        val interBarGap = barPairWidth * 0.16f

        heightsRatio.forEachIndexed { idx, pair ->
            val startX = idx * (barPairWidth + gap)

            // 1. Green Income Bar
            val incHeight = pair.first * height
            drawRoundRect(
                color = Color(0xFF34C759),
                topLeft = Offset(startX, height - incHeight),
                size = Size(singleBarWidth, incHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )

            // 2. Red Expense Bar
            val expHeight = pair.second * height
            val expX = startX + singleBarWidth + interBarGap
            drawRoundRect(
                color = Color(0xFFFF3B30),
                topLeft = Offset(expX, height - expHeight),
                size = Size(singleBarWidth, expHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
        }
    }
}

@Composable
fun StatMetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subValue: String,
    icon: ImageVector,
    iconColor: Color,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier.animateClick(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
        border = BorderStroke(1.dp, Color(0xFF1D1F30))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = Color(0xFF9CA3AF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(iconColor.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text(
                text = value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subValue,
                color = Color(0xFF9CA3AF).copy(alpha = 0.7f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun DonutPieChart(
    expenses: List<WealthTransactionEntity>,
    totalExpense: Double
) {
    // If empty or zero expense, draw a full circle of grey
    val grouped = expenses.groupBy { it.category }.mapValues { entry ->
        entry.value.sumOf { it.amount }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val diameter = size.minDimension
        val strokeWidth = 14.dp.toPx()
        val ringSize = Size(diameter - strokeWidth, diameter - strokeWidth)
        val offset = Offset(strokeWidth / 2f, strokeWidth / 2f)

        if (totalExpense == 0.0 || grouped.isEmpty()) {
            drawArc(
                color = Color(0xFF161722),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = offset,
                size = ringSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        } else {
            var currentAngle = -90f
            grouped.forEach { (category, amount) ->
                val sweep = ((amount / totalExpense) * 360f).toFloat()
                val color = getCategoryColor(category)
                drawArc(
                    color = color,
                    startAngle = currentAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = offset,
                    size = ringSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                currentAngle += sweep
            }
        }
    }
}

@Composable
fun CategoryLegendRows(
    expenses: List<WealthTransactionEntity>,
    totalExpense: Double
) {
    // Show top 5 categories
    val grouped = expenses.groupBy { it.category }.mapValues { entry ->
        entry.value.sumOf { it.amount }
    }.toList().sortedByDescending { it.second }

    if (grouped.isEmpty()) {
        Text("No expenses logged", color = Color(0xFF9CA3AF), fontSize = 11.sp)
    } else {
        grouped.take(5).forEach { pair ->
            val (category, amount) = pair
            val percentage = if (totalExpense > 0) ((amount / totalExpense) * 100).toInt() else 0
            val color = getCategoryColor(category)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(color, CircleShape)
                    )
                    Text(
                        text = category,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "${formatCurrencyUah(amount)} ($percentage%)",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp
                )
            }
        }
    }
}

// Helper for day grouping in Timeline
fun formatTransactionDayHeader(timestamp: Long): String {
    val txCal = Calendar.getInstance().apply { timeInMillis = timestamp }
    val nowCal = Calendar.getInstance()

    val isToday = txCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
            txCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)

    nowCal.add(Calendar.DAY_OF_YEAR, -1)
    val isYesterday = txCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
            txCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)

    return when {
        isToday -> "Today"
        isYesterday -> "Yesterday"
        else -> SimpleDateFormat("dd MMMM", Locale.getDefault()).format(Date(timestamp))
    }
}

// ==========================================================
// 6. Timeline / Recent Transactions Component
// ==========================================================
@Composable
fun RecentTransactionsSection(
    transactions: List<WealthTransactionEntity>,
    accounts: List<AccountEntity>,
    onViewAllClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Timeline",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "View All",
                color = Color(0xFF8D6EFD),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onViewAllClick() }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        if (transactions.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
                border = BorderStroke(1.dp, Color(0xFF1D1F30))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No recent transactions.",
                        color = Color(0xFF9CA3AF),
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            val grouped = remember(transactions) {
                transactions.take(10).groupBy { tx ->
                    formatTransactionDayHeader(tx.date)
                }
            }

            grouped.forEach { (dayHeader, txList) ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = dayHeader,
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
                        border = BorderStroke(1.dp, Color(0xFF1D1F30))
                    ) {
                        Column {
                            txList.forEachIndexed { idx, tx ->
                                TransactionListItem(tx = tx, accounts = accounts)
                                if (idx < txList.lastIndex) {
                                    Divider(color = Color(0xFF1D1F30), thickness = 1.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionListItem(tx: WealthTransactionEntity, accounts: List<AccountEntity>) {
    val isIncome = tx.type == "INCOME"
    val isTransfer = tx.type == "TRANSFER"

    val account = accounts.find { it.id == tx.accountId }
    val toAccount = accounts.find { it.id == tx.toAccountId }
    
    val currency = account?.currency ?: "UAH"
    val toCurrency = toAccount?.currency ?: currency

    val amountFormatted = if (isIncome) {
        "+${CurrencyService.format(tx.amount, currency)}"
    } else if (!isTransfer) {
        "-${CurrencyService.format(tx.amount, currency)}"
    } else ""

    val amountColor = if (isIncome) Color(0xFF34C759) else if (isTransfer) Color.White else Color(0xFFFF3B30)

    val catLower = tx.category.lowercase()
    val noteLower = (tx.note ?: "").lowercase()

    val icon: ImageVector = when {
        catLower.contains("salary") || catLower.contains("work") || noteLower.contains("salary") -> Icons.Default.Work
        catLower.contains("coffee") || noteLower.contains("coffee") -> Icons.Default.LocalCafe
        catLower.contains("food") || catLower.contains("dining") || catLower.contains("restaurant") || noteLower.contains("food") -> Icons.Default.Restaurant
        catLower.contains("crypto") || noteLower.contains("crypto") || catLower.contains("bitcoin") -> Icons.Default.CurrencyBitcoin
        catLower.contains("freelance") || noteLower.contains("freelance") -> Icons.Default.Laptop
        catLower.contains("fuel") || catLower.contains("gas") || catLower.contains("transport") -> Icons.Default.LocalGasStation
        catLower.contains("shopping") || catLower.contains("store") -> Icons.Default.ShoppingBag
        isIncome -> Icons.Default.AccountBalanceWallet
        isTransfer -> Icons.Default.SwapHoriz
        else -> Icons.Default.ReceiptLong
    }

    val timeStr = remember(tx.date) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(tx.date))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(amountColor.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = amountColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            val mainTitle = if (isTransfer) "Transfer" else tx.category.ifBlank { "Transaction" }

            Column(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Назва — основний текст транзакції (наприклад, Other, Food, Transfer)
                Text(
                    text = mainTitle,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // Єдиний інформаційний рядок під назвою: (Переказ: Рахунки • Note • Час; Інші: Note • Час або просто Час)
                val infoAnnotatedString = buildAnnotatedString {
                    var hasPrefix = false

                    if (isTransfer) {
                        val transferRoute = "${account?.name ?: "Account"} → ${toAccount?.name ?: "Account"}"
                        withStyle(SpanStyle(color = Color(0xFF9CA3AF), fontWeight = FontWeight.Medium)) {
                            append(transferRoute)
                        }
                        hasPrefix = true
                    }

                    if (!tx.note.isNullOrBlank()) {
                        if (hasPrefix) {
                            withStyle(SpanStyle(color = Color(0xFF4B5563))) {
                                append(" • ")
                            }
                        }
                        withStyle(SpanStyle(color = Color(0xFFD1D5DB), fontWeight = FontWeight.Normal)) {
                            append(tx.note.trim())
                        }
                        hasPrefix = true
                    }

                    if (hasPrefix) {
                        withStyle(SpanStyle(color = Color(0xFF4B5563))) {
                            append(" • ")
                        }
                    }

                    withStyle(SpanStyle(color = Color(0xFF9CA3AF).copy(alpha = 0.75f))) {
                        append(timeStr)
                    }
                }

                Text(
                    text = infoAnnotatedString,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (isTransfer) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "-${CurrencyService.format(tx.amount, currency)}",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "→ +${CurrencyService.format(tx.targetAmount ?: tx.amount, toCurrency)}",
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else {
            Text(
                text = amountFormatted,
                color = amountColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ==========================================================
// BottomSheets & Drawer Panels
// ==========================================================

@Composable
fun NetWorthBreakdownBottomSheet(
    uiState: WealthUiState,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF12131F),
        scrimColor = Color.Black.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Text(
                text = "Net Worth Breakdown",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            // Calculations
            val bankAccountsSum = uiState.accounts.filter { it.type == "BANK" }.sumOf { uiState.convertToUah(it.balance, it.currency) }
            val cryptoSum = uiState.accounts.filter { it.type == "CRYPTO" }.sumOf { uiState.convertToUah(it.balance, it.currency) }
            val investmentSum = uiState.accounts.filter { it.type == "INVESTMENT" }.sumOf { uiState.convertToUah(it.balance, it.currency) }
            val cashSum = uiState.accounts.filter { it.type == "CASH" }.sumOf { uiState.convertToUah(it.balance, it.currency) }
            val goalsSum = uiState.goals.sumOf { it.currentAmount }
            val otherAssetsAccountsSum = uiState.accounts.filter { it.type == "OTHER_ASSET" }.sumOf { uiState.convertToUah(it.balance, it.currency) }
            val otherAssetsSum = otherAssetsAccountsSum + goalsSum

            // Liabilities are stored as negative numbers, so take positive value for breakdown display
            val loansSum = uiState.accounts.filter { it.type == "LOAN" }.sumOf { uiState.convertToUah(-it.balance, it.currency) }
            val creditCardsSum = uiState.accounts.filter { it.type == "CREDIT_CARD" }.sumOf { uiState.convertToUah(-it.balance, it.currency) }
            val debtsSum = uiState.accounts.filter { it.type == "DEBT" }.sumOf { uiState.convertToUah(-it.balance, it.currency) }

            // 1. Assets Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Assets",
                    color = Color(0xFF30D158),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                CategoryBreakdownRow(name = "Bank Accounts", amount = bankAccountsSum)
                CategoryBreakdownRow(name = "Crypto", amount = cryptoSum)
                CategoryBreakdownRow(name = "Investments", amount = investmentSum)
                CategoryBreakdownRow(name = "Cash", amount = cashSum)
                CategoryBreakdownRow(name = "Other Assets", amount = otherAssetsSum)
            }

            Divider(color = Color(0xFF1D1F30), thickness = 1.dp)

            // 2. Liabilities Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Liabilities",
                    color = Color(0xFFFF2D55),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                CategoryBreakdownRow(name = "Loans", amount = loansSum)
                CategoryBreakdownRow(name = "Credit Cards", amount = creditCardsSum)
                CategoryBreakdownRow(name = "Debts", amount = debtsSum)
            }

            Divider(color = Color(0xFF1D1F30), thickness = 1.dp)

            // 3. Totals Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1D1F30).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Assets", color = Color(0xFF9CA3AF), fontSize = 14.sp)
                    Text(formatCurrencyUah(uiState.totalAssets), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Liabilities", color = Color(0xFF9CA3AF), fontSize = 14.sp)
                    Text(formatCurrencyUah(uiState.totalLiabilities), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Divider(color = Color(0xFF2C2C3E), thickness = 1.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Net Worth", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(formatCurrencyUah(uiState.netWorth), color = Color(0xFF8D6EFD), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CategoryBreakdownRow(name: String, amount: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = name, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
        Text(text = formatCurrencyUah(amount), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun AccountBrandIcon(account: AccountEntity, modifier: Modifier = Modifier) {
    val nameLower = account.name.lowercase()
    val type = account.type

    when {
        nameLower.contains("mono") -> {
            Box(
                modifier = modifier
                    .size(40.dp)
                    .background(Color(0xFF1E1E1E), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFF3A3A3C), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🐱", fontSize = 20.sp)
            }
        }
        nameLower.contains("privat") -> {
            Box(
                modifier = modifier
                    .size(40.dp)
                    .background(Color(0xFF2E7D32), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🏦", fontSize = 20.sp)
            }
        }
        nameLower.contains("binance") -> {
            Box(
                modifier = modifier
                    .size(40.dp)
                    .background(Color(0xFFF3BA2F).copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFFF3BA2F).copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🔶", fontSize = 18.sp)
            }
        }
        nameLower.contains("bybit") -> {
            Box(
                modifier = modifier
                    .size(40.dp)
                    .background(Color(0xFFF7A600).copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFFF7A600).copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "⚡", fontSize = 20.sp)
            }
        }
        nameLower.contains("revolut") -> {
            Box(
                modifier = modifier
                    .size(40.dp)
                    .background(Color(0xFF0075FF).copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFF0075FF).copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "💳", fontSize = 18.sp)
            }
        }
        nameLower.contains("interactive") || nameLower.contains("brokers") || nameLower.contains("ibkr") -> {
            Box(
                modifier = modifier
                    .size(40.dp)
                    .background(Color(0xFFD32F2F).copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFFD32F2F).copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "📈", fontSize = 18.sp)
            }
        }
        else -> {
            Box(
                modifier = modifier
                    .size(40.dp)
                    .background(Color(0xFF1D1F30), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                val iconText = account.iconName ?: when (type) {
                    "BANK" -> "🏦"
                    "CRYPTO" -> "🪙"
                    "INVESTMENT" -> "📈"
                    "CASH" -> "💵"
                    "CREDIT_CARD" -> "💳"
                    else -> "💰"
                }
                Text(text = iconText, fontSize = 20.sp)
            }
        }
    }
}

@Composable
fun AccountsOverviewSection(
    uiState: WealthUiState,
    onAccountClick: (AccountEntity) -> Unit,
    onAddAccount: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Accounts",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onAddAccount) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color(0xFF8D6EFD),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Add",
                    color = Color(0xFF8D6EFD),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF1D1F30))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // All Accounts summary row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF161722))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFF8D6EFD).copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color(0xFF8D6EFD),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "All Accounts",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${uiState.accounts.size} accounts",
                                color = Color(0xFF9CA3AF),
                                fontSize = 12.sp
                            )
                        }
                    }
                    Text(
                        text = formatCurrencyUah(uiState.netWorth),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Individual accounts
                uiState.accounts.forEach { acc ->
                    val isUah = acc.currency.equals("UAH", ignoreCase = true) || acc.currency == "₴"
                    val uahEquivalent = if (!isUah) CurrencyService.convertToUah(acc.balance, acc.currency) else null

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onAccountClick(acc) }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AccountBrandIcon(account = acc)
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = acc.name,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    val currObj = SupportedCurrency.fromCodeOrSymbol(acc.currency)
                                    Text(
                                        text = currObj.code,
                                        color = Color(0xFF9CA3AF),
                                        fontSize = 11.sp
                                    )
                                }
                                val typeLabel = when (acc.type) {
                                    "BANK" -> "Bank Account"
                                    "CRYPTO" -> "Crypto Exchange"
                                    "INVESTMENT" -> "Investment"
                                    "CASH" -> "Cash"
                                    "OTHER_ASSET" -> "Asset"
                                    "CREDIT_CARD" -> "Credit Card"
                                    "LOAN" -> "Loan"
                                    "DEBT" -> "Debt"
                                    else -> acc.type
                                }
                                Text(
                                    text = typeLabel,
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatCurrencyCustom(acc.balance, acc.currency),
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (uahEquivalent != null) {
                                Text(
                                    text = "≈ ${formatCurrencyUah(uahEquivalent)}",
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountsBottomSheet(
    uiState: WealthUiState,
    onDismiss: () -> Unit,
    onAddAccount: () -> Unit,
    onAccountClick: (AccountEntity) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF12131F),
        scrimColor = Color.Black.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Accounts",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }

            if (uiState.accounts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No accounts logged yet.", color = Color(0xFF9CA3AF), fontSize = 14.sp)
                }
                
                Divider(color = Color(0xFF1D1F30), thickness = 1.dp)

                // Add Account row if empty
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onDismiss()
                            onAddAccount()
                        }
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = Color(0xFF8D6EFD),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add Account",
                        color = Color(0xFF8D6EFD),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    uiState.accounts.forEachIndexed { index, acc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onDismiss()
                                    onAccountClick(acc)
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AccountBrandIcon(account = acc)
                                Column {
                                    Text(
                                        text = acc.name,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    val typeLabel = when (acc.type) {
                                        "BANK" -> "Bank"
                                        "CRYPTO" -> "Crypto Exchange"
                                        "INVESTMENT" -> "Investment"
                                        "CASH" -> "Cash"
                                        "OTHER_ASSET" -> "Other Asset"
                                        "CREDIT_CARD" -> "Credit Card"
                                        "LOAN" -> "Loan"
                                        "DEBT" -> "Debt"
                                        else -> acc.type
                                    }
                                    Text(
                                        text = typeLabel,
                                        color = Color(0xFF9CA3AF),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Text(
                                text = formatCurrencyCustom(acc.balance, acc.currency),
                                color = if (acc.balance >= 0) Color.White else Color(0xFFFF2D55),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (index < uiState.accounts.lastIndex) {
                            Divider(color = Color(0xFF1D1F30), thickness = 1.dp, modifier = Modifier.padding(horizontal = 8.dp))
                        }
                    }

                    Divider(color = Color(0xFF1D1F30), thickness = 1.dp, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))

                    // ➕ Add Account as the recommended last item in list
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onDismiss()
                                onAddAccount()
                            }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color(0xFF8D6EFD),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add Account",
                            color = Color(0xFF8D6EFD),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AccountActionsBottomSheet(
    account: AccountEntity,
    onDismiss: () -> Unit,
    onViewDetails: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF12131F),
        scrimColor = Color.Black.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Account name and icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color(0xFF1D1F30), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = account.iconName ?: "🏦", fontSize = 22.sp)
                }
                Column {
                    Text(
                        text = account.name,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatCurrencyCustom(account.balance, account.currency),
                        color = if (account.balance >= 0) Color.White else Color(0xFFFF2D55),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Divider(color = Color(0xFF1D1F30), thickness = 1.dp)

            // Action: View Details
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        onDismiss()
                        onViewDetails()
                    }
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "View Details",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Action: Edit Account
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        onDismiss()
                        onEdit()
                    }
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Edit Account",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Action: Delete Account
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        onDismiss()
                        onDelete()
                    }
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = Color(0xFFFF2D55),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Delete Account",
                    color = Color(0xFFFF2D55),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AccountDetailsBottomSheet(
    account: AccountEntity,
    transactions: List<WealthTransactionEntity>,
    allAccounts: List<AccountEntity>,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF12131F),
        scrimColor = Color.Black.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Account Details",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }

            // Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1D1F30)),
                border = BorderStroke(1.dp, Color(0xFF2D3047))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color(0xFF12131F), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = account.iconName ?: "🏦", fontSize = 22.sp)
                        }
                        Column {
                            Text(
                                text = account.name,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            val typeLabel = when (account.type) {
                                "BANK" -> "Bank Account"
                                "CRYPTO" -> "Crypto Exchange"
                                "INVESTMENT" -> "Investment"
                                "CASH" -> "Cash"
                                "OTHER_ASSET" -> "Other Asset"
                                "CREDIT_CARD" -> "Credit Card"
                                "LOAN" -> "Loan"
                                "DEBT" -> "Debt"
                                else -> account.type
                            }
                            Text(
                                text = typeLabel,
                                color = Color(0xFF9CA3AF),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Divider(color = Color(0xFF12131F), thickness = 1.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Current Balance", color = Color(0xFF9CA3AF), fontSize = 11.sp)
                            Text(
                                text = formatCurrencyCustom(account.balance, account.currency),
                                color = if (account.balance >= 0) Color.White else Color(0xFFFF2D55),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Initial Balance", color = Color(0xFF9CA3AF), fontSize = 11.sp)
                            Text(
                                text = formatCurrencyCustom(account.initialBalance, account.currency),
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Transactions Title
            Text(
                text = "Transaction History",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            val accountTransactions = transactions.filter { it.accountId == account.id }
            if (accountTransactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No transactions found for this account.",
                        color = Color(0xFF9CA3AF),
                        fontSize = 13.sp
                    )
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
                    border = BorderStroke(1.dp, Color(0xFF1D1F30))
                ) {
                    Column {
                        accountTransactions.forEachIndexed { idx, tx ->
                            TransactionListItem(tx = tx, accounts = allAccounts)
                            if (idx < accountTransactions.size - 1) {
                                Divider(color = Color(0xFF1D1F30), thickness = 1.dp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun WealthLevelCard(
    wealthLevel: Int,
    wealthXp: Int,
    wealthXpNextLevel: Int,
    financialRank: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF1D1F30), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF8D6EFD), Color(0xFF6366F1))
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MilitaryTech,
                            contentDescription = "Rank Medal",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Wealth Level $wealthLevel",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = Color(0xFF8D6EFD).copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, Color(0xFF8D6EFD).copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "Rank $financialRank",
                                    color = Color(0xFF8D6EFD),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Financial Master Progress",
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp
                        )
                    }
                }

                Text(
                    text = "$wealthXp / $wealthXpNextLevel XP",
                    color = Color(0xFF8D6EFD),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // XP Progress Bar
            val progress = (wealthXp.toFloat() / wealthXpNextLevel.toFloat()).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(Color(0xFF0F1017), RoundedCornerShape(4.dp))
                    .clip(RoundedCornerShape(4.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF8D6EFD), Color(0xFF00F0FF))
                            ),
                            RoundedCornerShape(4.dp)
                        )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllTransactionsBottomSheet(
    transactions: List<WealthTransactionEntity>,
    accounts: List<AccountEntity>,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF12131F),
        scrimColor = Color.Black.copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF8D6EFD).copy(alpha = 0.18f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = Color(0xFF8D6EFD),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "All Transactions",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }

            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No transactions recorded yet.",
                        color = Color(0xFF9CA3AF),
                        fontSize = 14.sp
                    )
                }
            } else {
                val grouped = remember(transactions) {
                    transactions.groupBy { tx ->
                        formatTransactionDayHeader(tx.date)
                    }
                }

                grouped.forEach { (dayHeader, txList) ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = dayHeader,
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF161726)),
                            border = BorderStroke(1.dp, Color(0xFF1D1F30))
                        ) {
                            Column {
                                txList.forEachIndexed { idx, tx ->
                                    TransactionListItem(tx = tx, accounts = accounts)
                                    if (idx < txList.lastIndex) {
                                        Divider(color = Color(0xFF1D1F30), thickness = 1.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

