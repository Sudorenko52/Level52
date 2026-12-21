package com.example.features.workspace

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector

object WorkspaceColors {
    val Bg = Color(0xFF05070B)
    val Surface = Color(0xFF0E121B)
    val SurfaceElevated = Color(0xFF141A26)
    val SurfaceMuted = Color(0xFF19202E)
    val Border = Color(0xFF212938)
    val NeonGreen = Color(0xFFA3E635)
    val NeonGreenDark = Color(0xFF65A30D)
    val Emerald = Color(0xFF22C55E)
    val Purple = Color(0xFFA855F7)
    val Cyan = Color(0xFF38BDF8)
    val Amber = Color(0xFFF59E0B)
    val Crimson = Color(0xFFEF4444)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
}

fun workspaceProjectIcon(iconName: String): ImageVector {
    return when (iconName.lowercase()) {
        "rocket" -> Icons.Default.RocketLaunch
        "bolt" -> Icons.Default.Bolt
        "cube" -> Icons.Default.ViewInAr
        "code" -> Icons.Default.Code
        "layers" -> Icons.Default.Layers
        "build" -> Icons.Default.Build
        "palette" -> Icons.Default.Palette
        "growth" -> Icons.Default.TrendingUp
        "star" -> Icons.Default.Star
        else -> Icons.Default.Folder
    }
}

val workspaceProjectIconOptions = listOf(
    "rocket" to "Rocket",
    "bolt" to "Bolt",
    "cube" to "Product",
    "code" to "Code",
    "layers" to "System",
    "growth" to "Growth",
    "build" to "Build",
    "palette" to "Design",
    "star" to "Core"
)

val workspaceAccentOptions = listOf(
    0xFFA3E635L, // Neon Lime Green
    0xFFA855F7L, // RPG Purple
    0xFF38BDF8L, // Cyber Cyan
    0xFF22C55EL, // Emerald
    0xFFF59E0BL, // Amber Gold
    0xFFEC4899L  // Neon Rose
)

@Composable
fun WorkspaceAtmosphericBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WorkspaceColors.Bg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Top-right neon green energy aura matching dark RPG command center
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        WorkspaceColors.NeonGreen.copy(alpha = 0.22f),
                        WorkspaceColors.Emerald.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.08f),
                    radius = size.width * 0.72f
                )
            )
            // Subtle top-left cool slate sheen
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        WorkspaceColors.Cyan.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.22f),
                    radius = size.width * 0.55f
                )
            )
            // Bottom portal glow & subtle obsidian ridge silhouette
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        WorkspaceColors.NeonGreen.copy(alpha = 0.14f),
                        WorkspaceColors.Emerald.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.96f),
                    radius = size.width * 0.75f
                )
            )
            val ridge = Path().apply {
                moveTo(0f, size.height)
                lineTo(0f, size.height * 0.90f)
                lineTo(size.width * 0.16f, size.height * 0.86f)
                lineTo(size.width * 0.32f, size.height * 0.91f)
                lineTo(size.width * 0.50f, size.height * 0.88f)
                lineTo(size.width * 0.70f, size.height * 0.915f)
                lineTo(size.width * 0.88f, size.height * 0.855f)
                lineTo(size.width, size.height * 0.89f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(path = ridge, color = Color(0xFF070A0F).copy(alpha = 0.82f))
        }
    }
}
