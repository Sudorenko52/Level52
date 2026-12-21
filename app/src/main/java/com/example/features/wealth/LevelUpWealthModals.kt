package com.example.features.wealth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.database.AccountEntity
import com.example.database.SavingsGoalEntity
import com.example.services.CurrencyService
import com.example.services.SupportedCurrency
import com.example.localization.LocalStrings
import com.example.localization.LocalAppLanguage
import com.example.localization.AppLanguage
import java.util.Locale

// ============================================================================
// Core LevelUP Modal Container & UI Components
// ============================================================================

/**
 * Main LevelUP System Modal Container that wraps all financial dialogs.
 * Features:
 * - 65% dark scrim with tap-to-dismiss
 * - Floating System Panel card (max 440dp width)
 * - Deep dark background with subtle purple glow & border
 * - Top diamond jewel and cyber panel accents
 * - Header with themed icon badge, title, subtitle, close button
 * - Action buttons row at the bottom
 */
@Composable
fun LevelUpModalDialog(
    onDismissRequest: () -> Unit,
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconGradient: List<Color> = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
    iconTintColor: Color = Color.White,
    dismissOnBackdrop: Boolean = true,
    actions: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = dismissOnBackdrop
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.68f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (dismissOnBackdrop) onDismissRequest()
                },
            contentAlignment = Alignment.Center
        ) {
            // Modal Panel Container Card
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 440.dp)
                    .padding(vertical = 20.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* prevent backdrop clicks */ }
            ) {
                // Subtle purple outer glow layer
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(2.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0x308D6EFD), Color.Transparent),
                                radius = 600f
                            )
                        )
                )

                // Main card surface
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .border(
                            border = BorderStroke(
                                width = 1.2.dp,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF5B3BAF),
                                        Color(0xFF2A234A),
                                        Color(0xFF3F2B7B)
                                    )
                                )
                            ),
                            shape = RoundedCornerShape(26.dp)
                        ),
                    color = Color(0xFF0F101A),
                    shape = RoundedCornerShape(26.dp),
                    tonalElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // --- Modal Header ---
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                // Themed Icon Badge
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(iconGradient)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = Color.White.copy(alpha = 0.25f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = iconTintColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = title,
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.2.sp
                                    )
                                    if (!subtitle.isNullOrBlank()) {
                                        Text(
                                            text = subtitle,
                                            color = Color(0xFF9CA3AF),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Normal
                                        )
                                    }
                                }
                            }

                            // Close 'X' Button
                            IconButton(
                                onClick = onDismissRequest,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1B1C2C))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color(0xFF9CA3AF),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // --- Main Body Content (Scrollable if height exceeds) ---
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(weight = 1f, fill = false)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            content()
                        }

                        // --- Actions Footer ---
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            actions()
                        }
                    }
                }

                // Top center diamond accent jewel (LevelUP system signature)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-4).dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD8B4FE))
                        .border(1.dp, Color(0xFF8B5CF6), CircleShape)
                )
            }
        }
    }
}

// ============================================================================
// LevelUP Form Input Cards
// ============================================================================

/**
 * LevelUP Amount Input Card with top label, large amount text, active glow on focus,
 * and currency badge/dropdown on the right side.
 */
@Composable
fun LevelUpAmountInputCard(
    label: String = "Amount",
    amountText: String,
    onAmountChange: (String) -> Unit,
    currencyCode: String,
    onCurrencyClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    placeholder: String = "0"
) {
    var isFocused by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (isFocused) 1.5.dp else 1.dp,
                color = if (isFocused) Color(0xFF8D6EFD) else Color(0xFF23253A),
                shape = RoundedCornerShape(16.dp)
            ),
        color = Color(0xFF131422),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Small top label
            Text(
                text = label,
                color = Color(0xFF9CA3AF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Large numeric text field
                BasicTextField(
                    value = amountText,
                    onValueChange = { input ->
                        // Allow digits, single decimal point or comma
                        val filtered = input.replace(',', '.')
                        if (filtered.isEmpty() || filtered.matches(Regex("^\\d*\\.?\\d*$"))) {
                            onAmountChange(filtered)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { isFocused = it.isFocused },
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(Color(0xFF8D6EFD)),
                    decorationBox = { innerTextField ->
                        if (amountText.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = Color(0xFF4B5563),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        innerTextField()
                    }
                )

                // Currency Badge / Selector Pill
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .then(
                            if (onCurrencyClick != null) {
                                Modifier.clickable { onCurrencyClick() }
                            } else Modifier
                        ),
                    color = Color(0xFF1E2035),
                    border = BorderStroke(1.dp, Color(0xFF323654)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = currencyCode,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (onCurrencyClick != null) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Select Currency",
                                tint = Color(0xFF9CA3AF),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * LevelUP Generic Input Field Card (for notes, names, text).
 */
@Composable
fun LevelUpInputCard(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true
) {
    var isFocused by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (isFocused) 1.5.dp else 1.dp,
                color = if (isFocused) Color(0xFF8D6EFD) else Color(0xFF23253A),
                shape = RoundedCornerShape(16.dp)
            ),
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
                text = label,
                color = Color(0xFF9CA3AF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused },
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = keyboardType,
                    imeAction = ImeAction.Done
                ),
                singleLine = singleLine,
                cursorBrush = SolidColor(Color(0xFF8D6EFD)),
                decorationBox = { innerTextField ->
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            color = Color(0xFF4B5563),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}

/**
 * LevelUP Selectable Card (used for Category, Account, From/To selector fields).
 */
@Composable
fun LevelUpSelectableCard(
    label: String,
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconEmoji: String? = null,
    iconBackgroundColor: Color = Color(0xFF1E2035),
    iconTintColor: Color = Color(0xFF8D6EFD),
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = Color(0xFF23253A),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() },
        color = Color(0xFF131422),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Icon Container
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBackgroundColor),
                contentAlignment = Alignment.Center
            ) {
                if (iconEmoji != null) {
                    Text(text = iconEmoji, fontSize = 18.sp)
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTintColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Text Info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = label,
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = Color(0xFF8D6EFD).copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Right Chevron
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF6B7280),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ============================================================================
// Buttons
// ============================================================================

@Composable
fun LevelUpPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isDanger: Boolean = false,
    gradientColors: List<Color> = if (isDanger) {
        listOf(Color(0xFFEF4444), Color(0xFFDC2626))
    } else {
        listOf(Color(0xFF7C3AED), Color(0xFF6366F1))
    }
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .then(
                if (enabled) {
                    Modifier
                        .background(Brush.horizontalGradient(gradientColors))
                        .clickable { onClick() }
                } else {
                    Modifier.background(Color(0xFF2A2B3D))
                }
            ),
        color = Color.Transparent,
        shape = RoundedCornerShape(14.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 22.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (enabled) Color.White else Color(0xFF6B7280),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp
            )
        }
    }
}

@Composable
fun LevelUpCancelButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = "Cancel"
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.padding(end = 4.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF9CA3AF))
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// ============================================================================
// 1. Add Transaction Modal (Income & Expense)
// ============================================================================

