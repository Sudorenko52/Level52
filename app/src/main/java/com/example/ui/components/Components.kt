package com.example

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Bundle
import android.os.Vibrator
import android.os.VibrationEffect
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.MonarchCoin
import com.example.features.profile.AvatarView
import kotlin.math.sin
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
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
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.ContentScale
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
import com.example.localization.LocalStrings
import com.example.shared.components.inputs.TagInputField
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.features.profile.ProfileOptionItem
import com.example.features.profile.AvatarView

@Composable
fun HexagonLevelBadge(level: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val size = size.minDimension
            val radius = size / 2f
            val centerX = size / 2f
            val centerY = size / 2f
            
            val path = Path().apply {
                for (i in 0 until 6) {
                    // Offset angle by 30 deg so point is at top/bottom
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
            text = level.toString(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}


@Composable
fun SmallHexagonXpBadge(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sizeDimension = this.size.minDimension
            val radius = sizeDimension / 2f
            val centerX = sizeDimension / 2f
            val centerY = sizeDimension / 2f
            
            val path = Path().apply {
                for (i in 0 until 6) {
                    val angle = (i * 60 - 30) * Math.PI / 180f
                    val x = centerX + radius * kotlin.math.cos(angle).toFloat()
                    val y = centerY + radius * kotlin.math.sin(angle).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            
            // Solid vibrant purple
            drawPath(
                path = path,
                color = Color(0xFF8D6EFD)
            )
        }
        Text(
            text = "XP",
            color = Color(0xFF090A11), // Dark contrast text
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (size < 16.dp) 5.5.sp else 6.5.sp,
            style = androidx.compose.ui.text.TextStyle(
                platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                    includeFontPadding = false
                )
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.offset(y = (-1.2).dp)
        )
    }
}


@Composable
fun SmallGoldCoinBadge(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp
) {
    MonarchCoin(
        modifier = modifier,
        size = size,
        glow = true
    )
}


@Composable
fun MainQuestCard(
    quest: MainQuest,
    onClaimQuest: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
    onAnimationComplete: (String) -> Unit = {}
) {
    val s = LocalStrings.current
    val coroutineScope = rememberCoroutineScope()

    var hasTriggeredAnimation by remember(quest.id) { mutableStateOf(false) }
    var animationRunning by remember(quest.id) { mutableStateOf(false) }

    val animatedProgress = remember(quest.id) { Animatable(quest.progress) }
    val cardScale = remember(quest.id) { Animatable(1f) }
    val glowOffset = remember(quest.id) { Animatable(-1f) }
    val bannerAlpha = remember(quest.id) { Animatable(0f) }
    val bannerOffsetY = remember(quest.id) { Animatable(20f) }
    val xpAlpha = remember(quest.id) { Animatable(0f) }
    val xpOffsetY = remember(quest.id) { Animatable(15f) }
    val coinAlpha = remember(quest.id) { Animatable(0f) }
    val coinOffsetY = remember(quest.id) { Animatable(15f) }

    var showCompletedBanner by remember(quest.id) { mutableStateOf(false) }
    var showXpRewardAnim by remember(quest.id) { mutableStateOf(false) }
    var showCoinRewardAnim by remember(quest.id) { mutableStateOf(false) }

    // Sync progress changes
    LaunchedEffect(quest.progress) {
        if (quest.progress < 1f) {
            animatedProgress.snapTo(quest.progress)
        }
    }

    // Completion Animation Orchestration
    LaunchedEffect(quest.progress, quest.isAnimShown) {
        if (quest.progress >= 1f && !quest.isAnimShown && !hasTriggeredAnimation) {
            hasTriggeredAnimation = true
            animationRunning = true

            // Step 1 - Progress Finish: 500-700ms smooth fill to 100%
            animatedProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )

            // Step 2 - Victory Effect: Scale 1.00 -> 1.04 -> 1.00 in 300-400ms
            cardScale.animateTo(1.04f, animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing))
            cardScale.animateTo(1f, animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing))

            // Step 3 - Card Glow: Purple glow sweep over 600ms
            glowOffset.animateTo(2.0f, animationSpec = tween(durationMillis = 600, easing = LinearEasing))

            // Step 4 - Quest Complete Banner: Fade + Slide Up in 500ms, shown for 2 seconds
            bannerAlpha.snapTo(0f)
            bannerOffsetY.snapTo(20f)
            showCompletedBanner = true
            
            val jobAlpha = launch {
                bannerAlpha.animateTo(1f, animationSpec = tween(durationMillis = 500))
            }
            val jobOffset = launch {
                bannerOffsetY.animateTo(0f, animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing))
            }
            jobAlpha.join()
            jobOffset.join()

            delay(2000)

            // Fade out banner
            bannerAlpha.animateTo(0f, animationSpec = tween(durationMillis = 300))
            showCompletedBanner = false

            // Step 5 - Reward Animation: +500 XP then +200 Coins flying sequentially
            showXpRewardAnim = true
            xpAlpha.snapTo(0f)
            xpOffsetY.snapTo(15f)
            val xpA = launch { xpAlpha.animateTo(1f, tween(300)) }
            val xpO = launch { xpOffsetY.animateTo(-40f, tween(400, easing = FastOutSlowInEasing)) }
            xpA.join()
            xpO.join()
            delay(150)
            xpAlpha.animateTo(0f, tween(200))
            showXpRewardAnim = false

            showCoinRewardAnim = true
            coinAlpha.snapTo(0f)
            coinOffsetY.snapTo(15f)
            val coinA = launch { coinAlpha.animateTo(1f, tween(300)) }
            val coinO = launch { coinOffsetY.animateTo(-40f, tween(400, easing = FastOutSlowInEasing)) }
            coinA.join()
            coinO.join()
            delay(150)
            coinAlpha.animateTo(0f, tween(200))
            showCoinRewardAnim = false

            animationRunning = false

            // Step 6 & 7 - Claim rewards and mark as animated in DB
            onClaimQuest()
            onAnimationComplete(quest.id)
        }
    }

    val isCompletedState = quest.status == QuestStatus.COMPLETED || quest.isAnimShown || (quest.progress >= 1f && !animationRunning)

    Card(
        modifier = modifier
            .graphicsLayer {
                scaleX = cardScale.value
                scaleY = cardScale.value
            }
            .height(148.dp)
            .clickable { onEditClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0E1E)),
        border = BorderStroke(1.dp, Color(0xFF222442)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val bgDrawable = if (isCompletedState) {
                R.drawable.bg_main_quest_completed
            } else {
                R.drawable.bg_main_quest_active
            }

            // High-fidelity fantasy mountain background asset
            Image(
                painter = painterResource(id = bgDrawable),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.CenterEnd,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isCompletedState) {
                            Modifier.blur(
                                radius = 1.2.dp,
                                edgeTreatment = BlurredEdgeTreatment.Rectangle
                            )
                        } else {
                            Modifier
                        }
                    )
            )

            // Soft dark gradient on the left for maximum text readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color(0xFF0C0E1E).copy(alpha = 0.85f),
                            0.35f to Color(0xFF0C0E1E).copy(alpha = 0.60f),
                            0.55f to Color(0xFF0C0E1E).copy(alpha = 0.15f),
                            0.72f to Color.Transparent,
                            1.0f to Color.Transparent
                        )
                    )
            )

            // Light atmospheric dark overlay for completed ("Quest Cleared") state (~22%)
            if (isCompletedState) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF070914).copy(alpha = 0.22f))
                )
            }

            // Glow sweep overlay
            if (glowOffset.value in -1f..2f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val width = size.width
                            val height = size.height
                            val currentX = width * glowOffset.value
                            val glowWidth = width * 0.4f

                            val brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xFF8B5CF6).copy(alpha = 0.35f),
                                    Color(0xFFFF007F).copy(alpha = 0.45f),
                                    Color(0xFF8B5CF6).copy(alpha = 0.35f),
                                    Color.Transparent
                                ),
                                start = Offset(currentX - glowWidth, 0f),
                                end = Offset(currentX + glowWidth, height)
                            )
                            drawRect(brush = brush, blendMode = BlendMode.Screen)
                        }
                )
            }

            // Centered large glowing LevelUP purple "Quest Cleared" checkmark at exact geometric center of the card
            if (isCompletedState) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("main_quest_completed_checkmark"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF8B3DFF).copy(alpha = 0.45f),
                                        Color(0xFF7C3AED).copy(alpha = 0.14f),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .testTag("main_quest_completed_ring")
                                .shadow(
                                    elevation = 12.dp,
                                    shape = CircleShape,
                                    spotColor = Color(0xFF8B3DFF),
                                    ambientColor = Color(0xFF8B3DFF)
                                )
                                .clip(CircleShape)
                                .background(Color(0xFF140B2E).copy(alpha = 0.68f))
                                .border(
                                    width = 1.8.dp,
                                    color = Color(0xFFA855F7).copy(alpha = 0.94f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(28.dp)) {
                                val w = size.width
                                val h = size.height
                                val checkPath = Path().apply {
                                    moveTo(w * 0.18f, h * 0.53f)
                                    lineTo(w * 0.41f, h * 0.75f)
                                    lineTo(w * 0.82f, h * 0.27f)
                                }
                                drawPath(
                                    path = checkPath,
                                    color = Color(0xFFA855F7).copy(alpha = 0.36f),
                                    style = Stroke(
                                        width = 6.2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                                drawPath(
                                    path = checkPath,
                                    color = Color(0xFFF5F3FF),
                                    style = Stroke(
                                        width = 3.6.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }
                    }
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = 12.dp,
                        vertical = if (isCompletedState) 9.dp else 12.dp
                    )
            ) {
                val cardWidth = maxWidth
                val isNarrow = cardWidth < 195.dp

                val mainQuestFontSize = if (isNarrow) 10.sp else 10.5.sp
                val completedMainQuestFontSize = if (isNarrow) 9.5.sp else 10.sp
                val inProgressFontSize = if (isNarrow) 7.0.sp else 7.5.sp
                val titleFontSize = if (isNarrow) 20.sp else 22.sp
                val completedTitleFontSize = if (isNarrow) 16.sp else 17.sp
                val descFontSize = if (isNarrow) 10.5.sp else 11.5.sp
                val progressPercentFontSize = if (isNarrow) 11.sp else 12.sp

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    if (isCompletedState) {
                        // In completed state: Keep "★ MAIN QUEST" and quest title legible at top without overlapping centered checkmark
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFF8D6EFD).copy(alpha = 0.85f),
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = s.mainQuest.uppercase(),
                                    color = Color(0xFF8D6EFD).copy(alpha = 0.85f),
                                    fontSize = completedMainQuestFontSize,
                                    lineHeight = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            Text(
                                text = quest.title,
                                color = Color.White.copy(alpha = 0.84f),
                                fontSize = completedTitleFontSize,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(if (isNarrow) 0.88f else 0.85f)
                            )
                        }
                    } else {
                        // Header with star icon and optional IN PROGRESS status on the right
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f, fill = false),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFF8D6EFD),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = s.mainQuest.uppercase(),
                                    color = Color(0xFF8D6EFD),
                                    fontSize = mainQuestFontSize,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF1E1D3D).copy(alpha = 0.75f))
                                    .border(1.dp, Color(0xFF3B356C), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 6.dp, vertical = 1.5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = s.inProgress.uppercase(),
                                    color = Color(0xFFA78BFA),
                                    fontSize = inProgressFontSize,
                                    lineHeight = inProgressFontSize,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.2.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        // Quest Title & Description
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(if (isNarrow) 0.85f else 0.82f)
                                .padding(top = 1.dp, bottom = 1.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = quest.title,
                                color = Color.White,
                                fontSize = titleFontSize,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val descText = if (quest.description.isNotBlank()) quest.description else s.completeTodayGoal
                            Text(
                                text = descText,
                                color = Color(0xFF9CA3AF),
                                fontSize = descFontSize,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Active state: Progress bar + Percentage
                        val progressVal = animatedProgress.value.coerceIn(0f, 1f)
                        val percentInt = (progressVal * 100).toInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1B1B32))
                            ) {
                                val fillFraction = if (progressVal > 0f) progressVal else 0.08f
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fillFraction)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(Color(0xFF8D6EFD))
                                )
                            }

                            Text(
                                text = "$percentInt%",
                                color = Color(0xFF8D6EFD),
                                fontSize = progressPercentFontSize,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Step 4 - Quest Complete Banner Overlay
            if (showCompletedBanner) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF131937).copy(alpha = 0.9f))
                        .align(Alignment.Center)
                        .graphicsLayer {
                            alpha = bannerAlpha.value
                            translationY = bannerOffsetY.value
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "🏆",
                            fontSize = 24.sp
                        )
                        Text(
                            text = s.mainQuestCompleted,
                            color = Color(0xFF00F0FF),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Step 5 - XP reward animation overlay
            if (showXpRewardAnim) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = xpAlpha.value
                            translationY = xpOffsetY.value
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .background(Color(0xFF0F172A).copy(alpha = 0.85f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .border(1.dp, Color(0xFF3F8CFF).copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    ) {
                        SmallHexagonXpBadge(size = 14.dp)
                        Text(
                            text = "+${quest.xpReward} XP",
                            color = Color(0xFF3F8CFF),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Step 5 - Coin reward animation overlay
            if (showCoinRewardAnim) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = coinAlpha.value
                            translationY = coinOffsetY.value
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .background(Color(0xFF0F172A).copy(alpha = 0.85f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    ) {
                        SmallGoldCoinBadge(size = 14.dp)
                        Text(
                            text = "+${quest.coinReward} Coins",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun MountainGraphic(
    isCompleted: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "flag_anim")
    val flagSway by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(2200, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "flag_sway"
    )
    val particlePulse by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(1600, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "particle_pulse"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // 1. Mountain peak location
        val peakX = width * 0.77f
        val peakY = height * 0.52f

        val poleHeight = 22.dp.toPx()
        val flagTopY = peakY - poleHeight
        val flagWidth = 19.dp.toPx()
        val flagHeight = 13.dp.toPx()
        val glowCenter = Offset(peakX, flagTopY + flagHeight * 0.45f)

        // 2. Distant stars in sky
        val skyStars = listOf(
            Offset(width * 0.57f, height * 0.48f) to 2.dp.toPx(),
            Offset(width * 0.67f, height * 0.35f) to 2.4.dp.toPx(),
            Offset(width * 0.88f, height * 0.40f) to 2.dp.toPx(),
            Offset(width * 0.94f, height * 0.58f) to 1.8.dp.toPx()
        )
        val starTint = if (isCompleted) Color(0xFFFFD54F) else Color(0xFFC084FC)
        skyStars.forEachIndexed { i, (pos, sz) ->
            val pAlpha = if (i % 2 == 0) particlePulse else (1.5f - particlePulse)
            drawCircle(
                color = starTint.copy(alpha = (0.45f * pAlpha).coerceIn(0.1f, 0.75f)),
                radius = sz / 2f,
                center = pos
            )
        }

        // 3. Glow behind flag and peak
        if (isCompleted) {
            // COMPLETED STATE: Moderate, premium golden radiance + soft sunburst rays
            val rayCount = 8
            val rayLength = 48.dp.toPx()
            for (i in 0 until rayCount) {
                val angleDeg = -85f + i * (170f / (rayCount - 1))
                val angleRad = (angleDeg * Math.PI / 180f).toFloat()
                val endX = glowCenter.x + kotlin.math.cos(angleRad) * rayLength
                val endY = glowCenter.y + kotlin.math.sin(angleRad) * rayLength

                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFD54F).copy(alpha = 0.28f * particlePulse),
                            Color(0xFFF59E0B).copy(alpha = 0.08f * particlePulse),
                            Color.Transparent
                        ),
                        start = glowCenter,
                        end = Offset(endX, endY)
                    ),
                    start = glowCenter,
                    end = Offset(endX, endY),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Outer soft golden aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFD700).copy(alpha = 0.18f),
                        Color(0xFFF59E0B).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = glowCenter,
                    radius = 52.dp.toPx()
                ),
                radius = 52.dp.toPx(),
                center = glowCenter
            )

            // Inner warm gold core glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFEA79).copy(alpha = 0.40f),
                        Color(0xFFFFC107).copy(alpha = 0.20f),
                        Color(0xFFF59E0B).copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = glowCenter,
                    radius = 30.dp.toPx()
                ),
                radius = 30.dp.toPx(),
                center = glowCenter
            )

            // Floating gold sparkles
            val goldSparkles = listOf(
                Offset(peakX - 16.dp.toPx(), flagTopY - 6.dp.toPx()),
                Offset(peakX + 24.dp.toPx(), flagTopY + 2.dp.toPx()),
                Offset(peakX + 8.dp.toPx(), peakY + 12.dp.toPx())
            )
            goldSparkles.forEachIndexed { idx, offset ->
                val pAlpha = if (idx % 2 == 0) particlePulse else (1.4f - particlePulse)
                drawCircle(
                    color = Color(0xFFFFD700).copy(alpha = (0.6f * pAlpha).coerceIn(0.1f, 0.9f)),
                    radius = 1.6.dp.toPx(),
                    center = offset
                )
            }
        } else {
            // ACTIVE STATE: Subtle violet/cyan ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF8D6EFD).copy(alpha = 0.24f),
                        Color(0xFF67E8F9).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = glowCenter,
                    radius = 26.dp.toPx()
                ),
                radius = 26.dp.toPx(),
                center = glowCenter
            )
        }

        // 4. Faceted Mountain Geometries
        // Left facet (lit with violet/purple specular highlight)
        val leftFacet = Path().apply {
            moveTo(peakX, peakY)
            lineTo(width * 0.73f, height)
            lineTo(width * 0.52f, height)
            lineTo(width * 0.63f, height * 0.74f)
            close()
        }
        drawPath(
            path = leftFacet,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF4C338A),
                    Color(0xFF2A1C54)
                ),
                startY = peakY,
                endY = height
            )
        )

        // Left shoulder facet
        val leftShoulder = Path().apply {
            moveTo(peakX, peakY)
            lineTo(width * 0.63f, height * 0.74f)
            lineTo(width * 0.48f, height)
            close()
        }
        drawPath(
            path = leftShoulder,
            color = Color(0xFF1E153D)
        )

        // Right facet (shadowed face)
        val rightFacet = Path().apply {
            moveTo(peakX, peakY)
            lineTo(width * 0.73f, height)
            lineTo(width * 0.88f, height)
            lineTo(width * 0.85f, height * 0.70f)
            close()
        }
        drawPath(
            path = rightFacet,
            color = Color(0xFF110E28)
        )

        // Far right flank
        val rightFlank = Path().apply {
            moveTo(peakX, peakY)
            lineTo(width * 0.85f, height * 0.70f)
            lineTo(width * 1.05f, height)
            lineTo(width * 0.88f, height)
            close()
        }
        drawPath(
            path = rightFlank,
            color = Color(0xFF090717)
        )

        // Central sharp ridge line
        drawLine(
            color = Color(0xFF9D84FD).copy(alpha = 0.55f),
            start = Offset(peakX, peakY),
            end = Offset(width * 0.73f, height),
            strokeWidth = 1.2.dp.toPx()
        )

        // 5. Stylized Volumetric Clouds at Mountain Base
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF382368).copy(alpha = 0.85f), Color.Transparent),
                center = Offset(width * 0.58f, height * 0.94f),
                radius = 32.dp.toPx()
            ),
            radius = 32.dp.toPx(),
            center = Offset(width * 0.58f, height * 0.94f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF4A2F8A).copy(alpha = 0.8f), Color.Transparent),
                center = Offset(width * 0.76f, height * 0.92f),
                radius = 36.dp.toPx()
            ),
            radius = 36.dp.toPx(),
            center = Offset(width * 0.76f, height * 0.92f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF321D5C).copy(alpha = 0.85f), Color.Transparent),
                center = Offset(width * 0.92f, height * 0.84f),
                radius = 38.dp.toPx()
            ),
            radius = 38.dp.toPx(),
            center = Offset(width * 0.92f, height * 0.84f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF221440).copy(alpha = 0.9f), Color.Transparent),
                center = Offset(width * 1.02f, height * 0.76f),
                radius = 40.dp.toPx()
            ),
            radius = 40.dp.toPx(),
            center = Offset(width * 1.02f, height * 0.76f)
        )

        // 6. Flagpole
        val poleColor = if (isCompleted) Color(0xFFFFF7C2) else Color.White.copy(alpha = 0.95f)
        drawLine(
            color = poleColor,
            start = Offset(peakX, peakY),
            end = Offset(peakX, flagTopY),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // 7. Swallowtail Flag
        val flagPath = Path().apply {
            val swayFactor = (flagSway - 0.5f) * 2f
            val swayX = swayFactor * 2.dp.toPx()
            val swayY = swayFactor * 0.5.dp.toPx()

            moveTo(peakX, flagTopY)
            lineTo(peakX + flagWidth + swayX, flagTopY + flagHeight * 0.28f + swayY)
            lineTo(peakX + flagWidth * 0.78f + swayX * 0.5f, flagTopY + flagHeight * 0.5f + swayY * 0.5f)
            lineTo(peakX + flagWidth + swayX, flagTopY + flagHeight * 0.72f + swayY)
            lineTo(peakX, flagTopY + flagHeight)
            close()
        }

        if (isCompleted) {
            // Completed: GOLDEN FLAG
            drawPath(
                path = flagPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFFFEA79),
                        Color(0xFFFFC107),
                        Color(0xFFF59E0B)
                    ),
                    startX = peakX,
                    endX = peakX + flagWidth
                )
            )
        } else {
            // Active: PURPLE / VIOLET-CYAN FLAG
            drawPath(
                path = flagPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF8D6EFD),
                        Color(0xFFA78BFA),
                        Color(0xFF67E8F9)
                    ),
                    startX = peakX,
                    endX = peakX + flagWidth
                )
            )
        }
    }
}


