package com.example.features.profile.titles

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage

data class TitleInfo(
    val name: String,
    val requiredLevel: Int? = null,
    val conditionEn: String = "",
    val conditionUk: String = "",
    val themeIndex: Int = 0
)

@Composable
fun TitlesSection(
    selectedTitle: String,
    unlockedTitles: List<String>,
    userLevel: Int,
    currentLang: AppLanguage,
    onEquipTitle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isUk = currentLang == AppLanguage.UK
    var showInfoDialog by remember { mutableStateOf(false) }

    val allTitles = listOf(
        TitleInfo("「Awakened」", 5, "Reach Level 5", "Досягти 5 рівня", 0),
        TitleInfo("「Hunter」", 10, "Reach Level 10", "Досягти 10 рівня", 1),
        TitleInfo("「Pathfinder」", 20, "Reach Level 20", "Досягти 20 рівня", 2),
        TitleInfo("「Relentless」", 35, "Reach Level 35", "Досягти 35 рівня", 3),
        TitleInfo("「Limit Breaker」", 50, "Reach Level 50", "Досягти 50 рівня", 4),
        TitleInfo("「Abyss Walker」", 65, "Reach Level 65", "Досягти 65 рівня", 5),
        TitleInfo("「World Ascendant」", 80, "Reach Level 80", "Досягти 80 рівня", 6),
        TitleInfo("「The Honoured One」", 100, "Reach Level 100", "Досягти 100 рівня", 7)
    )

    fun cleanTitle(raw: String): String =
        raw.replace("「", "").replace("」", "").trim()

    fun isTitleUnlocked(info: TitleInfo): Boolean {
        val clean = cleanTitle(info.name)
        if (unlockedTitles.any { it == info.name || cleanTitle(it).equals(clean, ignoreCase = true) }) return true
        if (info.requiredLevel != null && userLevel >= info.requiredLevel) return true
        return false
    }

    val unlockedCount = allTitles.count { isTitleUnlocked(it) }
    val normalizedSelected = cleanTitle(selectedTitle)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section Header: TITLES ⓘ   X / 8 Unlocked
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.clickable { showInfoDialog = true }
            ) {
                Text(
                    text = if (isUk) "ТИТУЛИ" else "TITLES",
                    color = Color(0xFFA855F7),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Titles info",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(15.dp)
                )
            }

            Text(
                text = if (isUk) "$unlockedCount / ${allTitles.size} Відкрито" else "$unlockedCount / ${allTitles.size} Unlocked",
                color = Color(0xFFCBD5E1),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Titles vertical list
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            allTitles.forEach { titleInfo ->
                val unlocked = isTitleUnlocked(titleInfo)
                val cleanName = cleanTitle(titleInfo.name)
                val isEquipped = normalizedSelected.equals(cleanName, ignoreCase = true) ||
                    (normalizedSelected.isEmpty() && titleInfo.name == "「Awakened」" && unlocked)

                val cardBg = when {
                    isEquipped -> Color(0xFF101024)
                    unlocked -> Color(0xFF0B1220)
                    else -> Color(0xFF080D18)
                }
                val cardBorder = when {
                    isEquipped -> BorderStroke(1.3.dp, Color(0xFFA855F7))
                    unlocked -> BorderStroke(1.dp, Color(0xFF1F2B42))
                    else -> BorderStroke(1.dp, Color(0xFF151E30))
                }

                Surface(
                    onClick = {
                        if (unlocked && !isEquipped) {
                            onEquipTitle(titleInfo.name)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .testTag("title_item_${titleInfo.name}"),
                    shape = RoundedCornerShape(12.dp),
                    color = cardBg,
                    border = cardBorder
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (unlocked) 1f else 0.72f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left thematic RPG mini-illustration blended seamlessly into cardBg
                        TitleThumbnailArtwork(
                            themeIndex = titleInfo.themeIndex,
                            fadeToColor = cardBg,
                            unlocked = unlocked,
                            modifier = Modifier
                                .width(84.dp)
                                .fillMaxHeight()
                        )

                        // Middle Title & Condition
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = cleanName,
                                color = if (unlocked) Color.White else Color(0xFF94A3B8),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            val condition = if (isUk) titleInfo.conditionUk else titleInfo.conditionEn
                            Text(
                                text = condition,
                                color = if (unlocked) Color(0xFF94A3B8) else Color(0xFF64748B),
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Right Action / Status
                        Box(
                            modifier = Modifier.padding(end = 12.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            if (isEquipped) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF072B23),
                                    border = BorderStroke(1.dp, Color(0xFF10B981))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF34D399),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (isUk) "Обрано" else "Equipped",
                                            color = Color(0xFF34D399),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else if (unlocked) {
                                Surface(
                                    onClick = { onEquipTitle(titleInfo.name) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF131129),
                                    border = BorderStroke(1.dp, Color(0xFF8B3DFF))
                                ) {
                                    Text(
                                        text = if (isUk) "Обрати" else "Equip",
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Text(
                    text = if (isUk) "Титули персонажа" else "Hunter Titles",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isUk) {
                        "Титули відкриваються при досягненні певних рівнів персонажа. Виберіть будь-який відкритий титул, щоб відображати його у картці профілю."
                    } else {
                        "Titles unlock automatically as you reach key character levels. Equip any unlocked title to display it on your Profile card."
                    },
                    color = Color(0xFFCBD5E1),
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text(
                        text = if (isUk) "Зрозуміло" else "Got it",
                        color = Color(0xFFA855F7),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            containerColor = Color(0xFF0C1220)
        )
    }
}

@Composable
private fun TitleThumbnailArtwork(
    themeIndex: Int,
    fadeToColor: Color,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val (auraPrimary, auraSecondary) = when (themeIndex) {
        0 -> Color(0xFF7C3AED) to Color(0xFF38BDF8) // Awakened: violet + cyan spark
        1 -> Color(0xFF8B3DFF) to Color(0xFF6366F1) // Hunter: shadow monarch purple
        2 -> Color(0xFF0EA5E9) to Color(0xFF6366F1) // Pathfinder: icy blue horizon
        3 -> Color(0xFF9333EA) to Color(0xFFEC4899) // Relentless: crimson-violet storm
        4 -> Color(0xFFF59E0B) to Color(0xFFEA580C) // Limit Breaker: golden monarch
        5 -> Color(0xFF6D28D9) to Color(0xFF06B6D4) // Abyss Walker: void portal
        6 -> Color(0xFFF59E0B) to Color(0xFF38BDF8) // World Ascendant: celestial spires
        else -> Color(0xFFA855F7) to Color(0xFFE2E8F0) // Honoured One: transcendent halo
    }

    Box(
        modifier = modifier.clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Atmospheric sky backdrop
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        auraSecondary.copy(alpha = if (unlocked) 0.25f else 0.14f),
                        auraPrimary.copy(alpha = if (unlocked) 0.35f else 0.18f),
                        Color(0xFF060913)
                    )
                )
            )

            // Radial power glow behind silhouette
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        auraPrimary.copy(alpha = if (unlocked) 0.55f else 0.25f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.44f, h * 0.48f),
                    radius = h * 0.72f
                ),
                center = Offset(w * 0.44f, h * 0.48f),
                radius = h * 0.72f
            )

            // Theme-specific subtle motif (halo/portal/lightning/spires)
            when (themeIndex % 4) {
                0 -> {
                    // Energy rays
                    drawLine(auraSecondary.copy(alpha = 0.45f), Offset(w * 0.2f, h), Offset(w * 0.45f, 0f), strokeWidth = 2f)
                    drawLine(auraPrimary.copy(alpha = 0.4f), Offset(w * 0.65f, h), Offset(w * 0.5f, 0f), strokeWidth = 2f)
                }
                1 -> {
                    // Glowing ring / gate
                    drawCircle(
                        color = auraSecondary.copy(alpha = 0.38f),
                        radius = h * 0.34f,
                        center = Offset(w * 0.45f, h * 0.46f),
                        style = Stroke(width = 2.2f)
                    )
                }
                2 -> {
                    // Distant cliff / spires
                    val ridge = Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, h * 0.72f)
                        lineTo(w * 0.25f, h * 0.55f)
                        lineTo(w * 0.55f, h * 0.78f)
                        lineTo(w, h * 0.62f)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(ridge, color = Color(0xFF05070F))
                }
                else -> {
                    // Crown / aura arc
                    drawArc(
                        color = auraPrimary.copy(alpha = 0.5f),
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(w * 0.18f, h * 0.14f),
                        size = androidx.compose.ui.geometry.Size(w * 0.54f, h * 0.54f),
                        style = Stroke(width = 2.4f)
                    )
                }
            }

            // Hunter foreground silhouette
            val hunter = Path().apply {
                // Shoulders & cloak
                moveTo(w * 0.16f, h)
                lineTo(w * 0.23f, h * 0.58f)
                lineTo(w * 0.36f, h * 0.48f)
                lineTo(w * 0.54f, h * 0.48f)
                lineTo(w * 0.66f, h * 0.60f)
                lineTo(w * 0.72f, h)
                close()
            }
            drawPath(hunter, color = Color(0xFF070A14))
            // Head
            drawCircle(
                color = Color(0xFF070A14),
                radius = h * 0.135f,
                center = Offset(w * 0.45f, h * 0.34f)
            )

            // Smooth fade on the right edge into card background
            drawRect(
                brush = Brush.horizontalGradient(
                    0.0f to Color.Transparent,
                    0.55f to Color.Transparent,
                    1.0f to fadeToColor
                )
            )
        }
    }
}
