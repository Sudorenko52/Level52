package com.example.features.profile.skills

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.models.AttributeType
import com.example.models.Skill
import com.example.models.SkillCategory

private enum class SkillsViewMode {
    MAP, LIST
}

@Composable
fun SkillsSection(
    skills: List<Skill>,
    currentLang: AppLanguage,
    onOpenSkillDetail: (Skill) -> Unit,
    onTrainSkill: (skillId: String, minutes: Int, xpEarned: Int, notes: String) -> Unit,
    onAddSkill: (
        nameEn: String,
        nameUk: String,
        category: SkillCategory,
        linkedAttribute: AttributeType,
        iconEmoji: String,
        descEn: String,
        descUk: String,
        colorHex: Long,
        categories: List<String>
    ) -> Unit,
    onDeleteSkill: (skillId: String) -> Unit,
    modifier: Modifier = Modifier,
    userAvatarId: Int = 0,
    customAvatarUri: String? = null,
    skillCoreIcon: String = "",
    onAddSkillWithParent: ((
        nameEn: String,
        nameUk: String,
        category: SkillCategory,
        linkedAttribute: AttributeType,
        iconEmoji: String,
        descEn: String,
        descUk: String,
        colorHex: Long,
        categories: List<String>,
        parentSkillId: String?
    ) -> Unit)? = null
) {
    val isUk = currentLang == AppLanguage.UK
    var viewMode by remember { mutableStateOf(SkillsViewMode.MAP) }
    var selectedSkillForTrain by remember { mutableStateOf<Skill?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = if (viewMode == SkillsViewMode.MAP) Arrangement.Top else Arrangement.spacedBy(10.dp)
    ) {
        // Section Header: [Layers] SKILLS (N) ⓘ and + Add Skill Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clickable { showInfoDialog = true }
                    .testTag("skills_info_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Layers,
                    contentDescription = null,
                    tint = Color(0xFF9333EA),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = Color(0xFFF8FAFC),
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append(if (isUk) "НАВИЧКИ " else "SKILLS ")
                        }
                        withStyle(
                            SpanStyle(
                                color = Color(0xFF94A3B8),
                                fontWeight = FontWeight.SemiBold
                            )
                        ) {
                            append("(${skills.size})")
                        }
                    },
                    fontSize = 14.sp,
                    letterSpacing = 0.8.sp
                )
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Skills info",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(15.dp)
                )
            }

            // "+ Add Skill" Gradient Button
            Surface(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(10.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, Color(0xFFA855F7).copy(alpha = 0.65f)),
                modifier = Modifier.testTag("add_skill_button")
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF7C3AED),
                                    Color(0xFF9333EA)
                                )
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isUk) "+ Додати навичку" else "+ Add Skill",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (viewMode == SkillsViewMode.MAP) {
            // Full-bleed Infinite / Pannable / Zoomable Interactive Skill Map (Default)
            SkillNetworkView(
                skills = skills,
                currentLang = currentLang,
                userAvatarId = userAvatarId,
                customAvatarUri = customAvatarUri,
                skillCoreIcon = skillCoreIcon,
                onOpenSkillDetail = onOpenSkillDetail,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = true),
                topStartOverlay = {
                    SkillsMapListToggle(
                        viewMode = viewMode,
                        isUk = isUk,
                        onSelectMode = { viewMode = it },
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 16.dp, top = 6.dp, end = 16.dp)
                    )
                }
            )
        } else {
            // Quick List Mode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                SkillsMapListToggle(
                    viewMode = viewMode,
                    isUk = isUk,
                    onSelectMode = { viewMode = it }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = true)
                    .padding(horizontal = 16.dp)
                    .heightIn(min = 320.dp)
                    .testTag("skills_list_mode_column"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(skills, key = { it.id }) { skill ->
                    SkillCard(
                        skill = skill,
                        currentLang = currentLang,
                        onSkillClick = { onOpenSkillDetail(skill) },
                        onQuickTrainClick = { selectedSkillForTrain = skill }
                    )
                }
            }
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Text(
                    text = if (isUk) "Карта навичок" else "Skills Map",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isUk) {
                        "Переміщуйте карту одним пальцем у будь-якому напрямку та змінюйте масштаб двома пальцями (pinch). Натисніть на будь-яку навичку, щоб відкрити деталі та додати тренування."
                    } else {
                        "Drag with one finger to pan across your skill tree, pinch with two fingers to zoom in or out, and tap any hexagon node to open Skill Detail."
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

    // Train Dialog (in List Mode)
    selectedSkillForTrain?.let { skill ->
        val freshSkill = skills.find { it.id == skill.id } ?: skill
        SkillDetailDialog(
            skill = freshSkill,
            currentLang = currentLang,
            onDismiss = { selectedSkillForTrain = null },
            onTrain = { minutes, xp, notes ->
                onTrainSkill(freshSkill.id, minutes, xp, notes)
            },
            onDelete = { onDeleteSkill(freshSkill.id) }
        )
    }

    // Add Skill Dialog with Parent Branch selection
    if (showAddDialog) {
        AddSkillDialog(
            currentLang = currentLang,
            onDismiss = { showAddDialog = false },
            onConfirm = { nameEn, nameUk, category, attr, emoji, dEn, dUk, colorHex, categories ->
                onAddSkill(nameEn, nameUk, category, attr, emoji, dEn, dUk, colorHex, categories)
            },
            availableParentSkills = skills,
            onConfirmWithParent = { nameEn, nameUk, category, attr, emoji, dEn, dUk, colorHex, categories, parentSkillId ->
                if (onAddSkillWithParent != null) {
                    onAddSkillWithParent(nameEn, nameUk, category, attr, emoji, dEn, dUk, colorHex, categories, parentSkillId)
                } else {
                    onAddSkill(nameEn, nameUk, category, attr, emoji, dEn, dUk, colorHex, categories)
                }
            }
        )
    }
}

@Composable
private fun SkillsMapListToggle(
    viewMode: SkillsViewMode,
    isUk: Boolean,
    onSelectMode: (SkillsViewMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xE00C1222),
        border = BorderStroke(1.dp, Color(0xFF28334E)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val mapSelected = viewMode == SkillsViewMode.MAP
            val listSelected = viewMode == SkillsViewMode.LIST

            Surface(
                onClick = { onSelectMode(SkillsViewMode.MAP) },
                shape = RoundedCornerShape(9.dp),
                color = if (mapSelected) Color(0xFF7C3AED) else Color.Transparent,
                modifier = Modifier.testTag("skills_view_mode_map")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Hub,
                        contentDescription = null,
                        tint = if (mapSelected) Color.White else Color(0xFF94A3B8),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (isUk) "Карта" else "Map",
                        color = if (mapSelected) Color.White else Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = if (mapSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }

            Surface(
                onClick = { onSelectMode(SkillsViewMode.LIST) },
                shape = RoundedCornerShape(9.dp),
                color = if (listSelected) Color(0xFF7C3AED) else Color.Transparent,
                modifier = Modifier.testTag("skills_view_mode_list")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                        contentDescription = null,
                        tint = if (listSelected) Color.White else Color(0xFF94A3B8),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (isUk) "Список" else "List",
                        color = if (listSelected) Color.White else Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = if (listSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}
