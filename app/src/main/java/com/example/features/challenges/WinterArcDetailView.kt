package com.example.features.challenges

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import com.example.ui.components.getTopSafePadding
import com.example.utils.rememberCurrentLocalDateIso

enum class WinterArcTab {
    OVERVIEW,
    RULES,
    ACTIVITY
}

@Composable
fun WinterArcDetailView(
    challenge: Challenge,
    overview: WinterArcOverviewStats,
    periodRecords: List<ObjectivePeriodRecord>,
    manualCheckIns: List<ManualCheckIn>,
    weeklyReviews: List<WeeklyReview>,
    weekPeriods: List<ChallengeWeekPeriod>,
    socialMediaUsage: SocialMediaDailyUsage,
    activityEntries: List<ChallengeActivityEntry>,
    selectedActivityFilter: WinterArcActivityFilter,
    weeklyReviewDraftStats: WeeklyReviewStatsSnapshot,
    lastClaimResult: ChallengeClaimResult?,
    onBack: () -> Unit,
    onJoin: () -> Unit,
    onLeave: () -> Unit,
    onRestart: () -> Unit,
    onClaimRewards: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onDismissClaimResult: () -> Unit,
    onRefresh: () -> Unit,
    onSelectActivityFilter: (WinterArcActivityFilter) -> Unit,
    onLogManualSleep: (dateIso: String, hours: Int, minutes: Int) -> Unit,
    onLogManualReading: (dateIso: String, minutes: Int) -> Unit,
    onLogManualCzech: (dateIso: String, minutes: Int) -> Unit,
    onLogManualSocialMedia: (dateIso: String, tiktokMin: Int, instaMin: Int) -> Unit,
    onUpdateSocialMediaLimits: (SocialMediaLimitsConfig) -> Unit,
    onRefreshUsageStats: () -> Unit,
    onOpenUsageAccessSettings: () -> Boolean,
    onSubmitManualCheckIn: (objectiveId: String, ruleTitle: String, dateIso: String, status: CheckInStatus, note: String, isPrivate: Boolean) -> Unit,
    onLoadWeeklyReviewStats: (ChallengeWeekPeriod) -> Unit,
    onSaveWeeklyReview: (ChallengeWeekPeriod, String, String, String, String, List<String>, () -> Unit) -> Unit
) {
    val lang by LanguageManager.currentLanguage.collectAsState()
    val todayIso = rememberCurrentLocalDateIso()
    val accent = Color(challenge.accentColorHex)

    var selectedTab by remember { mutableStateOf(WinterArcTab.OVERVIEW) }
    var selectedRuleObjectiveId by remember { mutableStateOf<String?>(null) }
    var activeWeeklyReviewWeekNum by remember { mutableStateOf<Int?>(null) }
    var showLeaveConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(challenge.id, todayIso) {
        onRefresh()
    }

    // Weekly Review Full Screen Route
    val openReviewWeek = activeWeeklyReviewWeekNum?.let { num ->
        weekPeriods.firstOrNull { it.weekNumber == num } ?: overview.currentWeekPeriod
    }
    if (openReviewWeek != null) {
        WinterArcWeeklyReviewScreen(
            challenge = challenge,
            initialWeek = openReviewWeek,
            allWeeks = weekPeriods,
            existingReviews = weeklyReviews,
            liveStats = weeklyReviewDraftStats,
            onRequestWeekStats = onLoadWeeklyReviewStats,
            onSaveReview = { week, well, fail, best, improve, goals ->
                onSaveWeeklyReview(week, well, fail, best, improve, goals) {
                    activeWeeklyReviewWeekNum = null
                }
            },
            onBack = { activeWeeklyReviewWeekNum = null }
        )
        return
    }

    // Rule Detail Full Screen Route
    val openRuleObjective = selectedRuleObjectiveId?.let { id ->
        challenge.objectives.firstOrNull { it.id == id }
    }
    if (openRuleObjective != null) {
        WinterArcRuleDetailScreen(
            challenge = challenge,
            objective = openRuleObjective,
            todayIso = todayIso,
            periodRecords = periodRecords.filter { it.objectiveId == openRuleObjective.id },
            manualCheckIns = manualCheckIns.filter { it.objectiveId == openRuleObjective.id },
            weeklyReviews = weeklyReviews,
            weekPeriods = weekPeriods,
            socialMediaUsage = socialMediaUsage,
            onBack = { selectedRuleObjectiveId = null },
            onLogManualSleep = onLogManualSleep,
            onLogManualReading = onLogManualReading,
            onLogManualCzech = onLogManualCzech,
            onLogManualSocialMedia = onLogManualSocialMedia,
            onUpdateSocialMediaLimits = onUpdateSocialMediaLimits,
            onRefreshUsageStats = onRefreshUsageStats,
            onOpenUsageAccessSettings = onOpenUsageAccessSettings,
            onSubmitManualCheckIn = { dateIso, status, note ->
                onSubmitManualCheckIn(
                    openRuleObjective.id,
                    openRuleObjective.title,
                    dateIso,
                    status,
                    note,
                    openRuleObjective.isPrivate
                )
            },
            onOpenWeeklyReview = { weekNum ->
                selectedRuleObjectiveId = null
                activeWeeklyReviewWeekNum = weekNum
            }
        )
        return
    }

    BackHandler(onBack = onBack)

    val topSafe = getTopSafePadding(8.dp)
    val totalDays = remember(challenge.startDate, challenge.endDate) {
        ChallengeEngine.daysBetweenInclusive(challenge.startDate, challenge.endDate)
    }
    val dayNum = remember(challenge.startDate, challenge.endDate, todayIso) {
        ChallengeEngine.currentDayNumber(challenge.startDate, challenge.endDate, todayIso)
    }
    val calendarRatio = remember(challenge.startDate, challenge.endDate, todayIso, challenge.status) {
        if (challenge.status == ChallengeStatus.COMPLETED) 1f
        else ChallengeEngine.calendarProgress(challenge.startDate, challenge.endDate, todayIso)
    }
    val dateRange = remember(challenge.startDate, challenge.endDate, lang) {
        formatChallengeDateRange(challenge.startDate, challenge.endDate, lang)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090A0F))
            .testTag("winter_arc_detail_view")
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
                        contentDescription = "Back",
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
                                contentDescription = "Toggle Notifications",
                                tint = if (challenge.notificationsEnabled) accent else Color(0xFF64748B),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            // Hero Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101222)),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (challenge.coverImage == "img_winter_arc_banner") {
                        Image(
                            painter = painterResource(id = R.drawable.img_winter_arc_banner),
                            contentDescription = challenge.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Brush.verticalGradient(listOf(Color(0x66080A14), Color(0xEE090B15))))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(accent.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.AcUnit, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                                }
                                Column {
                                    Text(
                                        text = challenge.title,
                                        color = Color.White,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "90 DAYS • 11 RULES • $dateRange",
                                        color = accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            ChallengeStatusPill(status = challenge.status)
                        }

                        Text(
                            text = challenge.description,
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp
                        )

                        // Two strictly separated progress columns: Calendar vs Rule Compliance
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = Color(0xFF0E1220).copy(alpha = 0.9f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = ChallengeStrings.calendarProgressTitle(lang),
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        Text(
                                            text = ChallengeStrings.formatDaysProgressHeader(dayNum, totalDays, lang),
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            modifier = Modifier.testTag("detail_days_header")
                                        )
                                        Text(
                                            text = ChallengeStrings.formatPercent1Decimal(calendarRatio),
                                            color = accent,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.testTag("detail_calendar_percent")
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { calendarRatio.coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = accent,
                                        trackColor = Color(0xFF1B1E32)
                                    )
                                }
                            }

                            Surface(
                                color = Color(0xFF0E1220).copy(alpha = 0.9f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.35f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = ChallengeStrings.ruleComplianceTitle(lang),
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        Text(
                                            text = "${challenge.objectives.count { it.dailyStatus == DailyRuleStatus.COMPLETED }} / ${challenge.objectives.size}",
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = ChallengeStrings.formatPercent1Decimal(challenge.progress),
                                            color = Color(0xFF34D399),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.testTag("winter_arc_compliance_percent")
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { challenge.progress.coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = Color(0xFF10B981),
                                        trackColor = Color(0xFF1B1E32)
                                    )
                                }
                            }
                        }

                        // Primary CTA Row
                        when (challenge.status) {
                            ChallengeStatus.NOT_STARTED -> {
                                Button(
                                    onClick = onJoin,
                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("detail_join_challenge_button")
                                ) {
                                    Text(
                                        text = ChallengeStrings.joinChallenge(lang),
                                        color = Color(0xFF060913),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold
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
                                            .height(44.dp)
                                            .testTag("detail_continue_button")
                                    ) {
                                        Text(
                                            text = ChallengeStrings.syncLabel(lang),
                                            color = Color(0xFF060913),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { showLeaveConfirmDialog = true },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .testTag("detail_leave_button")
                                    ) {
                                        Text(
                                            text = ChallengeStrings.leaveLabel(lang),
                                            color = Color(0xFFFCA5A5),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            ChallengeStatus.COMPLETED -> {
                                if (!challenge.rewardClaimed) {
                                    Button(
                                        onClick = onClaimRewards,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("detail_claim_rewards_button")
                                    ) {
                                        Text(
                                            text = ChallengeStrings.claimRewards(lang),
                                            color = Color(0xFF04140E),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold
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
                                        .height(48.dp)
                                        .testTag("detail_try_again_button")
                                ) {
                                    Text(
                                        text = ChallengeStrings.restartChallenge(lang),
                                        color = Color(0xFF060913),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (lastClaimResult != null && lastClaimResult.success) {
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
                        Text(
                            text = "${ChallengeStrings.rewardsClaimed(lang)}: +${lastClaimResult.xpAwarded} XP • +${lastClaimResult.coinsAwarded} ${ChallengeStrings.coinsWord(lang)}",
                            color = Color(0xFF34D399),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissClaimResult) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color(0xFF34D399))
                        }
                    }
                }
            }

            // 3-Tab Switcher: OVERVIEW | RULES | ACTIVITY
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(Color(0xFF101220), RoundedCornerShape(14.dp))
                    .border(1.dp, Color(0xFF202338), RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                WinterArcTab.entries.forEach { tab ->
                    val isSel = selectedTab == tab
                    val label = when (tab) {
                        WinterArcTab.OVERVIEW -> ChallengeStrings.winterOverviewTab(lang)
                        WinterArcTab.RULES -> ChallengeStrings.winterRulesTab(lang)
                        WinterArcTab.ACTIVITY -> ChallengeStrings.winterActivityTab(lang)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) accent.copy(alpha = 0.22f) else Color.Transparent)
                            .border(
                                width = if (isSel) 1.dp else 0.dp,
                                color = if (isSel) accent else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedTab = tab }
                            .padding(horizontal = 6.dp, vertical = 10.dp)
                            .testTag("winter_arc_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSel) Color.White else Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            when (selectedTab) {
                WinterArcTab.OVERVIEW -> {
                    WinterArcOverviewTab(
                        challenge = challenge,
                        overview = overview,
                        todayIso = todayIso,
                        lang = lang,
                        onOpenRuleDetail = { objId -> selectedRuleObjectiveId = objId },
                        onOpenWeeklyReview = { weekNum -> activeWeeklyReviewWeekNum = weekNum },
                        onQuickCheckIn = { obj, status ->
                            onSubmitManualCheckIn(obj.id, obj.title, todayIso, status, "", obj.isPrivate)
                        },
                        onViewAllRules = { selectedTab = WinterArcTab.RULES }
                    )
                }
                WinterArcTab.RULES -> {
                    WinterArcRulesTab(
                        challenge = challenge,
                        lang = lang,
                        onOpenRuleDetail = { objId -> selectedRuleObjectiveId = objId }
                    )
                }
                WinterArcTab.ACTIVITY -> {
                    WinterArcActivityTab(
                        activityEntries = activityEntries,
                        selectedFilter = selectedActivityFilter,
                        todayIso = todayIso,
                        lang = lang,
                        onSelectFilter = onSelectActivityFilter
                    )
                }
            }
        }
    }

    if (showLeaveConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveConfirmDialog = false },
            containerColor = Color(0xFF131526),
            title = { Text(ChallengeStrings.leaveDialogTitle(lang), color = Color.White, fontWeight = FontWeight.Bold) },
            text = { Text(ChallengeStrings.leaveDialogMessage(lang), color = Color(0xFFCBD5E1)) },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveConfirmDialog = false
                        onLeave()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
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
}
