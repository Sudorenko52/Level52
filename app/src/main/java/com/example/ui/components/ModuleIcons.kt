package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Custom 4-Point System Star (Diamond sparkle) with curved inward arcs.
 * Used for the central MODULES button and LevelUP system badges.
 */
@Composable
fun SparkleStarIcon(
    modifier: Modifier = Modifier,
    size: Dp = 26.dp,
    color: Color = Color(0xFFA78BFA),
    glowColor: Color = Color(0xFF8B5CF6)
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        // Draw 4-point diamond star path
        val path = Path().apply {
            moveTo(cx, 0f) // Top tip
            quadraticBezierTo(cx * 0.95f, cy * 0.95f, w, cy) // To right tip
            quadraticBezierTo(cx * 1.05f, cy * 0.95f, cx, h) // To bottom tip
            quadraticBezierTo(cx * 0.95f, cy * 1.05f, 0f, cy) // To left tip
            quadraticBezierTo(cx * 0.95f, cy * 0.95f, cx, 0f) // Back to top tip
            close()
        }

        // Draw glowing inner star
        drawPath(path = path, color = color, style = Fill)
    }
}

/**
 * 🍎 Nutrition Apple Icon
 */
@Composable
fun NutritionModuleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Apple body (Red/Crimson)
        val appleColor = Color(0xFFFF4365)
        val leafColor = Color(0xFF10B981)

        // Apple left & right lobes
        val applePath = Path().apply {
            moveTo(w * 0.5f, h * 0.28f)
            cubicTo(w * 0.40f, h * 0.18f, w * 0.12f, h * 0.22f, w * 0.12f, h * 0.52f)
            cubicTo(w * 0.12f, h * 0.78f, w * 0.35f, h * 0.94f, w * 0.5f, h * 0.88f)
            cubicTo(w * 0.65f, h * 0.94f, w * 0.88f, h * 0.78f, w * 0.88f, h * 0.52f)
            cubicTo(w * 0.88f, h * 0.22f, w * 0.60f, h * 0.18f, w * 0.5f, h * 0.28f)
            close()
        }
        drawPath(applePath, color = appleColor)

        // Highlight
        drawCircle(
            color = Color.White.copy(alpha = 0.25f),
            radius = w * 0.08f,
            center = Offset(w * 0.34f, h * 0.42f)
        )

        // Leaf
        val leafPath = Path().apply {
            moveTo(w * 0.5f, h * 0.22f)
            cubicTo(w * 0.55f, h * 0.08f, w * 0.72f, h * 0.06f, w * 0.76f, h * 0.14f)
            cubicTo(w * 0.70f, h * 0.24f, w * 0.58f, h * 0.24f, w * 0.5f, h * 0.22f)
            close()
        }
        drawPath(leafPath, color = leafColor)
    }
}

/**
 * 🏋️ Sport Dumbbell Icon
 */
