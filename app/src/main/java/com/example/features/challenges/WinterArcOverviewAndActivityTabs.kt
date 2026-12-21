package com.example.features.challenges

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.models.*
import com.example.services.challenges.WinterArcEvaluator
import com.example.utils.PlannerDateHelper

@Composable
fun WinterArcOverviewTab(
    challenge: Challenge,
    overview: WinterArcOverviewStats,
    todayIso: String,
    lang: AppLanguage,
    onOpenRuleDetail: (objectiveId: String) -> Unit,
    onOpenWeeklyReview: (weekNumber: Int) -> Unit,
    onQuickCheckIn: (ChallengeObjective, CheckInStatus) -> Unit,
    onViewAllRules: () -> Unit
) {
    val isUk = lang == AppLanguage.UK
    val accent = Color(challenge.accentColorHex)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Today's Rules Snapshot
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("winter_arc_today_snapshot"),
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUk) "СТАН ПРАВИЛ СЬОГОДНІ" else "TODAY'S 11-RULE SNAPSHOT",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    TextButton(
                        onClick = onViewAllRules,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isUk) "Усі 11 →" else "All 11 →",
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
                    SnapshotPill(
                        count = overview.completedRulesToday,
                        label = if (isUk) "Виконано" else "Done",
                        color = Color(0xFF10B981),
                        modifier = Modifier.weight(1f)
                    )
                    SnapshotPill(
                        count = overview.inProgressRulesToday,
                        label = if (isUk) "Триває" else "Active",
                        color = Color(0xFF38BDF8),
                        modifier = Modifier.weight(1f)
                    )
                    SnapshotPill(
                        count = overview.violatedRulesToday,
                        label = if (isUk) "Збій" else "Violated",
                        color = Color(0xFFEF4444),
                        modifier = Modifier.weight(1f)
                    )
                    SnapshotPill(
                        count = overview.notRecordedRulesToday,
                        label = if (isUk) "Очікує" else "Pending",
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. Key Metrics Row: 40 Workouts & Weekly Budget
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                onClick = {
                    challenge.objectives.firstOrNull { it.sourceMetric == ChallengeSourceMetric.WORKOUT_COMPLETED }?.let {
                        onOpenRuleDetail(it.id)
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isUk) "40 ТРЕНУВАНЬ" else "40 WORKOUTS",
                        color = Color(0xFF38BDF8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${overview.totalWorkouts} / ${overview.workoutsTarget}",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (overview.totalWorkouts == 0) ChallengeStrings.noWorkoutsYet(lang)
                        else "${((overview.totalWorkouts * 100) / overview.workoutsTarget.coerceAtLeast(1))}%",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val overBudget = overview.thisWeekExpensesCzk > overview.weeklyBudgetLimitCzk + 0.0001
            val budgetColor = if (overBudget) Color(0xFFEF4444) else Color(0xFF10B981)
            Card(
                onClick = {
                    challenge.objectives.firstOrNull { it.sourceMetric == ChallengeSourceMetric.WEEKLY_EXPENSES }?.let {
                        onOpenRuleDetail(it.id)
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
                border = BorderStroke(1.dp, budgetColor.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isUk) "БЮДЖЕТ ТИЖНЯ" else "WEEKLY BUDGET",
                        color = budgetColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = WinterArcEvaluator.formatCzk(overview.thisWeekExpensesCzk),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Text(
                        text = if (overBudget) ChallengeStrings.limitExceededBadge(lang) else ChallengeStrings.withinLimitBadge(lang),
                        color = budgetColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 3. Weekly Review Callout Card
        val curWeek = overview.currentWeekPeriod
        if (curWeek != null) {
            val reviewColor = if (overview.weeklyReviewCompletedThisWeek) Color(0xFF10B981) else Color(0xFFA855F7)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("winter_arc_weekly_review_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF121427)),
                border = BorderStroke(1.dp, reviewColor.copy(alpha = 0.45f))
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
                                text = if (isUk) "ТИЖНЕВИЙ ОГЛЯД • Тиждень ${curWeek.weekNumber}" else "WEEKLY REVIEW • Week ${curWeek.weekNumber}",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${curWeek.startDate} — ${curWeek.endDate}",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.5.sp
                            )
                        }
                        Surface(
                            color = reviewColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, reviewColor.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = if (overview.weeklyReviewCompletedThisWeek) ChallengeStrings.completedWord(lang)
                                else ChallengeStrings.weeklyReviewPending(lang),
                                color = reviewColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Live Week Snapshot mini metrics
                    val ws = overview.weekStatsSnapshot
                    Text(
                        text = if (isUk) {
                            "Завдання: ${ws.tasksCompletedCount} • Звички: ${ws.habitsCompletionPercent}% • Фокус: ${ws.totalFocusMinutes} хв • Сон ≥7г: ${ws.sleepTargetDays}д"
                        } else {
                            "Tasks: ${ws.tasksCompletedCount} • Habits: ${ws.habitsCompletionPercent}% • Focus: ${ws.totalFocusMinutes} min • Sleep ≥7h: ${ws.sleepTargetDays}d"
                        },
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Button(
                        onClick = { onOpenWeeklyReview(curWeek.weekNumber) },
                        colors = ButtonDefaults.buttonColors(containerColor = reviewColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("winter_arc_open_weekly_review_btn")
                    ) {
                        Text(
                            text = if (overview.weeklyReviewCompletedThisWeek) ChallengeStrings.viewEditWeeklyReviewCta(lang)
                            else ChallengeStrings.weeklyReviewCta(lang),
                            color = Color(0xFF060913),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // 4. Quick Manual Daily Check-Ins (No Sugar, No Fast Food, No NNN)
        val checkInObjectives = challenge.objectives.filter { it.type == ObjectiveType.DAILY_CHECK_IN }
        if (checkInObjectives.isNotEmpty() && challenge.status == ChallengeStatus.ACTIVE) {
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                    Text(
                        text = if (isUk) "ЩОДЕННІ ВІДМІТКИ СЬОГОДНІ ($todayIso)" else "TODAY'S CHECK-INS ($todayIso)",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    checkInObjectives.forEach { obj ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF15182B))
                                .clickable { onOpenRuleDetail(obj.id) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (obj.isPrivate) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Private",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = ChallengeStrings.localizedRuleTitle(obj, lang),
                                        color = Color.White,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = obj.statusBadgeText.ifBlank { ChallengeStrings.notRecordedBadge(lang) },
                                        color = dailyStatusColor(obj.dailyStatus),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onQuickCheckIn(obj, CheckInStatus.COMPLETED) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (obj.dailyStatus == DailyRuleStatus.COMPLETED) Color(0xFF10B981) else Color(0xFF2B314E)
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (obj.dailyStatus == DailyRuleStatus.COMPLETED) Color(0xFF10B981).copy(alpha = 0.2f) else Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .height(36.dp)
                                        .testTag("quick_checkin_done_${obj.id}")
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = "Completed", tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                                }
                                OutlinedButton(
                                    onClick = { onQuickCheckIn(obj, CheckInStatus.VIOLATED) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (obj.dailyStatus == DailyRuleStatus.VIOLATED) Color(0xFFEF4444) else Color(0xFF2B314E)
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (obj.dailyStatus == DailyRuleStatus.VIOLATED) Color(0xFFEF4444).copy(alpha = 0.2f) else Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .height(36.dp)
                                        .testTag("quick_checkin_fail_${obj.id}")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Violated", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapshotPill(
    count: Int,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "$count",
            color = color,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            color = Color(0xFFCBD5E1),
            fontSize = 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun WinterArcActivityTab(
    activityEntries: List<ChallengeActivityEntry>,
    selectedFilter: WinterArcActivityFilter,
    todayIso: String,
    lang: AppLanguage,
    onSelectFilter: (WinterArcActivityFilter) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(WinterArcActivityFilter.entries) { filter ->
                val isSel = selectedFilter == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSel) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF101220))
                        .border(1.dp, if (isSel) Color(0xFF00E5FF) else Color(0xFF202338), RoundedCornerShape(12.dp))
                        .clickable { onSelectFilter(filter) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("winter_activity_filter_${filter.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ChallengeStrings.activityFilterLabel(filter, lang),
                        color = if (isSel) Color.White else Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        if (activityEntries.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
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
        } else {
            activityEntries.forEach { entry ->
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
                    modifier = Modifier.fillMaxWidth(),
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
                        if (entry.deltaText.isNotBlank()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = entry.deltaText,
                                color = modColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

fun dailyStatusColor(status: DailyRuleStatus): Color = when (status) {
    DailyRuleStatus.COMPLETED -> Color(0xFF10B981)
    DailyRuleStatus.IN_PROGRESS -> Color(0xFF38BDF8)
    DailyRuleStatus.VIOLATED -> Color(0xFFEF4444)
    DailyRuleStatus.NOT_RECORDED -> Color(0xFF94A3B8)
}
