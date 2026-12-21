package com.example.services.challenges

import android.content.Context
import com.example.TaskStatus
import com.example.database.AppDatabase
import com.example.database.ChallengeRepository
import com.example.models.*
import com.example.services.DailyCheckpointManager
import com.example.services.SkillManager
import com.example.services.StreakManager
import com.example.utils.PlannerDateHelper
import java.util.Calendar

/**
 * Resolves live Objective progress directly from existing LevelUP module data sources
 * (Tasks, Habits, Sport, Focus, Streaks, Wealth, Nutrition, Skills, Medical, Manual).
 *
 * All date range filtering uses the user's local device calendar date (ISO YYYY-MM-DD),
 * never UTC, and always recalculates from source truth so deleted/edited entries update accurately.
 */
class ObjectiveResolver(
    private val context: Context,
    private val db: AppDatabase,
    private val challengeRepository: ChallengeRepository
) {
    private val winterArcEvaluator = WinterArcEvaluator(context, db, challengeRepository)

    data class ResolvedObjectiveResult(
        val currentValue: Double,
        val completed: Boolean,
        val detailNote: String = "",
        val dailyStatus: DailyRuleStatus = DailyRuleStatus.NOT_RECORDED,
        val statusBadgeText: String = "",
        val periodRecords: List<ObjectivePeriodRecord> = emptyList()
    )

    suspend fun resolveObjective(
        challenge: Challenge,
        objective: ChallengeObjective,
        todayIso: String = PlannerDateHelper.getTodayIso()
    ): ResolvedObjectiveResult {
        winterArcEvaluator.evaluateObjective(challenge, objective, todayIso)?.let { eval ->
            return ResolvedObjectiveResult(
                currentValue = eval.currentValue,
                completed = eval.completed,
                detailNote = eval.detailNote,
                dailyStatus = eval.dailyStatus,
                statusBadgeText = eval.statusBadgeText,
                periodRecords = eval.periodRecords
            )
        }

        val startIso = challenge.startDate
        val endIso = challenge.endDate
        val effectiveEndIso = if (todayIso < endIso) todayIso else endIso

        return when (objective.sourceModule) {
            ChallengeSourceModule.TASKS -> resolveTasksObjective(objective, startIso, endIso, todayIso)
            ChallengeSourceModule.HABITS -> resolveHabitsObjective(objective, startIso, endIso, todayIso)
            ChallengeSourceModule.SPORT -> resolveSportObjective(objective, startIso, endIso, effectiveEndIso)
            ChallengeSourceModule.FOCUS -> resolveFocusObjective(objective, startIso, endIso, todayIso)
            ChallengeSourceModule.STREAKS -> resolveStreaksObjective(objective)
            ChallengeSourceModule.WEALTH -> resolveWealthObjective(objective, startIso, endIso)
            ChallengeSourceModule.NUTRITION -> resolveNutritionObjective(objective, startIso, endIso)
            ChallengeSourceModule.SKILLS -> resolveSkillsObjective(objective, startIso, endIso)
            ChallengeSourceModule.MEDICAL -> resolveMedicalObjective(objective, startIso, endIso)
            ChallengeSourceModule.ANDROID_USAGE -> resolveManualObjective(objective)
            ChallengeSourceModule.CHALLENGE -> resolveManualObjective(objective)
            ChallengeSourceModule.MANUAL -> resolveManualObjective(objective)
        }
    }

    private suspend fun resolveTasksObjective(
        objective: ChallengeObjective,
        startIso: String,
        endIso: String,
        todayIso: String
    ): ResolvedObjectiveResult {
        val allTasks = db.taskDao().getAllTasksDirect()
        val completedInRange = allTasks.filter { entity ->
            val isCompleted = entity.status == TaskStatus.COMPLETED || entity.status == TaskStatus.ARCHIVED_COMPLETED
            if (!isCompleted) return@filter false
            val completionIso = when {
                entity.completedAt != null && entity.completedAt > 0L -> PlannerDateHelper.formatEpochToIso(entity.completedAt)
                else -> PlannerDateHelper.resolveTaskDateIso(entity.dueDate, entity.createdAt)
            }
            completionIso.isNotBlank() && completionIso >= startIso && completionIso <= endIso
        }

        val byDate = completedInRange.groupBy { entity ->
            if (entity.completedAt != null && entity.completedAt > 0L) {
                PlannerDateHelper.formatEpochToIso(entity.completedAt)
            } else {
                PlannerDateHelper.resolveTaskDateIso(entity.dueDate, entity.createdAt)
            }
        }

        val current = when (objective.type) {
            ObjectiveType.DAILY -> {
                val threshold = objective.dailyThreshold.coerceAtLeast(1.0)
                byDate.count { (_, list) -> list.size >= threshold }.toDouble()
            }
            ObjectiveType.WEEKLY -> {
                val weeklyTarget = objective.dailyThreshold.coerceAtLeast(1.0)
                val byWeek = completedInRange.groupBy { entity ->
                    val iso = if (entity.completedAt != null && entity.completedAt > 0L) {
                        PlannerDateHelper.formatEpochToIso(entity.completedAt)
                    } else {
                        PlannerDateHelper.resolveTaskDateIso(entity.dueDate, entity.createdAt)
                    }
                    ChallengeEngine.challengeWeekIndex(startIso, iso)
                }
                byWeek.count { (_, list) -> list.size >= weeklyTarget }.toDouble()
            }
            else -> completedInRange.size.toDouble()
        }

        val detailNote = when (objective.type) {
            ObjectiveType.DAILY -> {
                val threshold = objective.dailyThreshold.coerceAtLeast(1.0).toInt()
                val todayCount = byDate[todayIso]?.size ?: 0
                com.example.localization.ChallengeStrings.todayDailyTaskNote(todayCount, threshold)
            }
            else -> com.example.localization.ChallengeStrings.formatTasks(completedInRange.size)
        }

        return ResolvedObjectiveResult(
            currentValue = current,
            completed = current >= objective.targetValue,
            detailNote = detailNote
        )
    }

    private suspend fun resolveHabitsObjective(
        objective: ChallengeObjective,
        startIso: String,
        endIso: String,
        todayIso: String
    ): ResolvedObjectiveResult {
        val habits = db.habitDao().getAllHabitsDirect()
        val completedDates = mutableSetOf<String>()
        var totalHabitCompletions = 0

        try {
            val checkpointMap = DailyCheckpointManager.getInstance(context).checkpointMap.value
            checkpointMap.values.forEach { dateMap ->
                dateMap.forEach { (dateIso, record) ->
                    if (dateIso in startIso..endIso && record.status.name == "COMPLETED") {
                        completedDates.add(dateIso)
                        totalHabitCompletions += 1
                    }
                }
            }
        } catch (_: Exception) {
        }

        // Also count habits currently marked completed today if today is in range
        if (todayIso in startIso..endIso) {
            val completedToday = habits.count { it.completed || it.currentValue >= it.maxValue }
            if (completedToday > 0) {
                completedDates.add(todayIso)
                if (totalHabitCompletions < completedToday) {
                    totalHabitCompletions = completedToday
                }
            }
        }

        val current = when (objective.type) {
            ObjectiveType.DAILY -> completedDates.size.toDouble()
            else -> totalHabitCompletions.toDouble()
        }
        return ResolvedObjectiveResult(
            currentValue = current,
            completed = current >= objective.targetValue,
            detailNote = "${completedDates.size} active habit days"
        )
    }

    private suspend fun resolveSportObjective(
        objective: ChallengeObjective,
        startIso: String,
        endIso: String,
        effectiveEndIso: String
    ): ResolvedObjectiveResult {
        val workouts = winterArcEvaluator.collectValidWorkouts(startIso, endIso)
        val workoutDates = workouts.map { it.dateIso }

        return when (objective.type) {
            ObjectiveType.WEEKLY -> {
                val perWeekTarget = objective.dailyThreshold.coerceAtLeast(1.0).toInt()
                val byWeek = workoutDates.groupBy { ChallengeEngine.challengeWeekIndex(startIso, it) }
                val weeksMet = byWeek.count { (_, list) -> list.size >= perWeekTarget }
                val currentWeekIdx = ChallengeEngine.challengeWeekIndex(startIso, effectiveEndIso)
                val thisWeekCount = byWeek[currentWeekIdx]?.size ?: 0
                val current = weeksMet.toDouble()
                ResolvedObjectiveResult(
                    currentValue = current,
                    completed = current >= objective.targetValue,
                    detailNote = com.example.localization.ChallengeStrings.thisWeekWorkoutsNote(thisWeekCount, perWeekTarget)
                )
            }
            ObjectiveType.DAILY -> {
                val uniqueDays = workoutDates.distinct().size.toDouble()
                ResolvedObjectiveResult(
                    currentValue = uniqueDays,
                    completed = uniqueDays >= objective.targetValue,
                    detailNote = com.example.localization.ChallengeStrings.formatDays(uniqueDays.toInt())
                )
            }
            else -> {
                val totalCount = workoutDates.size.toDouble()
                ResolvedObjectiveResult(
                    currentValue = totalCount,
                    completed = totalCount >= objective.targetValue,
                    detailNote = com.example.localization.ChallengeStrings.formatWorkouts(workoutDates.size)
                )
            }
        }
    }

    private suspend fun resolveFocusObjective(
        objective: ChallengeObjective,
        startIso: String,
        endIso: String,
        todayIso: String
    ): ResolvedObjectiveResult {
        val sessions = db.focusSessionDao().getAllFocusSessionsDirect().filter { session ->
            val iso = PlannerDateHelper.formatEpochToIso(session.createdAt)
            iso in startIso..endIso
        }

        // Uses existing Focus module sessions directly (no duplicate reading timer required)
        val relevantSessions = sessions

        val totalMinutes = relevantSessions.sumOf { (it.elapsedSeconds / 60).coerceAtLeast(if (it.completed) it.durationMinutes else 0) }

        return when (objective.type) {
            ObjectiveType.DAILY -> {
                val minPerDay = objective.dailyThreshold.coerceAtLeast(1.0)
                val minutesByDate = relevantSessions.groupBy { PlannerDateHelper.formatEpochToIso(it.createdAt) }
                    .mapValues { (_, list) ->
                        list.sumOf { (it.elapsedSeconds / 60).coerceAtLeast(if (it.completed) it.durationMinutes else 0) }
                    }
                val daysMet = minutesByDate.count { (_, mins) -> mins >= minPerDay }.toDouble()
                val todayMins = minutesByDate[todayIso] ?: 0
                ResolvedObjectiveResult(
                    currentValue = daysMet,
                    completed = daysMet >= objective.targetValue,
                    detailNote = com.example.localization.ChallengeStrings.todayReadingMinutesNote(todayMins, minPerDay.toInt())
                )
            }
            ObjectiveType.DURATION -> {
                ResolvedObjectiveResult(
                    currentValue = totalMinutes.toDouble(),
                    completed = totalMinutes >= objective.targetValue,
                    detailNote = "$totalMinutes ${com.example.localization.ChallengeStrings.localizeUnit("min", totalMinutes.toDouble())}"
                )
            }
            else -> {
                val count = relevantSessions.size.toDouble()
                ResolvedObjectiveResult(
                    currentValue = count,
                    completed = count >= objective.targetValue,
                    detailNote = "${relevantSessions.size} ${com.example.localization.ChallengeStrings.localizeUnit("sessions", count)}"
                )
            }
        }
    }

    private fun resolveStreaksObjective(objective: ChallengeObjective): ResolvedObjectiveResult {
        val streaks = try {
            StreakManager.getInstance(context).streaks.value
        } catch (_: Exception) {
            emptyList()
        }
        val bestActiveStreak = streaks.maxOfOrNull { it.currentStreak } ?: 0
        val current = bestActiveStreak.toDouble()
        return ResolvedObjectiveResult(
            currentValue = current,
            completed = current >= objective.targetValue,
            detailNote = com.example.localization.ChallengeStrings.activeStreakNote(bestActiveStreak)
        )
    }

    private suspend fun resolveWealthObjective(
        objective: ChallengeObjective,
        startIso: String,
        endIso: String
    ): ResolvedObjectiveResult {
        val transactions = db.wealthDao().getAllTransactionsDirect().filter { tx ->
            val txIso = PlannerDateHelper.formatEpochToIso(tx.date)
            txIso in startIso..endIso
        }

        // Live recalculation directly from Wealth transactions (deleted transactions automatically reduce progress!)
        val goalDeposits = transactions
            .filter { it.type.equals("GOAL_DEPOSIT", ignoreCase = true) }
            .sumOf { it.amount }

        val savedAmount = if (goalDeposits > 0.0) {
            goalDeposits
        } else {
            val income = transactions.filter { it.type.equals("INCOME", ignoreCase = true) }.sumOf { it.amount }
            val expense = transactions.filter { it.type.equals("EXPENSE", ignoreCase = true) }.sumOf { it.amount }
            (income - expense).coerceAtLeast(0.0)
        }

        return ResolvedObjectiveResult(
            currentValue = savedAmount,
            completed = savedAmount >= objective.targetValue,
            detailNote = "Calculated live from ${transactions.size} Wealth transactions"
        )
    }

    private suspend fun resolveNutritionObjective(
        objective: ChallengeObjective,
        startIso: String,
        endIso: String
    ): ResolvedObjectiveResult {
        return when (objective.sourceMetric) {
            ChallengeSourceMetric.WATER_LITERS -> {
                val entries = db.nutritionDao().getWaterBetweenDates(startIso, endIso)
                val litersByDate = entries.groupBy { it.date }.mapValues { (_, list) ->
                    list.sumOf { it.amountMl } / 1000.0
                }
                if (objective.type == ObjectiveType.DAILY) {
                    val thresholdLiters = objective.dailyThreshold.coerceAtLeast(0.5)
                    val daysMet = litersByDate.count { (_, l) -> l >= thresholdLiters }.toDouble()
                    ResolvedObjectiveResult(
                        currentValue = daysMet,
                        completed = daysMet >= objective.targetValue,
                        detailNote = "${daysMet.toInt()} days >= ${thresholdLiters}L"
                    )
                } else {
                    val totalLiters = litersByDate.values.sum()
                    ResolvedObjectiveResult(
                        currentValue = totalLiters,
                        completed = totalLiters >= objective.targetValue,
                        detailNote = String.format(java.util.Locale.US, "%.1f L logged", totalLiters)
                    )
                }
            }
            else -> {
                val meals = db.nutritionDao().getMealsBetweenDates(startIso, endIso)
                val count = if (objective.type == ObjectiveType.DAILY) {
                    meals.groupBy { it.date }.count { (_, list) -> list.size >= objective.dailyThreshold.coerceAtLeast(1.0) }.toDouble()
                } else {
                    meals.size.toDouble()
                }
                ResolvedObjectiveResult(
                    currentValue = count,
                    completed = count >= objective.targetValue,
                    detailNote = "${meals.size} meals logged in Nutrition"
                )
            }
        }
    }

    private fun resolveSkillsObjective(
        objective: ChallengeObjective,
        startIso: String,
        endIso: String
    ): ResolvedObjectiveResult {
        val manager = try {
            SkillManager.getInstance(context)
        } catch (_: Exception) {
            return ResolvedObjectiveResult(objective.currentValue, objective.currentValue >= objective.targetValue)
        }

        val targetSkillId = objective.skillId
        val records = manager.trainingHistory.value
            .filterKeys { key -> targetSkillId.isNullOrBlank() || key == targetSkillId }
            .values
            .flatten()
            .filter { rec ->
                !rec.id.startsWith("seed_") &&
                    PlannerDateHelper.formatEpochToIso(rec.timestamp) in startIso..endIso
            }

        val current = when (objective.sourceMetric) {
            ChallengeSourceMetric.SKILL_LEVEL_UP -> {
                val totalXp = records.sumOf { it.xpGained }
                (totalXp / 250).toDouble()
            }
            else -> records.sumOf { it.xpGained }.toDouble()
        }
        return ResolvedObjectiveResult(
            currentValue = current,
            completed = current >= objective.targetValue,
            detailNote = "${records.size} practice sessions in Skills"
        )
    }

    private suspend fun resolveMedicalObjective(
        objective: ChallengeObjective,
        startIso: String,
        endIso: String
    ): ResolvedObjectiveResult {
        val records = (db.medicalDao().getVitalRecordsByTypeDirect("SLEEP") +
            db.medicalDao().getVitalRecordsByTypeDirect("Sleep"))
            .distinctBy { it.id }
            .filter { rec -> rec.date in startIso..endIso }
        val thresholdHours = if (objective.dailyThreshold >= 60.0) objective.dailyThreshold / 60.0 else objective.dailyThreshold.coerceAtLeast(6.0)
        val daysMet = records.filter { (it.valuePrimary + it.valueSecondary / 60.0) >= thresholdHours }
            .map { it.date }
            .distinct()
            .size
            .toDouble()
        return ResolvedObjectiveResult(
            currentValue = daysMet,
            completed = daysMet >= objective.targetValue,
            detailNote = "${daysMet.toInt()} sleep logs >= ${thresholdHours.toInt()}h"
        )
    }

    private fun resolveManualObjective(objective: ChallengeObjective): ResolvedObjectiveResult {
        return ResolvedObjectiveResult(
            currentValue = objective.currentValue,
            completed = objective.currentValue >= objective.targetValue,
            detailNote = "Manual tracking"
        )
    }
}
