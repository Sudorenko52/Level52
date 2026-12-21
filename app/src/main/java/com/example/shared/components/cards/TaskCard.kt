package com.example.shared.components.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.example.PriorityTask
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity

@Composable
fun TaskCard(
    task: PriorityTask,
    onClick: () -> Unit,
    onProgressClick: () -> Unit,
    isNew: Boolean = false,
    onAnimationComplete: () -> Unit = {},
    todayIso: String = com.example.utils.PlannerDateHelper.getTodayIso()
) {
    val priorityColor = Color(task.level.colorHex)
    val displayPercent = (task.progress * 100).toInt()

    val entranceScale = remember(task.id, isNew) { Animatable(if (isNew) 0.85f else 1f) }
    val entranceAlpha = remember(task.id, isNew) { Animatable(if (isNew) 0f else 1f) }
    val entranceOffsetY = remember(task.id, isNew) { Animatable(if (isNew) 15f else 0f) }
    val glowAlpha = remember(task.id, isNew) { Animatable(if (isNew) 1f else 0f) }

    LaunchedEffect(task.id, isNew) {
        if (isNew) {
            launch {
                entranceScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium))
            }
            launch {
                entranceAlpha.animateTo(1f, tween(120))
            }
            launch {
                entranceOffsetY.animateTo(0f, tween(150))
            }
            delay(2000)
            glowAlpha.animateTo(0f, tween(500))
            onAnimationComplete()
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = entranceScale.value
                scaleY = entranceScale.value
                alpha = entranceAlpha.value
                translationY = entranceOffsetY.value.dp.toPx()
            }
            .drawWithContent {
                val alphaValue = glowAlpha.value
                if (alphaValue > 0f) {
                    // 1. Draw Neon Glow behind
                    val glowColor = Color(0xFF8D6EFD)
                    for (i in 1..5) {
                        drawRoundRect(
                            color = glowColor.copy(alpha = alphaValue * 0.12f / i),
                            topLeft = Offset(-i.dp.toPx(), -i.dp.toPx()),
                            size = Size(size.width + (i * 2).dp.toPx(), size.height + (i * 2).dp.toPx()),
                            cornerRadius = CornerRadius((16 + i).dp.toPx()),
                            style = Stroke(width = (i * 1.5f).dp.toPx())
                        )
                    }
                }

                // 2. Draw content
                drawContent()

                if (alphaValue > 0f) {
                    // 3. Draw thin purple border outline
                    val borderColor = Color(0xFF8D6EFD).copy(alpha = alphaValue * 0.8f)
                    drawRoundRect(
                        color = borderColor,
                        topLeft = Offset(0.5f.dp.toPx(), 0.5f.dp.toPx()),
                        size = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx()),
                        cornerRadius = CornerRadius(16.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                } else {
                    // Default border
                    drawRoundRect(
                        color = Color(0xFF1D1F30),
                        topLeft = Offset(0.5f.dp.toPx(), 0.5f.dp.toPx()),
                        size = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx()),
                        cornerRadius = CornerRadius(16.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0D17)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Priority Indicator Vertical Accent Line
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(108.dp)
                    .background(priorityColor)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Category Icon Container
                        val icon = when (task.iconName) {
                            "Gym" -> Icons.Default.FitnessCenter
                            "Book" -> Icons.Default.Book
                            "Clean" -> Icons.Default.Computer
                            "Code" -> Icons.Default.Code
                            "Water" -> Icons.Default.Opacity
                            "Work" -> Icons.Default.Work
                            "Study" -> Icons.Default.School
                            "Health" -> Icons.Default.Favorite
                            "Personal" -> Icons.Default.Person
                            "Other" -> Icons.Default.MoreHoriz
                            else -> Icons.Default.Star
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(priorityColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = task.iconName,
                                tint = priorityColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = task.title,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (task.status == com.example.TaskStatus.ARCHIVED_NOT_COMPLETED) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFEF4444).copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "✕ Not Completed",
                                            color = Color(0xFFEF4444),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else if (task.status == com.example.TaskStatus.ARCHIVED_COMPLETED || task.completed) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                            .border(1.dp, Color(0xFF10B981).copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "✓ Completed",
                                            color = Color(0xFF34D399),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    // Priority Label Badge
                                    Box(
                                        modifier = Modifier
                                            .background(priorityColor.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = task.level.displayName,
                                            color = priorityColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Date Info
                                val appLanguage = com.example.localization.LocalAppLanguage.current
                                val isNoDate = com.example.utils.PlannerDateHelper.isNoDate(task.date)
                                val dateDisplay = com.example.utils.PlannerDateHelper.formatForTaskDisplay(
                                    dateStr = task.date,
                                    language = appLanguage,
                                    todayIso = todayIso,
                                    createdAt = task.createdAt,
                                    isCompleted = task.completed || task.status == com.example.TaskStatus.ARCHIVED_COMPLETED
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = "Date",
                                        tint = if (isNoDate) Color(0xFF64748B) else Color(0xFF9CA3AF),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = dateDisplay,
                                        color = if (isNoDate) Color(0xFF64748B) else Color(0xFF9CA3AF),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                // Time Info
                                val isNoTime = com.example.utils.PlannerDateHelper.isNoSpecificTime(task.time)
                                if (!isNoDate && !isNoTime) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = "Time",
                                            tint = Color(0xFF9CA3AF),
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = task.time,
                                            color = Color(0xFF9CA3AF),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // XP and Coins Reward Display (on the top right of the card)
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "+${task.xpReward} XP",
                            color = Color(0xFF8D6EFD),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            com.example.ui.components.MonarchCoin(
                                size = 14.dp,
                                glow = true
                            )
                            Text(
                                text = "+${task.coinReward}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Progress Bar Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .background(Color(0xFF161726), CircleShape)
                            .clickable { onProgressClick() }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(task.progress)
                                .fillMaxHeight()
                                .background(priorityColor, CircleShape)
                        )
                    }
                    Text(
                        text = "$displayPercent%",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