@Composable
fun SportModuleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val barColor = Color(0xFF38BDF8)
        val plateColor = Color(0xFF0EA5E9)

        // Angled Barbell (45 degrees)
        drawContext.canvas.save()
        drawContext.canvas.rotate(45f, w / 2f, h / 2f)

        val cy = h / 2f

        // Center Bar
        drawRoundRect(
            color = barColor,
            topLeft = Offset(w * 0.18f, cy - h * 0.05f),
            size = Size(w * 0.64f, h * 0.10f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Left Plates
        drawRoundRect(
            color = plateColor,
            topLeft = Offset(w * 0.22f, cy - h * 0.24f),
            size = Size(w * 0.08f, h * 0.48f),
            cornerRadius = CornerRadius(5f, 5f)
        )
        drawRoundRect(
            color = barColor,
            topLeft = Offset(w * 0.12f, cy - h * 0.18f),
            size = Size(w * 0.08f, h * 0.36f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Right Plates
        drawRoundRect(
            color = plateColor,
            topLeft = Offset(w * 0.70f, cy - h * 0.24f),
            size = Size(w * 0.08f, h * 0.48f),
            cornerRadius = CornerRadius(5f, 5f)
        )
        drawRoundRect(
            color = barColor,
            topLeft = Offset(w * 0.80f, cy - h * 0.18f),
            size = Size(w * 0.08f, h * 0.36f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        drawContext.canvas.restore()
    }
}

/**
 * ❤️ Medical Heart + Cross Icon
 */
@Composable
fun MedicalModuleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val heartColor = Color(0xFFF43F5E)

        // Heart shape
        val heartPath = Path().apply {
            moveTo(w * 0.5f, h * 0.86f)
            cubicTo(w * 0.15f, h * 0.65f, w * 0.08f, h * 0.32f, w * 0.26f, h * 0.18f)
            cubicTo(w * 0.38f, h * 0.08f, w * 0.50f, h * 0.24f, w * 0.5f, h * 0.30f)
            cubicTo(w * 0.50f, h * 0.24f, w * 0.62f, h * 0.08f, w * 0.74f, h * 0.18f)
            cubicTo(w * 0.92f, h * 0.32f, w * 0.85f, h * 0.65f, w * 0.5f, h * 0.86f)
            close()
        }
        drawPath(heartPath, color = heartColor)

        // White Cross in center
        val crossColor = Color.White
        val cx = w * 0.5f
        val cy = h * 0.46f

        // Horizontal bar
        drawRoundRect(
            color = crossColor,
            topLeft = Offset(cx - w * 0.14f, cy - h * 0.045f),
            size = Size(w * 0.28f, h * 0.09f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        // Vertical bar
        drawRoundRect(
            color = crossColor,
            topLeft = Offset(cx - w * 0.045f, cy - h * 0.14f),
            size = Size(w * 0.09f, h * 0.28f),
            cornerRadius = CornerRadius(3f, 3f)
        )
    }
}

/**
 * 💰 Wealth Golden Wallet Icon
 */
@Composable
fun WealthModuleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val walletColor = Color(0xFFFBBF24)
        val walletDark = Color(0xFFD97706)
        val claspColor = Color(0xFFFEF3C7)

        // Wallet body
        drawRoundRect(
            color = walletColor,
            topLeft = Offset(w * 0.12f, h * 0.24f),
            size = Size(w * 0.76f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )

        // Flap / card slot line
        drawRoundRect(
            color = walletDark,
            topLeft = Offset(w * 0.12f, h * 0.24f),
            size = Size(w * 0.76f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )

        // Clasp tab on right side
        drawRoundRect(
            color = walletDark,
            topLeft = Offset(w * 0.62f, h * 0.44f),
            size = Size(w * 0.26f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        // Clasp metal button
        drawCircle(
            color = claspColor,
            radius = w * 0.04f,
            center = Offset(w * 0.76f, h * 0.54f)
        )
    }
}

/**
 * 🔒 Vault Safe Storage Icon
 */
@Composable
fun VaultModuleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Outer safe chest body
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF64748B), Color(0xFF334155))
            ),
            topLeft = Offset(w * 0.14f, h * 0.14f),
            size = Size(w * 0.72f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
        )

        // Inner safe door
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF1E293B), Color(0xFF0F172A))
            ),
            topLeft = Offset(w * 0.22f, h * 0.22f),
            size = Size(w * 0.56f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )

        // Safe dial wheel ring
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF38BDF8), Color(0xFF0284C7))
            ),
            radius = w * 0.14f,
            center = Offset(w * 0.50f, h * 0.50f)
        )

        // Center wheel notch
        drawCircle(
            color = Color(0xFF0F172A),
            radius = w * 0.06f,
            center = Offset(w * 0.50f, h * 0.50f)
        )

        // Lock dial indicator notch
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = Offset(w * 0.50f, h * 0.38f),
            end = Offset(w * 0.50f, h * 0.42f),
            strokeWidth = w * 0.03f
        )
    }
}

/**
 * 👤 Profile User Avatar Icon
 */
@Composable
fun ProfileModuleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val avatarColor = Color(0xFFA78BFA)

        // Head circle
        drawCircle(
            color = avatarColor,
            radius = w * 0.20f,
            center = Offset(w * 0.5f, h * 0.32f)
        )

        // Shoulders / Torso arc
        val torsoPath = Path().apply {
            moveTo(w * 0.18f, h * 0.84f)
            cubicTo(w * 0.18f, h * 0.60f, w * 0.34f, h * 0.56f, w * 0.5f, h * 0.56f)
            cubicTo(w * 0.66f, h * 0.56f, w * 0.82f, h * 0.60f, w * 0.82f, h * 0.84f)
            close()
        }
        drawPath(torsoPath, color = avatarColor)
    }
}

