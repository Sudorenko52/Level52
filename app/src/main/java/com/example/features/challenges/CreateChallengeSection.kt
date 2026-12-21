package com.example.features.challenges

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.localization.AppLanguage
import com.example.localization.ChallengeStrings
import com.example.localization.LanguageManager
import com.example.models.*
import com.example.utils.PlannerDateHelper
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateChallengeTabContent(
    todayIso: String,
    onCreateChallenge: (
        title: String,
        description: String,
        icon: String,
        category: ChallengeCategory,
        difficulty: ChallengeDifficulty,
        startDateIso: String,
        endDateIso: String,
        objectives: List<ChallengeObjective>,
        rewards: List<ChallengeReward>,
        notificationsEnabled: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang by LanguageManager.currentLanguage.collectAsState()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("trophy") }
    var selectedCategory by remember { mutableStateOf(ChallengeCategory.DISCIPLINE) }
    var selectedDifficulty by remember { mutableStateOf(ChallengeDifficulty.HARD) }

    var durationPreset by remember { mutableIntStateOf(30) }
    var startDateIso by remember(todayIso) { mutableStateOf(todayIso) }
    var endDateIso by remember(todayIso) { mutableStateOf(PlannerDateHelper.addDays(todayIso, 29)) }

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    var objectives by remember {
        mutableStateOf(
            listOf(
                ChallengeObjective(
                    id = "obj_init_${UUID.randomUUID()}",
                    challengeId = "",
                    title = "Complete 30 Tasks",
                    description = "Tracked automatically from Tasks",
                    type = ObjectiveType.COMPLETION,
                    sourceModule = ChallengeSourceModule.TASKS,
                    sourceMetric = ChallengeSourceMetric.TASK_COMPLETED,
                    targetValue = 30.0,
                    unit = "tasks",
                    weight = 1f,
                    iconName = "check"
                )
            )
        )
    }

    var xpReward by remember { mutableStateOf("500") }
    var coinsReward by remember { mutableStateOf("300") }
    var titleReward by remember { mutableStateOf("") }
    var badgeReward by remember { mutableStateOf("") }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var showAddObjectiveDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val iconOptions = listOf("trophy", "fitness", "shield", "check", "book", "wallet", "timer", "flame", "spark", "star")
    val durationPresets = listOf(7, 30, 60, 90)
    val accent = Color(selectedCategory.accentHex)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Basic Information Card
        SectionCard(title = ChallengeStrings.basicInfoHeader(lang)) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    validationError = null
                },
                label = { Text(ChallengeStrings.challengeNameLabel(lang), color = Color(0xFF94A3B8), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                singleLine = true,
                colors = darkFieldColors(accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_challenge_title_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(ChallengeStrings.descriptionLabel(lang), color = Color(0xFF94A3B8)) },
                minLines = 2,
                maxLines = 4,
                colors = darkFieldColors(accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_challenge_desc_input")
            )

            Text(ChallengeStrings.iconLabel(lang), color = Color(0xFFCBD5E1), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(iconOptions) { key ->
                    val isSel = selectedIcon == key
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSel) accent.copy(alpha = 0.22f) else Color(0xFF16182A))
                            .border(1.dp, if (isSel) accent else Color(0xFF252840), RoundedCornerShape(12.dp))
                            .clickable { selectedIcon = key },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = challengeIconVector(key),
                            contentDescription = key,
                            tint = if (isSel) accent else Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Category horizontal scroll chips (never clipped!)
            Text(ChallengeStrings.categoryLabelHeader(lang), color = Color(0xFFCBD5E1), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_category_chips_row")
            ) {
                items(ChallengeCategory.selectableCategories) { cat ->
                    val isSel = selectedCategory == cat
                    val catColor = Color(cat.accentHex)
                    Box(
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) catColor.copy(alpha = 0.22f) else Color(0xFF16182A))
                            .border(1.dp, if (isSel) catColor else Color(0xFF252840), RoundedCornerShape(10.dp))
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ChallengeStrings.categoryLabel(cat, lang),
                            color = if (isSel) catColor else Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Difficulty adaptive FlowRow chips (fits 1 row on wide screens, wraps cleanly on narrow 320dp screens without squishing "Intermediate")
            Text(ChallengeStrings.difficultyLabelHeader(lang), color = Color(0xFFCBD5E1), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_difficulty_chips_row"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChallengeDifficulty.entries.forEach { diff ->
                    val isSel = selectedDifficulty == diff
                    val diffColor = Color(diff.colorHex)
                    Box(
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) diffColor.copy(alpha = 0.22f) else Color(0xFF16182A))
                            .border(1.dp, if (isSel) diffColor else Color(0xFF252840), RoundedCornerShape(10.dp))
                            .clickable { selectedDifficulty = diff }
                            .padding(horizontal = 13.dp, vertical = 9.dp)
                            .testTag("difficulty_chip_${diff.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ChallengeStrings.difficultyLabel(diff, lang),
                            color = if (isSel) diffColor else Color(0xFF94A3B8),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // Duration & Dates Card (real ISO local dates only)
        SectionCard(title = ChallengeStrings.durationDatesHeader(lang)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                durationPresets.forEach { days ->
                    val isSel = durationPreset == days
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) accent.copy(alpha = 0.22f) else Color(0xFF16182A))
                            .border(1.dp, if (isSel) accent else Color(0xFF252840), RoundedCornerShape(10.dp))
                            .clickable {
                                durationPreset = days
                                endDateIso = PlannerDateHelper.addDays(startDateIso, days - 1)
                                validationError = null
                            }
                            .padding(vertical = 10.dp)
                            .testTag("duration_preset_$days"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${days}${if (lang == AppLanguage.UK) "д" else "d"}",
                            color = if (isSel) accent else Color(0xFF94A3B8),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DateBoxButton(
                    label = ChallengeStrings.startDateLabel(lang),
                    isoDate = startDateIso,
                    onClick = { showStartDatePicker = true },
                    modifier = Modifier.weight(1f)
                )
                DateBoxButton(
                    label = ChallengeStrings.endDateLabel(lang),
                    isoDate = endDateIso,
                    onClick = { showEndDatePicker = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Objectives Card
        SectionCard(
            title = "${ChallengeStrings.objectivesHeader(lang)} (${objectives.size})",
            headerAction = {
                TextButton(
                    onClick = { showAddObjectiveDialog = true },
                    modifier = Modifier.testTag("add_objective_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = ChallengeStrings.addObjectiveLabel(lang),
                        color = accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        ) {
            if (objectives.isEmpty()) {
                Text(
                    text = if (lang == AppLanguage.UK) "Додайте щонайменше одну ціль, пов'язану з модулями LevelUP."
                    else "Add at least one objective connected to your LevelUP modules.",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )
            } else {
                objectives.forEach { obj ->
                    val modColor = Color(obj.sourceModule.accentHex)
                    val targetUnitLocalized = ChallengeStrings.localizeUnit(obj.unit, obj.targetValue, lang)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF15182B), RoundedCornerShape(12.dp))
                            .border(1.dp, modColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = obj.title,
                                color = Color.White,
                                fontSize = 13.5.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${ChallengeStrings.sourceModuleLabel(obj.sourceModule, lang)} → ${obj.sourceMetric.displayName} • ${obj.targetValue.toInt()} $targetUnitLocalized",
                                color = modColor,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { objectives = objectives.filterNot { it.id == obj.id } },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("delete_objective_${obj.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Remove objective",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Rewards Card
        SectionCard(title = ChallengeStrings.rewardsHeader(lang)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = xpReward,
                    onValueChange = { xpReward = it.filter { c -> c.isDigit() } },
                    label = { Text("XP", color = Color(0xFF94A3B8)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = darkFieldColors(accent),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = coinsReward,
                    onValueChange = { coinsReward = it.filter { c -> c.isDigit() } },
                    label = { Text(ChallengeStrings.coinsWord(lang), color = Color(0xFF94A3B8)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = darkFieldColors(accent),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = titleReward,
                    onValueChange = { titleReward = it },
                    label = { Text(ChallengeStrings.optionalTitleLabel(lang), color = Color(0xFF94A3B8), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                    colors = darkFieldColors(accent),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = badgeReward,
                    onValueChange = { badgeReward = it },
                    label = { Text(ChallengeStrings.optionalBadgeLabel(lang), color = Color(0xFF94A3B8), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                    colors = darkFieldColors(accent),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(ChallengeStrings.milestoneNotificationsLabel(lang), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(ChallengeStrings.milestoneNotificationsSub(lang), color = Color(0xFF94A3B8), fontSize = 11.sp, lineHeight = 15.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent)
                )
            }
        }

        if (validationError != null) {
            Text(
                text = validationError!!,
                color = Color(0xFFEF4444),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Button(
            onClick = {
                val xpInt = (xpReward.toIntOrNull() ?: 0)
                val coinsInt = (coinsReward.toIntOrNull() ?: 0)
                if (title.isBlank()) {
                    validationError = if (lang == AppLanguage.UK) "Введіть назву челенджу." else "Please enter a Challenge name."
                    return@Button
                }
                if (objectives.isEmpty()) {
                    validationError = if (lang == AppLanguage.UK) "Додайте щонайменше одну ціль." else "Add at least one objective."
                    return@Button
                }
                if (endDateIso < startDateIso) {
                    validationError = if (lang == AppLanguage.UK) "Дата завершення не може бути раніше дати початку." else "End date must be on or after start date."
                    return@Button
                }
                if (xpInt < 0 || coinsInt < 0) {
                    validationError = if (lang == AppLanguage.UK) "XP та монети не можуть бути від'ємними." else "XP and Coins cannot be negative."
                    return@Button
                }

                val rewards = buildList {
                    if (xpInt > 0) add(ChallengeReward("rw_xp_${UUID.randomUUID()}", ChallengeRewardType.XP, xpInt.toString()))
                    if (coinsInt > 0) add(ChallengeReward("rw_coins_${UUID.randomUUID()}", ChallengeRewardType.COINS, coinsInt.toString()))
                    if (titleReward.isNotBlank()) add(ChallengeReward("rw_title_${UUID.randomUUID()}", ChallengeRewardType.TITLE, titleReward.trim()))
                    if (badgeReward.isNotBlank()) add(ChallengeReward("rw_badge_${UUID.randomUUID()}", ChallengeRewardType.BADGE, badgeReward.trim()))
                }

                onCreateChallenge(
                    title.trim(),
                    description.ifBlank {
                        if (lang == AppLanguage.UK) "Персональний челендж (${ChallengeStrings.categoryLabel(selectedCategory, lang)}) на базі модулів LevelUP."
                        else "Custom ${selectedCategory.displayName} challenge powered by LevelUP modules."
                    },
                    selectedIcon,
                    selectedCategory,
                    selectedDifficulty,
                    startDateIso,
                    endDateIso,
                    objectives,
                    rewards,
                    notificationsEnabled
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("submit_create_challenge_button")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(Color(0xFF8D6EFD), accent))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ChallengeStrings.createChallengeCta(lang),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }

    // Add Objective 3-Step Dialog
    if (showAddObjectiveDialog) {
        AddObjectiveDialog(
            lang = lang,
            onDismiss = { showAddObjectiveDialog = false },
            onAdd = { newObjective ->
                objectives = objectives + newObjective
                showAddObjectiveDialog = false
            }
        )
    }

    if (showStartDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = PlannerDateHelper.localIsoToUtcMidnightMillis(startDateIso)
        )
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { utcMs ->
                        val picked = PlannerDateHelper.utcMidnightMillisToIso(utcMs)
                        startDateIso = picked
                        if (durationPreset > 0) {
                            endDateIso = PlannerDateHelper.addDays(picked, durationPreset - 1)
                        }
                        validationError = null
                    }
                    showStartDatePicker = false
                }) { Text("OK", color = accent) }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) { Text(ChallengeStrings.cancelLabel(lang)) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showEndDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = PlannerDateHelper.localIsoToUtcMidnightMillis(endDateIso)
        )
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { utcMs ->
                        endDateIso = PlannerDateHelper.utcMidnightMillisToIso(utcMs)
                        durationPreset = 0
                        validationError = null
                    }
                    showEndDatePicker = false
                }) { Text("OK", color = accent) }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) { Text(ChallengeStrings.cancelLabel(lang)) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddObjectiveDialog(
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onAdd: (ChallengeObjective) -> Unit
) {
    var selectedModule by remember { mutableStateOf(ChallengeSourceModule.SPORT) }
    val availableMetrics = remember(selectedModule) { ChallengeSourceMetric.metricsForModule(selectedModule) }
    var selectedMetric by remember(selectedModule) { mutableStateOf(availableMetrics.first()) }
    var selectedType by remember(selectedMetric) { mutableStateOf(selectedMetric.defaultType) }
    var targetText by remember(selectedMetric) {
        mutableStateOf(
            when (selectedMetric) {
                ChallengeSourceMetric.MONEY_SAVED -> "5000"
                ChallengeSourceMetric.FOCUS_MINUTES -> "600"
                ChallengeSourceMetric.SKILL_XP_GAINED -> "500"
                else -> "20"
            }
        )
    }
    var customUnit by remember(selectedMetric) { mutableStateOf(selectedMetric.defaultUnit) }
    var customTitle by remember(selectedMetric) { mutableStateOf("") }

    val modAccent = Color(selectedModule.accentHex)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
            border = BorderStroke(1.dp, modAccent.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = ChallengeStrings.addObjectiveLabel(lang),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                // Step 1: Source Module
                Text(
                    text = if (lang == AppLanguage.UK) "Крок 1 • Джерело (Модуль)" else "Step 1 • Source Module",
                    color = modAccent,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(ChallengeSourceModule.entries) { module ->
                        val isSel = selectedModule == module
                        val col = Color(module.accentHex)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) col.copy(alpha = 0.22f) else Color(0xFF171A2D))
                                .border(1.dp, if (isSel) col else Color(0xFF262942), RoundedCornerShape(10.dp))
                                .clickable { selectedModule = module }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("objective_source_${module.name.lowercase()}")
                        ) {
                            Text(
                                text = ChallengeStrings.sourceModuleLabel(module, lang),
                                color = if (isSel) col else Color(0xFFCBD5E1),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // Step 2: Metric
                Text(
                    text = if (lang == AppLanguage.UK) "Крок 2 • Метрика" else "Step 2 • Metric",
                    color = modAccent,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    availableMetrics.forEach { metric ->
                        val isSel = selectedMetric == metric
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) modAccent.copy(alpha = 0.18f) else Color(0xFF171A2D))
                                .border(1.dp, if (isSel) modAccent else Color(0xFF262942), RoundedCornerShape(10.dp))
                                .clickable { selectedMetric = metric }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(metric.displayName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(metric.defaultUnit, color = Color(0xFF94A3B8), fontSize = 11.sp, maxLines = 1, softWrap = false)
                        }
                    }
                }

                // Step 3: Target & Mode
                Text(
                    text = if (lang == AppLanguage.UK) "Крок 3 • Ціль і тип" else "Step 3 • Target & Type",
                    color = modAccent,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ObjectiveType.entries.forEach { type ->
                        val isSel = selectedType == type
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) modAccent.copy(alpha = 0.22f) else Color(0xFF171A2D))
                                .border(1.dp, if (isSel) modAccent else Color(0xFF262942), RoundedCornerShape(8.dp))
                                .clickable { selectedType = type }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = type.displayName,
                                color = if (isSel) modAccent else Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { targetText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text(if (lang == AppLanguage.UK) "Ціль" else "Target", color = Color(0xFF94A3B8)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = darkFieldColors(modAccent),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("objective_target_input")
                    )
                    OutlinedTextField(
                        value = customUnit,
                        onValueChange = { customUnit = it },
                        label = { Text(if (lang == AppLanguage.UK) "Од." else "Unit", color = Color(0xFF94A3B8)) },
                        singleLine = true,
                        colors = darkFieldColors(modAccent),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = customTitle,
                    onValueChange = { customTitle = it },
                    label = { Text(if (lang == AppLanguage.UK) "Назва (опц.)" else "Title (optional)", color = Color(0xFF94A3B8)) },
                    singleLine = true,
                    colors = darkFieldColors(modAccent),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(ChallengeStrings.cancelLabel(lang), color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val target = targetText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 10.0
                            val autoTitle = customTitle.ifBlank {
                                "${selectedMetric.displayName} (${target.toInt()} ${customUnit.ifBlank { selectedMetric.defaultUnit }})"
                            }
                            onAdd(
                                ChallengeObjective(
                                    id = "obj_${UUID.randomUUID()}",
                                    challengeId = "",
                                    title = autoTitle,
                                    description = "Tracked automatically via ${selectedModule.displayName}",
                                    type = selectedType,
                                    sourceModule = selectedModule,
                                    sourceMetric = selectedMetric,
                                    targetValue = target,
                                    unit = customUnit.ifBlank { selectedMetric.defaultUnit },
                                    currency = if (selectedMetric == ChallengeSourceMetric.MONEY_SAVED) customUnit.ifBlank { "Kč" } else "",
                                    frequency = when (selectedType) {
                                        ObjectiveType.DAILY -> "DAILY"
                                        ObjectiveType.WEEKLY -> "WEEKLY"
                                        else -> "TOTAL"
                                    },
                                    dailyThreshold = if (selectedMetric == ChallengeSourceMetric.READING_TIME) 20.0 else if (selectedType == ObjectiveType.WEEKLY) 4.0 else 1.0,
                                    iconName = when (selectedModule) {
                                        ChallengeSourceModule.SPORT -> "fitness"
                                        ChallengeSourceModule.TASKS -> "check"
                                        ChallengeSourceModule.FOCUS -> "timer"
                                        ChallengeSourceModule.WEALTH -> "wallet"
                                        ChallengeSourceModule.STREAKS -> "flame"
                                        ChallengeSourceModule.SKILLS -> "spark"
                                        ChallengeSourceModule.NUTRITION -> "heart"
                                        else -> "star"
                                    }
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = modAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("confirm_add_objective_button")
                    ) {
                        Text(
                            text = if (lang == AppLanguage.UK) "Додати" else "Add",
                            color = Color(0xFF060913),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
        border = BorderStroke(1.dp, Color(0xFF202338)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                headerAction?.invoke()
            }
            content()
        }
    }
}

@Composable
private fun DateBoxButton(
    label: String,
    isoDate: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF16182A))
            .border(1.dp, Color(0xFF252840), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            color = Color(0xFF94A3B8),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(14.dp))
            Text(
                text = isoDate,
                color = Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun darkFieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = accent,
    unfocusedBorderColor = Color(0xFF252840),
    cursorColor = accent
)
