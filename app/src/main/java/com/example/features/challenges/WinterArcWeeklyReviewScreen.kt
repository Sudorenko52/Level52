package com.example.features.challenges

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.localization.ChallengeStrings
import com.example.localization.LanguageManager
import com.example.models.*
import com.example.services.challenges.WinterArcEvaluator
import com.example.ui.components.getTopSafePadding
import kotlin.math.roundToInt

@Composable
fun WinterArcWeeklyReviewScreen(
    challenge: Challenge,
    initialWeek: ChallengeWeekPeriod,
    allWeeks: List<ChallengeWeekPeriod>,
    existingReviews: List<WeeklyReview>,
    liveStats: WeeklyReviewStatsSnapshot,
    onRequestWeekStats: (ChallengeWeekPeriod) -> Unit,
    onSaveReview: (ChallengeWeekPeriod, String, String, String, String, List<String>) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val lang by LanguageManager.currentLanguage.collectAsState()
    val isUk = lang == AppLanguage.UK
    val accent = Color(challenge.accentColorHex)
    val topSafe = getTopSafePadding(8.dp)

    var selectedWeek by remember(initialWeek.weekNumber) { mutableStateOf(initialWeek) }
    val existingForWeek = remember(selectedWeek.weekNumber, existingReviews) {
        existingReviews.firstOrNull { it.weekNumber == selectedWeek.weekNumber }
    }

    var wentWell by remember(selectedWeek.weekNumber, existingForWeek?.id) {
        mutableStateOf(existingForWeek?.wentWell.orEmpty())
    }
    var failedAndWhy by remember(selectedWeek.weekNumber, existingForWeek?.id) {
        mutableStateOf(existingForWeek?.failedAndWhy.orEmpty())
    }
    var bestAchievement by remember(selectedWeek.weekNumber, existingForWeek?.id) {
        mutableStateOf(existingForWeek?.bestAchievement.orEmpty())
    }
    var shouldImprove by remember(selectedWeek.weekNumber, existingForWeek?.id) {
        mutableStateOf(existingForWeek?.shouldImprove.orEmpty())
    }
    var goal1 by remember(selectedWeek.weekNumber, existingForWeek?.id) {
        mutableStateOf(existingForWeek?.nextWeekGoals?.getOrNull(0).orEmpty())
    }
    var goal2 by remember(selectedWeek.weekNumber, existingForWeek?.id) {
        mutableStateOf(existingForWeek?.nextWeekGoals?.getOrNull(1).orEmpty())
    }
    var goal3 by remember(selectedWeek.weekNumber, existingForWeek?.id) {
        mutableStateOf(existingForWeek?.nextWeekGoals?.getOrNull(2).orEmpty())
    }

    LaunchedEffect(selectedWeek.weekNumber) {
        onRequestWeekStats(selectedWeek)
    }

    val questions = remember(lang) { ChallengeStrings.weeklyReviewQuestions(lang) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090A0F))
            .testTag("winter_weekly_review_screen")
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
                        .padding(vertical = 8.dp, horizontal = 6.dp)
                        .testTag("weekly_review_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isUk) "ТИЖНЕВИЙ ОГЛЯД • Тиждень ${selectedWeek.weekNumber}"
                        else "WEEKLY REVIEW • Week ${selectedWeek.weekNumber}",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (selectedWeek.isPartial) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFF59E0B).copy(alpha = 0.16f), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isUk) "Неповний тиждень" else "Partial Week",
                            color = Color(0xFFFBBF24),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Week Selector
            if (allWeeks.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allWeeks) { w ->
                        val isSel = w.weekNumber == selectedWeek.weekNumber
                        val isDone = existingReviews.any { it.weekNumber == w.weekNumber && it.completedAt > 0L }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) accent.copy(alpha = 0.22f) else Color(0xFF101220))
                                .border(
                                    1.dp,
                                    if (isSel) accent else if (isDone) Color(0xFF10B981).copy(alpha = 0.45f) else Color(0xFF202338),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedWeek = w }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("weekly_review_week_pill_${w.weekNumber}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "W${w.weekNumber}",
                                color = if (isSel) Color.White else Color(0xFFCBD5E1),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Done",
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Date Period Caption
            Text(
                text = "${selectedWeek.startDate} — ${selectedWeek.endDate}",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 18.dp)
            )

            // Live Automatic LevelUP Module Stats (Read-Only)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("weekly_review_live_stats_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101222)),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isUk) "АВТОМАТИЧНА СТАТИСТИКА LEVELUP ЗА ТИЖДЕНЬ"
                        else "LIVE LEVELUP MODULE STATS",
                        color = accent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(
                            label = if (isUk) "Тренування" else "Workouts",
                            value = "${liveStats.workoutsCount}",
                            color = Color(0xFF38BDF8),
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = if (isUk) "Завдання" else "Tasks Done",
                            value = "${liveStats.tasksCompletedCount}",
                            color = Color(0xFF6366F1),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(
                            label = if (isUk) "Звички" else "Habits",
                            value = "${liveStats.habitsCompletionPercent}%",
                            color = Color(0xFF8B5CF6),
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = if (isUk) "Фокус (всього)" else "Total Focus",
                            value = "${liveStats.totalFocusMinutes} ${ChallengeStrings.minutesShort(lang)}",
                            color = Color(0xFF00E5FF),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(
                            label = if (isUk) "Читання" else "Reading",
                            value = "${liveStats.readingMinutes} ${ChallengeStrings.minutesShort(lang)}",
                            color = Color(0xFF38BDF8),
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = if (isUk) "Чеська мова" else "Czech Study",
                            value = "${liveStats.czechMinutes} ${ChallengeStrings.minutesShort(lang)}",
                            color = Color(0xFFA855F7),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(
                            label = if (isUk) "Витрати" else "Wealth Spent",
                            value = WinterArcEvaluator.formatCzk(liveStats.wealthExpensesCzk),
                            color = Color(0xFF10B981),
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = if (isUk) "Дотримання" else "Compliance",
                            value = "${liveStats.winterArcCompliancePercent.roundToInt()}%",
                            color = Color(0xFF34D399),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(
                            label = if (isUk) "Сон ≥ 7 год" else "Sleep ≥ 7h",
                            value = ChallengeStrings.formatDays(liveStats.sleepTargetDays, lang),
                            color = Color(0xFFF43F5E),
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = if (isUk) "Соцмережі в нормі" else "Social OK",
                            value = ChallengeStrings.formatDays(liveStats.socialMediaWithinLimitDays, lang),
                            color = Color(0xFFF472B6),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 5 Structured Reflection Prompts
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ReflectionInputField(
                        question = questions[0],
                        value = wentWell,
                        onValueChange = { wentWell = it },
                        testTag = "weekly_review_q1"
                    )
                    ReflectionInputField(
                        question = questions[1],
                        value = failedAndWhy,
                        onValueChange = { failedAndWhy = it },
                        testTag = "weekly_review_q2"
                    )
                    ReflectionInputField(
                        question = questions[2],
                        value = bestAchievement,
                        onValueChange = { bestAchievement = it },
                        testTag = "weekly_review_q3"
                    )
                    ReflectionInputField(
                        question = questions[3],
                        value = shouldImprove,
                        onValueChange = { shouldImprove = it },
                        testTag = "weekly_review_q4"
                    )

                    Text(
                        text = questions[4],
                        color = Color(0xFFE2E8F0),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = goal1,
                        onValueChange = { goal1 = it },
                        label = { Text(if (isUk) "Ціль 1" else "Goal 1") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weekly_review_goal_1"),
                        colors = reviewInputColors(accent)
                    )
                    OutlinedTextField(
                        value = goal2,
                        onValueChange = { goal2 = it },
                        label = { Text(if (isUk) "Ціль 2" else "Goal 2") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weekly_review_goal_2"),
                        colors = reviewInputColors(accent)
                    )
                    OutlinedTextField(
                        value = goal3,
                        onValueChange = { goal3 = it },
                        label = { Text(if (isUk) "Ціль 3" else "Goal 3") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weekly_review_goal_3"),
                        colors = reviewInputColors(accent)
                    )
                }
            }

            Button(
                onClick = {
                    onSaveReview(
                        selectedWeek,
                        wentWell,
                        failedAndWhy,
                        bestAchievement,
                        shouldImprove,
                        listOf(goal1, goal2, goal3)
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(50.dp)
                    .testTag("weekly_review_submit_button")
            ) {
                Text(
                    text = if (existingForWeek != null) {
                        if (isUk) "ОНОВИТИ ТИЖНЕВИЙ ОГЛЯД" else "UPDATE WEEKLY REVIEW"
                    } else {
                        ChallengeStrings.weeklyReviewCta(lang)
                    },
                    color = Color(0xFF04140E),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFF16192C), RoundedCornerShape(12.dp))
            .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            color = Color(0xFF94A3B8),
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
private fun ReflectionInputField(
    question: String,
    value: String,
    onValueChange: (String) -> Unit,
    testTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = question,
            color = Color(0xFFE2E8F0),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            minLines = 2,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            colors = reviewInputColors(Color(0xFF00E5FF))
        )
    }
}

@Composable
private fun reviewInputColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent,
    unfocusedBorderColor = Color(0xFF282C45),
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White
)