@Composable
fun HexagonXpBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(24.dp),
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
            
            // Fill with solid vibrant purple matching the bottom bar / screenshot
            drawPath(
                path = path,
                color = Color(0xFF8D6EFD)
            )
        }
        Text(
            text = "XP",
            color = Color(0xFF090A11), // Ultra dark text as in screenshot
            fontWeight = FontWeight.ExtraBold,
            fontSize = 8.sp
        )
    }
}


@Composable
fun GoldCoinBadge(modifier: Modifier = Modifier) {
    MonarchCoin(
        modifier = modifier,
        size = 22.dp,
        glow = true
    )
}


@Composable
fun GreenCheckBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(24.dp)
            .background(
                color = Color(0xFF4ADE80),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = Color(0xFF0D0E17),
            modifier = Modifier.size(14.dp)
        )
    }
}


@Composable
fun TaskEditorDialog(
    task: PriorityTask?,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        level: PriorityLevel,
        iconName: String,
        description: String,
        xpReward: Int,
        coinReward: Int,
        time: String,
        date: String,
        progress: Float,
        tags: List<String>,
        repeat: String
    ) -> Unit,
    onDelete: (() -> Unit)?
) {
    var title by remember { mutableStateOf(task?.title ?: "") }
    var description by remember { mutableStateOf(task?.description ?: "") }
    var selectedLevel by remember { mutableStateOf(task?.level ?: PriorityLevel.NORMAL) }
    var selectedIcon by remember { mutableStateOf(task?.iconName ?: "Gym") }
    var xpReward by remember { mutableStateOf(task?.xpReward ?: 20) }
    var coinReward by remember { mutableStateOf(task?.coinReward ?: 3) }
    var time by remember { mutableStateOf(task?.time ?: "") }
    val todayIso = com.example.utils.rememberCurrentLocalDateIso()
    val tomorrowIso = com.example.utils.PlannerDateHelper.addDays(todayIso, 1)
    val upcomingIso = com.example.utils.PlannerDateHelper.addDays(todayIso, 2)
    var selectedDate by remember(task?.id) {
        mutableStateOf(
            if (task != null) {
                com.example.utils.PlannerDateHelper.normalizeTaskDateForStorage(
                    rawDate = task.date,
                    todayIso = todayIso,
                    createdAt = task.createdAt
                )
            } else {
                todayIso
            }
        )
    }
    var progressValue by remember { mutableStateOf(task?.progress ?: 0f) }
    var tagsList by remember { mutableStateOf(task?.tags ?: emptyList<String>()) }
    var selectedRepeat by remember { mutableStateOf(task?.repeat ?: "Once") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (task == null) "Create Task" else "Edit Task",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title", color = Color(0xFF9CA3AF)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color(0xFF1D1F30)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Description Input
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (Optional)", color = Color(0xFF9CA3AF)) },
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color(0xFF1D1F30)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Priority Selection
                Text("Priority Level", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PriorityLevel.values().forEach { level ->
                        val isSelected = selectedLevel == level
                        val levelColor = Color(level.colorHex)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) levelColor.copy(alpha = 0.25f)
                                    else Color(0xFF161726)
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = if (isSelected) levelColor else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedLevel = level }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = level.displayName,
                                color = levelColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Date Selection
                Text("Schedule Date", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val dates = listOf(
                        "Today" to todayIso,
                        "Tomorrow" to tomorrowIso,
                        "Upcoming" to upcomingIso
                    )
                    dates.forEach { (dateLabel, dateIso) ->
                        val isSelected = selectedDate == dateIso
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) Color(0xFF8D6EFD).copy(alpha = 0.25f)
                                    else Color(0xFF161726)
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = if (isSelected) Color(0xFF8D6EFD) else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedDate = dateIso }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dateLabel,
                                color = if (isSelected) Color(0xFF00F0FF) else Color(0xFF9CA3AF),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Progress Slider (0% to 100%)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Progress: ${(progressValue * 100).toInt()}%", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = progressValue,
                    onValueChange = { progressValue = it },
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF8D6EFD),
                        activeTrackColor = Color(0xFF8D6EFD),
                        inactiveTrackColor = Color(0xFF1D1F30)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Icon Selection
                Text("Category Icon", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                val icons = listOf(
                    "Gym" to Icons.Default.FitnessCenter,
                    "Book" to Icons.Default.Book,
                    "Clean" to Icons.Default.Computer,
                    "Code" to Icons.Default.Code,
                    "Water" to Icons.Default.Opacity,
                    "General" to Icons.Default.Star
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(icons) { (name, iconVector) ->
                        val isSelected = selectedIcon == name
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) Color(0xFF8D6EFD).copy(alpha = 0.2f)
                                    else Color(0xFF161726)
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = if (isSelected) Color(0xFF8D6EFD) else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedIcon = name },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconVector,
                                contentDescription = name,
                                tint = if (isSelected) Color(0xFF8D6EFD) else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Reward Configuration (XP and Coins)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // XP Reward Input
                    OutlinedTextField(
                        value = xpReward.toString(),
                        onValueChange = { xpReward = it.toIntOrNull() ?: 0 },
                        label = { Text("XP Reward", color = Color(0xFF9CA3AF)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF8D6EFD),
                            unfocusedBorderColor = Color(0xFF1D1F30)
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    // Coins Reward Input
                    OutlinedTextField(
                        value = coinReward.toString(),
                        onValueChange = { coinReward = it.toIntOrNull() ?: 0 },
                        label = { Text("Coins Reward", color = Color(0xFF9CA3AF)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF8D6EFD),
                            unfocusedBorderColor = Color(0xFF1D1F30)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Time and Tags
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Time Input
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Time (e.g. 18:00)", color = Color(0xFF9CA3AF)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF8D6EFD),
                            unfocusedBorderColor = Color(0xFF1D1F30)
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    // Repeat Input
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 8.dp)
                    ) {
                        OutlinedTextField(
                            value = selectedRepeat,
                            onValueChange = { selectedRepeat = it },
                            label = { Text("Repeat", color = Color(0xFF9CA3AF)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF8D6EFD),
                                unfocusedBorderColor = Color(0xFF1D1F30)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Tags Input
                TagInputField(
                    tags = tagsList,
                    onTagsChanged = { tagsList = it },
                    label = "Tags",
                    placeholder = "e.g. Fitness, Health",
                    accentColor = Color(0xFF8D6EFD),
                    containerColor = Color(0xFF12131F),
                    borderColor = Color(0xFF1D1F30),
                    cornerRadius = 10.dp
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Actions Column
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onDelete != null) {
                        TextButton(
                            onClick = onDelete,
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE53935))
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel", color = Color(0xFF9CA3AF))
                        }
                        Button(
                            onClick = {
                                if (title.isNotBlank()) {
                                    onConfirm(
                                        title,
                                        selectedLevel,
                                        selectedIcon,
                                        description,
                                        xpReward,
                                        coinReward,
                                        time,
                                        com.example.utils.PlannerDateHelper.normalizeTaskDateForStorage(selectedDate, todayIso),
                                        progressValue,
                                        tagsList,
                                        selectedRepeat
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD))
                        ) {
                            Text(if (task == null) "Create" else "Save", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun AddHabitDialog(onDismiss: () -> Unit, onConfirm: (String, String, Long, Float, String, Float) -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Habit Editor",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "To keep habits simple and clean, custom habit additions are coming soon. Tap anywhere to close.",
                    color = Color(0xFF9CA3AF),
                    fontSize = 14.sp
                )

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD)),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("OK")
                }
            }
        }
    }
}


@Composable
fun TaskCard(
    task: PriorityTask,
    onClick: () -> Unit,
    onProgressClick: () -> Unit
) {
    val priorityColor = Color(task.level.colorHex)
    val displayPercent = (task.progress * 100).toInt()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF1D1F30), RoundedCornerShape(16.dp))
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

                                // Time Info
                                if (task.time.isNotEmpty()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = "Time",
                                            tint = Color(0xFF9CA3AF),
                                            modifier = Modifier.size(13.dp)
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
                            MonarchCoin(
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


@Composable
fun SectionHeader(number: String, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(Color(0xFF8D6EFD), RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = title,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun MainQuestEditorDialog(
    quest: Quest?,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        description: String,
        targetValue: Float,
        currentValue: Float,
        xpReward: Int,
        coinReward: Int,
        chest: RewardChest,
        characteristic: String?
    ) -> Unit,
    onDelete: () -> Unit,
    onComplete: (
        title: String,
        description: String,
        targetValue: Float,
        xpReward: Int,
        coinReward: Int,
        chest: RewardChest,
        characteristic: String?
    ) -> Unit
) {
    var title by remember { mutableStateOf(quest?.title ?: "") }
    var description by remember { mutableStateOf(quest?.description ?: "") }
    var targetValueString by remember { mutableStateOf(quest?.targetValue?.toInt()?.toString() ?: "100") }
    var currentValueString by remember { mutableStateOf(quest?.currentValue?.toInt()?.toString() ?: "0") }
    var xpRewardString by remember { mutableStateOf(quest?.xpReward?.toString() ?: "100") }
    var coinRewardString by remember { mutableStateOf(quest?.coinReward?.toString() ?: "50") }
    var chest by remember { mutableStateOf(quest?.chest ?: RewardChest.EPIC) }
    var selectedCharacteristic by remember { mutableStateOf(quest?.characteristic) }

    val chests = listOf(RewardChest.NONE, RewardChest.SILVER, RewardChest.GOLD, RewardChest.EPIC)
    var showChestDropdown by remember { mutableStateOf(false) }
    var showCompleteConfirm by remember { mutableStateOf(false) }
    var showXpEditDialog by remember { mutableStateOf(false) }
    var showCoinEditDialog by remember { mutableStateOf(false) }

    val isUk = com.example.localization.LocalAppLanguage.current == com.example.localization.AppLanguage.UK || java.util.Locale.getDefault().language == "uk"

    val txtEditQuest = if (isUk) "Редагувати Квест" else "Edit Quest"
    val txtBasicInfo = if (isUk) "Основна інформація" else "Basic Information"
    val txtQuestName = if (isUk) "Назва квесту" else "Quest Name"
    val txtQuestNameHint = if (isUk) "Введіть назву квесту" else "Enter quest name"
    val txtDescription = if (isUk) "Опис (опціонально)" else "Description (optional)"
    val txtDescHint = if (isUk) "Додайте опис для вашого квесту..." else "Add a description for your quest..."
    val txtCharacteristic = if (isUk) "Характеристика (6 характеристик)" else "Characteristic (6 Characteristics)"
    val txtProgress = if (isUk) "Прогрес" else "Progress"
    val txtCurrentProgress = if (isUk) "Поточний прогрес" else "Current Progress"
    val txtReset = if (isUk) "Скинути" else "Reset"
    val txtTarget = if (isUk) "Ціль" else "Target"
    val txtRewards = if (isUk) "Нагороди" else "Rewards"
    val txtCoinsLabel = if (isUk) "Монети" else "Coins"
    val txtRarity = if (isUk) "Рідкісність" else "Rarity"
    val txtActions = if (isUk) "Дії" else "Actions"
    val txtCompleteQuest = if (isUk) "Завершити квест" else "Complete Quest"
    val txtCompleted = if (isUk) "Завершено" else "Completed"
    val txtDeleteQuest = if (isUk) "Видалити квест" else "Delete Quest"
    val txtCancel = if (isUk) "Скасувати" else "Cancel"
    val txtSaveQuest = if (isUk) "Зберегти" else "Save Quest"

    val txtCompleteConfirmTitle = if (isUk) "Завершити Головний Квест?" else "Complete Main Quest?"
    val txtCompleteConfirmDesc = if (isUk) "Це завершить ваш Головний Квест\nта нарахує всі нагороди." else "This will complete your Main Quest\nand grant all rewards."
    val txtConfirm = if (isUk) "Підтвердити" else "Confirm"
    val txtXpRewardTitle = if (isUk) "Нагорода XP" else "XP Reward"
    val txtCoinsRewardTitle = if (isUk) "Нагорода Монети" else "Coins Reward"
    val txtSave = if (isUk) "Зберегти" else "Save"

    if (showCompleteConfirm) {
        AlertDialog(
            onDismissRequest = { showCompleteConfirm = false },
            title = {
                Text(
                    text = txtCompleteConfirmTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = txtCompleteConfirmDesc,
                    color = Color(0xFF9CA3AF),
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCompleteConfirm = false
                        onComplete(
                            title,
                            description,
                            targetValueString.toFloatOrNull() ?: 100f,
                            xpRewardString.toIntOrNull() ?: 100,
                            coinRewardString.toIntOrNull() ?: 50,
                            chest,
                            selectedCharacteristic
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(txtConfirm, color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCompleteConfirm = false }
                ) {
                    Text(txtCancel, color = Color.White.copy(alpha = 0.6f))
                }
            },
            containerColor = Color(0xFF12131F),
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 6.dp
        )
    }

    if (showXpEditDialog) {
        var tempXp by remember { mutableStateOf(xpRewardString) }
        AlertDialog(
            onDismissRequest = { showXpEditDialog = false },
            title = { Text(txtXpRewardTitle, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tempXp,
                    onValueChange = { tempXp = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color(0xFF1D1F30)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        xpRewardString = tempXp
                        showXpEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD))
                ) {
                    Text(txtSave, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showXpEditDialog = false }) {
                    Text(txtCancel, color = Color.White.copy(alpha = 0.6f))
                }
            },
            containerColor = Color(0xFF12131F)
        )
    }

    if (showCoinEditDialog) {
        var tempCoins by remember { mutableStateOf(coinRewardString) }
        AlertDialog(
            onDismissRequest = { showCoinEditDialog = false },
            title = { Text(txtCoinsRewardTitle, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tempCoins,
                    onValueChange = { tempCoins = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color(0xFF1D1F30)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        coinRewardString = tempCoins
                        showCoinEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD))
                ) {
                    Text(txtSave, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCoinEditDialog = false }) {
                    Text(txtCancel, color = Color.White.copy(alpha = 0.6f))
                }
            },
            containerColor = Color(0xFF12131F)
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF090A0F)),
            border = BorderStroke(1.2.dp, Color(0xFF1F2035)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.95f)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = txtEditQuest,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // --- SECTION 1: Basic Information ---
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFF8D6EFD), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "1",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = Color(0xFF8D6EFD),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = txtBasicInfo,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F101A)),
                        border = BorderStroke(1.dp, Color(0xFF1F2035)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Quest Name Field
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = txtQuestName,
                                    color = Color(0xFF8E92B2),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { if (it.length <= 60) title = it },
                                    placeholder = { Text(text = txtQuestNameHint, color = Color(0xFF4B5563), fontSize = 13.sp) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFF8D6EFD),
                                        unfocusedBorderColor = Color(0xFF1F2035),
                                        focusedContainerColor = Color(0xFF090A0F),
                                        unfocusedContainerColor = Color(0xFF090A0F)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        text = "${title.length}/60",
                                        color = Color(0xFF4B5563),
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            // Description Field
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = txtDescription,
                                    color = Color(0xFF8E92B2),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                OutlinedTextField(
                                    value = description,
                                    onValueChange = { if (it.length <= 120) description = it },
                                    placeholder = { Text(text = txtDescHint, color = Color(0xFF4B5563), fontSize = 13.sp) },
                                    maxLines = 3,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFF8D6EFD),
                                        unfocusedBorderColor = Color(0xFF1F2035),
                                        focusedContainerColor = Color(0xFF090A0F),
                                        unfocusedContainerColor = Color(0xFF090A0F)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        text = "${description.length}/120",
                                        color = Color(0xFF4B5563),
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            // Characteristic Selector (6 Attributes)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = txtCharacteristic,
                                    color = Color(0xFF8E92B2),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                val attrList = listOf(
                                    Triple("STRENGTH", "💪 Strength", Color(0xFFFF3B30)),
                                    Triple("INTELLIGENCE", "🧠 Intellect", Color(0xFF007AFF)),
                                    Triple("DISCIPLINE", "🎯 Discipline", Color(0xFFFFCC00)),
                                    Triple("VITALITY", "❤️ Vitality", Color(0xFF34C759)),
                                    Triple("WEALTH", "💰 Wealth", Color(0xFFFF9500)),
                                    Triple("CHARISMA", "👑 Charisma", Color(0xFFAF52DE))
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // "None" chip
                                    val isNoneSelected = selectedCharacteristic == null
                                    Surface(
                                        onClick = { selectedCharacteristic = null },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isNoneSelected) Color(0xFF2A2B3D) else Color(0xFF090A0F),
                                        border = BorderStroke(1.dp, if (isNoneSelected) Color(0xFF8D6EFD) else Color(0xFF1F2035)),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (isUk) "Немає" else "None",
                                                color = if (isNoneSelected) Color.White else Color(0xFF6B7280),
                                                fontSize = 11.sp,
                                                fontWeight = if (isNoneSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }

                                    attrList.forEach { (attrKey, label, color) ->
                                        val isSelected = selectedCharacteristic.equals(attrKey, ignoreCase = true)
                                        Surface(
                                            onClick = {
                                                selectedCharacteristic = if (isSelected) null else attrKey
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) color.copy(alpha = 0.2f) else Color(0xFF090A0F),
                                            border = BorderStroke(1.dp, if (isSelected) color else Color(0xFF1F2035)),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    color = if (isSelected) color else Color.White.copy(alpha = 0.8f),
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // --- SECTION 2: Progress ---
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFF8D6EFD), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "2",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = Color(0xFF8D6EFD),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = txtProgress,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F101A)),
                        border = BorderStroke(1.dp, Color(0xFF1F2035)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = txtCurrentProgress,
                                color = Color(0xFF8E92B2),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            // Circle plus/minus and display
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        val current = currentValueString.toIntOrNull() ?: 0
                                        currentValueString = (current - 1).coerceAtLeast(0).toString()
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color(0xFF1E2030), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Minus",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Text(
                                    text = currentValueString,
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )

                                IconButton(
                                    onClick = {
                                        val current = currentValueString.toIntOrNull() ?: 0
                                        currentValueString = (current + 1).toString()
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color(0xFF1E2030), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Plus",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Text(
                                    text = "/ $targetValueString",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.weight(1f))

                                OutlinedButton(
                                    onClick = { currentValueString = "0" },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF8D6EFD)),
                                    border = BorderStroke(1.dp, Color(0xFF8D6EFD).copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(text = txtReset, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Quick adjust chips Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(-10, -1, 1, 10).forEach { diff ->
                                    val text = if (diff > 0) "+$diff" else "$diff"
                                    SuggestionChip(
                                        onClick = {
                                            val current = currentValueString.toIntOrNull() ?: 0
                                            currentValueString = (current + diff).coerceAtLeast(0).toString()
                                        },
                                        label = { Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            labelColor = Color.White,
                                            containerColor = Color(0xFF141522)
                                        ),
                                        border = BorderStroke(1.dp, Color(0xFF1F2035)),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                            }

                            // Animated Progress bar with gradient and glow
                            val currentVal = currentValueString.toFloatOrNull() ?: 0f
                            val targetVal = targetValueString.toFloatOrNull() ?: 1.0f
                            val pct = if (targetVal > 0f) (currentVal / targetVal).coerceIn(0f, 1f) else 0f
                            val animatedPct by animateFloatAsState(
                                targetValue = pct,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
                                label = "progress_anim"
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF141522))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(animatedPct)
                                            .fillMaxHeight()
                                            .background(
                                                brush = Brush.horizontalGradient(
                                                    colors = listOf(Color(0xFF8D6EFD), Color(0xFF00E0FF))
                                                )
                                            )
                                            .drawBehind {
                                                drawRoundRect(
                                                    color = Color(0xFF00E0FF).copy(alpha = 0.3f),
                                                    size = size,
                                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f)
                                                )
                                            }
                                    )
                                }

                                Text(
                                    text = "${(pct * 100).toInt()}%",
                                    color = Color(0xFF00E0FF),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            // Target input field
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = txtTarget,
                                    color = Color(0xFF8E92B2),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                OutlinedTextField(
                                    value = targetValueString,
                                    onValueChange = { targetValueString = it },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFF8D6EFD),
                                        unfocusedBorderColor = Color(0xFF1F2035),
                                        focusedContainerColor = Color(0xFF090A0F),
                                        unfocusedContainerColor = Color(0xFF090A0F)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Adjust,
                                            contentDescription = null,
                                            tint = Color(0xFF8D6EFD)
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // --- SECTION 3: Rewards ---
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFF8D6EFD), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "3",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = Color(0xFF8D6EFD),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = txtRewards,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F101A)),
                        border = BorderStroke(1.dp, Color(0xFF1F2035)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // XP Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(95.dp)
                                    .clickable { showXpEditDialog = true },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF090A0F)),
                                border = BorderStroke(1.dp, Color(0xFF8D6EFD).copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "XP",
                                        color = Color(0xFFA78BFA),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "+$xpRewardString",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "XP",
                                        color = Color(0xFF6B7280),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            // Coins Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(95.dp)
                                    .clickable { showCoinEditDialog = true },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF090A0F)),
                                border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    MonarchCoin(size = 26.dp, glow = true)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "+$coinRewardString",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = txtCoinsLabel,
                                        color = Color(0xFF6B7280),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            // Chest/Rarity Card
                            val chestColor = when (chest) {
                                RewardChest.SILVER -> Color(0xFFC0C0C0)
                                RewardChest.GOLD -> Color(0xFFFFD700)
                                RewardChest.EPIC -> Color(0xFF9333EA)
                                else -> Color.Gray
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(95.dp)
                                        .clickable { showChestDropdown = true },
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF090A0F)),
                                    border = BorderStroke(1.dp, chestColor.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Redeem,
                                            contentDescription = null,
                                            tint = chestColor,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (chest == RewardChest.NONE) (if (isUk) "Без" else "None") else chest.name,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = txtRarity,
                                            color = Color(0xFF6B7280),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = showChestDropdown,
                                    onDismissRequest = { showChestDropdown = false },
                                    modifier = Modifier.background(Color(0xFF12131F))
                                ) {
                                    chests.forEach { ch ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (ch == RewardChest.NONE) (if (isUk) "Без скрині" else "No Chest") else "${ch.name} Chest",
                                                    color = Color.White
                                                )
                                            },
                                            onClick = {
                                                chest = ch
                                                showChestDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // --- SECTION 4: Actions ---
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFF8D6EFD), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "4",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = Color(0xFF8D6EFD),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = txtActions,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F101A)),
                        border = BorderStroke(1.dp, Color(0xFF1F2035)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val isCompleted = quest?.status == QuestStatus.COMPLETED
                            
                            // Complete Quest Button
                            Button(
                                onClick = { if (!isCompleted) showCompleteConfirm = true },
                                enabled = !isCompleted,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                contentPadding = PaddingValues(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .shadow(
                                        elevation = 8.dp,
                                        shape = RoundedCornerShape(12.dp),
                                        ambientColor = Color(0xFF10B981),
                                        spotColor = Color(0xFF10B981)
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            brush = if (isCompleted) {
                                                Brush.horizontalGradient(listOf(Color(0xFF1F2937), Color(0xFF374151)))
                                            } else {
                                                Brush.horizontalGradient(listOf(Color(0xFF059669), Color(0xFF10B981)))
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isCompleted) Icons.Default.DoneAll else Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isCompleted) txtCompleted else txtCompleteQuest,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Delete Quest Button
                            Button(
                                onClick = onDelete,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                contentPadding = PaddingValues(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .shadow(
                                        elevation = 8.dp,
                                        shape = RoundedCornerShape(12.dp),
                                        ambientColor = Color(0xFFEF4444),
                                        spotColor = Color(0xFFEF4444)
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            brush = Brush.horizontalGradient(listOf(Color(0xFFB91C1C), Color(0xFFEF4444))),
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = txtDeleteQuest,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom Buttons row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Cancel Button
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2030)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(text = txtCancel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    // Save Quest Button
                    Button(
                        onClick = {
                            if (title.isNotEmpty()) {
                                onConfirm(
                                    title,
                                    description,
                                    targetValueString.toFloatOrNull() ?: 1.0f,
                                    currentValueString.toFloatOrNull() ?: 0.0f,
                                    xpRewardString.toIntOrNull() ?: 100,
                                    coinRewardString.toIntOrNull() ?: 50,
                                    chest,
                                    selectedCharacteristic
                                )
                            }
                        },
                        enabled = title.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(12.dp),
                                ambientColor = Color(0xFF8D6EFD),
                                spotColor = Color(0xFF8D6EFD)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = if (title.isNotEmpty()) {
                                        Brush.horizontalGradient(listOf(Color(0xFF6D28D9), Color(0xFF8D6EFD)))
                                    } else {
                                        Brush.horizontalGradient(listOf(Color(0xFF374151), Color(0xFF4B5563)))
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = txtSaveQuest,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun MiniProfileBottomSheet(
    userStats: UserStats,
    onDismiss: () -> Unit,
    onUpdateName: (String) -> Unit,
    onUpdateAvatar: (Int) -> Unit,
    onUpdateTitle: (String) -> Unit,
    onResetStats: () -> Unit
) {
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showChangeAvatarDialog by remember { mutableStateOf(false) }
    var showTitlesDialog by remember { mutableStateOf(false) }
    var showBadgesDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    var soundEnabled by remember { mutableStateOf(true) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var hapticFeedback by remember { mutableStateOf(true) }
    var reduceMotionEnabled by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 64.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* Consume clicks */ }
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        if (dragAmount.y > 15f) {
                            onDismiss()
                        }
                    }
                },
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0D14)),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            border = BorderStroke(1.dp, Color(0xFF1D1F30))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Drag handle bar
                Box(
                    modifier = Modifier
                        .size(40.dp, 4.dp)
                        .background(Color(0xFF374151), CircleShape)
                        .clickable { onDismiss() }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Avatar and Profile Info Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarView(
                        avatarId = userStats.avatarId,
                        size = 64.dp,
                        borderColor = Color(0xFF8D6EFD),
                        borderWidth = 2.dp
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = userStats.name,
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { showEditNameDialog = true },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Profile",
                                    tint = Color(0xFF8D6EFD),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val selectedTitleLvl = getLevelForTitle(userStats.selectedTitle)
                            if (selectedTitleLvl != null) {
                                TitleEmblem(
                                    level = selectedTitleLvl,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFF8D6EFD),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = userStats.selectedTitle.ifBlank { "No titles yet" },
                                color = Color(0xFF8D6EFD),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Level indicator: Level 12, progress bar
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Level ${userStats.level}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "${userStats.xp} / ${userStats.maxXp} XP",
                            color = Color(0xFF8D6EFD),
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }

                    // Progress bar
                    val progressRatio = (userStats.xp.toFloat() / userStats.maxXp.toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(Color(0xFF161726), CircleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressRatio)
                                .fillMaxHeight()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF8D6EFD), Color(0xFF00F0FF))
                                    ),
                                    CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Stats row: Day Streak, Coins, Total XP
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Day Streak
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                        border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Whatshot,
                                contentDescription = "Day Streak",
                                tint = Color(0xFFF97316),
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "${userStats.streak}",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Day Streak",
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Coins
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                        border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            MonarchCoin(
                                size = 24.dp,
                                glow = true
                            )
                            Text(
                                text = "${userStats.coins}",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Coins",
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Total XP
                    Card(
                        modifier = Modifier.weight(1.2f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                        border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            HexagonXpBadge(modifier = Modifier.size(24.dp))
                            Text(
                                text = String.format("%,d", userStats.totalXp),
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Total XP",
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // List of options
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileOptionItem(
                        icon = Icons.Default.Person,
                        label = "Edit Profile",
                        onClick = { showEditNameDialog = true }
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.Photo,
                        label = "Change Avatar",
                        onClick = { showChangeAvatarDialog = true }
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.EmojiEvents,
                        label = "Titles",
                        onClick = { showTitlesDialog = true }
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.MilitaryTech,
                        label = "Badges",
                        onClick = { showBadgesDialog = true }
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.Settings,
                        label = "Settings",
                        onClick = { showSettingsDialog = true }
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.Info,
                        label = "About",
                        onClick = { showAboutDialog = true }
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.ExitToApp,
                        label = "Log Out",
                        textColor = Color(0xFFEF4444),
                        onClick = { showLogoutConfirm = true }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Sub-dialogs
    if (showEditNameDialog) {
        EditProfileNameDialog(
            currentName = userStats.name,
            onDismiss = { showEditNameDialog = false },
            onConfirm = {
                onUpdateName(it)
                showEditNameDialog = false
            }
        )
    }

    if (showChangeAvatarDialog) {
        ChangeAvatarDialog(
            selectedAvatarId = userStats.avatarId,
            onDismiss = { showChangeAvatarDialog = false },
            onSelect = {
                onUpdateAvatar(it)
                showChangeAvatarDialog = false
            }
        )
    }

    if (showTitlesDialog) {
        TitlesDialog(
            selectedTitle = userStats.selectedTitle,
            unlockedTitles = userStats.unlockedTitles,
            onDismiss = { showTitlesDialog = false },
            onEquip = {
                onUpdateTitle(it)
                showTitlesDialog = false
            }
        )
    }

    if (showBadgesDialog) {
        BadgesDialog(
            unlockedBadges = userStats.unlockedBadges,
            onDismiss = { showBadgesDialog = false }
        )
    }

    if (showSettingsDialog) {
        SettingsSubDialog(
            soundEnabled = soundEnabled,
            onSoundToggle = { soundEnabled = it },
            notificationsEnabled = notificationsEnabled,
            onNotificationsToggle = { notificationsEnabled = it },
            hapticFeedback = hapticFeedback,
            onHapticToggle = { hapticFeedback = it },
            reduceMotionEnabled = reduceMotionEnabled,
            onReduceMotionToggle = { reduceMotionEnabled = it },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showAboutDialog) {
        AboutSubDialog(onDismiss = { showAboutDialog = false })
    }

    if (showLogoutConfirm) {
        LogoutConfirmDialog(
            onDismiss = { showLogoutConfirm = false },
            onConfirm = {
                onResetStats()
                showLogoutConfirm = false
            }
        )
    }
}


@Composable
fun EditProfileNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var nameInput by remember { mutableStateOf(currentName) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val isUk = com.example.localization.LocalAppLanguage.current == com.example.localization.AppLanguage.UK

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF262940)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (isUk) "Змінити нікнейм" else "Edit Profile Name",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        if (errorMessage != null && it.isNotBlank()) {
                            errorMessage = null
                        }
                    },
                    label = { Text(if (isUk) "Ім'я мисливця" else "Hunter Name", color = Color(0xFF9CA3AF)) },
                    singleLine = true,
                    isError = errorMessage != null,
                    supportingText = if (errorMessage != null) {
                        { Text(errorMessage!!, color = Color(0xFFEF4444), fontSize = 12.sp) }
                    } else null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color(0xFF262940),
                        errorBorderColor = Color(0xFFEF4444)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_nickname_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("edit_nickname_cancel_button")
                    ) {
                        Text(if (isUk) "Скасувати" else "Cancel", color = Color.White.copy(alpha = 0.6f))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val trimmed = nameInput.trim()
                            if (trimmed.isEmpty()) {
                                errorMessage = if (isUk) "Нікнейм не може бути порожнім" else "Nickname cannot be empty"
                            } else {
                                onConfirm(trimmed)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("edit_nickname_save_button")
                    ) {
                        Text(if (isUk) "Зберегти" else "Save", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


@Composable
fun ChangeAvatarDialog(
    selectedAvatarId: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Choose Your Avatar",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val rows = listOf(0..3, 4..7)
                    rows.forEach { range ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            range.forEach { id ->
                                val isSelected = id == selectedAvatarId
                                Box(
                                    modifier = Modifier
                                        .clickable {
                                            onSelect(id)
                                        }
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AvatarView(
                                        avatarId = id,
                                        size = 56.dp,
                                        borderColor = if (isSelected) Color(0xFF00F0FF) else Color.Transparent,
                                        borderWidth = if (isSelected) 3.dp else 0.dp
                                    )
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .background(Color(0xFF00F0FF), CircleShape)
                                                .align(Alignment.BottomEnd),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.Black,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = Color.White)
                    }
                }
            }
        }
    }
}


@Composable
fun TitlesDialog(
    selectedTitle: String,
    unlockedTitles: List<String>,
    onDismiss: () -> Unit,
    onEquip: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Select Title",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                val activeTitles = unlockedTitles.filter { it.isNotEmpty() }

                if (activeTitles.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No titles unlocked yet",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.heightIn(max = 240.dp)
                    ) {
                        items(activeTitles) { titleName ->
                            val isEquipped = titleName == selectedTitle

                            Surface(
                                onClick = {
                                    if (!isEquipped) {
                                        onEquip(titleName)
                                    }
                                },
                                color = if (isEquipped) Color(0xFF8D6EFD).copy(alpha = 0.15f) else Color(0xFF161726).copy(alpha = 0.5f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isEquipped) Color(0xFF8D6EFD) else Color(0xFF1D1F30)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        val titleLvl = getLevelForTitle(titleName)
                                        if (titleLvl != null) {
                                            TitleEmblem(
                                                level = titleLvl,
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = titleName,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            )
                                        }
                                    }

                                    if (isEquipped) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF8D6EFD).copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("Equipped", color = Color(0xFF8D6EFD), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Text(
                                            text = "Equip",
                                            color = Color(0xFF00F0FF),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = Color.White)
                    }
                }
            }
        }
    }
}


@Composable
fun BadgesDialog(
    unlockedBadges: List<String>,
    onDismiss: () -> Unit
) {
    val badgesList = listOf(
        Triple("First Step", "Completed your first task", Icons.Default.CheckCircle),
        Triple("7-Day Warrior", "Maintained a 7-day streak", Icons.Default.Whatshot),
        Triple("Coin Collector", "Earned 100+ coins", Icons.Default.MonetizationOn),
        Triple("Main Quest Hero", "Complete a Main Quest", Icons.Default.EmojiEvents),
        Triple("Task Slayer", "Complete 10+ tasks", Icons.Default.FitnessCenter),
        Triple("Elite Explorer", "Complete all category quests", Icons.Default.Explore)
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Your Badges",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 280.dp)
                ) {
                    items(badgesList) { (badgeName, badgeDesc, icon) ->
                        val isUnlocked = unlockedBadges.contains(badgeName)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF161726).copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .border(1.dp, Color(0xFF1D1F30), RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (isUnlocked) Color(0xFF8D6EFD).copy(alpha = 0.2f) else Color(0xFF374151).copy(alpha = 0.1f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (badgeName == "Coin Collector") {
                                    MonarchCoin(
                                        size = 24.dp,
                                        glow = isUnlocked
                                    )
                                } else {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = badgeName,
                                        tint = if (isUnlocked) Color(0xFF8D6EFD) else Color.White.copy(alpha = 0.3f),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = badgeName,
                                    color = if (isUnlocked) Color.White else Color.White.copy(alpha = 0.4f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = badgeDesc,
                                    color = if (isUnlocked) Color(0xFF9CA3AF) else Color.White.copy(alpha = 0.25f),
                                    fontSize = 11.sp
                                )
                            }

                            if (isUnlocked) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Unlocked", color = Color(0xFF10B981), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = Color.White.copy(alpha = 0.25f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = Color.White)
                    }
                }
            }
        }
    }
}


@Composable
fun SettingsSubDialog(
    soundEnabled: Boolean,
    onSoundToggle: (Boolean) -> Unit,
    notificationsEnabled: Boolean,
    onNotificationsToggle: (Boolean) -> Unit,
    hapticFeedback: Boolean,
    onHapticToggle: (Boolean) -> Unit,
    reduceMotionEnabled: Boolean,
    onReduceMotionToggle: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "App Settings",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(imageVector = Icons.Default.VolumeUp, contentDescription = null, tint = Color(0xFF8D6EFD))
                        Text("Sound Effects", color = Color.White, fontSize = 14.sp)
                    }
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = onSoundToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF8D6EFD)
                        )
                    )
                }

                HorizontalDivider(color = Color(0xFF1D1F30))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = Color(0xFF8D6EFD))
                        Text("Reminders & Notifications", color = Color.White, fontSize = 14.sp)
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = onNotificationsToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF8D6EFD)
                        )
                    )
                }

                HorizontalDivider(color = Color(0xFF1D1F30))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(imageVector = Icons.Default.TouchApp, contentDescription = null, tint = Color(0xFF8D6EFD))
                        Text("Haptic Feedback", color = Color.White, fontSize = 14.sp)
                    }
                    Switch(
                        checked = hapticFeedback,
                        onCheckedChange = onHapticToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF8D6EFD)
                        )
                    )
                }

                HorizontalDivider(color = Color(0xFF1D1F30))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(imageVector = Icons.Default.SlowMotionVideo, contentDescription = null, tint = Color(0xFF8D6EFD))
                        Text("Reduce Motion", color = Color.White, fontSize = 14.sp)
                    }
                    Switch(
                        checked = reduceMotionEnabled,
                        onCheckedChange = onReduceMotionToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF8D6EFD)
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = Color.White)
                    }
                }
            }
        }
    }
}