@Composable
fun AddTransactionModal(
    isIncome: Boolean,
    accounts: List<AccountEntity>,
    onDismiss: () -> Unit,
    onSave: (amount: Double, category: String, note: String, accountId: String) -> Unit
) {
    val s = LocalStrings.current
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    var amountStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedAccount by remember { mutableStateOf(accounts.firstOrNull()) }

    // Categories list with themed icons & colors
    val incomeCategories = listOf(
        CategoryItem(if (isUk) "Зарплата" else "Salary", Icons.Default.Work, "💼", Color(0xFF10B981)),
        CategoryItem(if (isUk) "Фриланс" else "Freelance", Icons.Default.Laptop, "💻", Color(0xFF3B82F6)),
        CategoryItem(if (isUk) "Інвестиції" else "Investments", Icons.Default.TrendingUp, "📈", Color(0xFF8B5CF6)),
        CategoryItem(if (isUk) "Подарунки" else "Gifts", Icons.Default.CardGiftcard, "🎁", Color(0xFFEC4899)),
        CategoryItem(if (isUk) "Інше" else "Other", Icons.Default.MoreHoriz, "✨", Color(0xFF6B7280))
    )

    val expenseCategories = listOf(
        CategoryItem(if (isUk) "Їжа" else "Food", Icons.Default.Restaurant, "🍴", Color(0xFFEF4444)),
        CategoryItem(if (isUk) "Покупки" else "Shopping", Icons.Default.ShoppingBag, "🛍️", Color(0xFFF59E0B)),
        CategoryItem(if (isUk) "Транспорт" else "Transport", Icons.Default.DirectionsCar, "🚗", Color(0xFF3B82F6)),
        CategoryItem(if (isUk) "Розваги" else "Entertainment", Icons.Default.SportsEsports, "🎮", Color(0xFF8B5CF6)),
        CategoryItem(if (isUk) "Освіта" else "Education", Icons.Default.School, "📚", Color(0xFF10B981)),
        CategoryItem(if (isUk) "Спорт" else "Sport", Icons.Default.FitnessCenter, "🏋️", Color(0xFF06B6D4)),
        CategoryItem(if (isUk) "Рахунки" else "Bills", Icons.Default.Receipt, "🧾", Color(0xFFF97316)),
        CategoryItem(if (isUk) "Інше" else "Other", Icons.Default.MoreHoriz, "📦", Color(0xFF6B7280))
    )

    val categories = if (isIncome) incomeCategories else expenseCategories
    var selectedCategory by remember { mutableStateOf(categories[0]) }

    var showCategorySelector by remember { mutableStateOf(false) }
    var showAccountSelector by remember { mutableStateOf(false) }

    // Automatic Currency Sync based on selected account (Req #8 & #9)
    val accountCurrency = selectedAccount?.currency?.let {
        SupportedCurrency.fromCodeOrSymbol(it).code
    } ?: "UAH"

    val isFormValid = (amountStr.toDoubleOrNull() ?: 0.0) > 0 && selectedAccount != null

    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = if (isIncome) s.addIncome else s.addExpense,
        subtitle = if (isIncome) (if (isUk) "Поповнення вашого рахунку" else "Add money to your account") else (if (isUk) "Відстежуйте свої витрати" else "Track your spending"),
        icon = if (isIncome) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
        iconGradient = if (isIncome) {
            listOf(Color(0xFF10B981), Color(0xFF059669))
        } else {
            listOf(Color(0xFFEF4444), Color(0xFFDC2626))
        },
        actions = {
            LevelUpCancelButton(onClick = onDismiss, text = s.cancel)
            Spacer(modifier = Modifier.width(8.dp))
            LevelUpPrimaryButton(
                text = if (isIncome) (if (isUk) "Зберегти дохід" else "Save Income") else (if (isUk) "Зберегти витрату" else "Save Expense"),
                enabled = isFormValid,
                onClick = {
                    val amount = amountStr.toDoubleOrNull() ?: 0.0
                    val accId = selectedAccount?.id ?: ""
                    onSave(amount, selectedCategory.name, note, accId)
                }
            )
        }
    ) {
        // 1. Amount Input Card
        LevelUpAmountInputCard(
            label = s.amount,
            amountText = amountStr,
            onAmountChange = { amountStr = it },
            currencyCode = accountCurrency,
            onCurrencyClick = if (accounts.size > 1) { { showAccountSelector = true } } else null
        )

        // 2. Category Selectable Card
        LevelUpSelectableCard(
            label = s.categoryLabel,
            title = selectedCategory.name,
            icon = selectedCategory.icon,
            iconEmoji = selectedCategory.emoji,
            iconBackgroundColor = selectedCategory.color.copy(alpha = 0.2f),
            iconTintColor = selectedCategory.color,
            onClick = { showCategorySelector = true }
        )

        // 3. Account Selectable Card
        LevelUpSelectableCard(
            label = s.accounts,
            title = selectedAccount?.let { "${it.name} (${SupportedCurrency.fromCodeOrSymbol(it.currency).code})" } ?: (if (isUk) "Оберіть рахунок" else "Select Account"),
            subtitle = selectedAccount?.let {
                val curr = SupportedCurrency.fromCodeOrSymbol(it.currency)
                "${if (isUk) "Баланс" else "Balance"}: ${CurrencyService.format(it.balance, curr.code)}"
            },
            iconEmoji = selectedAccount?.iconName ?: "💳",
            iconBackgroundColor = Color(0xFF262142),
            iconTintColor = Color(0xFF8D6EFD),
            onClick = { showAccountSelector = true }
        )

        // 4. Note Input Card (Optional) - Additional description for transaction
        val isOtherCategory = selectedCategory.name.equals("Other", ignoreCase = true) || selectedCategory.name.equals("Інше", ignoreCase = true)
        LevelUpInputCard(
            label = if (isOtherCategory) (if (isUk) "Опис / Примітка (необов'язково)" else "Description / Note (Optional)") else (if (isUk) "Примітка (необов'язково)" else "Note (Optional)"),
            value = note,
            onValueChange = { note = it },
            placeholder = if (isOtherCategory) (if (isUk) "напр., квитки в кіно, подарунок..." else "e.g. Cinema tickets, gift, repair...") else (if (isUk) "Введіть примітку..." else "Enter note...")
        )
    }

    // Sub-selector Dialogs in matching LevelUP style
    if (showCategorySelector) {
        CategorySelectorModal(
            categories = categories,
            selectedCategory = selectedCategory,
            onSelect = {
                selectedCategory = it
                showCategorySelector = false
            },
            onDismiss = { showCategorySelector = false }
        )
    }

    if (showAccountSelector && accounts.isNotEmpty()) {
        AccountSelectorModal(
            accounts = accounts,
            selectedAccount = selectedAccount,
            onSelect = {
                selectedAccount = it
                showAccountSelector = false
            },
            onDismiss = { showAccountSelector = false }
        )
    }
}

