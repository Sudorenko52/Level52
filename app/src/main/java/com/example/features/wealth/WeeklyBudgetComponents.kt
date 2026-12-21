package com.example.features.wealth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.database.WeeklyBudgetEntity
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import java.util.Locale

/**
 * Format currency amount with space separators: e.g. 1 250 or 2 000
 */
fun formatBudgetAmount(amount: Double): String {
    return if (amount % 1.0 == 0.0) {
        String.format(Locale.US, "%,d", amount.toLong()).replace(',', ' ')
    } else {
        String.format(Locale.US, "%,.2f", amount).replace(',', ' ')
    }
}

/**
 * Weekly Budget Section displayed on the Wealth screen.
 */
@Composable
fun WeeklyBudgetSection(
    weeklyBudget: WeeklyBudgetSummary,
    budgetHistory: List<WeeklyBudgetHistoryItem>,
    onCreateBudget: () -> Unit,
    onEditBudget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    var isHistoryExpanded by remember { mutableStateOf(true) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section Container Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .border(
                    BorderStroke(
                        1.2.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF6D28D9).copy(alpha = 0.5f),
                                Color(0xFF26203D)
                            )
                        )
                    ),
                    RoundedCornerShape(22.dp)
                ),
            color = Color(0xFF131124),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Glowing Wallet Icon
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF06B6D4), Color(0xFF3B82F6))
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isUk) "Тижневий бюджет" else "Weekly Budget",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = weeklyBudget.weekLabel.ifBlank {
                                    WeekUtils.formatWeekRange(
                                        WeekUtils.getWeekBounds().first,
                                        WeekUtils.getWeekBounds().second
                                    )
                                },
                                color = Color(0xFFA78BFA),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    if (weeklyBudget.hasBudget) {
                        // Quick Edit Icon Button
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onEditBudget),
                            color = Color(0xFF221A3B),
                            border = BorderStroke(1.dp, Color(0xFF3D325E)),
                            shape = CircleShape
                        ) {
                            Box(
                                modifier = Modifier.padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Budget",
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                if (weeklyBudget.hasBudget) {
                    // --- Active Budget View ---

                    // Main display numbers & percentage
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isUk) "Витрачено / Ліміт" else "Spent / Budget",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp
                            )
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${formatBudgetAmount(weeklyBudget.spentAmount)} / ${formatBudgetAmount(weeklyBudget.budgetAmount)}",
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-0.5).sp
                                )
                                Text(
                                    text = weeklyBudget.currency,
                                    color = Color(0xFFA78BFA),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Percentage Pill
                        val badgeColor = if (weeklyBudget.isOverBudget) Color(0xFFEF4444) else Color(0xFF38BDF8)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = badgeColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = if (weeklyBudget.isOverBudget) "+${weeklyBudget.progressPercent}%" else "${weeklyBudget.progressPercent}%",
                                color = badgeColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Large Animated Progress Bar
                    val animatedProgress by animateFloatAsState(
                        targetValue = if (weeklyBudget.budgetAmount > 0) {
                            (weeklyBudget.spentAmount / weeklyBudget.budgetAmount).toFloat().coerceIn(0f, 1f)
                        } else 0f,
                        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
                        label = "budget_progress"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFF221B3A))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedProgress)
                                .background(
                                    if (weeklyBudget.isOverBudget) {
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFFEF4444), Color(0xFFF87171))
                                        )
                                    } else {
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF06B6D4), Color(0xFF38BDF8), Color(0xFF818CF8))
                                        )
                                    }
                                )
                        )
                    }

                    // Warning banner if over budget
                    if (weeklyBudget.isOverBudget) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFEF4444).copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "+${formatBudgetAmount(weeklyBudget.overBudgetAmount)} ${weeklyBudget.currency} over budget",
                                        color = Color(0xFFFCA5A5),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isUk) "Витрати перевищили ліміт на цей тиждень. Додавання витрат не блокується."
                                        else "Spending has exceeded your weekly budget. Expenses are still tracked normally.",
                                        color = Color(0xFFFECACA).copy(alpha = 0.8f),
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }

                    // 3 Metric Cards: Spent, Remaining, Limit
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Spent Card
                        BudgetMetricCard(
                            label = if (isUk) "Витрачено" else "Spent",
                            value = "${formatBudgetAmount(weeklyBudget.spentAmount)} ${weeklyBudget.currency}",
                            icon = Icons.Default.TrendingDown,
                            accentColor = if (weeklyBudget.isOverBudget) Color(0xFFF87171) else Color(0xFF38BDF8),
                            modifier = Modifier.weight(1f)
                        )

                        // Remaining Card
                        BudgetMetricCard(
                            label = if (isUk) "Залишок" else "Remaining",
                            value = if (weeklyBudget.isOverBudget) "0 ${weeklyBudget.currency}"
                            else "${formatBudgetAmount(weeklyBudget.remainingAmount)} ${weeklyBudget.currency}",
                            icon = Icons.Default.Savings,
                            accentColor = if (weeklyBudget.isOverBudget) Color(0xFF94A3B8) else Color(0xFF34D399),
                            modifier = Modifier.weight(1f)
                        )

                        // Limit Card
                        BudgetMetricCard(
                            label = if (isUk) "Бюджет" else "Budget",
                            value = "${formatBudgetAmount(weeklyBudget.budgetAmount)} ${weeklyBudget.currency}",
                            icon = Icons.Default.AccountBalanceWallet,
                            accentColor = Color(0xFFA78BFA),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Edit Budget Action Button
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onEditBudget),
                        color = Color(0xFF1E1736),
                        border = BorderStroke(1.dp, Color(0xFF3B2D62)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = Color(0xFF818CF8),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isUk) "Редагувати бюджет" else "Edit Budget",
                                color = Color.White,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                } else {
                    // --- No Budget for Current Week View ---
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isUk) "Встановіть ліміт витрат на цей тиждень" else "Set your weekly spending limit",
                            color = Color(0xFF94A3B8),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium
                        )

                        // Current week period tag
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF1E1736),
                            border = BorderStroke(1.dp, Color(0xFF352759))
                        ) {
                            Text(
                                text = weeklyBudget.weekLabel.ifBlank {
                                    WeekUtils.formatWeekRange(
                                        WeekUtils.getWeekBounds().first,
                                        WeekUtils.getWeekBounds().second
                                    )
                                },
                                color = Color(0xFFA78BFA),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // + Create Budget Button
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onCreateBudget),
                            color = Color.Transparent,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF8D6EFD), Color(0xFF06B6D4))
                                        )
                                    )
                                    .padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isUk) "+ Створити бюджет" else "+ Create Budget",
                                        color = Color.White,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Budget History Section ---
        if (budgetHistory.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(BorderStroke(1.dp, Color(0xFF221C38)), RoundedCornerShape(18.dp)),
                color = Color(0xFF100E1D),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // History Title & Collapse toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isHistoryExpanded = !isHistoryExpanded },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = Color(0xFF8D6EFD),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isUk) "Історія бюджетів" else "Budget History",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF251E3C)
                            ) {
                                Text(
                                    text = "${budgetHistory.size}",
                                    color = Color(0xFFA78BFA),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Icon(
                            imageVector = if (isHistoryExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // History Items List
                    AnimatedVisibility(visible = isHistoryExpanded) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            budgetHistory.forEach { item ->
                                BudgetHistoryRowItem(item = item)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Metric card item inside Weekly Budget
 */
@Composable
private fun BudgetMetricCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF171328),
        border = BorderStroke(1.dp, Color(0xFF271F42))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = label,
                    color = Color(0xFF94A3B8),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                color = Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

/**
 * Single historical week item in Budget History
 */
@Composable
private fun BudgetHistoryRowItem(item: WeeklyBudgetHistoryItem) {
    val progressFraction = if (item.budgetAmount > 0) {
        (item.spentAmount / item.budgetAmount).toFloat().coerceIn(0f, 1f)
    } else 0f
    val badgeColor = if (item.isOverBudget) Color(0xFFEF4444) else Color(0xFF38BDF8)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF161228),
        border = BorderStroke(1.dp, Color(0xFF251E3C))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.weekLabel,
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${formatBudgetAmount(item.spentAmount)} / ${formatBudgetAmount(item.budgetAmount)} ${item.currency}",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Percentage Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = if (item.isOverBudget) "+${item.progressPercent}%" else "${item.progressPercent}%",
                        color = badgeColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Mini progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF231B39))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progressFraction)
                        .background(
                            if (item.isOverBudget) {
                                Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFFF87171)))
                            } else {
                                Brush.horizontalGradient(listOf(Color(0xFF06B6D4), Color(0xFF818CF8)))
                            }
                        )
                )
            }
        }
    }
}

