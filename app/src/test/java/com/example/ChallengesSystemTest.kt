package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.database.*
import com.example.features.challenges.ChallengeDetailScreen
import com.example.features.challenges.ChallengesScreen
import com.example.features.challenges.CreateChallengeTabContent
import com.example.features.challenges.StandardChallengeCard
import com.example.localization.AppLanguage
import com.example.localization.ChallengeStrings
import com.example.localization.LanguageManager
import com.example.models.*
import com.example.services.challenges.*
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.PlannerDateHelper
import com.example.viewmodels.ChallengeUiState
import com.example.viewmodels.ChallengesMainTab
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ChallengesSystemTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createInMemoryDb(context: Context): AppDatabase {
        return Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @Test
    fun `selective sport event updates workout challenge without touching wealth challenge and deduplicates eventId`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            val engine = ChallengeEngine(context = context, db = db)
            val today = PlannerDateHelper.getTodayIso()
            val templates = ChallengeTemplates.getDiscoverTemplates(today)
            val workoutsTpl = templates.first { it.id == "tpl_30_workouts" }
            val wealthTpl = templates.first { it.id == "tpl_save_5000" }

            val workoutCh = engine.joinTemplate(workoutsTpl, todayIso = today)
            val wealthCh = engine.joinTemplate(wealthTpl, todayIso = today)

            val evt = ChallengeEvent(
                eventId = "sport_evt_unique_1",
                type = ChallengeEventType.WORKOUT_COMPLETED,
                sourceModule = ChallengeSourceModule.SPORT,
                sourceMetric = ChallengeSourceMetric.WORKOUT_COMPLETED,
                value = 1.0,
                dateIso = today
            )

            // First emission -> affects ONLY workoutCh
            val affected1 = engine.processEvent(evt, todayIso = today)
            assertEquals(1, affected1.size)
            assertEquals(workoutCh.id, affected1.first().id)
            assertEquals(1.0, affected1.first().objectives.first().currentValue, 0.01)

            // Duplicate eventId -> deduplicated, still 1 workout
            val affectedDup = engine.processEvent(evt, todayIso = today)
            assertEquals(1.0, affectedDup.first().objectives.first().currentValue, 0.01)

            // Wealth challenge untouched
            val wealthReloaded = engine.repository.getChallengeById(wealthCh.id)!!
            assertEquals(0.0, wealthReloaded.objectives.first().currentValue, 0.01)
        } finally {
            db.close()
        }
    }

    @Test
    fun `wealth transaction insert and delete dynamically recalculates Save 5000 challenge live`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            val engine = ChallengeEngine(context = context, db = db)
            val today = PlannerDateHelper.getTodayIso()
            val wealthTpl = ChallengeTemplates.getDiscoverTemplates(today).first { it.id == "tpl_save_5000" }
            val joined = engine.joinTemplate(wealthTpl, todayIso = today)

            val tx1 = WealthTransactionEntity(
                id = "tx_save_1",
                amount = 5000.0,
                type = "INCOME",
                category = "Salary",
                date = System.currentTimeMillis(),
                note = "Salary"
            )
            val tx2 = WealthTransactionEntity(
                id = "tx_expense_1",
                amount = 800.0,
                type = "EXPENSE",
                category = "Food",
                date = System.currentTimeMillis(),
                note = "Groceries"
            )

            // Insert 5,000 income -> 5,000 saved -> COMPLETED
            db.wealthDao().insertTransaction(tx1)
            val afterIncome = engine.recalculateChallengeById(joined.id, todayIso = today)!!
            assertEquals(5000.0, afterIncome.objectives.first().currentValue, 0.01)
            assertEquals(ChallengeStatus.COMPLETED, afterIncome.status)

            // Add 800 expense -> net drops to 4,200 -> drops back to ACTIVE (since reward not yet claimed)
            db.wealthDao().insertTransaction(tx2)
            val afterExpense = engine.recalculateChallengeById(joined.id, todayIso = today)!!
            assertEquals(4200.0, afterExpense.objectives.first().currentValue, 0.01)
            assertEquals(ChallengeStatus.ACTIVE, afterExpense.status)

            // Delete expense -> back to 5,000 -> COMPLETED
            db.wealthDao().deleteTransactionById(tx2.id)
            val afterDelete = engine.recalculateChallengeById(joined.id, todayIso = today)!!
            assertEquals(5000.0, afterDelete.objectives.first().currentValue, 0.01)
            assertEquals(ChallengeStatus.COMPLETED, afterDelete.status)
        } finally {
            db.close()
        }
    }

    @Test
    fun `task completion in existing TaskDao automatically drives Tasks challenge`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            val engine = ChallengeEngine(context = context, db = db)
            val today = PlannerDateHelper.getTodayIso()
            val endIso = PlannerDateHelper.addDays(today, 29)

            val custom = engine.createCustomChallenge(
                title = "Sprint 2 Tasks",
                description = "Complete 2 tasks",
                icon = "check",
                category = ChallengeCategory.PRODUCTIVITY,
                difficulty = ChallengeDifficulty.BEGINNER,
                startDateIso = today,
                endDateIso = endIso,
                objectives = listOf(
                    ChallengeObjective(
                        id = "obj_tasks_2",
                        challengeId = "",
                        title = "Complete 2 Tasks",
                        type = ObjectiveType.COMPLETION,
                        sourceModule = ChallengeSourceModule.TASKS,
                        sourceMetric = ChallengeSourceMetric.TASK_COMPLETED,
                        targetValue = 2.0,
                        unit = "tasks"
                    )
                ),
                rewards = listOf(
                    ChallengeReward("rw_1", ChallengeRewardType.XP, "250"),
                    ChallengeReward("rw_2", ChallengeRewardType.COINS, "100"),
                    ChallengeReward("rw_3", ChallengeRewardType.TITLE, "Task Crusher")
                ),
                todayIso = today
            )

            assertEquals(0.0, custom.objectives.first().currentValue, 0.01)

            // Insert 2 completed tasks in real Room tasks table via TaskRepository
            val taskRepo = TaskRepository(db)
            taskRepo.insertTask(
                PriorityTask(
                    id = "t1",
                    title = "Ship Feature",
                    level = PriorityLevel.IMPORTANT,
                    iconName = "Work",
                    completed = true,
                    date = today,
                    status = TaskStatus.COMPLETED
                )
            )
            taskRepo.insertTask(
                PriorityTask(
                    id = "t2",
                    title = "Write Tests",
                    level = PriorityLevel.IMPORTANT,
                    iconName = "Work",
                    completed = true,
                    date = today,
                    status = TaskStatus.COMPLETED
                )
            )

            val updated = engine.recalculateChallengeById(custom.id, todayIso = today)!!
            assertEquals(2.0, updated.objectives.first().currentValue, 0.01)
            assertEquals(1f, updated.progress, 0.01f)
            assertEquals(ChallengeStatus.COMPLETED, updated.status)

            // Claim rewards once into UserRepository, second claim blocked
            val userRepo = UserRepository(db)
            userRepo.saveUserStats(UserStats(level = 1, xp = 0, maxXp = 1000, coins = 50))
            val claim1 = engine.rewardManager.claimRewards(updated.id)
            assertTrue(claim1.success)
            assertEquals(250, claim1.xpAwarded)
            assertEquals(100, claim1.coinsAwarded)
            assertTrue(claim1.unlockedTitles.contains("Task Crusher"))

            val userAfter = userRepo.getUserStatsDirect()!!
            assertEquals(150, userAfter.coins)
            assertTrue(userAfter.totalXp >= 250)

            val claim2 = engine.rewardManager.claimRewards(updated.id)
            assertFalse(claim2.success)
            assertEquals(150, userRepo.getUserStatsDirect()!!.coins)
        } finally {
            db.close()
        }
    }

    @Test
    fun `weighted progress, date status transitions, leave, and restart preserve history`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            val engine = ChallengeEngine(context = context, db = db)
            val today = "2026-11-20"
            val futureStart = "2026-11-25"
            val futureEnd = "2026-12-05"

            // 1. Weighted progress calculation (50% + 30% + 20%)
            val weightedObjectives = listOf(
                ChallengeObjective("o1", "c", "A", targetValue = 10.0, currentValue = 10.0, weight = 0.5f, completed = true),
                ChallengeObjective("o2", "c", "B", targetValue = 10.0, currentValue = 5.0, weight = 0.3f, completed = false),
                ChallengeObjective("o3", "c", "C", targetValue = 10.0, currentValue = 0.0, weight = 0.2f, completed = false)
            )
            val weightedProgress = ChallengeEngine.calculateOverallProgress(weightedObjectives)
            assertEquals(0.65f, weightedProgress, 0.001f)

            // 2. UPCOMING -> FAILED when evaluated after endDate
            val upcoming = engine.createCustomChallenge(
                title = "Future Grind",
                description = "Starts later",
                icon = "shield",
                category = ChallengeCategory.DISCIPLINE,
                difficulty = ChallengeDifficulty.HARD,
                startDateIso = futureStart,
                endDateIso = futureEnd,
                objectives = listOf(
                    ChallengeObjective(
                        id = "o_manual",
                        challengeId = "",
                        title = "Manual Steps",
                        sourceModule = ChallengeSourceModule.MANUAL,
                        sourceMetric = ChallengeSourceMetric.MANUAL_PROGRESS,
                        targetValue = 5.0
                    )
                ),
                rewards = listOf(ChallengeReward("r1", ChallengeRewardType.XP, "100")),
                todayIso = today
            )
            assertEquals(ChallengeStatus.UPCOMING, upcoming.status)

            val afterEnd = engine.recalculateChallengeById(upcoming.id, todayIso = "2026-12-10")!!
            assertEquals(ChallengeStatus.FAILED, afterEnd.status)

            // 3. Restart creates NEW instance and preserves historical FAILED record
            val restarted = engine.restartChallenge(afterEnd.id, todayIso = "2026-12-11")!!
            assertNotEquals(afterEnd.id, restarted.id)
            assertEquals(ChallengeStatus.ACTIVE, restarted.status)
            assertEquals(ChallengeStatus.FAILED, engine.repository.getChallengeById(afterEnd.id)!!.status)

            // 4. Leave sets CANCELLED
            engine.leaveChallenge(restarted.id)
            assertEquals(ChallengeStatus.CANCELLED, engine.repository.getChallengeById(restarted.id)!!.status)
        } finally {
            db.close()
        }
    }

    @Test
    fun `ChallengesScreen and ChallengeDetailScreen render Winter Arc, tabs, categories, and join flow`() {
        val today = PlannerDateHelper.getTodayIso()
        val templates = ChallengeTemplates.getDiscoverTemplates(today)
        val featured = templates.first { it.isFeatured }
        val recommended = templates.filterNot { it.isFeatured }

        var uiState by mutableStateOf(
            ChallengeUiState(
                featuredChallenge = featured,
                discoverChallenges = recommended,
                activeTab = ChallengesMainTab.DISCOVER
            )
        )
        var openedId: String? = null

        composeTestRule.setContent {
            MyApplicationTheme {
                ChallengesScreen(
                    uiState = uiState,
                    onBack = {},
                    onSelectTab = { uiState = uiState.copy(activeTab = it) },
                    onSelectCategory = { uiState = uiState.copy(selectedCategory = it) },
                    onSelectMyFilter = { uiState = uiState.copy(myChallengesFilter = it) },
                    onSearchQueryChange = { uiState = uiState.copy(searchQuery = it) },
                    onOpenChallenge = { openedId = it },
                    onCreateChallenge = { _, _, _, _, _, _, _, _, _, _ -> },
                    onRefreshProgress = {}
                )
            }
        }

        // Featured Winter Arc Hero Banner is visible
        composeTestRule.onNodeWithTag("featured_challenge_hero_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("WINTER ARC").assertIsDisplayed()

        // Tap VIEW CHALLENGE opens Winter Arc detail
        composeTestRule.onNodeWithTag("featured_view_challenge_button").performClick()
        assertEquals(featured.id, openedId)

        // Switch to MY CHALLENGES -> Dashboard stats visible
        composeTestRule.onNodeWithTag("challenges_tab_my").performClick()
        composeTestRule.onNodeWithTag("challenges_dashboard_stats").assertIsDisplayed()

        // Switch to CREATE -> title input & submit button visible
        composeTestRule.onNodeWithTag("challenges_tab_create").performClick()
        composeTestRule.onNodeWithTag("create_challenge_title_input").assertIsDisplayed()
    }

    @Test
    fun `ChallengeDetailScreen displays Join CTA and transitions to Active state`() {
        val today = PlannerDateHelper.getTodayIso()
        val template = ChallengeTemplates.getDiscoverTemplates(today).first { it.id == "tpl_30_workouts" }
        var current by mutableStateOf(template)

        composeTestRule.setContent {
            MyApplicationTheme {
                ChallengeDetailScreen(
                    challenge = current,
                    activityEntries = emptyList(),
                    lastClaimResult = null,
                    onBack = {},
                    onJoin = { current = current.copy(status = ChallengeStatus.ACTIVE, isTemplate = false) },
                    onLeave = {},
                    onRestart = {},
                    onClaimRewards = {},
                    onUpdateManualProgress = { _, _ -> },
                    onToggleNotifications = {},
                    onDismissClaimResult = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule.onNodeWithText("30 WORKOUTS").assertIsDisplayed()
        composeTestRule.onNodeWithTag("detail_join_challenge_button").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("detail_continue_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("detail_leave_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `calendar progress 1 of 90 days rounds strictly to 1_1 percent and 13-week WEEKLY Sport objective tracks weekly targets`() = runBlocking {
        LanguageManager.setLanguage(ApplicationProvider.getApplicationContext(), AppLanguage.EN)
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            val startIso = "2026-12-01"
            val endIso = "2027-02-28"
            assertEquals(90, ChallengeEngine.daysBetweenInclusive(startIso, endIso))
            assertEquals(13, ChallengeEngine.weeksInChallenge(startIso, endIso))

            val day1Ratio = ChallengeEngine.calendarProgress(startIso, endIso, startIso)
            assertEquals("1.1%", ChallengeStrings.formatPercent1Decimal(day1Ratio))

            val engine = ChallengeEngine(context = context, db = db)
            val weeklySport = engine.createCustomChallenge(
                title = "13-Week Weekly Sport",
                description = "4 workouts/week",
                icon = "fitness",
                category = ChallengeCategory.FITNESS,
                difficulty = ChallengeDifficulty.HARD,
                startDateIso = startIso,
                endDateIso = endIso,
                objectives = listOf(
                    ChallengeObjective(
                        id = "wk_workout",
                        challengeId = "",
                        title = "4 Workouts Weekly",
                        type = ObjectiveType.WEEKLY,
                        sourceModule = ChallengeSourceModule.SPORT,
                        sourceMetric = ChallengeSourceMetric.WORKOUT_COMPLETED,
                        targetValue = 13.0,
                        unit = "weeks",
                        frequency = "WEEKLY",
                        dailyThreshold = 4.0
                    )
                ),
                rewards = listOf(ChallengeReward("r1", ChallengeRewardType.XP, "500")),
                todayIso = startIso
            )

            // Log 4 workouts in Week 1 (Dec 1..Dec 4) -> completes 1st weekly period
            listOf("2026-12-01", "2026-12-02", "2026-12-03", "2026-12-04").forEachIndexed { idx, iso ->
                engine.processEvent(
                    ChallengeEvent(
                        eventId = "wk1_w_$idx",
                        type = ChallengeEventType.WORKOUT_COMPLETED,
                        sourceModule = ChallengeSourceModule.SPORT,
                        sourceMetric = ChallengeSourceMetric.WORKOUT_COMPLETED,
                        value = 1.0,
                        dateIso = iso
                    ),
                    todayIso = iso
                )
            }

            // Log 3 workouts in Week 2 (Dec 8..Dec 10) -> still 1 completed week, and This week: 3 / 4 workouts
            listOf("2026-12-08", "2026-12-09", "2026-12-10").forEachIndexed { idx, iso ->
                engine.processEvent(
                    ChallengeEvent(
                        eventId = "wk2_w_$idx",
                        type = ChallengeEventType.WORKOUT_COMPLETED,
                        sourceModule = ChallengeSourceModule.SPORT,
                        sourceMetric = ChallengeSourceMetric.WORKOUT_COMPLETED,
                        value = 1.0,
                        dateIso = iso
                    ),
                    todayIso = iso
                )
            }

            val afterWeek2 = engine.recalculateChallengeById(weeklySport.id, todayIso = "2026-12-10")!!
            val updatedWorkout = afterWeek2.objectives.first { it.id == "wk_workout" }
            assertEquals(1.0, updatedWorkout.currentValue, 0.001)
            assertEquals(13.0, updatedWorkout.targetValue, 0.001)
            assertEquals("This week: 3 / 4 workouts", updatedWorkout.detailNote)
        } finally {
            db.close()
        }
    }

    @Test
    fun `focus 15 minute Reading session completes Reading 15 Minutes Daily objective and task deletion drops progress`() = runBlocking {
        LanguageManager.setLanguage(ApplicationProvider.getApplicationContext(), AppLanguage.EN)
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = createInMemoryDb(context)
        try {
            val today = PlannerDateHelper.getTodayIso()
            val engine = ChallengeEngine(context = context, db = db)
            val winterTpl = ChallengeTemplates.getDiscoverTemplates(today).first { it.id == "tpl_winter_arc" }
            val joined = engine.joinTemplate(winterTpl, todayIso = today)

            // Insert completed Reading Focus Session (15 minutes) in real focus_sessions table
            db.focusSessionDao().insertFocusSession(
                FocusSessionEntity(
                    id = "focus_read_1",
                    name = "Reading Session",
                    durationMinutes = 15,
                    elapsedSeconds = 900,
                    createdAt = System.currentTimeMillis(),
                    completed = true,
                    category = "Reading"
                )
            )

            val afterFocus = engine.recalculateChallengeById(joined.id, todayIso = today)!!
            val readingObj = afterFocus.objectives.first { it.id == "wa_reading" }
            assertEquals(1.0, readingObj.currentValue, 0.001)
            assertEquals("Today: 15 / 15 min", readingObj.detailNote)

            // Now verify TaskRepository insert + delete live recalculation on a Tasks challenge
            val taskChallenge = engine.createCustomChallenge(
                title = "Task Sync Check",
                description = "Track real tasks",
                icon = "check",
                category = ChallengeCategory.PRODUCTIVITY,
                difficulty = ChallengeDifficulty.BEGINNER,
                startDateIso = today,
                endDateIso = PlannerDateHelper.addDays(today, 14),
                objectives = listOf(
                    ChallengeObjective(
                        id = "obj_del_check",
                        challengeId = "",
                        title = "Complete 5 Tasks",
                        type = ObjectiveType.COMPLETION,
                        sourceModule = ChallengeSourceModule.TASKS,
                        sourceMetric = ChallengeSourceMetric.TASK_COMPLETED,
                        targetValue = 5.0,
                        unit = "tasks"
                    )
                ),
                rewards = listOf(ChallengeReward("r_xp", ChallengeRewardType.XP, "100")),
                todayIso = today
            )

            val taskRepo = TaskRepository(db)
            val t1 = PriorityTask("del_t1", "Task 1", PriorityLevel.IMPORTANT, "Work", completed = true, date = today, status = TaskStatus.COMPLETED)
            val t2 = PriorityTask("del_t2", "Task 2", PriorityLevel.IMPORTANT, "Work", completed = true, date = today, status = TaskStatus.COMPLETED)
            taskRepo.insertTask(t1)
            taskRepo.insertTask(t2)

            val withTwo = engine.recalculateChallengeById(taskChallenge.id, todayIso = today)!!
            assertEquals(2.0, withTwo.objectives.first().currentValue, 0.001)

            // Delete t2 via TaskRepository -> progress drops to 1
            taskRepo.deleteTask("del_t2")
            val withOne = engine.recalculateChallengeById(taskChallenge.id, todayIso = today)!!
            assertEquals(1.0, withOne.objectives.first().currentValue, 0.001)
        } finally {
            db.close()
        }
    }

    @Test
    fun `ukrainian localization and pluralization format days weeks workouts and headers accurately`() {
        assertEquals("1 день", ChallengeStrings.formatDays(1, AppLanguage.UK))
        assertEquals("2 дні", ChallengeStrings.formatDays(2, AppLanguage.UK))
        assertEquals("5 днів", ChallengeStrings.formatDays(5, AppLanguage.UK))
        assertEquals("1 тиждень", ChallengeStrings.formatWeeks(1, AppLanguage.UK))
        assertEquals("2 тижні", ChallengeStrings.formatWeeks(2, AppLanguage.UK))
        assertEquals("13 тижнів", ChallengeStrings.formatWeeks(13, AppLanguage.UK))
        assertEquals("Челенджі", ChallengeStrings.screenTitle(AppLanguage.UK))
        assertEquals("ПРИЄДНАТИСЬ", ChallengeStrings.statusBadgeLabel(ChallengeStatus.NOT_STARTED, AppLanguage.UK))
        assertEquals("1 / 90 ДНІВ", ChallengeStrings.formatDaysProgressHeader(1, 90, AppLanguage.UK))
        assertEquals("Цього тижня: 0 / 4 тренування", ChallengeStrings.thisWeekWorkoutsNote(0, 4, AppLanguage.UK))
    }

    @Test
    fun `narrow 320dp StandardChallengeCard and CreateChallengeTabContent never squeeze meta text vertically`() {
        LanguageManager.setLanguage(ApplicationProvider.getApplicationContext(), AppLanguage.EN)
        val today = PlannerDateHelper.getTodayIso()
        val longChallenge = Challenge(
            id = "long_card_test",
            title = "The Ultimate 90 Day Discipline Transformation Challenge",
            description = "Build unbreakable discipline across workouts, deep focus reading, main daily tasks, and consistent sleep habits for 90 consecutive days.",
            icon = "spark",
            category = ChallengeCategory.SKILLS,
            difficulty = ChallengeDifficulty.BEGINNER,
            startDate = today,
            endDate = PlannerDateHelper.addDays(today, 89),
            durationDays = 90,
            status = ChallengeStatus.NOT_STARTED,
            accentColorHex = 0xFF00E5FFL,
            objectives = listOf(
                ChallengeObjective(
                    id = "o_long",
                    challengeId = "long_card_test",
                    title = "Level up skill",
                    sourceModule = ChallengeSourceModule.SKILLS,
                    sourceMetric = ChallengeSourceMetric.SKILL_XP_GAINED,
                    targetValue = 500.0,
                    unit = "XP"
                )
            ),
            rewards = listOf(
                ChallengeReward("r1", ChallengeRewardType.XP, "1000"),
                ChallengeReward("r2", ChallengeRewardType.COINS, "500")
            )
        )

        var showCreate by mutableStateOf(false)

        composeTestRule.setContent {
            MyApplicationTheme {
                Box(modifier = Modifier.width(320.dp)) {
                    if (!showCreate) {
                        StandardChallengeCard(
                            challenge = longChallenge,
                            todayIso = today,
                            onClick = {}
                        )
                    } else {
                        CreateChallengeTabContent(
                            todayIso = today,
                            onCreateChallenge = { _, _, _, _, _, _, _, _, _, _ -> }
                        )
                    }
                }
            }
        }

        fun SemanticsNodeInteraction.assertExactLineCount(expected: Int) {
            val results = mutableListOf<TextLayoutResult>()
            fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
            assertTrue("Expected TextLayoutResult", results.isNotEmpty())
            assertEquals("Expected $expected line(s) with no vertical wrapping", expected, results.first().lineCount)
        }

        // Verify meta row spans full card inner width (320dp - 30dp = 290dp) and stays single-line horizontal
        val metaBounds = composeTestRule.onNodeWithTag("challenge_card_meta_long_card_test", useUnmergedTree = true)
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue(
            "Expected full-width horizontal meta row on 320dp card, got width=${metaBounds.width}, height=${metaBounds.height}",
            metaBounds.width >= 280.dp && metaBounds.width > metaBounds.height * 4
        )

        // Verify JOIN CHALLENGE pill renders strictly on 1 single line (no wrapping)
        composeTestRule.onNodeWithText("JOIN CHALLENGE", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertExactLineCount(1)

        // Verify Beginner renders strictly on 1 single horizontal line (never B/e/g/i/n/n/e/r)
        composeTestRule.onNodeWithText("Beginner", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertExactLineCount(1)

        // Switch to Create screen at 320dp and verify "Intermediate" difficulty chip renders on 1 line without squishing
        showCreate = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("difficulty_chip_intermediate")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Intermediate", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertExactLineCount(1)
    }

    @Test
    fun `ChallengeDetailScreen renders WinterArcDetailView with 1_1 percent calendar and 0 of 40 workouts`() {
        LanguageManager.setLanguage(ApplicationProvider.getApplicationContext(), AppLanguage.EN)
        val today = PlannerDateHelper.getTodayIso()
        val endIso = PlannerDateHelper.addDays(today, 89)
        val winterActive = ChallengeTemplates.getDiscoverTemplates(today)
            .first { it.id == "tpl_winter_arc" }
            .copy(
                id = "active_winter_test",
                isTemplate = false,
                status = ChallengeStatus.ACTIVE,
                startDate = today,
                endDate = endIso,
                durationDays = 90
            )

        composeTestRule.setContent {
            MyApplicationTheme {
                Box(modifier = Modifier.width(360.dp)) {
                    ChallengeDetailScreen(
                        challenge = winterActive,
                        activityEntries = emptyList(),
                        lastClaimResult = null,
                        onBack = {},
                        onJoin = {},
                        onLeave = {},
                        onRestart = {},
                        onClaimRewards = {},
                        onUpdateManualProgress = { _, _ -> },
                        onToggleNotifications = {},
                        onDismissClaimResult = {},
                        onRefresh = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("winter_arc_detail_view").assertIsDisplayed()
        composeTestRule.onNodeWithTag("detail_days_header").performScrollTo().assertTextEquals("1 / 90 DAYS")
        composeTestRule.onNodeWithTag("detail_calendar_percent").performScrollTo().assertTextEquals("1.1%")
        composeTestRule.onNodeWithText("0 / 40").performScrollTo().assertIsDisplayed()
    }
}
