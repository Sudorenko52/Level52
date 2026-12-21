package com.example.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.localization.LocalStrings
import com.example.ui.components.SparkleStarIcon
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeTint
import kotlinx.coroutines.launch

@Composable
fun BottomBar(
    navController: NavController,
    onOpenModules: () -> Unit,
    modifier: Modifier = Modifier,
    isModulesOpen: Boolean = false,
    hazeState: HazeState? = null
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME
    val s = LocalStrings.current

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // 1. Smooth Frosted Backdrop Gradient Wash
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.30f to Color(0xFF090A0F).copy(alpha = 0.60f),
                        0.60f to Color(0xFF090A0F).copy(alpha = 0.90f),
                        1.0f to Color(0xFF090A0F)
                    )
                )
        )

        // 2. Main Navigation Bar Container
        val pillShape = RoundedCornerShape(36.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Main Glass Pill Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = pillShape,
                        spotColor = Color(0xFF8B5CF6).copy(alpha = 0.20f),
                        ambientColor = Color.Black.copy(alpha = 0.50f)
                    )
                    .then(
                        if (hazeState != null) {
                            Modifier.hazeChild(
                                state = hazeState,
                                shape = pillShape,
                                style = HazeDefaults.style(
                                    backgroundColor = Color(0xFF101222).copy(alpha = 0.88f),
                                    tint = HazeTint(Color(0xFF131526).copy(alpha = 0.90f)),
                                    blurRadius = 24.dp,
                                    noiseFactor = 0f
                                )
                            )
                        } else {
                            Modifier.background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF1A1C30).copy(alpha = 0.92f),
                                        Color(0xFF0E101E).copy(alpha = 0.96f)
                                    )
                                ),
                                shape = pillShape
                            )
                        }
                    )
                    .border(
                        border = BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.18f),
                                    Color(0xFFA78BFA).copy(alpha = 0.18f),
                                    Color(0xFF6366F1).copy(alpha = 0.10f),
                                    Color(0xFF1E2038).copy(alpha = 0.14f)
                                )
                            )
                        ),
                        shape = pillShape
                    )
                    .clip(pillShape)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Tab 1: Home
                    NavItem(
                        modifier = Modifier.weight(1f),
                        route = Routes.HOME,
                        label = s.navHome,
                        icon = Icons.Default.Home,
                        isSelected = currentRoute == Routes.HOME && !isModulesOpen,
                        onClick = {
                            if (currentRoute != Routes.HOME) {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )

                    // Left Tab 2: Tasks
                    NavItem(
                        modifier = Modifier.weight(1f),
                        route = Routes.TASKS,
                        label = s.navTasks,
                        icon = Icons.Default.AssignmentTurnedIn,
                        isSelected = currentRoute == Routes.TASKS && !isModulesOpen,
                        onClick = {
                            if (currentRoute != Routes.TASKS) {
                                navController.navigate(Routes.TASKS) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )

                    // Middle spacer for protruding center button
                    Spacer(modifier = Modifier.width(52.dp))

                    // Right Tab 1: Quests
                    NavItem(
                        modifier = Modifier.weight(1f),
                        route = Routes.QUESTS,
                        label = s.navQuests,
                        icon = Icons.Default.Adjust,
                        isSelected = currentRoute == Routes.QUESTS && !isModulesOpen,
                        onClick = {
                            if (currentRoute != Routes.QUESTS) {
                                navController.navigate(Routes.QUESTS) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )

                    // Right Tab 2: Progress
                    NavItem(
                        modifier = Modifier.weight(1f),
                        route = Routes.PROGRESS,
                        label = s.navProgress,
                        icon = Icons.Default.BarChart,
                        isSelected = currentRoute == Routes.PROGRESS && !isModulesOpen,
                        onClick = {
                            if (currentRoute != Routes.PROGRESS) {
                                navController.navigate(Routes.PROGRESS) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }

            // 3. Protruding Central MODULES Button
            CentralModulesButton(
                onClick = onOpenModules,
                isOpen = isModulesOpen,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-10).dp)
            )
        }
    }
}

@Composable
private fun NavItem(
    route: String,
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = Color(0xFFA78BFA)
    val inactiveColor = Color(0xFF8E95A5)

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .testTag("nav_tab_$route"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) activeColor else inactiveColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                color = if (isSelected) activeColor else inactiveColor,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(3.dp))
            // Active dot / indicator line
            Box(
                modifier = Modifier
                    .width(18.dp)
                    .height(2.5.dp)
                    .background(
                        color = if (isSelected) activeColor else Color.Transparent,
                        shape = RoundedCornerShape(1.5.dp)
                    )
            )
        }
    }
}

@Composable
private fun CentralModulesButton(
    onClick: () -> Unit,
    isOpen: Boolean,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = remember { Animatable(1f) }
    val glowAnim = remember { Animatable(0.45f) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            scale.animateTo(0.90f, animationSpec = tween(50))
            glowAnim.animateTo(0.90f, animationSpec = tween(50))
        } else {
            scale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            glowAnim.animateTo(if (isOpen) 0.85f else 0.45f, animationSpec = tween(150))
        }
    }

    LaunchedEffect(isOpen) {
        glowAnim.animateTo(if (isOpen) 0.85f else 0.45f, animationSpec = tween(200))
    }

    val buttonSize = 50.dp

    Box(
        modifier = modifier
            .size(buttonSize)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .shadow(
                elevation = if (isOpen || isPressed) 16.dp else 10.dp,
                shape = CircleShape,
                spotColor = Color(0xFF8B5CF6).copy(alpha = glowAnim.value),
                ambientColor = Color(0xFF6D28D9).copy(alpha = 0.55f)
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3B2D78),
                        Color(0xFF241C52),
                        Color(0xFF13112E)
                    )
                ),
                shape = CircleShape
            )
            .border(
                border = BorderStroke(
                    width = 1.5.dp,
                    brush = Brush.verticalGradient(
                        colors = if (isOpen || isPressed) {
                            listOf(Color(0xFFD8B4FE), Color(0xFFA78BFA), Color(0xFF7C3AED))
                        } else {
                            listOf(Color(0xFFA78BFA).copy(alpha = 0.85f), Color(0xFF6D28D9).copy(alpha = 0.65f))
                        }
                    )
                ),
                shape = CircleShape
            )
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("nav_modules_button"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle ambient inner halo
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF8B5CF6).copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // 4-Point System Sparkle Star
        SparkleStarIcon(
            size = 24.dp,
            color = if (isOpen || isPressed) Color(0xFFF3E8FF) else Color(0xFFD8B4FE),
            glowColor = Color(0xFF8B5CF6)
        )
    }
}
