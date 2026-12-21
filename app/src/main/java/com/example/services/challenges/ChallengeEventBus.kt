package com.example.services.challenges

import com.example.models.ChallengeSourceMetric
import com.example.models.ChallengeSourceModule
import com.example.utils.PlannerDateHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.util.UUID

enum class ChallengeEventType {
    TASK_COMPLETED,
    TASK_UPDATED,
    HABIT_COMPLETED,
    HABIT_CHANGED,
    WORKOUT_COMPLETED,
    SPORT_UPDATED,
    FOCUS_SESSION_COMPLETED,
    STREAK_UPDATED,
    MONEY_SAVED,
    WEALTH_CHANGED,
    MEAL_LOGGED,
    WATER_LOGGED,
    SKILL_XP_GAINED,
    MEDICAL_LOGGED,
    SOCIAL_MEDIA_UPDATED,
    WEEKLY_REVIEW_UPDATED,
    MANUAL_CHECK_IN_UPDATED,
    MANUAL_UPDATED
}

data class ChallengeEvent(
    val eventId: String = UUID.randomUUID().toString(),
    val type: ChallengeEventType,
    val sourceModule: ChallengeSourceModule,
    val sourceMetric: ChallengeSourceMetric,
    val value: Double = 1.0,
    val unit: String = "",
    val title: String = "",
    val subtitle: String = "",
    val dateIso: String = PlannerDateHelper.getTodayIso(),
    val timestamp: Long = System.currentTimeMillis(),
    val referenceId: String? = null,
    val challengeId: String? = null,
    val metadata: Map<String, String> = emptyMap()
)

/**
 * Lightweight, non-blocking internal Event Bus connecting existing LevelUP modules
 * (Tasks, Habits, Sport, Focus, Streaks, Wealth, Nutrition, Skills, Medical, Android Usage) to
 * the Challenge Engine without duplicating module records.
 */
object ChallengeEventBus {
    private val _events = MutableSharedFlow<ChallengeEvent>(
        replay = 0,
        extraBufferCapacity = 64
    )
    val events: SharedFlow<ChallengeEvent> = _events.asSharedFlow()

    fun emit(event: ChallengeEvent) {
        _events.tryEmit(event)
    }

    fun emitTaskCompleted(taskId: String, title: String) {
        emit(
            ChallengeEvent(
                eventId = "task_done_${taskId}_${PlannerDateHelper.getTodayIso()}",
                type = ChallengeEventType.TASK_COMPLETED,
                sourceModule = ChallengeSourceModule.TASKS,
                sourceMetric = ChallengeSourceMetric.TASK_COMPLETED,
                value = 1.0,
                unit = "tasks",
                title = "Task completed",
                subtitle = title,
                referenceId = taskId
            )
        )
    }

    fun emitTaskChanged(taskId: String, title: String) {
        emit(
            ChallengeEvent(
                eventId = "task_upd_${taskId}_${System.currentTimeMillis()}",
                type = ChallengeEventType.TASK_UPDATED,
                sourceModule = ChallengeSourceModule.TASKS,
                sourceMetric = ChallengeSourceMetric.TASK_COMPLETED,
                value = 0.0,
                title = "Task updated",
                subtitle = title,
                referenceId = taskId
            )
        )
    }

    fun emitHabitCompleted(habitId: String, title: String) {
        emit(
            ChallengeEvent(
                eventId = "habit_done_${habitId}_${PlannerDateHelper.getTodayIso()}",
                type = ChallengeEventType.HABIT_COMPLETED,
                sourceModule = ChallengeSourceModule.HABITS,
                sourceMetric = ChallengeSourceMetric.HABIT_COMPLETED,
                value = 1.0,
                unit = "days",
                title = "Habit completed",
                subtitle = title,
                referenceId = habitId
            )
        )
    }

    fun emitHabitChanged(habitId: String, title: String) {
        emit(
            ChallengeEvent(
                eventId = "habit_upd_${habitId}_${System.currentTimeMillis()}",
                type = ChallengeEventType.HABIT_CHANGED,
                sourceModule = ChallengeSourceModule.HABITS,
                sourceMetric = ChallengeSourceMetric.DAILY_HABIT_COMPLETION,
                value = 0.0,
                title = "Habit updated",
                subtitle = title,
                referenceId = habitId
            )
        )
    }