@Composable
fun LogoutConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Are you sure you want to log out?",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Logging out will reset all your temporary local progress and game achievements.",
                    color = Color(0xFF9CA3AF),
                    fontSize = 13.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Yes, Reset & Log Out", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}




data class PresetOption(
    val name: String,
    val iconName: String,
    val icon: ImageVector,
    val colorHex: Long,
    val goal: Float,
    val unit: String,
    val step: Float,
    val xp: Int,
    val coins: Int
)

data class CustomAvatar(
    val id: Int,
    val icon: ImageVector,
    val name: String,
    val startColor: Color,
    val endColor: Color
)

private fun lerp(start: Float, stop: Float, fraction: Float): Float {
    return start + fraction * (stop - start)
}

private fun easeOutBack(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    return 1f + c3 * Math.pow((t - 1.0).toDouble(), 3.0).toFloat() + c1 * Math.pow((t - 1.0).toDouble(), 2.0).toFloat()
}

class PurpleParticle(
    val angle: Float,
    val velocity: Float,
    val size: Float,
    val color: Color
)

private fun playStaticBuffer(buffer: ShortArray, sampleRate: Int) {
    try {
        val track = AudioTrack(
            AudioManager.STREAM_MUSIC,
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            buffer.size * 2,
            AudioTrack.MODE_STATIC
        )
        track.write(buffer, 0, buffer.size)
        track.play()
        
        // Clean up when done
        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            kotlinx.coroutines.delay((buffer.size.toFloat() / sampleRate * 1000).toLong() + 200)
            try {
                track.stop()
                track.release()
            } catch (e: Exception) {
                // Ignore
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun playSynthesizedWhoosh() {
    val sampleRate = 22050
    val durationMs = 400
    val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
    val buffer = ShortArray(numSamples)
    
    for (i in 0 until numSamples) {
        val t = i.toDouble() / sampleRate
        val progress = i.toDouble() / numSamples
        
        val freq = 120.0 + (580.0 * progress * progress)
        val phase = 2.0 * Math.PI * freq * t
        
        val amplitude = if (progress < 0.2) {
            progress / 0.2
        } else {
            1.0 - (progress - 0.2) / 0.8
        }
        
        val value = (Math.sin(phase) * 16000.0 * amplitude).toInt().toShort()
        buffer[i] = value
    }
    
    playStaticBuffer(buffer, sampleRate)
}

private fun playSynthesizedDeepBass() {
    val sampleRate = 22050
    val durationMs = 600
    val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
    val buffer = ShortArray(numSamples)
    
    for (i in 0 until numSamples) {
        val progress = i.toDouble() / numSamples
        val t = i.toDouble() / sampleRate
        val phase = 2.0 * Math.PI * (35.0 * t + (95.0 / -6.0) * (Math.exp(-6.0 * t) - 1.0))
        
        val amplitude = Math.exp(-4.0 * progress)
        val value = (Math.sin(phase) * 24000.0 * amplitude).toInt().toShort()
        buffer[i] = value
    }
    
    playStaticBuffer(buffer, sampleRate)
}

private fun playSynthesizedEnergyHum() {
    val sampleRate = 22050
    val durationMs = 800
    val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
    val buffer = ShortArray(numSamples)
    
    for (i in 0 until numSamples) {
        val t = i.toDouble() / sampleRate
        val progress = i.toDouble() / numSamples
        
        val phase1 = 2.0 * Math.PI * 60.0 * t
        val phase2 = 2.0 * Math.PI * 110.0 * t
        
        val lfo = 0.7 + 0.3 * Math.sin(2.0 * Math.PI * 6.0 * t)
        
        val env = if (progress < 0.4) {
            progress / 0.4
        } else {
            1.0 - (progress - 0.4) / 0.6
        }
        
        val sample1 = Math.sin(phase1)
        val sample2 = Math.sin(phase2)
        val mixed = (sample1 + 0.5 * sample2) / 1.5
        
        val value = (mixed * 14000.0 * env * lfo).toInt().toShort()
        buffer[i] = value
    }
    
    playStaticBuffer(buffer, sampleRate)
}

@Composable
fun LevelUpCelebrationOverlay(
    level: Int,
    userStats: UserStats,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var time by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        val startTime = System.currentTimeMillis()
        while (time < 4400f) {
            withFrameMillis {
                val elapsed = System.currentTimeMillis() - startTime
                time = elapsed.toFloat()
            }
        }
        onDismiss()
    }

    val context = LocalContext.current
    var soundEnabled by remember { mutableStateOf(true) }
    var reduceMotionEnabled by remember { mutableStateOf(false) }
    var hapticEnabled by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        try {
            val db = com.example.database.AppDatabase.getDatabase(context)
            db.settingsDao().getSettingsDirect()?.let { settings ->
                soundEnabled = settings.soundEnabled
                reduceMotionEnabled = settings.reduceMotionEnabled
                hapticEnabled = settings.hapticFeedback
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    var humPlayed by remember { mutableStateOf(false) }
    var bassPlayed by remember { mutableStateOf(false) }
    LaunchedEffect(time, soundEnabled) {
        if (soundEnabled) {
            if (time >= 200f && !humPlayed) {
                humPlayed = true
                playSynthesizedEnergyHum()
            }
            if (time >= 500f && !bassPlayed) {
                bassPlayed = true
                playSynthesizedDeepBass()
                playSynthesizedWhoosh()
            }
        }
    }

    var hasVibrated by remember { mutableStateOf(false) }
    if (time >= 520f && !hasVibrated && hapticEnabled) {
        hasVibrated = true
        try {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (vibrator != null && vibrator.hasVibrator()) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(25)
                }
            }
        } catch (e: Exception) {
            // Gracefully ignore if vibrator fails
        }
    }

    val particles = remember {
        List(45) {
            val colors = listOf(
                Color(0xFF8D6EFD), // Medium purple
                Color(0xFFB593FF), // Light purple
                Color(0xFF6F4AE2), // Darker purple
                Color(0xFF4C27C7)  // Deep violet
            )
            PurpleParticle(
                angle = kotlin.random.Random.nextFloat() * 2f * Math.PI.toFloat(),
                velocity = kotlin.random.Random.nextFloat() * 240f + 60f,
                size = kotlin.random.Random.nextFloat() * 8f + 4f,
                color = colors.random()
            )
        }
    }

    // Background darken: darkens up to 200ms (freeze), then fades completely at the end (4100ms..4400ms)
    val overlayAlpha = when {
        time < 200f -> {
            val t = (time / 200f).coerceIn(0f, 1f)
            lerp(0.3f, 0.85f, t)
        }
        time < 4100f -> {
            0.85f
        }
        else -> {
            val t = ((time - 4100f) / 300f).coerceIn(0f, 1f)
            lerp(0.85f, 0.0f, t)
        }
    }

    // Header level text badge glow during the final 2 seconds
    val headerGlowIntensity = if (time >= 2400f) {
        val t = ((time - 2400f) / 2000f).coerceIn(0f, 1f)
        sin((t * Math.PI).toDouble()).toFloat().coerceIn(0f, 1f) * 0.9f
    } else 0f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF05060C).copy(alpha = overlayAlpha))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        // Replicated Profile Header Row at the top
        val topSafePadding = com.example.ui.components.getTopSafePadding(12.dp)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top = topSafePadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                                fontSize = 14.sp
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
                                    letterSpacing = (-0.3).sp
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
                    
                    // Replicated Notification and search buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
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
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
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
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Level number slide-up animation (Phase 7: 2400ms..2650ms)
                        Box(
                            modifier = Modifier
                                .height(24.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (headerGlowIntensity > 0f) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = (-8).dp, y = (-2).dp)
                                        .size(width = 96.dp, height = 28.dp)
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    Color(0xFF8D6EFD).copy(alpha = headerGlowIntensity * 0.45f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )
                            }
                            val prevLvl = if (userStats.lastShownLevel in 1 until level) userStats.lastShownLevel else maxOf(1, level - 1)
                            if (time < 2400f) {
                                Text(
                                    text = "Level $prevLvl",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            } else {
                                val t = ((time - 2400f) / 250f).coerceIn(0f, 1f)
                                val oldAlpha = 1f - t
                                val oldOffset = -20.dp * t
                                val newAlpha = t
                                val newOffset = 20.dp * (1f - t)
                                
                                Box {
                                    Text(
                                        text = "Level $prevLvl",
                                        color = Color.White.copy(alpha = oldAlpha),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        modifier = Modifier.offset(y = oldOffset)
                                    )
                                    Text(
                                        text = "Level $level",
                                        color = Color.White.copy(alpha = newAlpha),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        modifier = Modifier.offset(y = newOffset)
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.width(6.dp))
                        
                        val xpText = when {
                            time < 200f -> {
                                val t = (time / 200f).coerceIn(0f, 1f)
                                val xpVal = (950 + 50 * t).toInt()
                                "$xpVal / ${userStats.maxXp} XP"
                            }
                            time < 2650f -> {
                                "${userStats.maxXp} / ${userStats.maxXp} XP"
                            }
                            else -> {
                                val t = ((time - 2650f) / 300f).coerceIn(0f, 1f)
                                val xpVal = (userStats.xp * t).toInt()
                                "$xpVal / ${userStats.maxXp} XP"
                            }
                        }
                        Text(
                            text = xpText,
                            color = Color(0xFF8D6EFD),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MonarchCoin(
                                size = 18.dp,
                                glow = true
                            )
                            Column {
                                Text(
                                    text = "${userStats.coins}",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 15.sp
                                )
                                Text(
                                    text = "Coins",
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 10.sp,
                                    lineHeight = 11.sp
                                )
                            }
                        }
                        
                        Box(
                            modifier = Modifier
                                .height(20.dp)
                                .width(1.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                        )
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Whatshot,
                                contentDescription = "Day Streak",
                                tint = Color(0xFFFF5722),
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "${userStats.streak}",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 15.sp
                                )
                                Text(
                                    text = "Day Streak",
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 10.sp,
                                    lineHeight = 11.sp
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(Color(0xFF161726), CircleShape)
                ) {
                    val barProgress = when {
                        time < 200f -> {
                            val t = (time / 200f).coerceIn(0f, 1f)
                            0.95f + 0.05f * t
                        }
                        time < 2650f -> {
                            1.0f
                        }
                        else -> {
                            val t = ((time - 2650f) / 300f).coerceIn(0f, 1f)
                            (userStats.xp.toFloat() / userStats.maxXp.toFloat()) * t
                        }
                    }
                    
                    val glowAlpha = if (time < 2650f) {
                        val t = (time / 200f).coerceIn(0f, 1f)
                        if (time < 2400f) t else 1f - ((time - 2400f) / 250f).coerceIn(0f, 1f)
                    } else 0f
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(barProgress.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF8D6EFD), Color(0xFFB593FF))
                                ),
                                CircleShape
                            )
                            .graphicsLayer {
                                if (glowAlpha > 0f) {
                                    shadowElevation = (8.dp * glowAlpha).toPx()
                                }
                            }
                    )
                    
                    if (glowAlpha > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(barProgress.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFB593FF))
                                    ),
                                    CircleShape
                                )
                                .graphicsLayer {
                                    alpha = glowAlpha * 0.4f
                                }
                        )
                    }
                }
            }
        }

        // Ambient Canvas for Energy particle, trail, shockwave, and shadow burst
        if (!reduceMotionEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val centerX = canvasWidth / 2f
                val centerY = canvasHeight / 2f
                
                val density = this
                val xpBarRightX = canvasWidth - density.run { 16.dp.toPx() }
                val xpBarLeftX = density.run { 16.dp.toPx() }
                val xpBarY = density.run { 160.dp.toPx() }
                
                val avatarCenterX = density.run { 40.dp.toPx() }
                val avatarCenterY = density.run { 80.dp.toPx() }
                
                val levelCenterX = density.run { 50.dp.toPx() }
                val levelCenterY = density.run { 148.dp.toPx() }
                
                // Energy Pulse (Phase 2: 200ms..500ms)
                if (time in 200f..500f) {
                    val p = ((time - 200f) / 300f).coerceIn(0f, 1f)
                    val px: Float
                    val py: Float
                    if (p < 0.6f) {
                        val subT = p / 0.6f
                        px = lerp(xpBarRightX, xpBarLeftX, subT)
                        py = xpBarY
                    } else if (p < 0.8f) {
                        val subT = (p - 0.6f) / 0.2f
                        px = lerp(xpBarLeftX, avatarCenterX, subT)
                        py = lerp(xpBarY, avatarCenterY, subT)
                    } else {
                        val subT = (p - 0.8f) / 0.2f
                        px = lerp(avatarCenterX, levelCenterX, subT)
                        py = lerp(avatarCenterY, levelCenterY, subT)
                    }
                    
                    drawCircle(
                        color = Color(0x3300F0FF),
                        radius = density.run { 24.dp.toPx() },
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = Color(0x668D6EFD),
                        radius = density.run { 14.dp.toPx() },
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = density.run { 6.dp.toPx() },
                        center = Offset(px, py)
                    )
                }
                
                // Shadow Particles (Phase 4: 1100ms..1600ms)
                if (time in 1100f..1600f) {
                    val p = ((time - 1100f) / 500f).coerceIn(0f, 1f)
                    val alphaVal = 1f - p
                    
                    particles.forEach { particle ->
                        val distance = particle.velocity * density.run { 1.2.dp.toPx() } * sin((p * Math.PI / 2f).toDouble()).toFloat()
                        val px = centerX + kotlin.math.cos(particle.angle.toDouble()).toFloat() * distance
                        val py = centerY + kotlin.math.sin(particle.angle.toDouble()).toFloat() * distance
                        
                        // Draw a beautiful dark purple diamond (rhombus) shape exactly like Card 5
                        val path = Path().apply {
                            moveTo(px, py - particle.size * 1.6f)
                            lineTo(px + particle.size * 0.8f, py)
                            lineTo(px, py + particle.size * 1.6f)
                            lineTo(px - particle.size * 0.8f, py)
                            close()
                        }
                        drawPath(
                            path = path,
                            color = particle.color.copy(alpha = alphaVal * 0.85f)
                        )
                    }
                }
                
                // Light Shockwave (Phase 5: 1600ms..1900ms)
                if (time in 1600f..1900f) {
                    val p = ((time - 1600f) / 300f).coerceIn(0f, 1f)
                    val swRadius = density.run { lerp(30.dp.toPx(), 260.dp.toPx(), p) }
                    val swAlpha = 1f - p
                    
                    drawCircle(
                        color = Color(0xFF8D6EFD).copy(alpha = swAlpha * 0.7f),
                        radius = swRadius,
                        center = Offset(centerX, centerY),
                        style = Stroke(width = density.run { 1.5.dp.toPx() })
                    )
                    drawCircle(
                        color = Color(0xFFB593FF).copy(alpha = swAlpha * 0.35f),
                        radius = swRadius + density.run { 8.dp.toPx() },
                        center = Offset(centerX, centerY),
                        style = Stroke(width = density.run { 1.dp.toPx() })
                    )
                }
            }
        }

        // Giant LEVEL UP display directly in the center of the screen (no card container, matching Photo 4, 5, 6 exactly)
        if (time >= 500f) {
            val centralBlockAlpha = when {
                time < 500f -> 0f
                time < 650f -> ((time - 500f) / 150f).coerceIn(0f, 1f)
                time < 2400f -> 1f
                else -> (1f - ((time - 2400f) / 200f)).coerceIn(0f, 1f)
            }
            val levelUpScale = if (reduceMotionEnabled) 1.0f else {
                if (time < 1100f) {
                    val p = ((time - 500f) / 600f).coerceIn(0f, 1f)
                    if (p < 0.4f) {
                        0.7f + 0.45f * (p / 0.4f)
                    } else {
                        1.15f - 0.15f * ((p - 0.4f) / 0.6f)
                    }
                } else {
                    1.0f
                }
            }
            
            if (centralBlockAlpha > 0f) {
                Column(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = levelUpScale
                            scaleY = levelUpScale
                            alpha = centralBlockAlpha
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "LEVEL UP",
                        color = Color(0xFFB593FF),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color(0xFF8D6EFD).copy(alpha = 0.8f),
                                offset = Offset(0f, 0f),
                                blurRadius = 25f
                            )
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Box(
                        modifier = Modifier.size(260.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Ambient radial glow behind the giant level number
                        Box(
                            modifier = Modifier
                                .size(220.dp)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF8D6EFD).copy(alpha = 0.65f),
                                            Color(0xFF8D6EFD).copy(alpha = 0.2f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        )
                        
                        Text(
                            text = "$level",
                            color = Color.White,
                            fontSize = 120.sp,
                            fontWeight = FontWeight.Black,
                            style = androidx.compose.ui.text.TextStyle(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = Color(0xFF8D6EFD).copy(alpha = 0.95f),
                                    offset = Offset(0f, 0f),
                                    blurRadius = 50f
                                )
                            )
                        )
                    }
                }
            }
        }
    }
}