/**
 * 🎯 Focus Target / Bullseye Icon
 */
@Composable
fun FocusModuleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val focusColor = Color(0xFF818CF8)
        val cx = w * 0.5f
        val cy = h * 0.5f

        // Outer ring
        drawCircle(
            color = focusColor,
            radius = w * 0.38f,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.08f)
        )

        // Middle ring
        drawCircle(
            color = focusColor,
            radius = w * 0.22f,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.06f)
        )

        // Center dot
        drawCircle(
            color = focusColor,
            radius = w * 0.10f,
            center = Offset(cx, cy),
            style = Fill
        )
    }
}

/**
 * 🎁 Rewards Gift Box Icon
 */
@Composable
fun RewardsModuleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val boxColor = Color(0xFFFB7185)
        val ribbonColor = Color(0xFFFFD1D9)

        val cx = w * 0.5f

        // Lower Box Body
        drawRoundRect(
            color = boxColor,
            topLeft = Offset(w * 0.18f, h * 0.40f),
            size = Size(w * 0.64f, h * 0.46f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Box Lid
        drawRoundRect(
            color = boxColor,
            topLeft = Offset(w * 0.14f, h * 0.30f),
            size = Size(w * 0.72f, h * 0.14f),
            cornerRadius = CornerRadius(5f, 5f)
        )

        // Vertical Ribbon
        drawRect(
            color = ribbonColor,
            topLeft = Offset(cx - w * 0.05f, h * 0.30f),
            size = Size(w * 0.10f, h * 0.56f)
        )

        // Bow Loops on Top
        val bowPath = Path().apply {
            moveTo(cx, h * 0.30f)
            cubicTo(cx - w * 0.22f, h * 0.16f, cx - w * 0.22f, h * 0.06f, cx, h * 0.18f)
            cubicTo(cx + w * 0.22f, h * 0.06f, cx + w * 0.22f, h * 0.16f, cx, h * 0.30f)
            close()
        }
        drawPath(bowPath, color = ribbonColor)
    }
}

/**
 * ☠️ 7 Sins Skull Icon
 */
@Composable
fun SevenSinsModuleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val skullColor = Color(0xFFE2E8F0)
        val socketColor = Color(0xFF1E2034)

        // Skull Cranium (Upper dome)
        drawCircle(
            color = skullColor,
            radius = w * 0.34f,
            center = Offset(w * 0.5f, h * 0.40f)
        )

        // Skull Jaw (Lower block)
        drawRoundRect(
            color = skullColor,
            topLeft = Offset(w * 0.32f, h * 0.52f),
            size = Size(w * 0.36f, h * 0.32f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Eye Sockets
        drawCircle(
            color = socketColor,
            radius = w * 0.085f,
            center = Offset(w * 0.39f, h * 0.42f)
        )
        drawCircle(
            color = socketColor,
            radius = w * 0.085f,
            center = Offset(w * 0.61f, h * 0.42f)
        )

        // Nose (inverted triangle)
        val nosePath = Path().apply {
            moveTo(w * 0.50f, h * 0.49f)
            lineTo(w * 0.46f, h * 0.56f)
            lineTo(w * 0.54f, h * 0.56f)
            close()
        }
        drawPath(nosePath, color = socketColor)

        // Teeth vertical slits
        val teethY = h * 0.72f
        val teethH = h * 0.09f
        val teethW = w * 0.035f
        drawRect(color = socketColor, topLeft = Offset(w * 0.41f, teethY), size = Size(teethW, teethH))
        drawRect(color = socketColor, topLeft = Offset(w * 0.485f, teethY), size = Size(teethW, teethH))
        drawRect(color = socketColor, topLeft = Offset(w * 0.56f, teethY), size = Size(teethW, teethH))
    }
}

/**
 * 🔥 Streaks Fire Flame Icon with glowing inner flame
 */
