package com.example.features.nutrition

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.database.MealEntryEntity
import java.io.File
import java.util.UUID

// Modern RPG Neon Palette for Nutrition
val NutritionBgColor = Color(0xFF07060F)
val NutritionCardBg = Color(0xFF131126)
val NutritionCardBorder = Color(0xFF261F44)
val NutritionPurplePrimary = Color(0xFF8B5CF6)
val NutritionPurpleDark = Color(0xFF6D28D9)
val NutritionPurpleBright = Color(0xFFA855F7)
val NutritionPurpleNeon = Color(0xFFC084FC)
val NutritionTextWhite = Color.White
val NutritionTextMuted = Color(0xFF94A3B8)
val NutritionTextSubtle = Color(0xFF64748B)

fun saveMealPhotoToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val dir = File(context.filesDir, "meal_photos").apply { if (!exists()) mkdirs() }
        val file = File(dir, "meal_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        file.absolutePath
    } catch (e: Exception) {
        null
    }
}

@Composable
fun MealPhotoThumbnail(
    photoUri: String?,
    iconKey: String = "food",
    size: Dp = 58.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF141226))
            .border(1.dp, Color(0xFF2E264E), RoundedCornerShape(12.dp))
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = "Meal Photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Neutral placeholder as requested:
            // ┌──────────┐
            // │    +     │
            // │  Photo   │
            // └──────────┘
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AddAPhoto,
                    contentDescription = "Add Photo",
                    tint = NutritionPurpleNeon.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Photo",
                    color = NutritionTextMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun NutritionAppleIcon(
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Outer purple glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF9333EA).copy(alpha = 0.5f),
                        Color(0xFF7C3AED).copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.55f),
                    radius = w * 0.65f
                )
            )

            // Apple Body Gradient
            val appleBrush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFD8B4FE),
                    Color(0xFFA855F7),
                    Color(0xFF7C3AED),
                    Color(0xFF581C87)
                )
            )

            // Left lobe
            drawCircle(
                brush = appleBrush,
                radius = w * 0.32f,
                center = Offset(w * 0.38f, h * 0.58f)
            )
            // Right lobe
            drawCircle(
                brush = appleBrush,
                radius = w * 0.32f,
                center = Offset(w * 0.62f, h * 0.58f)
            )
            // Lower center blend
            drawCircle(
                brush = appleBrush,
                radius = w * 0.28f,
                center = Offset(w * 0.5f, h * 0.66f)
            )

            // Leaf at top right
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF34D399), Color(0xFF059669))
                ),
                topLeft = Offset(w * 0.48f, h * 0.12f),
                size = Size(w * 0.26f, h * 0.18f)
            )

            // Stem
            drawLine(
                color = Color(0xFFE9D5FF),
                start = Offset(w * 0.5f, h * 0.36f),
                end = Offset(w * 0.46f, h * 0.20f),
                strokeWidth = w * 0.06f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun MealThumbnail(
    iconKey: String,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF141226))
            .border(1.dp, Color(0xFF2E264E), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f

            when (iconKey.lowercase()) {
                "breakfast", "oats" -> {
                    // Oatmeal Bowl: light ivory rim plate with banana slices and blueberries
                    // Outer plate/bowl
                    drawCircle(
                        color = Color(0xFFCBD5E1),
                        radius = w * 0.45f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFFF1F5F9),
                        radius = w * 0.40f,
                        center = Offset(cx, cy)
                    )
                    // Oatmeal porridge base
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFFFDE68A), Color(0xFFD97706)),
                            center = Offset(cx, cy),
                            radius = w * 0.36f
                        ),
                        radius = w * 0.36f,
                        center = Offset(cx, cy)
                    )
                    // Banana slices (fan of pale yellow discs with center core)
                    val bananaCenters = listOf(
                        Offset(cx - w * 0.18f, cy - h * 0.08f),
                        Offset(cx - w * 0.08f, cy + h * 0.12f),
                        Offset(cx + w * 0.05f, cy + h * 0.18f)
                    )
                    bananaCenters.forEach { bc ->
                        drawCircle(color = Color(0xFFFEF9C3), radius = w * 0.10f, center = bc)
                        drawCircle(color = Color(0xFFCA8A04), radius = w * 0.02f, center = bc)
                    }
                    // Blueberries (deep violet-blue dots with light reflection)
                    val berryCenters = listOf(
                        Offset(cx + w * 0.16f, cy - h * 0.14f),
                        Offset(cx + w * 0.22f, cy - h * 0.02f),
                        Offset(cx + w * 0.12f, cy + h * 0.04f),
                        Offset(cx - w * 0.04f, cy - h * 0.18f)
                    )
                    berryCenters.forEach { bc ->
                        drawCircle(color = Color(0xFF1E1B4B), radius = w * 0.07f, center = bc)
                        drawCircle(color = Color(0xFF818CF8), radius = w * 0.02f, center = Offset(bc.x - w * 0.02f, bc.y - h * 0.02f))
                    }
                }
                "chicken", "lunch", "meat" -> {
                    // Dark plate with grilled chicken cutlet, fluffy rice, and greens
                    drawCircle(
                        color = Color(0xFF1F2937),
                        radius = w * 0.45f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFF111827),
                        radius = w * 0.40f,
                        center = Offset(cx, cy)
                    )
                    // White rice mound (top right)
                    drawOval(
                        brush = Brush.radialGradient(
                            listOf(Color.White, Color(0xFFE2E8F0)),
                            center = Offset(cx + w * 0.14f, cy - h * 0.12f),
                            radius = w * 0.22f
                        ),
                        topLeft = Offset(cx - w * 0.04f, cy - h * 0.30f),
                        size = Size(w * 0.40f, h * 0.36f)
                    )
                    // Grilled chicken breast (left side) with diagonal grill marks
                    drawOval(
                        brush = Brush.linearGradient(
                            listOf(Color(0xFFD97706), Color(0xFF92400E)),
                            start = Offset(cx - w * 0.32f, cy - h * 0.16f),
                            end = Offset(cx + w * 0.06f, cy + h * 0.24f)
                        ),
                        topLeft = Offset(cx - w * 0.34f, cy - h * 0.20f),
                        size = Size(w * 0.42f, h * 0.46f)
                    )
                    // Grill lines
                    for (i in -1..2) {
                        drawLine(
                            color = Color(0xFF451A03),
                            start = Offset(cx - w * 0.28f + i * w * 0.08f, cy - h * 0.12f + i * h * 0.08f),
                            end = Offset(cx - w * 0.12f + i * w * 0.08f, cy + h * 0.06f + i * h * 0.08f),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    // Green broccoli/veggies (bottom right)
                    val veggieDots = listOf(
                        Offset(cx + w * 0.12f, cy + h * 0.16f),
                        Offset(cx + w * 0.22f, cy + h * 0.14f),
                        Offset(cx + w * 0.16f, cy + h * 0.24f)
                    )
                    veggieDots.forEach { vd ->
                        drawCircle(color = Color(0xFF15803D), radius = w * 0.07f, center = vd)
                        drawCircle(color = Color(0xFF4ADE80), radius = w * 0.03f, center = vd)
                    }
                }
                "dinner", "salad", "veggies" -> {
                    // Dark bowl with bulgur/salad, cherry tomatoes, and mozzarella pearls
                    drawCircle(
                        color = Color(0xFF18181B),
                        radius = w * 0.45f,
                        center = Offset(cx, cy)
                    )
                    // Fresh greens base
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFF16A34A), Color(0xFF065F46)),
                            center = Offset(cx, cy),
                            radius = w * 0.38f
                        ),
                        radius = w * 0.38f,
                        center = Offset(cx, cy)
                    )
                    // Cherry tomatoes (red spheres)
                    val tomCenters = listOf(
                        Offset(cx - w * 0.16f, cy - h * 0.14f),
                        Offset(cx + w * 0.14f, cy - h * 0.16f),
                        Offset(cx - w * 0.08f, cy + h * 0.18f),
                        Offset(cx + w * 0.20f, cy + h * 0.10f)
                    )
                    tomCenters.forEach { tc ->
                        drawCircle(color = Color(0xFFDC2626), radius = w * 0.08f, center = tc)
                        drawCircle(color = Color(0xFFFCA5A5), radius = w * 0.02f, center = Offset(tc.x - w * 0.02f, tc.y - h * 0.02f))
                    }
                    // Mozzarella balls (creamy white)
                    val mozCenters = listOf(
                        Offset(cx + w * 0.02f, cy - h * 0.06f),
                        Offset(cx - w * 0.20f, cy + h * 0.06f),
                        Offset(cx + w * 0.10f, cy + h * 0.20f)
                    )
                    mozCenters.forEach { mc ->
                        drawCircle(color = Color.White, radius = w * 0.07f, center = mc)
                        drawCircle(color = Color(0xFFE2E8F0), radius = w * 0.04f, center = Offset(mc.x + w * 0.01f, mc.y + h * 0.01f))
                    }
                }
                "snacks", "nuts" -> {
                    // Dark bowl with roasted almonds and chocolate/protein bites
                    drawCircle(
                        color = Color(0xFF18181B),
                        radius = w * 0.45f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFF27272A),
                        radius = w * 0.40f,
                        center = Offset(cx, cy)
                    )
                    // Almonds (golden brown ovals)
                    val almonds = listOf(
                        Triple(Offset(cx - w * 0.12f, cy - h * 0.12f), 30f, Color(0xFFB45309)),
                        Triple(Offset(cx + w * 0.14f, cy - h * 0.08f), -20f, Color(0xFF92400E)),
                        Triple(Offset(cx - w * 0.08f, cy + h * 0.14f), 45f, Color(0xFFB45309)),
                        Triple(Offset(cx + w * 0.10f, cy + h * 0.16f), -40f, Color(0xFF78350F))
                    )
                    almonds.forEach { (pos, _, color) ->
                        drawOval(
                            color = color,
                            topLeft = Offset(pos.x - w * 0.09f, pos.y - h * 0.06f),
                            size = Size(w * 0.18f, h * 0.12f)
                        )
                    }
                    // Round hazelnuts/protein drops
                    val hazel = listOf(
                        Offset(cx, cy - h * 0.02f),
                        Offset(cx - w * 0.18f, cy + h * 0.02f),
                        Offset(cx + w * 0.20f, cy + h * 0.06f),
                        Offset(cx + w * 0.02f, cy + h * 0.14f)
                    )
                    hazel.forEach { hz ->
                        drawCircle(color = Color(0xFFD97706), radius = w * 0.06f, center = hz)
                        drawCircle(color = Color(0xFF451A03), radius = w * 0.03f, center = hz)
                    }
                }
                else -> {
                    // Default elegant dish with soft glowing gradient
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFF3B2D64), Color(0xFF1E1738)),
                            center = Offset(cx, cy),
                            radius = w * 0.45f
                        ),
                        radius = w * 0.42f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFFA855F7).copy(alpha = 0.6f),
                        radius = w * 0.14f,
                        center = Offset(cx, cy)
                    )
                }
            }
        }
    }
}