/**
 * Modal Dialog to Create or Edit Weekly Budget
 */
@Composable
fun WeeklyBudgetModal(
    isEditing: Boolean,
    initialAmount: Double? = null,
    currentWeekLabel: String,
    currency: String,
    onDismiss: () -> Unit,
    onSave: (amount: Double) -> Unit
) {
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    var amountText by remember {
        mutableStateOf(
            if (initialAmount != null && initialAmount > 0) {
                if (initialAmount % 1.0 == 0.0) initialAmount.toLong().toString() else initialAmount.toString()
            } else "2000"
        )
    }

    val quickPresets = listOf(1000, 2000, 3000, 5000)

    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = if (isEditing) {
            if (isUk) "Редагувати бюджет" else "Edit Weekly Budget"
        } else {
            if (isUk) "Тижневий бюджет" else "Weekly Budget"
        },
        subtitle = if (isUk) "Встановіть ліміт витрат на поточний тиждень" else "Set your weekly spending limit",
        icon = Icons.Default.AccountBalanceWallet,
        iconGradient = listOf(Color(0xFF8D6EFD), Color(0xFF06B6D4)),
        actions = {
            LevelUpCancelButton(
                text = if (isUk) "Скасувати" else "Cancel",
                onClick = onDismiss
            )
            LevelUpPrimaryButton(
                text = if (isEditing) {
                    if (isUk) "Зберегти" else "Update Budget"
                } else {
                    if (isUk) "+ Створити" else "+ Create Budget"
                },
                enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0,
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0) {
                        onSave(amt)
                    }
                }
            )
        }
    ) {
        // Week Indicator Card (Automatic display, no manual date picking)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF161226),
            border = BorderStroke(1.dp, Color(0xFF2E244E))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color(0xFF8D6EFD).copy(alpha = 0.18f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = Color(0xFFA78BFA),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isUk) "Поточний тиждень" else "Current Week",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                        Text(
                            text = currentWeekLabel.ifBlank {
                                WeekUtils.formatWeekRange(
                                    WeekUtils.getWeekBounds().first,
                                    WeekUtils.getWeekBounds().second
                                )
                            },
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF221A3B)
                ) {
                    Text(
                        text = if (isUk) "Авто" else "Auto",
                        color = Color(0xFF38BDF8),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Amount Input Field Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(BorderStroke(1.2.dp, Color(0xFF8D6EFD)), RoundedCornerShape(16.dp)),
            color = Color(0xFF131422),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isUk) "Сума бюджету" else "Budget Amount",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BasicTextField(
                        value = amountText,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() || it == '.' }) {
                                amountText = input
                            }
                        },
                        modifier = Modifier.weight(1f),
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        singleLine = true,
                        cursorBrush = SolidColor(Color(0xFF8D6EFD))
                    )

                    // Currency Tag
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF20173B),
                        border = BorderStroke(1.dp, Color(0xFF3C2C64))
                    ) {
                        Text(
                            text = currency,
                            color = Color(0xFFA78BFA),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Quick Preset Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPresets.forEach { preset ->
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { amountText = preset.toString() },
                    shape = RoundedCornerShape(10.dp),
                    color = if (amountText == preset.toString()) Color(0xFF8D6EFD).copy(alpha = 0.25f) else Color(0xFF161326),
                    border = BorderStroke(
                        1.dp,
                        if (amountText == preset.toString()) Color(0xFF8D6EFD) else Color(0xFF2A2248)
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$preset",
                            color = if (amountText == preset.toString()) Color.White else Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