    fun emitWorkoutCompleted(workoutId: String = UUID.randomUUID().toString(), title: String = "Workout session", minutes: Int = 45) {
        emit(
            ChallengeEvent(
                eventId = "workout_done_$workoutId",
                type = ChallengeEventType.WORKOUT_COMPLETED,
                sourceModule = ChallengeSourceModule.SPORT,
                sourceMetric = ChallengeSourceMetric.WORKOUT_COMPLETED,
                value = 1.0,
                unit = "workouts",
                title = "Workout completed",
                subtitle = "$title • ${minutes} min",
                referenceId = workoutId
            )
        )
    }

    fun emitSportUpdated(workoutId: String, label: String = "Workout updated") {
        emit(
            ChallengeEvent(
                eventId = "sport_upd_${workoutId}_${System.currentTimeMillis()}",
                type = ChallengeEventType.SPORT_UPDATED,
                sourceModule = ChallengeSourceModule.SPORT,
                sourceMetric = ChallengeSourceMetric.WORKOUT_COMPLETED,
                value = 0.0,
                title = "Sport updated",
                subtitle = label,
                referenceId = workoutId
            )
        )
    }

    fun emitFocusSessionCompleted(
        sessionId: String,
        sessionName: String,
        minutes: Int,
        category: String = "General"
    ) {
        val isReading = category.equals("Reading", ignoreCase = true) ||
            sessionName.contains("read", ignoreCase = true) ||
            sessionName.contains("book", ignoreCase = true) ||
            sessionName.contains("чит", ignoreCase = true) ||
            sessionName.contains("книг", ignoreCase = true)
        val isCzech = category.equals("Czech Learning", ignoreCase = true) ||
            category.equals("Czech", ignoreCase = true) ||
            sessionName.contains("czech", ignoreCase = true) ||
            sessionName.contains("чеськ", ignoreCase = true)

        val metric = when {
            isCzech -> ChallengeSourceMetric.CZECH_LEARNING_DURATION
            isReading -> ChallengeSourceMetric.READING_TIME
            else -> ChallengeSourceMetric.FOCUS_MINUTES
        }
        val title = when {
            isCzech -> "Czech Learning"
            isReading -> "Reading session"
            else -> "Focus session"
        }

        emit(
            ChallengeEvent(
                eventId = "focus_done_$sessionId",
                type = ChallengeEventType.FOCUS_SESSION_COMPLETED,
                sourceModule = ChallengeSourceModule.FOCUS,
                sourceMetric = metric,
                value = minutes.toDouble().coerceAtLeast(1.0),
                unit = "min",
                title = title,
                subtitle = "$sessionName • $minutes min",
                referenceId = sessionId,
                metadata = mapOf(
                    "sessionName" to sessionName,
                    "category" to category,
                    "isReading" to isReading.toString(),
                    "isCzech" to isCzech.toString()
                )
            )
        )
    }

    fun emitStreakUpdated(streakId: String, streakName: String, currentDays: Int) {
        emit(
            ChallengeEvent(
                eventId = "streak_${streakId}_${PlannerDateHelper.getTodayIso()}_$currentDays",
                type = ChallengeEventType.STREAK_UPDATED,
                sourceModule = ChallengeSourceModule.STREAKS,
                sourceMetric = ChallengeSourceMetric.STREAK_DAYS,
                value = currentDays.toDouble(),
                unit = "days",
                title = "Streak updated",
                subtitle = "$streakName • $currentDays days",
                referenceId = streakId
            )
        )
    }

    fun emitWealthChanged(transactionId: String, amount: Double, type: String, note: String = "") {
        val isSaving = type.equals("GOAL_DEPOSIT", ignoreCase = true) || type.equals("INCOME", ignoreCase = true)
        emit(
            ChallengeEvent(
                eventId = "wealth_${transactionId}_${System.currentTimeMillis()}",
                type = if (isSaving) ChallengeEventType.MONEY_SAVED else ChallengeEventType.WEALTH_CHANGED,
                sourceModule = ChallengeSourceModule.WEALTH,
                sourceMetric = if (type.equals("EXPENSE", ignoreCase = true)) {
                    ChallengeSourceMetric.WEEKLY_EXPENSES
                } else {
                    ChallengeSourceMetric.MONEY_SAVED
                },
                value = amount,
                unit = "Kč",
                title = if (isSaving) "Savings recorded" else "Wealth updated",
                subtitle = note.ifBlank { type },
                referenceId = transactionId
            )
        )
    }

