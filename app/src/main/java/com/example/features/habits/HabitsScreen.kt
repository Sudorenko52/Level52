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
import com.example.shared.components.inputs.TagInputField
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import com.example.shared.components.bottomsheet.AttributeSelectionBottomSheet
import com.example.shared.components.bottomsheet.AttributeSelectorField
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.theme.MyApplicationTheme
import java.util.Locale

@Composable
fun HabitsManagerScreen(
    habits: List<Habit>,
    onBack: () -> Unit,
    onAddHabit: () -> Unit,
    onEditHabit: (String) -> Unit,
    onToggleHabit: (String, Boolean) -> Unit,
    onMoveUp: (String) -> Unit,
    onMoveDown: (String) -> Unit
) {
    val completedCount = habits.count { it.completed }
    val totalCount = habits.size
    val dailyScore = if (totalCount > 0) ((completedCount.toFloat() / totalCount.toFloat()) * 100).toInt() else 0

    val topSafePadding = com.example.ui.components.getTopSafePadding(12.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090A0F))
            .padding(start = 16.dp, end = 16.dp, top = topSafePadding)
    ) {
        // Top row: Back button, Title, Add (+) button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Habits",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Manage your habits",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp
                    )
                }
            }

            // Circular Add Button
            IconButton(
                onClick = onAddHabit,
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF8D6EFD), Color(0xFF00F0FF))
                        ),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Habit",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Daily Habit Score card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Circular progress (78% style)
                Box(
                    modifier = Modifier.size(64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 5.dp.toPx()
                        val sizeMin = size.minDimension
                        val radius = (sizeMin - strokeWidth) / 2f
                        val center = Offset(sizeMin / 2f, sizeMin / 2f)

                        // Track
                        drawCircle(
                            color = Color(0x1F212338),
                            radius = radius,
                            center = center,
                            style = Stroke(width = strokeWidth)
                        )

                        // Progress
                        drawArc(
                            color = Color(0xFF8D6EFD),
                            startAngle = -90f,
                            sweepAngle = (dailyScore.toFloat() / 100f) * 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "$dailyScore%",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Daily Habit Score",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info",
                            tint = Color(0xFF9CA3AF),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (dailyScore >= 70) "Great progress! Keep building your routine." else "Consistency is key. Keep taking small steps!",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (habits.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(Color(0xFF12131F), CircleShape)
                            .border(1.dp, Color(0xFF00F0FF).copy(alpha = 0.3f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Autorenew,
                            contentDescription = null,
                            tint = Color(0xFF00F0FF),
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "No habits yet",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap + to create one",
                            color = Color(0xFF9CA3AF),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onAddHabit,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .widthIn(min = 200.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF8D6EFD), Color(0xFF00F0FF))
                                    )
                                )
                                .padding(horizontal = 24.dp),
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
                                    text = "Add Habit",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(habits) { habit ->
                    HabitRowItem(
                        habit = habit,
                        onClick = { onEditHabit(habit.id) },
                        onToggle = { onToggleHabit(habit.id, it) },
                        onMoveUp = { onMoveUp(habit.id) },
                        onMoveDown = { onMoveDown(habit.id) },
                        isFirst = habits.first().id == habit.id,
                        isLast = habits.last().id == habit.id
                    )
                }
                
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    // Gradient + Add Habit Button at bottom
                    Button(
                        onClick = onAddHabit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_habit_bottom_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF8D6EFD), Color(0xFF00F0FF))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Add Habit",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(110.dp))
                }
            }
        }
    }
}


