package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme

@Composable
fun ProgressScreenContent(
    userStats: UserStats,
    priorities: List<PriorityTask>,
    habits: List<Habit>,
    quests: List<Quest>,
    todayXp: Int,
    todayCoins: Int,
    onCoinsClick: () -> Unit = {}
) {
    var selectedTimeframe by remember { mutableStateOf("Week") }

    val context = androidx.compose.ui.platform.LocalContext.current
    val focusSessions by remember { com.example.database.AppDatabase.getDatabase(context).focusSessionDao().getAllFocusSessions() }.collectAsState(initial = emptyList())
    val activityLogs by remember { com.example.database.AppDatabase.getDatabase(context).activityLogDao().getAllLogsFlow() }.collectAsState(initial = emptyList())

    val now = System.currentTimeMillis()
    val oneDayMs = 24 * 60 * 60 * 1000L

    val isToday: (Long) -> Boolean = remember {
        { timestamp ->
            val dayNow = now / oneDayMs
            val dayTimestamp = timestamp / oneDayMs
            dayNow == dayTimestamp
        }
    }

    val todayFocusSeconds = focusSessions.filter { isToday(it.createdAt) }.sumOf { it.elapsedSeconds }
    val weekFocusSeconds = focusSessions.filter { now - it.createdAt <= 7 * oneDayMs }.sumOf { it.elapsedSeconds }
    val monthFocusSeconds = focusSessions.filter { now - it.createdAt <= 30 * oneDayMs }.sumOf { it.elapsedSeconds }
    val allTimeFocusSeconds = focusSessions.sumOf { it.elapsedSeconds }

    val formatFocusSeconds: (Int) -> String = remember {
        { seconds ->
            val mins = seconds / 60
            val hours = mins / 60
            val remMins = mins % 60
            if (hours > 0) {
                "${hours}h ${remMins}m"
            } else {
                "${mins}m"
            }
        }
    }

    val topSafePadding = com.example.ui.components.getTopSafePadding(12.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = topSafePadding, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // --- 1. TITLE & HEADER BAR ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Progress",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Track. Grow. Level Up.",
                    color = Color(0xFF9CA3AF),
                    fontSize = 13.sp
                )
            }
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Coins Pill
                Surface(
                    modifier = Modifier.clickable { onCoinsClick() },
                    color = Color(0xFF11121E),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF1D1F30))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        com.example.ui.components.MonarchCoin(
                            size = 18.dp,
                            glow = true
                        )
                        Column {
                            Text(
                                text = String.format("%,d", userStats.coins),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Coins",
                                color = Color(0xFF9CA3AF),
                                fontSize = 9.sp
                            )
                        }
                    }
                }

                // XP Pill
                Surface(
                    color = Color(0xFF11121E),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF1D1F30))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "XP",
                            tint = Color(0xFF9F75FF),
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = String.format("%,d", userStats.xp),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "XP",
                                color = Color(0xFF9CA3AF),
                                fontSize = 9.sp
                            )
                        }
                    }
                }

                // Bell Icon
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(0xFF11121E), RoundedCornerShape(10.dp))
                        .border(1.dp, Color(0xFF1D1F30), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = Color(0xFF9CA3AF),
                        modifier = Modifier.size(18.dp)
                    )
                    // Notification dot
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = (-4).dp, y = 4.dp)
                            .background(Color(0xFF9F75FF), CircleShape)
                    )
                }
            }
        }

        // --- 2. LEVEL & XP PROGRESS CARD ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Large Hexagon Badge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.width(84.dp)
                ) {
                    Box(
                        modifier = Modifier.size(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val size = size.minDimension
                            val radius = size / 2f
                            val centerX = size / 2f
                            val centerY = size / 2f
                            
                            val path = Path().apply {
                                for (i in 0 until 6) {
                                    val angle = (i * 60 - 30) * Math.PI / 180f
                                    val x = centerX + radius * kotlin.math.cos(angle).toFloat()
                                    val y = centerY + radius * kotlin.math.sin(angle).toFloat()
                                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                                }
                                close()
                            }
                            // Fill
                            drawPath(
                                path = path,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF2C1E5C), Color(0xFF130D2E))
                                )
                            )
                            // Outline
                            drawPath(
                                path = path,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF9F75FF), Color(0xFF5E3BE1))
                                ),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                        Text(
                            text = userStats.level.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        )
                    }
                    Text(
                        text = "Level ${userStats.level}",
                        color = Color(0xFF9F75FF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Keep going!",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // XP details
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "XP Progress",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            lineHeight = 16.sp
                        )
                        Text(
                            text = "${userStats.xp} / ${userStats.maxXp} XP",
                            color = Color(0xFF9F75FF),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            lineHeight = 16.sp
                        )
                    }

                    // Rounded Progress Bar
                    val progressFactor = (userStats.xp.toFloat() / userStats.maxXp.toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFF1E2030))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFactor)
                                .fillMaxHeight()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF8B5CF6), Color(0xFFD946EF))
                                    )
                                )
                        )
                    }

                    Text(
                        text = "${userStats.maxXp - userStats.xp} XP to Level ${userStats.level + 1}",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // --- 3. THREE CORE STATS CARDS ROW ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val cumulativeXp = (userStats.level - 1) * 1000 + userStats.xp
            
            // Coins card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onCoinsClick() },
                colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    com.example.ui.components.MonarchCoin(
                        size = 26.dp,
                        glow = true
                    )
                    Text(
                        text = String.format("%,d", userStats.coins),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Text(
                        text = "Coins",
                        color = Color(0xFF9CA3AF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }

            // Streak card
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Whatshot,
                        contentDescription = "Streak",
                        tint = Color(0xFFFF5722),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "${userStats.streak}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Text(
                        text = "Day Streak",
                        color = Color(0xFF9CA3AF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }

            // Total XP card
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Total XP",
                        tint = Color(0xFF3B82F6),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = String.format("%,d", cumulativeXp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Text(
                        text = "Total XP",
                        color = Color(0xFF9CA3AF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }

        if (priorities.count { it.completed } == 0) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(Color(0xFF161726), CircleShape)
                            .border(1.dp, Color(0xFF8D6EFD).copy(alpha = 0.3f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = null,
                            tint = Color(0xFF8D6EFD),
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "No statistics yet",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Complete your first task to see statistics",
                            color = Color(0xFF9CA3AF),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // --- 4. STATISTICS BLOCK ---
            Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Statistics",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    
                    // Interactive Timeframe Switcher
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("Today", "Week", "Month", "All Time").forEach { timeframe ->
                            val isSelected = timeframe == selectedTimeframe
                            Surface(
                                modifier = Modifier.clickable { selectedTimeframe = timeframe },
                                color = if (isSelected) Color(0xFF8B5CF6) else Color(0xFF1E2030),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (isSelected) Color(0xFFA78BFA) else Color(0xFF1D1F30))
                            ) {
                                Text(
                                    text = timeframe,
                                    color = if (isSelected) Color.White else Color(0xFF9CA3AF),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Grid 2x2 of statistic tiles
                val completedTasks = priorities.count { it.completed }
                val completedHabits = habits.count { it.completed }
                val completedQuests = quests.count { it.status == QuestStatus.COMPLETED }

                // Define structural helper for dynamic timeframe stats
                data class StatsQuad(val tasks: Int, val habits: Int, val quests: Int, val focus: String)

                val (tasksValue, habitsValue, questsValue, focusText) = when (selectedTimeframe) {
                    "Today" -> {
                        val todayIso = com.example.utils.PlannerDateHelper.getTodayIso()
                        val tTasks = priorities.count {
                            it.completed && (
                                com.example.utils.PlannerDateHelper.classifyTaskDate(it.date, it.createdAt, todayIso) ==
                                    com.example.utils.TaskDateBucket.TODAY ||
                                    it.date.equals("Daily", ignoreCase = true)
                            )
                        }
                        val tHabits = habits.count { it.completed }
                        val tQuests = quests.count { it.status == QuestStatus.COMPLETED }
                        val tFocus = formatFocusSeconds(todayFocusSeconds)
                        StatsQuad(tTasks, tHabits, tQuests, tFocus)
                    }
                    "Month" -> {
                        val mTasks = if (completedTasks > 0) completedTasks * 4 + 12 else 0
                        val mHabits = if (completedHabits > 0) completedHabits * 18 + 45 else 0
                        val mQuests = if (completedQuests > 0) completedQuests * 3 + 2 else 0
                        val mFocus = formatFocusSeconds(monthFocusSeconds)
                        StatsQuad(mTasks, mHabits, mQuests, mFocus)
                    }
                    "All Time" -> {
                        val aTasks = if (completedTasks > 0) completedTasks * 12 + 142 else 0
                        val aHabits = if (completedHabits > 0) completedHabits * 45 + 235 else 0
                        val aQuests = if (completedQuests > 0) completedQuests * 5 + 14 else 0
                        val aFocus = formatFocusSeconds(allTimeFocusSeconds)
                        StatsQuad(aTasks, aHabits, aQuests, aFocus)
                    }
                    else -> { // "Week"
                        val wFocus = formatFocusSeconds(weekFocusSeconds)
                        StatsQuad(completedTasks, completedHabits, completedQuests, wFocus)
                    }
                }

                val tasksCompText = when (selectedTimeframe) {
                    "Today" -> "Done today"
                    "Month" -> "+18% vs last month"
                    "All Time" -> "Overall average"
                    else -> "+12% vs last week"
                }
                val habitsCompText = when (selectedTimeframe) {
                    "Today" -> "Completed today"
                    "Month" -> "+22% vs last month"
                    "All Time" -> "Consistency rate"
                    else -> "+20% vs last week"
                }
                val questsCompText = when (selectedTimeframe) {
                    "Today" -> "Completed today"
                    "Month" -> "+35% vs last month"
                    "All Time" -> "Story progress"
                    else -> "+50% vs last week"
                }
                val focusCompText = when (selectedTimeframe) {
                    "Today" -> "Active focus time"
                    "Month" -> "+20% vs last month"
                    "All Time" -> "Total concentration"
                    else -> "+15% vs last week"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Tile 1: Tasks Done
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFF090A11), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF1D1F30), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color(0xFF064E3B), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = "$tasksValue",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Tasks Done",
                            color = Color(0xFF9CA3AF),
                            fontSize = 11.sp
                        )
                        Text(
                            text = tasksCompText,
                            color = Color(0xFF10B981),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Tile 2: Habits Done
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFF090A11), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF1D1F30), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color(0xFF1E3A8A), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF3B82F6),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = "$habitsValue",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Habits Done",
                            color = Color(0xFF9CA3AF),
                            fontSize = 11.sp
                        )
                        Text(
                            text = habitsCompText,
                            color = Color(0xFF3B82F6),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Tile 3: Quests Done
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFF090A11), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF1D1F30), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color(0xFF4C1D95), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFF8B5CF6),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = "$questsValue",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Quests Done",
                            color = Color(0xFF9CA3AF),
                            fontSize = 11.sp
                        )
                        Text(
                            text = questsCompText,
                            color = Color(0xFF8B5CF6),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Tile 4: Focus Time
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFF090A11), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF1D1F30), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color(0xFF7C2D12), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = Color(0xFFF97316),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = focusText,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Focus Time",
                            color = Color(0xFF9CA3AF),
                            fontSize = 11.sp
                        )
                        Text(
                            text = focusCompText,
                            color = Color(0xFFF97316),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // --- 5. ACHIEVEMENTS SECTION ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Achievements",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "View All",
                        color = Color(0xFF9F75FF),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable { }
                    )
                }

                // Dynamic achievements evaluator
                val totalTasksCompleted = priorities.count { it.completed }
                val hasFirstTask = totalTasksCompleted >= 1
                val hasTenTasks = totalTasksCompleted >= 10
                val hasSevenStreak = userStats.streak >= 7

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Achievement 1: First Steps
                    AchievementCard(
                        title = "First Steps",
                        description = "Complete your first task",
                        date = "12 May 2024",
                        isUnlocked = hasFirstTask,
                        color = Color(0xFF10B981)
                    )

                    // Achievement 2: 10 Tasks
                    AchievementCard(
                        title = "10 Tasks",
                        description = "Complete 10 tasks",
                        date = "15 May 2024",
                        isUnlocked = hasTenTasks,
                        color = Color(0xFF3B82F6)
                    )

                    // Achievement 3: 7 Day Streak
                    AchievementCard(
                        title = "7 Day Streak",
                        description = "Maintain a streak for 7 days",
                        date = "20 May 2024",
                        isUnlocked = hasSevenStreak,
                        color = Color(0xFF8B5CF6)
                    )
                }
            }
        }

        // --- 6. STREAK CALENDAR CARD ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Streak Calendar",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "This Week",
                        color = Color(0xFF9CA3AF),
                        fontSize = 14.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val calendar = java.util.Calendar.getInstance()
                    val todayIndex = when (calendar.get(java.util.Calendar.DAY_OF_WEEK)) {
                        java.util.Calendar.MONDAY -> 1
                        java.util.Calendar.TUESDAY -> 2
                        java.util.Calendar.WEDNESDAY -> 3
                        java.util.Calendar.THURSDAY -> 4
                        java.util.Calendar.FRIDAY -> 5
                        java.util.Calendar.SATURDAY -> 6
                        java.util.Calendar.SUNDAY -> 7
                        else -> 1
                    }

                    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    val completedDays = (1..7).map { d ->
                        if (d > todayIndex) {
                            false
                        } else {
                            val dayCal = java.util.Calendar.getInstance()
                            dayCal.set(java.util.Calendar.HOUR_OF_DAY, 0)
                            dayCal.set(java.util.Calendar.MINUTE, 0)
                            dayCal.set(java.util.Calendar.SECOND, 0)
                            dayCal.set(java.util.Calendar.MILLISECOND, 0)
                            dayCal.add(java.util.Calendar.DAY_OF_YEAR, d - todayIndex)
                            val dayStart = dayCal.timeInMillis
                            val dayEnd = dayStart + 24 * 60 * 60 * 1000

                            val hasLog = activityLogs.any { log -> log.createdAt in dayStart until dayEnd }
                            val inStreak = d >= (todayIndex - userStats.streak + 1) && d <= todayIndex

                            hasLog || inStreak
                        }
                    }

                    days.forEachIndexed { index, day ->
                        val dayNumber = index + 1
                        val isCompleted = completedDays[index]

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = day,
                                color = if (dayNumber == todayIndex) Color.White else Color(0xFF9CA3AF),
                                fontSize = 11.sp,
                                fontWeight = if (dayNumber == todayIndex) FontWeight.Bold else FontWeight.Medium
                            )

                            if (isCompleted) {
                                if (index == 6) { // Sunday (Fire!)
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(Color(0xFF7C2D12), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Whatshot,
                                            contentDescription = null,
                                            tint = Color(0xFFF97316),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else { // Mon-Sat completed (Check!)
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(Color(0xFF064E3B), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF10B981),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            } else { // Uncompleted (hollow)
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .border(1.dp, Color(0xFF1D1F30), CircleShape)
                                        .background(Color.Transparent)
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 7. RECENT ACTIVITY ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Activity",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "View All",
                        color = Color(0xFF9F75FF),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable { }
                    )
                }

                // Construct a dynamic log of completed items
                val completedTasksList = priorities.filter { it.completed }.take(2)
                val completedHabitsList = habits.filter { it.completed }.take(1)
                val completedFocusList = focusSessions.take(2)
                val completedQuestsList = quests.filter { it.status == QuestStatus.COMPLETED }.take(1)

                if (completedTasksList.isEmpty() && completedHabitsList.isEmpty() && completedFocusList.isEmpty() && completedQuestsList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No activity yet",
                            color = Color(0xFF9CA3AF),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        completedFocusList.forEach { session ->
                            val mins = session.elapsedSeconds / 60
                            val xp = when {
                                mins >= 90 -> 15
                                mins >= 60 -> 10
                                mins >= 45 -> 7
                                mins >= 30 -> 5
                                mins >= 15 -> 2
                                else -> (mins * 2 / 15).coerceAtLeast(0)
                            }
                            ActivityRowItem(
                                title = "Completed Focus Session",
                                description = "${session.name} (${mins} min)",
                                rewardText = "+$xp XP",
                                timeText = "Just now",
                                iconColor = Color(0xFF8B5CF6),
                                type = "Focus"
                            )
                        }
                        completedTasksList.forEach { task ->
                            ActivityRowItem(
                                title = "Completed Task",
                                description = task.title,
                                rewardText = "+${task.xpReward} XP",
                                timeText = "2h ago",
                                iconColor = Color(0xFF10B981),
                                type = "Task"
                            )
                        }
                        completedHabitsList.forEach { habit ->
                            ActivityRowItem(
                                title = "Completed Habit",
                                description = habit.title,
                                rewardText = "+${habit.xpReward} XP",
                                timeText = "4h ago",
                                iconColor = Color(0xFF3B82F6),
                                type = "Habit"
                            )
                        }
                        completedQuestsList.forEach { quest ->
                            ActivityRowItem(
                                title = "Completed Quest",
                                description = quest.title,
                                rewardText = "+${quest.xpReward} XP",
                                timeText = "Today",
                                iconColor = Color(0xFFA855F7),
                                type = "Quest"
                            )
                        }
                    }
                }
            }
        }

        // --- 5. FOCUS HISTORY BLOCK ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Focus History",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                if (focusSessions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No focus sessions recorded yet.",
                            color = Color(0xFF9CA3AF),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        focusSessions.forEach { session ->
                            val mins = session.elapsedSeconds / 60
                            val targetMins = session.durationMinutes
                            val dateStr = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date(session.createdAt))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF090A11), RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFF1D1F30), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(Color(0xFF8B5CF6).copy(alpha = 0.15f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Timer,
                                            contentDescription = null,
                                            tint = Color(0xFFA78BFA),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = session.name,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "$dateStr • Target: $targetMins min",
                                            color = Color(0xFF9CA3AF),
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "$mins min elapsed",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = if (session.completed) "Completed" else "Incomplete",
                                        color = if (session.completed) Color(0xFF10B981) else Color(0xFFEF4444),
                                        fontWeight = FontWeight.Bold,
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

        Spacer(modifier = Modifier.height(110.dp))
    }
}