// ============================================================================
// 2. Make Transfer Modal
// ============================================================================

@Composable
fun TransferModal(
    accounts: List<AccountEntity>,
    onDismiss: () -> Unit,
    onSave: (fromAccountId: String, toAccountId: String, amount: Double) -> Unit
) {
    val s = LocalStrings.current
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    var amountStr by remember { mutableStateOf("") }
    var fromAccount by remember { mutableStateOf(accounts.firstOrNull()) }
    var toAccount by remember {
        mutableStateOf(
            accounts.getOrNull(1) ?: accounts.firstOrNull()
        )
    }

    var showFromSelector by remember { mutableStateOf(false) }
    var showToSelector by remember { mutableStateOf(false) }

    val fromCurrency = fromAccount?.currency?.let {
        SupportedCurrency.fromCodeOrSymbol(it).code
    } ?: "UAH"

    val toCurrency = toAccount?.currency?.let {
        SupportedCurrency.fromCodeOrSymbol(it).code
    } ?: "UAH"

    val amount = amountStr.toDoubleOrNull() ?: 0.0
    val isFormValid = amount > 0 && fromAccount != null && toAccount != null && fromAccount?.id != toAccount?.id

    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = s.transfer,
        subtitle = if (isUk) "Переказ грошей між рахунками" else "Move money between accounts",
        icon = Icons.Default.SwapHoriz,
        iconGradient = listOf(Color(0xFF06B6D4), Color(0xFF8B5CF6)),
        actions = {
            LevelUpCancelButton(onClick = onDismiss, text = s.cancel)
            Spacer(modifier = Modifier.width(8.dp))
            LevelUpPrimaryButton(
                text = s.transfer,
                enabled = isFormValid,
                onClick = {
                    val fromId = fromAccount?.id ?: ""
                    val toId = toAccount?.id ?: ""
                    if (fromId.isNotEmpty() && toId.isNotEmpty()) {
                        onSave(fromId, toId, amount)
                    }
                }
            )
        }
    ) {
        // 1. Transfer Amount Input
        LevelUpAmountInputCard(
            label = s.amount,
            amountText = amountStr,
            onAmountChange = { amountStr = it },
            currencyCode = fromCurrency
        )

        // 2. "From" Account Card
        LevelUpSelectableCard(
            label = s.fromAccount,
            title = fromAccount?.let { "${it.name} (${SupportedCurrency.fromCodeOrSymbol(it.currency).code})" } ?: (if (isUk) "Оберіть джерело" else "Select Source"),
            subtitle = fromAccount?.let {
                val curr = SupportedCurrency.fromCodeOrSymbol(it.currency)
                "${if (isUk) "Баланс" else "Balance"}: ${CurrencyService.format(it.balance, curr.code)}"
            },
            iconEmoji = fromAccount?.iconName ?: "💳",
            iconBackgroundColor = Color(0xFF262142),
            iconTintColor = Color(0xFF8D6EFD),
            onClick = { showFromSelector = true }
        )

        // 3. Central Transfer Arrow with Dotted Line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            contentAlignment = Alignment.Center
        ) {
            // Dotted vertical line
            Canvas(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(2.dp)
            ) {
                val pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                drawLine(
                    color = Color(0xFF4A3B7E),
                    start = Offset(0f, 0f),
                    end = Offset(0f, size.height),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = pathEffect
                )
            }

            // Center Circular Purple Badge
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF7C3AED))
                    .border(1.5.dp, Color(0xFF9F75FF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDownward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // 4. "To" Account Card
        LevelUpSelectableCard(
            label = s.toAccount,
            title = toAccount?.let { "${it.name} (${SupportedCurrency.fromCodeOrSymbol(it.currency).code})" } ?: (if (isUk) "Оберіть призначення" else "Select Destination"),
            subtitle = toAccount?.let {
                val curr = SupportedCurrency.fromCodeOrSymbol(it.currency)
                "${if (isUk) "Баланс" else "Balance"}: ${CurrencyService.format(it.balance, curr.code)}"
            },
            iconEmoji = toAccount?.iconName ?: "💳",
            iconBackgroundColor = Color(0xFF262142),
            iconTintColor = Color(0xFF8D6EFD),
            onClick = { showToSelector = true }
        )

        // 5. Multi-Currency Conversion Info Hint if currencies differ
        if (fromAccount != null && toAccount != null && fromCurrency != toCurrency && amount > 0) {
            val converted = CurrencyService.convert(amount, fromCurrency, toCurrency)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF191B2E),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF2D3050))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CurrencyExchange,
                        contentDescription = null,
                        tint = Color(0xFF8D6EFD),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${if (isUk) "Отримувач отримає" else "Receiver will get"}: ≈ ${CurrencyService.format(converted, toCurrency)}",
                        color = Color(0xFFD8B4FE),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    if (showFromSelector) {
        AccountSelectorModal(
            accounts = accounts,
            selectedAccount = fromAccount,
            onSelect = {
                fromAccount = it
                showFromSelector = false
            },
            onDismiss = { showFromSelector = false }
        )
    }

    if (showToSelector) {
        AccountSelectorModal(
            accounts = accounts.filter { it.id != fromAccount?.id },
            selectedAccount = toAccount,
            onSelect = {
                toAccount = it
                showToSelector = false
            },
            onDismiss = { showToSelector = false }
        )
    }
}

