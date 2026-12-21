package com.example.features.planner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.LocalStrings
import com.example.models.PlannerItem
import com.example.models.PlannerItemStatus
import com.example.viewmodels.PlannerViewModel

@Composable
fun TodayPlanCard(
    items: List<PlannerItem>,
    currentTimeMinutes: Int,
    todayDate: String,
    onOpenPlanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    // Determine effective status for each item today
    val scheduledItems = remember(items, currentTimeMinutes, todayDate) {
        items.filter { it.startTime.isNotBlank() }.sortedBy { PlannerViewModel.parseTimeToMinutes(it.startTime) }
    }

    val currentTask = remember(scheduledItems, currentTimeMinutes, todayDate) {
        scheduledItems.firstOrNull { item ->
            PlannerViewModel.getEffectiveStatus(item, todayDate, todayDate, currentTimeMinutes) == PlannerItemStatus.CURRENT
        }
    }

    val nextTask = remember(scheduledItems, currentTimeMinutes, todayDate, currentTask) {
        scheduledItems.firstOrNull { item ->
            item.id != currentTask?.id &&
            item.status != PlannerItemStatus.COMPLETED &&
            item.status != PlannerItemStatus.SKIPPED &&
            PlannerViewModel.parseTimeToMinutes(item.startTime) >= currentTimeMinutes
        } ?: scheduledItems.firstOrNull { item ->
            // fallback to any uncompleted item that starts in the future or is planned
            item.id != currentTask?.id &&
            item.status == PlannerItemStatus.PLANNED &&
            PlannerViewModel.parseTimeToMinutes(item.startTime) > (currentTask?.let { PlannerViewModel.parseTimeToMinutes(it.endTime) } ?: 0)
        }
    }

    val totalCount = items.size
    val completedCount = items.count { it.status == PlannerItemStatus.COMPLETED }
    val allCompleted = totalCount > 0 && completedCount == totalCount

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color(0xFF8D6EFD))
            ) {
                onOpenPlanner()
            }
            .testTag("today_plan_card"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
        border = BorderStroke(1.dp, Color(0xFF1D1F30)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Header Row: Title & Action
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
                            .size(22.dp)
                            .background(Color(0xFF8D6EFD).copy(alpha = 0.15f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Planner",
                            tint = Color(0xFFB593FF),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = s.todaysPlan,
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = s.planDay,
                        color = Color(0xFF8D6EFD),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = s.planner,
                        tint = Color(0xFF8D6EFD),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when {
                // State 1: No plans for today
                totalCount == 0 -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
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
                                    .background(Color(0xFF1F2133), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = Color(0xFF6B7280),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = s.noPlansForToday,
                                    color = Color(0xFFE5E7EB),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = s.tapToScheduleTasksHabits,
                                    color = Color(0xFF6B7280),
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Text(
                            text = s.planYourDay,
                            color = Color(0xFF8D6EFD),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // State 2: All tasks completed
                allCompleted -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(0xFF10B981).copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.allPlannedTasksCompleted,
                                color = Color(0xFFF3F4F6),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = s.itemsDoneTodayFormat(completedCount, totalCount),
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = s.viewSchedule,
                            color = Color(0xFF8D6EFD),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // State 3: Normal display with NOW and/or NEXT
                else -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Current Task (NOW)
                        if (currentTask != null) {
                            PlanItemRow(
                                badgeText = s.nowBadge,
                                badgeColor = Color(0xFF8D6EFD),
                                badgeBgColor = Color(0xFF8D6EFD).copy(alpha = 0.2f),
                                item = currentTask
                            )
                        }

                        // Next Task (NEXT)
                        if (nextTask != null) {
                            PlanItemRow(
                                badgeText = s.nextBadge,
                                badgeColor = Color(0xFF38BDF8),
                                badgeBgColor = Color(0xFF38BDF8).copy(alpha = 0.15f),
                                item = nextTask
                            )
                        } else if (currentTask == null) {
                            // If no NOW and no future NEXT, but there are uncompleted items (e.g. missed)
                            val firstUncompleted = scheduledItems.firstOrNull { it.status != PlannerItemStatus.COMPLETED && it.status != PlannerItemStatus.SKIPPED }
                            if (firstUncompleted != null) {
                                PlanItemRow(
                                    badgeText = s.upcomingBadge,
                                    badgeColor = Color(0xFFF59E0B),
                                    badgeBgColor = Color(0xFFF59E0B).copy(alpha = 0.15f),
                                    item = firstUncompleted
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
private fun PlanItemRow(
    badgeText: String,
    badgeColor: Color,
    badgeBgColor: Color,
    item: PlannerItem
) {
    val s = LocalStrings.current
    val categoryIcon = getPlannerIcon(item.iconName, item.category)
    val categoryColor = Color(item.colorHex)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF161826), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Badge: NOW / NEXT
        Box(
            modifier = Modifier
                .background(badgeBgColor, RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badgeText,
                color = badgeColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )
        }

        // Category Icon
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(categoryColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = categoryIcon,
                contentDescription = null,
                tint = categoryColor,
                modifier = Modifier.size(16.dp)
            )
        }

        // Title
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = formatCleanPlanTitle(item.title),
                color = Color(0xFFF3F4F6),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Time range e.g. "14:00 – 15:00" or single time "18:00"
        val timeDisplay = when {
            item.startTime.isBlank() -> s.unscheduled
            item.endTime.isBlank() || item.endTime == item.startTime -> item.startTime
            else -> "${item.startTime} – ${item.endTime}"
        }
        Text(
            text = timeDisplay,
            color = Color(0xFF9CA3AF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

fun getPlannerIcon(iconName: String, category: String): ImageVector {
    val key = iconName.ifEmpty { category }
    return when (key.lowercase()) {
        "study", "code", "book", "school" -> Icons.Default.School
        "gym", "fitness", "exercise", "workout" -> Icons.Default.FitnessCenter
        "work", "business" -> Icons.Default.Work
        "routine", "clean", "habit" -> Icons.Default.AutoAwesome
        "vitamins", "health", "water", "meditate", "sleep" -> Icons.Default.Spa
        else -> Icons.Default.MenuBook
    }
}

fun formatCleanPlanTitle(text: String, maxChars: Int = 21): String {
    if (text.length <= maxChars) return text
    val slice = text.take(maxChars)
    val lastSpace = slice.lastIndexOf(' ')
    return if (lastSpace >= 8) {
        slice.substring(0, lastSpace).trimEnd { it == ' ' || it == '&' || it == '-' || it == ',' } + "..."
    } else {
        slice.trimEnd() + "..."
    }
}

