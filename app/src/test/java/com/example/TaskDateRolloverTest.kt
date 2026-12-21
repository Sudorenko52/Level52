package com.example

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.database.AppDatabase
import com.example.database.TaskRepository
import com.example.localization.AppLanguage
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.PlannerDateHelper
import com.example.utils.TaskDateBucket
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TaskDateRolloverTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `normalizeTaskDateForStorage converts relative Today and Tomorrow into exact ISO calendar dates`() {
        val day1 = "2026-11-19"
        assertEquals("2026-11-19", PlannerDateHelper.normalizeTaskDateForStorage("Today", todayIso = day1))
        assertEquals("2026-11-20", PlannerDateHelper.normalizeTaskDateForStorage("Tomorrow", todayIso = day1))
        assertEquals("2026-11-20", PlannerDateHelper.normalizeTaskDateForStorage("20.11.2026", todayIso = day1))
        assertEquals("2026-11-20", PlannerDateHelper.normalizeTaskDateForStorage("2026-11-20", todayIso = day1))
        assertEquals("No Date", PlannerDateHelper.normalizeTaskDateForStorage("No Date", todayIso = day1))
    }

    @Test
    fun `room repository persists exact calendar date instead of literal Tomorrow`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = TaskRepository(db)
            val expectedTomorrowIso = PlannerDateHelper.getTomorrowIso()

            repo.insertTask(
                PriorityTask(
                    id = "task_rollover_db_1",
                    title = "Test Task",
                    level = PriorityLevel.IMPORTANT,
                    iconName = "Work",
                    date = "Tomorrow"
                )
            )

            val saved = repo.getTaskById("task_rollover_db_1")!!
            assertNotEquals("Tomorrow", saved.date)
            assertEquals(expectedTomorrowIso, saved.date)
            assertTrue(saved.createdAt > 0L)
        } finally {
            db.close()
        }
    }

    @Test
    fun `acceptance test 3-day rollover from Tomorrow to Today to Overdue without modifying stored date`() {
        val day1 = "2026-11-19"
        val day2 = "2026-11-20"
        val day3 = "2026-11-21"

        // Day 1 (19.11): Create "Test Task" with Date = "Tomorrow" -> stored as "2026-11-20"
        val storedDueDate = PlannerDateHelper.normalizeTaskDateForStorage("Tomorrow", todayIso = day1)
        assertEquals("2026-11-20", storedDueDate)

        // Day 1 (19.11): Expected "Tomorrow"
        assertEquals(TaskDateBucket.TOMORROW, PlannerDateHelper.classifyTaskDate(storedDueDate, todayIso = day1))
        assertEquals(
            "Tomorrow",
            PlannerDateHelper.formatForTaskDisplay(storedDueDate, AppLanguage.EN, todayIso = day1, isCompleted = false)
        )
        assertEquals(
            "Завтра",
            PlannerDateHelper.formatForTaskDisplay(storedDueDate, AppLanguage.UK, todayIso = day1, isCompleted = false)
        )

        // Day 2 (20.11): Expected "Today" (stored date unchanged)
        assertEquals("2026-11-20", storedDueDate)
        assertEquals(TaskDateBucket.TODAY, PlannerDateHelper.classifyTaskDate(storedDueDate, todayIso = day2))
        assertEquals(
            "Today",
            PlannerDateHelper.formatForTaskDisplay(storedDueDate, AppLanguage.EN, todayIso = day2, isCompleted = false)
        )
        assertEquals(
            "Сьогодні",
            PlannerDateHelper.formatForTaskDisplay(storedDueDate, AppLanguage.UK, todayIso = day2, isCompleted = false)
        )

        // Day 3 (21.11): Uncompleted task -> Expected "Overdue" (no longer "Tomorrow")
        assertEquals(TaskDateBucket.OVERDUE, PlannerDateHelper.classifyTaskDate(storedDueDate, todayIso = day3))
        assertEquals(
            "Overdue",
            PlannerDateHelper.formatForTaskDisplay(storedDueDate, AppLanguage.EN, todayIso = day3, isCompleted = false)
        )
        assertEquals(
            "Прострочено",
            PlannerDateHelper.formatForTaskDisplay(storedDueDate, AppLanguage.UK, todayIso = day3, isCompleted = false)
        )

        // Day 3 (21.11): Completed past task -> Expected "Yesterday"
        assertEquals(
            "Yesterday",
            PlannerDateHelper.formatForTaskDisplay(storedDueDate, AppLanguage.EN, todayIso = day3, isCompleted = true)
        )
    }

    @Test
    fun `legacy task stored as literal Tomorrow with createdAt rolls over automatically without DB migration`() {
        val nov19LocalMillis = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 19, 14, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        // Legacy task saved before fix with dueDate = "Tomorrow" on 19.11
        val legacyDate = "Tomorrow"

        assertEquals("2026-11-20", PlannerDateHelper.resolveTaskDateIso(legacyDate, createdAt = nov19LocalMillis, todayIso = "2026-11-19"))
        assertEquals(TaskDateBucket.TOMORROW, PlannerDateHelper.classifyTaskDate(legacyDate, createdAt = nov19LocalMillis, todayIso = "2026-11-19"))
        assertEquals(TaskDateBucket.TODAY, PlannerDateHelper.classifyTaskDate(legacyDate, createdAt = nov19LocalMillis, todayIso = "2026-11-20"))
        assertEquals(TaskDateBucket.OVERDUE, PlannerDateHelper.classifyTaskDate(legacyDate, createdAt = nov19LocalMillis, todayIso = "2026-11-21"))
        assertEquals(
            "Today",
            PlannerDateHelper.formatForTaskDisplay(legacyDate, AppLanguage.EN, todayIso = "2026-11-20", createdAt = nov19LocalMillis)
        )
        assertEquals(
            "Overdue",
            PlannerDateHelper.formatForTaskDisplay(legacyDate, AppLanguage.EN, todayIso = "2026-11-21", createdAt = nov19LocalMillis)
        )
    }

    @Test
    fun `local date calculations do not shift dates in negative or positive UTC offsets`() {
        val originalTz = TimeZone.getDefault()
        try {
            // Test late evening in America/Los_Angeles (UTC-8) where UTC is already next calendar day
            TimeZone.setDefault(TimeZone.getTimeZone("America/Los_Angeles"))
            val utcMillis = PlannerDateHelper.localIsoToUtcMidnightMillis("2026-11-19")
            assertEquals("2026-11-19", PlannerDateHelper.utcMidnightMillisToIso(utcMillis))

            // Test early morning in Europe/Kyiv (UTC+2)
            TimeZone.setDefault(TimeZone.getTimeZone("Europe/Kyiv"))
            val utcMillisKyiv = PlannerDateHelper.localIsoToUtcMidnightMillis("2026-11-20")
            assertEquals("2026-11-20", PlannerDateHelper.utcMidnightMillisToIso(utcMillisKyiv))
            assertEquals("2026-11-21", PlannerDateHelper.addDays("2026-11-20", 1))
        } finally {
            TimeZone.setDefault(originalTz)
        }
    }

    @Test
    fun `TasksScreenContent automatically moves task across Tomorrow, Today, and Overdue tabs across 3 days`() {
        val currentDayState = mutableStateOf("2026-11-19")
        val tasks = listOf(
            PriorityTask(
                id = "t_test",
                title = "Test Task",
                level = PriorityLevel.IMPORTANT,
                iconName = "Work",
                date = "2026-11-20",
                completed = false,
                status = TaskStatus.ACTIVE
            ),
            PriorityTask(
                id = "t_upcoming",
                title = "Future Sprint",
                level = PriorityLevel.NORMAL,
                iconName = "Code",
                date = "2026-11-25",
                completed = false,
                status = TaskStatus.ACTIVE
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                TasksScreenContent(
                    priorities = tasks,
                    onTaskClick = {},
                    onAddTaskClick = {},
                    onProgressUpdate = { _, _ -> },
                    todayIsoOverride = currentDayState.value
                )
            }
        }

        // --- DAY 1: 2026-11-19 ---
        // Default tab is Today: "Test Task" (due 2026-11-20) should NOT be in Today
        composeTestRule.waitForIdle()
        assertTrue(composeTestRule.onAllNodesWithText("Test Task").fetchSemanticsNodes().isEmpty())

        // Switch to Tomorrow tab -> "Test Task" MUST appear with "Tomorrow" label
        composeTestRule.onNodeWithTag("tasks_tab_tomorrow").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Test Task").assertIsDisplayed()
        assertTrue(composeTestRule.onAllNodesWithText("Tomorrow").fetchSemanticsNodes().size >= 2)

        // Switch to Upcoming tab -> "Future Sprint" appears, "Test Task" does NOT
        composeTestRule.onNodeWithTag("tasks_tab_upcoming").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Future Sprint").assertIsDisplayed()
        assertTrue(composeTestRule.onAllNodesWithText("Test Task").fetchSemanticsNodes().isEmpty())

        // --- DAY 2: 2026-11-20 (Midnight Rollover) ---
        currentDayState.value = "2026-11-20"
        composeTestRule.onNodeWithTag("tasks_tab_today").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Test Task").assertIsDisplayed()
        // Both the Today tab chip and the TaskCard date label should show "Today"
        assertTrue(composeTestRule.onAllNodesWithText("Today").fetchSemanticsNodes().size >= 2)

        // Tomorrow tab must no longer contain "Test Task"
        composeTestRule.onNodeWithTag("tasks_tab_tomorrow").performClick()
        composeTestRule.waitForIdle()
        assertTrue(composeTestRule.onAllNodesWithText("Test Task").fetchSemanticsNodes().isEmpty())

        // --- DAY 3: 2026-11-21 (Overdue Rollover) ---
        currentDayState.value = "2026-11-21"
        composeTestRule.onNodeWithTag("tasks_tab_today").performClick()
        composeTestRule.waitForIdle()
        assertTrue(composeTestRule.onAllNodesWithText("Test Task").fetchSemanticsNodes().isEmpty())

        composeTestRule.onNodeWithTag("tasks_tab_tomorrow").performClick()
        composeTestRule.waitForIdle()
        assertTrue(composeTestRule.onAllNodesWithText("Test Task").fetchSemanticsNodes().isEmpty())

        composeTestRule.onNodeWithTag("tasks_tab_upcoming").performClick()
        composeTestRule.waitForIdle()
        assertTrue(composeTestRule.onAllNodesWithText("Test Task").fetchSemanticsNodes().isEmpty())

        // Overdue tab MUST display "Test Task" with "Overdue" label
        composeTestRule.onNodeWithTag("tasks_tab_overdue").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Test Task").assertIsDisplayed()
        assertTrue(composeTestRule.onAllNodesWithText("Overdue").fetchSemanticsNodes().size >= 2)
    }

    @Test
    fun `updating legacy Tomorrow task on next day preserves original target date and recovers id creation timestamp`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val todayIso = PlannerDateHelper.getTodayIso()
            val yesterdayIso = PlannerDateHelper.addDays(todayIso, -1)
            val yesterdayCal = PlannerDateHelper.parseIsoToCalendar(yesterdayIso)!!.apply {
                set(Calendar.HOUR_OF_DAY, 15)
            }
            val yesterdayMillis = yesterdayCal.timeInMillis
            val todayMillis = System.currentTimeMillis()

            // Simulate a legacy Room row created yesterday with id = yesterdayMillis,
            // dueDate = literal "Tomorrow", and createdAt overwritten today by old code.
            db.taskDao().insertTask(
                com.example.database.TaskEntity(
                    id = yesterdayMillis.toString(),
                    userId = "default_user_id",
                    title = "Legacy Tomorrow Task",
                    description = "",
                    priority = PriorityLevel.IMPORTANT,
                    xp = 20,
                    coins = 5,
                    dueDate = "Tomorrow",
                    dueTime = "",
                    repeatType = "Once",
                    status = TaskStatus.ACTIVE,
                    createdAt = todayMillis,
                    completedAt = null,
                    progress = 0f,
                    iconName = "Work"
                )
            )

            val repo = TaskRepository(db)
            val loaded = repo.getTaskById(yesterdayMillis.toString())!!
            assertEquals(yesterdayMillis, loaded.createdAt)
            assertEquals(
                TaskDateBucket.TODAY,
                PlannerDateHelper.classifyTaskDate(loaded.date, loaded.createdAt, todayIso)
            )

            // Updating progress must normalize literal "Tomorrow" to TODAY (not push it forward to tomorrow!)
            repo.updateTask(loaded.copy(progress = 0.5f))
            val afterUpdate = repo.getTaskById(yesterdayMillis.toString())!!
            assertEquals(todayIso, afterUpdate.date)
            assertEquals(TaskDateBucket.TODAY, PlannerDateHelper.classifyTaskDate(afterUpdate.date, afterUpdate.createdAt, todayIso))
        } finally {
            db.close()
        }
    }

    @Test
    fun `completing or rescheduling an ARCHIVED_NOT_COMPLETED overdue task updates status cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = TaskRepository(db)
            val todayIso = PlannerDateHelper.getTodayIso()
            val pastIso = PlannerDateHelper.addDays(todayIso, -2)

            repo.insertTask(
                PriorityTask(
                    id = "overdue_task_1",
                    title = "Missed Task",
                    level = PriorityLevel.CRITICAL,
                    iconName = "Work",
                    date = pastIso,
                    completed = false,
                    status = TaskStatus.ARCHIVED_NOT_COMPLETED
                )
            )

            // Rescheduling to today restores ACTIVE status
            val loaded = repo.getTaskById("overdue_task_1")!!
            repo.updateTask(loaded.copy(date = todayIso))
            val rescheduled = repo.getTaskById("overdue_task_1")!!
            assertEquals(TaskStatus.ACTIVE, rescheduled.status)
            assertEquals(todayIso, rescheduled.date)

            // Completing an ARCHIVED_NOT_COMPLETED task marks it COMPLETED
            repo.updateTask(rescheduled.copy(date = pastIso, status = TaskStatus.ARCHIVED_NOT_COMPLETED, completed = false))
            val overdueAgain = repo.getTaskById("overdue_task_1")!!
            assertEquals(TaskStatus.ARCHIVED_NOT_COMPLETED, overdueAgain.status)

            repo.updateTask(overdueAgain.copy(completed = true, progress = 1f))
            val completedTask = repo.getTaskById("overdue_task_1")!!
            assertEquals(TaskStatus.COMPLETED, completedTask.status)
            assertTrue(completedTask.completed)
        } finally {
            db.close()
        }
    }
}