@Composable
fun CircularCalorieRing(
    progress: Float,
    calories: Int,
    calorieGoal: Int,
    modifier: Modifier = Modifier,
    ringSize: Dp = 92.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800),
        label = "CalorieRingProgress"
    )

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 7.dp.toPx()
            val radius = (this.size.minDimension - strokeWidth) / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            // Ambient background glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF8B5CF6).copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius * 1.15f
                )
            )

            // Background Track
            drawArc(
                color = Color(0xFF1E1A38),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2)
            )

            // Foreground Progress Arc with Purple Neon Gradient
            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color(0xFF7C3AED),
                            Color(0xFFA855F7),
                            Color(0xFFC084FC),
                            Color(0xFFEC4899),
                            Color(0xFF7C3AED)
                        )
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2)
                )
            }
        }

        // Inner Text Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "🔥",
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = String.format(java.util.Locale.US, "%,d", calories),
                color = NutritionTextWhite,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 21.sp
            )
            Text(
                text = "/ ${String.format(java.util.Locale.US, "%,d", calorieGoal)} kcal",
                color = NutritionTextMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun MacroCard(
    label: String,
    icon: String,
    current: Int,
    goal: Int,
    progress: Float,
    left: Int,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "MacroProgress"
    )

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = NutritionCardBg),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, NutritionCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 9.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(text = icon, fontSize = 12.sp)
                Text(
                    text = label,
                    color = NutritionTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$current",
                    color = NutritionTextWhite,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = " / ${goal} g",
                    color = NutritionTextSubtle,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 1.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF1E1A38))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedProgress)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF7C3AED), Color(0xFFA855F7))
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$left g left",
                color = NutritionTextSubtle,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
