package com.example.features.character

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.AttributeActivities
import com.example.models.AttributeType
import com.example.models.CharacterAttributeState
import com.example.models.IncreaseActivity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttributeDetailScreen(
    state: CharacterAttributeState,
    onBack: () -> Unit,
    onRecordActivity: (type: AttributeType, primaryXp: Int, secondaryXp: Int, activityName: String) -> Unit,
    levelUpMessage: String? = null,
    onDismissLevelUp: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    var xpGainNotice by remember { mutableStateOf<String?>(null) }

    val animatedProgress = remember { Animatable(state.progressFraction) }

    LaunchedEffect(state.progressFraction) {
        animatedProgress.animateTo(
            targetValue = state.progressFraction,
            animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
        )
    }

    Scaffold(
        containerColor = Color(0xFF090A0F),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.displayCutout,
                title = {
                    Text(
                        text = state.type.displayName,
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
                    IconButton(onClick = {}) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFF161726), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreHoriz,
                                contentDescription = "Options",
                                tint = Color(0xFF9CA3AF),
                                modifier = Modifier.size(20.dp)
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
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Top Header Card
                item {
                    AttributeHeaderCard(
                        state = state,
                        animatedProgress = animatedProgress.value
                    )
                }

                // Description
                item {
                    Text(
                        text = state.type.description,
                        color = Color(0xFF9CA3AF),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                // HOW TO INCREASE Section
                item {
                    val activities = AttributeActivities.getActivitiesFor(state.type)
                    HowToIncreaseSection(
                        activities = activities,
                        color = state.color,
                        onActivityClick = { act ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            xpGainNotice = "+${act.primaryXpGain} XP to ${state.type.displayName}!"
                            onRecordActivity(state.type, act.primaryXpGain, act.secondaryXpGain, act.title)
                        }
                    )
                }

                // PROGRESS Section
                item {
                    ProgressSummarySection(state = state)
                }

                item {
                    Spacer(modifier = Modifier.height(110.dp))
                }
            }

            // XP Gain Toast Float
            AnimatedVisibility(
                visible = xpGainNotice != null,
                enter = fadeIn() + slideInVertically { -it },
                exit = fadeOut() + slideOutVertically { -it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 80.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = state.color.copy(alpha = 0.95f),
                    shadowElevation = 8.dp
                ) {
                    Text(
                        text = xpGainNotice ?: "",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                LaunchedEffect(xpGainNotice) {
                    if (xpGainNotice != null) {
                        kotlinx.coroutines.delay(2000)
                        xpGainNotice = null
                    }
                }
            }

            // Level Up Celebration Toast
            AnimatedVisibility(
                visible = levelUpMessage != null,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut(),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF131424),
                    border = BorderStroke(2.dp, state.color),
                    shadowElevation = 16.dp
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "🎉 LEVEL UP!",
                            color = state.color,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )

                        Text(
                            text = levelUpMessage ?: "",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Button(
                            onClick = onDismissLevelUp,
                            colors = ButtonDefaults.buttonColors(containerColor = state.color),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("AWESOME", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttributeHeaderCard(
    state: CharacterAttributeState,
    animatedProgress: Float
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF12131F),
        border = BorderStroke(1.dp, Color(0xFF1D1F30)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Large Hexagon
                PointyHexagonIcon(
                    iconEmoji = state.type.primaryIconEmoji,
                    color = state.color,
                    size = 64.dp,
                    strokeWidth = 2.5.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Level ${state.level}",
                        color = state.color,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        text = "${state.currentXp} / ${state.maxXp} XP",
                        color = Color(0xFF9CA3AF),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Big Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF1C1D2D))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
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
    }
}

@Composable
private fun HowToIncreaseSection(
    activities: List<IncreaseActivity>,
    color: Color,
    onActivityClick: (IncreaseActivity) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "HOW TO INCREASE",
            color = Color(0xFF9CA3AF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(start = 4.dp)
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF12131F),
            border = BorderStroke(1.dp, Color(0xFF1D1F30))
        ) {
            Column {
                activities.forEachIndexed { index, activity ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onActivityClick(activity) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = activity.emoji,
                            fontSize = 18.sp
                        )

                        Text(
                            text = activity.title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )

                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = "Increase",
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (index < activities.size - 1) {
                        HorizontalDivider(
                            color = Color(0xFF1D1F30),
                            thickness = 1.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressSummarySection(
    state: CharacterAttributeState
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "PROGRESS",
            color = Color(0xFF9CA3AF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(start = 4.dp)
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF12131F),
            border = BorderStroke(1.dp, Color(0xFF1D1F30))
        ) {
            Column {
                ProgressRow(
                    label = "Today",
                    value = "+${state.todayXp} XP",
                    valueColor = state.color
                )
                HorizontalDivider(color = Color(0xFF1D1F30))

                ProgressRow(
                    label = "This Week",
                    value = "+${state.weekXp} XP",
                    valueColor = state.color
                )
                HorizontalDivider(color = Color(0xFF1D1F30))

                ProgressRow(
                    label = "All Time",
                    value = "${state.allTimeXp} XP",
                    valueColor = Color.White
                )
                HorizontalDivider(color = Color(0xFF1D1F30))

                ProgressRow(
                    label = "Next Level",
                    value = "${state.xpNeededForNextLevel} XP needed",
                    valueColor = Color(0xFF9CA3AF)
                )
            }
        }
    }
}

@Composable
private fun ProgressRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color(0xFF9CA3AF),
            fontSize = 14.sp
        )

        Text(
            text = value,
            color = valueColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