fun getLevelForTitle(title: String): Int? {
    return when (title) {
        "「Awakened」" -> 5
        "「Hunter」" -> 10
        "「Pathfinder」" -> 20
        "「Relentless」" -> 35
        "「Limit Breaker」" -> 50
        "「Abyss Walker」" -> 65
        "「World Ascendant」" -> 80
        "「The Honoured One」" -> 100
        else -> null
    }
}

@Composable
fun TitleEmblem(level: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sx = w / 100f
        val sy = h / 100f

        // Theme-aligned deep royal and neon violet/purple colors
        val purpleLight = Brush.verticalGradient(
            colors = listOf(Color(0xFFE9D5FF), Color(0xFFC084FC), Color(0xFF9333EA))
        )
        val purpleMedium = Brush.verticalGradient(
            colors = listOf(Color(0xFF9333EA), Color(0xFF7C3AED), Color(0xFF5B21B6))
        )
        val purpleDark = Brush.verticalGradient(
            colors = listOf(Color(0xFF4C1D95), Color(0xFF2E1065), Color(0xFF0F052D))
        )
        
        // Neon glow colors (Solo leveling style neon cyan/blue and energetic violet)
        val neonCyan = Brush.verticalGradient(
            colors = listOf(Color(0xFF22D3EE), Color(0xFF0891B2), Color(0xFF0369A1))
        )
        val neonViolet = Brush.verticalGradient(
            colors = listOf(Color(0xFFE9D5FF), Color(0xFFA78BFA), Color(0xFF6D28D9))
        )
        val energyCyan = Color(0xFF22D3EE)
        val energyViolet = Color(0xFFA78BFA)
        val darkVoid = Color(0xFF0B0420)
        val steelLight = Brush.verticalGradient(colors = listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFF475569)))
        val steelDark = Brush.verticalGradient(colors = listOf(Color(0xFF475569), Color(0xFF1E293B), Color(0xFF0F172A)))
        val goldLight = Brush.verticalGradient(colors = listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFCA8A04)))
        val goldDark = Brush.verticalGradient(colors = listOf(Color(0xFF854D0E), Color(0xFF422006)))

        when (level) {
            5 -> {
                // 「Awakened」 - Level 5: hexagonal rune, small glow, symbol of awakening.
                // Background glow
                drawCircle(color = energyCyan.copy(alpha = 0.25f), radius = 12f * sx, center = Offset(50f * sx, 50f * sy))
                drawCircle(color = energyViolet.copy(alpha = 0.15f), radius = 24f * sx, center = Offset(50f * sx, 50f * sy))

                // Outer Hexagon
                val hexOuter = Path().apply {
                    moveTo(50f * sx, 14f * sy)
                    lineTo(81f * sx, 32f * sy)
                    lineTo(81f * sx, 68f * sy)
                    lineTo(50f * sx, 86f * sy)
                    lineTo(19f * sx, 68f * sy)
                    lineTo(19f * sx, 32f * sy)
                    close()
                }
                drawPath(path = hexOuter, brush = purpleDark, style = Stroke(width = 4f * sx))

                // Inner Hexagon border
                val hexInner = Path().apply {
                    moveTo(50f * sx, 20f * sy)
                    lineTo(76f * sx, 35f * sy)
                    lineTo(76f * sx, 65f * sy)
                    lineTo(50f * sx, 80f * sy)
                    lineTo(24f * sx, 65f * sy)
                    lineTo(24f * sx, 35f * sy)
                    close()
                }
                drawPath(path = hexInner, brush = neonViolet, style = Stroke(width = 1.5f * sx))

                // Awakening central crystal spire
                val crystal = Path().apply {
                    moveTo(50f * sx, 32f * sy)
                    lineTo(55f * sx, 50f * sy)
                    lineTo(50f * sx, 68f * sy)
                    lineTo(45f * sx, 50f * sy)
                    close()
                }
                drawPath(path = crystal, brush = neonCyan)

                // Flanking winglets
                val leftWinglet = Path().apply {
                    moveTo(42f * sx, 42f * sy)
                    lineTo(36f * sx, 50f * sy)
                    lineTo(42f * sx, 58f * sy)
                    lineTo(40f * sx, 50f * sy)
                    close()
                }
                drawPath(path = leftWinglet, brush = purpleMedium)

                val rightWinglet = Path().apply {
                    moveTo(58f * sx, 42f * sy)
                    lineTo(64f * sx, 50f * sy)
                    lineTo(58f * sx, 58f * sy)
                    lineTo(60f * sx, 50f * sy)
                    close()
                }
                drawPath(path = rightWinglet, brush = purpleMedium)
            }
            10 -> {
                // 「Hunter」 - Level 10: shield, sword, wings.
                // Background Wings
                val leftWing = Path().apply {
                    moveTo(42f * sx, 65f * sy)
                    cubicTo(15f * sx, 65f * sy, 10f * sx, 35f * sy, 18f * sx, 18f * sy)
                    cubicTo(25f * sx, 30f * sy, 28f * sx, 45f * sy, 42f * sx, 55f * sy)
                    close()
                }
                drawPath(path = leftWing, brush = purpleMedium)

                val leftWingGlow = Path().apply {
                    moveTo(38f * sx, 60f * sy)
                    cubicTo(20f * sx, 58f * sy, 16f * sx, 40f * sy, 22f * sx, 26f * sy)
                    cubicTo(26f * sx, 35f * sy, 28f * sx, 46f * sy, 38f * sx, 52f * sy)
                    close()
                }
                drawPath(path = leftWingGlow, brush = neonViolet)

                val rightWing = Path().apply {
                    moveTo(58f * sx, 65f * sy)
                    cubicTo(85f * sx, 65f * sy, 90f * sx, 35f * sy, 82f * sx, 18f * sy)
                    cubicTo(75f * sx, 30f * sy, 72f * sx, 45f * sy, 58f * sx, 55f * sy)
                    close()
                }
                drawPath(path = rightWing, brush = purpleDark)

                val rightWingGlow = Path().apply {
                    moveTo(62f * sx, 60f * sy)
                    cubicTo(80f * sx, 58f * sy, 84f * sx, 40f * sy, 78f * sx, 26f * sy)
                    cubicTo(74f * sx, 35f * sy, 72f * sx, 46f * sy, 62f * sx, 52f * sy)
                    close()
                }
                drawPath(path = rightWingGlow, brush = purpleMedium)

                // Shield
                val shield = Path().apply {
                    moveTo(50f * sx, 32f * sy)
                    cubicTo(34f * sx, 32f * sy, 30f * sx, 45f * sy, 30f * sx, 60f * sy)
                    cubicTo(30f * sx, 75f * sy, 45f * sx, 82f * sy, 50f * sx, 85f * sy)
                    cubicTo(55f * sx, 82f * sy, 70f * sx, 75f * sy, 70f * sx, 60f * sy)
                    cubicTo(70f * sx, 45f * sy, 66f * sx, 32f * sy, 50f * sx, 32f * sy)
                    close()
                }
                drawPath(path = shield, brush = purpleDark)
                drawPath(path = shield, brush = neonViolet, style = Stroke(width = 2.5f * sx))

                // Sword pointing down
                val bladeLeft = Path().apply {
                    moveTo(48f * sx, 42f * sy)
                    lineTo(50f * sx, 42f * sy)
                    lineTo(50f * sx, 78f * sy)
                    lineTo(48.5f * sx, 74f * sy)
                    close()
                }
                drawPath(path = bladeLeft, brush = steelLight)

                val bladeRight = Path().apply {
                    moveTo(50f * sx, 42f * sy)
                    lineTo(52f * sx, 42f * sy)
                    lineTo(51.5f * sx, 74f * sy)
                    lineTo(50f * sx, 78f * sy)
                    close()
                }
                drawPath(path = bladeRight, brush = steelDark)

                // Crossguard & Hilt
                val crossguard = Path().apply {
                    moveTo(40f * sx, 42f * sy)
                    lineTo(60f * sx, 42f * sy)
                    lineTo(50f * sx, 45f * sy)
                    close()
                }
                drawPath(path = crossguard, brush = goldLight)

                // Glowing core down the blade
                val bladeCore = Path().apply {
                    moveTo(50f * sx, 44f * sy)
                    lineTo(50f * sx, 73f * sy)
                }
                drawPath(path = bladeCore, color = Color.White, style = Stroke(width = 1f * sx))
                drawCircle(color = energyCyan, radius = 2f * sx, center = Offset(50f * sx, 42f * sy))
            }
            20 -> {
                // 「Pathfinder」 - Level 20: magic compass, runes, direction.
                // Compass Outer Ring
                drawCircle(brush = purpleDark, radius = 35f * sx, style = Stroke(width = 3.5f * sx), center = Offset(50f * sx, 50f * sy))
                // Inner Ring
                drawCircle(brush = neonViolet, radius = 29f * sx, style = Stroke(width = 1.2f * sx), center = Offset(50f * sx, 50f * sy))

                // 8 Runes / Ticks
                for (i in 0 until 8) {
                    rotate(i * 45f, pivot = Offset(50f * sx, 50f * sy)) {
                        val tick = Path().apply {
                            moveTo(50f * sx, 16f * sy)
                            lineTo(51.5f * sx, 19f * sy)
                            lineTo(50f * sx, 22f * sy)
                            lineTo(48.5f * sx, 19f * sy)
                            close()
                        }
                        drawPath(path = tick, brush = neonViolet)
                    }
                }

                // 4 major sharp needles (N, S, E, W)
                for (i in 0 until 4) {
                    rotate(i * 90f, pivot = Offset(50f * sx, 50f * sy)) {
                        val leftFace = Path().apply {
                            moveTo(50f * sx, 18f * sy)
                            lineTo(50f * sx, 50f * sy)
                            lineTo(45f * sx, 50f * sy)
                            close()
                        }
                        drawPath(path = leftFace, brush = neonViolet)
                        val rightFace = Path().apply {
                            moveTo(50f * sx, 18f * sy)
                            lineTo(55f * sx, 50f * sy)
                            lineTo(50f * sx, 50f * sy)
                            close()
                        }
                        drawPath(path = rightFace, brush = purpleDark)
                    }
                }

                // 4 minor intermediate needles (NE, SE, SW, NW)
                for (i in 0 until 4) {
                    rotate(i * 90f + 45f, pivot = Offset(50f * sx, 50f * sy)) {
                        val leftFace = Path().apply {
                            moveTo(50f * sx, 28f * sy)
                            lineTo(50f * sx, 50f * sy)
                            lineTo(47f * sx, 50f * sy)
                            close()
                        }
                        drawPath(path = leftFace, brush = neonCyan)
                        val rightFace = Path().apply {
                            moveTo(50f * sx, 28f * sy)
                            lineTo(53f * sx, 50f * sy)
                            lineTo(50f * sx, 50f * sy)
                            close()
                        }
                        drawPath(path = rightFace, brush = purpleDark)
                    }
                }

                // Center magical core
                drawCircle(color = darkVoid, radius = 6.5f * sx, center = Offset(50f * sx, 50f * sy))
                drawCircle(color = Color.White, radius = 3f * sx, center = Offset(50f * sx, 50f * sy))
            }
            35 -> {
                // 「Relentless」 - Level 35: two crossed blades, broken circle, energy.
                // Left half broken circle
                drawArc(
                    brush = purpleDark,
                    startAngle = 110f,
                    sweepAngle = 140f,
                    useCenter = false,
                    style = Stroke(width = 4f * sx, cap = StrokeCap.Round),
                    size = Size(64f * sx, 64f * sy),
                    topLeft = Offset(18f * sx, 18f * sy)
                )
                drawArc(
                    brush = neonViolet,
                    startAngle = 110f,
                    sweepAngle = 140f,
                    useCenter = false,
                    style = Stroke(width = 1.5f * sx, cap = StrokeCap.Round),
                    size = Size(58f * sx, 58f * sy),
                    topLeft = Offset(21f * sx, 21f * sy)
                )
                // Right half broken circle
                drawArc(
                    brush = purpleDark,
                    startAngle = -70f,
                    sweepAngle = 140f,
                    useCenter = false,
                    style = Stroke(width = 4f * sx, cap = StrokeCap.Round),
                    size = Size(64f * sx, 64f * sy),
                    topLeft = Offset(18f * sx, 18f * sy)
                )
                drawArc(
                    brush = neonViolet,
                    startAngle = -70f,
                    sweepAngle = 140f,
                    useCenter = false,
                    style = Stroke(width = 1.5f * sx, cap = StrokeCap.Round),
                    size = Size(58f * sx, 58f * sy),
                    topLeft = Offset(21f * sx, 21f * sy)
                )

                // Crossed blades
                rotate(-30f, pivot = Offset(50f * sx, 50f * sy)) {
                    val blade = Path().apply {
                        moveTo(50f * sx, 15f * sy)
                        cubicTo(53f * sx, 35f * sy, 51f * sx, 65f * sy, 50f * sx, 82f * sy)
                        lineTo(48f * sx, 82f * sy)
                        cubicTo(47f * sx, 65f * sy, 45f * sx, 35f * sy, 50f * sx, 15f * sy)
                        close()
                    }
                    drawPath(path = blade, brush = steelLight)

                    val guard = Path().apply {
                        moveTo(42f * sx, 70f * sy)
                        lineTo(58f * sx, 70f * sy)
                        lineTo(50f * sx, 73f * sy)
                        close()
                    }
                    drawPath(path = guard, brush = goldLight)
                }

                rotate(30f, pivot = Offset(50f * sx, 50f * sy)) {
                    val blade = Path().apply {
                        moveTo(50f * sx, 15f * sy)
                        cubicTo(47f * sx, 35f * sy, 49f * sx, 65f * sy, 50f * sx, 82f * sy)
                        lineTo(52f * sx, 82f * sy)
                        cubicTo(53f * sx, 35f * sy, 55f * sx, 35f * sy, 50f * sx, 15f * sy)
                        close()
                    }
                    drawPath(path = blade, brush = steelDark)

                    val guard = Path().apply {
                        moveTo(42f * sx, 70f * sy)
                        lineTo(58f * sx, 70f * sy)
                        lineTo(50f * sx, 73f * sy)
                        close()
                    }
                    drawPath(path = guard, brush = goldDark)
                }

                // Energy sparks
                val energyLeft = Path().apply {
                    moveTo(30f * sx, 45f * sy)
                    lineTo(24f * sx, 40f * sy)
                    lineTo(28f * sx, 50f * sy)
                    close()
                }
                drawPath(path = energyLeft, brush = neonCyan)

                val energyRight = Path().apply {
                    moveTo(70f * sx, 45f * sy)
                    lineTo(76f * sx, 40f * sy)
                    lineTo(72f * sx, 50f * sy)
                    close()
                }
                drawPath(path = energyRight, brush = neonCyan)
            }
            50 -> {
                // 「Limit Breaker」 - Level 50: breaking frames, shards, strong glow.
                // Background Glow
                drawCircle(color = energyCyan.copy(alpha = 0.35f), radius = 22f * sx, center = Offset(50f * sx, 40f * sy))
                drawCircle(color = energyViolet.copy(alpha = 0.2f), radius = 35f * sx, center = Offset(50f * sx, 50f * sy))

                // Shattered Diamond Frame (Bottom left segment)
                val frameBottomLeft = Path().apply {
                    moveTo(16f * sx, 50f * sy)
                    lineTo(50f * sx, 84f * sy)
                }
                drawPath(path = frameBottomLeft, brush = purpleDark, style = Stroke(width = 4f * sx))
                drawPath(path = frameBottomLeft, brush = neonViolet, style = Stroke(width = 1.5f * sx))

                // Shattered Diamond Frame (Bottom right segment)
                val frameBottomRight = Path().apply {
                    moveTo(50f * sx, 84f * sy)
                    lineTo(84f * sx, 50f * sy)
                }
                drawPath(path = frameBottomRight, brush = purpleDark, style = Stroke(width = 4f * sx))
                drawPath(path = frameBottomRight, brush = neonViolet, style = Stroke(width = 1.5f * sx))

                // Shattered Diamond Frame (Top right broken segment)
                val frameTopRight = Path().apply {
                    moveTo(84f * sx, 50f * sy)
                    lineTo(70f * sx, 36f * sy)
                }
                drawPath(path = frameTopRight, brush = purpleDark, style = Stroke(width = 4f * sx))
                drawPath(path = frameTopRight, brush = neonViolet, style = Stroke(width = 1.5f * sx))

                // Shattered floating shards
                val shard1 = Path().apply {
                    moveTo(20f * sx, 32f * sy)
                    lineTo(14f * sx, 28f * sy)
                    lineTo(22f * sx, 24f * sy)
                    close()
                }
                drawPath(path = shard1, brush = neonViolet)

                val shard2 = Path().apply {
                    moveTo(74f * sx, 24f * sy)
                    lineTo(78f * sx, 28f * sy)
                    lineTo(82f * sx, 20f * sy)
                    close()
                }
                drawPath(path = shard2, brush = neonCyan)

                val shard3 = Path().apply {
                    moveTo(88f * sx, 58f * sy)
                    lineTo(92f * sx, 54f * sy)
                    lineTo(86f * sx, 64f * sy)
                    close()
                }
                drawPath(path = shard3, brush = purpleMedium)

                // Mega central spike breaking out upwards!
                val mainSpikeLeft = Path().apply {
                    moveTo(50f * sx, 6f * sy)
                    lineTo(50f * sx, 78f * sy)
                    lineTo(40f * sx, 48f * sy)
                    close()
                }
                drawPath(path = mainSpikeLeft, brush = neonCyan)

                val mainSpikeRight = Path().apply {
                    moveTo(50f * sx, 6f * sy)
                    lineTo(60f * sx, 48f * sy)
                    lineTo(50f * sx, 78f * sy)
                    close()
                }
                drawPath(path = mainSpikeRight, brush = purpleDark)

                // Hot neon lightning core
                val breakCore = Path().apply {
                    moveTo(50f * sx, 10f * sy)
                    lineTo(50f * sx, 74f * sy)
                }
                drawPath(path = breakCore, color = Color.White, style = Stroke(width = 2f * sx))
            }
            65 -> {
                // 「Abyss Walker」 - Level 65: abyss, portal, dark energy vortex.
                translate(50f * sx, 50f * sy) {
                    // Swirling vortex wisps (8 dense outer tendrils)
                    for (i in 0 until 8) {
                        rotate(i * 45f, pivot = Offset.Zero) {
                            val wisp = Path().apply {
                                moveTo(0f, -12f * sy)
                                cubicTo(-22f * sx, -34f * sy, -44f * sx, -12f * sy, -32f * sx, 22f * sy)
                                cubicTo(-18f * sx, -6f * sy, -18f * sx, -6f * sy, 0f, -12f * sy)
                                close()
                            }
                            drawPath(path = wisp, brush = purpleDark)
                        }
                    }

                    // Inner vortex highlights (8 offset bright tendrils)
                    for (i in 0 until 8) {
                        rotate(i * 45f + 22.5f, pivot = Offset.Zero) {
                            val wispCore = Path().apply {
                                moveTo(0f, -8f * sy)
                                cubicTo(-14f * sx, -22f * sy, -28f * sx, -8f * sy, -20f * sx, 14f * sy)
                                cubicTo(-10f * sx, -4f * sy, -10f * sx, -4f * sy, 0f, -8f * sy)
                                close()
                            }
                            drawPath(path = wispCore, brush = neonViolet)
                        }
                    }

                    // Central portal void (abyss)
                    drawCircle(color = darkVoid, radius = 16f * sx, center = Offset.Zero)
                    drawCircle(brush = neonCyan, radius = 16f * sx, style = Stroke(width = 2f * sx), center = Offset.Zero)

                    // 4-point central energy gate key
                    val gateKeyShadow = Path().apply {
                        moveTo(0f, -20f * sy)
                        quadraticTo(4f * sx, -4f * sy, 20f * sx, 0f)
                        quadraticTo(4f * sx, 4f * sy, 0f, 20f * sy)
                        quadraticTo(-4f * sx, 4f * sy, -20f * sx, 0f)
                        quadraticTo(-4f * sx, -4f * sy, 0f, -20f * sy)
                        close()
                    }
                    drawPath(path = gateKeyShadow, color = Color(0x9903001C))

                    val keyTopLeft = Path().apply {
                        moveTo(0f, -16f * sy)
                        lineTo(-3f * sx, -3f * sy)
                        lineTo(0f, -2f * sy)
                        close()
                    }
                    drawPath(path = keyTopLeft, color = Color.White)

                    val keyBottomRight = Path().apply {
                        moveTo(0f, 16f * sy)
                        lineTo(3f * sx, 3f * sy)
                        lineTo(0f, 2f * sy)
                        close()
                    }
                    drawPath(path = keyBottomRight, brush = neonCyan)
                }
            }
            80 -> {
                // 「World Ascendant」 - Level 80: 8-pointed star, world rings, cosmic energy.
                // 3 Concentric orbital rings
                rotate(15f, pivot = Offset(50f * sx, 50f * sy)) {
                    drawOval(
                        brush = purpleDark,
                        topLeft = Offset(12f * sx, 36f * sy),
                        size = Size(76f * sx, 28f * sy),
                        style = Stroke(width = 2f * sx)
                    )
                }
                rotate(-25f, pivot = Offset(50f * sx, 50f * sy)) {
                    drawOval(
                        brush = neonCyan,
                        topLeft = Offset(16f * sx, 38f * sy),
                        size = Size(68f * sx, 24f * sy),
                        style = Stroke(width = 1.2f * sx)
                    )
                }

                // 8-Pointed Star
                translate(50f * sx, 50f * sy) {
                    for (i in 0 until 8) {
                        rotate(i * 45f, pivot = Offset.Zero) {
                            val length = if (i % 2 == 0) 44f * sy else 26f * sy
                            val width = if (i % 2 == 0) 4.5f * sx else 2.5f * sx

                            // Left face
                            val leftFacet = Path().apply {
                                moveTo(0f, -length)
                                lineTo(0f, 0f)
                                lineTo(-width, 0f)
                                close()
                            }
                            drawPath(path = leftFacet, brush = neonViolet)

                            // Right face
                            val rightFacet = Path().apply {
                                moveTo(0f, -length)
                                lineTo(width, 0f)
                                lineTo(0f, 0f)
                                close()
                            }
                            drawPath(path = rightFacet, brush = purpleDark)
                        }
                    }

                    // Central Core
                    drawCircle(color = Color.White, radius = 5f * sx, center = Offset.Zero)
                    drawCircle(color = energyCyan.copy(alpha = 0.5f), radius = 8f * sx, center = Offset.Zero)
                }
            }
            100 -> {
                // 「The Honoured One」 - Level 100: crown, System symbol, greatest glow.
                // Background Imperial Wings
                val leftWing = Path().apply {
                    moveTo(22f * sx, 75f * sy)
                    cubicTo(-5f * sx, 70f * sy, -2f * sx, 24f * sy, 10f * sx, 6f * sy)
                    cubicTo(20f * sx, 22f * sy, 20f * sx, 34f * sy, 22f * sx, 75f * sy)
                    close()
                }
                drawPath(path = leftWing, brush = purpleMedium)

                val rightWing = Path().apply {
                    moveTo(78f * sx, 75f * sy)
                    cubicTo(105f * sx, 70f * sy, 102f * sx, 24f * sy, 90f * sx, 6f * sy)
                    cubicTo(80f * sx, 22f * sy, 80f * sx, 34f * sy, 78f * sx, 75f * sy)
                    close()
                }
                drawPath(path = rightWing, brush = purpleDark)

                // Base Band of Crown
                val baseBand = Path().apply {
                    moveTo(15f * sx, 75f * sy)
                    cubicTo(35f * sx, 83f * sy, 65f * sx, 83f * sy, 85f * sx, 75f * sy)
                    lineTo(82f * sx, 69f * sy)
                    cubicTo(65f * sx, 77f * sy, 35f * sx, 77f * sy, 18f * sx, 69f * sy)
                    close()
                }
                drawPath(path = baseBand, brush = goldLight)

                // Five Crown Towers / Spires
                val towerCenter = Path().apply {
                    moveTo(50f * sx, 15f * sy)
                    lineTo(55f * sx, 55f * sy)
                    lineTo(50f * sx, 75f * sy)
                    lineTo(45f * sx, 55f * sy)
                    close()
                }
                drawPath(path = towerCenter, brush = neonViolet)

                val towerLeft = Path().apply {
                    moveTo(32f * sx, 28f * sy)
                    lineTo(36f * sx, 58f * sy)
                    lineTo(32f * sx, 73f * sy)
                    lineTo(28f * sx, 58f * sy)
                    close()
                }
                drawPath(path = towerLeft, brush = purpleMedium)

                val towerRight = Path().apply {
                    moveTo(68f * sx, 28f * sy)
                    lineTo(72f * sx, 58f * sy)
                    lineTo(68f * sx, 73f * sy)
                    lineTo(64f * sx, 58f * sy)
                    close()
                }
                drawPath(path = towerRight, brush = purpleDark)

                // Floating System Monolith core
                val systemSymbol = Path().apply {
                    moveTo(50f * sx, 32f * sy)
                    lineTo(54f * sx, 45f * sy)
                    lineTo(50f * sx, 58f * sy)
                    lineTo(46f * sx, 45f * sy)
                    close()
                }
                drawPath(path = systemSymbol, brush = neonCyan)

                // Neon white-hot core
                val coreLine = Path().apply {
                    moveTo(50f * sx, 36f * sy)
                    lineTo(50f * sx, 54f * sy)
                }
                drawPath(path = coreLine, color = Color.White, style = Stroke(width = 1.5f * sx))

                // Spire tip glowing gems
                drawCircle(color = Color.White, radius = 2f * sx, center = Offset(50f * sx, 15f * sy))
                drawCircle(color = energyCyan, radius = 4f * sx, center = Offset(50f * sx, 15f * sy))
                drawCircle(color = Color.White, radius = 1.5f * sx, center = Offset(32f * sx, 28f * sy))
                drawCircle(color = Color.White, radius = 1.5f * sx, center = Offset(68f * sx, 28f * sy))

                // Mega background auric glow
                drawCircle(color = energyCyan.copy(alpha = 0.4f), radius = 28f * sx, center = Offset(50f * sx, 45f * sy))
                drawCircle(color = energyViolet.copy(alpha = 0.25f), radius = 40f * sx, center = Offset(50f * sx, 45f * sy))
            }
            else -> {
                // Fallback elegant rune
                val fallbackCrest = Path().apply {
                    moveTo(50f * sx, 15f * sy)
                    lineTo(80f * sx, 45f * sy)
                    lineTo(50f * sx, 75f * sy)
                    lineTo(20f * sx, 45f * sy)
                    close()
                }
                drawPath(path = fallbackCrest, brush = purpleLight)
            }
        }
    }
}

