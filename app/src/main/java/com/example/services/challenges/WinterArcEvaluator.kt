package com.example.services.challenges

import android.content.Context
import com.example.HabitStatus
import com.example.TaskStatus
import com.example.database.AppDatabase
import com.example.database.ChallengeRepository
import com.example.database.FocusSessionEntity
import com.example.database.HabitEntity
import com.example.database.VitalRecordEntity
import com.example.localization.AppLanguage
import com.example.localization.ChallengeStrings
import com.example.localization.LanguageManager
import com.example.models.*
import com.example.services.CurrencyService
import com.example.services.DailyCheckpointManager
import com.example.services.SkillManager
import com.example.utils.PlannerDateHelper
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Specialized evaluator for the 11-rule, 4-group Winter Arc Challenge.
 * Operates strictly as an aggregation & check-in overlay over existing LevelUP modules
 * (Sport, Medical/Sleep, Focus, Skills, Android UsageStats, Habits, Wealth, Manual Check-ins).
 */
class WinterArcEvaluator(
    private val context: Context,
    private val db: AppDatabase,
    private val challengeRepository: ChallengeRepository
) {
    data class EvaluatedObjective(
        val currentValue: Double,
        val completed: Boolean,
        val dailyStatus: DailyRuleStatus,
        val detailNote: String,
        val statusBadgeText: String,
        val periodRecords: List<ObjectivePeriodRecord> = emptyList()
    )

    suspend fun evaluateObjective(
        challenge: Challenge,
        objective: ChallengeObjective,
        todayIso: String = PlannerDateHelper.getTodayIso()
    ): EvaluatedObjective? {
        val startIso = challenge.startDate
        val endIso = challenge.endDate
        val effectiveEndIso = if (todayIso < endIso) todayIso else endIso

        return when (objective.sourceMetric) {
            ChallengeSourceMetric.WORKOUT_COMPLETED -> {
                if (objective.type == ObjectiveType.COUNT &&
                    (challenge.templateId == "tpl_winter_arc" || objective.ruleGroup == RuleGroup.BODY_HEALTH)
                ) {
                    evaluate40Workouts(challenge.id, objective, startIso, endIso, todayIso)
                } else null
            }
            ChallengeSourceMetric.SLEEP_DURATION ->
                evaluateSleep7Plus(challenge.id, objective, startIso, endIso, effectiveEndIso, todayIso)
            ChallengeSourceMetric.READING_DURATION ->
                evaluateReading15MinDaily(challenge.id, objective, startIso, endIso, effectiveEndIso, todayIso)
            ChallengeSourceMetric.CZECH_LEARNING_DURATION ->
                evaluateCzech15MinDaily(challenge.id, objective, startIso, endIso, effectiveEndIso, todayIso)
            ChallengeSourceMetric.SOCIAL_MEDIA_LIMITS ->
                evaluateSocialMediaLimits(challenge.id, objective, startIso, endIso, effectiveEndIso, todayIso)
            ChallengeSourceMetric.DAILY_HABIT_COMPLETION ->
                evaluateCompleteAllHabits(challenge.id, objective, startIso, endIso, effectiveEndIso, todayIso)
            ChallengeSourceMetric.WEEKLY_REVIEW_COMPLETED ->
                evaluateWeeklyReview(challenge.id, objective, startIso, endIso, todayIso)
            ChallengeSourceMetric.NO_SUGAR_COMPLIANCE,
            ChallengeSourceMetric.NO_FAST_FOOD_COMPLIANCE,
            ChallengeSourceMetric.NO_NNN_COMPLIANCE ->
                evaluateManualDailyCheckIn(challenge.id, objective, startIso, endIso, effectiveEndIso, todayIso)
            ChallengeSourceMetric.WEEKLY_EXPENSES ->
                evaluateWeeklyBudget(challenge.id, objective, startIso, endIso, todayIso)
            else -> null
        }
    }

    // Rule 1: 40 Workouts (no weekly threshold, cancelled/deleted excluded, task/habit titles ignored)
    private suspend fun evaluate40Workouts(
        challengeId: String,
        objective: ChallengeObjective,
        startIso: String,
        endIso: String,
        todayIso: String
    ): EvaluatedObjective {
        val workouts = collectValidWorkouts(startIso, endIso)
        val total = workouts.size
        val todayCount = workouts.count { it.dateIso == todayIso }
        val lang = LanguageManager.currentLanguage.value
        val isUk = lang == AppLanguage.UK

        val status = when {
            todayCount > 0 -> DailyRuleStatus.COMPLETED
            total > 0 -> DailyRuleStatus.IN_PROGRESS
            else -> DailyRuleStatus.NOT_RECORDED
        }
        val badge = when {
            total == 0 -> ChallengeStrings.noWorkoutsYet(lang)
            todayCount > 0 -> if (isUk) "Сьогодні +$todayCount" else "Today +$todayCount"
            else -> "$total / ${objective.targetValue.toInt()}"
        }
        val detail = if (total == 0) {
            ChallengeStrings.noWorkoutsYet(lang)
        } else {
            ChallengeStrings.formatWorkouts(total, lang) + " / ${objective.targetValue.toInt()}"
        }

        val byDate = workouts.groupBy { it.dateIso }
        val records = byDate.entries.map { (date, list) ->
            ObjectivePeriodRecord(
                id = "${challengeId}_${objective.id}_$date",
                challengeId = challengeId,
                objectiveId = objective.id,
                periodKey = date,
                periodStart = date,
                periodEnd = date,
                measuredValue = list.size.toDouble(),
                targetValue = 1.0,
                status = DailyRuleStatus.COMPLETED,
                detailNote = ChallengeStrings.formatWorkouts(list.size, lang)
            )
        }

        return EvaluatedObjective(
            currentValue = total.toDouble(),
            completed = total >= objective.targetValue,
            dailyStatus = status,
            detailNote = detail,
            statusBadgeText = badge,
            periodRecords = records
        )
    }

    data class WorkoutEntry(val id: String, val dateIso: String, val durationMinutes: Int, val title: String)

    suspend fun collectValidWorkouts(startIso: String, endIso: String): List<WorkoutEntry> {
        val allSportEntities = challengeRepository.getAllSportWorkoutsDirect()
        val cancelledIds = allSportEntities
            .filter { !it.status.equals("COMPLETED", ignoreCase = true) }
            .map { it.id }
            .toSet()

        val result = mutableListOf<WorkoutEntry>()
        val seenIds = mutableSetOf<String>()

        allSportEntities
            .filter { it.status.equals("COMPLETED", ignoreCase = true) && it.dateIso in startIso..endIso }
            .forEach { w ->
                seenIds.add(w.id)
                result.add(WorkoutEntry(w.id, w.dateIso, w.durationMinutes, w.title))
            }

        val sportEvents = challengeRepository.getEventsForModuleInRange(
            ChallengeSourceModule.SPORT,
            startIso,
            endIso
        ).filter { it.sourceMetric == ChallengeSourceMetric.WORKOUT_COMPLETED.name }

        sportEvents.forEach { ev ->
            val key = ev.referenceId ?: ev.eventId
            if (!cancelledIds.contains(key) && !seenIds.contains(key)) {
                seenIds.add(key)
                result.add(WorkoutEntry(key, ev.dateIso, 45, ev.subtitle.ifBlank { ev.title }))
            }
        }

        try {
            val historyMap = SkillManager.getInstance(context).trainingHistory.value
            val workoutRecords = historyMap["workouts"].orEmpty() + historyMap["running"].orEmpty()
            workoutRecords.forEach { rec ->
                if (!rec.id.startsWith("seed_") && !cancelledIds.contains(rec.id) && !seenIds.contains(rec.id)) {
                    val recIso = PlannerDateHelper.formatEpochToIso(rec.timestamp)
                    if (recIso in startIso..endIso) {
                        seenIds.add(rec.id)
                        result.add(WorkoutEntry(rec.id, recIso, rec.minutes, rec.activityName))
                    }
                }
            }
        } catch (_: Exception) {
        }
        return result
    }

    // Rule 2: Sleep 7+ Hours (reads SLEEP records case-insensitively, overnight assigned to wake date)
    private suspend fun evaluateSleep7Plus(
        challengeId: String,
        objective: ChallengeObjective,
        startIso: String,
        endIso: String,
        effectiveEndIso: String,
        todayIso: String
    ): EvaluatedObjective {
        val allSleep = collectSleepRecordsInRange(startIso, endIso)
        val minutesByDate = allSleep.groupBy { it.date }.mapValues { (_, list) ->
            list.sumOf { rec -> (rec.valuePrimary * 60f + rec.valueSecondary).roundToInt().coerceAtLeast(0) }
        }
        val thresholdMin = objective.dailyThreshold.roundToInt().coerceAtLeast(420)
        val lang = LanguageManager.currentLanguage.value

        val records = mutableListOf<ObjectivePeriodRecord>()
        var completedDays = 0
        for (d in iterateDates(startIso, effectiveEndIso)) {
            val mins = minutesByDate[d]
            val st = when {
                mins == null -> DailyRuleStatus.NOT_RECORDED
                mins >= thresholdMin -> {
                    completedDays++
                    DailyRuleStatus.COMPLETED
                }
                else -> DailyRuleStatus.VIOLATED
            }
            records.add(
                ObjectivePeriodRecord(
                    id = "${challengeId}_${objective.id}_$d",
                    challengeId = challengeId,
                    objectiveId = objective.id,
                    periodKey = d,
                    periodStart = d,
                    periodEnd = d,
                    measuredValue = (mins ?: 0).toDouble(),
                    targetValue = thresholdMin.toDouble(),
                    status = st,
                    detailNote = if (mins == null) ChallengeStrings.noSleepData(lang) else formatMinutesHours(mins)
                )
            )
        }

        val todayMin = minutesByDate[todayIso]
        val todayStatus = when {
            todayMin == null -> DailyRuleStatus.NOT_RECORDED
            todayMin >= thresholdMin -> DailyRuleStatus.COMPLETED
            else -> DailyRuleStatus.VIOLATED
        }
        val badge = when (todayStatus) {
            DailyRuleStatus.NOT_RECORDED -> ChallengeStrings.noSleepData(lang)
            DailyRuleStatus.COMPLETED -> "${formatMinutesHours(todayMin!!)} ✓"
            DailyRuleStatus.VIOLATED -> "${formatMinutesHours(todayMin!!)} < 7h"
            DailyRuleStatus.IN_PROGRESS -> formatMinutesHours(todayMin ?: 0)
        }
        val detail = if (todayMin == null) {
            ChallengeStrings.noSleepData(lang)
        } else {
            "${ChallengeStrings.todayWord(lang)}: ${formatMinutesHours(todayMin)} / 7h"
        }

        return EvaluatedObjective(
            currentValue = completedDays.toDouble(),
            completed = completedDays >= objective.targetValue,
            dailyStatus = todayStatus,
            detailNote = detail,
            statusBadgeText = badge,
            periodRecords = records
        )
    }

    private suspend fun collectSleepRecordsInRange(startIso: String, endIso: String): List<VitalRecordEntity> {
        val raw = (db.medicalDao().getVitalRecordsByTypeDirect("SLEEP") +
            db.medicalDao().getVitalRecordsByTypeDirect("Sleep"))
        val seenIds = mutableSetOf<String>()
        val seenHcIds = mutableSetOf<String>()
        return raw.filter { rec ->
            if (rec.date !in startIso..endIso) return@filter false
            if (!seenIds.add(rec.id)) return@filter false
            val hcId = rec.healthConnectRecordId
            if (!hcId.isNullOrBlank() && !seenHcIds.add(hcId)) return@filter false
            true
        }
    }

    // Rule 3: Reading 15 Minutes Daily (Focus completed Reading sessions only)
    private suspend fun evaluateReading15MinDaily(
        challengeId: String,
        objective: ChallengeObjective,
        startIso: String,
        endIso: String,
        effectiveEndIso: String,
        todayIso: String
    ): EvaluatedObjective {
        val thresholdMin = objective.dailyThreshold.roundToInt().coerceAtLeast(15)
        val sessions = db.focusSessionDao().getAllFocusSessionsDirect().filter { session ->
            val iso = PlannerDateHelper.formatEpochToIso(session.createdAt)
            session.completed && iso in startIso..endIso && isReadingFocusSession(session)
        }
        val minutesByDate = sessions.groupBy { PlannerDateHelper.formatEpochToIso(it.createdAt) }
            .mapValues { (_, list) -> list.sumOf { sessionMinutes(it) } }

        return buildDailyFocusResult(
            challengeId = challengeId,
            objective = objective,
            minutesByDate = minutesByDate,
            thresholdMin = thresholdMin,
            startIso = startIso,
            effectiveEndIso = effectiveEndIso,
            todayIso = todayIso
        )
    }

    // Rule 4: Czech Learning 15 Minutes Daily (Focus Czech + Czech skill logs, zero double-counting)
    private suspend fun evaluateCzech15MinDaily(
        challengeId: String,
        objective: ChallengeObjective,
        startIso: String,
        endIso: String,
        effectiveEndIso: String,
        todayIso: String
    ): EvaluatedObjective {
        val thresholdMin = objective.dailyThreshold.roundToInt().coerceAtLeast(15)
        val sessions = db.focusSessionDao().getAllFocusSessionsDirect().filter { session ->
            val iso = PlannerDateHelper.formatEpochToIso(session.createdAt)
            session.completed && iso in startIso..endIso && isCzechFocusSession(session)
        }
        val minutesByDate = mutableMapOf<String, Int>()
        val seenSessionIds = mutableSetOf<String>()

        sessions.forEach { s ->
            val iso = PlannerDateHelper.formatEpochToIso(s.createdAt)
            seenSessionIds.add("focus_${s.id}")
            minutesByDate[iso] = (minutesByDate[iso] ?: 0) + sessionMinutes(s)
        }

        try {
            val skillId = objective.skillId ?: "czech_language"
            val czechRecords = SkillManager.getInstance(context).trainingHistory.value[skillId].orEmpty()
            czechRecords.forEach { rec ->
                if (!rec.id.startsWith("seed_") &&
                    !rec.id.startsWith("focus_") &&
                    !seenSessionIds.contains(rec.id)
                ) {
                    val iso = PlannerDateHelper.formatEpochToIso(rec.timestamp)
                    if (iso in startIso..endIso) {
                        minutesByDate[iso] = (minutesByDate[iso] ?: 0) + rec.minutes.coerceAtLeast(0)
                    }
                }
            }
        } catch (_: Exception) {
        }

        return buildDailyFocusResult(
            challengeId = challengeId,
            objective = objective,
            minutesByDate = minutesByDate,
            thresholdMin = thresholdMin,
            startIso = startIso,
            effectiveEndIso = effectiveEndIso,
            todayIso = todayIso
        )
    }

    private fun buildDailyFocusResult(
        challengeId: String,
        objective: ChallengeObjective,
        minutesByDate: Map<String, Int>,
        thresholdMin: Int,
        startIso: String,
        effectiveEndIso: String,
        todayIso: String
    ): EvaluatedObjective {
        val lang = LanguageManager.currentLanguage.value
        val records = mutableListOf<ObjectivePeriodRecord>()
        var completedDays = 0
        for (d in iterateDates(startIso, effectiveEndIso)) {
            val mins = minutesByDate[d] ?: 0
            val st = when {
                mins >= thresholdMin -> {
                    completedDays++
                    DailyRuleStatus.COMPLETED
                }
                mins > 0 && d == todayIso -> DailyRuleStatus.IN_PROGRESS
                mins > 0 -> DailyRuleStatus.VIOLATED
                else -> DailyRuleStatus.NOT_RECORDED
            }
            records.add(
                ObjectivePeriodRecord(
                    id = "${challengeId}_${objective.id}_$d",
                    challengeId = challengeId,
                    objectiveId = objective.id,
                    periodKey = d,
                    periodStart = d,
                    periodEnd = d,
                    measuredValue = mins.toDouble(),
                    targetValue = thresholdMin.toDouble(),
                    status = st,
                    detailNote = "$mins / $thresholdMin ${ChallengeStrings.minutesShort(lang)}"
                )
            )
        }
        val todayMins = minutesByDate[todayIso] ?: 0
        val todayStatus = when {
            todayMins >= thresholdMin -> DailyRuleStatus.COMPLETED
            todayMins > 0 -> DailyRuleStatus.IN_PROGRESS
            else -> DailyRuleStatus.NOT_RECORDED
        }
        val detail = ChallengeStrings.todayMinutesProgress(todayMins, thresholdMin, lang)
        val badge = when (todayStatus) {
            DailyRuleStatus.COMPLETED -> "$todayMins / $thresholdMin ${ChallengeStrings.minutesShort(lang)} ✓"
            DailyRuleStatus.IN_PROGRESS -> "$todayMins / $thresholdMin ${ChallengeStrings.minutesShort(lang)}"
            else -> ChallengeStrings.notRecordedBadge(lang)
        }
        return EvaluatedObjective(
            currentValue = completedDays.toDouble(),
            completed = completedDays >= objective.targetValue,
            dailyStatus = todayStatus,
            detailNote = detail,
            statusBadgeText = badge,
            periodRecords = records
        )
    }

    // Rule 5: Social Media Limits (TikTok / Instagram / Combined)
    private suspend fun evaluateSocialMediaLimits(
        challengeId: String,
        objective: ChallengeObjective,
        startIso: String,
        endIso: String,
        effectiveEndIso: String,
        todayIso: String
    ): EvaluatedObjective {
        val lang = LanguageManager.currentLanguage.value
        val limits = SocialMediaUsageTracker.getLimits(context)
        val records = mutableListOf<ObjectivePeriodRecord>()
        var completedDays = 0
        var todayUsage: SocialMediaDailyUsage? = null

        for (d in iterateDates(startIso, effectiveEndIso)) {
            val usage = SocialMediaUsageTracker.getDailyUsage(context, challengeRepository, d)
            if (d == todayIso) todayUsage = usage
            if (usage.status == DailyRuleStatus.COMPLETED) completedDays++
            records.add(
                ObjectivePeriodRecord(
                    id = "${challengeId}_${objective.id}_$d",
                    challengeId = challengeId,
                    objectiveId = objective.id,
                    periodKey = d,
                    periodStart = d,
                    periodEnd = d,
                    measuredValue = usage.combinedMinutes.toDouble(),
                    targetValue = limits.combinedLimitMinutes.toDouble(),
                    status = usage.status,
                    detailNote = if (usage.status == DailyRuleStatus.NOT_RECORDED) {
                        ChallengeStrings.noDataBadge(lang)
                    } else {
                        "TikTok ${usage.tiktokMinutes}m • IG ${usage.instagramMinutes}m"
                    }
                )
            )
        }

        val currentStatus = todayUsage?.status ?: DailyRuleStatus.NOT_RECORDED
        val minUnit = ChallengeStrings.minutesShort(lang)
        val detail = when (currentStatus) {
            DailyRuleStatus.NOT_RECORDED -> ChallengeStrings.noDataBadge(lang)
            else -> "TikTok ${todayUsage!!.tiktokMinutes}/${limits.tiktokLimitMinutes}$minUnit • IG ${todayUsage.instagramMinutes}/${limits.instagramLimitMinutes}$minUnit"
        }
        val badge = when (currentStatus) {
            DailyRuleStatus.COMPLETED -> "${todayUsage?.combinedMinutes ?: 0}/${limits.combinedLimitMinutes}$minUnit ✓"
            DailyRuleStatus.VIOLATED -> ChallengeStrings.limitExceededBadge(lang)
            else -> ChallengeStrings.noDataBadge(lang)
        }

        return EvaluatedObjective(
            currentValue = completedDays.toDouble(),
            completed = completedDays >= objective.targetValue,
            dailyStatus = currentStatus,
            detailNote = detail,
            statusBadgeText = badge,
            periodRecords = records
        )
    }

    // Rule 6: Complete All Habits (active + scheduled on date + existed on date)
    private suspend fun evaluateCompleteAllHabits(
        challengeId: String,
        objective: ChallengeObjective,
        startIso: String,
        endIso: String,
        effectiveEndIso: String,
        todayIso: String
    ): EvaluatedObjective {
        val lang = LanguageManager.currentLanguage.value
        val allHabits = db.habitDao().getAllHabitsDirect()
        val checkpointMap = try {
            DailyCheckpointManager.getInstance(context).checkpointMap.value
        } catch (_: Exception) {
            emptyMap()
        }

        val records = mutableListOf<ObjectivePeriodRecord>()
        var completedDays = 0
        var todayTotal = 0
        var todayCompleted = 0
        var todayStatus = DailyRuleStatus.NOT_RECORDED

        for (d in iterateDates(startIso, effectiveEndIso)) {
            val scheduledHabits = activeScheduledHabitsForDate(allHabits, d)
            val total = scheduledHabits.size
            val done = scheduledHabits.count { h ->
                if (d == todayIso) {
                    h.completed || (h.maxValue > 0f && h.currentValue >= h.maxValue)
                } else {
                    checkpointMap[h.id]?.get(d)?.status?.name == "COMPLETED"
                }
            }
            val st = when {
                total == 0 -> DailyRuleStatus.NOT_RECORDED
                done == total -> {
                    completedDays++
                    DailyRuleStatus.COMPLETED
                }
                d == todayIso && done > 0 -> DailyRuleStatus.IN_PROGRESS
                d < todayIso -> DailyRuleStatus.VIOLATED
                else -> DailyRuleStatus.NOT_RECORDED
            }
            if (d == todayIso) {
                todayTotal = total
                todayCompleted = done
                todayStatus = st
            }
            records.add(
                ObjectivePeriodRecord(
                    id = "${challengeId}_${objective.id}_$d",
                    challengeId = challengeId,
                    objectiveId = objective.id,
                    periodKey = d,
                    periodStart = d,
                    periodEnd = d,
                    measuredValue = done.toDouble(),
                    targetValue = total.toDouble(),
                    status = st,
                    detailNote = if (total == 0) ChallengeStrings.noScheduledHabits(lang) else "$done / $total"
                )
            )
        }

        val detail = if (todayTotal == 0) {
            ChallengeStrings.noScheduledHabits(lang)
        } else {
            "${ChallengeStrings.todayWord(lang)}: $todayCompleted / $todayTotal"
        }
        val badge = when {
            todayTotal == 0 -> ChallengeStrings.noScheduledHabits(lang)
            todayStatus == DailyRuleStatus.COMPLETED -> "$todayCompleted / $todayTotal ✓"
            else -> "$todayCompleted / $todayTotal"
        }

        return EvaluatedObjective(
            currentValue = completedDays.toDouble(),
            completed = completedDays >= objective.targetValue,
            dailyStatus = todayStatus,
            detailNote = detail,
            statusBadgeText = badge,
            periodRecords = records
        )
    }

    private fun activeScheduledHabitsForDate(habits: List<HabitEntity>, dateIso: String): List<HabitEntity> {
        return habits.filter { habit ->
            if (habit.status != HabitStatus.ACTIVE) return@filter false
            val createdIso = if (habit.createdAt > 0L) PlannerDateHelper.formatEpochToIso(habit.createdAt) else ""
            if (createdIso.isNotBlank() && createdIso > dateIso) return@filter false
            PlannerDateHelper.isHabitScheduledForDate(habit.schedule, dateIso)
        }
    }

    // Rule 7: Weekly Review
    private suspend fun evaluateWeeklyReview(
        challengeId: String,
        objective: ChallengeObjective,
        startIso: String,
        endIso: String,
        todayIso: String
    ): EvaluatedObjective {
        val lang = LanguageManager.currentLanguage.value
        val periods = ChallengeTemplates.calculateChallengeWeekPeriods(startIso, endIso, todayIso)
        val reviews = challengeRepository.getWeeklyReviewsDirect(challengeId).associateBy { it.weekNumber }

        val records = mutableListOf<ObjectivePeriodRecord>()
        var completedCount = 0
        var currentDone = false

        periods.forEach { p ->
            val review = reviews[p.weekNumber]
            val isDone = review != null && review.completedAt > 0L
            if (isDone) completedCount++
            if (p.isCurrent) currentDone = isDone

            val st = when {
                isDone -> DailyRuleStatus.COMPLETED
                p.isCurrent -> DailyRuleStatus.NOT_RECORDED
                todayIso > p.endDate -> DailyRuleStatus.VIOLATED
                else -> DailyRuleStatus.NOT_RECORDED
            }
            records.add(
                ObjectivePeriodRecord(
                    id = "${challengeId}_${objective.id}_w${p.weekNumber}",
                    challengeId = challengeId,
                    objectiveId = objective.id,
                    periodKey = "W${p.weekNumber}",
                    periodStart = p.startDate,
                    periodEnd = p.endDate,
                    measuredValue = if (isDone) 1.0 else 0.0,
                    targetValue = 1.0,
                    status = st,
                    detailNote = if (isDone) ChallengeStrings.completedWord(lang) else ChallengeStrings.weeklyReviewPending(lang)
                )
            )
        }

        val currentStatus = if (currentDone) DailyRuleStatus.COMPLETED else DailyRuleStatus.NOT_RECORDED
        val badge = if (currentDone) ChallengeStrings.completedWord(lang) + " ✓" else ChallengeStrings.weeklyReviewPending(lang)
        val detail = "${ChallengeStrings.formatWeeks(completedCount, lang)} / ${periods.size}"

        return EvaluatedObjective(
            currentValue = completedCount.toDouble(),
            completed = completedCount >= periods.size,
            dailyStatus = currentStatus,
            detailNote = detail,
            statusBadgeText = badge,
            periodRecords = records
        )
    }

    // Rules 8, 9, 10: No Sugar / No Fast Food / No NNN (strict manual check-in)
    private suspend fun evaluateManualDailyCheckIn(
        challengeId: String,
        objective: ChallengeObjective,
        startIso: String,
        endIso: String,
        effectiveEndIso: String,
        todayIso: String
    ): EvaluatedObjective {
        val lang = LanguageManager.currentLanguage.value
        val checkIns = challengeRepository.getManualCheckInsForObjective(challengeId, objective.id)
            .associateBy { it.localDate }

        val records = mutableListOf<ObjectivePeriodRecord>()
        var completedDays = 0
        for (d in iterateDates(startIso, effectiveEndIso)) {
            val ci = checkIns[d]
            val st = when (ci?.status) {
                CheckInStatus.COMPLETED -> {
                    completedDays++
                    DailyRuleStatus.COMPLETED
                }
                CheckInStatus.VIOLATED -> DailyRuleStatus.VIOLATED
                else -> DailyRuleStatus.NOT_RECORDED
            }
            records.add(
                ObjectivePeriodRecord(
                    id = "${challengeId}_${objective.id}_$d",
                    challengeId = challengeId,
                    objectiveId = objective.id,
                    periodKey = d,
                    periodStart = d,
                    periodEnd = d,
                    measuredValue = if (st == DailyRuleStatus.COMPLETED) 1.0 else 0.0,
                    targetValue = 1.0,
                    status = st,
                    detailNote = ci?.note.orEmpty()
                )
            )
        }

        val todayCheckIn = checkIns[todayIso]?.status ?: CheckInStatus.NOT_RECORDED
        val todayStatus = when (todayCheckIn) {
            CheckInStatus.COMPLETED -> DailyRuleStatus.COMPLETED
            CheckInStatus.VIOLATED -> DailyRuleStatus.VIOLATED
            CheckInStatus.NOT_RECORDED -> DailyRuleStatus.NOT_RECORDED
        }
        val badge = when (todayStatus) {
            DailyRuleStatus.COMPLETED -> "${ChallengeStrings.completedWord(lang)} ✓"
            DailyRuleStatus.VIOLATED -> ChallengeStrings.violatedWord(lang)
            else -> ChallengeStrings.notRecordedBadge(lang)
        }
        val detail = "${ChallengeStrings.formatDays(completedDays, lang)} / ${objective.targetValue.toInt()}"

        return EvaluatedObjective(
            currentValue = completedDays.toDouble(),
            completed = completedDays >= objective.targetValue,
            dailyStatus = todayStatus,
            detailNote = detail,
            statusBadgeText = badge,
            periodRecords = records
        )
    }

    // Rule 11: Weekly Budget <= 2,000 Kč/week (Mon-Sun calendar weeks, EXPENSE only, CZK conversion)
    private suspend fun evaluateWeeklyBudget(
        challengeId: String,
        objective: ChallengeObjective,
        startIso: String,
        endIso: String,
        todayIso: String
    ): EvaluatedObjective {
        val lang = LanguageManager.currentLanguage.value
        val weeks = ChallengeTemplates.calculateCalendarWeeksMonSun(startIso, endIso, todayIso)
        val limitCzk = objective.dailyThreshold.takeIf { it > 0.0 } ?: 2000.0
        val accountsById = db.wealthDao().getAllAccountsDirect().associateBy { it.id }
        val expenses = db.wealthDao().getAllTransactionsDirect()
            .filter { it.type.equals("EXPENSE", ignoreCase = true) }

        val records = mutableListOf<ObjectivePeriodRecord>()
        var weeksWithinLimit = 0
        var currentWeekSpent = 0.0
        var currentWeekStatus = DailyRuleStatus.NOT_RECORDED

        weeks.forEach { w ->
            if (w.startDate > todayIso) {
                records.add(
                    ObjectivePeriodRecord(
                        id = "${challengeId}_${objective.id}_w${w.weekNumber}",
                        challengeId = challengeId,
                        objectiveId = objective.id,
                        periodKey = "W${w.weekNumber}",
                        periodStart = w.startDate,
                        periodEnd = w.endDate,
                        measuredValue = 0.0,
                        targetValue = limitCzk,
                        status = DailyRuleStatus.NOT_RECORDED,
                        detailNote = "${w.startDate} – ${w.endDate}"
                    )
                )
                return@forEach
            }

            val weekTotalCzk = expenses.filter { tx ->
                val txIso = PlannerDateHelper.formatEpochToIso(tx.date)
                txIso in w.startDate..w.endDate
            }.sumOf { tx ->
                val srcCurrency = tx.accountId?.let { accountsById[it]?.currency } ?: "Kč"
                CurrencyService.convert(tx.amount, srcCurrency, "CZK")
            }

            val exceeded = weekTotalCzk > limitCzk + 0.0001
            val st = if (exceeded) DailyRuleStatus.VIOLATED else {
                weeksWithinLimit++
                DailyRuleStatus.COMPLETED
            }
            if (w.isCurrent || (todayIso in w.startDate..w.endDate)) {
                currentWeekSpent = weekTotalCzk
                currentWeekStatus = st
            }

            records.add(
                ObjectivePeriodRecord(
                    id = "${challengeId}_${objective.id}_w${w.weekNumber}",
                    challengeId = challengeId,
                    objectiveId = objective.id,
                    periodKey = "W${w.weekNumber}",
                    periodStart = w.startDate,
                    periodEnd = w.endDate,
                    measuredValue = weekTotalCzk,
                    targetValue = limitCzk,
                    status = st,
                    detailNote = if (exceeded) {
                        val over = (weekTotalCzk - limitCzk).roundToInt()
                        "${formatCzk(weekTotalCzk)} / ${formatCzk(limitCzk)} (+$over Kč)"
                    } else {
                        "${formatCzk(weekTotalCzk)} / ${formatCzk(limitCzk)}"
                    }
                )
            )
        }

        // If todayIso is outside challenge range, pick last started week
        if (currentWeekStatus == DailyRuleStatus.NOT_RECORDED) {
            val lastStarted = records.lastOrNull { it.status != DailyRuleStatus.NOT_RECORDED }
            if (lastStarted != null) {
                currentWeekSpent = lastStarted.measuredValue
                currentWeekStatus = lastStarted.status
            }
        }

        val detail = "${formatCzk(currentWeekSpent)} / ${formatCzk(limitCzk)}"
        val badge = when (currentWeekStatus) {
            DailyRuleStatus.COMPLETED -> ChallengeStrings.withinLimitBadge(lang)
            DailyRuleStatus.VIOLATED -> ChallengeStrings.limitExceededBadge(lang)
            else -> ChallengeStrings.withinLimitBadge(lang)
        }

        return EvaluatedObjective(
            currentValue = weeksWithinLimit.toDouble(),
            completed = weeksWithinLimit >= weeks.size && todayIso > endIso,
            dailyStatus = currentWeekStatus,
            detailNote = detail,
            statusBadgeText = badge,
            periodRecords = records
        )
    }

    suspend fun computeWeeklyStatsSnapshot(
        challenge: Challenge,
        weekPeriod: ChallengeWeekPeriod
    ): WeeklyReviewStatsSnapshot {
        val startIso = weekPeriod.startDate
        val endIso = weekPeriod.endDate

        val workoutsCount = collectValidWorkouts(startIso, endIso).size

        val tasksCompletedCount = db.taskDao().getAllTasksDirect().count { entity ->
            val isCompleted = entity.status == TaskStatus.COMPLETED || entity.status == TaskStatus.ARCHIVED_COMPLETED
            if (!isCompleted) return@count false
            val completionIso = if (entity.completedAt != null && entity.completedAt > 0L) {
                PlannerDateHelper.formatEpochToIso(entity.completedAt)
            } else {
                PlannerDateHelper.resolveTaskDateIso(entity.dueDate, entity.createdAt)
            }
            completionIso in startIso..endIso
        }

        val allHabits = db.habitDao().getAllHabitsDirect()
        val checkpointMap = try {
            DailyCheckpointManager.getInstance(context).checkpointMap.value
        } catch (_: Exception) {
            emptyMap()
        }
        val todayIso = PlannerDateHelper.getTodayIso()
        var totalScheduledHabitSlots = 0
        var totalCompletedHabitSlots = 0
        for (d in iterateDates(startIso, if (todayIso < endIso) todayIso else endIso)) {
            val scheduled = activeScheduledHabitsForDate(allHabits, d)
            totalScheduledHabitSlots += scheduled.size
            totalCompletedHabitSlots += scheduled.count { h ->
                if (d == todayIso) h.completed || (h.maxValue > 0f && h.currentValue >= h.maxValue)
                else checkpointMap[h.id]?.get(d)?.status?.name == "COMPLETED"
            }
        }
        val habitsPct = if (totalScheduledHabitSlots > 0) {
            ((totalCompletedHabitSlots.toFloat() / totalScheduledHabitSlots.toFloat()) * 100f).roundToInt()
        } else 0

        val focusSessions = db.focusSessionDao().getAllFocusSessionsDirect().filter { s ->
            val iso = PlannerDateHelper.formatEpochToIso(s.createdAt)
            s.completed && iso in startIso..endIso
        }
        val totalFocusMin = focusSessions.sumOf { sessionMinutes(it) }
        val readingMin = focusSessions.filter { isReadingFocusSession(it) }.sumOf { sessionMinutes(it) }
        var czechMin = focusSessions.filter { isCzechFocusSession(it) }.sumOf { sessionMinutes(it) }
        try {
            val skillLogs = SkillManager.getInstance(context).trainingHistory.value["czech_language"].orEmpty()
            czechMin += skillLogs.filter { rec ->
                !rec.id.startsWith("seed_") &&
                    !rec.id.startsWith("focus_") &&
                    PlannerDateHelper.formatEpochToIso(rec.timestamp) in startIso..endIso
            }.sumOf { it.minutes.coerceAtLeast(0) }
        } catch (_: Exception) {
        }

        val accountsById = db.wealthDao().getAllAccountsDirect().associateBy { it.id }
        val wealthExpensesCzk = db.wealthDao().getAllTransactionsDirect()
            .filter { tx ->
                tx.type.equals("EXPENSE", ignoreCase = true) &&
                    PlannerDateHelper.formatEpochToIso(tx.date) in startIso..endIso
            }.sumOf { tx ->
                val curr = tx.accountId?.let { accountsById[it]?.currency } ?: "Kč"
                CurrencyService.convert(tx.amount, curr, "CZK")
            }

        val sleepTargetDays = collectSleepRecordsInRange(startIso, endIso)
            .groupBy { it.date }
            .count { (_, list) -> list.sumOf { (it.valuePrimary * 60f + it.valueSecondary).roundToInt() } >= 420 }

        var socialOkDays = 0
        for (d in iterateDates(startIso, if (todayIso < endIso) todayIso else endIso)) {
            if (SocialMediaUsageTracker.getDailyUsage(context, challengeRepository, d).status == DailyRuleStatus.COMPLETED) {
                socialOkDays++
            }
        }

        val compliance = (challenge.progress * 100f).coerceIn(0f, 100f)

        return WeeklyReviewStatsSnapshot(
            workoutsCount = workoutsCount,
            tasksCompletedCount = tasksCompletedCount,
            habitsCompletionPercent = habitsPct,
            totalFocusMinutes = totalFocusMin,
            readingMinutes = readingMin,
            czechMinutes = czechMin,
            wealthExpensesCzk = wealthExpensesCzk,
            winterArcCompliancePercent = compliance,
            sleepTargetDays = sleepTargetDays,
            socialMediaWithinLimitDays = socialOkDays
        )
    }

    suspend fun computeOverviewStats(
        challenge: Challenge,
        todayIso: String = PlannerDateHelper.getTodayIso()
    ): WinterArcOverviewStats {
        val totalDays = ChallengeEngine.daysBetweenInclusive(challenge.startDate, challenge.endDate)
        val dayNum = ChallengeEngine.currentDayNumber(challenge.startDate, challenge.endDate, todayIso)
        val calendarPct = ChallengeEngine.calendarProgress(challenge.startDate, challenge.endDate, todayIso) * 100f
        val overallCompliancePct = (challenge.progress * 100f).coerceIn(0f, 100f)

        val completedToday = challenge.objectives.count { it.dailyStatus == DailyRuleStatus.COMPLETED }
        val inProgressToday = challenge.objectives.count { it.dailyStatus == DailyRuleStatus.IN_PROGRESS }
        val violatedToday = challenge.objectives.count { it.dailyStatus == DailyRuleStatus.VIOLATED }
        val notRecordedToday = challenge.objectives.count { it.dailyStatus == DailyRuleStatus.NOT_RECORDED }

        val workoutsObj = challenge.objectives.firstOrNull { it.sourceMetric == ChallengeSourceMetric.WORKOUT_COMPLETED }
        val totalWorkouts = workoutsObj?.currentValue?.roundToInt() ?: 0
        val workoutsTarget = workoutsObj?.targetValue?.roundToInt() ?: 40

        val budgetObj = challenge.objectives.firstOrNull { it.sourceMetric == ChallengeSourceMetric.WEEKLY_EXPENSES }
        val weeklyBudgetLimit = budgetObj?.dailyThreshold?.takeIf { it > 0.0 } ?: 2000.0
        val monSunWeeks = ChallengeTemplates.calculateCalendarWeeksMonSun(challenge.startDate, challenge.endDate, todayIso)
        val curBudgetWeek = monSunWeeks.firstOrNull { it.isCurrent } ?: monSunWeeks.lastOrNull()
        val accountsById = db.wealthDao().getAllAccountsDirect().associateBy { it.id }
        val thisWeekExpensesCzk = if (curBudgetWeek != null) {
            db.wealthDao().getAllTransactionsDirect()
                .filter { tx ->
                    tx.type.equals("EXPENSE", ignoreCase = true) &&
                        PlannerDateHelper.formatEpochToIso(tx.date) in curBudgetWeek.startDate..curBudgetWeek.endDate
                }.sumOf { tx ->
                    val curr = tx.accountId?.let { accountsById[it]?.currency } ?: "Kč"
                    CurrencyService.convert(tx.amount, curr, "CZK")
                }
        } else 0.0

        val challengeWeeks = ChallengeTemplates.calculateChallengeWeekPeriods(challenge.startDate, challenge.endDate, todayIso)
        val curChallengeWeek = challengeWeeks.firstOrNull { it.isCurrent } ?: challengeWeeks.lastOrNull()
        val weeklyReviewDone = curChallengeWeek?.let { w ->
            challengeRepository.getWeeklyReviewForWeek(challenge.id, w.weekNumber) != null
        } ?: false
        val weekStats = curChallengeWeek?.let { computeWeeklyStatsSnapshot(challenge, it) } ?: WeeklyReviewStatsSnapshot()

        return WinterArcOverviewStats(
            dayNumber = dayNum,
            totalDays = totalDays,
            calendarPercent = calendarPct,
            overallCompliancePercent = overallCompliancePct,
            completedRulesToday = completedToday,
            inProgressRulesToday = inProgressToday,
            violatedRulesToday = violatedToday,
            notRecordedRulesToday = notRecordedToday,
            totalWorkouts = totalWorkouts,
            workoutsTarget = workoutsTarget,
            thisWeekExpensesCzk = thisWeekExpensesCzk,
            weeklyBudgetLimitCzk = weeklyBudgetLimit,
            currentWeekPeriod = curChallengeWeek,
            weeklyReviewCompletedThisWeek = weeklyReviewDone,
            weekStatsSnapshot = weekStats
        )
    }

    companion object {
        fun isReadingFocusSession(session: FocusSessionEntity): Boolean {
            if (session.category.equals("Reading", ignoreCase = true)) return true
            if (session.category.equals("General", ignoreCase = true) || session.category.isBlank()) {
                val n = session.name.lowercase(Locale.US)
                return n.contains("read") || n.contains("book") || n.contains("чит") || n.contains("книг")
            }
            return false
        }

        fun isCzechFocusSession(session: FocusSessionEntity): Boolean {
            if (session.category.equals("Czech Learning", ignoreCase = true) ||
                session.category.equals("Czech", ignoreCase = true)
            ) return true
            if (session.category.equals("General", ignoreCase = true) || session.category.isBlank()) {
                val n = session.name.lowercase(Locale.US)
                return n.contains("czech") || n.contains("чеськ")
            }
            return false
        }

        fun sessionMinutes(session: FocusSessionEntity): Int {
            return (session.elapsedSeconds / 60).coerceAtLeast(if (session.completed) session.durationMinutes else 0)
        }

        fun iterateDates(startIso: String, endIso: String): List<String> {
            if (startIso.isBlank() || endIso.isBlank() || startIso > endIso) return emptyList()
            val list = mutableListOf<String>()
            var cur = startIso
            var guard = 0
            while (cur <= endIso && guard < 400) {
                list.add(cur)
                cur = PlannerDateHelper.addDays(cur, 1)
                guard++
            }
            return list
        }

        fun formatMinutesHours(minutes: Int): String {
            val h = minutes / 60
            val m = minutes % 60
            return if (m == 0) "${h}h" else "${h}h ${m}m"
        }

        fun formatCzk(amount: Double): String {
            val rounded = amount.roundToInt()
            return String.format(Locale.US, "%,d Kč", rounded).replace(',', ' ')
        }
    }
}
