package com.example.features.profile.skills

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.models.Skill

@Composable
fun SkillCard(
    skill: Skill,
    currentLang: AppLanguage,
    onSkillClick: () -> Unit,
    onQuickTrainClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUk = currentLang == AppLanguage.UK
    val name = skill.localizedName(isUk)

    Surface(
        onClick = onSkillClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("skill_card_${skill.id}"),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0B1220),
        border = BorderStroke(1.dp, Color(0xFF1B263B))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left square rounded icon box
            SkillIconBox(skill = skill, sizeDp = 48)

            Spacer(modifier = Modifier.width(11.dp))

            // Right content column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Row 1: Name + [Lv. N] pill + > chevron
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = name,
                        color = Color(0xFFF8FAFC),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = Color(0xFF131B2E),
                        border = BorderStroke(1.dp, Color(0xFF28354F))
                    ) {
                        Text(
                            text = "Lv. ${skill.level}",
                            color = Color(0xFFE2E8F0),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Details",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Row 2: XP text
                val formattedCur = String.format("%,d", skill.currentXp)
                val formattedMax = String.format("%,d", skill.maxXp)
                Text(
                    text = "$formattedCur / $formattedMax XP",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                // Row 3: Progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF131C31))
                ) {
                    val progressFraction = if (skill.maxXp > 0)
                        (skill.currentXp.toFloat() / skill.maxXp.toFloat()).coerceIn(0f, 1f)
                    else 0f

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction.coerceAtLeast(0.04f))
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF8B3DFF), Color(0xFF38BDF8))
                                )
                            )
                    )
                }

                // Row 4: Tags on left + Train button on right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val displayTags = if (skill.tags.isNotEmpty()) {
                        skill.tags
                    } else {
                        listOf(
                            if (isUk) skill.category.titleUk else skill.category.titleEn,
                            skill.linkedAttribute.displayName
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        displayTags.take(2).forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF101829),
                                border = BorderStroke(1.dp, Color(0xFF212E47))
                            ) {
                                Text(
                                    text = tag,
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        onClick = onQuickTrainClick,
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF7C3AED),
                        border = BorderStroke(1.dp, Color(0xFFA855F7)),
                        modifier = Modifier.testTag("quick_train_${skill.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isUk) "Тренувати" else "Train",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SkillIconBox(
    skill: Skill,
    sizeDp: Int = 48,
    accentColor: Color = skill.accentColor
) {
    val boxShape = RoundedCornerShape((sizeDp * 0.22f).coerceAtLeast(7f).dp)
    val borderAlpha = if (sizeDp >= 54) 0.72f else 0.45f
    val iconDp = (sizeDp * 0.52f).dp
    val flagWidthDp = (sizeDp * 0.62f).dp
    val flagHeightDp = (sizeDp * 0.42f).dp
    val emojiSp = (sizeDp * 0.46f).sp

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .background(
                color = Color(0xFF0E1526),
                shape = boxShape
            )
            .border(1.dp, accentColor.copy(alpha = borderAlpha), boxShape),
        contentAlignment = Alignment.Center
    ) {
        when {
            (skill.id == "workouts" || skill.id == "running") && skill.iconEmoji == "💪" -> {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = skill.nameEn,
                    tint = accentColor,
                    modifier = Modifier.size(iconDp)
                )
            }
            skill.id == "cooking" && skill.iconEmoji == "👨‍🍳" -> {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = skill.nameEn,
                    tint = accentColor,
                    modifier = Modifier.size(iconDp)
                )
            }
            (skill.id == "programming" || skill.id == "coding") && skill.iconEmoji == "💻" -> {
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = skill.nameEn,
                    tint = accentColor,
                    modifier = Modifier.size(iconDp)
                )
            }
            skill.id == "reading" && skill.iconEmoji == "📖" -> {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = skill.nameEn,
                    tint = accentColor,
                    modifier = Modifier.size(iconDp)
                )
            }
            skill.id == "czech_language" && skill.iconEmoji == "🇨🇿" -> {
                // Crisp Czech Flag Vector
                Canvas(
                    modifier = Modifier
                        .size(width = flagWidthDp, height = flagHeightDp)
                        .clip(RoundedCornerShape(3.dp))
                ) {
                    val w = size.width
                    val h = size.height
                    drawRect(color = Color.White, topLeft = Offset.Zero, size = Size(w, h / 2f))
                    drawRect(color = Color(0xFFD7141A), topLeft = Offset(0f, h / 2f), size = Size(w, h / 2f))
                    val tri = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w * 0.5f, h / 2f)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(tri, color = Color(0xFF11457E))
                }
            }
            skill.id == "english_language" && skill.iconEmoji == "🇬🇧" -> {
                // Crisp UK Union Jack Vector
                Canvas(
                    modifier = Modifier
                        .size(width = flagWidthDp, height = flagHeightDp)
                        .clip(RoundedCornerShape(3.dp))
                ) {
                    val w = size.width
                    val h = size.height
                    drawRect(color = Color(0xFF012169), size = size)
                    // White diagonals
                    drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = 4.2f)
                    drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = 4.2f)
                    // Red diagonals
                    drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = 2.1f)
                    drawLine(Color(0xFFC8102E), Offset(w, 0f), Offset(0f, h), strokeWidth = 2.1f)
                    // White cross
                    drawLine(Color.White, Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = 6.2f)
                    drawLine(Color.White, Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 6.2f)
                    // Red cross
                    drawLine(Color(0xFFC8102E), Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = 3.6f)
                    drawLine(Color(0xFFC8102E), Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 3.6f)
                }
            }
            else -> {
                Text(
                    text = skill.iconEmoji,
                    fontSize = emojiSp
                )
            }
        }
    }
}
