package com.example.shared.components.bottomsheet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.LocalStrings
import com.example.ui.components.*
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild
import kotlinx.coroutines.launch

enum class LevelUpModule {
    NUTRITION,
    SPORT,
    MEDICAL,
    WEALTH,
    STREAKS,
    PROFILE,
    FOCUS,
    REWARDS,
    SEVEN_SINS,
    VAULT,
    CHALLENGES
}

@Composable
fun ModulesMenuBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    onSelectModule: (LevelUpModule) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    val s = LocalStrings.current
    var totalDragY by remember { mutableFloatStateOf(0f) }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(180)) + slideInVertically(
            initialOffsetY = { it },
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
        ),
        exit = fadeOut(animationSpec = tween(150)) + slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(180, easing = FastOutSlowInEasing)
        ),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("modules_menu_overlay"),
            contentAlignment = Alignment.BottomCenter
        ) {
            // 1. Scrim Backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )

            // 2. Bottom Sheet Container
            val sheetShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { totalDragY = 0f },
                            onDragEnd = {
                                if (totalDragY > 120f) {
                                    onDismiss()
                                }
                                totalDragY = 0f
                            },
                            onDragCancel = { totalDragY = 0f },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                totalDragY += dragAmount
                                if (totalDragY > 180f) {
                                    onDismiss()
                                }
                            }
                        )
                    }
                    .shadow(
                        elevation = 28.dp,
                        shape = sheetShape,
                        spotColor = Color(0xFF8B5CF6).copy(alpha = 0.25f),
                        ambientColor = Color.Black
                    )
                    .then(
                        if (hazeState != null) {
                            Modifier.hazeChild(
                                state = hazeState,
                                shape = sheetShape,
                                style = HazeDefaults.style(
                                    backgroundColor = Color(0xFF0F101A).copy(alpha = 0.94f),
                                    tint = HazeTint(Color(0xFF131524).copy(alpha = 0.92f)),
                                    blurRadius = 24.dp
                                )
                            )
                        } else {
                            Modifier.background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF131524),
                                        Color(0xFF0C0D16)
                                    )
                                ),
                                shape = sheetShape
                            )
                        }
                    )
                    .border(
                        border = BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.16f),
                                    Color(0xFF8B5CF6).copy(alpha = 0.22f),
                                    Color(0xFF1E2038).copy(alpha = 0.12f)
                                )
                            )
                        ),
                        shape = sheetShape
                    )
                    .clip(sheetShape)
                    .navigationBarsPadding()
                    .padding(top = 12.dp, start = 18.dp, end = 18.dp, bottom = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Drag Indicator
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(4.dp)
                            .background(
                                color = Color(0xFF383B56),
                                shape = RoundedCornerShape(2.dp)
                            )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Header: "Modules" title and 'X' close button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.modules,
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp
                        )

                        // Circular Close 'X' button
                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = Color(0xFF1E2034),
                            border = BorderStroke(1.dp, Color(0xFF2C2F4D)),
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("modules_menu_close_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close Modules",
                                    tint = Color(0xFFB4B9C8),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Grid of Modules
                    // Row 1: Nutrition, Sport, Medical
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ModuleGridItem(
                            modifier = Modifier.weight(1f),
                            title = s.moduleNutrition,
                            icon = { NutritionModuleIcon(size = 28.dp) },
                            glowColor = Color(0xFFFF4365),
                            testTag = "module_nutrition",
                            onClick = { onSelectModule(LevelUpModule.NUTRITION) }
                        )
                        ModuleGridItem(
                            modifier = Modifier.weight(1f),
                            title = s.moduleSport,
                            icon = { SportModuleIcon(size = 28.dp) },
                            glowColor = Color(0xFF38BDF8),
                            testTag = "module_sport",
                            onClick = { onSelectModule(LevelUpModule.SPORT) }
                        )
                        ModuleGridItem(
                            modifier = Modifier.weight(1f),
                            title = s.moduleMedical,
                            icon = { MedicalModuleIcon(size = 28.dp) },
                            glowColor = Color(0xFFF43F5E),
                            testTag = "module_medical",
                            onClick = { onSelectModule(LevelUpModule.MEDICAL) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Row 2: Streaks, 7 Sins, Wealth
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ModuleGridItem(
                            modifier = Modifier.weight(1f),
                            title = s.moduleStreaks,
                            icon = { StreaksModuleIcon(size = 28.dp) },
                            glowColor = Color(0xFFFF6D00),
                            testTag = "module_streaks",
                            onClick = { onSelectModule(LevelUpModule.STREAKS) }
                        )
                        ModuleGridItem(
                            modifier = Modifier.weight(1f),
                            title = s.moduleSevenSins,
                            icon = { SevenSinsModuleIcon(size = 28.dp) },
                            glowColor = Color(0xFFCBD5E1),
                            testTag = "module_seven_sins",
                            onClick = { onSelectModule(LevelUpModule.SEVEN_SINS) }
                        )
                        ModuleGridItem(
                            modifier = Modifier.weight(1f),
                            title = s.wealth,
                            icon = { WealthModuleIcon(size = 28.dp) },
                            glowColor = Color(0xFFFBBF24),
                            testTag = "module_wealth",
                            onClick = { onSelectModule(LevelUpModule.WEALTH) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Row 3: Vault, Challenges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ModuleGridItem(
                            modifier = Modifier.weight(1f),
                            title = s.vault,
                            icon = { VaultModuleIcon(size = 28.dp) },
                            glowColor = Color(0xFF38BDF8),
                            testTag = "module_vault",
                            onClick = { onSelectModule(LevelUpModule.VAULT) }
                        )
                        val currentLang by com.example.localization.LanguageManager.currentLanguage.collectAsState()
                        ModuleGridItem(
                            modifier = Modifier.weight(1f),
                            title = com.example.localization.ChallengeStrings.screenTitle(currentLang),
                            icon = { ChallengesModuleIcon(size = 28.dp) },
                            glowColor = Color(0xFF00E5FF),
                            testTag = "module_challenges",
                            onClick = { onSelectModule(LevelUpModule.CHALLENGES) }
                        )
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleGridItem(
    title: String,
    icon: @Composable () -> Unit,
    glowColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val coroutineScope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            scale.animateTo(0.92f, animationSpec = tween(60))
        } else {
            scale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .aspectRatio(1.15f)
            .testTag(testTag)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .shadow(
                elevation = if (isPressed) 10.dp else 2.dp,
                shape = shape,
                spotColor = glowColor.copy(alpha = if (isPressed) 0.35f else 0.12f)
            )
            .background(
                color = if (isPressed) Color(0xFF202338) else Color(0xFF161828),
                shape = shape
            )
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isPressed) glowColor.copy(alpha = 0.55f) else Color(0xFF262940)
                ),
                shape = shape
            )
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 12.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier.size(34.dp),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                color = if (isPressed) Color.White else Color(0xFFD1D5DB),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