    fun emitMealLogged(mealId: String, mealName: String) {
        emit(
            ChallengeEvent(
                eventId = "meal_done_$mealId",
                type = ChallengeEventType.MEAL_LOGGED,
                sourceModule = ChallengeSourceModule.NUTRITION,
                sourceMetric = ChallengeSourceMetric.MEAL_LOGGED,
                value = 1.0,
                unit = "meals",
                title = "Meal logged",
                subtitle = mealName,
                referenceId = mealId
            )
        )
    }

    fun emitWaterLogged(waterId: String, amountMl: Int) {
        emit(
            ChallengeEvent(
                eventId = "water_done_$waterId",
                type = ChallengeEventType.WATER_LOGGED,
                sourceModule = ChallengeSourceModule.NUTRITION,
                sourceMetric = ChallengeSourceMetric.WATER_LITERS,
                value = amountMl / 1000.0,
                unit = "L",
                title = "Water logged",
                subtitle = "+${amountMl} ml",
                referenceId = waterId
            )
        )
    }

    fun emitSkillXpGained(skillId: String, skillName: String, xpGained: Int, leveledUp: Boolean) {
        emit(
            ChallengeEvent(
                eventId = "skill_${skillId}_${System.currentTimeMillis()}",
                type = ChallengeEventType.SKILL_XP_GAINED,
                sourceModule = ChallengeSourceModule.SKILLS,
                sourceMetric = if (leveledUp) ChallengeSourceMetric.SKILL_LEVEL_UP else ChallengeSourceMetric.SKILL_XP_GAINED,
                value = xpGained.toDouble(),
                unit = "XP",
                title = if (leveledUp) "$skillName leveled up!" else "$skillName trained",
                subtitle = "+$xpGained Skill XP",
                referenceId = skillId
            )
        )
    }

    fun emitMedicalLogged(entryId: String, label: String, sleepHours: Float = 0f) {
        emit(
            ChallengeEvent(
                eventId = "medical_${entryId}_${System.currentTimeMillis()}",
                type = ChallengeEventType.MEDICAL_LOGGED,
                sourceModule = ChallengeSourceModule.MEDICAL,
                sourceMetric = ChallengeSourceMetric.SLEEP_DURATION,
                value = sleepHours.toDouble(),
                unit = "hrs",
                title = "Sleep routine logged",
                subtitle = label,
                referenceId = entryId
            )
        )
    }

    fun emitSocialMediaUpdated(dateIso: String, totalMinutes: Int) {
        emit(
            ChallengeEvent(
                eventId = "sm_${dateIso}_${System.currentTimeMillis()}",
                type = ChallengeEventType.SOCIAL_MEDIA_UPDATED,
                sourceModule = ChallengeSourceModule.ANDROID_USAGE,
                sourceMetric = ChallengeSourceMetric.SOCIAL_MEDIA_LIMITS,
                value = totalMinutes.toDouble(),
                unit = "min",
                title = "Social media usage",
                subtitle = "$dateIso • $totalMinutes min",
                dateIso = dateIso
            )
        )
    }

    fun emitWeeklyReviewUpdated(challengeId: String, weekNumber: Int) {
        emit(
            ChallengeEvent(
                eventId = "wr_${challengeId}_w${weekNumber}_${System.currentTimeMillis()}",
                type = ChallengeEventType.WEEKLY_REVIEW_UPDATED,
                sourceModule = ChallengeSourceModule.CHALLENGE,
                sourceMetric = ChallengeSourceMetric.WEEKLY_REVIEW_COMPLETED,
                value = 1.0,
                unit = "weeks",
                title = "Weekly Review",
                subtitle = "Week $weekNumber completed",
                challengeId = challengeId
            )
        )
    }

    fun emitManualCheckInUpdated(
        challengeId: String,
        ruleTitle: String,
        dateIso: String,
        statusLabel: String,
        isPrivate: Boolean
    ) {
        emit(
            ChallengeEvent(
                eventId = "chk_${challengeId}_${dateIso}_${System.currentTimeMillis()}",
                type = ChallengeEventType.MANUAL_CHECK_IN_UPDATED,
                sourceModule = ChallengeSourceModule.MANUAL,
                sourceMetric = ChallengeSourceMetric.MANUAL_PROGRESS,
                value = 0.0,
                title = if (isPrivate) "Private Daily Check-In" else ruleTitle,
                subtitle = if (isPrivate) dateIso else "$dateIso • $statusLabel",
                dateIso = dateIso,
                challengeId = challengeId,
                metadata = mapOf("isPrivate" to isPrivate.toString())
            )
        )
    }
}