// ============================================================================
// 3. Create Savings Goal Modal (with Real-time Live Preview)
// ============================================================================

@Composable
fun CreateSavingsGoalModal(
    onDismiss: () -> Unit,
    onSave: (name: String, target: Double, initial: Double) -> Unit
) {
    val s = LocalStrings.current
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    var name by remember { mutableStateOf("") }
    var targetStr by remember { mutableStateOf("") }
    var initialStr by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf(SupportedCurrency.CZK) }
    var showCurrencyMenu by remember { mutableStateOf(false) }

    val target = targetStr.toDoubleOrNull() ?: 0.0
    val initial = initialStr.toDoubleOrNull() ?: 0.0
    val progress = if (target > 0) (initial / target).coerceIn(0.0, 1.0).toFloat() else 0f
    val percent = (progress * 100).toInt()

    val isFormValid = name.isNotBlank() && target > 0

    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = s.createSavingsGoal,
        subtitle = if (isUk) "Плануйте та досягайте своїх цілей" else "Plan and achieve your goals",
        icon = Icons.Default.TrackChanges,
        iconGradient = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
        actions = {
            LevelUpCancelButton(onClick = onDismiss, text = s.cancel)
            Spacer(modifier = Modifier.width(8.dp))
            LevelUpPrimaryButton(
                text = if (isUk) "Створити ціль" else "Create Goal",
                enabled = isFormValid,
                onClick = {
                    if (isFormValid) {
                        onSave(name.trim(), target, initial)
                    }
                }
            )
        }
    ) {
        // 1. Goal Name
        LevelUpInputCard(
            label = s.goalName,
            value = name,
            onValueChange = { name = it },
            placeholder = if (isUk) "напр., Ігровий ПК" else "e.g. Gaming PC"
        )

        // 2. Target Amount with Currency
        LevelUpAmountInputCard(
            label = s.targetAmount,
            amountText = targetStr,
            onAmountChange = { targetStr = it },
            currencyCode = currency.code,
            onCurrencyClick = { showCurrencyMenu = true }
        )

        // 3. Initial Amount
        LevelUpAmountInputCard(
            label = s.initialBalance,
            amountText = initialStr,
            onAmountChange = { initialStr = it },
            currencyCode = currency.code,
            onCurrencyClick = { showCurrencyMenu = true }
        )

        // 4. Real-time Live Preview Card (as in requirement #11 & image)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF2E2452), RoundedCornerShape(16.dp)),
            color = Color(0xFF151528),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (name.isNotBlank()) name else (if (isUk) "Попередній перегляд цілі" else "Goal Name Preview"),
                        color = if (name.isNotBlank()) Color.White else Color(0xFF9CA3AF),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "$percent%",
                        color = Color(0xFFD8B4FE),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // LevelUP Glowing Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFF222338))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = progress.coerceAtLeast(0.02f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF7C3AED), Color(0xFFC084FC))
                                )
                            )
                    )
                }

                Text(
                    text = "${CurrencyService.format(initial, currency.code)} / ${CurrencyService.format(target, currency.code)}",
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    if (showCurrencyMenu) {
        CurrencySelectorModal(
            selectedCurrency = currency,
            onSelect = {
                currency = it
                showCurrencyMenu = false
            },
            onDismiss = { showCurrencyMenu = false }
        )
    }
}

