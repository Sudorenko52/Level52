package com.example.features.nutrition

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.database.MealEntryEntity
import com.example.database.SavedMealEntity
import com.example.viewmodels.HistoryPeriod
import com.example.viewmodels.NutritionTab
import com.example.viewmodels.NutritionViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NutritionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showAddFoodDialog by remember { mutableStateOf(false) }
    var showEditGoalsDialog by remember { mutableStateOf(false) }
    var showWaterDialog by remember { mutableStateOf(false) }
    var showCreateMealDialog by remember { mutableStateOf(false) }
    var editingMeal by remember { mutableStateOf<MealEntryEntity?>(null) }
    var selectedMealForDetails by remember { mutableStateOf<MealEntryEntity?>(null) }
    var showStatInfoDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("nutrition_screen"),
        containerColor = NutritionBgColor
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Status Bar Spacer
            item {
                Spacer(modifier = Modifier.height(4.dp))
            }

            // 1. Branding Header: LevelUP / MORE THAN A APP / DISCIPLINE BUILDS FREEDOM
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .clickable(onClick = onBack)
                            .testTag("nutrition_back_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "👑",
                                fontSize = 13.sp,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Text(
                                text = "LevelUP",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Text(
                            text = "MORE THAN A APP",
                            color = Color(0xFF94A3B8),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "DISCIPLINE",
                            color = Color(0xFF64748B),
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "BUILDS",
                            color = Color(0xFF64748B),
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "FREEDOM",
                            color = Color(0xFF64748B),
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }

            // 2. Nutrition Header with Purple Apple
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NutritionAppleIcon(size = 40.dp)

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NUTRITION",
                            color = Color.White,
                            fontFamily = FontFamily.Serif,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.8.sp
                        )
                        Text(
                            text = "FUEL YOUR PROGRESS",
                            color = Color(0xFFB4A5D9),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.6.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9))
                                )
                            )
                    )
                }
            }

            // 3. Section Switcher Tabs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NutritionTab.entries.forEach { tab ->
                        val isSelected = uiState.currentTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (isSelected) {
                                        Modifier.background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFF7C3AED), Color(0xFF9333EA))
                                            )
                                        )
                                    } else {
                                        Modifier.background(Color(0xFF131126))
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) Color(0xFFA855F7) else Color(0xFF261F44),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.selectTab(tab) }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }

                    // Settings Button
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF131126))
                            .border(1.dp, Color(0xFF261F44), RoundedCornerShape(10.dp))
                            .clickable { viewModel.toggleSettings(true) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // --- TAB CONTENT ---
            when (uiState.currentTab) {
                NutritionTab.TODAY -> {
                    // 4. Main Calories Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = NutritionCardBg),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, NutritionCardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left Column: Circular Ring + kcal left
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularCalorieRing(
                                        progress = uiState.calorieProgress,
                                        calories = uiState.totalCalories,
                                        calorieGoal = uiState.calorieGoal,
                                        ringSize = 100.dp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${String.format(Locale.US, "%,d", uiState.caloriesLeft)} kcal left",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                // Right Column: Daily Goal & Quote
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column {
                                            Text(
                                                text = "Daily Goal",
                                                color = Color(0xFF94A3B8),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Spacer(modifier = Modifier.height(1.dp))
                                            Text(
                                                text = "${String.format(Locale.US, "%,d", uiState.calorieGoal)} kcal",
                                                color = Color.White,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Text(
                                            text = "Change Goal ›",
                                            color = Color(0xFFA855F7),
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clickable { showEditGoalsDialog = true }
                                                .padding(top = 2.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = "“Good food.\nBetter tomorrow.”",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.5.sp,
                                        fontStyle = FontStyle.Italic,
                                        lineHeight = 15.sp
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Box(
                                        modifier = Modifier
                                            .width(24.dp)
                                            .height(2.dp)
                                            .clip(RoundedCornerShape(1.dp))
                                            .background(Color(0xFF7C3AED))
                                    )
                                }
                            }
                        }
                    }

                    // 5. Macronutrients (3 Cards in one row)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MacroCard(
                                label = "Protein",
                                icon = "💪",
                                current = uiState.totalProtein,
                                goal = uiState.proteinGoal,
                                progress = uiState.proteinProgress,
                                left = uiState.proteinLeft,
                                modifier = Modifier.weight(1f)
                            )
                            MacroCard(
                                label = "Carbs",
                                icon = "🌾",
                                current = uiState.totalCarbs,
                                goal = uiState.carbsGoal,
                                progress = uiState.carbsProgress,
                                left = uiState.carbsLeft,
                                modifier = Modifier.weight(1f)
                            )
                            MacroCard(
                                label = "Fat",
                                icon = "💧",
                                current = uiState.totalFat,
                                goal = uiState.fatGoal,
                                progress = uiState.fatProgress,
                                left = uiState.fatLeft,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // 6. TODAY & Date Selector
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TODAY",
                                color = Color.White,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = { viewModel.previousDay() },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChevronLeft,
                                        contentDescription = "Previous Day",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Text(
                                    text = uiState.formattedDateHeader,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clickable { viewModel.goToToday() }
                                        .padding(horizontal = 4.dp)
                                )

                                IconButton(
                                    onClick = { viewModel.nextDay() },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "Next Day",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 7. Meals List
                    if (uiState.meals.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = NutritionCardBg),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, NutritionCardBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = "🍽️", fontSize = 24.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "No meals logged for this day",
                                        color = Color.White,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Tap '+ Add food' below to fuel your journey",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    } else {
                        items(uiState.meals, key = { it.id }) { meal ->
                            MealItemCard(
                                meal = meal,
                                onEdit = { editingMeal = meal },
                                onDelete = { viewModel.deleteMeal(meal.id) },
                                onPhotoUpdated = { newPhotoUri -> viewModel.updateMealPhoto(meal, newPhotoUri) },
                                onClick = { editingMeal = meal }
                            )
                        }
                    }

                    // 8. Add Food Button
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF7C3AED), Color(0xFF9333EA))
                                    )
                                )
                                .border(1.dp, Color(0xFFA855F7), RoundedCornerShape(12.dp))
                                .clickable { showAddFoodDialog = true }
                                .testTag("add_food_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Add food",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // 9. Water & LevelUP Integration Cards Row
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Left: Water Card
                            Card(
                                modifier = Modifier
                                    .weight(1.1f)
                                    .clickable { showWaterDialog = true },
                                colors = CardDefaults.cardColors(containerColor = NutritionCardBg),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, NutritionCardBorder)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text("💧", fontSize = 14.sp)
                                            Column {
                                                Text(
                                                    text = "Water",
                                                    color = Color(0xFF94A3B8),
                                                    fontSize = 10.5.sp
                                                )
                                                Text(
                                                    text = "${String.format(Locale.US, "%.1f", uiState.waterLiters)} / ${String.format(Locale.US, "%.1f", uiState.waterGoalLiters)} L",
                                                    color = Color.White,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        // Quick Add Button
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFF1E1A38))
                                                .border(1.dp, Color(0xFF6D28D9), RoundedCornerShape(6.dp))
                                                .clickable { showWaterDialog = true },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Add Water",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(7.dp))

                                    // Water Progress Bar
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(Color(0xFF1E1A38))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(uiState.waterProgress)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(Color(0xFF38BDF8), Color(0xFF818CF8))
                                                    )
                                                )
                                        )
                                    }
                                }
                            }

                            // Right: Nutrition gives you Card
                            Card(
                                modifier = Modifier
                                    .weight(1.1f)
                                    .clickable { showStatInfoDialog = true },
                                colors = CardDefaults.cardColors(containerColor = NutritionCardBg),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, NutritionCardBorder)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Nutrition gives you",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text("💚", fontSize = 10.sp)
                                            Text(
                                                text = "+ Vitality",
                                                color = Color(0xFF34D399),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text("🧠", fontSize = 10.sp)
                                            Text(
                                                text = "+ Discipline",
                                                color = Color(0xFFA78BFA),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 10. Quote Bar
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, bottom = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "❝",
                                color = Color(0xFF8B5CF6),
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "A HEALTHY BODY FUELS A STRONGER MIND.",
                                color = Color(0xFF64748B),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(2.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(Color(0xFF7C3AED))
                            )
                        }
                    }
                }

                NutritionTab.HISTORY -> {
                    // History View
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = NutritionCardBg),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, NutritionCardBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Nutrition History",
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    // Period Switcher
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF1B1833))
                                            .padding(3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        HistoryPeriod.entries.forEach { period ->
                                            val isSel = uiState.historyPeriod == period
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSel) Color(0xFF6D28D9) else Color.Transparent)
                                                    .clickable { viewModel.setHistoryPeriod(period) }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = period.label,
                                                    color = if (isSel) Color.White else Color(0xFF94A3B8),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Average Stats Grid
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1736))
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("Avg Calories", color = Color(0xFF94A3B8), fontSize = 10.sp)
                                            Text("${uiState.historyStats.avgCalories} kcal", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1736))
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("Goal Met", color = Color(0xFF94A3B8), fontSize = 10.sp)
                                            Text("${uiState.historyStats.goalCompletionPercent}%", color = Color(0xFF34D399), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1736))
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("Avg Water", color = Color(0xFF94A3B8), fontSize = 10.sp)
                                            Text("${String.format(Locale.US, "%.1f", uiState.historyStats.avgWaterLiters)} L", color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Macros Breakdown
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF181530))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceAround
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Protein Avg", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                            Text("${uiState.historyStats.avgProtein}g", color = Color(0xFFC084FC), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Carbs Avg", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                            Text("${uiState.historyStats.avgCarbs}g", color = Color(0xFFC084FC), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Fat Avg", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                            Text("${uiState.historyStats.avgFat}g", color = Color(0xFFC084FC), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                NutritionTab.MEALS -> {
                    // Saved Meals / Templates View
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Saved Meals", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("Quick 1-tap additions to today", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            }
                            Button(
                                onClick = { showCreateMealDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Create Meal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (uiState.savedMeals.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = NutritionCardBg),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Box(modifier = Modifier.padding(24.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text("No saved meals yet. Tap 'Create Meal' to save your favorite dishes.", color = Color(0xFF94A3B8), fontSize = 12.sp)
                                }
                            }
                        }
                    } else {
                        items(uiState.savedMeals, key = { it.id }) { saved ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = NutritionCardBg),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, NutritionCardBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MealThumbnail(iconKey = saved.iconKey, size = 42.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(saved.name, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                        Text(saved.description, color = Color(0xFF94A3B8), fontSize = 11.sp, maxLines = 1)
                                        Text("${saved.calories} kcal • ${saved.protein}P ${saved.carbs}C ${saved.fat}F", color = Color(0xFFC084FC), fontSize = 10.5.sp)
                                    }
                                    Button(
                                        onClick = { viewModel.addSavedMealToToday(saved) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1A38)),
                                        border = BorderStroke(1.dp, Color(0xFF7C3AED)),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Add to Today", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                NutritionTab.GOALS -> {
                    // Goals View
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = NutritionCardBg),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, NutritionCardBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Daily Nutrition Targets", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Text("Recalculates all progress bars", color = Color(0xFF94A3B8), fontSize = 11.5.sp)
                                    }
                                    Button(
                                        onClick = { showEditGoalsDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Edit Goals", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1736))) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("Calories", color = Color(0xFF94A3B8), fontSize = 10.sp)
                                            Text("${uiState.calorieGoal} kcal", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1736))) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("Protein", color = Color(0xFF94A3B8), fontSize = 10.sp)
                                            Text("${uiState.proteinGoal} g", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1736))) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("Carbs", color = Color(0xFF94A3B8), fontSize = 10.sp)
                                            Text("${uiState.carbsGoal} g", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1736))) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("Fat", color = Color(0xFF94A3B8), fontSize = 10.sp)
                                            Text("${uiState.fatGoal} g", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1736))) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("Water", color = Color(0xFF94A3B8), fontSize = 10.sp)
                                            Text("${uiState.waterGoalLiters} L", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // DIALOGS
    if (showAddFoodDialog) {
        AddFoodDialog(
            foodCatalog = uiState.foodCatalog,
            onDismiss = { showAddFoodDialog = false },
            onSaveFood = { mealType, name, desc, cal, p, c, f, iconKey, photoUri ->
                viewModel.addFood(mealType, name, desc, cal, p, c, f, iconKey = iconKey, photoUri = photoUri)
            }
        )
    }

    if (showEditGoalsDialog) {
        EditGoalsDialog(
            currentGoals = uiState.goals,
            onDismiss = { showEditGoalsDialog = false },
            onSaveGoals = { cal, p, c, f, w ->
                viewModel.updateGoals(cal, p, c, f, w)
            }
        )
    }

    if (showWaterDialog) {
        WaterQuickAddDialog(
            onDismiss = { showWaterDialog = false },
            onAddWater = { ml -> viewModel.addWater(ml) },
            onResetWater = { viewModel.clearWater() }
        )
    }

    if (showCreateMealDialog) {
        CreateMealDialog(
            onDismiss = { showCreateMealDialog = false },
            onSave = { name, type, desc, cal, p, c, f ->
                viewModel.createSavedMeal(name, type, desc, cal, p, c, f)
            }
        )
    }

    editingMeal?.let { meal ->
        EditMealDialog(
            meal = meal,
            onDismiss = { editingMeal = null },
            onSave = { updated -> viewModel.editMeal(updated) }
        )
    }

    if (showStatInfoDialog) {
        AlertDialog(
            onDismissRequest = { showStatInfoDialog = false },
            containerColor = Color(0xFF16132C),
            title = {
                Text("Nutrition & Character Stats", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "💚 Vitality:",
                        color = Color(0xFF34D399),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Nutrition is your main source for Vitality. Consistently meeting your daily caloric targets and drinking enough water boosts your health regeneration and stamina.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "🧠 Discipline:",
                        color = Color(0xFFA78BFA),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Regularly tracking meals without skipping days builds strong discipline. Note: Individual food entries do not award XP directly to prevent farming — rewards are tied to goal achievement and habits.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showStatInfoDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
                ) {
                    Text("Understood")
                }
            }
        )
    }

    if (uiState.isSettingsOpen) {
        AlertDialog(
            onDismissRequest = { viewModel.toggleSettings(false) },
            containerColor = Color(0xFF16132C),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFFA855F7))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Nutrition Settings", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Energy Unit: Calories (kcal)", color = Color.White, fontSize = 13.sp)
                    Text("Macro Unit: Grams (g)", color = Color.White, fontSize = 13.sp)
                    Text("Liquid Unit: Liters (L) / Milliliters (ml)", color = Color.White, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            viewModel.toggleSettings(false)
                            showEditGoalsDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1A38)),
                        border = BorderStroke(1.dp, Color(0xFF7C3AED)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Configure Intake Goals", color = Color.White)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.toggleSettings(false) }) {
                    Text("Done", color = Color(0xFFA855F7))
                }
            }
        )
    }
}
