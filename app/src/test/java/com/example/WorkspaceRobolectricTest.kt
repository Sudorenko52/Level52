package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.database.AccountEntity
import com.example.database.AppDatabase
import com.example.database.TaskRepository
import com.example.database.VaultNoteEntity
import com.example.database.VaultRepository
import com.example.database.WealthTransactionEntity
import com.example.database.WorkspaceGoalEntity
import com.example.database.WorkspaceIdeaEntity
import com.example.database.WorkspaceProjectEntity
import com.example.database.WorkspaceRepository
import com.example.database.WorkspaceResourceEntity
import com.example.features.workspace.WorkspaceScreen
import com.example.navigation.Routes
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodels.ProgressStreamItem
import com.example.viewmodels.WorkspaceCalendarEvent
import com.example.viewmodels.WorkspaceCalendarSource
import com.example.viewmodels.WorkspaceFinanceSummary
import com.example.viewmodels.WorkspaceProjectSummary
import com.example.viewmodels.WorkspaceUiState
import com.example.viewmodels.WorkspaceViewModel
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class WorkspaceRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `unified room persistence links single Tasks and Vault Notes to Workspace Projects without duplication`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val workspaceRepo = WorkspaceRepository(db)
            val taskRepo = TaskRepository(db)
            val vaultRepo = VaultRepository(db.vaultDao())

            val project = WorkspaceProjectEntity(
                id = "proj_levelup",
                title = "LevelUP",
                subtitle = "App / Development",
                category = "App / Development",
                status = "ACTIVE",
                priority = "CRITICAL"
            )
            workspaceRepo.insertProject(project)

            val task1 = PriorityTask(
                id = "t_ws_1",
                title = "Update Skills Map",
                level = PriorityLevel.IMPORTANT,
                iconName = "Code",
                completed = true,
                status = TaskStatus.COMPLETED,
                projectId = project.id
            )
            val task2 = PriorityTask(
                id = "t_ws_2",
                title = "Ship Workspace Portal",
                level = PriorityLevel.CRITICAL,
                iconName = "Work",
                completed = false,
                projectId = project.id
            )
            taskRepo.insertTask(task1)
            taskRepo.insertTask(task2)

            val now = System.currentTimeMillis()
            vaultRepo.insertNote(
                VaultNoteEntity(
                    id = 1L,
                    title = "Workspace Spec",
                    content = "Single data system -> many views",
                    category = "Ideas",
                    isPinned = false,
                    createdAt = now,
                    updatedAt = now,
                    projectId = project.id
                )
            )

            // Same single Task & Note records exist in core tables AND resolve by projectId
            val allTasks = taskRepo.allTasksFlow.first()
            val allNotes = vaultRepo.getAllNotesFlow().first()
            assertEquals(2, allTasks.count { it.projectId == project.id })
            assertEquals(1, allNotes.count { it.projectId == project.id })

            // Deleting project preserves user's Tasks & Notes and simply unlinks projectId
            workspaceRepo.deleteProject(project.id)
            val tasksAfterDelete = taskRepo.allTasksFlow.first()
            val notesAfterDelete = vaultRepo.getAllNotesFlow().first()
            assertEquals(2, tasksAfterDelete.size)
            assertEquals(1, notesAfterDelete.size)
            assertTrue(tasksAfterDelete.all { it.projectId == null })
            assertNull(notesAfterDelete.first().projectId)
        } finally {
            db.close()
        }
    }

    @Test
    fun `workspaceViewModel aggregates live Tasks, Notes, Goals, Wealth and Calendar into unified uiState`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = AppDatabase.getDatabase(app)
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            db.clearProgressData()
            app.getSharedPreferences("workspace_prefs", Context.MODE_PRIVATE).edit().clear().commit()

            val wsDao = db.workspaceDao()
            val taskRepo = TaskRepository(db)
            val vaultRepo = VaultRepository(db.vaultDao())
            val wealthDao = db.wealthDao()

        wsDao.insertProject(
            WorkspaceProjectEntity(
                id = "proj_1",
                title = "Charging Stations",
                subtitle = "Business / Sales",
                category = "Business / Sales",
                status = "ACTIVE",
                priority = "HIGH",
                deadline = "2026-12-20"
            )
        )
        wsDao.insertGoal(
            WorkspaceGoalEntity(
                id = "goal_1",
                title = "Sell 10 charging stations",
                projectId = "proj_1",
                progressPercent = 50,
                deadline = "2026-12-10"
            )
        )
        wsDao.insertIdea(
            WorkspaceIdeaEntity(
                id = "idea_1",
                title = "Fleet QR Sticker",
                projectId = "proj_1",
                status = "NEW"
            )
        )
        taskRepo.insertTask(
            PriorityTask(
                id = "t_1",
                title = "Check supplier",
                level = PriorityLevel.IMPORTANT,
                iconName = "Work",
                completed = true,
                status = TaskStatus.COMPLETED,
                date = "Today",
                projectId = "proj_1"
            )
        )
        val now = System.currentTimeMillis()
        vaultRepo.insertNote(
            VaultNoteEntity(
                id = 10L,
                title = "Supplier terms",
                content = "Net 30",
                category = "Finance",
                isPinned = false,
                createdAt = now,
                updatedAt = now,
                projectId = "proj_1"
            )
        )
        wealthDao.insertAccount(
            AccountEntity(
                id = "acc_1",
                name = "Main Card",
                type = "BANK",
                currency = "₴",
                balance = 45000.0,
                initialBalance = 45000.0
            )
        )
            wealthDao.insertTransaction(
                WealthTransactionEntity(
                    id = "tx_1",
                    accountId = "acc_1",
                    amount = 12000.0,
                    type = "INCOME",
                    category = "Sales",
                    date = now,
                    note = "Initial deposit"
                )
            )
        }

        val vm = WorkspaceViewModel(app)
        var state = vm.uiState.value
        val deadlineMs = System.currentTimeMillis() + 5000L
        while (System.currentTimeMillis() < deadlineMs) {
            org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
            state = vm.uiState.value
            if (state.projectSummaries.isNotEmpty() && state.financeSummary.accountsCount > 0) break
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                delay(25)
            }
        }

        val summary = state.projectSummaries.find { it.project.id == "proj_1" }
        assertNotNull(summary)
        assertEquals(1, summary!!.linkedTasksCount)
        assertEquals(1, summary.completedTasksCount)
        assertEquals(1, summary.linkedNotesCount)
        assertEquals(1, summary.linkedGoalsCount)
        assertEquals(1, summary.linkedIdeasCount)
        // Auto-computed progress = avg(100% task, 50% goal) = 75%
        assertEquals(75, summary.progressPercent)

        // Finance summary reflects live Wealth DB (read-only mirror)
        assertEquals(1, state.financeSummary.accountsCount)
        assertEquals(45000.0, state.financeSummary.netWorthUah, 0.01)
        assertEquals(12000.0, state.financeSummary.monthIncomeUah, 0.01)

        // Calendar aggregates task + project deadline + goal deadline
        assertTrue(state.calendarEvents.any { it.source == WorkspaceCalendarSource.TASK && it.title == "Check supplier" })
        assertTrue(state.calendarEvents.any { it.source == WorkspaceCalendarSource.PROJECT_DEADLINE })
        assertTrue(state.calendarEvents.any { it.source == WorkspaceCalendarSource.GOAL_DEADLINE })

        // Backup JSON includes project + linked counts
        val backupJson = vm.exportWorkspaceJson()
        assertTrue(backupJson.contains("Charging Stations"))
        assertTrue(backupJson.contains("\"linkedTaskCount\": 1"))
        assertTrue(backupJson.contains("\"linkedNoteCount\": 1"))
    }

    @Test
    fun `shouldShowGlobalBottomBar hides bottom bar in Workspace and returns on Home and Tasks`() {
        assertFalse(shouldShowGlobalBottomBar(true, Routes.HOME, "workspace"))
        assertFalse(shouldShowGlobalBottomBar(true, Routes.HOME, "project_tasks"))
        assertFalse(shouldShowGlobalBottomBar(true, Routes.HOME, "project_vault"))
        assertTrue(shouldShowGlobalBottomBar(true, Routes.HOME, null))
        assertTrue(shouldShowGlobalBottomBar(true, Routes.TASKS, null))
    }

    @Test
    fun `workspace overview and project detail screenshots render cleanly`() {
        val sampleProjects = listOf(
            WorkspaceProjectSummary(
                project = WorkspaceProjectEntity(
                    id = "p_levelup",
                    title = "LevelUP",
                    subtitle = "App / Development",
                    category = "App / Development",
                    description = "RPG personal growth platform & Workspace integration.",
                    status = "ACTIVE",
                    priority = "CRITICAL",
                    deadline = "2026-12-31",
                    owner = "Nazar",
                    tagsCsv = "Android, Compose, RPG",
                    iconName = "rocket",
                    colorHex = 0xFFA855F7L
                ),
                progressPercent = 72,
                linkedTasksCount = 5,
                completedTasksCount = 3,
                linkedNotesCount = 3,
                linkedGoalsCount = 2,
                completedGoalsCount = 1,
                linkedIdeasCount = 4,
                linkedResourcesCount = 2,
                progressStreams = listOf(
                    ProgressStreamItem("Development", 80),
                    ProgressStreamItem("Design / UI", 90),
                    ProgressStreamItem("Features", 70),
                    ProgressStreamItem("Testing", 50)
                ),
                tags = listOf("Android", "Compose", "RPG"),
                collaborators = listOf("Nazar", "Alex")
            ),
            WorkspaceProjectSummary(
                project = WorkspaceProjectEntity(
                    id = "p_stations",
                    title = "Charging Stations",
                    subtitle = "Business / Sales",
                    category = "Business / Sales",
                    status = "ACTIVE",
                    priority = "HIGH",
                    iconName = "bolt",
                    colorHex = 0xFFA3E635L
                ),
                progressPercent = 58,
                linkedTasksCount = 3,
                completedTasksCount = 2,
                linkedNotesCount = 2,
                linkedGoalsCount = 1,
                completedGoalsCount = 0,
                linkedIdeasCount = 2,
                linkedResourcesCount = 1,
                progressStreams = listOf(
                    ProgressStreamItem("Development", 60),
                    ProgressStreamItem("Design / UI", 50),
                    ProgressStreamItem("Features", 60),
                    ProgressStreamItem("Testing", 60)
                ),
                tags = listOf("B2B"),
                collaborators = emptyList()
            ),
            WorkspaceProjectSummary(
                project = WorkspaceProjectEntity(
                    id = "p_3d",
                    title = "3D Printing",
                    subtitle = "Products / Production",
                    category = "Products / Production",
                    status = "ACTIVE",
                    priority = "MEDIUM",
                    iconName = "cube",
                    colorHex = 0xFF38BDF8L
                ),
                progressPercent = 46,
                linkedTasksCount = 4,
                completedTasksCount = 1,
                linkedNotesCount = 1,
                linkedGoalsCount = 1,
                completedGoalsCount = 0,
                linkedIdeasCount = 1,
                linkedResourcesCount = 0,
                progressStreams = listOf(ProgressStreamItem("Development", 46)),
                tags = emptyList(),
                collaborators = emptyList()
            ),
            WorkspaceProjectSummary(
                project = WorkspaceProjectEntity(
                    id = "p_code",
                    title = "Programming",
                    subtitle = "Learning / Projects",
                    category = "Learning / Projects",
                    status = "ACTIVE",
                    priority = "MEDIUM",
                    iconName = "code",
                    colorHex = 0xFF22C55EL
                ),
                progressPercent = 64,
                linkedTasksCount = 2,
                completedTasksCount = 1,
                linkedNotesCount = 4,
                linkedGoalsCount = 1,
                completedGoalsCount = 0,
                linkedIdeasCount = 1,
                linkedResourcesCount = 3,
                progressStreams = listOf(ProgressStreamItem("Development", 64)),
                tags = emptyList(),
                collaborators = emptyList()
            )
        )

        val sampleTasks = listOf(
            PriorityTask("wt1", "Update Skills Map", PriorityLevel.IMPORTANT, "Code", completed = true, date = "Today", projectId = "p_levelup"),
            PriorityTask("wt2", "Check supplier", PriorityLevel.NORMAL, "Work", completed = false, date = "Today", projectId = "p_stations"),
            PriorityTask("wt3", "Print new 3D model", PriorityLevel.NORMAL, "Work", completed = false, date = "Tomorrow", projectId = "p_3d"),
            PriorityTask("wt4", "Plan next sprint", PriorityLevel.CRITICAL, "Work", completed = false, date = "Today", projectId = "p_levelup")
        )

        val sampleGoals = listOf(
            WorkspaceGoalEntity("wg1", "Release LevelUP v1.0", projectId = "p_levelup", progressPercent = 72),
            WorkspaceGoalEntity("wg2", "Sell 10 charging stations", projectId = "p_stations", progressPercent = 50),
            WorkspaceGoalEntity("wg3", "Create 5 new 3D models", projectId = "p_3d", progressPercent = 40)
        )

        val now = System.currentTimeMillis()
        val sampleUiState = WorkspaceUiState(
            projectSummaries = sampleProjects,
            goals = sampleGoals,
            ideas = listOf(
                WorkspaceIdeaEntity("wi1", "Offline Sync Widget", "Instant task capture widget", "Feature", "IN_PROGRESS", "p_levelup")
            ),
            resources = listOf(
                WorkspaceResourceEntity("wr1", "LevelUP UI Spec", "Design tokens & layout system", "https://figma.com/levelup", "DESIGN", "p_levelup")
            ),
            allTasks = sampleTasks,
            thisWeekTasks = sampleTasks,
            allNotes = listOf(
                VaultNoteEntity(
                    id = 1L,
                    title = "Architecture Notes",
                    content = "Unified DB design",
                    category = "Work",
                    isPinned = false,
                    createdAt = now,
                    updatedAt = now,
                    projectId = "p_levelup"
                )
            ),
            calendarEvents = listOf(
                WorkspaceCalendarEvent("ce1", "Update Skills Map", "2026-11-17", "10:00", WorkspaceCalendarSource.TASK, "p_levelup", "LevelUP", true, taskRef = sampleTasks.first())
            ),
            financeSummary = WorkspaceFinanceSummary(
                netWorthUah = 148500.0,
                monthIncomeUah = 42000.0,
                monthExpensesUah = 18500.0,
                financialRank = "B",
                accountsCount = 3
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                WorkspaceScreen(
                    uiState = sampleUiState,
                    onBack = {},
                    onOpenAllTasks = {},
                    onOpenProjectTasks = {},
                    onOpenProjectNotes = {},
                    onOpenWealth = {},
                    onToggleTask = {},
                    onOpenTaskDialog = { _, _ -> },
                    onSaveNewNote = { _, _, _, _ -> },
                    onCreateProject = { _, _, _, _, _, _, _, _, _, _, _, _ -> },
                    onUpdateProject = {},
                    onDeleteProject = {},
                    onUpdateProjectStreamProgress = { _, _, _ -> },
                    onUpdateProjectCollaborators = { _, _ -> },
                    onCreateGoal = { _, _, _, _, _ -> },
                    onUpdateGoal = {},
                    onToggleGoalCompleted = {},
                    onDeleteGoal = {},
                    onCreateIdea = { _, _, _, _, _ -> },
                    onUpdateIdea = {},
                    onDeleteIdea = {},
                    onCreateResource = { _, _, _, _, _ -> },
                    onUpdateResource = {},
                    onDeleteResource = {},
                    onUpdateSearchQuery = {},
                    onUpdateSettings = {},
                    onExportBackupJson = { "{}" },
                    onTriggerManualSync = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("overview_this_week_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("overview_quick_capture_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("overview_goals_card").assertExists()
        composeTestRule.onNodeWithTag("overview_finance_summary_card").assertExists()

        composeTestRule.onRoot().captureRoboImage("build/outputs/roborazzi/workspace_overview.png")

        composeTestRule.onNodeWithTag("overview_finance_summary_card").performScrollTo().assertIsDisplayed()

        // Scroll back to LevelUP project card and open Project Detail
        composeTestRule.onNodeWithTag("workspace_active_project_p_levelup").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("project_open_tasks_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("project_open_notes_btn").assertIsDisplayed()
        composeTestRule.onNodeWithText("Project Progress").assertExists()

        composeTestRule.onRoot().captureRoboImage("build/outputs/roborazzi/workspace_project_detail.png")
    }

    @Test
    fun `home screen places Workspace W icon in top header and removes content Workspace card`() {
        var workspaceClicked = false
        val stats = UserStats(
            name = "Hunter",
            level = 12,
            xp = 450,
            maxXp = 1000,
            coins = 2500
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                HomeScreenContent(
                    userStats = stats,
                    mainQuest = MainQuest(
                        id = "mq_1",
                        title = "Ship LevelUP Workspace",
                        description = "Complete today's sprint",
                        progress = 0.67f,
                        xpReward = 150,
                        coinReward = 80
                    ),
                    priorities = listOf(
                        PriorityTask("p1", "Finish UI polish", PriorityLevel.IMPORTANT, "Code", completed = false)
                    ),
                    habits = listOf(
                        Habit(
                            id = "h1",
                            title = "Deep Work",
                            iconName = "Meditate",
                            colorHex = 0xFF8D6EFDL,
                            currentValue = 60f,
                            maxValue = 60f,
                            unit = "m",
                            subtitle = "Done",
                            completed = true
                        )
                    ),
                    todayXpEarned = 120,
                    todayCoinsEarned = 60,
                    completedCount = 2,
                    totalCount = 4,
                    progressPercent = 50,
                    isDeleteMode = false,
                    hasPlayedEntranceAnimation = true,
                    onPriorityToggle = {},
                    onHabitClick = {},
                    onDeletePriority = {},
                    onToggleDeleteMode = {},
                    onClaimQuest = {},
                    onAddHabitClick = {},
                    onEditMainQuestClick = {},
                    onProfileClick = {},
                    onCoinsClick = {},
                    onWorkspaceClick = { workspaceClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("home_workspace_button").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Open Workspace").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Search").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("Notifications").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_workspace_entry_card").assertDoesNotExist()
        composeTestRule.onNodeWithText("Your personal command center").assertDoesNotExist()

        composeTestRule.onRoot().captureRoboImage("build/outputs/roborazzi/home_workspace_header.png")

        composeTestRule.onNodeWithTag("home_workspace_button").performClick()
        assertTrue(workspaceClicked)
    }
}
