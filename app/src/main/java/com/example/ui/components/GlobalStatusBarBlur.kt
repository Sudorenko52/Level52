package com.example.ui.components

import androidx.compose.animation.core.EaseInOutQuad
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild

/**
 * Global Top Screen Blur & Gradient component.
 * Fixed at the very top of LevelUP under system status bar icons and above scrolling content:
 * - Edge-to-edge transparent status bar: background and content flow underneath smoothly.
 * - Delicately blurs the content passing underneath with a progressive downward fade.
 * - Gentle vertical gradient: dark at the very top under system icons for contrast,
 *   melting naturally into 100% transparent downwards.
 * - Height adapts dynamically to the status bar and cutout inset (~80-92dp).
 * - No harsh horizontal line, no solid black bar, seamless integration on all screens.
 */
@Composable
fun GlobalStatusBarBlur(
    hazeState: HazeState,
    modifier: Modifier = Modifier
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val cutoutTop = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
    val systemTop = maxOf(statusBarTop, cutoutTop)
    // Overall height: covers status bar plus smooth transition band (~84-96dp)
    val totalHeight: Dp = if (systemTop > 0.dp) systemTop + 48.dp else 84.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
    ) {
        // 1. Progressive frosted blur child: blurs scrolling content underneath
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeight)
                .hazeChild(
                    state = hazeState,
                    style = HazeDefaults.style(
                        backgroundColor = Color.Transparent,
                        tint = HazeTint(Color(0xFF090A0F).copy(alpha = 0.25f)),
                        blurRadius = 24.dp,
                        noiseFactor = 0f
                    )
                ) {
                    mask = Brush.verticalGradient(
                        0.00f to Color.White.copy(alpha = 0.95f),
                        0.30f to Color.White.copy(alpha = 0.75f),
                        0.55f to Color.White.copy(alpha = 0.45f),
                        0.75f to Color.White.copy(alpha = 0.20f),
                        0.90f to Color.White.copy(alpha = 0.05f),
                        1.00f to Color.Transparent
                    )
                    progressive = HazeProgressive.verticalGradient(
                        easing = EaseInOutQuad,
                        startIntensity = 1f,
                        endIntensity = 0f
                    )
                }
        )

        // 2. Vertical dark-to-transparent gradient: gives high contrast to white status bar icons
        // without any hard horizontal edge or solid black bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeight)
                .background(
                    Brush.verticalGradient(
                        0.00f to Color(0xFF090A0F).copy(alpha = 0.72f),
                        0.25f to Color(0xFF090A0F).copy(alpha = 0.50f),
                        0.50f to Color(0xFF090A0F).copy(alpha = 0.28f),
                        0.75f to Color(0xFF090A0F).copy(alpha = 0.10f),
                        0.90f to Color(0xFF090A0F).copy(alpha = 0.02f),
                        1.00f to Color.Transparent
                    )
                )
        )
    }
}