// ============================================================================
// 4. Fund Goal Modal
// ============================================================================

@Composable
fun FundGoalModal(
    goal: SavingsGoalEntity,
    accounts: List<AccountEntity>,
    onDismiss: () -> Unit,
    onSave: (amount: Double, accountId: String) -> Unit
) {
    val s = LocalStrings.current
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    var amountStr by remember { mutableStateOf("") }
    var selectedAccount by remember { mutableStateOf(accounts.firstOrNull()) }
    var showAccountSelector by remember { mutableStateOf(false) }

    val accountCurrency = selectedAccount?.currency?.let {
        SupportedCurrency.fromCodeOrSymbol(it).code
    } ?: "UAH"

    val amount = amountStr.toDoubleOrNull() ?: 0.0
    val isFormValid = amount > 0 && selectedAccount != null

    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = s.fundGoal,
        subtitle = if (isUk) "Поповнення цілі '${goal.name}'" else "Add funds to '${goal.name}'",
        icon = Icons.Default.Savings,
        iconGradient = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
        actions = {
            LevelUpCancelButton(onClick = onDismiss, text = s.cancel)
            Spacer(modifier = Modifier.width(8.dp))
            LevelUpPrimaryButton(
                text = s.addMoney,
                enabled = isFormValid,
                onClick = {
                    val accId = selectedAccount?.id ?: ""
                    if (isFormValid && accId.isNotEmpty()) {
                        onSave(amount, accId)
                    }
                }
            )
        }
    ) {
        // Goal Current Progress Mini Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF141526),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Color(0xFF262842))
        ) {
            val progress = (goal.currentAmount / goal.targetAmount.coerceAtLeast(1.0)).coerceIn(0.0, 1.0).toFloat()
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = goal.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(text = "${(progress * 100).toInt()}%", color = Color(0xFFD8B4FE), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF202237))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = progress.coerceAtLeast(0.02f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFFC084FC))))
                    )
                }
                Text(
                    text = "${if (isUk) "Накопичено" else "Saved"}: ${CurrencyService.format(goal.currentAmount, "UAH")} / ${CurrencyService.format(goal.targetAmount, "UAH")}",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp
                )
            }
        }

        // Amount Input Card
        LevelUpAmountInputCard(
            label = if (isUk) "Сума поповнення" else "Funding Amount",
            amountText = amountStr,
            onAmountChange = { amountStr = it },
            currencyCode = accountCurrency
        )

        // From Account Card
        LevelUpSelectableCard(
            label = s.fromAccount,
            title = selectedAccount?.let { "${it.name} (${SupportedCurrency.fromCodeOrSymbol(it.currency).code})" } ?: (if (isUk) "Оберіть рахунок" else "Select Account"),
            subtitle = selectedAccount?.let {
                val curr = SupportedCurrency.fromCodeOrSymbol(it.currency)
                "${if (isUk) "Баланс" else "Balance"}: ${CurrencyService.format(it.balance, curr.code)}"
            },
            iconEmoji = selectedAccount?.iconName ?: "💳",
            iconBackgroundColor = Color(0xFF262142),
            iconTintColor = Color(0xFF8D6EFD),
            onClick = { showAccountSelector = true }
        )
    }

    if (showAccountSelector && accounts.isNotEmpty()) {
        AccountSelectorModal(
            accounts = accounts,
            selectedAccount = selectedAccount,
            onSelect = {
                selectedAccount = it
                showAccountSelector = false
            },
            onDismiss = { showAccountSelector = false }
        )
    }
}