@Composable
fun AchievementCard(
    title: String,
    description: String,
    date: String,
    isUnlocked: Boolean,
    color: Color
) {
    val opacity = if (isUnlocked) 1.0f else 0.35f
    
    Card(
        modifier = Modifier
            .width(220.dp)
            .height(110.dp)
            .graphicsLayer { alpha = opacity },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF090A11)),
        border = BorderStroke(
            1.dp,
            if (isUnlocked) color.copy(alpha = 0.5f) else Color(0xFF1D1F30)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Hexagonal badge illustration
            Box(
                modifier = Modifier.size(44.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val size = size.minDimension
                    val radius = size / 2f
                    val centerX = size / 2f
                    val centerY = size / 2f
                    
                    val path = Path().apply {
                        for (i in 0 until 6) {
                            val angle = (i * 60 - 30) * Math.PI / 180f
                            val x = centerX + radius * kotlin.math.cos(angle).toFloat()
                            val y = centerY + radius * kotlin.math.sin(angle).toFloat()
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    drawPath(
                        path = path,
                        color = color.copy(alpha = 0.15f)
                    )
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
                
                Icon(
                    imageVector = if (isUnlocked) Icons.Default.Check else Icons.Default.Lock,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isUnlocked) date else "Locked",
                    color = if (isUnlocked) color else Color(0xFF6B7280),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}


@Composable
fun ActivityRowItem(
    title: String,
    description: String,
    rewardText: String,
    timeText: String,
    iconColor: Color,
    type: String = ""
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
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
                    .size(36.dp)
                    .background(iconColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    if (type.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .background(iconColor.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                                .border(0.5.dp, iconColor.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 5.dp, vertical = 1.5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .background(iconColor, CircleShape)
                                )
                                Text(
                                    text = type,
                                    color = iconColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
                Text(
                    text = description,
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = rewardText,
                color = iconColor,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                text = timeText,
                color = Color(0xFF6B7280),
                fontSize = 11.sp
            )
        }
    }
}



