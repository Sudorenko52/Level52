package com.example.features.challenges

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.localization.ChallengeStrings
import com.example.localization.LanguageManager
import com.example.models.*
import com.example.services.challenges.WinterArcEvaluator
import com.example.ui.components.getTopSafePadding
import com.example.utils.PlannerDateHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WinterArcRulesTab(
    challenge: Challenge,
    lang: AppLanguage,
    onOpenRuleDetail: (objectiveId: String) -> Unit
) {
    val grouped = remember(challenge.objectives) {
        RuleGroup.entries.mapNotNull { group ->
            val items = challenge.objectives.filter { it.ruleGroup == group }
            if (items.isEmpty()) null else group to items
        }
    }
    val ungrouped = remember(challenge.objectives) {
        challenge.objectives.filter { it.ruleGroup == null }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        grouped.forEach { (group, objectives) ->
            val groupAccent = Color(group.accentHex)
            val completedToday = objectives.count { it.dailyStatus == DailyRuleStatus.COMPLETED }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("winter_rule_group_${group.name.lowercase()}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(16.dp)
                                .background(groupAccent, RoundedCornerShape(2.dp))
                        )
                        Text(
                            text = ChallengeStrings.ruleGroupTitle(group, lang),
                            color = groupAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "$completedToday / ${objectives.size}",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                objectives.forEach { objective ->
                    WinterArcRuleCard(
                        objective = objective,
                        groupAccent = groupAccent,
                        lang = lang,
                        onClick = { onOpenRuleDetail(objective.id) }
                    )
                }
            }
        }

        if (ungrouped.isNotEmpty()) {
            ungrouped.forEach { objective ->
                WinterArcRuleCard(
                    objective = objective,
                    groupAccent = Color(objective.sourceModule.accentHex),
                    lang = lang,
                    onClick = { onOpenRuleDetail(objective.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WinterArcRuleCard(
    objective: ChallengeObjective,
    groupAccent: Color,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val statusColor = dailyStatusColor(objective.dailyStatus)
    val badgeText = objective.statusBadgeText.ifBlank { ChallengeStrings.notRecordedBadge(lang) }
    val progressFormatted = remember(objective.currentValue, objective.targetValue, objective.unit, objective.currency, lang) {
        ChallengeStrings.formatObjectiveProgress(objective, lang)
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("winter_rule_card_${objective.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
        border = BorderStroke(
            1.dp,
            if (objective.dailyStatus == DailyRuleStatus.COMPLETED) Color(0xFF10B981).copy(alpha = 0.48f)
            else if (objective.dailyStatus == DailyRuleStatus.VIOLATED) Color(0xFFEF4444).copy(alpha = 0.48f)
            else Color(0xFF202338)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(groupAccent.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                        .border(1.dp, groupAccent.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = challengeIconVector(objective.iconName),
                        contentDescription = ChallengeStrings.localizedRuleTitle(objective, lang),
                        tint = groupAccent,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = ChallengeStrings.localizedRuleTitle(objective, lang),
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (objective.isPrivate) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Private",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    Text(
                        text = ChallengeStrings.localizedRuleDesc(objective, lang),
                        color = Color(0xFF94A3B8),
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open rule details",
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(20.dp)
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(7.dp))
                        .border(1.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(7.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = statusColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Box(
                    modifier = Modifier
                        .background(Color(0xFF181B30), RoundedCornerShape(7.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = ChallengeStrings.sourceModuleLabel(objective.sourceModule, lang),
                        color = Color(objective.sourceModule.accentHex),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Text(
                    text = progressFormatted,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
            }

            LinearProgressIndicator(
                progress = { objective.progressRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (objective.completed) Color(0xFF10B981) else groupAccent,
                trackColor = Color(0xFF1B1E32)
            )

            if (objective.detailNote.isNotBlank()) {
                Text(
                    text = objective.detailNote,
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WinterArcRuleDetailScreen(
    challenge: Challenge,
    objective: ChallengeObjective,
    todayIso: String,
    periodRecords: List<ObjectivePeriodRecord>,
    manualCheckIns: List<ManualCheckIn>,
    weeklyReviews: List<WeeklyReview>,
    weekPeriods: List<ChallengeWeekPeriod>,
    socialMediaUsage: SocialMediaDailyUsage,
    onBack: () -> Unit,
    onLogManualSleep: (dateIso: String, hours: Int, minutes: Int) -> Unit,
    onLogManualReading: (dateIso: String, minutes: Int) -> Unit,
    onLogManualCzech: (dateIso: String, minutes: Int) -> Unit,
    onLogManualSocialMedia: (dateIso: String, tiktokMin: Int, instaMin: Int) -> Unit,
    onUpdateSocialMediaLimits: (SocialMediaLimitsConfig) -> Unit,
    onRefreshUsageStats: () -> Unit,
    onOpenUsageAccessSettings: () -> Boolean,
    onSubmitManualCheckIn: (dateIso: String, status: CheckInStatus, note: String) -> Unit,
    onOpenWeeklyReview: (weekNumber: Int) -> Unit
) {
    BackHandler(onBack = onBack)

    val lang by LanguageManager.currentLanguage.collectAsState()
    val isUk = lang == AppLanguage.UK
    val groupAccent = Color(objective.ruleGroup?.accentHex ?: objective.sourceModule.accentHex)
    val topSafe = getTopSafePadding(8.dp)

    var showSleepDialog by remember { mutableStateOf(false) }
    var showReadingDialog by remember { mutableStateOf(false) }
    var showCzechDialog by remember { mutableStateOf(false) }
    var showSocialLogDialog by remember { mutableStateOf(false) }
    var showSocialLimitsDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090A0F))
            .testTag("winter_rule_detail_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = topSafe, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onBack)
                        .padding(vertical = 8.dp, horizontal = 6.dp)
                        .testTag("winter_rule_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = ChallengeStrings.localizedRuleTitle(objective, lang),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Summary Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101222)),
                border = BorderStroke(1.dp, groupAccent.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(groupAccent.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = challengeIconVector(objective.iconName),
                                    contentDescription = null,
                                    tint = groupAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = objective.ruleGroup?.let { ChallengeStrings.ruleGroupTitle(it, lang) }
                                        ?: ChallengeStrings.sourceModuleLabel(objective.sourceModule, lang),
                                    color = groupAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = ChallengeStrings.localizedRuleTitle(objective, lang),
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        val statusColor = dailyStatusColor(objective.dailyStatus)
                        Box(
                            modifier = Modifier
                                .background(statusColor.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
                                .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = objective.statusBadgeText.ifBlank { ChallengeStrings.notRecordedBadge(lang) },
                                color = statusColor,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Text(
                        text = ChallengeStrings.localizedRuleDesc(objective, lang),
                        color = Color(0xFFCBD5E1),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = ChallengeStrings.formatObjectiveProgress(objective, lang),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = ChallengeStrings.formatPercent1Decimal(objective.progressRatio),
                            color = groupAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { objective.progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (objective.completed) Color(0xFF10B981) else groupAccent,
                        trackColor = Color(0xFF1B1E32)
                    )

                    if (objective.detailNote.isNotBlank()) {
                        Text(
                            text = objective.detailNote,
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Context-specific Interactive Action Panel
            when (objective.sourceMetric) {
                ChallengeSourceMetric.SLEEP_DURATION -> {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                        border = BorderStroke(1.dp, Color(0xFF202338))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isUk) "РУЧНИЙ ЗАПИС СНУ" else "LOG SLEEP ENTRY",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (isUk) "Сон зберігається безпосередньо у модулі Medical (VitalRecord)."
                                else "Sleep entries are written directly to Medical (VitalRecord).",
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = { showSleepDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = groupAccent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("manual_sleep_log_btn")
                            ) {
                                Text(
                                    text = if (isUk) "Додати запис сну" else "Log Sleep",
                                    color = Color(0xFF060913),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                ChallengeSourceMetric.READING_DURATION -> {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                        border = BorderStroke(1.dp, Color(0xFF202338))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isUk) "ШВИДКИЙ ЗАПИС ЧИТАННЯ" else "QUICK LOG READING",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (isUk) "Сесії додаються у реальний модуль Focus з категорією Reading."
                                else "Adds a real completed Focus session under category Reading.",
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = { showReadingDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = groupAccent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("manual_reading_log_btn")
                            ) {
                                Text(
                                    text = if (isUk) "Записати хвилини читання" else "Log Reading Session",
                                    color = Color(0xFF060913),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                ChallengeSourceMetric.CZECH_LEARNING_DURATION -> {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                        border = BorderStroke(1.dp, Color(0xFF202338))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isUk) "ШВИДКИЙ ЗАПИС ЧЕСЬКОЇ МОВИ" else "QUICK LOG CZECH LEARNING",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (isUk) "Оновлює Focus (Czech Learning) та навичку Чеська без подвійного обліку."
                                else "Logs to Focus (Czech Learning) and Skills without double-counting.",
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = { showCzechDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = groupAccent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("manual_czech_log_btn")
                            ) {
                                Text(
                                    text = if (isUk) "Записати практику чеської" else "Log Czech Study",
                                    color = Color(0xFF060913),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                ChallengeSourceMetric.SOCIAL_MEDIA_LIMITS -> {
                    SocialMediaControlPanel(
                        usage = socialMediaUsage,
                        accent = groupAccent,
                        isUk = isUk,
                        onOpenUsageAccess = { onOpenUsageAccessSettings() },
                        onRefreshUsage = onRefreshUsageStats,
                        onOpenEditLimits = { showSocialLimitsDialog = true },
                        onOpenManualLog = { showSocialLogDialog = true }
                    )
                }

                ChallengeSourceMetric.NO_SUGAR_COMPLIANCE,
                ChallengeSourceMetric.NO_FAST_FOOD_COMPLIANCE,
                ChallengeSourceMetric.NO_NNN_COMPLIANCE -> {
                    ManualCheckInPanel(
                        challenge = challenge,
                        objective = objective,
                        todayIso = todayIso,
                        manualCheckIns = manualCheckIns,
                        isUk = isUk,
                        lang = lang,
                        onSubmit = onSubmitManualCheckIn
                    )
                }

                ChallengeSourceMetric.WEEKLY_REVIEW_COMPLETED -> {
                    WeeklyReviewListPanel(
                        weekPeriods = weekPeriods,
                        existingReviews = weeklyReviews,
                        accent = groupAccent,
                        isUk = isUk,
                        lang = lang,
                        onOpenWeeklyReview = onOpenWeeklyReview
                    )
                }

                ChallengeSourceMetric.WEEKLY_EXPENSES -> {
                    WeeklyBudgetBreakdownPanel(
                        periodRecords = periodRecords,
                        isUk = isUk,
                        lang = lang
                    )
                }

                else -> Unit
            }

            // Period History List (newest first)
            val sortedRecords = remember(periodRecords) {
                periodRecords.sortedByDescending { it.periodStart }
            }
            if (sortedRecords.isNotEmpty() && objective.sourceMetric != ChallengeSourceMetric.WEEKLY_REVIEW_COMPLETED) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isUk) "ІСТОРІЯ ЗА ПЕРІОДАМИ" else "PERIOD HISTORY",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    sortedRecords.take(30).forEach { rec ->
                        val recColor = dailyStatusColor(rec.status)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                            border = BorderStroke(1.dp, Color(0xFF1E2238))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (rec.periodStart == rec.periodEnd) rec.periodStart else "${rec.periodKey} (${rec.periodStart} – ${rec.periodEnd})",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (rec.detailNote.isNotBlank()) {
                                        Text(
                                            text = rec.detailNote,
                                            color = Color(0xFF94A3B8),
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .background(recColor.copy(alpha = 0.14f), RoundedCornerShape(7.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = rec.status.name.replace('_', ' '),
                                        color = recColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSleepDialog) {
        SleepLogDialog(
            defaultDateIso = todayIso,
            isUk = isUk,
            onDismiss = { showSleepDialog = false },
            onConfirm = { dateIso, hours, mins ->
                showSleepDialog = false
                onLogManualSleep(dateIso, hours, mins)
            }
        )
    }

    if (showReadingDialog) {
        FocusMinutesDialog(
            title = if (isUk) "Додати читання" else "Log Reading Session",
            defaultDateIso = todayIso,
            defaultMinutes = 15,
            isUk = isUk,
            onDismiss = { showReadingDialog = false },
            onConfirm = { dateIso, mins ->
                showReadingDialog = false
                onLogManualReading(dateIso, mins)
            }
        )
    }

    if (showCzechDialog) {
        FocusMinutesDialog(
            title = if (isUk) "Додати вивчення чеської" else "Log Czech Study",
            defaultDateIso = todayIso,
            defaultMinutes = 15,
            isUk = isUk,
            onDismiss = { showCzechDialog = false },
            onConfirm = { dateIso, mins ->
                showCzechDialog = false
                onLogManualCzech(dateIso, mins)
            }
        )
    }

    if (showSocialLogDialog) {
        SocialMediaManualLogDialog(
            defaultDateIso = todayIso,
            initialUsage = socialMediaUsage,
            isUk = isUk,
            onDismiss = { showSocialLogDialog = false },
            onConfirm = { dateIso, tiktokMin, instaMin ->
                showSocialLogDialog = false
                onLogManualSocialMedia(dateIso, tiktokMin, instaMin)
            }
        )
    }

    if (showSocialLimitsDialog) {
        SocialMediaLimitsDialog(
            currentLimits = socialMediaUsage.limits,
            isUk = isUk,
            onDismiss = { showSocialLimitsDialog = false },
            onConfirm = { config ->
                showSocialLimitsDialog = false
                onUpdateSocialMediaLimits(config)
            }
        )
    }
}

@Composable
private fun SocialMediaControlPanel(
    usage: SocialMediaDailyUsage,
    accent: Color,
    isUk: Boolean,
    onOpenUsageAccess: () -> Unit,
    onRefreshUsage: () -> Unit,
    onOpenEditLimits: () -> Unit,
    onOpenManualLog: () -> Unit
) {
    val permColor = if (usage.hasUsagePermission) Color(0xFF10B981) else Color(0xFFF59E0B)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
            border = BorderStroke(1.dp, permColor.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUk) "ANDROID USAGE ACCESS" else "ANDROID USAGE ACCESS",
                        color = permColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (usage.hasUsagePermission) (if (isUk) "НАДАНО" else "GRANTED")
                        else (if (isUk) "ПОТРІБЕН ДОЗВІЛ" else "PERMISSION NEEDED"),
                        color = permColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = if (isUk) {
                        "TikTok: ${usage.tiktokMinutes} / ${usage.limits.tiktokLimitMinutes} хв • Instagram: ${usage.instagramMinutes} / ${usage.limits.instagramLimitMinutes} хв • Разом: ${usage.combinedMinutes} / ${usage.limits.combinedLimitMinutes} хв"
                    } else {
                        "TikTok: ${usage.tiktokMinutes} / ${usage.limits.tiktokLimitMinutes} min • Instagram: ${usage.instagramMinutes} / ${usage.limits.instagramLimitMinutes} min • Combined: ${usage.combinedMinutes} / ${usage.limits.combinedLimitMinutes} min"
                    },
                    color = Color.White,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!usage.hasUsagePermission) {
                        Button(
                            onClick = onOpenUsageAccess,
                            colors = ButtonDefaults.buttonColors(containerColor = permColor),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .testTag("grant_usage_access_btn")
                        ) {
                            Text(
                                text = if (isUk) "Надати доступ" else "Grant Usage Access",
                                color = Color(0xFF060913),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onRefreshUsage,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, accent),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .testTag("refresh_usage_stats_btn")
                    ) {
                        Text(
                            text = if (isUk) "Оновити" else "Refresh",
                            color = accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenManualLog,
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .testTag("social_media_manual_log_btn")
                    ) {
                        Text(
                            text = if (isUk) "Запис вручну" else "Log Usage",
                            color = Color(0xFF060913),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenEditLimits,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF334155)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .testTag("social_media_edit_limits_btn")
                    ) {
                        Text(
                            text = if (isUk) "Ліміти" else "Edit Limits",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualCheckInPanel(
    challenge: Challenge,
    objective: ChallengeObjective,
    todayIso: String,
    manualCheckIns: List<ManualCheckIn>,
    isUk: Boolean,
    lang: AppLanguage,
    onSubmit: (dateIso: String, status: CheckInStatus, note: String) -> Unit
) {
    val recentDates = remember(todayIso, challenge.startDate) {
        (0..6).map { offset -> PlannerDateHelper.addDays(todayIso, -offset) }
            .filter { it >= challenge.startDate }
            .ifEmpty { listOf(todayIso) }
    }
    var selectedDate by remember(todayIso) { mutableStateOf(todayIso) }
    val existingForDate = remember(manualCheckIns, selectedDate) {
        manualCheckIns.firstOrNull { it.localDate == selectedDate }
    }
    var noteText by remember(selectedDate, existingForDate?.note) {
        mutableStateOf(existingForDate?.note.orEmpty())
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (objective.isPrivate) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151828)),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Private", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                    Text(
                        text = if (isUk) "Приватне правило: ніколи не потрапляє у сповіщення, публічну стрічку чи експорт."
                        else "Strictly private: excluded from notifications, public activity feed, and exports.",
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
            border = BorderStroke(1.dp, Color(0xFF202338))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isUk) "ОБЕРІТЬ ДАТУ ТА СТАТУС" else "SELECT DATE & CHECK-IN",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(recentDates) { dateIso ->
                        val isSel = dateIso == selectedDate
                        val dayStatus = manualCheckIns.firstOrNull { it.localDate == dateIso }?.status ?: CheckInStatus.NOT_RECORDED
                        val borderCol = when {
                            isSel -> Color(0xFF00E5FF)
                            dayStatus == CheckInStatus.COMPLETED -> Color(0xFF10B981).copy(alpha = 0.5f)
                            dayStatus == CheckInStatus.VIOLATED -> Color(0xFFEF4444).copy(alpha = 0.5f)
                            else -> Color(0xFF23273E)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) Color(0xFF00E5FF).copy(alpha = 0.18f) else Color(0xFF16192C))
                                .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                                .clickable { selectedDate = dateIso }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (dateIso == todayIso) ChallengeStrings.todayWord(lang) else dateIso.takeLast(5),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(if (isUk) "Нотатка (необов'язково)" else "Optional note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00E5FF),
                        unfocusedBorderColor = Color(0xFF282C45),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onSubmit(selectedDate, CheckInStatus.COMPLETED, noteText) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("rule_checkin_completed_btn")
                    ) {
                        Text(
                            text = ChallengeStrings.completedWord(lang),
                            color = Color(0xFF04140E),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                    Button(
                        onClick = { onSubmit(selectedDate, CheckInStatus.VIOLATED, noteText) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("rule_checkin_violated_btn")
                    ) {
                        Text(
                            text = ChallengeStrings.violatedWord(lang),
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Editable Check-In & Audit History
        if (manualCheckIns.isNotEmpty()) {
            Text(
                text = if (isUk) "ІСТОРІЯ ВІДМІТОК І ЗМІН" else "CHECK-IN & EDIT HISTORY",
                color = Color(0xFF94A3B8),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
            manualCheckIns.sortedByDescending { it.localDate }.forEach { ci ->
                val stCol = when (ci.status) {
                    CheckInStatus.COMPLETED -> Color(0xFF10B981)
                    CheckInStatus.VIOLATED -> Color(0xFFEF4444)
                    CheckInStatus.NOT_RECORDED -> Color(0xFF94A3B8)
                }
                val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
                Card(
                    onClick = { selectedDate = ci.localDate },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                    border = BorderStroke(1.dp, Color(0xFF1E2238))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ci.localDate, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(ci.status.name, color = stCol, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        }
                        if (ci.note.isNotBlank()) {
                            Text(ci.note, color = Color(0xFFCBD5E1), fontSize = 12.sp)
                        }
                        if (ci.history.size > 1) {
                            val trail = ci.history.joinToString(" → ") {
                                "${it.status.name} (${timeFmt.format(Date(it.changedAt))})"
                            }
                            Text(
                                text = if (isUk) "Зміни: $trail" else "History: $trail",
                                color = Color(0xFF64748B),
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyReviewListPanel(
    weekPeriods: List<ChallengeWeekPeriod>,
    existingReviews: List<WeeklyReview>,
    accent: Color,
    isUk: Boolean,
    lang: AppLanguage,
    onOpenWeeklyReview: (weekNumber: Int) -> Unit
) {
    val reviewByWeek = remember(existingReviews) { existingReviews.associateBy { it.weekNumber } }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (isUk) "ТИЖНІ ВИКЛИКУ (${weekPeriods.size})" else "CHALLENGE WEEKS (${weekPeriods.size})",
            color = Color(0xFF94A3B8),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold
        )
        weekPeriods.forEach { week ->
            val review = reviewByWeek[week.weekNumber]
            val done = review != null && review.completedAt > 0L
            val badgeCol = if (done) Color(0xFF10B981) else if (week.isCurrent) accent else Color(0xFF64748B)
            Card(
                onClick = { onOpenWeeklyReview(week.weekNumber) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("week_review_row_${week.weekNumber}"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                border = BorderStroke(1.dp, if (week.isCurrent) accent.copy(alpha = 0.5f) else Color(0xFF1E2238))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isUk) "Тиждень ${week.weekNumber}" else "Week ${week.weekNumber}",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (week.isPartial) {
                                Text(
                                    text = if (isUk) "Неповний" else "Partial",
                                    color = Color(0xFFF59E0B),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "${week.startDate} — ${week.endDate}",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.5.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(badgeCol.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (done) ChallengeStrings.completedWord(lang)
                            else if (isUk) "Відкрити" else "Open",
                            color = badgeCol,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyBudgetBreakdownPanel(
    periodRecords: List<ObjectivePeriodRecord>,
    isUk: Boolean,
    lang: AppLanguage
) {
    val sorted = remember(periodRecords) { periodRecords.sortedByDescending { it.periodStart } }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (isUk) "ТИЖНЕВІ ВИТРАТИ (Пн–Нд, CZK)" else "MON–SUN WEEKLY BUDGET (CZK)",
            color = Color(0xFF94A3B8),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold
        )
        sorted.forEach { rec ->
            val over = rec.status == DailyRuleStatus.VIOLATED
            val col = dailyStatusColor(rec.status)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                border = BorderStroke(1.dp, col.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${rec.periodKey} • ${rec.periodStart} – ${rec.periodEnd}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${WinterArcEvaluator.formatCzk(rec.measuredValue)} / ${WinterArcEvaluator.formatCzk(rec.targetValue)}",
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = if (rec.status == DailyRuleStatus.NOT_RECORDED) ChallengeStrings.notRecordedBadge(lang)
                        else if (over) ChallengeStrings.limitExceededBadge(lang)
                        else ChallengeStrings.withinLimitBadge(lang),
                        color = col,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SleepLogDialog(
    defaultDateIso: String,
    isUk: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (dateIso: String, hours: Int, minutes: Int) -> Unit
) {
    var dateIso by remember { mutableStateOf(defaultDateIso) }
    var hoursText by remember { mutableStateOf("7") }
    var minsText by remember { mutableStateOf("30") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF131526),
        title = { Text(if (isUk) "Додати сон" else "Log Sleep", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    label = { Text(if (isUk) "Дата пробудження (YYYY-MM-DD)" else "Wake Date (YYYY-MM-DD)") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { hoursText = it.filter(Char::isDigit).take(2) },
                        label = { Text(if (isUk) "Години" else "Hours") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minsText,
                        onValueChange = { minsText = it.filter(Char::isDigit).take(2) },
                        label = { Text(if (isUk) "Хвилини" else "Minutes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val h = (hoursText.toIntOrNull() ?: 0).coerceIn(0, 20)
                    val m = (minsText.toIntOrNull() ?: 0).coerceIn(0, 59)
                    onConfirm(dateIso.trim().ifBlank { defaultDateIso }, h, m)
                }
            ) {
                Text(if (isUk) "Зберегти" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isUk) "Скасувати" else "Cancel", color = Color(0xFF94A3B8))
            }
        }
    )
}

@Composable
private fun FocusMinutesDialog(
    title: String,
    defaultDateIso: String,
    defaultMinutes: Int,
    isUk: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (dateIso: String, minutes: Int) -> Unit
) {
    var dateIso by remember { mutableStateOf(defaultDateIso) }
    var minsText by remember { mutableStateOf(defaultMinutes.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF131526),
        title = { Text(title, color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    label = { Text(if (isUk) "Дата (YYYY-MM-DD)" else "Date (YYYY-MM-DD)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = minsText,
                    onValueChange = { minsText = it.filter(Char::isDigit).take(3) },
                    label = { Text(if (isUk) "Тривалість (хв)" else "Minutes") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mins = (minsText.toIntOrNull() ?: defaultMinutes).coerceAtLeast(1)
                    onConfirm(dateIso.trim().ifBlank { defaultDateIso }, mins)
                }
            ) {
                Text(if (isUk) "Зберегти" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isUk) "Скасувати" else "Cancel", color = Color(0xFF94A3B8))
            }
        }
    )
}

@Composable
private fun SocialMediaManualLogDialog(
    defaultDateIso: String,
    initialUsage: SocialMediaDailyUsage,
    isUk: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (dateIso: String, tiktokMin: Int, instaMin: Int) -> Unit
) {
    var dateIso by remember { mutableStateOf(defaultDateIso) }
    var tiktokText by remember { mutableStateOf(initialUsage.tiktokMinutes.toString()) }
    var instaText by remember { mutableStateOf(initialUsage.instagramMinutes.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF131526),
        title = { Text(if (isUk) "Час у соцмережах" else "Log Social Media", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    label = { Text(if (isUk) "Дата (YYYY-MM-DD)" else "Date (YYYY-MM-DD)") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tiktokText,
                        onValueChange = { tiktokText = it.filter(Char::isDigit).take(3) },
                        label = { Text("TikTok (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = instaText,
                        onValueChange = { instaText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Instagram (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tt = (tiktokText.toIntOrNull() ?: 0).coerceAtLeast(0)
                    val ig = (instaText.toIntOrNull() ?: 0).coerceAtLeast(0)
                    onConfirm(dateIso.trim().ifBlank { defaultDateIso }, tt, ig)
                }
            ) {
                Text(if (isUk) "Зберегти" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isUk) "Скасувати" else "Cancel", color = Color(0xFF94A3B8))
            }
        }
    )
}

@Composable
private fun SocialMediaLimitsDialog(
    currentLimits: SocialMediaLimitsConfig,
    isUk: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (SocialMediaLimitsConfig) -> Unit
) {
    var ttText by remember { mutableStateOf(currentLimits.tiktokLimitMinutes.toString()) }
    var igText by remember { mutableStateOf(currentLimits.instagramLimitMinutes.toString()) }
    var combinedText by remember { mutableStateOf(currentLimits.combinedLimitMinutes.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF131526),
        title = { Text(if (isUk) "Налаштувати ліміти" else "Edit Social Media Limits", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = ttText,
                    onValueChange = { ttText = it.filter(Char::isDigit).take(3) },
                    label = { Text("TikTok limit (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = igText,
                    onValueChange = { igText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Instagram limit (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = combinedText,
                    onValueChange = { combinedText = it.filter(Char::isDigit).take(3) },
                    label = { Text(if (isUk) "Загальний ліміт (хв)" else "Combined limit (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tt = (ttText.toIntOrNull() ?: 30).coerceAtLeast(1)
                    val ig = (igText.toIntOrNull() ?: 30).coerceAtLeast(1)
                    val comb = (combinedText.toIntOrNull() ?: 60).coerceAtLeast(1)
                    onConfirm(
                        currentLimits.copy(
                            tiktokLimitMinutes = tt,
                            instagramLimitMinutes = ig,
                            combinedLimitMinutes = comb
                        )
                    )
                }
            ) {
                Text(if (isUk) "Зберегти" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isUk) "Скасувати" else "Cancel", color = Color(0xFF94A3B8))
            }
        }
    )
}