// ============================================================================
// 5. Edit Goal Modal
// ============================================================================

@Composable
fun EditGoalModal(
    goal: SavingsGoalEntity,
    onDismiss: () -> Unit,
    onSave: (SavingsGoalEntity) -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalStrings.current
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    var name by remember { mutableStateOf(goal.name) }
    var targetStr by remember { mutableStateOf(goal.targetAmount.toString()) }
    var currentStr by remember { mutableStateOf(goal.currentAmount.toString()) }

    val target = targetStr.toDoubleOrNull() ?: goal.targetAmount
    val current = currentStr.toDoubleOrNull() ?: goal.currentAmount
    val isFormValid = name.isNotBlank() && target > 0

    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = s.editGoal,
        subtitle = if (isUk) "Оновіть параметри цілі або видаліть її" else "Update goal parameters or delete",
        icon = Icons.Default.Edit,
        iconGradient = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
        actions = {
            LevelUpPrimaryButton(
                text = s.delete,
                isDanger = true,
                onClick = onDelete
            )
            Spacer(modifier = Modifier.width(8.dp))
            LevelUpPrimaryButton(
                text = s.save,
                enabled = isFormValid,
                onClick = {
                    if (isFormValid) {
                        onSave(goal.copy(name = name.trim(), targetAmount = target, currentAmount = current))
                    }
                }
            )
        }
    ) {
        LevelUpInputCard(
            label = s.goalName,
            value = name,
            onValueChange = { name = it }
        )

        LevelUpAmountInputCard(
            label = s.targetAmount,
            amountText = targetStr,
            onAmountChange = { targetStr = it },
            currencyCode = "UAH"
        )

        LevelUpAmountInputCard(
            label = if (isUk) "Поточна накопичена сума" else "Current Saved Amount",
            amountText = currentStr,
            onAmountChange = { currentStr = it },
            currencyCode = "UAH"
        )
    }
}

// ============================================================================
// 6. Add & Edit Account Modals
// ============================================================================

@Composable
fun AddAccountModal(
    onDismiss: () -> Unit,
    onSave: (name: String, type: String, currency: String, balance: Double, icon: String) -> Unit
) {
    val s = LocalStrings.current
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    var name by remember { mutableStateOf("") }
    var balanceStr by remember { mutableStateOf("") }
    var iconName by remember { mutableStateOf("💳") }

    val typeLabels = mapOf(
        "BANK" to (if (isUk) "Банківський рахунок" else "Bank Account"),
        "CRYPTO" to (if (isUk) "Криптобіржа" else "Crypto Exchange"),
        "INVESTMENT" to (if (isUk) "Інвестиційний рахунок" else "Investment Account"),
        "CASH" to (if (isUk) "Готівка" else "Cash"),
        "OTHER_ASSET" to (if (isUk) "Інший актив" else "Other Asset"),
        "CREDIT_CARD" to (if (isUk) "Кредитна картка" else "Credit Card"),
        "LOAN" to (if (isUk) "Позика" else "Loan"),
        "DEBT" to (if (isUk) "Борг" else "Debt")
    )
    val types = typeLabels.keys.toList()
    var selectedType by remember { mutableStateOf(types[0]) }
    var showTypeModal by remember { mutableStateOf(false) }

    var selectedCurrency by remember { mutableStateOf(SupportedCurrency.CZK) }
    var showCurrencyModal by remember { mutableStateOf(false) }

    val isFormValid = name.isNotBlank()

    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = s.addAccount,
        subtitle = if (isUk) "Підключіть банк, гаманець або актив" else "Connect a bank, wallet or asset",
        icon = Icons.Default.AccountBalanceWallet,
        iconGradient = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
        actions = {
            LevelUpCancelButton(onClick = onDismiss, text = s.cancel)
            Spacer(modifier = Modifier.width(8.dp))
            LevelUpPrimaryButton(
                text = s.addAccount,
                enabled = isFormValid,
                onClick = {
                    val bal = balanceStr.toDoubleOrNull() ?: 0.0
                    if (isFormValid) {
                        onSave(name.trim(), selectedType, selectedCurrency.code, bal, iconName)
                    }
                }
            )
        }
    ) {
        // Account Name
        LevelUpInputCard(
            label = s.accountName,
            value = name,
            onValueChange = { name = it },
            placeholder = if (isUk) "напр., Monobank або Binance" else "e.g. Česká spořitelna or Binance"
        )

        // Type Selectable Card
        LevelUpSelectableCard(
            label = s.accountType,
            title = typeLabels[selectedType] ?: selectedType,
            icon = Icons.Default.Category,
            iconBackgroundColor = Color(0xFF262142),
            iconTintColor = Color(0xFF8D6EFD),
            onClick = { showTypeModal = true }
        )

        // Currency Selectable Card
        LevelUpSelectableCard(
            label = s.currency,
            title = "${selectedCurrency.flag} ${selectedCurrency.displayName} (${selectedCurrency.code})",
            iconEmoji = selectedCurrency.flag,
            iconBackgroundColor = Color(0xFF262142),
            onClick = { showCurrencyModal = true }
        )

        // Initial Balance
        LevelUpAmountInputCard(
            label = s.initialBalance,
            amountText = balanceStr,
            onAmountChange = { balanceStr = it },
            currencyCode = selectedCurrency.code
        )

        // Icon Emoji Selector
        LevelUpInputCard(
            label = if (isUk) "Іконка / Емодзі" else "Icon / Emoji",
            value = iconName,
            onValueChange = { iconName = it },
            placeholder = "e.g. 🏦, 💳, 🇨🇿, 📈, 💵"
        )
    }

    if (showTypeModal) {
        AccountTypeSelectorModal(
            types = types,
            typeLabels = typeLabels,
            selectedType = selectedType,
            onSelect = {
                selectedType = it
                showTypeModal = false
            },
            onDismiss = { showTypeModal = false }
        )
    }

    if (showCurrencyModal) {
        CurrencySelectorModal(
            selectedCurrency = selectedCurrency,
            onSelect = {
                selectedCurrency = it
                showCurrencyModal = false
            },
            onDismiss = { showCurrencyModal = false }
        )
    }
}