@Composable
fun HabitRowItem(
    habit: Habit,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    isFirst: Boolean,
    isLast: Boolean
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

    val isNew = remember { System.currentTimeMillis() - (habit.id.split("_").getOrNull(1)?.toLongOrNull() ?: 0L) < 5000L }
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
                    
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!habit.reminderTime.isNullOrBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(Color(0xFF8D6EFD).copy(alpha = 0.18f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = Color(0xFFB593FF),
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = habit.reminderTime!!,
                                    color = Color(0xFFB593FF),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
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


@Composable
fun AddHabitScreen(
    onBack: () -> Unit,
    onConfirm: (
        title: String,
        icon: String,
        color: Long,
        goal: Float,
        unit: String,
        step: Float,
        desc: String,
        repeat: String,
        xp: Int,
        coins: Int,
        penalty: Boolean,
        tags: List<String>,
        characterAttribute: String?,
        reminderTime: String?
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("Custom") }
    var colorHex by remember { mutableStateOf(0xFF8D6EFD) }
    var goal by remember { mutableStateOf(1f) }
    var unit by remember { mutableStateOf("") }
    var step by remember { mutableStateOf(1f) }
    var description by remember { mutableStateOf("") }
    var repeatPattern by remember { mutableStateOf("Every Day") }
    var reminderTime by remember { mutableStateOf<String?>(null) }
    var xpReward by remember { mutableStateOf(10) }
    var coinReward by remember { mutableStateOf(2) }
    var isPenaltyEnabled by remember { mutableStateOf(false) }
    var tagsList by remember { mutableStateOf(emptyList<String>()) }
    var selectedAttribute by remember { mutableStateOf<String?>(null) }
    
    var showError by remember { mutableStateOf<String?>(null) }

    // Presets mapping
    val presets = listOf(
        PresetOption("Custom", "Custom", Icons.Default.Add, 0xFF8D6EFD, 1f, "", 1f, 10, 2),
        PresetOption("Water", "Water", Icons.Default.WaterDrop, 0xFF00F0FF, 2.0f, "L", 0.2f, 3, 1),
        PresetOption("Sleep", "Sleep", Icons.Default.Bedtime, 0xFF8D6EFD, 8.0f, "h", 1.0f, 5, 1),
        PresetOption("Exercise", "Exercise", Icons.Default.FitnessCenter, 0xFFFF3D00, 30f, "min", 5.0f, 10, 3),
        PresetOption("Reading", "Reading", Icons.Default.Book, 0xFFFFB100, 30f, "min", 5.0f, 5, 1),
        PresetOption("Meditate", "Meditate", Icons.Default.Spa, 0xFFE91E63, 15f, "min", 5.0f, 5, 1),
        PresetOption("Vitamins", "Vitamins", Icons.Default.Medication, 0xFF00E676, 1f, "", 1.0f, 2, 1)
    )

    val topSafePadding = com.example.ui.components.getTopSafePadding(14.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090A0F))
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = topSafePadding, bottom = 16.dp)
    ) {
        // Back arrow & title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Add Habit",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Preset Icons Grid
        Text(
            text = "PRESET ICON",
            color = Color(0xFF9CA3AF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Grid of presets
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(presets) { preset ->
                    val isSelected = selectedIcon == preset.iconName
                    Card(
                        modifier = Modifier
                            .size(72.dp)
                            .clickable {
                                selectedIcon = preset.iconName
                                title = if (preset.name == "Custom") "" else preset.name
                                colorHex = preset.colorHex
                                goal = preset.goal
                                unit = preset.unit
                                step = preset.step
                                xpReward = preset.xp
                                coinReward = preset.coins
                                selectedAttribute = when (preset.name) {
                                    "Reading" -> "intelligence"
                                    "Exercise" -> "strength"
                                    "Water", "Sleep", "Vitamins", "Meditate" -> "vitality"
                                    else -> null
                                }
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(preset.colorHex).copy(alpha = 0.15f) else Color(0xFF12131F)
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) Color(preset.colorHex) else Color(0xFF1D1F30)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = preset.icon,
                                contentDescription = preset.name,
                                tint = if (isSelected) Color(preset.colorHex) else Color(0xFF9CA3AF),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = preset.name,
                                color = if (isSelected) Color.White else Color(0xFF9CA3AF),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Habit Name TextField
        Text(
            text = "HABIT NAME",
            color = Color(0xFF9CA3AF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = { Text("Enter habit name...", color = Color(0xFF4B5563)) },
            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF12131F),
                unfocusedContainerColor = Color(0xFF12131F),
                focusedBorderColor = Color(colorHex),
                unfocusedBorderColor = Color(0xFF1D1F30)
            ),
            modifier = Modifier.fillMaxWidth().testTag("add_habit_name_input"),
            shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Optional Description TextField
        Text(
            text = "DESCRIPTION (OPTIONAL)",
            color = Color(0xFF9CA3AF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            placeholder = { Text("What is this habit for?", color = Color(0xFF4B5563)) },
            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF12131F),
                unfocusedContainerColor = Color(0xFF12131F),
                focusedBorderColor = Color(colorHex),
                unfocusedBorderColor = Color(0xFF1D1F30)
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Character Attribute Selector
        var showAddAttrBottomSheet by remember { mutableStateOf(false) }
        AttributeSelectorField(
            selectedAttributeId = selectedAttribute,
            onFieldClick = { showAddAttrBottomSheet = true },
            label = "CHARACTER ATTRIBUTE",
            optionalTag = "(OPTIONAL)"
        )

        if (showAddAttrBottomSheet) {
            AttributeSelectionBottomSheet(
                selectedAttributeId = selectedAttribute,
                onAttributeSelected = { attr ->
                    selectedAttribute = attr
                },
                onDismiss = { showAddAttrBottomSheet = false }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Goal counter Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Goal",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Target amount to complete",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { goal = (goal - step).coerceAtLeast(0.1f) },
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFF1D1F30), CircleShape)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = Color.White, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${String.format("%.1f", goal)} $unit".trim(),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = { goal += step },
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFF1D1F30), CircleShape)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Unit selector row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Unit (e.g. L, h, min, times)",
                color = Color(0xFF9CA3AF),
                fontSize = 12.sp
            )
            OutlinedTextField(
                value = unit,
                onValueChange = { unit = it },
                placeholder = { Text("times", color = Color(0xFF4B5563)) },
                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF12131F),
                    unfocusedContainerColor = Color(0xFF12131F),
                    focusedBorderColor = Color(colorHex),
                    unfocusedBorderColor = Color(0xFF1D1F30)
                ),
                modifier = Modifier.width(100.dp).height(44.dp),
                shape = RoundedCornerShape(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Repeat / Schedule Selector Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(colorHex), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Repeat",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Selected schedule",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )
                }
            }

            // Simple Dropdown/Selection row of patterns
            val patterns = listOf("Every Day", "Mon, Wed, Fri", "Weekends", "Weekdays")
            var expanded by remember { mutableStateOf(false) }

            Box {
                Button(
                    onClick = { expanded = !expanded },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF12131F)),
                    border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(repeatPattern, color = Color.White, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color(0xFF12131F)).border(BorderStroke(1.dp, Color(0xFF1D1F30)))
                ) {
                    patterns.forEach { pattern ->
                        DropdownMenuItem(
                            text = { Text(pattern, color = Color.White) },
                            onClick = {
                                repeatPattern = pattern
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Time / Planner Scheduling
        HabitTimePickerSection(
            initialTime = reminderTime,
            accentColor = Color(colorHex),
            onTimeChanged = { reminderTime = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Coins penalty toggle row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Coins penalty if missed",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Lose coins if you miss this habit",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp
                )
            }

            Switch(
                checked = isPenaltyEnabled,
                onCheckedChange = { isPenaltyEnabled = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(colorHex),
                    uncheckedThumbColor = Color(0xFF9CA3AF),
                    uncheckedTrackColor = Color(0xFF1D1F30)
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Rewards customization and config (FR-006)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Rewards & Penalty Settings",
                    color = Color(colorHex),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("XP Reward:", color = Color.White, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { xpReward = (xpReward - 1).coerceAtLeast(0) }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                        Text("$xpReward XP", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { xpReward += 1 }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Coins Reward:", color = Color.White, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { coinReward = (coinReward - 1).coerceAtLeast(0) }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                        Text("$coinReward Coins", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { coinReward += 1 }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tags Input (FR-009)
        TagInputField(
            tags = tagsList,
            onTagsChanged = { tagsList = it },
            label = "TAGS",
            placeholder = "e.g. Health, Daily, Routine",
            accentColor = Color(colorHex),
            containerColor = Color(0xFF12131F),
            borderColor = Color(0xFF1D1F30),
            cornerRadius = 10.dp
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (showError != null) {
            Text(
                text = showError!!,
                color = Color(0xFFE53935),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Create Habit Button
        Button(
            onClick = {
                val validatedName = title.trim()
                if (validatedName.isEmpty()) {
                    showError = "Name is required (1-100 characters)."
                } else if (validatedName.length > 100) {
                    showError = "Name is too long (maximum 100 characters)."
                } else {
                    onConfirm(
                        validatedName,
                        selectedIcon,
                        colorHex,
                        goal,
                        unit,
                        step,
                        description,
                        repeatPattern,
                        xpReward,
                        coinReward,
                        isPenaltyEnabled,
                        tagsList,
                        selectedAttribute,
                        reminderTime
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("create_habit_submit_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF8D6EFD), Color(0xFF00F0FF))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Create Habit",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(110.dp))
    }
}


@Composable
fun EditHabitScreen(
    habit: Habit,
    onBack: () -> Unit,
    onConfirm: (
        title: String,
        icon: String,
        color: Long,
        currentValue: Float,
        goal: Float,
        unit: String,
        step: Float,
        desc: String,
        repeat: String,
        xp: Int,
        coins: Int,
        penalty: Boolean,
        tags: List<String>,
        completed: Boolean,
        characterAttribute: String?,
        reminderTime: String?
    ) -> Unit,
    onDelete: () -> Unit
) {
    @Suppress("SENSELESS_COMPARISON")
    val safeTitle = if (habit.title == null) "" else habit.title
    @Suppress("SENSELESS_COMPARISON")
    val safeIconName = if (habit.iconName == null) "Custom" else habit.iconName
    val safeColorHex = habit.colorHex
    val safeMaxValue = habit.maxValue
    val safeCurrentValue = habit.currentValue
    @Suppress("SENSELESS_COMPARISON")
    val safeUnit = if (habit.unit == null) "" else habit.unit
    val safeIncrementStep = habit.incrementStep
    @Suppress("SENSELESS_COMPARISON")
    val safeDescription = if (habit.description == null) "" else habit.description
    @Suppress("SENSELESS_COMPARISON")
    val safeRepeat = if (habit.repeat == null) "Every Day" else habit.repeat
    val safeXpReward = habit.xpReward
    val safeCoinReward = habit.coinReward
    val safeIsPenaltyEnabled = habit.isPenaltyEnabled
    @Suppress("SENSELESS_COMPARISON")
    val safeTags = if (habit.tags == null) emptyList() else habit.tags
    val safeCompleted = habit.completed

    var title by remember { mutableStateOf(safeTitle) }
    var selectedIcon by remember { mutableStateOf(safeIconName) }
    var colorHex by remember { mutableStateOf(safeColorHex) }
    var goal by remember { mutableStateOf(safeMaxValue) }
    var currentValue by remember { mutableStateOf(safeCurrentValue) }
    var unit by remember { mutableStateOf(safeUnit) }
    var step by remember { mutableStateOf(safeIncrementStep) }
    var description by remember { mutableStateOf(safeDescription) }
    var repeatPattern by remember { mutableStateOf(safeRepeat) }
    var reminderTime by remember { mutableStateOf(habit.reminderTime) }
    var xpReward by remember { mutableStateOf(safeXpReward) }
    var coinReward by remember { mutableStateOf(safeCoinReward) }
    var isPenaltyEnabled by remember { mutableStateOf(safeIsPenaltyEnabled) }
    var tagsList by remember { mutableStateOf(safeTags) }
    var completedState by remember { mutableStateOf(safeCompleted) }
    var selectedAttribute by remember { mutableStateOf<String?>(habit.characterAttribute) }

    var showError by remember { mutableStateOf<String?>(null) }

    val categoryColor = when (selectedIcon) {
        "Water" -> Color(0xFF00F0FF)
        "Sleep" -> Color(0xFF8D6EFD)
        "Reading" -> Color(0xFFFFB100)
        "Creatine" -> Color(0xFF00E676)
        "Meditate" -> Color(0xFFE91E63)
        "Exercise" -> Color(0xFFFF3D00)
        "Vitamins" -> Color(0xFF00E676)
        else -> Color(colorHex)
    }

    val icon = when (selectedIcon) {
        "Water" -> Icons.Default.WaterDrop
        "Sleep" -> Icons.Default.Bedtime
        "Reading" -> Icons.Default.Book
        "Creatine" -> Icons.Default.Medication
        "Meditate" -> Icons.Default.Spa
        "Exercise" -> Icons.Default.FitnessCenter
        "Vitamins" -> Icons.Default.Medication
        else -> Icons.Default.Star
    }

    val topSafePadding = com.example.ui.components.getTopSafePadding(14.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090A0F))
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = topSafePadding, bottom = 16.dp)
    ) {
        // Back, Title, and Delete button on top-right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Edit Habit",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            TextButton(
                onClick = onDelete,
                modifier = Modifier.testTag("edit_habit_delete_btn")
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFE53935), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Delete", color = Color(0xFFE53935), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Category Icon & Habit Name TextField
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Badge with small Edit Icon
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(categoryColor.copy(alpha = 0.15f), CircleShape)
                    .border(BorderStroke(1.dp, categoryColor), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = categoryColor,
                    modifier = Modifier.size(28.dp)
                )
                // Small overlay Edit pencil icon
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(Color(0xFF12131F), CircleShape)
                        .align(Alignment.BottomEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Habit name", color = Color(0xFF4B5563)) },
                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontWeight = FontWeight.Bold),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF12131F),
                    unfocusedContainerColor = Color(0xFF12131F),
                    focusedBorderColor = categoryColor,
                    unfocusedBorderColor = Color(0xFF1D1F30)
                ),
                modifier = Modifier.weight(1f).testTag("edit_habit_name_input"),
                shape = RoundedCornerShape(10.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Goal selector Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Goal",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Target amount to complete",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { goal = (goal - step).coerceAtLeast(0.1f) },
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFF1D1F30), CircleShape)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease Goal", tint = Color.White, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${String.format("%.1f", goal)} $unit".trim(),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = { goal += step },
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFF1D1F30), CircleShape)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase Goal", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Current Amount selector Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Current Amount",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Your current progress today",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        currentValue = (currentValue - step).coerceAtLeast(0f)
                        completedState = currentValue >= goal
                    },
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFF1D1F30), CircleShape)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease Value", tint = Color.White, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${String.format("%.1f", currentValue)} $unit".trim(),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = {
                        currentValue = (currentValue + step).coerceAtMost(goal)
                        completedState = currentValue >= goal
                    },
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFF1D1F30), CircleShape)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase Value", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Repeat / Schedule Selector Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = categoryColor, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Repeat",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Selected schedule",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )
                }
            }

            val patterns = listOf("Every Day", "Mon, Wed, Fri", "Weekends", "Weekdays")
            var expanded by remember { mutableStateOf(false) }

            Box {
                Button(
                    onClick = { expanded = !expanded },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF12131F)),
                    border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(repeatPattern, color = Color.White, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color(0xFF12131F)).border(BorderStroke(1.dp, Color(0xFF1D1F30)))
                ) {
                    patterns.forEach { pattern ->
                        DropdownMenuItem(
                            text = { Text(pattern, color = Color.White) },
                            onClick = {
                                repeatPattern = pattern
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Time / Planner Scheduling
        HabitTimePickerSection(
            initialTime = reminderTime,
            accentColor = categoryColor,
            onTimeChanged = { reminderTime = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Description TextField
        Text(
            text = "DESCRIPTION (OPTIONAL)",
            color = Color(0xFF9CA3AF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            placeholder = { Text("What is this habit for?", color = Color(0xFF4B5563)) },
            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF12131F),
                unfocusedContainerColor = Color(0xFF12131F),
                focusedBorderColor = categoryColor,
                unfocusedBorderColor = Color(0xFF1D1F30)
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Character Attribute Selector
        var showEditAttrBottomSheet by remember { mutableStateOf(false) }
        AttributeSelectorField(
            selectedAttributeId = selectedAttribute,
            onFieldClick = { showEditAttrBottomSheet = true },
            label = "CHARACTER ATTRIBUTE",
            optionalTag = "(OPTIONAL)"
        )

        if (showEditAttrBottomSheet) {
            AttributeSelectionBottomSheet(
                selectedAttributeId = selectedAttribute,
                onAttributeSelected = { attr ->
                    selectedAttribute = attr
                },
                onDismiss = { showEditAttrBottomSheet = false }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Coins penalty toggle row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Coins penalty if missed",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Lose coins if you miss this habit",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp
                )
            }

            Switch(
                checked = isPenaltyEnabled,
                onCheckedChange = { isPenaltyEnabled = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = categoryColor,
                    uncheckedThumbColor = Color(0xFF9CA3AF),
                    uncheckedTrackColor = Color(0xFF1D1F30)
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Rewards Customize and Info Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Rewards & Penalty Settings",
                    color = categoryColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("XP Reward:", color = Color.White, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { xpReward = (xpReward - 1).coerceAtLeast(0) }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                        Text("$xpReward XP", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { xpReward += 1 }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Coins Reward:", color = Color.White, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { coinReward = (coinReward - 1).coerceAtLeast(0) }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                        Text("$coinReward Coins", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { coinReward += 1 }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tags (FR-009)
        TagInputField(
            tags = tagsList,
            onTagsChanged = { tagsList = it },
            label = "TAGS",
            placeholder = "e.g. Health, Daily, Routine",
            accentColor = categoryColor,
            containerColor = Color(0xFF12131F),
            borderColor = Color(0xFF1D1F30),
            cornerRadius = 10.dp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Daily Checkpoints & History (Last 7 Days)
        val context = androidx.compose.ui.platform.LocalContext.current
        val checkpointMgr = remember { com.example.services.DailyCheckpointManager.getInstance(context) }
        val todayIso = remember { com.example.utils.PlannerDateHelper.getTodayIso() }
        val historyList = remember(habit.id, todayIso) { checkpointMgr.getHabitHistory(habit.id, 7) }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daily Checkpoints History",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "7 Days",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF090A0F))
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    historyList.takeLast(7).forEach { item ->
                        val isToday = item.dateIso == todayIso
                        val dateLabel = try {
                            item.dateIso.substring(5).replace("-", "/")
                        } catch (_: Exception) {
                            item.dateIso
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (item.status) {
                                            com.example.services.DailyHabitStatus.COMPLETED -> Color(0xFF10B981).copy(alpha = 0.2f)
                                            com.example.services.DailyHabitStatus.PENDING -> Color(0xFF1E2034)
                                            com.example.services.DailyHabitStatus.MISSED -> Color(0xFFEF4444).copy(alpha = 0.2f)
                                        }
                                    )
                                    .border(
                                        BorderStroke(
                                            if (isToday) 1.5.dp else 1.dp,
                                            when (item.status) {
                                                com.example.services.DailyHabitStatus.COMPLETED -> Color(0xFF10B981)
                                                com.example.services.DailyHabitStatus.PENDING -> if (isToday) Color(0xFFA78BFA) else Color(0xFF2E334D)
                                                com.example.services.DailyHabitStatus.MISSED -> Color(0xFFEF4444)
                                            }
                                        ),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when (item.status) {
                                    com.example.services.DailyHabitStatus.COMPLETED -> Text("✓", color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    com.example.services.DailyHabitStatus.MISSED -> Text("✕", color = Color(0xFFEF4444), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    com.example.services.DailyHabitStatus.PENDING -> Text("○", color = Color(0xFF9CA3AF), fontSize = 10.sp)
                                }
                            }

                            Text(
                                text = if (isToday) "Today" else dateLabel,
                                color = if (isToday) Color(0xFFA78BFA) else Color(0xFF64748B),
                                fontSize = 9.sp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (showError != null) {
            Text(
                text = showError!!,
                color = Color(0xFFE53935),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Save Changes Button
        Button(
            onClick = {
                val validatedName = title.trim()
                if (validatedName.isEmpty()) {
                    showError = "Name is required (1-100 characters)."
                } else if (validatedName.length > 100) {
                    showError = "Name is too long (maximum 100 characters)."
                } else {
                    onConfirm(
                        validatedName,
                        selectedIcon,
                        colorHex,
                        currentValue,
                        goal,
                        unit,
                        step,
                        description,
                        repeatPattern,
                        xpReward,
                        coinReward,
                        isPenaltyEnabled,
                        tagsList,
                        completedState,
                        selectedAttribute,
                        reminderTime
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("save_habit_submit_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF8D6EFD), Color(0xFF00F0FF))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Save Changes",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(110.dp))
    }
}

private fun calculateHabitEndTime(start: String, durationMinutes: Int): String {
    val parts = start.split(":")
    if (parts.size != 2) return ""
    val hour = parts[0].trim().toIntOrNull() ?: return ""
    val minute = parts[1].trim().toIntOrNull() ?: return ""
    val totalMinutes = (hour * 60 + minute + durationMinutes) % (24 * 60)
    val endHour = totalMinutes / 60
    val endMin = totalMinutes % 60
    return String.format(Locale.getDefault(), "%02d:%02d", endHour, endMin)
}

@Composable
fun HabitTimePickerSection(
    initialTime: String?,
    accentColor: Color,
    onTimeChanged: (String?) -> Unit
) {
    val parsedTimes = remember(initialTime) {
        if (initialTime.isNullOrBlank()) {
            "" to ""
        } else {
            val trimmed = initialTime.trim()
            if (trimmed.contains("-") || trimmed.contains("–")) {
                val parts = trimmed.split(Regex("[-–]"))
                parts.getOrElse(0) { "" }.trim() to parts.getOrElse(1) { "" }.trim()
            } else {
                trimmed to ""
            }
        }
    }

    var isTimeEnabled by remember(initialTime) { mutableStateOf(!initialTime.isNullOrBlank()) }
    var startTime by remember(initialTime) { mutableStateOf(parsedTimes.first.ifEmpty { "09:00" }) }
    var endTime by remember(initialTime) { mutableStateOf(parsedTimes.second) }

    fun notifyUpdate(enabled: Boolean, start: String, end: String) {
        if (!enabled) {
            onTimeChanged(null)
        } else {
            val cleanStart = start.trim()
            val cleanEnd = end.trim()
            if (cleanStart.isNotEmpty()) {
                if (cleanEnd.isNotEmpty()) {
                    onTimeChanged("$cleanStart - $cleanEnd")
                } else {
                    onTimeChanged(cleanStart)
                }
            } else {
                onTimeChanged(null)
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
        border = BorderStroke(1.dp, if (isTimeEnabled) accentColor.copy(alpha = 0.5f) else Color(0xFF1D1F30)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(
                                if (isTimeEnabled) accentColor.copy(alpha = 0.15f) else Color(0xFF1D1F30),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = if (isTimeEnabled) accentColor else Color(0xFF9CA3AF),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Specific Time (Planner)",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isTimeEnabled) {
                                if (endTime.isNotBlank()) "$startTime – $endTime in timeline"
                                else "$startTime in timeline"
                            } else "Unscheduled (Flexible / Anytime)",
                            color = if (isTimeEnabled) accentColor else Color(0xFF9CA3AF),
                            fontSize = 11.sp
                        )
                    }
                }

                Switch(
                    checked = isTimeEnabled,
                    onCheckedChange = {
                        isTimeEnabled = it
                        notifyUpdate(it, startTime, endTime)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accentColor,
                        uncheckedThumbColor = Color(0xFF9CA3AF),
                        uncheckedTrackColor = Color(0xFF1D1F30)
                    )
                )
            }

            if (isTimeEnabled) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color(0xFF1D1F30))
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "QUICK START TIME",
                    color = Color(0xFF9CA3AF),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                val quickStarts = listOf("07:00", "08:00", "09:00", "12:00", "15:00", "18:00", "20:00", "21:30")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickStarts) { time ->
                        val isSelected = startTime == time
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) accentColor.copy(alpha = 0.25f) else Color(0xFF181A2A))
                                .border(
                                    BorderStroke(1.dp, if (isSelected) accentColor else Color(0xFF26283D)),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    startTime = time
                                    notifyUpdate(true, time, endTime)
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = time,
                                color = if (isSelected) Color.White else Color(0xFFD1D5DB),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Custom Start & End time inputs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "START TIME",
                            color = Color(0xFF9CA3AF),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = startTime,
                            onValueChange = {
                                startTime = it
                                notifyUpdate(true, it, endTime)
                            },
                            singleLine = true,
                            placeholder = { Text("09:00", color = Color(0xFF4B5563), fontSize = 13.sp) },
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF0D0E17),
                                unfocusedContainerColor = Color(0xFF0D0E17),
                                focusedBorderColor = accentColor,
                                unfocusedBorderColor = Color(0xFF1D1F30)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "END TIME (OPTIONAL)",
                            color = Color(0xFF9CA3AF),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = endTime,
                            onValueChange = {
                                endTime = it
                                notifyUpdate(true, startTime, it)
                            },
                            singleLine = true,
                            placeholder = { Text("09:30", color = Color(0xFF4B5563), fontSize = 13.sp) },
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF0D0E17),
                                unfocusedContainerColor = Color(0xFF0D0E17),
                                focusedBorderColor = accentColor,
                                unfocusedBorderColor = Color(0xFF1D1F30)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Duration presets
                Text(
                    text = "QUICK DURATION",
                    color = Color(0xFF9CA3AF),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                val durations = listOf("None" to 0, "+15m" to 15, "+30m" to 30, "+45m" to 45, "+1h" to 60)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(durations) { (label, minutes) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF181A2A))
                                .border(BorderStroke(1.dp, Color(0xFF26283D)), RoundedCornerShape(8.dp))
                                .clickable {
                                    if (minutes == 0) {
                                        endTime = ""
                                    } else {
                                        endTime = calculateHabitEndTime(startTime, minutes)
                                    }
                                    notifyUpdate(true, startTime, endTime)
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = label,
                                color = Color(0xFFD1D5DB),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Reset button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            isTimeEnabled = false
                            notifyUpdate(false, "", "")
                        }
                    ) {
                        Text(
                            text = "Reset to Unscheduled",
                            color = Color(0xFFEF4444),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}


