package com.example.features.home

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.Habit
import com.example.MainQuest
import com.example.PriorityLevel
import com.example.PriorityTask
import com.example.Quest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ProgressCategory(val displayName: String, val color: Color, val icon: ImageVector) {
    TASKS("Tasks", Color(0xFF60A5FA), Icons.Default.TaskAlt),
    HABITS("Habits", Color(0xFFF59E0B), Icons.Default.Whatshot),
    PRIORITIES("Priorities", Color(0xFFEF4444), Icons.Default.PriorityHigh)
}

data class TodayItemData(
    val id: String,
    val title: String,
    val category: ProgressCategory,
    val isCompleted: Boolean,
    val onToggle: () -> Unit,
    val onClick: () -> Unit
)

@Composable
fun TodayProgressScreen(
    priorities: List<PriorityTask>,
    habits: List<Habit>,
    mainQuest: MainQuest?,
    quests: List<Quest>,
    onBack: () -> Unit,
    onOpenTask: (PriorityTask) -> Unit = {},
    onOpenHabit: (Habit) -> Unit = {},
    onOpenQuest: (String) -> Unit = {},
    onToggleTask: (String) -> Unit = {},
    onToggleHabit: (String, Boolean) -> Unit = { _, _ -> },
    onCompleteQuest: (String) -> Unit = {}
) {
    val todayIso = com.example.utils.rememberCurrentLocalDateIso()
    val todayTasksAll = remember(priorities, todayIso) {
        priorities.filter {
            com.example.utils.PlannerDateHelper.classifyTaskDate(it.date, it.createdAt, todayIso) ==
                com.example.utils.TaskDateBucket.TODAY ||
                it.date.equals("Daily", ignoreCase = true)
        }
    }
    val priorityTasks = remember(todayTasksAll) {
        todayTasksAll.filter { it.level == PriorityLevel.CRITICAL || it.level == PriorityLevel.IMPORTANT }
    }
    val regularTasks = remember(todayTasksAll) {
        todayTasksAll.filter { it.level == PriorityLevel.NORMAL }
    }

    val completedPrioritiesCount = priorityTasks.count { it.completed }
    val totalPrioritiesCount = priorityTasks.size

    val completedTasksCount = regularTasks.count { it.completed }
    val totalTasksCount = regularTasks.size

    // 2. Habits
    val completedHabitsCount = habits.count { it.completed }
    val totalHabitsCount = habits.size

    // Overall Progress Calculation:
    // Today's Progress = (Completed Tasks + Completed Habits + Completed Priorities) / (Total Tasks + Total Habits + Total Priorities) × 100%
    // Quests are completely excluded from this formula per requirements!
    val totalDailyTasksCount = totalTasksCount + totalHabitsCount + totalPrioritiesCount
    val completedDailyTasksCount = completedTasksCount + completedHabitsCount + completedPrioritiesCount
    val progressPercent = if (totalDailyTasksCount > 0) {
        ((completedDailyTasksCount.toFloat() / totalDailyTasksCount.toFloat()) * 100).toInt().coerceIn(0, 100)
    } else {
        0
    }

    // Build unified item list (Only Priorities, Tasks, Habits - Quests strictly excluded!)
    val allItems = remember(priorities, habits) {
        buildList {
            // Priorities
            priorityTasks.forEach { task ->
                add(
                    TodayItemData(
                        id = task.id,
                        title = task.title,
                        category = ProgressCategory.PRIORITIES,
                        isCompleted = task.completed,
                        onToggle = { onToggleTask(task.id) },
                        onClick = { onOpenTask(task) }
                    )
                )
            }
            // Regular Tasks
            regularTasks.forEach { task ->
                add(
                    TodayItemData(
                        id = task.id,
                        title = task.title,
                        category = ProgressCategory.TASKS,
                        isCompleted = task.completed,
                        onToggle = { onToggleTask(task.id) },
                        onClick = { onOpenTask(task) }
                    )
                )
            }
            // Habits
            habits.forEach { habit ->
                add(
                    TodayItemData(
                        id = habit.id,
                        title = habit.title,
                        category = ProgressCategory.HABITS,
                        isCompleted = habit.completed,
                        onToggle = { onToggleHabit(habit.id, !habit.completed) },
                        onClick = { onOpenHabit(habit) }
                    )
                )
            }
        }
    }

    val completedItems = remember(allItems) { allItems.filter { it.isCompleted } }
    val remainingItems = remember(allItems) { allItems.filter { !it.isCompleted } }

    val formattedDate = remember {
        val sdf = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        sdf.format(Date())
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progressPercent / 100f,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "progress_circle"
    )

    val topSafePadding = com.example.ui.components.getTopSafePadding(12.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090A11))
    ) {
        // --- TOP BAR ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = topSafePadding, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(42.dp)
                    .background(Color(0xFF161726), CircleShape)
                    .border(1.dp, Color(0xFF26203D), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Today's Progress",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp
                )
                Text(
                    text = "Today • $formattedDate",
                    color = Color(0xFF9CA3AF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // --- SCROLLABLE CONTENT ---
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- 1. MAIN CIRCULAR PROGRESS INDICATOR ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
                    border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(160.dp)
                        ) {
                            Canvas(modifier = Modifier.size(150.dp)) {
                                val strokeWidthPx = 13.dp.toPx()
                                val arcSize = Size(size.width - strokeWidthPx, size.height - strokeWidthPx)
                                val topLeft = Offset(strokeWidthPx / 2f, strokeWidthPx / 2f)

                                // Track
                                drawArc(
                                    color = Color(0xFF1E2032),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                                )

                                // Active progress
                                if (animatedProgress > 0f) {
                                    drawArc(
                                        brush = Brush.sweepGradient(
                                            listOf(
                                                Color(0xFF7C3AED),
                                                Color(0xFF8D6EFD),
                                                Color(0xFFB593FF),
                                                Color(0xFF00E0FF),
                                                Color(0xFF7C3AED)
                                            )
                                        ),
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedProgress,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$progressPercent%",
                                    color = Color.White,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-1).sp
                                )
                                Text(
                                    text = "Completed today",
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // --- 2. DETAILED STATS (CATEGORY BREAKDOWN) ---
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "CATEGORIES",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CategoryProgressCard(
                            title = "Priorities",
                            completed = completedPrioritiesCount,
                            total = totalPrioritiesCount,
                            category = ProgressCategory.PRIORITIES,
                            modifier = Modifier.weight(1f)
                        )
                        CategoryProgressCard(
                            title = "Tasks",
                            completed = completedTasksCount,
                            total = totalTasksCount,
                            category = ProgressCategory.TASKS,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    CategoryProgressCard(
                        title = "Habits",
                        completed = completedHabitsCount,
                        total = totalHabitsCount,
                        category = ProgressCategory.HABITS,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // --- 3. COMPLETED TODAY LIST ---
            item {
                TaskSectionCard(
                    title = "Completed Today",
                    count = completedItems.size,
                    headerIcon = Icons.Default.CheckCircle,
                    headerIconTint = Color(0xFF10B981),
                    badgeBg = Color(0xFF10B981).copy(alpha = 0.15f),
                    badgeText = Color(0xFF10B981),
                    items = completedItems,
                    emptyMessage = "No completed tasks yet today",
                    isCompletedSection = true
                )
            }

            // --- 4. REMAINING LIST ---
            item {
                TaskSectionCard(
                    title = "Remaining",
                    count = remainingItems.size,
                    headerIcon = Icons.Outlined.RadioButtonUnchecked,
                    headerIconTint = Color(0xFFA78BFA),
                    badgeBg = Color(0xFF8D6EFD).copy(alpha = 0.15f),
                    badgeText = Color(0xFFA78BFA),
                    items = remainingItems,
                    emptyMessage = "All done for today! 🎉",
                    isCompletedSection = false
                )
            }

            // Bottom space for floating bottom bar
            item {
                Spacer(modifier = Modifier.height(110.dp))
            }
        }
    }
}

@Composable
private fun CategoryProgressCard(
    title: String,
    completed: Int,
    total: Int,
    category: ProgressCategory,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val progress = if (total > 0) (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "cat_progress_${category.name}"
    )

    Card(
        modifier = modifier.then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = category.color)
                ) { onClick() }
            } else {
                Modifier
            }
        ),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
        border = BorderStroke(1.dp, Color(0xFF1D1F30)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(category.color.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = title,
                            tint = category.color,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = "$completed / $total",
                    color = if (completed == total && total > 0) Color(0xFF10B981) else Color(0xFF9CA3AF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = category.color,
                trackColor = Color(0xFF1D1F30)
            )
        }
    }
}

@Composable
private fun TaskSectionCard(
    title: String,
    count: Int,
    headerIcon: ImageVector,
    headerIconTint: Color,
    badgeBg: Color,
    badgeText: Color,
    items: List<TodayItemData>,
    emptyMessage: String,
    isCompletedSection: Boolean
) {
    var isExpanded by remember { mutableStateOf(false) }
    val isCollapsible = isCompletedSection && items.size > 3
    val displayedItems = if (isCollapsible && !isExpanded) items.take(3) else items

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
        border = BorderStroke(1.dp, Color(0xFF1D1F30)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = headerIcon,
                        contentDescription = null,
                        tint = headerIconTint,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .background(badgeBg, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = count.toString(),
                        color = badgeText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emptyMessage,
                        color = Color(0xFF6B7280),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Column(
                    modifier = Modifier.animateContentSize(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    displayedItems.forEach { item ->
                        TodayItemRow(
                            item = item,
                            isCompletedSection = isCompletedSection
                        )
                    }

                    if (isCollapsible) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = Color(0xFF8D6EFD))
                                ) {
                                    isExpanded = !isExpanded
                                }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isExpanded) "Show less" else "Show more",
                                color = Color(0xFFA78BFA),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isExpanded) "Show less" else "Show more",
                                tint = Color(0xFFA78BFA),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayItemRow(
    item: TodayItemData,
    isCompletedSection: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF161726).copy(alpha = 0.6f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = item.category.color)
            ) {
                item.onClick()
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = false, radius = 16.dp, color = if (isCompletedSection) Color(0xFF10B981) else Color(0xFF8D6EFD))
                ) {
                    item.onToggle()
                },
            contentAlignment = Alignment.Center
        ) {
            if (isCompletedSection) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Completed",
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = "Remaining",
                    tint = Color(0xFF8D6EFD),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Text(
            text = item.title,
            color = if (isCompletedSection) Color(0xFF9CA3AF) else Color.White,
            fontSize = 14.sp,
            fontWeight = if (isCompletedSection) FontWeight.Normal else FontWeight.SemiBold,
            textDecoration = if (isCompletedSection) TextDecoration.LineThrough else TextDecoration.None,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        // Category Tag
        Box(
            modifier = Modifier
                .background(item.category.color.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = item.category.displayName,
                color = item.category.color,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
