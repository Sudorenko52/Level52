package com.example.features.challenges

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.ChallengeStrings
import com.example.localization.LanguageManager
import com.example.models.*
import com.example.services.challenges.ChallengeClaimResult
import com.example.services.challenges.ChallengeEngine
import com.example.ui.components.MonarchCoin
import com.example.ui.components.getTopSafePadding
import com.example.utils.PlannerDateHelper
import com.example.utils.rememberCurrentLocalDateIso

@Composable
fun ChallengeDetailScreen(
    challenge: Challenge,
    activityEntries: List<ChallengeActivityEntry>,
    lastClaimResult: ChallengeClaimResult?,
    onBack: () -> Unit,
    onJoin: () -> Unit,
    onLeave: () -> Unit,
    onRestart: () -> Unit,
    onClaimRewards: () -> Unit,
    onUpdateManualProgress: (objectiveId: String, delta: Double) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onDismissClaimResult: () -> Unit,
    onRefresh: () -> Unit,
    winterArcOverview: WinterArcOverviewStats = WinterArcOverviewStats(),
    winterArcPeriodRecords: List<ObjectivePeriodRecord> = emptyList(),
    winterArcManualCheckIns: List<ManualCheckIn> = emptyList(),
    winterArcWeeklyReviews: List<WeeklyReview> = emptyList(),
    winterArcWeekPeriods: List<ChallengeWeekPeriod> = emptyList(),
    socialMediaTodayUsage: SocialMediaDailyUsage = SocialMediaDailyUsage(localDate = PlannerDateHelper.getTodayIso()),
    selectedActivityFilter: WinterArcActivityFilter = WinterArcActivityFilter.ALL,
    weeklyReviewDraftStats: WeeklyReviewStatsSnapshot = WeeklyReviewStatsSnapshot(),
    onSelectActivityFilter: (WinterArcActivityFilter) -> Unit = {},
    onLogManualSleep: (dateIso: String, hours: Int, minutes: Int) -> Unit = { _, _, _ -> },
    onLogManualReading: (dateIso: String, minutes: Int) -> Unit = { _, _ -> },
    onLogManualCzech: (dateIso: String, minutes: Int) -> Unit = { _, _ -> },
    onLogManualSocialMedia: (dateIso: String, tiktokMin: Int, instaMin: Int) -> Unit = { _, _, _ -> },
    onUpdateSocialMediaLimits: (SocialMediaLimitsConfig) -> Unit = {},
    onRefreshUsageStats: () -> Unit = {},
    onOpenUsageAccessSettings: () -> Boolean = { false },
    onSubmitManualCheckIn: (objectiveId: String, ruleTitle: String, dateIso: String, status: CheckInStatus, note: String, isPrivate: Boolean) -> Unit = { _, _, _, _, _, _ -> },
    onLoadWeeklyReviewStats: (ChallengeWeekPeriod) -> Unit = {},
    onSaveWeeklyReview: (ChallengeWeekPeriod, String, String, String, String, List<String>, () -> Unit) -> Unit = { _, _, _, _, _, _, done -> done() }
) {
    if (challenge.templateId == "tpl_winter_arc" || challenge.objectives.any { it.ruleGroup != null }) {
        val todayIso = rememberCurrentLocalDateIso()
        val effectiveWeeks = remember(winterArcWeekPeriods, challenge.startDate, challenge.endDate, todayIso) {
            winterArcWeekPeriods.ifEmpty {
                com.example.services.challenges.ChallengeTemplates.calculateChallengeWeekPeriods(
                    challenge.startDate,
                    challenge.endDate,
                    todayIso
                )
            }
        }
        WinterArcDetailView(
            challenge = challenge,
            overview = winterArcOverview,
            periodRecords = winterArcPeriodRecords,
            manualCheckIns = winterArcManualCheckIns,
            weeklyReviews = winterArcWeeklyReviews,
            weekPeriods = effectiveWeeks,
            socialMediaUsage = socialMediaTodayUsage,
            activityEntries = activityEntries,
            selectedActivityFilter = selectedActivityFilter,
            weeklyReviewDraftStats = weeklyReviewDraftStats,
            lastClaimResult = lastClaimResult,
            onBack = onBack,
            onJoin = onJoin,
            onLeave = onLeave,
            onRestart = onRestart,
            onClaimRewards = onClaimRewards,
            onToggleNotifications = onToggleNotifications,
            onDismissClaimResult = onDismissClaimResult,
            onRefresh = onRefresh,
            onSelectActivityFilter = onSelectActivityFilter,
            onLogManualSleep = onLogManualSleep,
            onLogManualReading = onLogManualReading,
            onLogManualCzech = onLogManualCzech,
            onLogManualSocialMedia = onLogManualSocialMedia,
            onUpdateSocialMediaLimits = onUpdateSocialMediaLimits,
            onRefreshUsageStats = onRefreshUsageStats,
            onOpenUsageAccessSettings = onOpenUsageAccessSettings,
            onSubmitManualCheckIn = onSubmitManualCheckIn,
            onLoadWeeklyReviewStats = onLoadWeeklyReviewStats,
            onSaveWeeklyReview = onSaveWeeklyReview
        )
        return
    }

    val lang by LanguageManager.currentLanguage.collectAsState()
    val todayIso = rememberCurrentLocalDateIso()
    val accent = Color(challenge.accentColorHex)
    val totalDays = remember(challenge.startDate, challenge.endDate) {
        ChallengeEngine.daysBetweenInclusive(challenge.startDate, challenge.endDate)
    }
    val dayNum = remember(challenge.startDate, challenge.endDate, todayIso) {
        ChallengeEngine.currentDayNumber(challenge.startDate, challenge.endDate, todayIso)
    }
    val remainingDays = remember(todayIso, challenge.endDate) {
        ChallengeEngine.remainingDaysInclusive(todayIso, challenge.endDate)
    }
    val calendarRatio = remember(challenge.startDate, challenge.endDate, todayIso, challenge.status) {
        if (challenge.status == ChallengeStatus.COMPLETED) 1f
        else ChallengeEngine.calendarProgress(challenge.startDate, challenge.endDate, todayIso)
    }
    val dateRange = remember(challenge.startDate, challenge.endDate, lang) {
        formatChallengeDateRange(challenge.startDate, challenge.endDate, lang)
    }

    var showLeaveConfirmDialog by remember { mutableStateOf(false) }
    var showClaimModal by remember { mutableStateOf(false) }

    LaunchedEffect(challenge.id, todayIso) {
        onRefresh()
    }

    val topSafe = getTopSafePadding(8.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090A0F))
            .testTag("challenge_detail_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = topSafe, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar
            item(key = "top_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onBack)
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("challenge_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Challenges",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = ChallengeStrings.screenTitle(lang),
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    if (!challenge.isTemplate) {
                        Surface(
                            onClick = { onToggleNotifications(!challenge.notificationsEnabled) },
                            shape = CircleShape,
                            color = Color(0xFF141626),
                            border = BorderStroke(
                                1.dp,
                                if (challenge.notificationsEnabled) accent.copy(alpha = 0.5f) else Color(0xFF242740)
                            ),
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("challenge_notifications_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (challenge.notificationsEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                    contentDescription = "Toggle Challenge Notifications",
                                    tint = if (challenge.notificationsEnabled) accent else Color(0xFF64748B),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Hero Header Banner
            item(key = "hero_banner") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF101222)),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 210.dp)
                    ) {
                        if (challenge.coverImage == "img_winter_arc_banner") {
                            Image(
                                painter = painterResource(id = R.drawable.img_winter_arc_banner),
                                contentDescription = challenge.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                accent.copy(alpha = 0.25f),
                                                Color(0xFF101325),
                                                Color(0xFF0A0C16)
                                            )
                                        )
                                    )
                            )
                        }

                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x55080A14), Color(0xE8090B15))
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .background(accent.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                                        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = challengeIconVector(challenge.icon),
                                        contentDescription = challenge.title,
                                        tint = accent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                ChallengeStatusPill(status = challenge.status)
                            }

                            Text(
                                text = challenge.title,
                                color = Color.White,
                                fontSize = 24.sp,
                                lineHeight = 29.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = ChallengeStrings.formatDayChallengeSubtitle(challenge.durationDays, lang),
                                color = accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                maxLines = 1,
                                softWrap = false
                            )

                            val tagsLine = if (challenge.tags.isNotEmpty()) {
                                challenge.tags.joinToString(" • ")
                            } else {
                                "${ChallengeStrings.categoryLabel(challenge.category, lang)} • ${ChallengeStrings.difficultyLabel(challenge.difficulty, lang)}"
                            }
                            Text(
                                text = "$tagsLine  |  $dateRange",
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 17.sp
                            )

                            Text(
                                text = challenge.description,
                                color = Color(0xFF9CA3AF),
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // Reward Claim Confirmation Banner
            if (lastClaimResult != null && lastClaimResult.success) {
                item(key = "claim_banner") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E2922)),
                        border = BorderStroke(1.dp, Color(0xFF10B981))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ChallengeStrings.rewardsClaimed(lang),
                                    color = Color(0xFF34D399),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = buildString {
                                        if (lastClaimResult.xpAwarded > 0) append("+${lastClaimResult.xpAwarded} XP ")
                                        if (lastClaimResult.coinsAwarded > 0) append("+${lastClaimResult.coinsAwarded} ${ChallengeStrings.coinsWord(lang)} ")
                                        lastClaimResult.unlockedTitles.forEach { append("• $it ") }
                                        lastClaimResult.unlockedBadges.forEach { append("• $it ") }
                                    }.trim(),
                                    color = Color(0xFFE2E8F0),
                                    fontSize = 12.sp
                                )
                            }
                            IconButton(onClick = onDismissClaimResult) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Failed Summary Card
            if (challenge.status == ChallengeStatus.FAILED) {
                item(key = "failed_summary") {
                    val missedObjectives = challenge.objectives.filter { !it.completed }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("challenge_failed_summary"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1117)),
                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFEF4444))
                                Text(
                                    text = ChallengeStrings.challengeFailedTitle(lang),
                                    color = Color(0xFFFCA5A5),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "${ChallengeStrings.progressLabel(lang)}: ${ChallengeStrings.formatPercent1Decimal(challenge.progress)}",
                                color = Color(0xFFE2E8F0),
                                fontSize = 13.sp
                            )
                            if (missedObjectives.isNotEmpty()) {
                                Text(
                                    text = missedObjectives.joinToString(", ") { it.title },
                                    color = Color(0xFFFCA5A5),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Calendar Progress Card (strictly separated from Objective Progress!)
            item(key = "progress_card") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                    border = BorderStroke(1.dp, Color(0xFF202338))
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ChallengeStrings.formatDaysProgressHeader(dayNum, totalDays, lang),
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.testTag("detail_days_header")
                                )
                                Text(
                                    text = when (challenge.status) {
                                        ChallengeStatus.UPCOMING -> challenge.startDate
                                        ChallengeStatus.COMPLETED -> ChallengeStrings.challengeCompletedTitle(lang)
                                        ChallengeStatus.FAILED -> ChallengeStrings.challengeFailedTitle(lang)
                                        ChallengeStatus.CANCELLED -> ChallengeStrings.statusBadgeLabel(ChallengeStatus.CANCELLED, lang)
                                        else -> "${ChallengeStrings.formatDayOfTotal(dayNum, totalDays, lang)} • ${ChallengeStrings.formatRemainingDays(remainingDays, lang)}"
                                    },
                                    color = Color(0xFF94A3B8),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = ChallengeStrings.formatPercent1Decimal(calendarRatio),
                                color = accent,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.testTag("detail_calendar_percent")
                            )
                        }

                        LinearProgressIndicator(
                            progress = { calendarRatio.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (challenge.status == ChallengeStatus.FAILED) Color(0xFFEF4444) else accent,
                            trackColor = Color(0xFF1B1E32)
                        )

                        // Primary CTA Actions
                        Spacer(modifier = Modifier.height(2.dp))
                        when (challenge.status) {
                            ChallengeStatus.NOT_STARTED -> {
                                Button(
                                    onClick = onJoin,
                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("detail_join_challenge_button")
                                ) {
                                    Text(
                                        text = ChallengeStrings.joinChallenge(lang),
                                        color = Color(0xFF060913),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            ChallengeStatus.ACTIVE, ChallengeStatus.UPCOMING -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onRefresh,
                                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .height(48.dp)
                                            .testTag("detail_continue_button")
                                    ) {
                                        Text(
                                            text = if (challenge.status == ChallengeStatus.UPCOMING) ChallengeStrings.syncLabel(lang) else ChallengeStrings.continueLabel(lang),
                                            color = Color(0xFF060913),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { showLeaveConfirmDialog = true },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("detail_leave_button")
                                    ) {
                                        Text(
                                            text = ChallengeStrings.leaveLabel(lang),
                                            color = Color(0xFFFCA5A5),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }

                            ChallengeStatus.COMPLETED -> {
                                if (!challenge.rewardClaimed) {
                                    Button(
                                        onClick = { showClaimModal = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("detail_claim_rewards_button")
                                    ) {
                                        Text(
                                            text = ChallengeStrings.claimRewards(lang),
                                            color = Color(0xFF04140E),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = onRestart,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, accent),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("detail_restart_button")
                                    ) {
                                        Text(
                                            text = ChallengeStrings.restartChallenge(lang),
                                            color = accent,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }

                            ChallengeStatus.FAILED, ChallengeStatus.CANCELLED -> {
                                Button(
                                    onClick = onRestart,
                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("detail_try_again_button")
                                ) {
                                    Text(
                                        text = if (challenge.status == ChallengeStatus.FAILED) ChallengeStrings.tryAgain(lang) else ChallengeStrings.restartChallenge(lang),
                                        color = Color(0xFF060913),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // OBJECTIVES SECTION (shows completedObjectives / totalObjectives)
            item(key = "objectives_header") {
                SectionLabelRow(
                    title = ChallengeStrings.objectivesHeader(lang),
                    badge = "${challenge.objectives.count { it.completed }} / ${challenge.objectives.size}"
                )
            }

            items(challenge.objectives, key = { it.id }) { objective ->
                ObjectiveDetailCard(
                    objective = objective,
                    lang = lang,
                    canManualEdit = challenge.status == ChallengeStatus.ACTIVE && objective.sourceModule == ChallengeSourceModule.MANUAL,
                    onManualDelta = { delta -> onUpdateManualProgress(objective.id, delta) }
                )
            }

            // RULES SECTION
            if (challenge.rules.isNotEmpty()) {
                item(key = "rules_header") {
                    SectionLabelRow(title = ChallengeStrings.rulesHeader(lang), badge = "${challenge.rules.size}")
                }
                item(key = "rules_card") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                        border = BorderStroke(1.dp, Color(0xFF202338))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            challenge.rules.forEachIndexed { idx, rule ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(
                                                if (rule.isCompleted) Color(0xFF10B981).copy(alpha = 0.18f)
                                                else accent.copy(alpha = 0.14f),
                                                RoundedCornerShape(10.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (rule.isCompleted) Icons.Default.CheckCircle else challengeIconVector(rule.iconName),
                                            contentDescription = rule.title,
                                            tint = if (rule.isCompleted) Color(0xFF10B981) else accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rule.title,
                                            color = Color.White,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = rule.description,
                                            color = Color(0xFF94A3B8),
                                            fontSize = 11.5.sp,
                                            lineHeight = 16.sp
                                        )
                                    }

                                    if (rule.progressText.isNotBlank()) {
                                        Text(
                                            text = rule.progressText,
                                            color = if (rule.isCompleted) Color(0xFF34D399) else Color(0xFFCBD5E1),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                if (idx < challenge.rules.lastIndex) {
                                    HorizontalDivider(color = Color(0xFF1C2034))
                                }
                            }
                        }
                    }
                }
            }

            // REWARDS SECTION
            if (challenge.rewards.isNotEmpty()) {
                item(key = "rewards_header") {
                    SectionLabelRow(
                        title = ChallengeStrings.rewardsHeader(lang),
                        badge = if (challenge.rewardClaimed) ChallengeStrings.claimedBadge(lang) else ChallengeStrings.unlockOnCompletion(lang)
                    )
                }
                item(key = "rewards_card") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                        border = BorderStroke(1.dp, Color(0xFF202338))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            challenge.rewards.forEach { reward ->
                                val rwColor = when (reward.type) {
                                    ChallengeRewardType.XP -> Color(0xFFA78BFA)
                                    ChallengeRewardType.COINS -> Color(0xFFFBBF24)
                                    ChallengeRewardType.TITLE -> Color(0xFF00E5FF)
                                    ChallengeRewardType.BADGE -> Color(0xFF34D399)
                                    ChallengeRewardType.SKILL_XP -> Color(0xFFF472B6)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(rwColor.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                        .border(1.dp, rwColor.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (reward.type == ChallengeRewardType.COINS) {
                                            MonarchCoin(size = 16.dp, glow = true)
                                        } else {
                                            Icon(
                                                imageVector = when (reward.type) {
                                                    ChallengeRewardType.XP -> Icons.Default.Bolt
                                                    ChallengeRewardType.TITLE -> Icons.Default.MilitaryTech
                                                    ChallengeRewardType.BADGE -> Icons.Default.Verified
                                                    ChallengeRewardType.SKILL_XP -> Icons.Default.AutoAwesome
                                                    else -> Icons.Default.EmojiEvents
                                                },
                                                contentDescription = reward.type.displayName,
                                                tint = rwColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = reward.displayBadgeText(),
                                            color = Color.White,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (reward.claimed || challenge.rewardClaimed) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Claimed",
                                            tint = Color(0xFF10B981),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ACTIVITY SECTION
            item(key = "activity_header") {
                SectionLabelRow(
                    title = ChallengeStrings.activityHeader(lang),
                    badge = ChallengeStrings.eventsCount(activityEntries.size, lang)
                )
            }

            if (activityEntries.isEmpty()) {
                item(key = "activity_empty") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                        border = BorderStroke(1.dp, Color(0xFF202338))
                    ) {
                        Text(
                            text = ChallengeStrings.emptyActivityText(lang),
                            color = Color(0xFF94A3B8),
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(activityEntries.take(25), key = { it.id }) { entry ->
                    val modColor = Color(entry.sourceModule.accentHex)
                    val dateLabel = remember(entry.dateIso, todayIso, lang) {
                        PlannerDateHelper.formatForTaskDisplay(
                            dateStr = entry.dateIso,
                            language = lang,
                            todayIso = todayIso,
                            isCompleted = true
                        )
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                        border = BorderStroke(1.dp, Color(0xFF1E2238))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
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
                                        .size(34.dp)
                                        .background(modColor.copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = ChallengeStrings.sourceModuleLabel(entry.sourceModule, lang),
                                        tint = modColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.title,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$dateLabel • ${entry.subtitle}",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (entry.deltaText.isNotBlank()) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = entry.deltaText,
                                    color = modColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLeaveConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveConfirmDialog = false },
            containerColor = Color(0xFF131526),
            title = { Text(ChallengeStrings.leaveDialogTitle(lang), color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = ChallengeStrings.leaveDialogMessage(lang),
                    color = Color(0xFFCBD5E1)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveConfirmDialog = false
                        onLeave()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    modifier = Modifier.testTag("confirm_leave_challenge_button")
                ) {
                    Text(ChallengeStrings.leaveLabel(lang), color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveConfirmDialog = false }) {
                    Text(ChallengeStrings.cancelLabel(lang), color = Color(0xFF94A3B8))
                }
            }
        )
    }

    if (showClaimModal) {
        ChallengeCompletedDialog(
            challenge = challenge,
            onClaimRewards = {
                showClaimModal = false
                onClaimRewards()
            },
            onDismiss = { showClaimModal = false }
        )
    }
}

@Composable
private fun SectionLabelRow(title: String, badge: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = Color(0xFF94A3B8),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
            maxLines = 1,
            softWrap = false
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = badge,
            color = Color(0xFF64748B),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Adaptive Objective Detail Card:
 * - Row 1: [Status Icon] [Title (weight 1f, maxLines 2)] [Progress e.g. 0 / 13 weeks (single-line)]
 * - Row 2 (full-width FlowRow): [Source Module Pill] [Clear status note e.g. This week: 0 / 4 workouts / Today: 0 / 20 min]
 * - Row 3: Real linear progress bar (currentValue / targetValue)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ObjectiveDetailCard(
    objective: ChallengeObjective,
    lang: AppLanguage,
    canManualEdit: Boolean,
    onManualDelta: (Double) -> Unit
) {
    val modColor = Color(objective.sourceModule.accentHex)
    val progressFormatted = remember(objective.currentValue, objective.targetValue, objective.unit, objective.currency, lang) {
        ChallengeStrings.formatObjectiveProgress(objective, lang)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("objective_card_${objective.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
        border = BorderStroke(
            1.dp,
            if (objective.completed) Color(0xFF10B981).copy(alpha = 0.5f) else Color(0xFF202338)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: Title + Formatted target progress (no squeezing)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (objective.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (objective.completed) "Completed" else "In progress",
                    tint = if (objective.completed) Color(0xFF10B981) else modColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = objective.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = progressFormatted,
                    color = if (objective.completed) Color(0xFF34D399) else Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.testTag("objective_progress_${objective.id}")
                )
            }

            // Row 2: Full-width Source Module badge + clean human-readable status note
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(modColor.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = ChallengeStrings.sourceModuleLabel(objective.sourceModule, lang),
                        color = modColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                if (objective.detailNote.isNotBlank()) {
                    Text(
                        text = objective.detailNote,
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("objective_note_${objective.id}")
                    )
                }
            }

            // Row 3: Live Progress Bar
            LinearProgressIndicator(
                progress = { objective.progressRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (objective.completed) Color(0xFF10B981) else modColor,
                trackColor = Color(0xFF1B1E32)
            )

            // Manual progress controls ONLY for MANUAL objectives
            if (canManualEdit) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ChallengeStrings.manualCheckIn(lang),
                        color = Color(0xFF94A3B8),
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    OutlinedButton(
                        onClick = { onManualDelta(-1.0) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .testTag("manual_minus_${objective.id}")
                    ) {
                        Text("-1", color = Color(0xFFCBD5E1), fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onManualDelta(1.0) },
                        colors = ButtonDefaults.buttonColors(containerColor = modColor),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .testTag("manual_plus_${objective.id}")
                    ) {
                        Text("+1", color = Color(0xFF060913), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