fun MealItemCard(
    meal: MealEntryEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPhotoUpdated: (String?) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = saveMealPhotoToInternalStorage(context, uri)
            if (savedPath != null) {
                onPhotoUpdated(savedPath)
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = NutritionCardBg),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, NutritionCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // [ PHOTO / PLACEHOLDER ] ~58dp
            MealPhotoThumbnail(
                photoUri = meal.photoUri,
                iconKey = meal.iconKey,
                size = 58.dp,
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = meal.name,
                    color = NutritionTextWhite,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.2.sp
                )
                if (meal.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = meal.description,
                        color = NutritionTextMuted,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = meal.time,
                    color = NutritionTextSubtle,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${meal.calories} kcal",
                    color = NutritionTextWhite,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${meal.protein}P  ${meal.carbs}C  ${meal.fat}F",
                    color = NutritionPurpleNeon,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box {
                IconButton(
                    onClick = { showMenu = true },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = NutritionTextSubtle,
                        modifier = Modifier.size(16.dp)
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier.background(Color(0xFF161426))
                ) {
                    val hasPhoto = !meal.photoUri.isNullOrBlank()
                    if (hasPhoto) {
                        DropdownMenuItem(
                            text = { Text("Change Photo", color = Color.White) },
                            leadingIcon = {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = NutritionPurpleNeon)
                            },
                            onClick = {
                                showMenu = false
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Remove Photo", color = Color(0xFFEF4444)) },
                            leadingIcon = {
                                Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color(0xFFEF4444))
                            },
                            onClick = {
                                showMenu = false
                                onPhotoUpdated(null)
                            }
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text("Add Photo", color = Color.White) },
                            leadingIcon = {
                                Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = NutritionPurpleNeon)
                            },
                            onClick = {
                                showMenu = false
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Edit Meal", color = Color.White) },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = NutritionPurpleNeon) },
                        onClick = {
                            showMenu = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete Meal", color = Color(0xFFEF4444)) },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFEF4444)) },
                        onClick = {
                            showMenu = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}
