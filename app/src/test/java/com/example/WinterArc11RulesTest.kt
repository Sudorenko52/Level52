package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.database.*
import com.example.features.challenges.WinterArcDetailView
import com.example.localization.AppLanguage
import com.example.localization.ChallengeStrings
import com.example.localization.LanguageManager
import com.example.models.*
import com.example.services.SkillManager
import com.example.services.challenges.*
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.PlannerDateHelper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WinterArc11RulesTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun resetLangBefore() {
        LanguageManager.setLanguage(ApplicationProvider.getApplicationContext(), AppLanguage.EN)
    }

    @After
    fun resetLangAfter() {
        LanguageManager.setLanguage(ApplicationProvider.getApplicationContext(), AppLanguage.EN)
    }

    private fun createInMemoryDb(context: Context): AppDatabase {
        return Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    private fun dateToMiddayMs(dateIso: String): Long {
        val cal = PlannerDateHelper.parseIsoToCalendar(dateIso)!!
        cal.set(java.util.Calendar.HOUR_OF_DAY, 12)
        cal.set(java.util.Calendar.MINUTE, 0)
        return cal.timeInMillis
    }

    @Test
    fun `template exposes 11 rules across 4 groups with No NNN privacy flag`() {
        val today = "2026-12-01"
        val tpl = ChallengeTemplates.getDiscoverTemplates(today).first { it.id == "tpl_winter_arc" }
        assertEquals(11, tpl.objectives.size)
        assertEquals(2, tpl.objectives.count { it.ruleGroup == RuleGroup.BODY_HEALTH })
        assertEquals(5, tpl.objectives.count { it.ruleGroup == RuleGroup.MIND_DISCIPLINE })
        assertEquals(3, tpl.objectives.count { it.ruleGroup == RuleGroup.NUTRITION })
        assertEquals(1, tpl.objectives.count { it.ruleGroup == RuleGroup.FINANCE })

        val noNnn = tpl.objectives.first { it.id == "wa_no_nnn" }
        assertEquals("No NNN", noNnn.title)
        assertTrue(noNnn.isPrivate)
    }

    @Test
    fun `rule 1 40 Workouts tracks SportWorkoutEntity, excludes cancelled or deleted, ignores task names`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            val engine = ChallengeEngine(context = context, db = db)
            val startIso = "2026-12-01"
            val tpl = ChallengeTemplates.getDiscoverTemplates(startIso).first { it.id == "tpl_winter_arc" }
            val joined = engine.joinTemplate(tpl, todayIso = startIso)

            // Fake task named "Workout" must NEVER increment Rule 1
            TaskRepository(db).insertTask(
                PriorityTask("t_fake_w", "Workout", PriorityLevel.IMPORTANT, "Work", completed = true, date = startIso, status = TaskStatus.COMPLETED)
            )
            val afterFakeTask = engine.recalculateChallengeById(joined.id, todayIso = startIso)!!
            val workoutsInit = afterFakeTask.objectives.first { it.id == "wa_workouts" }
            assertEquals(0.0, workoutsInit.currentValue, 0.001)
            assertEquals(DailyRuleStatus.NOT_RECORDED, workoutsInit.dailyStatus)
            assertEquals("NO WORKOUTS YET", workoutsInit.statusBadgeText)

            // Insert 2 completed workouts and 1 cancelled workout
            val repo = ChallengeRepository(db)
            repo.insertSportWorkout(SportWorkout("w1", "Upper Body", 50, startIso, "COMPLETED"))
            repo.insertSportWorkout(SportWorkout("w2", "Leg Day", 45, startIso, "COMPLETED"))
            repo.insertSportWorkout(SportWorkout("w3", "Cancelled Run", 30, startIso, "CANCELLED"))

            val afterAdd = engine.recalculateChallengeById(joined.id, todayIso = startIso)!!
            val wObj = afterAdd.objectives.first { it.id == "wa_workouts" }
            assertEquals(2.0, wObj.currentValue, 0.001)
            assertEquals(DailyRuleStatus.COMPLETED, wObj.dailyStatus)

            // Delete w2 -> drops live to 1
            repo.cancelOrDeleteSportWorkout("w2", deletePermanently = true)
            val afterDelete = engine.recalculateChallengeById(joined.id, todayIso = startIso)!!
            assertEquals(1.0, afterDelete.objectives.first { it.id == "wa_workouts" }.currentValue, 0.001)
        } finally {
            db.close()
        }
    }

    @Test
    fun `rule 2 Sleep 7 plus hours handles 420m target, under 7h violation, and missing data as NOT_RECORDED`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            val engine = ChallengeEngine(context = context, db = db)
            val day1 = "2026-12-01"
            val day2 = "2026-12-02"
            val day3 = "2026-12-03"
            val tpl = ChallengeTemplates.getDiscoverTemplates(day1).first { it.id == "tpl_winter_arc" }
            val joined = engine.joinTemplate(tpl, todayIso = day1)

            val medicalRepo = MedicalRepository(db.medicalDao())
            medicalRepo.addManualSleepEntry(dateIso = day1, hours = 7, minutes = 0)  // 420m -> COMPLETED
            medicalRepo.addManualSleepEntry(dateIso = day2, hours = 6, minutes = 45) // 405m -> VIOLATED
            // day3 has NO sleep record -> NOT_RECORDED, badge "NO SLEEP DATA"

            val res = engine.recalculateChallengeById(joined.id, todayIso = day3)!!
            val sleepObj = res.objectives.first { it.id == "wa_sleep" }
            assertEquals(1.0, sleepObj.currentValue, 0.001)
            assertEquals(DailyRuleStatus.NOT_RECORDED, sleepObj.dailyStatus)
            assertEquals("NO SLEEP DATA", sleepObj.statusBadgeText)

            val records = engine.repository.getPeriodRecordsForObjective(joined.id, "wa_sleep").associateBy { it.periodKey }
            assertEquals(DailyRuleStatus.COMPLETED, records[day1]?.status)
            assertEquals(DailyRuleStatus.VIOLATED, records[day2]?.status)
            assertEquals(DailyRuleStatus.NOT_RECORDED, records[day3]?.status)
        } finally {
            db.close()
        }
    }

    @Test
    fun `rule 3 Reading and rule 4 Czech Learning aggregate sessions without double counting`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            val today = PlannerDateHelper.getTodayIso()
            val ts = System.currentTimeMillis()
            val engine = ChallengeEngine(context = context, db = db)
            val tpl = ChallengeTemplates.getDiscoverTemplates(today).first { it.id == "tpl_winter_arc" }
            val joined = engine.joinTemplate(tpl, todayIso = today)

            // Three 5-minute Reading sessions = 15 min -> COMPLETED; plus unrelated Study session ignored for Reading
            db.focusSessionDao().insertFocusSession(FocusSessionEntity("r1", "Read Ch1", 5, 300, ts, true, "Reading"))
            db.focusSessionDao().insertFocusSession(FocusSessionEntity("r2", "Read Ch2", 5, 300, ts, true, "Reading"))
            db.focusSessionDao().insertFocusSession(FocusSessionEntity("r3", "Read Ch3", 5, 300, ts, true, "Reading"))
            db.focusSessionDao().insertFocusSession(FocusSessionEntity("st1", "Math Study", 60, 3600, ts, true, "Study"))

            // Czech Learning Focus (10 min -> IN_PROGRESS)
            db.focusSessionDao().insertFocusSession(FocusSessionEntity("cz1", "Czech Vocab", 10, 600, ts, true, "Czech Learning"))
            // Same focus session mirrored in SkillManager with recordId = "focus_cz1" MUST NOT double count
            val sm = SkillManager.getInstance(context)
            sm.trainSkill(skillId = "czech_language", minutes = 10, xpEarned = 20, notes = "Mirror", recordId = "focus_cz1")

            val step1 = engine.recalculateChallengeById(joined.id, todayIso = today)!!
            val readObj = step1.objectives.first { it.id == "wa_reading" }
            val czObj1 = step1.objectives.first { it.id == "wa_czech" }
            assertEquals(1.0, readObj.currentValue, 0.001)
            assertEquals(DailyRuleStatus.COMPLETED, readObj.dailyStatus)
            assertEquals(0.0, czObj1.currentValue, 0.001)
            assertEquals(DailyRuleStatus.IN_PROGRESS, czObj1.dailyStatus)

            // Add 5-min manual Czech skill log (non-focus_ id) -> 10 + 5 = 15m -> COMPLETED
            sm.trainSkill(skillId = "czech_language", minutes = 5, xpEarned = 10, notes = "Grammar", recordId = "manual_cz_${System.nanoTime()}")
            val step2 = engine.recalculateChallengeById(joined.id, todayIso = today)!!
            val czObj2 = step2.objectives.first { it.id == "wa_czech" }
            assertEquals(DailyRuleStatus.COMPLETED, czObj2.dailyStatus)
        } finally {
            db.close()
        }
    }

    @Test
    fun `rule 5 Social Media Limits enforces per-app and combined thresholds without double counting`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            val day1 = "2026-12-01"
            val day2 = "2026-12-02"
            val day3 = "2026-12-03"
            val engine = ChallengeEngine(context = context, db = db)
            val repo = engine.repository
            val tpl = ChallengeTemplates.getDiscoverTemplates(day1).first { it.id == "tpl_winter_arc" }
            val joined = engine.joinTemplate(tpl, todayIso = day1)

            SocialMediaUsageTracker.saveLimits(context, SocialMediaLimitsConfig(30, 30, 60))
            // Day 1: TikTok 25m (USAGE_STATS) + Manual 20m -> maxOf = 25m, IG 25m -> total 50m -> COMPLETED
            repo.saveSocialMediaLog(day1, 25, 25, "USAGE_STATS")
            repo.saveSocialMediaLog(day1, 20, 10, "MANUAL")
            // Day 2: TikTok 35m (>30m) + IG 10m -> VIOLATED
            repo.saveSocialMediaLog(day2, 35, 10, "MANUAL")
            // Day 3: No logs -> NOT_RECORDED / NO DATA

            val res = engine.recalculateChallengeById(joined.id, todayIso = day3)!!
            val smObj = res.objectives.first { it.id == "wa_social_media" }
            assertEquals(1.0, smObj.currentValue, 0.001)
            assertEquals(DailyRuleStatus.NOT_RECORDED, smObj.dailyStatus)
            assertEquals("NO DATA", smObj.statusBadgeText)

            val recs = repo.getPeriodRecordsForObjective(joined.id, "wa_social_media").associateBy { it.periodKey }
            assertEquals(DailyRuleStatus.COMPLETED, recs[day1]?.status)
            assertEquals(DailyRuleStatus.VIOLATED, recs[day2]?.status)
            assertEquals(DailyRuleStatus.NOT_RECORDED, recs[day3]?.status)
        } finally {
            db.close()
        }
    }

    @Test
    fun `rule 6 Complete All Habits excludes INACTIVE and future habits and returns NO SCHEDULED HABITS when empty`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            val today = "2026-12-01"
            val engine = ChallengeEngine(context = context, db = db)
            val tpl = ChallengeTemplates.getDiscoverTemplates(today).first { it.id == "tpl_winter_arc" }
            val joined = engine.joinTemplate(tpl, todayIso = today)

            // 0 habits -> NOT_RECORDED / NO SCHEDULED HABITS
            val emptyRes = engine.recalculateChallengeById(joined.id, todayIso = today)!!
            val hEmpty = emptyRes.objectives.first { it.id == "wa_habits" }
            assertEquals(DailyRuleStatus.NOT_RECORDED, hEmpty.dailyStatus)
            assertEquals("NO SCHEDULED HABITS", hEmpty.statusBadgeText)

            // Insert 1 completed active habit, 1 INACTIVE uncompleted habit (must be ignored), 1 future-created habit (must be ignored)
            val tsToday = dateToMiddayMs(today)
            val tsFuture = dateToMiddayMs("2026-12-10")
            db.habitDao().insertHabit(
                HabitEntity("h_act", "u", "Morning Stretch", "fitness", "Every Day", 10, 5, 0, HabitStatus.ACTIVE, tsToday, tsToday, 0xFF00E5FF, 1f, 1f, "", "", true, 1f, false, "")
            )
            db.habitDao().insertHabit(
                HabitEntity("h_inact", "u", "Paused Habit", "star", "Every Day", 10, 5, 0, HabitStatus.INACTIVE, tsToday, null, 0xFF00E5FF, 0f, 1f, "", "", false, 1f, false, "")
            )
            db.habitDao().insertHabit(
                HabitEntity("h_future", "u", "Future Habit", "star", "Every Day", 10, 5, 0, HabitStatus.ACTIVE, tsFuture, null, 0xFF00E5FF, 0f, 1f, "", "", false, 1f, false, "")
            )

            val res = engine.recalculateChallengeById(joined.id, todayIso = today)!!
            val hObj = res.objectives.first { it.id == "wa_habits" }
            assertEquals(1.0, hObj.currentValue, 0.001)
            assertEquals(DailyRuleStatus.COMPLETED, hObj.dailyStatus)
        } finally {
            db.close()
        }
    }

    @Test
    fun `rules 8 to 10 preserve audit history and strictly hide No NNN from notifications and public activity`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            val today = "2026-12-01"
            val engine = ChallengeEngine(context = context, db = db)
            val tpl = ChallengeTemplates.getDiscoverTemplates(today).first { it.id == "tpl_winter_arc" }
            val joined = engine.joinTemplate(tpl, todayIso = today)

            // Submit & then edit No Sugar check-in
            engine.repository.saveManualCheckIn(joined.id, "wa_no_sugar", "No Sugar", today, CheckInStatus.VIOLATED, "Dessert", isPrivate = false)
            engine.repository.saveManualCheckIn(joined.id, "wa_no_sugar", "No Sugar", today, CheckInStatus.COMPLETED, "Fruit only", isPrivate = false)

            // Submit No NNN (strictly private) + simulated leaked event
            engine.repository.saveManualCheckIn(joined.id, "wa_no_nnn", "No NNN", today, CheckInStatus.COMPLETED, "Private", isPrivate = true)
            engine.processEvent(
                ChallengeEvent(
                    eventId = "priv_evt_1",
                    type = ChallengeEventType.MANUAL_UPDATED,
                    sourceModule = ChallengeSourceModule.MANUAL,
                    sourceMetric = ChallengeSourceMetric.NO_NNN_COMPLIANCE,
                    value = 1.0,
                    title = "No NNN",
                    subtitle = "No NNN check-in",
                    dateIso = today,
                    challengeId = joined.id
                ),
                todayIso = today
            )

            val noSugarHistory = engine.repository.getManualCheckInsForObjective(joined.id, "wa_no_sugar").first().history
            assertEquals(2, noSugarHistory.size)

            // Notifications must NEVER contain "NNN"
            val notifications = db.notificationDao().getAllNotificationsFlow().first()
            assertFalse(notifications.any { it.title.contains("NNN", ignoreCase = true) || it.message.contains("NNN", ignoreCase = true) })

            // Activity feed must include No Sugar and MUST NOT include No NNN
            val activity = engine.getActivityForChallenge(joined, WinterArcActivityFilter.ALL)
            assertTrue(activity.any { it.title == "No Sugar" })
            assertFalse(activity.any { it.title.contains("NNN", ignoreCase = true) || it.subtitle.contains("NNN", ignoreCase = true) })
        } finally {
            db.close()
        }
    }

    @Test
    fun `rule 11 Weekly Budget uses Mon-Sun weeks, converts currencies to CZK, and recalculates live`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            // 2026-12-01 is Tuesday; Week 1 clamped Mon-Sun = 2026-12-01 .. 2026-12-06
            val startIso = "2026-12-01"
            val ts = dateToMiddayMs("2026-12-02")
            val engine = ChallengeEngine(context = context, db = db)
            val tpl = ChallengeTemplates.getDiscoverTemplates(startIso).first { it.id == "tpl_winter_arc" }
            val joined = engine.joinTemplate(tpl, todayIso = "2026-12-02")

            // Add EUR account (1 EUR = 51 UAH, 1 CZK = 2.11 UAH -> ~24.17 CZK per EUR)
            db.wealthDao().insertAccount(AccountEntity("acc_czk", "Main CZK", "BANK", "Kč", 5000.0, 5000.0))
            db.wealthDao().insertAccount(AccountEntity("acc_eur", "Euro Card", "BANK", "€", 500.0, 500.0))

            // INCOME and TRANSFER must be ignored
            db.wealthDao().insertTransaction(WealthTransactionEntity("inc_1", 10000.0, "INCOME", "Salary", ts, "Salary", accountId = "acc_czk"))
            db.wealthDao().insertTransaction(WealthTransactionEntity("tr_1", 3000.0, "TRANSFER", "Move", ts, "Move", accountId = "acc_czk"))

            // Exactly 2000 Kč -> WITHIN LIMIT (COMPLETED)
            val tx2000 = WealthTransactionEntity("exp_2000", 2000.0, "EXPENSE", "Food", ts, "Groceries", accountId = "acc_czk")
            db.wealthDao().insertTransaction(tx2000)

            val at2000 = engine.recalculateChallengeById(joined.id, todayIso = "2026-12-02")!!
            val b2000 = at2000.objectives.first { it.id == "wa_weekly_budget" }
            assertEquals(DailyRuleStatus.COMPLETED, b2000.dailyStatus)
            assertEquals("WITHIN LIMIT", b2000.statusBadgeText)

            // Add 1 Kč -> 2001 Kč -> LIMIT EXCEEDED (VIOLATED)
            val tx1 = WealthTransactionEntity("exp_1", 1.0, "EXPENSE", "Gum", ts, "Gum", accountId = "acc_czk")
            db.wealthDao().insertTransaction(tx1)
            val at2001 = engine.recalculateChallengeById(joined.id, todayIso = "2026-12-02")!!
            val b2001 = at2001.objectives.first { it.id == "wa_weekly_budget" }
            assertEquals(DailyRuleStatus.VIOLATED, b2001.dailyStatus)
            assertEquals("LIMIT EXCEEDED", b2001.statusBadgeText)

            // Delete 1 Kč -> back to WITHIN LIMIT
            db.wealthDao().deleteTransactionById(tx1.id)
            val afterDel = engine.recalculateChallengeById(joined.id, todayIso = "2026-12-02")!!
            assertEquals(DailyRuleStatus.COMPLETED, afterDel.objectives.first { it.id == "wa_weekly_budget" }.dailyStatus)

            // Replace with 100 EUR (~2417 CZK > 2000 CZK) -> currency conversion pushes over limit
            db.wealthDao().deleteTransactionById(tx2000.id)
            db.wealthDao().insertTransaction(WealthTransactionEntity("exp_eur", 100.0, "EXPENSE", "Travel", ts, "Train", accountId = "acc_eur"))
            val afterEur = engine.recalculateChallengeById(joined.id, todayIso = "2026-12-02")!!
            assertEquals(DailyRuleStatus.VIOLATED, afterEur.objectives.first { it.id == "wa_weekly_budget" }.dailyStatus)
        } finally {
            db.close()
        }
    }

    @Test
    fun `rule 7 Weekly Review builds real module snapshot, supports editing without double count, and handles partial week 13`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            val startIso = "2026-12-01"
            val ts = dateToMiddayMs("2026-12-02")
            val engine = ChallengeEngine(context = context, db = db)
            val tpl = ChallengeTemplates.getDiscoverTemplates(startIso).first { it.id == "tpl_winter_arc" }
            val joined = engine.joinTemplate(tpl, todayIso = startIso)

            val weeks = ChallengeTemplates.calculateChallengeWeekPeriods(joined.startDate, joined.endDate, startIso)
            assertEquals(13, weeks.size)
            assertTrue(weeks.last().isPartial)

            engine.repository.insertSportWorkout(SportWorkout("wr_w1", "Gym", 60, "2026-12-02", "COMPLETED"))
            db.taskDao().insertTask(
                TaskEntity(
                    id = "wr_t1",
                    userId = "u",
                    title = "Ship Code",
                    description = "",
                    priority = PriorityLevel.IMPORTANT,
                    xp = 20,
                    coins = 10,
                    dueDate = "2026-12-02",
                    dueTime = "",
                    repeatType = "Once",
                    status = TaskStatus.COMPLETED,
                    createdAt = ts,
                    completedAt = ts,
                    progress = 1f,
                    iconName = "Work"
                )
            )
            db.focusSessionDao().insertFocusSession(FocusSessionEntity("wr_f1", "Read", 25, 1500, ts, true, "Reading"))
            db.wealthDao().insertTransaction(WealthTransactionEntity("wr_e1", 450.0, "EXPENSE", "Food", ts, "Lunch"))

            val stats = engine.buildWeeklyReviewStats(joined, weeks.first())
            assertEquals(1, stats.workoutsCount)
            assertEquals(1, stats.tasksCompletedCount)
            assertEquals(25, stats.readingMinutes)
            assertEquals(450.0, stats.wealthExpensesCzk, 0.1)

            // Save Week 1 review and edit it -> still counts as 1 completed week (zero double counting)
            val rev = WeeklyReview(
                id = "wr_${joined.id}_w1",
                challengeId = joined.id,
                weekNumber = 1,
                periodStart = weeks.first().startDate,
                periodEnd = weeks.first().endDate,
                wentWell = "Good discipline",
                statsSnapshot = stats,
                completedAt = ts
            )
            engine.repository.saveWeeklyReview(rev)
            engine.repository.saveWeeklyReview(rev.copy(wentWell = "Edited note"))

            val afterRev = engine.recalculateChallengeById(joined.id, todayIso = "2026-12-02")!!
            val wrObj = afterRev.objectives.first { it.id == "wa_weekly_review" }
            assertEquals(1.0, wrObj.currentValue, 0.001)
            assertEquals(DailyRuleStatus.COMPLETED, wrObj.dailyStatus)
        } finally {
            db.close()
        }
    }

    @Test
    fun `WinterArcDetailView renders 3 tabs, 4 groups, 11 rules, and Weekly Review on 320dp and UK localization`() {
        LanguageManager.setLanguage(ApplicationProvider.getApplicationContext(), AppLanguage.UK)
        val today = PlannerDateHelper.getTodayIso()
        val endIso = PlannerDateHelper.addDays(today, 89)
        val tpl = ChallengeTemplates.getDiscoverTemplates(today).first { it.id == "tpl_winter_arc" }
            .copy(
                id = "wa_ui_test",
                startDate = today,
                endDate = endIso,
                durationDays = 90,
                status = ChallengeStatus.ACTIVE,
                isTemplate = false
            )
        val weeks = ChallengeTemplates.calculateChallengeWeekPeriods(tpl.startDate, tpl.endDate, today)
        val overview = WinterArcOverviewStats(
            dayNumber = 1,
            totalDays = 90,
            calendarPercent = 1.1f,
            overallCompliancePercent = 0f,
            completedRulesToday = 0,
            notRecordedRulesToday = 11,
            totalWorkouts = 0,
            workoutsTarget = 40,
            currentWeekPeriod = weeks.first()
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                Box(modifier = Modifier.width(320.dp)) {
                    WinterArcDetailView(
                        challenge = tpl,
                        overview = overview,
                        periodRecords = emptyList(),
                        manualCheckIns = emptyList(),
                        weeklyReviews = emptyList(),
                        weekPeriods = weeks,
                        socialMediaUsage = SocialMediaDailyUsage(localDate = today),
                        activityEntries = emptyList(),
                        selectedActivityFilter = WinterArcActivityFilter.ALL,
                        weeklyReviewDraftStats = WeeklyReviewStatsSnapshot(workoutsCount = 3, tasksCompletedCount = 7),
                        lastClaimResult = null,
                        onBack = {},
                        onJoin = {},
                        onLeave = {},
                        onRestart = {},
                        onClaimRewards = {},
                        onToggleNotifications = {},
                        onDismissClaimResult = {},
                        onRefresh = {},
                        onSelectActivityFilter = {},
                        onLogManualSleep = { _, _, _ -> },
                        onLogManualReading = { _, _ -> },
                        onLogManualCzech = { _, _ -> },
                        onLogManualSocialMedia = { _, _, _ -> },
                        onUpdateSocialMediaLimits = {},
                        onRefreshUsageStats = {},
                        onOpenUsageAccessSettings = { false },
                        onSubmitManualCheckIn = { _, _, _, _, _, _ -> },
                        onLoadWeeklyReviewStats = {},
                        onSaveWeeklyReview = { _, _, _, _, _, _, onDone -> onDone() }
                    )
                }
            }
        }

        // Verify Calendar vs Compliance separation (1 / 90 ДНІВ & 1.1% vs 0.0%)
        composeTestRule.onNodeWithTag("detail_calendar_percent").assertTextEquals("1.1%")
        composeTestRule.onNodeWithTag("winter_arc_compliance_percent").assertTextEquals("0.0%")

        // Switch to RULES tab and verify all 4 groups
        composeTestRule.onNodeWithTag("winter_arc_tab_rules").performClick()
        composeTestRule.onNodeWithTag("winter_rule_group_body_health").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("winter_rule_group_mind_discipline").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("winter_rule_group_nutrition").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("winter_rule_group_finance").performScrollTo().assertIsDisplayed()

        // Open Rule Detail for Sleep 7+ Hours and navigate back
        composeTestRule.onNodeWithTag("winter_rule_card_wa_sleep").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("winter_rule_detail_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("winter_rule_detail_back").performClick()

        // Switch back to OVERVIEW and open Weekly Review Screen
        composeTestRule.onNodeWithTag("winter_arc_tab_overview").performClick()
        composeTestRule.onNodeWithTag("winter_arc_open_weekly_review_btn").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("winter_weekly_review_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("weekly_review_live_stats_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("weekly_review_submit_button").performScrollTo().assertIsDisplayed()
    }
}
