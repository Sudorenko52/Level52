package com.example.features.streaks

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.Habit
import com.example.PriorityTask
import com.example.models.StreakItem
import com.example.models.StreakStatus
import com.example.services.StreakManager
import com.example.ui.components.StreaksModuleIcon
import com.example.utils.PlannerDateHelper
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreaksScreen(
    onBack: () -> Unit,
    availableHabits: List<Habit> = emptyList(),
    availableTasks: List<PriorityTask> = emptyList(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val streakManager = remember { StreakManager.getInstance(context) }
    val streaks by streakManager.streaks.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var streakToEdit by remember { mutableStateOf<StreakItem?>(null) }
    var selectedStreakId by remember { mutableStateOf<String?>(null) }

    val todayIso = remember { PlannerDateHelper.getTodayIso() }

    // Aggregate statistics
    val activeStreaksCount = remember(streaks, todayIso) {
        streaks.count { it.getDynamicStatus(todayIso) != StreakStatus.BROKEN }
    }
    val longestStreak = remember(streaks) {
        streaks.maxOfOrNull { it.bestStreak } ?: 0
    }
    val totalDays = remember(streaks) {
        streaks.sumOf { it.totalCompletions }
    }

    // If viewing details of a streak
    val selectedStreak = streaks.find { it.id == selectedStreakId }
    if (selectedStreak != null) {
        StreakDetailsScreen(
            streak = selectedStreak,
            onBack = { selectedStreakId = null },
            onCompleteToday = {
                streakManager.recordCompletion(selectedStreak.id, todayIso)
            },
            onUncompleteToday = {
                streakManager.uncompleteToday(selectedStreak.id, todayIso)
            },
            onEdit = {
                streakToEdit = selectedStreak
                showCreateDialog = true
            },
            onDelete = {
                streakManager.deleteStreak(selectedStreak.id)
                selectedStreakId = null
            }
        )
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF090A0F),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StreaksModuleIcon(size = 26.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "STREAKS",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("streaks_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            streakToEdit = null
                            showCreateDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF8B5CF6)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("create_streak_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Create", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF090A0F)
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 40.dp)
        ) {
            // Header Statistics Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131522)),
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFFF6D00).copy(alpha = 0.4f),
                                Color(0xFF8B5CF6).copy(alpha = 0.5f)
                            )
                        )
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Active Streaks
                        StatHeaderItem(
                            emoji = "🔥",
                            value = "$activeStreaksCount",
                            label = "Active Streaks",
                            accentColor = Color(0xFFFF6D00)
                        )

                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .width(1.dp)
                                .background(Color(0xFF2E334D))
                        )

                        // Longest Streak
                        StatHeaderItem(
                            emoji = "🏆",
                            value = "$longestStreak",
                            label = "Best Streak",
                            accentColor = Color(0xFFFFD54F)
                        )

                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .width(1.dp)
                                .background(Color(0xFF2E334D))
                        )

                        // Total Days
                        StatHeaderItem(
                            emoji = "📅",
                            value = "$totalDays",
                            label = "Total Days",
                            accentColor = Color(0xFFA78BFA)
                        )
                    }
                }
            }

            // Streak Cards List
            if (streaks.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🔥", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "No active streaks yet",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Create a streak to build daily momentum and earn rewards.",
                                color = Color(0xFF94A3B8),
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    streakToEdit = null
                                    showCreateDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6))
                            ) {
                                Text("+ Create First Streak", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(streaks, key = { it.id }) { streak ->
                    StreakCard(
                        streak = streak,
                        todayIso = todayIso,
                        onClick = { selectedStreakId = streak.id },
                        onQuickToggle = {
                            if (!streak.isCompletedOn(todayIso)) {
                                streakManager.recordCompletion(streak.id, todayIso, awardXpIfAutonomous = true)
                            }
                        }
                    )
                }
            }
        }
    }

    // Create / Edit Dialog
    if (showCreateDialog) {
        CreateStreakDialog(
            initialStreak = streakToEdit,
            availableHabits = availableHabits,
            availableTasks = availableTasks,
            onDismiss = {
                showCreateDialog = false
                streakToEdit = null
            },
            onSave = { name, iconName, colorHex, frequencyType, selectedDays, goalDescription, tags, linkedType, linkedId ->
                if (streakToEdit != null) {
                    streakManager.updateStreak(
                        streakToEdit!!.copy(
                            name = name,
                            iconName = iconName,
                            colorHex = colorHex,
                            frequencyType = frequencyType,
                            selectedDays = selectedDays,
                            goalDescription = goalDescription,
                            tags = tags,
                            linkedType = linkedType,
                            linkedId = linkedId
                        )
                    )
                } else {
                    streakManager.createStreak(
                        name = name,
                        iconName = iconName,
                        colorHex = colorHex,
                        frequencyType = frequencyType,
                        selectedDays = selectedDays,
                        goalDescription = goalDescription,
                        tags = tags,
                        linkedType = linkedType,
                        linkedId = linkedId
                    )
                }
                showCreateDialog = false
                streakToEdit = null
            }
        )
    }
}

