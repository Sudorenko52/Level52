package com.example.features.profile.skills

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.localization.AppLanguage
import com.example.models.Skill

@Composable
fun SkillDetailDialog(
    skill: Skill,
    currentLang: AppLanguage,
    onDismiss: () -> Unit,
    onTrain: (minutes: Int, xpEarned: Int, notes: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val isUk = currentLang == AppLanguage.UK
    val name = skill.localizedName(isUk)
    val desc = skill.localizedDescription(isUk)
    val rank = skill.localizedRank(isUk)
    val attrColor = skill.linkedAttribute.color
    val categoryColor = skill.category.color

    var selectedPresetMinutes by remember { mutableStateOf(30) }
    var selectedXpEarned by remember { mutableStateOf(50) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .testTag("skill_detail_dialog"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F101E)),
            border = BorderStroke(1.dp, Color(0xFF232640))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header: Emoji, Title, Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(attrColor.copy(alpha = 0.35f), Color(0xFF141628))
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .border(1.2.dp, attrColor.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = skill.iconEmoji, fontSize = 26.sp)
                        }

                        Column {
                            Text(
                                text = name,
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = categoryColor.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = if (isUk) skill.category.titleUk else skill.category.titleEn,
                                        color = categoryColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Text(
                                    text = "•",
                                    color = Color(0xFF4B5563),
                                    fontSize = 12.sp
                                )

                                Text(
                                    text = "${skill.linkedAttribute.emoji} ${skill.linkedAttribute.displayName}",
                                    color = attrColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFF1A1C30), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF9CA3AF),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (desc.isNotBlank()) {
                        Text(
                            text = desc,
                            color = Color(0xFFB4B9C8),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }

                    // Level & Progress Summary Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF16182C),
                        border = BorderStroke(1.dp, Color(0xFF262A48)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (isUk) "Рівень навички" else "Skill Level",
                                        color = Color(0xFF9CA3AF),
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "Level ${skill.level}",
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF8D6EFD).copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, Color(0xFF8D6EFD).copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = rank,
                                        color = Color(0xFFE9D5FF),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Progress Bar
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${skill.currentXp} / ${skill.maxXp} XP",
                                        color = Color(0xFFD1D5DB),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (isUk) "До наступного: ${skill.xpNeeded} XP" else "${skill.xpNeeded} XP to Next",
                                        color = Color(0xFFA78BFA),
                                        fontSize = 11.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF22253E))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(skill.progressFraction.coerceIn(0f, 1f))
                                            .fillMaxHeight()
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = listOf(
                                                        Color(0xFF7C3AED),
                                                        Color(0xFFA855F7),
                                                        Color(0xFF00F0FF)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }

                            // Practice Statistics Row
                            HorizontalDivider(color = Color(0xFF262A48))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${skill.totalXp}",
                                        color = Color(0xFFC4B5FD),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isUk) "Загальний XP" else "Total XP",
                                        color = Color(0xFF8B92A5),
                                        fontSize = 11.sp
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${skill.practiceSessionsCount}",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isUk) "Тренувань" else "Sessions",
                                        color = Color(0xFF8B92A5),
                                        fontSize = 11.sp
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val hrs = String.format("%.1f", skill.totalPracticeMinutes / 60f)
                                    Text(
                                        text = "${hrs}h",
                                        color = Color(0xFF10B981),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isUk) "Всього часу" else "Total Time",
                                        color = Color(0xFF8B92A5),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    // Log Practice Session Section
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF131526),
                        border = BorderStroke(1.dp, Color(0xFF242744)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = Color(0xFF8D6EFD),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isUk) "Записати сесію практики" else "Log Practice Session",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = if (isUk)
                                    "Оберіть тривалість. Сесія додасть XP навичці, розвине характеристику ${skill.linkedAttribute.displayName} та додасть XP персонажу."
                                else
                                    "Select duration. This rewards Skill XP, grows your ${skill.linkedAttribute.displayName} attribute, and advances Character Level.",
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.sp
                            )

                            // Preset Buttons Row
                            val presets = listOf(
                                Triple(15, 25, if (isUk) "15 хв • +25 XP" else "15m • +25 XP"),
                                Triple(30, 50, if (isUk) "30 хв • +50 XP" else "30m • +50 XP"),
                                Triple(45, 75, if (isUk) "45 хв • +75 XP" else "45m • +75 XP"),
                                Triple(60, 100, if (isUk) "60 хв • +100 XP" else "60m • +100 XP")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                presets.take(2).forEach { (mins, xp, label) ->
                                    val isSelected = selectedPresetMinutes == mins
                                    Surface(
                                        onClick = {
                                            selectedPresetMinutes = mins
                                            selectedXpEarned = xp
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) Color(0xFF8D6EFD) else Color(0xFF1B1D32),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) Color(0xFFC4B5FD) else Color(0xFF272B48)
                                        )
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (isSelected) Color.White else Color(0xFFB4B9C8),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                presets.drop(2).forEach { (mins, xp, label) ->
                                    val isSelected = selectedPresetMinutes == mins
                                    Surface(
                                        onClick = {
                                            selectedPresetMinutes = mins
                                            selectedXpEarned = xp
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) Color(0xFF8D6EFD) else Color(0xFF1B1D32),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) Color(0xFFC4B5FD) else Color(0xFF272B48)
                                        )
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (isSelected) Color.White else Color(0xFFB4B9C8),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }

                            // Confirm Button
                            var isSubmitting by remember { mutableStateOf(false) }
                            Button(
                                onClick = {
                                    if (!isSubmitting) {
                                        isSubmitting = true
                                        onTrain(selectedPresetMinutes, selectedXpEarned, "")
                                        onDismiss()
                                    }
                                },
                                enabled = !isSubmitting,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("submit_practice_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF8D6EFD)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isUk)
                                        "Зафіксувати ($selectedPresetMinutes хв • +$selectedXpEarned XP)"
                                    else
                                        "Record Session ($selectedPresetMinutes min • +$selectedXpEarned XP)",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    // Milestones & Perks Section
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "✦",
                                color = Color(0xFF8D6EFD),
                                fontSize = 12.sp
                            )
                            Text(
                                text = if (isUk) "Етапи та Перки Навички" else "Milestones & Skill Perks",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        skill.getPerks().forEach { perk ->
                            val isUnlocked = skill.level >= perk.unlockLevel
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isUnlocked) Color(0xFF181930) else Color(0xFF111222),
                                border = BorderStroke(
                                    1.dp,
                                    if (isUnlocked) Color(0xFF8D6EFD).copy(alpha = 0.5f) else Color(0xFF1E2138)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(
                                                if (isUnlocked) Color(0xFF8D6EFD).copy(alpha = 0.25f) else Color(0xFF1C1D30),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = perk.iconEmoji, fontSize = 14.sp)
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = if (isUk) perk.titleUk else perk.titleEn,
                                                color = if (isUnlocked) Color.White else Color(0xFF8E93A5),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = if (isUnlocked) Color(0xFF10B981).copy(alpha = 0.2f) else Color(0xFF374151).copy(alpha = 0.3f)
                                            ) {
                                                Text(
                                                    text = "Lv. ${perk.unlockLevel}",
                                                    color = if (isUnlocked) Color(0xFF34D399) else Color(0xFF9CA3AF),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (isUk) perk.descriptionUk else perk.descriptionEn,
                                            color = if (isUnlocked) Color(0xFFD1D5DB) else Color(0xFF6B7280),
                                            fontSize = 11.sp
                                        )
                                    }

                                    if (isUnlocked) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Unlocked",
                                            tint = Color(0xFF10B981),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "Locked",
                                            tint = Color(0xFF4B5563),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Delete Custom Skill Option
                    if (skill.isCustom && onDelete != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        if (!showDeleteConfirm) {
                            TextButton(
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isUk) "Видалити навичку" else "Delete Skill",
                                    color = Color(0xFFEF4444),
                                    fontSize = 12.sp
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isUk) "Дійсно видалити?" else "Are you sure?",
                                    color = Color(0xFFEF4444),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { showDeleteConfirm = false }) {
                                        Text(if (isUk) "Ні" else "Cancel", color = Color(0xFF9CA3AF), fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = {
                                            onDelete()
                                            onDismiss()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                                    ) {
                                        Text(if (isUk) "Так, видалити" else "Delete", color = Color.White, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
