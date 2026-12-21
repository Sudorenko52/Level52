package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Standard sizes for the LevelUP Monarch Coin across all app modules.
 */
enum class MonarchCoinSize(val dp: Dp) {
    XS(20.dp),  // Dense inline cards, task lists, habit rows, top pill
    S(28.dp),   // Stats cards, modals, dialog summaries
    M(36.dp),   // Quest completion, reward cards, profile cards
    L(48.dp),   // Reward Hub banner, level up screens
    XL(64.dp)   // Hero celebration dialogs, large coin animation
}

/**
 * Master LevelUP Monarch Coin Composable.
 * Renders the official CoinModel asset (R.drawable.coin_model) with hardware-accelerated
 * scaling, ambient purple aura glow, and subtle breathing animation.
 */
@Composable
fun MonarchCoin(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    glow: Boolean = true,
    animated: Boolean = false,
    glowColor: Color = Color(0xFFA855F7)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "monarch_coin_ambient")
    val pulseGlow by if (animated) {
        infiniteTransition.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseGlow"
        )
    } else {
        remember { mutableFloatStateOf(1.0f) }
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (glow) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        scaleX = if (animated) pulseGlow * 1.15f else 1.10f
                        scaleY = if (animated) pulseGlow * 1.15f else 1.10f
                    }
                    .background(
                        brush = Brush.radialGradient(
                            0.0f to glowColor.copy(alpha = if (animated) 0.40f else 0.28f),
                            0.7f to glowColor.copy(alpha = 0.10f),
                            1.0f to Color.Transparent
                        ),
                        shape = CircleShape
                    )
            )
        }

        Image(
            painter = painterResource(id = R.drawable.coin_model),
            contentDescription = "Monarch Coin",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (animated) {
                        scaleX = pulseGlow
                        scaleY = pulseGlow
                    }
                }
        )
    }
}

/**
 * Compact Monarch Coin Badge for rewards, lists, and task/quest cards.
 * E.g. "+10", "55", "-20".
 */
@Composable
fun MonarchCoinBadge(
    amount: Int,
    modifier: Modifier = Modifier,
    size: MonarchCoinSize = MonarchCoinSize.XS,
    showPrefix: Boolean = true,
    isNegative: Boolean = false,
    fontSize: TextUnit? = null,
    onClick: (() -> Unit)? = null
) {
    val coinSize = size.dp
    val textFontSize = fontSize ?: when (size) {
        MonarchCoinSize.XS -> 11.5.sp
        MonarchCoinSize.S -> 13.sp
        MonarchCoinSize.M -> 15.sp
        MonarchCoinSize.L -> 18.sp
        MonarchCoinSize.XL -> 22.sp
    }

    val prefix = if (isNegative) "-" else if (showPrefix && amount > 0) "+" else ""
    val textColor = if (isNegative) Color(0xFFEF4444) else Color.White

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
            } else Modifier
        )
    ) {
        MonarchCoin(
            size = coinSize,
            glow = true
        )
        Text(
            text = "$prefix$amount",
            color = textColor,
            fontSize = textFontSize,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Reward Row displaying [MonarchCoin] + amount + "Coins" label for Quests, Habits, and Tasks.
 */
@Composable
fun MonarchCoinRewardRow(
    amount: Int,
    modifier: Modifier = Modifier,
    coinSize: Dp = 15.dp,
    fontSize: TextUnit = 12.sp,
    includeLabel: Boolean = false,
    label: String = "Coins"
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
    ) {
        MonarchCoin(
            size = coinSize,
            glow = true
        )
        Text(
            text = "+$amount",
            color = Color.White,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
        if (includeLabel) {
            Text(
                text = label,
                color = Color(0xFFA78BFA),
                fontSize = (fontSize.value * 0.85f).sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Animated Coin celebration effect for earning or spending coins.
 * Scales, pulses purple energy, and settles smoothly.
 */
@Composable
fun AnimatedMonarchCoinEarning(
    amount: Int,
    isSpending: Boolean = false,
    onFinished: () -> Unit = {}
) {
    val scale = remember { Animatable(0.4f) }
    val alpha = remember { Animatable(0f) }
    val glowIntensity = remember { Animatable(0.3f) }

    LaunchedEffect(Unit) {
        // Step 1: Pop in with scale & fade
        scale.animateTo(1.25f, animationSpec = tween(220, easing = EaseOutBack))
        alpha.animateTo(1f, animationSpec = tween(150))
        glowIntensity.animateTo(1.4f, animationSpec = tween(200))

        // Step 2: Settle to normal size with gentle bounce
        scale.animateTo(1.0f, animationSpec = tween(180, easing = LinearOutSlowInEasing))
        glowIntensity.animateTo(1.0f, animationSpec = tween(250))

        onFinished()
    }

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = alpha.value
            },
        contentAlignment = Alignment.Center
    ) {
        MonarchCoin(
            size = MonarchCoinSize.XL.dp,
            glow = true,
            animated = true
        )
    }
}