@Composable
private fun StatHeaderItem(
    emoji: String,
    value: String,
    label: String,
    accentColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = value,
                color = accentColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = Color(0xFF94A3B8),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun StreakCard(
    streak: StreakItem,
    todayIso: String,
    onClick: () -> Unit,
    onQuickToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompletedToday = streak.isCompletedOn(todayIso)
    val status = streak.getDynamicStatus(todayIso)

    val iconEmoji = remember(streak.iconName) {
        STREAK_ICON_OPTIONS.find { it.first == streak.iconName }?.second ?: "🔥"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("streak_card_${streak.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131522)),
        border = BorderStroke(
            1.dp,
            if (isCompletedToday) Color(0xFF8B5CF6).copy(alpha = 0.6f) else Color(0xFF1E2034)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top Row: Icon + Title + Frequency and Quick Check Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(streak.colorHex).copy(alpha = 0.18f))
                        .border(
                            BorderStroke(1.dp, Color(streak.colorHex).copy(alpha = 0.5f)),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = iconEmoji, fontSize = 24.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Title + Frequency
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = streak.name,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${streak.formatFrequency(isUk = false)} • ${streak.goalDescription}",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Quick complete button
                IconButton(
                    onClick = onQuickToggle,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("quick_complete_${streak.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCompletedToday) Color(0xFF10B981) else Color(0xFF1E2034)
                            )
                            .border(
                                BorderStroke(
                                    1.5.dp,
                                    if (isCompletedToday) Color(0xFF34D399) else Color(0xFF333A56)
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = if (isCompletedToday) "Completed" else "Complete today",
                            tint = if (isCompletedToday) Color.White else Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (streak.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    streak.tags.take(3).forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF8B5CF6).copy(alpha = 0.16f))
                                .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 2.5.dp)
                        ) {
                            Text(
                                text = tag,
                                color = Color(0xFFE2E8F0),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    if (streak.tags.size > 3) {
                        Text(
                            text = "+${streak.tags.size - 3}",
                            color = Color(0xFF94A3B8),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Middle: Streak counters + Status pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "🔥 ${streak.currentStreak} days",
                        color = Color(0xFFFF6D00),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Best: ${streak.bestStreak} days",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp
                    )
                }

                // Status Badge
                val (statusBg, statusText, statusColor) = when (status) {
                    StreakStatus.ACTIVE -> Triple(Color(0xFF10B981).copy(alpha = 0.2f), "ACTIVE", Color(0xFF34D399))
                    StreakStatus.AT_RISK -> Triple(Color(0xFFF59E0B).copy(alpha = 0.2f), "AT RISK", Color(0xFFFBBF24))
                    StreakStatus.BROKEN -> Triple(Color(0xFFEF4444).copy(alpha = 0.2f), "BROKEN", Color(0xFFF87171))
                }

                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 7-day mini-history strip: ● ● ● ● ● ● ●
            // Mon Tue Wed Thu Fri Sat Sun
            WeekHistoryStrip(streak = streak, todayIso = todayIso)
        }
    }
}

@Composable
private fun WeekHistoryStrip(
    streak: StreakItem,
    todayIso: String
) {
    val weekDays = remember(streak.completionDates, streak.lastCompletedDate, todayIso) {
        val days = mutableListOf<WeekDayData>()
        val cal = Calendar.getInstance()
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        // Adjust to Monday of this week
        val daysSinceMonday = if (dayOfWeek == Calendar.SUNDAY) 6 else dayOfWeek - Calendar.MONDAY
        cal.add(Calendar.DAY_OF_YEAR, -daysSinceMonday)

        val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())

        for (i in 0 until 7) {
            val iso = sdf.format(cal.time)
            val isToday = iso == todayIso
            val isDone = streak.isCompletedOn(iso)
            val isFuture = iso > todayIso
            days.add(WeekDayData(dayName = dayNames[i], iso = iso, isToday = isToday, isDone = isDone, isFuture = isFuture))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        days
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0C0E17))
            .padding(vertical = 8.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        weekDays.forEach { item ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Dot ●
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                item.isDone -> Color(0xFF10B981)
                                item.isToday -> Color(0xFF1E2034)
                                item.isFuture -> Color(0xFF121420)
                                else -> Color(0xFFEF4444).copy(alpha = 0.25f)
                            }
                        )
                        .border(
                            BorderStroke(
                                if (item.isToday) 1.5.dp else 0.5.dp,
                                when {
                                    item.isDone -> Color(0xFF34D399)
                                    item.isToday -> Color(0xFFA78BFA)
                                    item.isFuture -> Color(0xFF2E334D)
                                    else -> Color(0xFFEF4444).copy(alpha = 0.7f)
                                }
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.isDone) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    } else if (!item.isToday && !item.isFuture) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444))
                        )
                    }
                }

                // Day name
                Text(
                    text = item.dayName,
                    color = when {
                        item.isToday -> Color(0xFFA78BFA)
                        item.isDone -> Color(0xFF34D399)
                        !item.isFuture -> Color(0xFFEF4444)
                        else -> Color(0xFF64748B)
                    },
                    fontSize = 10.sp,
                    fontWeight = if (item.isToday) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

private data class WeekDayData(
    val dayName: String,
    val iso: String,
    val isToday: Boolean,
    val isDone: Boolean,
    val isFuture: Boolean
)