@Composable
fun EditAccountModal(
    account: AccountEntity,
    onDismiss: () -> Unit,
    onSave: (AccountEntity) -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalStrings.current
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    var name by remember { mutableStateOf(account.name) }
    var balanceStr by remember { mutableStateOf(account.balance.toString()) }
    var selectedCurrency by remember {
        mutableStateOf(SupportedCurrency.fromCodeOrSymbol(account.currency))
    }
    var showCurrencyModal by remember { mutableStateOf(false) }

    val isFormValid = name.isNotBlank()

    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = s.editAccount,
        subtitle = if (isUk) "Змініть дані рахунку або баланс" else "Modify account details or balance",
        icon = Icons.Default.Edit,
        iconGradient = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
        actions = {
            LevelUpPrimaryButton(
                text = s.delete,
                isDanger = true,
                onClick = onDelete
            )
            Spacer(modifier = Modifier.width(8.dp))
            LevelUpPrimaryButton(
                text = s.save,
                enabled = isFormValid,
                onClick = {
                    val bal = balanceStr.toDoubleOrNull() ?: account.balance
                    if (isFormValid) {
                        onSave(account.copy(name = name.trim(), balance = bal, currency = selectedCurrency.code))
                    }
                }
            )
        }
    ) {
        LevelUpInputCard(
            label = s.accountName,
            value = name,
            onValueChange = { name = it }
        )

        LevelUpAmountInputCard(
            label = s.balance,
            amountText = balanceStr,
            onAmountChange = { balanceStr = it },
            currencyCode = selectedCurrency.code
        )

        LevelUpSelectableCard(
            label = s.currency,
            title = "${selectedCurrency.flag} ${selectedCurrency.displayName} (${selectedCurrency.code})",
            iconEmoji = selectedCurrency.flag,
            iconBackgroundColor = Color(0xFF262142),
            onClick = { showCurrencyModal = true }
        )
    }

    if (showCurrencyModal) {
        CurrencySelectorModal(
            selectedCurrency = selectedCurrency,
            onSelect = {
                selectedCurrency = it
                showCurrencyModal = false
            },
            onDismiss = { showCurrencyModal = false }
        )
    }
}

// ============================================================================
// 7. Delete Confirmation System Dialog
// ============================================================================

@Composable
fun DeleteConfirmationModal(
    title: String = "Delete Account?",
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val s = LocalStrings.current
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = title,
        subtitle = if (isUk) "Цю дію неможливо скасувати" else "This action cannot be undone",
        icon = Icons.Default.DeleteOutline,
        iconGradient = listOf(Color(0xFFEF4444), Color(0xFFDC2626)),
        actions = {
            LevelUpCancelButton(onClick = onDismiss, text = s.cancel)
            Spacer(modifier = Modifier.width(8.dp))
            LevelUpPrimaryButton(
                text = s.delete,
                isDanger = true,
                onClick = onConfirm
            )
        }
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF181119),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF4A1F26))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = message,
                    color = Color(0xFFD1D5DB),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

// ============================================================================
// 8. Exchange Rates Modal
// ============================================================================

