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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import com.example.models.PlannerItem
import com.example.features.planner.TodayPlanCard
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
import com.example.features.profile.AvatarView
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.Shadow
import kotlin.math.sin
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

private data class PortalParticle(
    val xFraction: Float,
    val yInitialFraction: Float,
    val speed: Float,
    val size: Float,
    val maxAlpha: Float,
    val parallaxFactor: Float
)

private data class SplashParticle(
    val xFraction: Float,
    val yInitialFraction: Float,
    val speed: Float,
    val size: Float,
    val maxAlpha: Float,
    val depth: Int
)

private data class VerticalRay(
    val xFraction: Float,
    val widthFraction: Float,
    val maxAlpha: Float,
    val speed: Float,
    val phaseOffset: Float
)

private fun lerp(start: Float, stop: Float, fraction: Float): Float {
    return start + fraction * (stop - start)
}

private fun easeOutBack(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    return 1f + c3 * Math.pow((t - 1.0).toDouble(), 3.0).toFloat() + c1 * Math.pow((t - 1.0).toDouble(), 2.0).toFloat()
}

data class XpFloatEvent(
    val id: String,
    val amount: Int,
    val startTime: Long
)

@Composable
fun AnimatedProfileHeaderSection(
    userStats: UserStats, 
    onProfileClick: () -> Unit,
    onCoinsClick: () -> Unit,
    onWeeklyBudgetClick: () -> Unit = {},
    onWorkspaceClick: () -> Unit = {},
    weeklyBudgetSummary: com.example.features.wealth.WeeklyBudgetSummary = com.example.features.wealth.WeeklyBudgetSummary(),
    animatedProgressFactor: Float = 1f
) {
    var previousXp by remember { mutableStateOf(userStats.xp) }
    var previousLevel by remember { mutableStateOf(userStats.level) }
    var previousMaxXp by remember { mutableStateOf(userStats.maxXp) }
    var xpFloatEvents by remember { mutableStateOf(listOf<XpFloatEvent>()) }

    val displayedXp = remember { Animatable(userStats.xp.toFloat()) }
    val displayedProgress = remember { Animatable(if (userStats.maxXp > 0) userStats.xp.toFloat() / userStats.maxXp.toFloat() else 0f) }
    val shineProgress = remember { Animatable(0f) }
    val glowAlpha = remember { Animatable(0f) }

    val coinsScale = remember { Animatable(1f) }
    var previousCoins by remember { mutableStateOf(userStats.coins) }
    LaunchedEffect(userStats.coins) {
        if (userStats.coins > previousCoins) {
            coinsScale.animateTo(1.08f, animationSpec = tween(120, easing = EaseOutBack))
            coinsScale.animateTo(1f, animationSpec = tween(220, easing = LinearOutSlowInEasing))
        }
        previousCoins = userStats.coins
    }

    LaunchedEffect(userStats.xp, userStats.level) {
        val targetXp = userStats.xp.toFloat()
        val targetProgress = if (userStats.maxXp > 0) userStats.xp.toFloat() / userStats.maxXp.toFloat() else 0f

        if (userStats.level == previousLevel && userStats.xp > previousXp) {
            val diff = userStats.xp - previousXp
            xpFloatEvents = xpFloatEvents + XpFloatEvent(
                id = java.util.UUID.randomUUID().toString(),
                amount = diff,
                startTime = System.currentTimeMillis()
            )
            
            // Крок 2: Показується +XP. Поки що бари ще не рухаються.
            delay(400)

            // Крок 3 & 4: Бари плавно заповнюються. Цифри плавно змінюються.
            val changePercent = targetProgress - displayedProgress.value
            val fillDuration = if (changePercent < 0.01f) 300 else 600
            val textDuration = if (changePercent < 0.01f) 250 else 500

            launch {
                displayedProgress.animateTo(
                    targetValue = targetProgress,
                    animationSpec = tween(durationMillis = fillDuration, easing = FastOutSlowInEasing)
                )
            }
            launch {
                displayedXp.animateTo(
                    targetValue = targetXp,
                    animationSpec = tween(durationMillis = textDuration, easing = LinearOutSlowInEasing)
                )
            }

            delay(fillDuration.toLong())

            // Крок 5: По XP Bar проходить Shine Sweep.
            shineProgress.snapTo(0f)
            shineProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300, easing = LinearEasing)
            )
            shineProgress.snapTo(0f)

            // Крок 6: Обидва прогрес-бари отримують легке glow
            launch {
                glowAlpha.animateTo(0.8f, animationSpec = tween(durationMillis = 200, easing = EaseOutQuad))
                delay(400)
                glowAlpha.animateTo(0f, animationSpec = tween(durationMillis = 400, easing = EaseInOutSine))
            }
        } else if (userStats.level > previousLevel) {
            val diff = (userStats.level - previousLevel) * previousMaxXp + (userStats.xp - previousXp)
            xpFloatEvents = xpFloatEvents + XpFloatEvent(
                id = java.util.UUID.randomUUID().toString(),
                amount = diff,
                startTime = System.currentTimeMillis()
            )

            delay(400)

            launch {
                displayedProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
                )
            }
            displayedXp.animateTo(
                targetValue = previousMaxXp.toFloat(),
                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
            )

            displayedProgress.snapTo(0f)
            displayedXp.snapTo(0f)

            launch {
                displayedProgress.animateTo(
                    targetValue = targetProgress,
                    animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
                )
            }
            displayedXp.animateTo(
                targetValue = targetXp,
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
            )

            shineProgress.snapTo(0f)
            shineProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300, easing = LinearEasing)
            )
            shineProgress.snapTo(0f)

            launch {
                glowAlpha.animateTo(0.8f, animationSpec = tween(durationMillis = 200, easing = EaseOutQuad))
                delay(400)
                glowAlpha.animateTo(0f, animationSpec = tween(durationMillis = 400, easing = EaseInOutSine))
            }
        } else {
            displayedXp.snapTo(targetXp)
            displayedProgress.snapTo(targetProgress)
        }

        previousXp = userStats.xp
        previousLevel = userStats.level
        previousMaxXp = userStats.maxXp
    }

    LaunchedEffect(xpFloatEvents) {
        if (xpFloatEvents.isNotEmpty()) {
            delay(1000)
            val now = System.currentTimeMillis()
            xpFloatEvents = xpFloatEvents.filter { now - it.startTime < 1000 }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Top row: Avatar + Greeting/Name + Action buttons (Search & Notifications)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Profile clickable area: Avatar + Greeting & Name
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onProfileClick() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Large circular avatar with purple border and soft outer glow
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(Color(0xFF8D6EFD).copy(alpha = 0.14f), CircleShape)
                        .border(2.dp, Color(0xFF8D6EFD), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AvatarView(
                        avatarId = userStats.avatarId,
                        size = 52.dp,
                        borderWidth = 0.dp,
                        borderColor = Color.Transparent,
                        customAvatarUri = userStats.customAvatarUri
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Good morning,",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = userStats.name,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.3).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Open Profile",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Action buttons (Workspace W & Notification)
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Workspace neon W circular icon button (replaces Search slot)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_workspace_button")
                        .clip(CircleShape)
                        .clickable(onClick = onWorkspaceClick),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .drawBehind {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF84CC16).copy(alpha = 0.32f),
                                            Color(0xFF84CC16).copy(alpha = 0.12f),
                                            Color.Transparent
                                        ),
                                        radius = size.minDimension * 0.62f
                                    )
                                )
                            }
                            .clip(CircleShape)
                            .background(Color.Black)
                            .border(
                                width = 1.5.dp,
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        Color(0xFFA3E635),
                                        Color(0xFF65A30D),
                                        Color(0xFFBEF264),
                                        Color(0xFF4D7C0F),
                                        Color(0xFFA3E635)
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 30.dp, height = 24.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_workspace_w),
                                contentDescription = stringResource(id = R.string.workspace_open_cd),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .requiredSize(40.dp)
                            )
                        }
                    }
                }

                // Notification button with purple badge
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { /* Notifications */ },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF161726))
                                .border(1.dp, Color(0xFF26203D).copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        // Purple notification dot
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFF8D6EFD), CircleShape)
                                .align(Alignment.TopEnd)
                                .offset(x = (-2).dp, y = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Stats row: [Level & XP Pill]  [Coins Pill]  [Weekly Budget Pill]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Level & XP Pill Card
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(Color(0xFF16122C), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF6D28D9).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onProfileClick
                    )
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Level ${userStats.level}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                    // Vertical divider inside pill
                    Box(
                        modifier = Modifier
                            .height(14.dp)
                            .width(1.dp)
                            .background(Color(0xFF6D28D9).copy(alpha = 0.45f))
                    )
                    val animatedXp = (displayedXp.value * animatedProgressFactor).toInt()
                    Text(
                        text = "$animatedXp / ${userStats.maxXp}",
                        color = Color(0xFFA78BFA),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Coins Pill
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(Color(0xFF16122C), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF6D28D9).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCoinsClick
                    )
                    .graphicsLayer {
                        scaleX = coinsScale.value
                        scaleY = coinsScale.value
                    }
                    .padding(horizontal = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    com.example.ui.components.MonarchCoin(
                        size = 28.dp,
                        glow = true
                    )
                    Column(
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${userStats.coins}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 14.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "Coins",
                            color = Color(0xFFA78BFA),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 10.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Weekly Budget Pill
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(Color(0xFF16122C), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF6D28D9).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onWeeklyBudgetClick
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    verticalArrangement = Arrangement.Center
                ) {
                    if (weeklyBudgetSummary.hasBudget) {
                        val spentFormatted = com.example.features.wealth.formatBudgetAmount(weeklyBudgetSummary.spentAmount)
                        val budgetFormatted = com.example.features.wealth.formatBudgetAmount(weeklyBudgetSummary.budgetAmount)

                        // Top row: Amount / Limit in one line (compacted)
                        Text(
                            text = "$spentFormatted / $budgetFormatted ${weeklyBudgetSummary.currency}",
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 12.sp,
                            maxLines = 1,
                            softWrap = false
                        )

                        Spacer(modifier = Modifier.height(2.5.dp))

                        // Bottom row: [Icon] [Progress bar] [Percentage] [Arrow]
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "Wealth",
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(11.dp)
                            )

                            val budgetFraction = if (weeklyBudgetSummary.budgetAmount > 0) {
                                (weeklyBudgetSummary.spentAmount / weeklyBudgetSummary.budgetAmount).toFloat().coerceIn(0f, 1f)
                            } else 0f

                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(1.5.dp))
                                    .background(Color(0xFF241C3B))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(budgetFraction)
                                        .background(
                                            if (weeklyBudgetSummary.isOverBudget) {
                                                Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFFF87171)))
                                            } else {
                                                Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF818CF8)))
                                            }
                                        )
                                )
                            }

                            Text(
                                text = if (weeklyBudgetSummary.isOverBudget) {
                                    "+${com.example.features.wealth.formatBudgetAmount(weeklyBudgetSummary.overBudgetAmount)}"
                                } else {
                                    "${weeklyBudgetSummary.progressPercent}%"
                                },
                                color = if (weeklyBudgetSummary.isOverBudget) Color(0xFFF87171) else Color(0xFFA78BFA),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 10.sp,
                                maxLines = 1,
                                softWrap = false
                            )

                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Open Wealth",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    } else {
                        // Empty state: Compact prompt
                        Text(
                            text = "+ Set Budget",
                            color = Color(0xFF38BDF8),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 12.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "Wealth",
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "Set limit",
                                color = Color(0xFF94A3B8),
                                fontSize = 8.5.sp,
                                lineHeight = 10.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Open Wealth",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Floating XP indicators if any
        if (xpFloatEvents.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
            ) {
                var now by remember { mutableStateOf(System.currentTimeMillis()) }
                LaunchedEffect(xpFloatEvents) {
                    while (xpFloatEvents.isNotEmpty()) {
                        now = System.currentTimeMillis()
                        delay(16)
                    }
                }
                
                xpFloatEvents.forEach { event ->
                    val elapsed = (now - event.startTime).coerceIn(0, 1000)
                    val progress = elapsed.toFloat() / 1000f
                    val offsetY = -30.dp * progress
                    val alphaVal = 1f - progress
                    
                    Text(
                        text = "+${event.amount} XP",
                        color = Color(0xFFB593FF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = offsetY)
                            .graphicsLayer { alpha = alphaVal }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // XP Progress Bar with circular glowing thumb endpoint
        val progressFactor = (displayedProgress.value * animatedProgressFactor).coerceIn(0f, 1f)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            val totalWidth = maxWidth

            // Track background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.5.dp)
                    .background(Color(0xFF151426), CircleShape)
            )

            // Active progress fill + glow
            if (progressFactor > 0f) {
                // Soft glow behind progress
                if (glowAlpha.value > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFactor)
                            .height(6.5.dp)
                            .graphicsLayer { alpha = glowAlpha.value }
                            .background(Color(0xFF8D6EFD), CircleShape)
                            .blur(4.dp)
                    )
                }

                // Progress fill gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFactor)
                        .height(6.5.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF7C3AED), Color(0xFFA78BFA))
                            ),
                            CircleShape
                        )
                ) {
                    // Shine Sweep overlay
                    if (shineProgress.value > 0f && shineProgress.value < 1f) {
                        val shineX = shineProgress.value
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colorStops = arrayOf(
                                            (shineX - 0.2f).coerceIn(0f, 1f) to Color.White.copy(alpha = 0f),
                                            shineX to Color.White.copy(alpha = 0.6f),
                                            (shineX + 0.2f).coerceIn(0f, 1f) to Color.White.copy(alpha = 0f)
                                        )
                                    )
                                )
                        )
                    }
                }

                // Circular glowing endpoint / thumb
                val thumbSize = 10.dp
                val thumbOffset = ((totalWidth - thumbSize) * progressFactor).coerceAtLeast(0.dp)

                Box(
                    modifier = Modifier
                        .offset(x = thumbOffset)
                        .size(thumbSize)
                        .background(Color(0xFF8D6EFD).copy(alpha = 0.45f), CircleShape)
                        .padding(1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFE9D5FF), CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreenContent(
    userStats: UserStats,
    mainQuest: MainQuest?,
    priorities: List<PriorityTask>,
    habits: List<Habit>,
    todayXpEarned: Int,
    todayCoinsEarned: Int,
    completedCount: Int,
    totalCount: Int,
    progressPercent: Int,
    isDeleteMode: Boolean,
    hasPlayedEntranceAnimation: Boolean = false,
    isLevelUpActive: Boolean = false,
    onEntranceAnimationComplete: () -> Unit = {},
    onPriorityToggle: (String) -> Unit,
    onHabitClick: (String) -> Unit,
    onDeletePriority: (String) -> Unit,
    onToggleDeleteMode: () -> Unit,
    onClaimQuest: () -> Unit,
    onAddHabitClick: () -> Unit,
    onEditMainQuestClick: () -> Unit,
    onProfileClick: () -> Unit,
    onCoinsClick: () -> Unit,
    onMainQuestAnimationComplete: (String) -> Unit = {},
    previousPercent: Int? = null,
    previousCompleted: Int? = null,
    recentlyCreatedIds: List<String> = emptyList(),
    onRemoveRecentlyCreatedId: (String) -> Unit = {},
    onTodayProgressClick: () -> Unit = {},
    plannerItems: List<PlannerItem> = emptyList(),
    currentTimeMinutes: Int = 0,
    todayDate: String = "",
    onPlannerClick: () -> Unit = {},
    weeklyBudgetSummary: com.example.features.wealth.WeeklyBudgetSummary = com.example.features.wealth.WeeklyBudgetSummary(),
    onWeeklyBudgetClick: () -> Unit = {},
    onWorkspaceClick: () -> Unit = {},
    activeChallenge: com.example.models.Challenge? = null,
    onOpenChallengeDetail: (String) -> Unit = {},
    onExploreChallenges: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    
    // Animation elapsed time (0 to 3000 ms)
    val elapsedTime = remember { Animatable(if (hasPlayedEntranceAnimation) 3000f else 0f) }
    
    // Trigger animation on cold start
    if (!hasPlayedEntranceAnimation) {
        LaunchedEffect(Unit) {
            elapsedTime.animateTo(
                targetValue = 3000f,
                animationSpec = tween(
                    durationMillis = 3000,
                    easing = LinearEasing
                )
            )
            onEntranceAnimationComplete()
        }
    }
    
    val time = elapsedTime.value
    
    // Skip animation helper
    val skipAnimation = {
        coroutineScope.launch {
            elapsedTime.snapTo(3000f)
            onEntranceAnimationComplete()
        }
    }
    
    // Audio and vibration cues based on the animation timeline
    var hasWhooshed by remember { mutableStateOf(false) }
    var hasLeveledUpSound by remember { mutableStateOf(false) }
    var hasVibrated by remember { mutableStateOf(false) }
    
    LaunchedEffect(time) {
        if (time >= 1200f && !hasWhooshed && !hasPlayedEntranceAnimation) {
            hasWhooshed = true
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                try {
                    val toneG = android.media.ToneGenerator(android.media.AudioManager.STREAM_SYSTEM, 60)
                    toneG.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 120)
                    kotlinx.coroutines.delay(200)
                    toneG.release()
                } catch (t: Throwable) {
                    // Ignore sound error on devices without system tone support
                }
            }
        }
        if (time >= 1600f && !hasLeveledUpSound && !hasPlayedEntranceAnimation) {
            hasLeveledUpSound = true
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                try {
                    val toneG = android.media.ToneGenerator(android.media.AudioManager.STREAM_SYSTEM, 100)
                    toneG.startTone(android.media.ToneGenerator.TONE_PROP_ACK, 180)
                    kotlinx.coroutines.delay(250)
                    toneG.release()
                } catch (t: Throwable) {
                    // Ignore sound error on devices without system tone support
                }
            }
        }
        if (time >= 3000f && !hasVibrated && !hasPlayedEntranceAnimation) {
            hasVibrated = true
            try {
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator
                if (vibrator != null && vibrator.hasVibrator()) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        vibrator.vibrate(android.os.VibrationEffect.createOneShot(15, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(15)
                    }
                }
            } catch (t: Throwable) {
                t.printStackTrace()
            }
        }
    }
    
    // 5. Particles config (varying size, opacity, slow motion upwards, depth parallax)
    val particles = remember {
        val list = mutableListOf<SplashParticle>()
        // 55 Far particles (small, faint, slow)
        repeat(55) {
            list.add(
                SplashParticle(
                    xFraction = (1..99).random() / 100f,
                    yInitialFraction = (1..99).random() / 100f,
                    speed = 0.012f + (1..10).random() / 1000f,
                    size = 1.2f + (1..8).random() / 10f, // 1.2dp to 2.0dp
                    maxAlpha = 0.15f + (1..15).random() / 100f, // 0.15 to 0.30
                    depth = 0
                )
            )
        }
        // 30 Medium particles (medium size, medium speed)
        repeat(30) {
            list.add(
                SplashParticle(
                    xFraction = (1..99).random() / 100f,
                    yInitialFraction = (1..99).random() / 100f,
                    speed = 0.025f + (1..15).random() / 1000f,
                    size = 2.0f + (1..10).random() / 10f, // 2.0dp to 3.0dp
                    maxAlpha = 0.35f + (1..25).random() / 100f, // 0.35 to 0.60
                    depth = 1
                )
            )
        }
        // 15 Near particles (large, fast)
        repeat(15) {
            list.add(
                SplashParticle(
                    xFraction = (1..99).random() / 100f,
                    yInitialFraction = (1..99).random() / 100f,
                    speed = 0.045f + (1..25).random() / 1000f,
                    size = 3.2f + (1..15).random() / 10f, // 3.2dp to 4.7dp
                    maxAlpha = 0.60f + (1..30).random() / 100f, // 0.60 to 0.90
                    depth = 2
                )
            )
        }
        list
    }

    val density = androidx.compose.ui.platform.LocalDensity.current
    val particlesWithPx = remember(particles) {
        particles.map { p ->
            p.copy(size = p.size * density.density)
        }
    }

    // Dynamic vertical rays that slowly drift / sway to add rich, living atmosphere
    val rays = remember {
        List(8) {
            VerticalRay(
                xFraction = (5..95).random() / 100f,
                widthFraction = (4..12).random() / 100f,
                maxAlpha = (0.05f + (1..15).random() / 100f),
                speed = (0.1f + (1..10).random() / 20f),
                phaseOffset = (0..314).random() / 100f
            )
        }
    }

    // Shaking effect (0 - 400 ms)
    val shakingOffset = if (time < 400f) {
        val shakeMag = (sin(time / 15f) * 4f) * (1f - time / 400f)
        Offset(shakeMag, shakeMag)
    } else {
        Offset.Zero
    }

    val isIntroActive = !hasPlayedEntranceAnimation

    // Header (AnimatedProfileHeaderSection)
    val headerAlpha: Float
    val headerOffsetY: Float
    // XP Progress Bar
    val barProgress: Float
    // Progress & Quest Cards
    val cardsAlpha: Float
    val cardsScale: Float
    val borderGlowAlpha: Float
    // Other Elements
    val otherAlpha: Float
    val otherOffsetY: Float

    if (isIntroActive) {
        // AnimatedProfileHeaderSection info: 1200ms to 1500ms
        headerAlpha = ((time - 1200f) / 300f).coerceIn(0f, 1f)
        headerOffsetY = lerp(-30f, 0f, headerAlpha)

        // XP Progress Bar: 1500ms to 2100ms
        barProgress = if (time < 1500f) 0f else ((time - 1500f) / 600f).coerceIn(0f, 1f)

        // Cards: 2100ms to 2500ms
        val cardsProgress = ((time - 2100f) / 400f).coerceIn(0f, 1f)
        cardsAlpha = cardsProgress
        val cardsEase = if (cardsProgress > 0f) easeOutBack(cardsProgress) else 0f
        cardsScale = lerp(0.9f, 1.0f, cardsEase)
        borderGlowAlpha = lerp(0.8f, 0.0f, cardsProgress)

        // Other elements: 2500ms to 2900ms
        otherAlpha = ((time - 2500f) / 400f).coerceIn(0f, 1f)
        otherOffsetY = lerp(15f, 0f, otherAlpha)
    } else {
        headerAlpha = 1f
        headerOffsetY = 0f
        barProgress = 1f
        cardsAlpha = 1f
        cardsScale = 1f
        borderGlowAlpha = 0f
        otherAlpha = 1f
        otherOffsetY = 0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090A0F))
    ) {
        // 1. Dashboard layer (visible after 1200ms or if intro is not active)
        if (!isIntroActive || time >= 1200f) {
            val topSafePadding = com.example.ui.components.getTopSafePadding(8.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = topSafePadding, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = if (isLevelUpActive) 0f else headerAlpha
                            translationY = headerOffsetY.dp.toPx()
                        }
                ) {
                    AnimatedProfileHeaderSection(
                        userStats = userStats,
                        onProfileClick = onProfileClick,
                        onCoinsClick = onCoinsClick,
                        onWeeklyBudgetClick = onWeeklyBudgetClick,
                        onWorkspaceClick = onWorkspaceClick,
                        weeklyBudgetSummary = weeklyBudgetSummary,
                        animatedProgressFactor = barProgress
                    )
                }

                // Progress & main quest cards
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = cardsAlpha
                            scaleX = cardsScale
                            scaleY = cardsScale
                        },
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TodayProgressCard(
                        percent = progressPercent,
                        completed = completedCount,
                        total = totalCount,
                        previousPercent = previousPercent,
                        previousCompleted = previousCompleted,
                        modifier = (if (mainQuest != null) Modifier.weight(1f) else Modifier.fillMaxWidth())
                            .border(
                                width = (1.5f * borderGlowAlpha).dp,
                                color = Color(0xFF00E0FF).copy(alpha = borderGlowAlpha),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        onClick = onTodayProgressClick
                    )

                    if (mainQuest != null) {
                        MainQuestCard(
                            quest = mainQuest,
                            onClaimQuest = onClaimQuest,
                            onEditClick = onEditMainQuestClick,
                            modifier = Modifier
                                .weight(1.3f)
                                .border(
                                    width = (1.5f * borderGlowAlpha).dp,
                                    color = Color(0xFF7C3AED).copy(alpha = borderGlowAlpha),
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            onAnimationComplete = onMainQuestAnimationComplete
                        )
                    }
                }

                // Other details list
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = otherAlpha
                            translationY = otherOffsetY.dp.toPx()
                        },
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TodayPlanCard(
                        items = plannerItems,
                        currentTimeMinutes = currentTimeMinutes,
                        todayDate = todayDate,
                        onOpenPlanner = onPlannerClick
                    )

                    com.example.features.challenges.ActiveChallengeHomeCard(
                        activeChallenge = activeChallenge,
                        todayIso = todayDate.ifBlank { com.example.utils.PlannerDateHelper.getTodayIso() },
                        onOpenChallenge = onOpenChallengeDetail,
                        onExploreChallenges = onExploreChallenges
                    )

                    TopPrioritiesSection(
                        priorities = priorities,
                        isDeleteMode = isDeleteMode,
                        onToggle = onPriorityToggle,
                        onDelete = onDeletePriority,
                        onToggleDeleteMode = onToggleDeleteMode,
                        recentlyCreatedIds = recentlyCreatedIds,
                        onRemoveRecentlyCreatedId = onRemoveRecentlyCreatedId
                    )

                    HabitsSection(
                        habits = habits,
                        onHabitClick = onHabitClick,
                        onAddHabitClick = onAddHabitClick
                    )

                    Spacer(modifier = Modifier.height(110.dp))
                }
            }
        }

        // 2. Splash / Intro Layer (drawn on top, fades out smoothly from 1200ms to 1500ms)
        if (isIntroActive) {
            val splashAlpha = (1f - (time - 1200f) / 300f).coerceIn(0f, 1f)
            if (splashAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = splashAlpha }
                ) {
                    // Draw background and mystical effects in Canvas
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDrag = { _, _ -> },
                                    onDragEnd = {
                                        if (time < 2800f) skipAnimation()
                                    }
                                )
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (time < 2800f) skipAnimation()
                            }
                    ) {
                        // 1. Solid dark background
                        drawRect(color = Color(0xFF0B0B0F))

                        // 2. Base Glow Centered at bottom (mysterious violet energy source)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF7C3AED).copy(alpha = 0.22f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width / 2f, size.height),
                                radius = size.width * 0.75f
                            )
                        )

                        // 3. Wide central purple beam (brightest at the bottom, gradually fading up, no sharp boundaries)
                        val centralBeamWidth = size.width * 0.5f
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0x227C3AED),
                                    Color(0x407C3AED), // center of wide beam
                                    Color(0x227C3AED),
                                    Color.Transparent
                                ),
                                startX = (size.width - centralBeamWidth) / 2f,
                                endX = (size.width + centralBeamWidth) / 2f
                            ),
                            topLeft = Offset((size.width - centralBeamWidth) / 2f, 0f),
                            size = androidx.compose.ui.geometry.Size(centralBeamWidth, size.height)
                        )

                        // 4. Overlapping vertical gradient rectangles for central beam fade
                        val centralCoreWidth = size.width * 0.25f
                        for (i in 1..4) {
                            val w = centralCoreWidth * (1f - (i - 1) * 0.2f)
                            val a = 0.12f * (1f - (i - 1) * 0.15f)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFF7C3AED).copy(alpha = a)
                                    ),
                                    startY = 0f,
                                    endY = size.height
                                ),
                                topLeft = Offset((size.width - w) / 2f, 0f),
                                size = androidx.compose.ui.geometry.Size(w, size.height)
                            )
                        }

                        // 5. Dynamic swaying vertical soft purple rays (rising from the bottom)
                        rays.forEach { ray ->
                            val sineWave = sin((time / 1000f) * ray.speed + ray.phaseOffset)
                            val currentAlpha = ray.maxAlpha * (0.5f + 0.5f * sineWave)
                            val rayWidth = size.width * ray.widthFraction
                            val rayX = (ray.xFraction * size.width) + (sineWave * 20f)

                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFF8D6EFD).copy(alpha = currentAlpha)
                                    ),
                                    startY = 0f,
                                    endY = size.height
                                ),
                                topLeft = Offset(rayX - rayWidth / 2f, 0f),
                                size = androidx.compose.ui.geometry.Size(rayWidth, size.height)
                            )
                        }

                        // 6. Soft fog near the bottom part
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xFF7C3AED).copy(alpha = 0.10f)
                                ),
                                startY = size.height * 0.7f,
                                endY = size.height
                            ),
                            topLeft = Offset(0f, size.height * 0.7f),
                            size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.3f)
                        )

                        // 7. Depth-layered particles with parallax and edge fading
                        particlesWithPx.forEach { p ->
                            val currentSpeed = when (p.depth) {
                                0 -> p.speed * 0.6f
                                1 -> p.speed * 1.0f
                                else -> p.speed * 1.5f
                            }
                            val yFraction = (p.yInitialFraction - (time / 1000f) * currentSpeed) % 1.0f
                            val finalYFraction = if (yFraction < 0f) yFraction + 1.0f else yFraction

                            val px = p.xFraction * size.width
                            val py = finalYFraction * size.height

                            val verticalFade = if (finalYFraction < 0.2f) {
                                finalYFraction / 0.2f
                            } else if (finalYFraction > 0.8f) {
                                (1.0f - finalYFraction) / 0.2f
                            } else {
                                1f
                            }

                            val drawAlpha = p.maxAlpha * verticalFade

                            drawCircle(
                                color = Color(0xFFC084FC).copy(alpha = drawAlpha),
                                radius = p.size,
                                center = Offset(px, py) + shakingOffset
                            )
                        }
                    }

                    // Overlay with logo and slogan
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        // Skip Button (soft violet, low opacity, clean)
                        Text(
                            text = "Skip ➔",
                            color = Color(0xFFD8B4FE).copy(alpha = 0.6f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 54.dp, end = 24.dp)
                                .clickable { skipAnimation() }
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Logo "LevelUP" with ~40% reduced and softer shadow glow
                            val logoAlpha = (time / 800f).coerceIn(0f, 1f)
                            val logoScale = lerp(0.95f, 1.0f, logoAlpha)

                            Text(
                                text = "LevelUP",
                                color = Color.White,
                                fontSize = 44.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                style = androidx.compose.ui.text.TextStyle(
                                    shadow = Shadow(
                                        color = Color(0x907C3AED), // 40% softer color than solid
                                        offset = Offset.Zero,
                                        blurRadius = 15f * logoAlpha // 40% reduced blur radius from 25f to 15f
                                    )
                                ),
                                modifier = Modifier.graphicsLayer {
                                    alpha = logoAlpha
                                    scaleX = logoScale
                                    scaleY = logoScale
                                }
                            )

                            // Slogan "Now or never" (65-70% size, 75% opacity, light purple, NO glow)
                            val sloganAlpha = ((time - 700f) / 400f).coerceIn(0f, 1f)
                            val sloganScale = lerp(1.1f, 1.0f, sloganAlpha)

                            if (time >= 700f) {
                                val sloganBlur = (8f * (1f - sloganAlpha)).coerceIn(0f, 8f)
                                Text(
                                    text = "Now or never",
                                    color = Color(0xFFD8B4FE).copy(alpha = 0.75f * sloganAlpha),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Normal,
                                    letterSpacing = 2.sp,
                                    modifier = Modifier
                                        .graphicsLayer {
                                            scaleX = sloganScale
                                            scaleY = sloganScale
                                        }
                                        .blur(sloganBlur.dp)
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
fun ProfileHeaderSection(userStats: UserStats, onProfileClick: () -> Unit) {
    AnimatedProfileHeaderSection(
        userStats = userStats,
        onProfileClick = onProfileClick,
        onCoinsClick = {}
    )
}


@Composable
fun TodayProgressCard(
    percent: Int,
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier,
    previousPercent: Int? = null,
    previousCompleted: Int? = null,
    onClick: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current

    val initialPercent = (previousPercent ?: percent).toFloat()
    val initialCompleted = (previousCompleted ?: completed).toFloat()

    val displayedPercent = remember { Animatable(initialPercent) }
    val displayedCompleted = remember { Animatable(initialCompleted) }
    val shineProgress = remember { Animatable(0f) }
    val epicShineProgress = remember { Animatable(0f) }
    
    val initialGlow = if (initialPercent >= 100f) 0.25f else 0f
    val glowAlpha = remember { Animatable(initialGlow) }
    
    val initialCompletedRatio = if (initialPercent >= 100f) 1.0f else 0f
    val completedStateRatio = remember { Animatable(initialCompletedRatio) }
    
    // Wave/Ripple properties (Energy Pulse)
    val energyWaveRadius = remember { Animatable(0f) }
    val energyWaveAlpha = remember { Animatable(0f) }

    LaunchedEffect(percent, completed) {
        val targetPercent = percent.toFloat()
        val targetCompleted = completed.toFloat()

        // CRITICAL: Compute if it is an epic 100% moment BEFORE any delays!
        val isEpic = targetPercent >= 100f && displayedPercent.value < 100f

        // Reset completed state if progress goes back under 100%
        if (targetPercent < 100f && displayedPercent.value >= 100f) {
            launch {
                completedStateRatio.animateTo(0f, animationSpec = tween(durationMillis = 400, easing = EaseInOutSine))
            }
            launch {
                glowAlpha.animateTo(0f, animationSpec = tween(durationMillis = 400, easing = EaseInOutSine))
            }
        }

        if (targetPercent > displayedPercent.value) {
            // Крок 2: Показується +XP (або виконується задача), бари не рухаються.
            delay(400)

            // Крок 3 & 4: Заповнюється плавно до нового значення. Цифри плавно змінюються.
            val diffPercent = targetPercent - displayedPercent.value
            val fillDuration = if (diffPercent < 1f) 200 else 500
            val textDuration = if (diffPercent < 1f) 200 else 400

            launch {
                displayedPercent.animateTo(
                    targetValue = targetPercent,
                    animationSpec = tween(durationMillis = fillDuration, easing = FastOutSlowInEasing)
                )
            }
            launch {
                displayedCompleted.animateTo(
                    targetValue = targetCompleted,
                    animationSpec = tween(durationMillis = textDuration, easing = LinearOutSlowInEasing)
                )
            }

            delay(fillDuration.toLong())

            if (isEpic) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress) // strong feel
                
                // Крок 1: Пауза ≈150 мс
                delay(150)
                
                // Крок 2: Glow Build (≈300 мс, Opacity 0% -> 100%)
                glowAlpha.animateTo(1.0f, animationSpec = tween(durationMillis = 300, easing = EaseOutQuad))
                
                // Крок 3: Shine Sweep (≈250 мс)
                epicShineProgress.snapTo(0f)
                epicShineProgress.animateTo(
                    targetValue = 1.0f,
                    animationSpec = tween(durationMillis = 250, easing = LinearEasing)
                )
                epicShineProgress.snapTo(0f)

                // Крок 4: Energy Pulse / Ripple (≈300 мс)
                // Одразу після Shine запускається Energy Pulse (Ripple) - круглий, напівпрозорий, плавно збільшується і зникає
                launch {
                    energyWaveAlpha.snapTo(0.4f)
                    energyWaveRadius.snapTo(0f)
                    launch {
                        energyWaveRadius.animateTo(
                            targetValue = 1.5f,
                            animationSpec = tween(durationMillis = 300, easing = EaseOutQuad)
                        )
                        energyWaveRadius.snapTo(0f)
                    }
                    launch {
                        energyWaveAlpha.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 300, easing = EaseInOutSine)
                        )
                        energyWaveAlpha.snapTo(0f)
                    }
                }
                delay(300) // Зачекати завершення пульсу
                
                // Крок 5: Перехід у Completed State (≈150 мс)
                launch {
                    completedStateRatio.animateTo(1.0f, animationSpec = tween(durationMillis = 150, easing = EaseInOutSine))
                }
                launch {
                    glowAlpha.animateTo(0.25f, animationSpec = tween(durationMillis = 500, easing = EaseInOutSine))
                }
            } else {
                // light haptic touch feedback when complete
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                
                // Let's run a standard shine sweep on the partial arc
                shineProgress.snapTo(0f)
                shineProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 350, easing = LinearEasing)
                )
                shineProgress.snapTo(0f)
            }
        } else {
            // instant update
            displayedPercent.snapTo(targetPercent)
            displayedCompleted.snapTo(targetCompleted)
        }
    }

    Card(
        modifier = modifier
            .height(148.dp)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = Color(0xFF8D6EFD))
                    ) {
                        onClick()
                    }
                } else Modifier
            ),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
        border = BorderStroke(1.dp, Color(0xFF1D1F30)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "TODAY'S PROGRESS",
                color = Color(0xFF9CA3AF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                modifier = Modifier.fillMaxWidth()
            )

            // Circular progress Box of 110.dp allows all rays and glows to render unclipped!
            Box(
                modifier = Modifier.size(110.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Кільце має товстіший контур на 15-20% у Completed State (6.dp замість 5.dp)
                    val strokeWidth = (5.dp + (1.dp * completedStateRatio.value)).toPx()
                    val circleDiameter = 62.dp.toPx()
                    val radius = (circleDiameter - 5.dp.toPx()) / 2f // keep radius based on standard 5.dp center
                    val center = Offset(size.width / 2f, size.height / 2f)
                    
                    val arcSize = Size(radius * 2f, radius * 2f)
                    val topLeft = Offset(center.x - radius, center.y - radius)

                    // Soft glow backdrop
                    if (glowAlpha.value > 0f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF8D6EFD).copy(alpha = glowAlpha.value * 0.55f),
                                    Color(0xFFB593FF).copy(alpha = glowAlpha.value * 0.2f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = radius * 2.2f
                            ),
                            radius = radius * 2.2f,
                            center = center
                        )
                    }

                    // Gray Track
                    drawCircle(
                        color = Color(0x1F212338),
                        radius = radius,
                        center = center,
                        style = Stroke(width = strokeWidth)
                    )

                    // Soft glow ring
                    if (glowAlpha.value > 0f) {
                        drawArc(
                            color = Color(0xFFB593FF).copy(alpha = glowAlpha.value * 0.45f),
                            startAngle = -90f,
                            sweepAngle = (displayedPercent.value / 100f) * 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth + 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Active Arc (Transition to pure glorious glowing purple at 100%)
                    val activeBrush = if (displayedPercent.value >= 99f) {
                        Brush.sweepGradient(
                            colors = listOf(Color(0xFF8D6EFD), Color(0xFFB593FF), Color(0xFF8D6EFD))
                        )
                    } else {
                        Brush.sweepGradient(
                            colors = listOf(Color(0xFF00F0FF), Color(0xFF8D6EFD), Color(0xFF00F0FF))
                        )
                    }

                    drawArc(
                        brush = activeBrush,
                        startAngle = -90f,
                        sweepAngle = (displayedPercent.value / 100f) * 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Epic Shine Sweep (Step 3) - дуже тонкий блиск саме по кільцю
                    if (epicShineProgress.value > 0f && epicShineProgress.value < 1f) {
                        val shineAngle = -90f + (epicShineProgress.value * 360f)
                        val fadeAlpha = if (epicShineProgress.value < 0.2f) {
                            (epicShineProgress.value / 0.2f)
                        } else if (epicShineProgress.value > 0.8f) {
                            ((1.0f - epicShineProgress.value) / 0.2f)
                        } else {
                            1.0f
                        }
                        drawArc(
                            color = Color.White.copy(alpha = fadeAlpha * 0.9f),
                            startAngle = shineAngle - 20f,
                            sweepAngle = 40f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth + 1.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Shine Sweep highlight (Under 100% update)
                    if (shineProgress.value > 0f && shineProgress.value < 1f) {
                        val totalSweep = (displayedPercent.value / 100f) * 360f
                        val shineAngle = -90f + (shineProgress.value * totalSweep)
                        drawArc(
                            color = Color.White.copy(alpha = 0.75f),
                            startAngle = shineAngle - 15f,
                            sweepAngle = 30f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth + 1.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Energy Pulse thin wave / ripple (Step 4)
                    if (energyWaveAlpha.value > 0f) {
                        val waveRadius = radius * (1.0f + energyWaveRadius.value * 0.45f)
                        drawCircle(
                            color = Color(0xFFB593FF).copy(alpha = energyWaveAlpha.value * 0.35f),
                            radius = waveRadius,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }

                    // Energy Aura (faint, static starburst halo in Completed State) - Легка енергетична аура навколо кільця
                    if (completedStateRatio.value > 0f) {
                        val startRad = radius + strokeWidth / 2f
                        val numRays = 18
                        val stepDeg = 360f / numRays
                        for (i in 0 until numRays) {
                            val angleRad = Math.toRadians((i * stepDeg + 12).toDouble())
                            val cos = Math.cos(angleRad).toFloat()
                            val sin = Math.sin(angleRad).toFloat()
                            
                            val startX = center.x + cos * startRad
                            val startY = center.y + sin * startRad
                            
                            // Short, subtle rays for a beautiful noise-like energy aura
                            val currentEndRad = when (i % 3) {
                                0 -> startRad + 6.dp.toPx()
                                1 -> startRad + 4.dp.toPx()
                                else -> startRad + 5.dp.toPx()
                            }
                            val endX = center.x + cos * currentEndRad
                            val endY = center.y + sin * currentEndRad
                            
                            drawLine(
                                color = Color(0xFFB593FF).copy(alpha = completedStateRatio.value * 0.12f),
                                start = Offset(startX, startY),
                                end = Offset(endX, endY),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }
                }
                
                Text(
                    text = "${displayedPercent.value.toInt()}%",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Text(
                text = "${displayedCompleted.value.toInt()} / $total completed",
                color = Color(0xFF9CA3AF),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}


@Composable
fun TopPrioritiesSection(
    priorities: List<PriorityTask>,
    isDeleteMode: Boolean,
    onToggle: (String) -> Unit,
    onDelete: (String) -> Unit,
    onToggleDeleteMode: () -> Unit,
    recentlyCreatedIds: List<String> = emptyList(),
    onRemoveRecentlyCreatedId: (String) -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TOP PRIORITIES",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                
                IconButton(
                    onClick = onToggleDeleteMode,
                    modifier = Modifier.size(20.dp)
                ) {
                    Icon(
                        imageVector = if (isDeleteMode) Icons.Default.Check else Icons.Default.MoreVert,
                        contentDescription = "Manage",
                        tint = Color(0xFF9CA3AF),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Priority Rows
            priorities.forEach { task ->
                val isNew = task.id in recentlyCreatedIds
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
                        onRemoveRecentlyCreatedId(task.id)
                    }
                }

                Row(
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
                                        cornerRadius = CornerRadius((6 + i).dp.toPx()),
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
                                    cornerRadius = CornerRadius(6.dp.toPx()),
                                    style = Stroke(width = 1.dp.toPx())
                                )
                            }
                        }
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF161726))
                        .testTag("priority_item_${task.id}")
                        .clickable { onToggle(task.id) }
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Colored Left Edge Border
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(42.dp)
                            .background(Color(task.level.colorHex))
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Priority Icon
                    val icon = when (task.iconName) {
                        "Gym" -> Icons.Default.FitnessCenter
                        "Work" -> Icons.Default.Work
                        "Study" -> Icons.Default.School
                        "Health" -> Icons.Default.Favorite
                        "Personal" -> Icons.Default.Person
                        "Other" -> Icons.Default.MoreHoriz
                        else -> Icons.Default.Star
                    }
                    
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(Color(task.level.colorHex).copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = task.iconName,
                            tint = Color(task.level.colorHex),
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Text Details
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = com.example.features.planner.formatCleanPlanTitle(task.title),
                            color = if (task.completed) Color(0xFF9CA3AF) else Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = task.level.displayName,
                            color = Color(task.level.colorHex),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Checkbox / Delete Button
                    if (isDeleteMode) {
                        IconButton(
                            onClick = { onDelete(task.id) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = Color(0xFFE53935),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .border(
                                    width = 1.2.dp,
                                    color = if (task.completed) Color(task.level.colorHex) else Color(0xFF4B5563),
                                    shape = CircleShape
                                )
                                .background(
                                    color = if (task.completed) Color(task.level.colorHex) else Color.Transparent,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (task.completed) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Completed",
                                    tint = Color.Black,
                                    modifier = Modifier.size(11.dp)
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
fun HabitsSection(
    habits: List<Habit>,
    onHabitClick: (String) -> Unit,
    onAddHabitClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HABITS",
                color = Color(0xFF9CA3AF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "Edit",
                color = Color(0xFF8D6EFD),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { onAddHabitClick() }
            )
        }

        if (habits.size <= 5) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                habits.forEach { habit ->
                    Box(modifier = Modifier.weight(1f)) {
                        HabitTile(habit = habit, onClick = { onHabitClick(habit.id) })
                    }
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val spacing = 6.dp
                val itemsVisible = 5
                val itemWidth = (maxWidth - spacing * (itemsVisible - 1)) / itemsVisible
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(spacing)
                ) {
                    habits.forEach { habit ->
                        Box(modifier = Modifier.width(itemWidth)) {
                            HabitTile(habit = habit, onClick = { onHabitClick(habit.id) })
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun HabitTile(habit: Habit, onClick: () -> Unit) {
    val categoryColor = when (habit.iconName) {
        "Water" -> Color(0xFF4FC3F7)
        "Reading" -> Color(0xFFA78BFA)
        "Sleep" -> Color(0xFF7C3AED)
        "Creatine" -> Color(0xFF22C55E)
        "Meditate" -> Color(0xFFE91E63)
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
        "Workout" -> Icons.Default.FitnessCenter
        "Nutrition" -> Icons.Default.Restaurant
        else -> Icons.Default.Star
    }

    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    val isCompleted = habit.completed
    val willCompleteOnTap = (habit.currentValue + habit.incrementStep) >= habit.maxValue
    val initialProgress = if (habit.maxValue > 0f) habit.currentValue / habit.maxValue else 0f

    val buttonScale = remember { Animatable(1f) }
    val glowAlpha = remember { Animatable(0f) }
    val rippleScale = remember { Animatable(0f) }
    val rippleAlpha = remember { Animatable(0f) }

    val progressPercent = remember { Animatable(initialProgress) }
    val checkmarkScale = remember { Animatable(if (isCompleted) 1f else 0.7f) }
    val checkmarkAlpha = remember { Animatable(if (isCompleted) 1f else 0f) }

    LaunchedEffect(habit.currentValue, habit.maxValue, habit.completed) {
        val target = if (habit.maxValue > 0f) habit.currentValue / habit.maxValue else 0f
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
            .height(132.dp)
            .testTag("habit_tile_${habit.id}")
            .graphicsLayer {
                scaleX = buttonScale.value
                scaleY = buttonScale.value
            }
            .clickable(
                enabled = !isCompleted,
                onClick = {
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
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .drawBehind {
                if (glowAlpha.value > 0f) {
                    val color = categoryColor.copy(alpha = glowAlpha.value * 0.15f)
                    drawRoundRect(
                        color = color,
                        size = size,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx()),
                        style = Stroke(width = 16.dp.toPx())
                    )
                    drawRoundRect(
                        color = categoryColor.copy(alpha = glowAlpha.value * 0.4f),
                        size = size,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx()),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
            },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
        border = BorderStroke(
            1.dp,
            if (glowAlpha.value > 0f) categoryColor.copy(alpha = glowAlpha.value) else Color(0xFF1D1F30)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Habit Icon
            Icon(
                imageVector = icon,
                contentDescription = habit.title,
                tint = categoryColor,
                modifier = Modifier.size(18.dp)
            )

            // Habit Name
            Text(
                text = habit.title,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Circular progress indicator centered with checkmark
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                val currentSweep = progressPercent.value * 360f

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val size = size.minDimension
                    val strokeWidth = 2.5.dp.toPx()
                    val radius = (size - strokeWidth) / 2f
                    val center = Offset(size / 2f, size / 2f)

                    // Track
                    drawCircle(
                        color = Color(0x1F212338),
                        radius = radius,
                        center = center,
                        style = Stroke(width = strokeWidth)
                    )

                    // Arc progress
                    drawArc(
                        color = categoryColor,
                        startAngle = -90f,
                        sweepAngle = currentSweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                // Energy Ripple wave inside/around the circle
                if (rippleAlpha.value > 0f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = categoryColor.copy(alpha = rippleAlpha.value * 0.6f),
                            radius = 60.dp.toPx() * rippleScale.value,
                            center = Offset(size.width / 2f, size.height / 2f),
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }
                }

                // Checkmark inside the circle
                if (isCompleted) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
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
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }

            // Value text in Category Color
            val displayProgressStr = if (isCompleted) {
                if (habit.iconName == "Water") {
                    "${habit.maxValue.toInt()} ${habit.unit}"
                } else if (habit.iconName == "Sleep") {
                    val h = habit.maxValue.toInt()
                    "${h}h"
                } else {
                    "Done"
                }
            } else {
                when (habit.iconName) {
                    "Water" -> "${habit.currentValue.toInt()} ${habit.unit}"
                    "Sleep" -> if (habit.currentValue == 0f) "0 h" else {
                        val h = habit.currentValue.toInt()
                        val m = ((habit.currentValue - h) * 60).toInt()
                        if (m > 0) "${h}h ${m}m" else "${h}h"
                    }
                    "Reading" -> "${habit.currentValue.toInt()} / ${habit.maxValue.toInt()} ${habit.unit}"
                    "Meditate" -> "${habit.currentValue.toInt()} / ${habit.maxValue.toInt()} ${habit.unit}"
                    else -> {
                        if (habit.unit.isNotEmpty()) {
                            "${habit.currentValue.toInt()}/${habit.maxValue.toInt()} ${habit.unit}"
                        } else {
                            "${habit.currentValue.toInt()}/${habit.maxValue.toInt()}"
                        }
                    }
                }
            }

            Text(
                text = displayProgressStr,
                color = categoryColor,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Status label e.g., "70%", "Good", "Today"
            val displaySubtitle = if (isCompleted) "Done" else habit.subtitle
            Text(
                text = displaySubtitle,
                color = Color(0xFF9CA3AF),
                fontSize = 8.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


@Composable
fun QuickStatsSection(xp: Int, coins: Int, doneText: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
        border = BorderStroke(1.dp, Color(0xFF1D1F30)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // XP Column
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HexagonXpBadge()
                Column(
                    verticalArrangement = Arrangement.spacedBy((-3).dp)
                ) {
                    Text(
                        text = "$xp",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Today's XP",
                        color = Color(0xFF9CA3AF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(Color(0xFF1D1F30))
            )

            // Coin Column
            Row(
                modifier = Modifier.weight(1.1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GoldCoinBadge()
                Column(
                    verticalArrangement = Arrangement.spacedBy((-3).dp)
                ) {
                    Text(
                        text = "$coins",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Coins Earned",
                        color = Color(0xFF9CA3AF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(Color(0xFF1D1F30))
            )

            // Check Column
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GreenCheckBadge()
                Column(
                    verticalArrangement = Arrangement.spacedBy((-3).dp)
                ) {
                    Text(
                        text = doneText,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tasks Done",
                        color = Color(0xFF9CA3AF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}