@Composable
fun StreaksModuleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    primaryColor: Color = Color(0xFFFF6D00),
    accentColor: Color = Color(0xFFFFD54F)
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Outer Flame
        val outerFlame = Path().apply {
            moveTo(w * 0.50f, h * 0.05f) // Tip
            cubicTo(
                w * 0.65f, h * 0.20f,
                w * 0.88f, h * 0.45f,
                w * 0.88f, h * 0.68f
            )
            cubicTo(
                w * 0.88f, h * 0.88f,
                w * 0.72f, h * 0.96f,
                w * 0.50f, h * 0.96f
            )
            cubicTo(
                w * 0.28f, h * 0.96f,
                w * 0.12f, h * 0.88f,
                w * 0.12f, h * 0.68f
            )
            cubicTo(
                w * 0.12f, h * 0.50f,
                w * 0.25f, h * 0.35f,
                w * 0.38f, h * 0.22f
            )
            cubicTo(
                w * 0.38f, h * 0.38f,
                w * 0.45f, h * 0.44f,
                w * 0.48f, h * 0.35f
            )
            cubicTo(
                w * 0.49f, h * 0.25f,
                w * 0.46f, h * 0.15f,
                w * 0.50f, h * 0.05f
            )
            close()
        }

        drawPath(
            path = outerFlame,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFF9E80),
                    primaryColor,
                    Color(0xFFDD2C00)
                )
            )
        )

        // Inner glowing core flame
        val innerFlame = Path().apply {
            moveTo(w * 0.50f, h * 0.45f)
            cubicTo(
                w * 0.60f, h * 0.56f,
                w * 0.72f, h * 0.68f,
                w * 0.70f, h * 0.80f
            )
            cubicTo(
                w * 0.68f, h * 0.92f,
                w * 0.58f, h * 0.95f,
                w * 0.50f, h * 0.95f
            )
            cubicTo(
                w * 0.42f, h * 0.95f,
                w * 0.32f, h * 0.92f,
                w * 0.30f, h * 0.80f
            )
            cubicTo(
                w * 0.28f, h * 0.68f,
                w * 0.42f, h * 0.58f,
                w * 0.50f, h * 0.45f
            )
            close()
        }

        drawPath(
            path = innerFlame,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFF9C4),
                    accentColor,
                    Color(0xFFFF9100)
                )
            )
        )
    }
}

/**
 * 🏆 Challenges Glowing Trophy / Crest Icon
 */
@Composable
fun ChallengesModuleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cupBrush = Brush.verticalGradient(
            listOf(Color(0xFF00E5FF), Color(0xFF8D6EFD))
        )
        val goldAccent = Color(0xFFFBBF24)

        // Left & Right trophy handles
        drawArc(
            color = Color(0xFF00E5FF),
            startAngle = 90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.10f, h * 0.22f),
            size = Size(w * 0.24f, h * 0.28f),
            style = Stroke(width = w * 0.065f)
        )
        drawArc(
            color = Color(0xFF00E5FF),
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.66f, h * 0.22f),
            size = Size(w * 0.24f, h * 0.28f),
            style = Stroke(width = w * 0.065f)
        )

        // Trophy Cup Body
        val cupPath = Path().apply {
            moveTo(w * 0.22f, h * 0.16f)
            lineTo(w * 0.78f, h * 0.16f)
            cubicTo(w * 0.78f, h * 0.50f, w * 0.65f, h * 0.62f, w * 0.50f, h * 0.64f)
            cubicTo(w * 0.35f, h * 0.62f, w * 0.22f, h * 0.50f, w * 0.22f, h * 0.16f)
            close()
        }
        drawPath(cupPath, brush = cupBrush)

        // Trophy Stem
        drawRoundRect(
            color = Color(0xFF8D6EFD),
            topLeft = Offset(w * 0.44f, h * 0.62f),
            size = Size(w * 0.12f, h * 0.16f),
            cornerRadius = CornerRadius(3f, 3f)
        )

        // Base pedestal
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF8D6EFD), Color(0xFF00E5FF))),
            topLeft = Offset(w * 0.28f, h * 0.76f),
            size = Size(w * 0.44f, h * 0.11f),
            cornerRadius = CornerRadius(5f, 5f)
        )

        // Center Star emblem inside cup
        val cx = w * 0.50f
        val cy = h * 0.36f
        val r = w * 0.11f
        val star = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r * 0.32f, cy - r * 0.32f)
            lineTo(cx + r, cy)
            lineTo(cx + r * 0.32f, cy + r * 0.32f)
            lineTo(cx, cy + r)
            lineTo(cx - r * 0.32f, cy + r * 0.32f)
            lineTo(cx - r, cy)
            lineTo(cx - r * 0.32f, cy - r * 0.32f)
            close()
        }
        drawPath(star, color = goldAccent)
    }
}