@Composable
fun ExchangeRatesModal(
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    val rates by CurrencyService.ratesInUah.collectAsStateWithLifecycle()
    val currencies = SupportedCurrency.values().toList()

    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = s.exchangeRates,
        subtitle = if (isUk) "Базова валюта: 🇺🇦 UAH (₴)" else "Base Currency: 🇺🇦 UAH (₴)",
        icon = Icons.Default.CurrencyExchange,
        iconGradient = listOf(Color(0xFF8B5CF6), Color(0xFF06B6D4)),
        actions = {
            LevelUpPrimaryButton(
                text = if (isUk) "Готово" else "Done",
                onClick = onDismiss
            )
        }
    ) {
        Text(
            text = if (isUk) "Курси для розрахунку загального капіталу та конвертацій:" else "Rates used for multi-currency Net Worth & conversion:",
            color = Color(0xFF9CA3AF),
            fontSize = 12.sp
        )

        currencies.filter { it != SupportedCurrency.UAH }.forEach { c ->
            val currentRate = rates[c] ?: 1.0
            var rateInput by remember(currentRate) { mutableStateOf(currentRate.toString()) }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF131422),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFF23253A))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${c.flag} ${c.code} (${c.displayName})",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "1 ${c.code} = $currentRate UAH",
                            color = Color(0xFF8D6EFD),
                            fontSize = 12.sp
                        )
                    }

                    // Rate input
                    Surface(
                        modifier = Modifier
                            .width(90.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = Color(0xFF1A1B2C),
                        border = BorderStroke(1.dp, Color(0xFF30334C)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        BasicTextField(
                            value = rateInput,
                            onValueChange = { input ->
                                rateInput = input
                                input.toDoubleOrNull()?.let { newRate ->
                                    if (newRate > 0) {
                                        CurrencyService.updateRateInUah(c, newRate)
                                    }
                                }
                            },
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            cursorBrush = SolidColor(Color(0xFF8D6EFD)),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// Sub-Selector Modals (Categories, Accounts, Currencies, Account Types)
// ============================================================================

data class CategoryItem(
    val name: String,
    val icon: ImageVector,
    val emoji: String,
    val color: Color
)

@Composable
fun CategorySelectorModal(
    categories: List<CategoryItem>,
    selectedCategory: CategoryItem,
    onSelect: (CategoryItem) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = if (isUk) "Оберіть категорію" else "Select Category",
        subtitle = if (isUk) "Оберіть категорію транзакції" else "Choose transaction category",
        icon = Icons.Default.Category,
        iconGradient = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
        actions = {
            LevelUpCancelButton(onClick = onDismiss, text = s.cancel)
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { cat ->
                val isSelected = cat.name == selectedCategory.name
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) Color(0xFF8D6EFD) else Color(0xFF23253A),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelect(cat) },
                    color = if (isSelected) Color(0xFF1E1A33) else Color(0xFF131422),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(cat.color.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = cat.emoji, fontSize = 18.sp)
                        }

                        Text(
                            text = cat.name,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color(0xFF8D6EFD),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountSelectorModal(
    accounts: List<AccountEntity>,
    selectedAccount: AccountEntity?,
    onSelect: (AccountEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = if (isUk) "Оберіть рахунок" else "Select Account",
        subtitle = if (isUk) "Оберіть рахунок для операції" else "Choose source or target account",
        icon = Icons.Default.AccountBalanceWallet,
        iconGradient = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
        actions = {
            LevelUpCancelButton(onClick = onDismiss, text = s.cancel)
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            accounts.forEach { acc ->
                val isSelected = acc.id == selectedAccount?.id
                val curr = SupportedCurrency.fromCodeOrSymbol(acc.currency)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) Color(0xFF8D6EFD) else Color(0xFF23253A),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelect(acc) },
                    color = if (isSelected) Color(0xFF1E1A33) else Color(0xFF131422),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF262142)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = acc.iconName ?: "💳", fontSize = 18.sp)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${acc.name} (${curr.code})",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                            Text(
                                text = "${if (isUk) "Баланс" else "Balance"}: ${CurrencyService.format(acc.balance, curr.code)}",
                                color = Color(0xFF8D6EFD).copy(alpha = 0.9f),
                                fontSize = 12.sp
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color(0xFF8D6EFD),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CurrencySelectorModal(
    selectedCurrency: SupportedCurrency,
    onSelect: (SupportedCurrency) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    val currencies = SupportedCurrency.values().toList()

    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = if (isUk) "Оберіть валюту" else "Select Currency",
        subtitle = if (isUk) "Оберіть грошову одиницю" else "Choose monetary denomination",
        icon = Icons.Default.MonetizationOn,
        iconGradient = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
        actions = {
            LevelUpCancelButton(onClick = onDismiss, text = s.cancel)
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            currencies.forEach { c ->
                val isSelected = c == selectedCurrency
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) Color(0xFF8D6EFD) else Color(0xFF23253A),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelect(c) },
                    color = if (isSelected) Color(0xFF1E1A33) else Color(0xFF131422),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = c.flag, fontSize = 22.sp)

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${c.displayName} (${c.code})",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                            Text(
                                text = "${if (isUk) "Символ" else "Symbol"}: ${c.symbol}",
                                color = Color(0xFF9CA3AF),
                                fontSize = 12.sp
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color(0xFF8D6EFD),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountTypeSelectorModal(
    types: List<String>,
    typeLabels: Map<String, String>,
    selectedType: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    val isUk = LocalAppLanguage.current == AppLanguage.UK
    LevelUpModalDialog(
        onDismissRequest = onDismiss,
        title = if (isUk) "Тип рахунку" else "Account Type",
        subtitle = if (isUk) "Оберіть класифікацію активу / рахунку" else "Select classification of asset/account",
        icon = Icons.Default.AccountBalance,
        iconGradient = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
        actions = {
            LevelUpCancelButton(onClick = onDismiss, text = s.cancel)
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            types.forEach { t ->
                val isSelected = t == selectedType
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) Color(0xFF8D6EFD) else Color(0xFF23253A),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelect(t) },
                    color = if (isSelected) Color(0xFF1E1A33) else Color(0xFF131422),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = typeLabels[t] ?: t,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color(0xFF8D6EFD),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
