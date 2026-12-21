package com.example.features.character

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.UserStats
import com.example.features.profile.AvatarView
import com.example.models.AttributeType
import com.example.models.CharacterAttributeState
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterScreen(
    userStats: UserStats,
    attributes: Map<AttributeType, CharacterAttributeState>,
    overallPower: Int,
    onBack: () -> Unit,
    onAttributeClick: (AttributeType) -> Unit,
    onSettingsClick: () -> Unit = {}
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    Scaffold(
        containerColor = Color(0xFF090A0F),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.displayCutout,
                title = {
                    Text(
                        text = "Character",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFF161726), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = Color(0xFF9CA3AF),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF090A0F)
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Header Section
            item {
                CharacterProfileHeader(userStats = userStats)
            }

            // Section Title: ATTRIBUTES
            item {
                AttributesDivider()
            }

            // Attributes Cards List
            val attributeList = AttributeType.values().toList()
            itemsIndexed(attributeList) { index, type ->
                val state = attributes[type] ?: CharacterAttributeState(type)

                // Staggered entrance animation
                val animatedAlpha = remember { Animatable(0f) }
                val animatedTranslationY = remember { Animatable(30f) }

                LaunchedEffect(isVisible) {
                    if (isVisible) {
                        delay((index * 60).toLong())
                        animatedAlpha.animateTo(1f, tween(350))
                        animatedTranslationY.animateTo(0f, tween(350, easing = FastOutSlowInEasing))
                    }
                }

                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            alpha = animatedAlpha.value
                            translationY = animatedTranslationY.value
                        }
                ) {
                    AttributeCard(
                        state = state,
                        onClick = { onAttributeClick(type) }
                    )
                }
            }

            // Overall Power Card
            item {
                Spacer(modifier = Modifier.height(4.dp))
                OverallPowerCard(power = overallPower)
                Spacer(modifier = Modifier.height(110.dp))
            }
        }
    }
}

@Composable
private fun CharacterProfileHeader(userStats: UserStats) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Glowing Avatar with Level Badge
        Box(
            modifier = Modifier.size(100.dp),
            contentAlignment = Alignment.Center
        ) {
            // Glow effect
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .shadow(16.dp, CircleShape, spotColor = Color(0xFF8D6EFD), ambientColor = Color(0xFF8D6EFD))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF8D6EFD).copy(alpha = 0.5f), Color.Transparent)
                        ),
                        CircleShape
                    )
            )

            AvatarView(
                avatarId = userStats.avatarId,
                size = 80.dp,
                borderWidth = 2.5.dp,
                borderColor = Color(0xFF8D6EFD),
                customAvatarUri = userStats.customAvatarUri
            )

            // Level Badge on avatar bottom right
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-4).dp, y = (4).dp),
                shape = CircleShape,
                color = Color(0xFF131424),
                border = BorderStroke(1.5.dp, Color(0xFF8D6EFD))
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF1E1B4B), Color(0xFF131424))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${userStats.level}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Name
        Text(
            text = userStats.name,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )

        // Title Badge
        val currentTitle = if (userStats.selectedTitle.isNotEmpty()) userStats.selectedTitle else "「Awakened」"
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF18152E),
            border = BorderStroke(1.dp, Color(0xFF8D6EFD).copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "🌐",
                    fontSize = 12.sp
                )
                Text(
                    text = currentTitle,
                    color = Color(0xFFC4B5FD),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Character Level
        Text(
            text = "Level ${userStats.level}",
            color = Color(0xFF9CA3AF),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun AttributesDivider() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color(0xFF8D6EFD).copy(alpha = 0.5f))
                    )
                )
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "✦",
                color = Color(0xFF8D6EFD),
                fontSize = 10.sp
            )
            Text(
                text = "ATTRIBUTES",
                color = Color(0xFFA78BFA),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                text = "✦",
                color = Color(0xFF8D6EFD),
                fontSize = 10.sp
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF8D6EFD).copy(alpha = 0.5f), Color.Transparent)
                    )
                )
        )
    }
}

@Composable
fun AttributeCard(
    state: CharacterAttributeState,
    onClick: () -> Unit
) {
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(state.progressFraction) {
        animatedProgress.animateTo(
            targetValue = state.progressFraction,
            animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
        )
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF12131F),
        border = BorderStroke(1.dp, Color(0xFF1D1F30)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hexagon Icon Box
            PointyHexagonIcon(
                iconEmoji = state.type.primaryIconEmoji,
                color = state.color,
                size = 46.dp
            )

            // Content Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.type.displayName,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lv. ${state.level}",
                        color = state.color,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${state.currentXp} / ${state.maxXp} XP",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF1C1D2D))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress.value)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        state.color.copy(alpha = 0.8f),
                                        state.color
                                    )
                                )
                            )
                    )
                }
            }

            // Chevron Arrow
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "View Details",
                tint = Color(0xFF6B7280),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun OverallPowerCard(power: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF11121F),
        border = BorderStroke(1.dp, Color(0xFF2C1F4A)),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF231842), Color(0xFF11121F)),
                        center = Offset(300f, 100f),
                        radius = 600f
                    )
                )
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Overall Power",
                        color = Color(0xFF9CA3AF),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Power Info",
                        tint = Color(0xFF6B7280),
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Power Value
                val formattedPower = String.format("%,d", power).replace(',', ' ')
                Text(
                    text = formattedPower,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFC4B5FD),
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun PointyHexagonIcon(
    iconEmoji: String? = null,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    strokeWidth: Dp = 1.5.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.toPx()
            val height = size.toPx()
            val radius = (width / 2f) * 0.92f
            val cx = width / 2f
            val cy = height / 2f

            val path = Path().apply {
                for (i in 0 until 6) {
                    val angle = Math.toRadians((60 * i - 90).toDouble())
                    val x = cx + radius * cos(angle).toFloat()
                    val y = cy + radius * sin(angle).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }

            // Fill background with low alpha color tint
            drawPath(
                path = path,
                color = color.copy(alpha = 0.15f)
            )

            // Draw border stroke
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = strokeWidth.toPx())
            )
        }

        if (iconEmoji != null) {
            Text(
                text = iconEmoji,
                fontSize = (size.value * 0.42f).sp
            )
        }
    }
}
