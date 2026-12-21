package com.example.features.profile.skills

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.localization.AppLanguage
import com.example.models.Skill
import com.example.models.SkillTrainingRecord
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val PurpleNeon = Color(0xFFA855F7)
private val PurpleBright = Color(0xFFC084FC)
private val PurpleCore = Color(0xFF7C3AED)
private val PurpleGlow = Color(0xFF8B3DFF)
private val CardSurfaceDark = Color(0xFF0C0E1A)
private val CardBorderDark = Color(0xFF1F223A)
private val DividerDark = Color(0xFF1A1D32)

@Composable
fun SkillDetailScreen(
    skill: Skill,
    trainingHistory: List<SkillTrainingRecord> = emptyList(),
    currentLang: AppLanguage,
    onBack: () -> Unit,
    onTrainSkill: (minutes: Int, xpEarned: Int, notes: String) -> Unit,
    onUpdateSkill: (
        name: String,
        description: String,
        iconEmoji: String,
        colorHex: Long,
        categories: List<String>
    ) -> Unit = { _, _, _, _, _ -> },
    onDeleteSkill: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isUk = currentLang == AppLanguage.UK
    val context = LocalContext.current
    val topSafePadding = com.example.ui.components.getTopSafePadding(14.dp)
    val name = skill.localizedName(isUk)
    val userDescription = skill.localizedDescription(isUk).trim()
    val skillColor = skill.accentColor

    var showTrainDialog by remember { mutableStateOf(false) }
    var showAllHistoryDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showMenuOptions by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF05070D))
    ) {
        // Subtle dark purple ambient wash at the top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PurpleGlow.copy(alpha = 0.12f),
                            Color(0xFF140B29).copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topSafePadding)
        ) {
            // Top Bar: <- Skill Detail ... [⋮]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("skill_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = if (isUk) "Деталі навички" else "Skill Detail",
                        color = Color(0xFFF8FAFC),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box {
                    IconButton(
                        onClick = { showMenuOptions = true },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("skill_more_options_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More Options",
                            tint = Color(0xFFE2E8F0),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showMenuOptions,
                        onDismissRequest = { showMenuOptions = false },
                        containerColor = Color(0xFF0E1324),
                        border = BorderStroke(1.dp, Color(0xFF282B4A))
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isUk) "Редагувати навичку" else "Edit Skill",
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = PurpleNeon,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showMenuOptions = false
                                showEditDialog = true
                            },
                            modifier = Modifier.testTag("menu_edit_skill")
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isUk) "Видалити навичку" else "Delete Skill",
                                    color = Color(0xFFEF4444),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showMenuOptions = false
                                showDeleteConfirm = true
                            },
                            modifier = Modifier.testTag("menu_delete_skill")
                        )
                    }
                }
            }

            // Scrollable Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                // 1. Top Skill Hero Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(16.dp),
                            spotColor = PurpleGlow.copy(alpha = 0.35f),
                            ambientColor = PurpleGlow.copy(alpha = 0.25f)
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF141124),
                                    Color(0xFF0C0D19)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    PurpleCore.copy(alpha = 0.72f),
                                    Color(0xFF282047).copy(alpha = 0.8f)
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .testTag("skill_detail_main_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(13.dp)
                        ) {
                            SkillIconBox(
                                skill = skill,
                                sizeDp = 62,
                                accentColor = skillColor
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = name,
                                    color = Color.White,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                // Level pill + vertical hairline + current / max XP
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFF351B6B),
                                        border = BorderStroke(1.dp, Color(0xFF9333EA))
                                    ) {
                                        Text(
                                            text = "Lv. ${skill.level}",
                                            color = Color.White,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(14.dp)
                                            .background(Color(0xFF2D274D))
                                    )

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Text(
                                        text = "${String.format("%,d", skill.currentXp)} / ${String.format("%,d", skill.maxXp)} XP",
                                        color = Color(0xFFD1D5DB),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }

                                // XP Progress Bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF1A1C30))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(skill.progressFraction.coerceIn(0.03f, 1f))
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = listOf(
                                                        Color(0xFF7C3AED),
                                                        Color(0xFFA855F7),
                                                        Color(0xFF60A5FA)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }
                        }

                        // Short Description
                        Text(
                            text = userDescription.ifEmpty {
                                if (isUk) "Додати короткий опис..." else "Add a short description..."
                            },
                            color = if (userDescription.isNotEmpty()) Color(0xFFD1D5DB) else Color(0xFF64748B),
                            fontSize = 13.sp,
                            fontStyle = if (userDescription.isEmpty()) FontStyle.Italic else FontStyle.Normal,
                            lineHeight = 18.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showEditDialog = true }
                                .testTag("skill_detail_description")
                        )

                        // Category Tags with icons (e.g., Sport, Health)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            skill.displayCategories.forEach { catLabel ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF131526),
                                    border = BorderStroke(1.dp, Color(0xFF2B2E4A))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = tagIconForLabel(catLabel),
                                            contentDescription = null,
                                            tint = PurpleNeon,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = catLabel,
                                            color = Color(0xFFE2E8F0),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Progress Block (3 compact tiles in one row: Level | Total XP | Activities)
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    SectionHeaderRow(
                        icon = Icons.Default.BarChart,
                        title = if (isUk) "Прогрес" else "Progress"
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("skill_progress_summary_card"),
                        shape = RoundedCornerShape(14.dp),
                        color = CardSurfaceDark,
                        border = BorderStroke(1.dp, CardBorderDark)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProgressSummaryColumn(
                                icon = Icons.Default.Star,
                                label = if (isUk) "Рівень" else "Level",
                                value = "${skill.level}",
                                modifier = Modifier.weight(0.88f)
                            )

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(34.dp)
                                    .background(DividerDark)
                            )

                            ProgressSummaryColumn(
                                icon = Icons.Default.Layers,
                                label = if (isUk) "Всього XP" else "Total XP",
                                value = "${String.format("%,d", skill.totalXp)} XP",
                                modifier = Modifier.weight(1.18f)
                            )

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(34.dp)
                                    .background(DividerDark)
                            )

                            ProgressSummaryColumn(
                                icon = Icons.Default.DateRange,
                                label = if (isUk) "Активності" else "Activities",
                                value = "${skill.practiceSessionsCount}",
                                modifier = Modifier.weight(0.94f)
                            )
                        }
                    }
                }

                // 3. Primary CTA: + Add Training
                Button(
                    onClick = { showTrainDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(45.dp)
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(14.dp),
                            spotColor = PurpleGlow.copy(alpha = 0.45f),
                            ambientColor = PurpleGlow.copy(alpha = 0.25f)
                        )
                        .testTag("train_skill_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF7C3AED),
                                        Color(0xFF9333EA),
                                        Color(0xFF7E22CE)
                                    )
                                ),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = PurpleBright.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isUk) "Додати тренування" else "Add Training",
                                color = Color.White,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 4. Progress History Block
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeaderRow(
                            icon = Icons.Default.History,
                            title = if (isUk) "Історія прогресу" else "Progress History"
                        )

                        if (trainingHistory.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showAllHistoryDialog = true }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                    .testTag("progress_history_see_all"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isUk) "Дивитись все" else "See All",
                                    color = PurpleBright,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = PurpleBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("progress_history_card"),
                        shape = RoundedCornerShape(14.dp),
                        color = CardSurfaceDark,
                        border = BorderStroke(1.dp, CardBorderDark)
                    ) {
                        if (trainingHistory.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF1A1430))
                                        .border(1.dp, Color(0xFF33265A), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        tint = PurpleNeon,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = if (isUk) "Активності тренувань ще немає" else "No training activity yet",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (isUk) "Натисніть «Додати тренування», щоб записати першу сесію" else "Tap Add Training above to log your first session",
                                    color = Color(0xFF64748B),
                                    fontSize = 12.sp
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 13.dp, vertical = 9.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val recent = trainingHistory.take(3)
                                recent.forEachIndexed { idx, record ->
                                    if (idx > 0) {
                                        HorizontalDivider(color = DividerDark)
                                    }
                                    ProgressHistoryRow(
                                        skill = skill,
                                        record = record,
                                        isUk = isUk
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Statistics Block (Current Streak, Best Streak, Created — no Total XP / Sessions duplicates)
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    SectionHeaderRow(
                        icon = Icons.Default.BarChart,
                        title = if (isUk) "Статистика" else "Statistics"
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("skill_statistics_card"),
                        shape = RoundedCornerShape(14.dp),
                        color = CardSurfaceDark,
                        border = BorderStroke(1.dp, CardBorderDark)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatisticIconRowItem(
                                icon = Icons.Default.LocalFireDepartment,
                                label = if (isUk) "Поточна серія" else "Current Streak",
                                value = "${skill.currentStreak} ${if (isUk) "дн." else "days"}"
                            )
                            HorizontalDivider(color = DividerDark)
                            StatisticIconRowItem(
                                icon = Icons.Default.EmojiEvents,
                                label = if (isUk) "Найкраща серія" else "Best Streak",
                                value = "${skill.bestStreak} ${if (isUk) "дн." else "days"}"
                            )
                            HorizontalDivider(color = DividerDark)
                            StatisticIconRowItem(
                                icon = Icons.Default.CalendarToday,
                                label = if (isUk) "Створено" else "Created",
                                value = formatCreatedDate(skill.createdAt)
                            )
                        }
                    }
                }
            }
        }
    }

    // Add Training Modal
    if (showTrainDialog) {
        val levelBefore = skill.level
        AddTrainingDialog(
            skill = skill,
            isUk = isUk,
            onDismiss = { showTrainDialog = false },
            onConfirm = { minutes, xp, activityName ->
                onTrainSkill(minutes, xp, activityName)
                showTrainDialog = false
                val projectedXp = skill.currentXp + xp
                if (projectedXp >= skill.maxXp) {
                    Toast.makeText(
                        context,
                        if (isUk) "⚡ Рівень $name підвищено до Lv. ${levelBefore + 1}!"
                        else "⚡ $name leveled up to Lv. ${levelBefore + 1}!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    // Full Progress History Modal (See All >)
    if (showAllHistoryDialog) {
        AllTrainingHistoryDialog(
            skill = skill,
            records = trainingHistory,
            isUk = isUk,
            onDismiss = { showAllHistoryDialog = false }
        )
    }

    // Edit Skill Dialog
    if (showEditDialog) {
        AddSkillDialog(
            currentLang = currentLang,
            initialSkill = skill,
            onDismiss = { showEditDialog = false },
            onConfirm = { newName, _, _, _, emoji, newDesc, _, colorHex, categories ->
                onUpdateSkill(newName, newDesc, emoji, colorHex, categories)
            }
        )
    }

    // Delete Skill Confirmation Dialog
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = Color(0xFF0C101E),
            title = {
                Text(
                    text = if (isUk) "Видалити навичку?" else "Delete Skill?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isUk) {
                        "Ви впевнені, що хочете видалити \"$name\"?\n\nЦе назавжди видалить навичку та історію її прогресу."
                    } else {
                        "Are you sure you want to delete \"$name\"?\n\nThis will permanently remove the skill and its progress history."
                    },
                    color = Color(0xFFCBD5E1),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirm = false },
                    modifier = Modifier.testTag("cancel_delete_skill_button")
                ) {
                    Text(
                        text = if (isUk) "Скасувати" else "Cancel",
                        color = Color(0xFF94A3B8)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteSkill()
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    modifier = Modifier.testTag("confirm_delete_skill_button")
                ) {
                    Text(
                        text = if (isUk) "Видалити" else "Delete",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

@Composable
private fun SectionHeaderRow(
    icon: ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PurpleNeon,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = title,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ProgressSummaryColumn(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF211740))
                .border(1.dp, Color(0xFF4C2D8C).copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PurpleNeon,
                modifier = Modifier.size(17.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = label,
                color = Color(0xFF9CA3AF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = value,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun ProgressHistoryRow(
    skill: Skill,
    record: SkillTrainingRecord,
    isUk: Boolean
) {
    val activityTitle = record.activityName.ifBlank { defaultActivityTitle(skill, isUk) }
    val activityIcon = historyIconForActivity(activityTitle, skill)
    val durationLabel = if (isUk) "${record.minutes} хвилин" else "${record.minutes} minutes"

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(35.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1D1538))
                    .border(1.dp, Color(0xFF3E296B).copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = activityIcon,
                    contentDescription = null,
                    tint = PurpleNeon,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = activityTitle,
                    color = Color.White,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = durationLabel,
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "+${record.xpGained} XP",
                color = PurpleBright,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = formatHistoryDateLabel(record.timestamp, isUk),
                color = Color(0xFF94A3B8),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun StatisticIconRowItem(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PurpleNeon,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = Color(0xFFCBD5E1),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Text(
            text = value,
            color = Color.White,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AddTrainingDialog(
    skill: Skill,
    isUk: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (minutes: Int, xpEarned: Int, activityName: String) -> Unit
) {
    val defaultActivity = defaultActivityTitle(skill, isUk)
    var activityInput by remember { mutableStateOf(defaultActivity) }
    var selectedMinutes by remember { mutableStateOf(30) }
    var selectedXp by remember { mutableStateOf(50) }

    val presets = listOf(
        Triple(15, 25, if (isUk) "15 хв • +25 XP" else "15m • +25 XP"),
        Triple(30, 50, if (isUk) "30 хв • +50 XP" else "30m • +50 XP"),
        Triple(45, 75, if (isUk) "45 хв • +75 XP" else "45m • +75 XP"),
        Triple(60, 100, if (isUk) "60 хв • +100 XP" else "60m • +100 XP")
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("skill_detail_dialog"),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF0C0E1B),
            border = BorderStroke(1.dp, Color(0xFF3E296B).copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color(0xFF211740)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = PurpleNeon,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = if (isUk) "Додати тренування" else "Add Training",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF171A2E))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isUk) "Назва активності" else "Activity Name",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    OutlinedTextField(
                        value = activityInput,
                        onValueChange = { activityInput = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = defaultActivity,
                                color = Color(0xFF64748B)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PurpleNeon,
                            unfocusedBorderColor = Color(0xFF272B47),
                            focusedContainerColor = Color(0xFF121426),
                            unfocusedContainerColor = Color(0xFF121426),
                            cursorColor = PurpleNeon
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isUk) "Тривалість та нагорода XP" else "Duration & XP Reward",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.take(2).forEach { (mins, xp, label) ->
                            val isSelected = selectedMinutes == mins
                            Surface(
                                onClick = {
                                    selectedMinutes = mins
                                    selectedXp = xp
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFF351B6B) else Color(0xFF131628),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) PurpleNeon else Color(0xFF272B47)
                                )
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) Color.White else Color(0xFFCBD5E1),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.drop(2).forEach { (mins, xp, label) ->
                            val isSelected = selectedMinutes == mins
                            Surface(
                                onClick = {
                                    selectedMinutes = mins
                                    selectedXp = xp
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFF351B6B) else Color(0xFF131628),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) PurpleNeon else Color(0xFF272B47)
                                )
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) Color.White else Color(0xFFCBD5E1),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val title = activityInput.trim().ifBlank { defaultActivity }
                        onConfirm(selectedMinutes, selectedXp, title)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("submit_practice_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF7C3AED), Color(0xFF9333EA))
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(1.dp, PurpleBright.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isUk) {
                                "Додати ($selectedMinutes хв • +$selectedXp XP)"
                            } else {
                                "Log Training ($selectedMinutes min • +$selectedXp XP)"
                            },
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AllTrainingHistoryDialog(
    skill: Skill,
    records: List<SkillTrainingRecord>,
    isUk: Boolean,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.72f),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF0C0E1B),
            border = BorderStroke(1.dp, Color(0xFF3E296B).copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeaderRow(
                        icon = Icons.Default.History,
                        title = if (isUk) "Вся історія" else "Progress History"
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF171A2E))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    records.forEachIndexed { idx, record ->
                        if (idx > 0) {
                            HorizontalDivider(color = DividerDark)
                        }
                        ProgressHistoryRow(
                            skill = skill,
                            record = record,
                            isUk = isUk
                        )
                    }
                }
            }
        }
    }
}

private fun tagIconForLabel(label: String): ImageVector {
    return when (label.trim().lowercase(Locale.ROOT)) {
        "sport", "спорт", "fitness" -> Icons.Default.DirectionsRun
        "health", "здоров'я", "vitality" -> Icons.Default.FavoriteBorder
        "career", "кар'єра", "work" -> Icons.Default.WorkOutline
        "knowledge", "знання", "language", "мова", "learning" -> Icons.AutoMirrored.Filled.MenuBook
        "mind", "розум", "focus" -> Icons.Default.Psychology
        "life", "життя" -> Icons.Default.AutoAwesome
        "discipline", "дисципліна" -> Icons.Default.Shield
        "social", "спілкування" -> Icons.Default.Groups
        "wealth", "фінанси", "finance" -> Icons.Default.AccountBalanceWallet
        else -> Icons.Default.LocalOffer
    }
}

private fun defaultActivityTitle(skill: Skill, isUk: Boolean): String {
    return when (skill.id) {
        "workouts" -> if (isUk) "Тренування" else "Workout"
        else -> skill.localizedName(isUk)
    }
}

private fun historyIconForActivity(activityName: String, skill: Skill): ImageVector {
    val lower = activityName.lowercase(Locale.ROOT)
    return when {
        "box" in lower || "бокс" in lower || "spar" in lower -> Icons.Default.SportsMma
        "run" in lower || "біг" in lower || "sprint" in lower -> Icons.Default.DirectionsRun
        "cook" in lower || "meal" in lower || "кулін" in lower -> Icons.Default.Restaurant
        "code" in lower || "kotlin" in lower || "program" in lower || "algo" in lower -> Icons.Default.Code
        "read" in lower || "book" in lower || "чит" in lower -> Icons.AutoMirrored.Filled.MenuBook
        "speak" in lower || "vocab" in lower || "lang" in lower || "conv" in lower -> Icons.Default.Translate
        skill.id == "workouts" || skill.id == "running" -> Icons.Default.FitnessCenter
        skill.id == "cooking" -> Icons.Default.Restaurant
        skill.id == "programming" || skill.id == "coding" -> Icons.Default.Code
        skill.id == "reading" -> Icons.AutoMirrored.Filled.MenuBook
        skill.id == "boxing" -> Icons.Default.SportsMma
        skill.id == "finance" -> Icons.Default.AccountBalanceWallet
        skill.id == "design" -> Icons.Default.Palette
        skill.id == "car_maintenance" -> Icons.Default.Build
        else -> Icons.Default.Bolt
    }
}

private fun formatHistoryDateLabel(timestamp: Long, isUk: Boolean): String {
    if (timestamp <= 0L) return if (isUk) "Нещодавно" else "Recently"
    val nowCal = Calendar.getInstance()
    val recCal = Calendar.getInstance().apply { timeInMillis = timestamp }

    val nowDay = nowCal.get(Calendar.YEAR) * 366 + nowCal.get(Calendar.DAY_OF_YEAR)
    val recDay = recCal.get(Calendar.YEAR) * 366 + recCal.get(Calendar.DAY_OF_YEAR)
    val diffDays = nowDay - recDay

    return when {
        diffDays <= 0 -> if (isUk) "Сьогодні" else "Today"
        diffDays == 1 -> if (isUk) "Вчора" else "Yesterday"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(timestamp))
    }
}

private fun formatCreatedDate(timestamp: Long): String {
    if (timestamp <= 0L) return "—"
    return SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(timestamp))
}
