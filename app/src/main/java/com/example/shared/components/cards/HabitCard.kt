package com.example.shared.components.cards

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.Habit
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HabitCard(
    habit: Habit,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    isFirst: Boolean,
    isLast: Boolean,
    isNew: Boolean = false
) {
    val categoryColor = when (habit.iconName) {
        "Water" -> Color(0xFF4FC3F7)
        "Reading" -> Color(0xFFA78BFA)
        "Sleep" -> Color(0xFF7C3AED)
        "Nutrition" -> Color(0xFF22C55E)
        "Workout" -> Color(0xFFF97316)
        else -> Color(habit.colorHex)
    }

    val icon = when (habit.iconName) {
        "Water" -> Icons.Default.WaterDrop
        "Sleep" -> Icons.Default.Bedtime
        "Reading" -> Icons.Default.Book
        "Creatine" -> Icons.Default.Medication
        "Meditate" -> Icons.Default.Spa
        "Exercise" -> Icons.Default.FitnessCenter
        "Vitamins" -> Icons.Default.Medication
        else -> Icons.Default.Star
    }

    val isCompleted = habit.completed
    val initialProgress = if (habit.maxValue > 0) habit.currentValue / habit.maxValue else 0f

    val coroutineScope = rememberCoroutineScope()

    val buttonScale = remember { Animatable(1f) }
    val glowAlpha = remember { Animatable(0f) }
    val rippleScale = remember { Animatable(0f) }
    val rippleAlpha = remember { Animatable(0f) }

    val progressPercent = remember { Animatable(initialProgress) }
    val checkmarkScale = remember { Animatable(if (isCompleted) 1f else 0.7f) }
    val checkmarkAlpha = remember { Animatable(if (isCompleted) 1f else 0f) }

    val entranceScale = remember { Animatable(if (isNew) 0.85f else 1f) }
    val entranceAlpha = remember { Animatable(if (isNew) 0f else 1f) }
    val entranceOffsetY = remember { Animatable(if (isNew) 15f else 0f) }
    val initialGlow = remember { Animatable(if (isNew) 0.8f else 0f) }

    LaunchedEffect(isNew) {
        if (isNew) {
            launch {
                entranceScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium))
            }
            launch {
                entranceAlpha.animateTo(1f, tween(250))
            }
            launch {
                entranceOffsetY.animateTo(0f, tween(300))
            }
            delay(800)
            initialGlow.animateTo(0f, tween(300))
        }
    }

    LaunchedEffect(habit.currentValue, habit.maxValue, habit.completed) {
        val target = if (habit.maxValue > 0) habit.currentValue / habit.maxValue else 0f
        progressPercent.animateTo(
            targetValue = target,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
        )
        if (habit.completed) {
            checkmarkScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 500, delayMillis = 150, easing = EaseOutBack)
            )
            checkmarkAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 400, delayMillis = 150)
            )
        } else {
            checkmarkScale.animateTo(
                targetValue = 0.7f,
                animationSpec = tween(durationMillis = 250)
            )
            checkmarkAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 200)
            )
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("habit_row_${habit.id}")
            .graphicsLayer {
                scaleX = entranceScale.value
                scaleY = entranceScale.value
                alpha = entranceAlpha.value
                translationY = entranceOffsetY.value.dp.toPx()
            }
            .clickable(onClick = onClick)
            .drawBehind {
                val effectiveGlow = maxOf(glowAlpha.value, initialGlow.value)
                if (effectiveGlow > 0f) {
                    val color = categoryColor.copy(alpha = effectiveGlow * 0.15f)
                    drawRoundRect(
                        color = color,
                        size = size,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx()),
                        style = Stroke(width = 20.dp.toPx())
                    )
                    drawRoundRect(
                        color = categoryColor.copy(alpha = effectiveGlow * 0.4f),
                        size = size,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx()),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
        border = BorderStroke(
            1.dp,
            if (maxOf(glowAlpha.value, initialGlow.value) > 0f) categoryColor.copy(alpha = maxOf(glowAlpha.value, initialGlow.value)) else Color(0xFF1D1F30)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Reorder controls & Drag indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(end = 8.dp)
            ) {
                IconButton(
                    onClick = onMoveUp,
                    enabled = !isFirst,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = "Move Up",
                        tint = if (!isFirst) Color.White else Color(0xFF374151),
                        modifier = Modifier.size(16.dp)
                    )
                }
                
                Icon(
                    imageVector = Icons.Default.DragIndicator,
                    contentDescription = "Reorder",
                    tint = Color(0xFF4B5563),
                    modifier = Modifier.size(16.dp)
                )

                IconButton(
                    onClick = onMoveDown,
                    enabled = !isLast,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = "Move Down",
                        tint = if (!isLast) Color.White else Color(0xFF374151),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Category Icon in a circle
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(categoryColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = habit.title,
                    tint = categoryColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Text info & Progress bar
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = habit.title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                val progressText = if (isCompleted) {
                    if (habit.maxValue > 0) {
                        "${habit.maxValue.toInt()} / ${habit.maxValue.toInt()} ${habit.unit}".trim()
                    } else {
                        "Done"
                    }
                } else {
                    if (habit.maxValue > 0) {
                        "${habit.currentValue.toInt()} / ${habit.maxValue.toInt()} ${habit.unit}".trim()
                    } else {
                        habit.subtitle
                    }
                }
                
                val percentInt = if (isCompleted) 100 else if (habit.maxValue > 0) ((habit.currentValue / habit.maxValue) * 100).toInt() else 0
                val rightProgressText = if (isCompleted) "Completed" else "$percentInt%"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = progressText,
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp
                    )
                    Text(
                        text = rightProgressText,
                        color = categoryColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Progress Bar (animated with progressPercent)
                LinearProgressIndicator(
                    progress = progressPercent.value,
                    color = categoryColor,
                    trackColor = Color(0xFF1D1F30),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Rewards & Tags info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "+${habit.xpReward} XP",
                            color = Color(0xFF8D6EFD),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "•",
                            color = Color(0xFF4B5563),
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        com.example.ui.components.MonarchCoin(
                            size = 12.dp,
                            glow = true
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "+${habit.coinReward}",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        if (habit.isPenaltyEnabled) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Penalty ON",
                                color = Color(0xFFE53935),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(Color(0xFFE53935).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                    
                    if (habit.tags.isNotEmpty()) {
                        Text(
                            text = habit.tags.first(),
                            color = Color(0xFF9CA3AF),
                            fontSize = 9.sp,
                            modifier = Modifier
                                .background(Color(0xFF1D1F30), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Interactive Circular Progress Complete Button
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .graphicsLayer {
                        scaleX = buttonScale.value
                        scaleY = buttonScale.value
                    }
                    .clickable(
                        enabled = !isCompleted,
                        onClick = {
                            val willCompleteOnTap = habit.maxValue > 0 && (habit.currentValue + habit.incrementStep) >= habit.maxValue
                            coroutineScope.launch {
                                buttonScale.snapTo(1f)
                                buttonScale.animateTo(0.90f, animationSpec = tween(150, easing = FastOutLinearInEasing))
                                buttonScale.animateTo(1.0f, animationSpec = tween(550, easing = EaseOutBack))
                            }
                            coroutineScope.launch {
                                rippleScale.snapTo(0f)
                                rippleAlpha.snapTo(1f)
                                launch {
                                    rippleScale.animateTo(2.2f, animationSpec = tween(900, easing = EaseOutCubic))
                                }
                                rippleAlpha.animateTo(0f, animationSpec = tween(900, easing = EaseOutQuad))
                            }
                            coroutineScope.launch {
                                if (willCompleteOnTap) {
                                    glowAlpha.snapTo(0.8f)
                                    delay(1000)
                                    glowAlpha.animateTo(0f, animationSpec = tween(1500, easing = EaseInOutSine))
                                } else {
                                    glowAlpha.snapTo(0.5f)
                                    delay(400)
                                    glowAlpha.animateTo(0f, animationSpec = tween(800, easing = EaseOutSine))
                                }
                            }
                            onToggle(true)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                val currentSweep = progressPercent.value * 360f
                
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Track
                    drawCircle(
                        color = Color(0xFF1D1F30),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                    // Progress Arc
                    drawArc(
                        color = categoryColor,
                        startAngle = -90f,
                        sweepAngle = currentSweep,
                        useCenter = false,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Energy Ripple wave (unclipped drawing)
                if (rippleAlpha.value > 0f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = categoryColor.copy(alpha = rippleAlpha.value * 0.6f),
                            radius = 120.dp.toPx() * rippleScale.value,
                            center = Offset(size.width / 2f, size.height / 2f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }

                // Checkmark or Progress value inside the circle
                if (isCompleted) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .graphicsLayer {
                                scaleX = checkmarkScale.value
                                scaleY = checkmarkScale.value
                                alpha = checkmarkAlpha.value
                            }
                            .background(Color(0xFF22C55E), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                } else {
                    val textVal = if (habit.maxValue > 0) {
                        if (habit.unit.isNotEmpty()) {
                            "${habit.currentValue.toInt()}"
                        } else {
                            "${(habit.currentValue / habit.maxValue * 100).toInt()}%"
                        }
                    } else {
                        "0%"
                    }
                    Text(
                        text = textVal,
                        color = categoryColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

