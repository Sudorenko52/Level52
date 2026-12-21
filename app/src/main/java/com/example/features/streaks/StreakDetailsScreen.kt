package com.example.features.streaks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.unit.sp
import com.example.models.StreakItem
import com.example.models.StreakStatus
import com.example.utils.PlannerDateHelper
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StreakDetailsScreen(
    streak: StreakItem,
    onBack: () -> Unit,
    onCompleteToday: () -> Unit,
    onUncompleteToday: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayIso = remember { PlannerDateHelper.getTodayIso() }
    val isCompletedToday = streak.isCompletedOn(todayIso)
    val status = streak.getDynamicStatus(todayIso)

    var showDeleteConfirm by remember { mutableStateOf(false) }

    // Emoji icon lookup
    val iconEmoji = remember(streak.iconName) {
        STREAK_ICON_OPTIONS.find { it.first == streak.iconName }?.second ?: "🔥"
    }

    // Generate 35 calendar days ending on Sunday of current week (5 full weeks)
    val calendarDays = remember(streak.completionDates, todayIso) {
        val days = mutableListOf<CalendarDayInfo>()
        val cal = Calendar.getInstance()
        // Find end of current week (Sunday)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun, 2=Mon..
        val daysUntilSunday = if (dayOfWeek == Calendar.SUNDAY) 0 else (Calendar.SUNDAY + 7 - dayOfWeek) % 7
        cal.add(Calendar.DAY_OF_YEAR, daysUntilSunday)

        // Generate 35 days in reverse, then reverse to chronological
        for (i in 0 until 35) {
            val iso = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(cal.time)
            val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            val isToday = iso == todayIso
            val isDone = streak.isCompletedOn(iso)
            val isFuture = iso > todayIso
            days.add(0, CalendarDayInfo(iso = iso, dayNumber = dayOfMonth, isToday = isToday, isDone = isDone, isFuture = isFuture))
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        days
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF090A0F),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = streak.name,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("streak_details_back")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_streak_button")) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = Color(0xFFA78BFA)
                        )
                    }
                    IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.testTag("delete_streak_button")) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color(0xFFEF4444)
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
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131522)),
                border = BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(Color(0xFF8B5CF6).copy(alpha = 0.5f), Color(0xFF1E2034))
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Big glowing icon
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color(streak.colorHex).copy(alpha = 0.35f),
                                        Color(0xFF1A1C2C)
                                    )
                                )
                            )
                            .border(BorderStroke(2.dp, Color(streak.colorHex).copy(alpha = 0.8f)), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = iconEmoji, fontSize = 34.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = streak.name,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${streak.formatFrequency(isUk = false)} • Goal: ${streak.goalDescription}",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Status Pill
                    val (statusBg, statusBorder, statusColor, statusText) = when (status) {
                        StreakStatus.ACTIVE -> Quadruple(
                            Color(0xFF10B981).copy(alpha = 0.2f),
                            Color(0xFF10B981),
                            Color(0xFF34D399),
                            "ACTIVE • Completed Today"
                        )
                        StreakStatus.AT_RISK -> Quadruple(
                            Color(0xFFF59E0B).copy(alpha = 0.2f),
                            Color(0xFFF59E0B),
                            Color(0xFFFBBF24),
                            "AT RISK • Action needed today"
                        )
                        StreakStatus.BROKEN -> Quadruple(
                            Color(0xFFEF4444).copy(alpha = 0.2f),
                            Color(0xFFEF4444),
                            Color(0xFFF87171),
                            "BROKEN — 0 days"
                        )
                    }

                    Surface(
                        color = statusBg,
                        border = BorderStroke(1.dp, statusBorder),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = statusText,
                            color = statusColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Statistics Grid (Current, Best, Total Days)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Current Streak
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = "🔥",
                    value = "${streak.currentStreak}",
                    unit = "days",
                    label = "Current",
                    accentColor = Color(0xFFFF6D00)
                )

                // Best Streak
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = "🏆",
                    value = "${streak.bestStreak}",
                    unit = "days",
                    label = "Best",
                    accentColor = Color(0xFFFFD54F)
                )

                // Total Completions
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = "📅",
                    value = "${streak.totalCompletions}",
                    unit = "days",
                    label = "Total Days",
                    accentColor = Color(0xFFA78BFA)
                )
            }

            // Dates summary info
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131522)),
                border = BorderStroke(1.dp, Color(0xFF1E2034))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Current Series Started:", color = Color(0xFF94A3B8), fontSize = 13.sp)
                        Text(streak.streakStartDate ?: "Not started", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    HorizontalDivider(color = Color(0xFF1E2034), thickness = 0.5.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Last Completed:", color = Color(0xFF94A3B8), fontSize = 13.sp)
                        Text(
                            text = if (streak.lastCompletedDate == todayIso) "Today ✓" else (streak.lastCompletedDate ?: "Never"),
                            color = if (streak.lastCompletedDate == todayIso) Color(0xFF10B981) else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Tags (compact chip block if tags exist)
            if (streak.tags.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131522)),
                    border = BorderStroke(1.dp, Color(0xFF1E2034))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Tags",
                            color = Color(0xFFA78BFA),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            streak.tags.forEach { tag ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF8B5CF6).copy(alpha = 0.16f))
                                        .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        color = Color(0xFFE2E8F0),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 35-Day Interactive Calendar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131522)),
                border = BorderStroke(1.dp, Color(0xFF1E2034))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "History (Last 35 Days)",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Day of week headers (M T W T F S S)
                    val dayHeaders = listOf("M", "T", "W", "T", "F", "S", "S")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        dayHeaders.forEach { header ->
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = header,
                                    color = Color(0xFF64748B),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // 5x7 Calendar Grid
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        calendarDays.chunked(7).forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                week.forEach { dayInfo ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(3.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                when {
                                                    dayInfo.isDone -> Color(0xFF10B981) // 🟩 Completed
                                                    dayInfo.isToday -> Color(0xFF1E2034) // 🟣 Today ring
                                                    dayInfo.isFuture -> Color(0xFF0F111A)
                                                    else -> Color(0xFFEF4444).copy(alpha = 0.2f) // 🟥 Missed
                                                }
                                            )
                                            .border(
                                                BorderStroke(
                                                    when {
                                                        dayInfo.isToday -> 2.dp
                                                        dayInfo.isDone -> 1.dp
                                                        dayInfo.isFuture -> 0.5.dp
                                                        else -> 1.dp
                                                    },
                                                    when {
                                                        dayInfo.isToday -> Color(0xFFA78BFA)
                                                        dayInfo.isDone -> Color(0xFF34D399)
                                                        dayInfo.isFuture -> Color(0xFF23273D)
                                                        else -> Color(0xFFEF4444).copy(alpha = 0.6f)
                                                    }
                                                ),
                                                RoundedCornerShape(8.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (dayInfo.isDone) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "${dayInfo.dayNumber}",
                                                color = if (dayInfo.isToday) Color(0xFFA78BFA) else if (dayInfo.isFuture) Color(0xFF334155) else Color(0xFFF87171),
                                                fontSize = 11.sp,
                                                fontWeight = if (dayInfo.isToday || !dayInfo.isFuture) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Legend
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendItem(color = Color(0xFF10B981), label = "Done")
                        LegendItem(color = Color(0xFFEF4444).copy(alpha = 0.25f), label = "Missed", borderColor = Color(0xFFEF4444).copy(alpha = 0.7f))
                        LegendItem(color = Color(0xFF1E2034), label = "Today", borderColor = Color(0xFFA78BFA))
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Big Glowing Complete Button
            if (!isCompletedToday) {
                Button(
                    onClick = onCompleteToday,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("complete_streak_today_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8B5CF6),
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color(0xFFFFD54F))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Complete for Today (+15 XP)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onUncompleteToday,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("uncomplete_streak_today_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, Color(0xFF10B981)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFF10B981).copy(alpha = 0.15f),
                        contentColor = Color(0xFF34D399)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color(0xFF10B981))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Completed for Today ✓ (Tap to undo)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = Color(0xFF131522),
            title = { Text("Delete Streak", color = Color.White, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete '${streak.name}'? Its history will be lost.", color = Color(0xFF94A3B8)) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = Color(0xFF94A3B8))
                }
            }
        )
    }
}

@Composable
private fun StatCard(
    icon: String,
    value: String,
    unit: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131522)),
        border = BorderStroke(1.dp, Color(0xFF1E2034))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    color = accentColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = unit,
                    color = Color(0xFF94A3B8),
                    fontSize = 10.sp,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = Color(0xFF64748B),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    borderColor: Color? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
                .then(
                    if (borderColor != null) Modifier.border(1.dp, borderColor, RoundedCornerShape(4.dp))
                    else Modifier
                )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, color = Color(0xFF94A3B8), fontSize = 11.sp)
    }
}

private data class CalendarDayInfo(
    val iso: String,
    val dayNumber: Int,
    val isToday: Boolean,
    val isDone: Boolean,
    val isFuture: Boolean
)

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
