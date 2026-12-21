package com.example

import com.example.services.XPService
import com.example.services.CoinService
import com.example.services.LevelService
import com.example.services.StreakService
import com.example.PriorityTask
import com.example.PriorityLevel
import com.example.Habit
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun testXPService_calculatesCorrectXP() {
        val xpService = XPService()
        val task = PriorityTask(
            id = "test_task",
            title = "Test Task",
            level = PriorityLevel.CRITICAL,
            iconName = "Gym",
            xpReward = 30,
            coinReward = 5
        )
        val habit = Habit(
            id = "test_habit",
            title = "Test Habit",
            iconName = "Water",
            colorHex = 0xFF000000,
            currentValue = 0f,
            maxValue = 10f,
            unit = "ml",
            subtitle = "",
            xpReward = 15,
            coinReward = 3
        )

        assertEquals(30, xpService.calculateTaskXp(task))
        assertEquals(15, xpService.calculateHabitXp(habit))
    }

    @Test
    fun testCoinService_calculatesCorrectCoinsAndPenalty() {
        val coinService = CoinService()
        val task = PriorityTask(
            id = "test_task",
            title = "Test Task",
            level = PriorityLevel.CRITICAL,
            iconName = "Gym",
            xpReward = 30,
            coinReward = 5
        )
        val habit = Habit(
            id = "test_habit",
            title = "Test Habit",
            iconName = "Water",
            colorHex = 0xFF000000,
            currentValue = 0f,
            maxValue = 10f,
            unit = "ml",
            subtitle = "",
            xpReward = 15,
            coinReward = 3,
            isPenaltyEnabled = true
        )

        assertEquals(5, coinService.calculateTaskCoins(task))
        assertEquals(3, coinService.calculateHabitCoins(habit))
        assertEquals(3, coinService.calculateHabitPenalty(habit))

        val habitNoPenalty = habit.copy(isPenaltyEnabled = false)
        assertEquals(0, coinService.calculateHabitPenalty(habitNoPenalty))
    }

    @Test
    fun testLevelService_handlesLevelUpAndXpTransition() {
        val levelService = LevelService()

        // standard XP gain, no level up
        val (lvl1, xp1) = levelService.checkLevelUp(currentLevel = 1, currentXp = 500, xpGained = 200)
        assertEquals(1, lvl1)
        assertEquals(700, xp1)

        // exact transition to next level
        val (lvl2, xp2) = levelService.checkLevelUp(currentLevel = 1, currentXp = 800, xpGained = 200)
        assertEquals(2, lvl2)
        assertEquals(0, xp2)

        // carry over to next level
        val (lvl3, xp3) = levelService.checkLevelUp(currentLevel = 1, currentXp = 900, xpGained = 250)
        assertEquals(2, lvl3)
        assertEquals(150, xp3)

        // multi-level carry over (e.g. +5000 XP quest reward)
        val (lvl5, xp5) = levelService.checkLevelUp(currentLevel = 1, currentXp = 150, xpGained = 5000)
        assertEquals(6, lvl5)
        assertEquals(150, xp5)
    }

    @Test
    fun testQuestRewardCalculation_from350To1350Xp() {
        val levelService = LevelService()
        // Initial state: Level 1, 350 XP, 42 Coins
        val initialLevel = 1
        val initialXp = 350
        val initialCoins = 42

        // Quest: +1000 XP, +15 Coins
        val questXpReward = 1000
        val questCoinReward = 15

        val (newLvl, newXp) = levelService.checkLevelUp(initialLevel, initialXp, questXpReward)
        val newCoins = initialCoins + questCoinReward

        // 350 + 1000 = 1350 XP total -> Level 2, 350 / 1000 XP
        assertEquals(2, newLvl)
        assertEquals(350, newXp)
        assertEquals(57, newCoins)
    }

    @Test
    fun testStreakService_updatesStreakCorrectly() {
        val streakService = StreakService()
        val stats = UserStats(streak = 5)

        // activity happened today, streak preserved or set
        val updatedStats = streakService.updateStreak(stats, activityHappenedToday = true)
        assertEquals(5, updatedStats.streak)

        // brand new streak
        val statsNew = UserStats(streak = 0)
        val updatedStatsNew = streakService.updateStreak(statsNew, activityHappenedToday = true)
        assertEquals(1, updatedStatsNew.streak)

        // increment streak manually
        val incremented = streakService.incrementStreak(stats)
        assertEquals(6, incremented.streak)
    }

    @Test
    fun testTaskDateFiltering_singleTaskAppearsOnlyOnTargetDate() {
        val targetDate = "2026-09-11"
        // Target date matches exactly
        assertTrue(
            com.example.utils.PlannerDateHelper.isTaskScheduledForDate(
                taskDueDate = "2026-09-11",
                repeatType = "None",
                createdAt = 0L,
                targetDate = "2026-09-11"
            )
        )
        // Previous day: should NOT appear
        assertFalse(
            com.example.utils.PlannerDateHelper.isTaskScheduledForDate(
                taskDueDate = "2026-09-11",
                repeatType = "None",
                createdAt = 0L,
                targetDate = "2026-09-10"
            )
        )
        // Next day: should NOT appear
        assertFalse(
            com.example.utils.PlannerDateHelper.isTaskScheduledForDate(
                taskDueDate = "2026-09-11",
                repeatType = "None",
                createdAt = 0L,
                targetDate = "2026-09-12"
            )
        )
        // Day after next: should NOT appear
        assertFalse(
            com.example.utils.PlannerDateHelper.isTaskScheduledForDate(
                taskDueDate = "2026-09-11",
                repeatType = "None",
                createdAt = 0L,
                targetDate = "2026-09-13"
            )
        )
    }

    @Test
    fun testRecurringTaskFiltering_everyDayAppearsOnAllSubsequentDates() {
        val baseDate = "2026-09-11"
        // On base date
        assertTrue(
            com.example.utils.PlannerDateHelper.isTaskScheduledForDate(
                taskDueDate = baseDate,
                repeatType = "Every day",
                createdAt = 0L,
                targetDate = "2026-09-11"
            )
        )
        // Next day
        assertTrue(
            com.example.utils.PlannerDateHelper.isTaskScheduledForDate(
                taskDueDate = baseDate,
                repeatType = "Every day",
                createdAt = 0L,
                targetDate = "2026-09-12"
            )
        )
        // Previous day: should NOT appear before base date
        assertFalse(
            com.example.utils.PlannerDateHelper.isTaskScheduledForDate(
                taskDueDate = baseDate,
                repeatType = "Every day",
                createdAt = 0L,
                targetDate = "2026-09-10"
            )
        )
    }

    @Test
    fun testHabitScheduleFiltering_monWedFriAppearsOnlyOnSelectedDays() {
        val schedule = "Mon, Wed, Fri"
        // 2026-09-11 is Friday -> TRUE
        assertTrue(com.example.utils.PlannerDateHelper.isHabitScheduledForDate(schedule, "2026-09-11"))
        // 2026-09-12 is Saturday -> FALSE
        assertFalse(com.example.utils.PlannerDateHelper.isHabitScheduledForDate(schedule, "2026-09-12"))
        // 2026-09-13 is Sunday -> FALSE
        assertFalse(com.example.utils.PlannerDateHelper.isHabitScheduledForDate(schedule, "2026-09-13"))
        // 2026-09-14 is Monday -> TRUE
        assertTrue(com.example.utils.PlannerDateHelper.isHabitScheduledForDate(schedule, "2026-09-14"))
        // 2026-09-15 is Tuesday -> FALSE
        assertFalse(com.example.utils.PlannerDateHelper.isHabitScheduledForDate(schedule, "2026-09-15"))
        // 2026-09-16 is Wednesday -> TRUE
        assertTrue(com.example.utils.PlannerDateHelper.isHabitScheduledForDate(schedule, "2026-09-16"))
        // 2026-09-17 is Thursday -> FALSE
        assertFalse(com.example.utils.PlannerDateHelper.isHabitScheduledForDate(schedule, "2026-09-17"))
    }

    @Test
    fun testStreakCalculation_readingScenario_monDone_tueMissed_wedMissed_thuDone() {
        // Mon = 2026-10-05, Tue = 2026-10-06, Wed = 2026-10-07, Thu = 2026-10-08
        val streak = com.example.models.StreakItem(
            id = "test_reading",
            name = "Reading",
            frequencyType = com.example.models.StreakFrequencyType.EVERY_DAY,
            selectedDays = listOf(1, 2, 3, 4, 5, 6, 7),
            bestStreak = 14,
            completionDates = listOf("2026-09-20", "2026-09-21", "2026-10-05", "2026-10-08"),
            lastCompletedDate = "2026-10-08"
        )

        val currentStreak = streak.calculateCurrentStreak("2026-10-08")
        // Mon ✓, Tue ✕, Wed ✕, Thu ✓ -> Current MUST be 1 day!
        assertEquals(1, currentStreak)
        // Best must remain historical maximum
        assertEquals(14, maxOf(streak.bestStreak, currentStreak))
        // Status must be ACTIVE
        assertEquals(com.example.models.StreakStatus.ACTIVE, streak.getDynamicStatus("2026-10-08"))
    }

    @Test
    fun testStreakCalculation_fourConsecutiveDays_monTueWedThu() {
        val streak = com.example.models.StreakItem(
            id = "test_all_done",
            name = "Workout",
            frequencyType = com.example.models.StreakFrequencyType.EVERY_DAY,
            selectedDays = listOf(1, 2, 3, 4, 5, 6, 7),
            bestStreak = 10,
            completionDates = listOf("2026-10-05", "2026-10-06", "2026-10-07", "2026-10-08"),
            lastCompletedDate = "2026-10-08"
        )

        // Mon ✓, Tue ✓, Wed ✓, Thu ✓ -> Current = 4 days
        assertEquals(4, streak.calculateCurrentStreak("2026-10-08"))
    }

    @Test
    fun testStreakCalculation_oneMissedDayBreaksStreak() {
        val streak = com.example.models.StreakItem(
            id = "test_one_missed",
            name = "Meditation",
            frequencyType = com.example.models.StreakFrequencyType.EVERY_DAY,
            selectedDays = listOf(1, 2, 3, 4, 5, 6, 7),
            bestStreak = 21,
            completionDates = listOf("2026-10-05", "2026-10-06", "2026-10-08"), // Wed (10-07) is missing!
            lastCompletedDate = "2026-10-08"
        )

        // Mon ✓, Tue ✓, Wed ✕, Thu ✓ -> Current = 1 day
        assertEquals(1, streak.calculateCurrentStreak("2026-10-08"))
        // Best streak must stay 21
        assertEquals(21, maxOf(streak.bestStreak, streak.calculateCurrentStreak("2026-10-08")))
    }

    @Test
    fun testStreakCalculation_pendingTodayWithMissedYesterdayIsBroken() {
        val streak = com.example.models.StreakItem(
            id = "test_pending_broken",
            name = "Reading",
            frequencyType = com.example.models.StreakFrequencyType.EVERY_DAY,
            selectedDays = listOf(1, 2, 3, 4, 5, 6, 7),
            bestStreak = 14,
            completionDates = listOf("2026-10-05"), // Only Mon done, Tue and Wed missed, Thu pending
            lastCompletedDate = "2026-10-05"
        )

        // If Thu (2026-10-08) is not done yet, and Wed was missed -> Current = 0, Status = BROKEN
        assertEquals(0, streak.calculateCurrentStreak("2026-10-08"))
        assertEquals(com.example.models.StreakStatus.BROKEN, streak.getDynamicStatus("2026-10-08"))
    }
}

