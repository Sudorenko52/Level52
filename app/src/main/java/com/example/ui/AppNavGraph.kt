package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.draw.shadow
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viewmodels.RewardViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import com.example.shared.components.bottomsheet.RewardHubBottomSheet
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.navigation.Routes
import com.example.navigation.NavigationActions
import com.example.navigation.BottomBar
import com.example.shared.components.dialogs.TaskDialog
import com.example.shared.components.dialogs.HabitDialog
import com.example.ui.theme.MyApplicationTheme
import com.example.features.profile.ProfileScreenContent
import kotlinx.coroutines.delay

@Composable
fun AppNavGraph() {
    val homeViewModel: HomeViewModel = viewModel()
    val taskViewModel: TaskViewModel = viewModel()
    val habitViewModel: HabitViewModel = viewModel()
    val questViewModel: QuestViewModel = viewModel()
    val progressViewModel: ProgressViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()
    val rewardViewModel: RewardViewModel = viewModel()
    val characterViewModel: com.example.viewmodels.CharacterViewModel = viewModel()
    val wealthViewModel: com.example.WealthViewModel = viewModel()
    val vaultViewModel: com.example.viewmodels.VaultViewModel = viewModel()
    val plannerViewModel: com.example.viewmodels.PlannerViewModel = viewModel()
    val workspaceViewModel: com.example.viewmodels.WorkspaceViewModel = viewModel()
    val challengeViewModel: com.example.viewmodels.ChallengeViewModel = viewModel()

    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val taskState by taskViewModel.uiState.collectAsStateWithLifecycle()
    val habitState by habitViewModel.uiState.collectAsStateWithLifecycle()
    val questState by questViewModel.uiState.collectAsStateWithLifecycle()
    val progressState by progressViewModel.uiState.collectAsStateWithLifecycle()
    val userState by userViewModel.uiState.collectAsStateWithLifecycle()
    val plannerState by plannerViewModel.uiState.collectAsStateWithLifecycle()
    val workspaceState by workspaceViewModel.uiState.collectAsStateWithLifecycle()
    val challengeState by challengeViewModel.uiState.collectAsStateWithLifecycle()
    val characterAttributes by characterViewModel.attributes.collectAsStateWithLifecycle()
    val characterLevelUpMessage by characterViewModel.levelUpMessage.collectAsStateWithLifecycle()
    val hasPlayedEntranceAnimation by homeViewModel.hasPlayedEntranceAnimation.collectAsStateWithLifecycle()
    val settings by userViewModel.settingsFlow.collectAsStateWithLifecycle()
    val wealthState by wealthViewModel.uiState.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    val focusSessionManager = remember { com.example.services.FocusSessionManager.getInstance(context) }
    val activeSessionState by focusSessionManager.activeSession.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        com.example.services.challenges.ChallengeEngine.getInstance(context).startListeningToEventBus()
        challengeViewModel.recalculateAll()
    }

    val characterManager = remember { com.example.services.CharacterManager.getInstance(context) }
    val rewardSummary by characterManager.rewardSummary.collectAsStateWithLifecycle()
    val questCompletionSummary by characterManager.questCompletionSummary.collectAsStateWithLifecycle()

    val userStats = homeState.userStats
    val mainQuest = homeState.mainQuest
    val priorities = taskState.priorities
    val habits = habitState.habits
    val quests = questState.quests
    val todayXpEarned = homeState.todayXpEarned
    val todayCoinsEarned = homeState.todayCoinsEarned

    var showTaskDialog by remember { mutableStateOf(false) }
    var showCreateMenu by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val fabScale = remember { Animatable(1f) }
    val fabGlowAlpha = remember { Animatable(0f) }
    var showMainQuestDialog by remember { mutableStateOf(false) }
    var showRewardHub by remember { mutableStateOf(false) }
    var showModulesMenu by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<PriorityTask?>(null) }
    var showAddHabitDialog by remember { mutableStateOf(false) }
    var isDeleteMode by remember { mutableStateOf(false) }

    var currentSubScreen by remember { mutableStateOf<String?>(null) }
    var selectedAttributeForDetail by remember { mutableStateOf<com.example.models.AttributeType?>(null) }
    var habitToEditId by remember { mutableStateOf<String?>(null) }
    var selectedQuestId by remember { mutableStateOf<String?>(null) }
    var habitReturnSubScreen by remember { mutableStateOf<String?>(null) }
    var questReturnSubScreen by remember { mutableStateOf<String?>(null) }
    var attributeReturnSubScreen by remember { mutableStateOf<String?>("profile") }

    var workspaceSelectedProjectId by remember { mutableStateOf<String?>(null) }
    var projectFilterIdForSubScreen by remember { mutableStateOf<String?>(null) }
    var taskDialogDefaultProjectId by remember { mutableStateOf<String?>(null) }
    var pendingTaskProjectId by remember { mutableStateOf<String?>(null) }
    var wealthReturnSubScreen by remember { mutableStateOf<String?>(null) }
    var vaultReturnSubScreen by remember { mutableStateOf<String?>(null) }
    var tasksReturnSubScreen by remember { mutableStateOf<String?>(null) }
    var challengeReturnSubScreen by remember { mutableStateOf<String?>(null) }

    var showLevelUpOverlay by remember { mutableStateOf(false) }
    var levelUpToDisplay by remember { mutableStateOf(1) }

    val levelTitles = remember {
        mapOf(
            5 to "「Awakened」",
            10 to "「Hunter」",
            20 to "「Pathfinder」",
            35 to "「Relentless」",
            50 to "「Limit Breaker」",
            65 to "「Abyss Walker」",
            80 to "「World Ascendant」",
            100 to "「The Honoured One」"
        )
    }

    var showLevelRewardDialog by remember { mutableStateOf(false) }
    var levelRewardLevelToDisplay by remember { mutableStateOf(0) }
    var levelRewardTitleToDisplay by remember { mutableStateOf("") }

    var showEquipTitleDialog by remember { mutableStateOf(false) }
    var equipTitleToDisplay by remember { mutableStateOf("") }

    LaunchedEffect(userStats.level, userStats.lastShownLevel, questCompletionSummary) {
        val currentLvl = userStats.level
        val lastShown = userStats.lastShownLevel
        if (currentLvl > lastShown && questCompletionSummary == null) {
            levelUpToDisplay = currentLvl
            showLevelUpOverlay = true
        } else if (currentLvl <= lastShown) {
            showLevelUpOverlay = false
        }
    }

    // Store last seen values for Home Screen
    var lastSeenProgressPercent by remember { mutableStateOf<Int?>(null) }
    var lastSeenCompletedCount by remember { mutableStateOf<Int?>(null) }

    var knownTaskIds by remember { mutableStateOf(emptySet<String>()) }
    var knownQuestIds by remember { mutableStateOf(emptySet<String>()) }
    var knownHabitIds by remember { mutableStateOf(emptySet<String>()) }
    var isInitialized by remember { mutableStateOf(false) }
    val recentlyCreatedIds = remember { mutableStateListOf<String>() }

    LaunchedEffect(priorities, quests, habits) {
        val currentTaskIds = priorities.map { it.id }.toSet()
        val currentQuestIds = quests.map { it.id }.toSet()
        val currentHabitIds = habits.map { it.id }.toSet()

        if (isInitialized) {
            val newTasks = currentTaskIds - knownTaskIds
            newTasks.forEach { id ->
                val timestamp = id.toLongOrNull()
                val isRecent = timestamp != null && (System.currentTimeMillis() - timestamp < 3000L)
                if (isRecent && !recentlyCreatedIds.contains(id)) {
                    recentlyCreatedIds.add(id)
                }
            }
            val newQuests = currentQuestIds - knownQuestIds
            newQuests.forEach { id ->
                val parts = id.split("_")
                val timestamp = parts.getOrNull(1)?.toLongOrNull()
                val isRecent = timestamp != null && (System.currentTimeMillis() - timestamp < 3000L)
                if (isRecent && !recentlyCreatedIds.contains(id)) {
                    recentlyCreatedIds.add(id)
                }
            }
            val newHabits = currentHabitIds - knownHabitIds
            newHabits.forEach { id ->
                val parts = id.split("_")
                val timestamp = parts.getOrNull(1)?.toLongOrNull()
                val isRecent = timestamp != null && (System.currentTimeMillis() - timestamp < 3000L)
                if (isRecent && !recentlyCreatedIds.contains(id)) {
                    recentlyCreatedIds.add(id)
                }
            }
        } else {
            isInitialized = true
        }

        knownTaskIds = currentTaskIds
        knownQuestIds = currentQuestIds
        knownHabitIds = currentHabitIds
    }

    // Calculate dynamic stats:
    // Today's Progress = (Completed Tasks + Completed Habits + Completed Priorities) / (Total Tasks + Total Habits + Total Priorities) × 100%
    val todayIso = com.example.utils.rememberCurrentLocalDateIso()
    val todayTasksAll = remember(priorities, todayIso) {
        priorities.filter {
            it.status == com.example.TaskStatus.ACTIVE &&
            (com.example.utils.PlannerDateHelper.classifyTaskDate(it.date, it.createdAt, todayIso) == com.example.utils.TaskDateBucket.TODAY ||
                it.date.equals("Daily", ignoreCase = true))
        }
    }
    val completedPrioritiesCount = todayTasksAll.count { it.completed }
    val completedHabitsCount = habits.count { it.completed }
    val totalCompletedTasks = completedPrioritiesCount + completedHabitsCount
    val totalTasksCount = todayTasksAll.size + habits.size
    
    val todayProgressPercent = if (totalTasksCount > 0) {
        ((totalCompletedTasks.toFloat() / totalTasksCount.toFloat()) * 100).toInt().coerceIn(0, 100)
    } else {
        0
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME
    val hazeState = remember { HazeState() }

    LaunchedEffect(currentRoute, currentSubScreen, todayProgressPercent, totalCompletedTasks) {
        if (currentRoute == Routes.HOME && currentSubScreen == null) {
            delay(100)
            lastSeenProgressPercent = todayProgressPercent
            lastSeenCompletedCount = totalCompletedTasks
        }
    }

    LaunchedEffect(currentRoute) {
        if (currentSubScreen != null) {
            currentSubScreen = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp),

            floatingActionButton = {
                val isFabVisible = (hasPlayedEntranceAnimation || currentRoute != Routes.HOME) && 
                                   (currentRoute == Routes.HOME || currentRoute == Routes.TASKS) && 
                                   currentSubScreen == null
                AnimatedVisibility(
                    visible = isFabVisible,
                    enter = scaleIn(animationSpec = spring()) + fadeIn(),
                    exit = scaleOut(animationSpec = spring()) + fadeOut()
                ) {
                    FloatingActionButton(
                        onClick = {
                            coroutineScope.launch {
                                // Shrink and rebound: 100% -> 94% -> 100%
                                fabScale.animateTo(0.94f, animationSpec = tween(70, easing = FastOutSlowInEasing))
                                fabScale.animateTo(1f, animationSpec = tween(120, easing = FastOutSlowInEasing))
                            }
                            coroutineScope.launch {
                                // Dynamic neon purple glow
                                fabGlowAlpha.animateTo(0.85f, animationSpec = tween(90))
                                fabGlowAlpha.animateTo(0f, animationSpec = tween(280))
                            }
                            showCreateMenu = true
                        },
                        modifier = Modifier
                            .testTag("add_task_fab")
                            .padding(bottom = 108.dp, end = 8.dp)
                            .graphicsLayer {
                                scaleX = fabScale.value
                                scaleY = fabScale.value
                            },
                        shape = CircleShape,
                        containerColor = Color.Transparent,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .shadow(
                                    elevation = (12 * fabGlowAlpha.value).dp,
                                    shape = CircleShape,
                                    spotColor = Color(0xFF8D6EFD),
                                    ambientColor = Color(0xFF8D6EFD)
                                )
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF8D6EFD), Color(0xFF00F0FF))
                                    ),
                                    shape = CircleShape
                                )
                                .border(
                                    width = (2 * fabGlowAlpha.value).dp,
                                    color = Color(0xFF8D6EFD).copy(alpha = fabGlowAlpha.value),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Task",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF090A0F))
                    .haze(state = hazeState)
            ) {
                if (currentSubScreen != null) {
                    androidx.activity.compose.BackHandler {
                        if (currentSubScreen == "attribute_detail") {
                            currentSubScreen = attributeReturnSubScreen ?: "profile"
                        } else if (currentSubScreen == "edit_habit" || currentSubScreen == "add_habit") {
                            val target = habitReturnSubScreen ?: "habits"
                            habitReturnSubScreen = null
                            currentSubScreen = target
                        } else if (currentSubScreen == "edit_quest") {
                            currentSubScreen = "quest_details"
                        } else if (currentSubScreen == "quest_details") {
                            val target = questReturnSubScreen
                            questReturnSubScreen = null
                            currentSubScreen = target
                        } else if (currentSubScreen == "project_tasks") {
                            val target = tasksReturnSubScreen ?: "workspace"
                            tasksReturnSubScreen = null
                            projectFilterIdForSubScreen = null
                            currentSubScreen = target
                        } else if (currentSubScreen == "project_vault") {
                            val target = vaultReturnSubScreen ?: "workspace"
                            vaultReturnSubScreen = null
                            vaultViewModel.setProjectFilter(null)
                            projectFilterIdForSubScreen = null
                            currentSubScreen = target
                        } else if (currentSubScreen == "wealth") {
                            val target = wealthReturnSubScreen
                            wealthReturnSubScreen = null
                            currentSubScreen = target
                        } else if (currentSubScreen == "challenge_detail") {
                            challengeViewModel.closeChallengeDetail()
                            val target = challengeReturnSubScreen ?: "challenges"
                            challengeReturnSubScreen = null
                            currentSubScreen = target
                        } else if (currentSubScreen == "challenges" || currentSubScreen == "workspace" || currentSubScreen == "habits" || currentSubScreen == "focus_config" || currentSubScreen == "focus_session" || currentSubScreen == "character" || currentSubScreen == "create_quest" || currentSubScreen == "today_progress" || currentSubScreen == "streaks" || currentSubScreen == "profile") {
                            currentSubScreen = null
                        }
                    }
                }

                if (currentSubScreen == "character" || currentSubScreen == "profile") {
                    val skillsList by userViewModel.skills.collectAsState()
                    val skillHistoryMap by userViewModel.skillTrainingHistory.collectAsState()
                    ProfileScreenContent(
                        userStats = userStats,
                        settings = settings,
                        attributes = characterAttributes,
                        overallPower = characterViewModel.overallPower,
                        skills = skillsList,
                        skillTrainingHistory = skillHistoryMap,
                        onUpdateSettings = { userViewModel.updateSettings(it) },
                        onUpdateAvatar = { userViewModel.updateAvatar(it) },
                        onUpdateCustomAvatar = { userViewModel.updateCustomAvatar(it) },
                        onUpdateTitle = { userViewModel.updateSelectedTitle(it) },
                        onUpdateName = { userViewModel.updateProfileName(it) },
                        onTrainSkill = { id, mins, xp, notes -> userViewModel.trainSkill(id, mins, xp, notes) },
                        onAddSkill = { nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, cats ->
                            userViewModel.addCustomSkill(nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, cats)
                        },
                        onAddSkillWithParent = { nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, cats, parentId ->
                            userViewModel.addCustomSkill(nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, cats, parentId)
                        },
                        onUpdateSkill = { id, name, desc, emoji, colorHex, cats ->
                            userViewModel.updateSkill(id, name, desc, emoji, colorHex, cats)
                        },
                        onDeleteSkill = { id -> userViewModel.deleteSkill(id) },
                        onClaimBadge = { badgeId -> userViewModel.claimBadge(badgeId) },
                        completedTasksCount = priorities.count { it.completed },
                        hasCompletedMainQuest = mainQuest?.status == QuestStatus.COMPLETED || quests.any { it.status == QuestStatus.COMPLETED },
                        onCharacterClick = { /* Stays in Profile 2.0 without jumping to Character */ },
                        onAttributeClick = { attrType ->
                            selectedAttributeForDetail = attrType
                            attributeReturnSubScreen = "profile"
                            currentSubScreen = "attribute_detail"
                        },
                        onBack = { currentSubScreen = null },
                        onResetAll = {
                            homeViewModel.resetAll()
                            taskViewModel.resetAll()
                            habitViewModel.resetAll()
                            questViewModel.resetAll()
                            progressViewModel.resetAll()
                            userViewModel.resetAll()
                            rewardViewModel.resetRewards()
                            characterViewModel.resetAll()
                            wealthViewModel.resetAll()
                            focusSessionManager.forceReset()
                            currentSubScreen = null
                        }
                    )
                } else if (currentSubScreen == "attribute_detail" && selectedAttributeForDetail != null) {
                    val attrType = selectedAttributeForDetail!!
                    val attrState = characterAttributes[attrType] ?: com.example.models.CharacterAttributeState(attrType)
                    com.example.features.character.AttributeDetailScreen(
                        state = attrState,
                        onBack = {
                            currentSubScreen = attributeReturnSubScreen ?: "profile"
                        },
                        onRecordActivity = { type, pXp, sXp, name ->
                            characterViewModel.recordActivityCompleted(type, pXp, sXp, name)
                        },
                        levelUpMessage = characterLevelUpMessage,
                        onDismissLevelUp = { characterViewModel.dismissLevelUpToast() }
                    )
                } else if (currentSubScreen == "focus_config") {
                    com.example.features.focus.FocusConfigScreen(
                        onBack = { currentSubScreen = null },
                        onStartSession = { name, minutes, category ->
                            focusSessionManager.startSession(name, minutes, category)
                            currentSubScreen = "focus_session"
                        }
                    )
                } else if (currentSubScreen == "focus_session") {
                    com.example.features.focus.ActiveFocusScreen(
                        onBackToApp = { currentSubScreen = null }
                    )
                } else if (currentSubScreen == "wealth") {
                    com.example.features.wealth.WealthScreen(
                        viewModel = wealthViewModel,
                        onBack = {
                            val target = wealthReturnSubScreen
                            wealthReturnSubScreen = null
                            currentSubScreen = target
                        }
                    )
                } else if (currentSubScreen == "vault") {
                    com.example.features.vault.VaultScreen(
                        viewModel = vaultViewModel,
                        onBack = { currentSubScreen = null },
                        availableProjects = workspaceState.projectSummaries.map { it.project }
                    )
                } else if (currentSubScreen == "project_vault") {
                    val filterProj = workspaceState.projectSummaries.find { it.project.id == projectFilterIdForSubScreen }?.project
                    com.example.features.vault.VaultScreen(
                        viewModel = vaultViewModel,
                        onBack = {
                            vaultViewModel.setProjectFilter(null)
                            val target = vaultReturnSubScreen ?: "workspace"
                            vaultReturnSubScreen = null
                            projectFilterIdForSubScreen = null
                            currentSubScreen = target
                        },
                        projectFilterTitle = filterProj?.title,
                        onClearProjectFilter = {
                            vaultViewModel.setProjectFilter(null)
                            projectFilterIdForSubScreen = null
                        },
                        availableProjects = workspaceState.projectSummaries.map { it.project },
                        defaultProjectId = projectFilterIdForSubScreen
                    )
                } else if (currentSubScreen == "project_tasks") {
                    val filterProj = workspaceState.projectSummaries.find { it.project.id == projectFilterIdForSubScreen }?.project
                    TasksScreenContent(
                        priorities = priorities,
                        onTaskClick = { task ->
                            taskToEdit = task
                            taskDialogDefaultProjectId = task.projectId ?: projectFilterIdForSubScreen
                            pendingTaskProjectId = task.projectId ?: projectFilterIdForSubScreen
                            showTaskDialog = true
                        },
                        onAddTaskClick = {
                            taskToEdit = null
                            taskDialogDefaultProjectId = projectFilterIdForSubScreen
                            pendingTaskProjectId = projectFilterIdForSubScreen
                            showTaskDialog = true
                        },
                        onProgressUpdate = { id, progress ->
                            taskViewModel.updateTaskProgress(id, progress)
                        },
                        onDeleteAllTasks = {
                            taskViewModel.deleteAllTasks()
                        },
                        onDeleteCompletedTasks = {
                            taskViewModel.deleteCompletedTasks()
                        },
                        recentlyCreatedIds = recentlyCreatedIds,
                        onRemoveRecentlyCreatedId = { recentlyCreatedIds.remove(it) },
                        projectFilterId = projectFilterIdForSubScreen,
                        projectFilterTitle = filterProj?.title,
                        onClearProjectFilter = { projectFilterIdForSubScreen = null },
                        onBack = {
                            val target = tasksReturnSubScreen ?: "workspace"
                            tasksReturnSubScreen = null
                            projectFilterIdForSubScreen = null
                            currentSubScreen = target
                        }
                    )
                } else if (currentSubScreen == "workspace") {
                    com.example.features.workspace.WorkspaceScreen(
                        uiState = workspaceState,
                        initialSelectedProjectId = workspaceSelectedProjectId,
                        onSelectedProjectChanged = { workspaceSelectedProjectId = it },
                        onBack = { currentSubScreen = null },
                        onOpenAllTasks = {
                            currentSubScreen = null
                            navController.navigate(Routes.TASKS) {
                                launchSingleTop = true
                            }
                        },
                        onOpenProjectTasks = { projId ->
                            workspaceSelectedProjectId = projId
                            projectFilterIdForSubScreen = projId
                            tasksReturnSubScreen = "workspace"
                            currentSubScreen = "project_tasks"
                        },
                        onOpenProjectNotes = { projId ->
                            workspaceSelectedProjectId = projId
                            projectFilterIdForSubScreen = projId
                            vaultReturnSubScreen = "workspace"
                            vaultViewModel.setProjectFilter(projId)
                            currentSubScreen = "project_vault"
                        },
                        onOpenWealth = {
                            wealthReturnSubScreen = "workspace"
                            currentSubScreen = "wealth"
                        },
                        onToggleTask = { id ->
                            homeViewModel.togglePriority(id)
                            val isComp = priorities.find { it.id == id }?.completed == true
                            plannerViewModel.syncTaskStatus(id, !isComp)
                        },
                        onOpenTaskDialog = { task, defaultProjId ->
                            taskToEdit = task
                            taskDialogDefaultProjectId = defaultProjId
                            pendingTaskProjectId = task?.projectId ?: defaultProjId
                            showTaskDialog = true
                        },
                        onSaveNewNote = { title, content, category, projId ->
                            vaultViewModel.addNote(title, content, category, projectId = projId)
                        },
                        onCreateProject = { title, subtitle, cat, desc, status, priority, deadline, owner, tags, icon, color, manualProg ->
                            workspaceViewModel.createProject(title, subtitle, cat, desc, status, priority, deadline, owner, tags, icon, color, manualProg)
                        },
                        onUpdateProject = { workspaceViewModel.updateProject(it) },
                        onDeleteProject = { workspaceViewModel.deleteProject(it) },
                        onUpdateProjectStreamProgress = { proj, name, pct ->
                            workspaceViewModel.updateProjectStreamProgress(proj, name, pct)
                        },
                        onUpdateProjectCollaborators = { proj, list ->
                            workspaceViewModel.updateProjectCollaborators(proj, list)
                        },
                        onCreateGoal = { title, desc, projId, pct, deadline ->
                            workspaceViewModel.createGoal(title, desc, projId, pct, 100, "%", deadline)
                        },
                        onUpdateGoal = { workspaceViewModel.updateGoal(it) },
                        onToggleGoalCompleted = { workspaceViewModel.toggleGoalCompleted(it) },
                        onDeleteGoal = { workspaceViewModel.deleteGoal(it) },
                        onCreateIdea = { title, desc, cat, status, projId ->
                            workspaceViewModel.createIdea(title, desc, cat, status, projId)
                        },
                        onUpdateIdea = { workspaceViewModel.updateIdea(it) },
                        onDeleteIdea = { workspaceViewModel.deleteIdea(it) },
                        onCreateResource = { title, desc, url, cat, projId ->
                            workspaceViewModel.createResource(title, desc, url, cat, projId)
                        },
                        onUpdateResource = { workspaceViewModel.updateResource(it) },
                        onDeleteResource = { workspaceViewModel.deleteResource(it) },
                        onUpdateSearchQuery = { workspaceViewModel.updateSearchQuery(it) },
                        onUpdateSettings = { workspaceViewModel.updateSettings(it) },
                        onExportBackupJson = { workspaceViewModel.exportWorkspaceJson() },
                        onTriggerManualSync = { workspaceViewModel.triggerManualSync() }
                    )
                } else if (currentSubScreen == "nutrition") {
                    com.example.features.nutrition.NutritionScreen(
                        onBack = { currentSubScreen = null }
                    )
                } else if (currentSubScreen == "sport") {
                    com.example.features.sport.SportScreen(
                        onBack = { currentSubScreen = null }
                    )
                } else if (currentSubScreen == "medical") {
                    com.example.features.medical.MedicalScreen(
                        onBack = { currentSubScreen = null }
                    )
                } else if (currentSubScreen == "seven_sins") {
                    com.example.features.sevensins.SevenSinsScreen(
                        onBack = { currentSubScreen = null }
                    )
                } else if (currentSubScreen == "streaks") {
                    com.example.features.streaks.StreaksScreen(
                        onBack = { currentSubScreen = null },
                        availableHabits = habits,
                        availableTasks = priorities.filter { !it.completed }
                    )
                } else if (currentSubScreen == "challenges") {
                    com.example.features.challenges.ChallengesScreen(
                        uiState = challengeState,
                        onBack = { currentSubScreen = null },
                        onSelectTab = { challengeViewModel.selectTab(it) },
                        onSelectCategory = { challengeViewModel.selectCategory(it) },
                        onSelectMyFilter = { challengeViewModel.selectMyFilter(it) },
                        onSearchQueryChange = { challengeViewModel.updateSearchQuery(it) },
                        onOpenChallenge = { id ->
                            challengeReturnSubScreen = "challenges"
                            challengeViewModel.openChallengeDetail(id)
                            currentSubScreen = "challenge_detail"
                        },
                        onCreateChallenge = { title, desc, icon, cat, diff, startIso, endIso, objs, rewards, notif ->
                            challengeViewModel.createCustomChallenge(
                                title = title,
                                description = desc,
                                icon = icon,
                                category = cat,
                                difficulty = diff,
                                startDateIso = startIso,
                                endDateIso = endIso,
                                objectives = objs,
                                rewards = rewards,
                                notificationsEnabled = notif,
                                onCreated = { created ->
                                    challengeReturnSubScreen = "challenges"
                                    challengeViewModel.openChallengeDetail(created.id)
                                    currentSubScreen = "challenge_detail"
                                }
                            )
                        },
                        onRefreshProgress = { challengeViewModel.recalculateAll() }
                    )
                } else if (currentSubScreen == "challenge_detail") {
                    val detailChallenge = challengeState.selectedChallenge
                    if (detailChallenge != null) {
                        com.example.features.challenges.ChallengeDetailScreen(
                            challenge = detailChallenge,
                            activityEntries = challengeState.selectedChallengeActivity,
                            lastClaimResult = challengeState.lastClaimResult,
                            onBack = {
                                challengeViewModel.closeChallengeDetail()
                                val target = challengeReturnSubScreen ?: "challenges"
                                challengeReturnSubScreen = null
                                currentSubScreen = target
                            },
                            onJoin = {
                                challengeViewModel.joinChallenge(detailChallenge)
                            },
                            onLeave = {
                                challengeViewModel.leaveChallenge(detailChallenge.id) {
                                    challengeViewModel.closeChallengeDetail()
                                    val target = challengeReturnSubScreen ?: "challenges"
                                    challengeReturnSubScreen = null
                                    currentSubScreen = target
                                }
                            },
                            onRestart = {
                                challengeViewModel.restartChallenge(detailChallenge.id)
                            },
                            onClaimRewards = {
                                challengeViewModel.claimRewards(detailChallenge.id)
                            },
                            onUpdateManualProgress = { objId, delta ->
                                challengeViewModel.updateManualProgress(detailChallenge.id, objId, delta)
                            },
                            onToggleNotifications = { enabled ->
                                challengeViewModel.toggleNotifications(detailChallenge.id, enabled)
                            },
                            onDismissClaimResult = {
                                challengeViewModel.dismissClaimResult()
                            },
                            onRefresh = {
                                challengeViewModel.openChallengeDetail(detailChallenge.id)
                            },
                            winterArcOverview = challengeState.winterArcOverview,
                            winterArcPeriodRecords = challengeState.winterArcPeriodRecords,
                            winterArcManualCheckIns = challengeState.winterArcManualCheckIns,
                            winterArcWeeklyReviews = challengeState.winterArcWeeklyReviews,
                            winterArcWeekPeriods = challengeState.winterArcWeekPeriods,
                            socialMediaTodayUsage = challengeState.socialMediaTodayUsage,
                            selectedActivityFilter = challengeState.selectedActivityFilter,
                            weeklyReviewDraftStats = challengeState.weeklyReviewDraftStats,
                            onSelectActivityFilter = { challengeViewModel.setActivityFilter(it) },
                            onLogManualSleep = { dateIso, hours, mins ->
                                challengeViewModel.logManualSleep(dateIso, hours, mins)
                            },
                            onLogManualReading = { dateIso, mins ->
                                challengeViewModel.logManualReadingSession(dateIso, mins)
                            },
                            onLogManualCzech = { dateIso, mins ->
                                challengeViewModel.logManualCzechSession(dateIso, mins)
                            },
                            onLogManualSocialMedia = { dateIso, tt, ig ->
                                challengeViewModel.logManualSocialMedia(dateIso, tt, ig)
                            },
                            onUpdateSocialMediaLimits = { cfg ->
                                challengeViewModel.updateSocialMediaLimits(cfg)
                            },
                            onRefreshUsageStats = {
                                challengeViewModel.refreshUsageStats()
                            },
                            onOpenUsageAccessSettings = {
                                challengeViewModel.openUsageAccessSettings()
                            },
                            onSubmitManualCheckIn = { objId, title, dateIso, status, note, isPriv ->
                                challengeViewModel.submitManualCheckIn(
                                    challengeId = detailChallenge.id,
                                    objectiveId = objId,
                                    ruleTitle = title,
                                    localDate = dateIso,
                                    status = status,
                                    note = note,
                                    isPrivate = isPriv
                                )
                            },
                            onLoadWeeklyReviewStats = { week ->
                                challengeViewModel.loadWeeklyReviewStats(detailChallenge, week)
                            },
                            onSaveWeeklyReview = { week, well, fail, best, improve, goals, onDone ->
                                challengeViewModel.saveWeeklyReview(
                                    challenge = detailChallenge,
                                    weekPeriod = week,
                                    wentWell = well,
                                    failedAndWhy = fail,
                                    bestAchievement = best,
                                    shouldImprove = improve,
                                    nextWeekGoals = goals,
                                    onSaved = onDone
                                )
                            }
                        )
                    } else {
                        LaunchedEffect(Unit) {
                            currentSubScreen = challengeReturnSubScreen ?: "challenges"
                            challengeReturnSubScreen = null
                        }
                    }
                } else {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier.fillMaxSize()
                    ) {
                    composable(Routes.HOME) {
                        when (currentSubScreen) {
                            "habits" -> {
                                HabitsManagerScreen(
                                    habits = habits,
                                    onBack = { currentSubScreen = null },
                                    onAddHabit = { currentSubScreen = "add_habit" },
                                    onEditHabit = { id ->
                                        habitToEditId = id
                                        currentSubScreen = "edit_habit"
                                    },
                                    onToggleHabit = { id, completed ->
                                        habitViewModel.toggleHabitCompletion(id, completed)
                                        plannerViewModel.syncHabitStatus(id, completed)
                                    },
                                    onMoveUp = { habitViewModel.moveHabitUp(it) },
                                    onMoveDown = { habitViewModel.moveHabitDown(it) }
                                )
                            }
                            "add_habit" -> {
                                AddHabitScreen(
                                    onBack = { currentSubScreen = "habits" },
                                    onConfirm = { title, icon, color, goal, unit, step, desc, repeat, xp, coins, penalty, tags, attr, reminderTime ->
                                        habitViewModel.addHabit(title, icon, color, goal, unit, step, desc, repeat, xp, coins, penalty, tags, attr, reminderTime)
                                        currentSubScreen = "habits"
                                    }
                                )
                            }
                            "edit_habit" -> {
                                val habit = habits.find { it.id == habitToEditId }
                                if (habit != null) {
                                    EditHabitScreen(
                                        habit = habit,
                                        onBack = {
                                            val target = habitReturnSubScreen ?: "habits"
                                            habitReturnSubScreen = null
                                            currentSubScreen = target
                                        },
                                        onConfirm = { title, icon, color, currentValue, goal, unit, step, desc, repeat, xp, coins, penalty, tags, completed, attr, reminderTime ->
                                            habitViewModel.updateHabit(habit.id, title, icon, color, currentValue, goal, unit, step, desc, repeat, xp, coins, penalty, tags, completed, attr, reminderTime)
                                            val target = habitReturnSubScreen ?: "habits"
                                            habitReturnSubScreen = null
                                            currentSubScreen = target
                                        },
                                        onDelete = {
                                            habitViewModel.deleteHabit(habit.id)
                                            val target = habitReturnSubScreen ?: "habits"
                                            habitReturnSubScreen = null
                                            currentSubScreen = target
                                        }
                                    )
                                } else {
                                    val target = habitReturnSubScreen ?: "habits"
                                    habitReturnSubScreen = null
                                    currentSubScreen = target
                                }
                            }
                            "quest_details" -> {
                                val quest = questState.quests.find { it.id == selectedQuestId }
                                if (quest != null) {
                                    QuestDetailsScreen(
                                        quest = quest,
                                        onBack = {
                                            val target = questReturnSubScreen
                                            questReturnSubScreen = null
                                            currentSubScreen = target
                                        },
                                        onEdit = { currentSubScreen = "edit_quest" },
                                        onDelete = {
                                            questViewModel.deleteQuest(quest.id)
                                            val target = questReturnSubScreen
                                            questReturnSubScreen = null
                                            currentSubScreen = target
                                        },
                                        onComplete = {
                                            questViewModel.completeManualQuest(quest.id)
                                        }
                                    )
                                } else {
                                    LaunchedEffect(Unit) {
                                        val target = questReturnSubScreen
                                        questReturnSubScreen = null
                                        currentSubScreen = target
                                    }
                                }
                            }
                            "edit_quest" -> {
                                val quest = questState.quests.find { it.id == selectedQuestId }
                                if (quest != null) {
                                    QuestCreatorScreen(
                                        quest = quest,
                                        onBack = { onBackTarget: String ->
                                            if (onBackTarget == "delete") {
                                                questViewModel.deleteQuest(quest.id)
                                                val target = questReturnSubScreen
                                                questReturnSubScreen = null
                                                currentSubScreen = target
                                            } else {
                                                currentSubScreen = "quest_details"
                                            }
                                        },
                                        onConfirm = { title: String, type: QuestType, desc: String, target: Float, current: Float, xp: Int, coins: Int, chest: RewardChest, targetType: String, tags: List<String>, duration: String, characteristic: String?, targetDate: String?, progressType: String, unit: String?, streakResetMode: String ->
                                            questViewModel.updateQuest(
                                                id = quest.id,
                                                title = title,
                                                type = type,
                                                description = desc,
                                                targetValue = target,
                                                currentValue = current,
                                                xpReward = xp,
                                                coinReward = coins,
                                                chest = chest,
                                                status = quest.status,
                                                targetType = targetType,
                                                tags = tags,
                                                durationText = duration,
                                                characteristic = characteristic,
                                                targetDate = targetDate,
                                                progressType = progressType,
                                                unit = unit,
                                                streakResetMode = streakResetMode
                                            )
                                            currentSubScreen = "quest_details"
                                        },
                                        onComplete = {
                                            questViewModel.completeManualQuest(quest.id)
                                        }
                                    )
                                } else {
                                    LaunchedEffect(Unit) {
                                        val target = questReturnSubScreen
                                        questReturnSubScreen = null
                                        currentSubScreen = target
                                    }
                                }
                            }
                            "today_progress" -> {
                                com.example.features.home.TodayProgressScreen(
                                    priorities = priorities,
                                    habits = habits,
                                    mainQuest = mainQuest,
                                    quests = quests,
                                    onBack = { currentSubScreen = null },
                                    onOpenTask = { task ->
                                        taskToEdit = task
                                        showTaskDialog = true
                                    },
                                    onOpenHabit = { habit ->
                                        habitToEditId = habit.id
                                        habitReturnSubScreen = "today_progress"
                                        currentSubScreen = "edit_habit"
                                    },
                                    onOpenQuest = { questId ->
                                        selectedQuestId = questId
                                        questReturnSubScreen = "today_progress"
                                        currentSubScreen = "quest_details"
                                    },
                                    onToggleTask = { id ->
                                        homeViewModel.togglePriority(id)
                                        val isComp = priorities.find { it.id == id }?.completed == true
                                        plannerViewModel.syncTaskStatus(id, !isComp)
                                    },
                                    onToggleHabit = { id, completed ->
                                        habitViewModel.toggleHabitCompletion(id, completed)
                                        plannerViewModel.syncHabitStatus(id, completed)
                                    },
                                    onCompleteQuest = { id ->
                                        if (id == mainQuest?.id || id == "main_quest") {
                                            homeViewModel.claimMainQuest()
                                        } else {
                                            questViewModel.completeManualQuest(id)
                                        }
                                    }
                                )
                            }
                            "planner" -> {
                                com.example.features.planner.PlannerScreen(
                                    items = plannerState.itemsForSelectedDate,
                                    selectedDate = plannerState.selectedDate,
                                    todayDate = plannerState.todayDate,
                                    currentTimeMinutes = plannerState.currentTimeMinutes,
                                    currentTimeString = plannerState.currentTimeString,
                                    availableTasks = priorities.filter { !it.completed },
                                    availableHabits = habits,
                                    onBack = { currentSubScreen = null },
                                    onPreviousDay = { plannerViewModel.goToPreviousDay() },
                                    onNextDay = { plannerViewModel.goToNextDay() },
                                    onGoToToday = { plannerViewModel.goToToday() },
                                    onSelectDate = { plannerViewModel.setSelectedDate(it) },
                                    onToggleCompleted = { item ->
                                        plannerViewModel.toggleItemCompleted(
                                            item = item,
                                            onTaskToggled = { taskId ->
                                                homeViewModel.togglePriority(taskId)
                                            },
                                            onHabitToggled = { habitId, completed ->
                                                habitViewModel.toggleHabitCompletion(habitId, completed)
                                            }
                                        )
                                    },
                                    onReschedule = { id, newDate, newStart, newEnd ->
                                        plannerViewModel.rescheduleItem(id, newDate, newStart, newEnd)
                                    },
                                    onSkip = { id ->
                                        plannerViewModel.skipItem(id)
                                    },
                                    onDelete = { id ->
                                        plannerViewModel.deleteItem(id)
                                    },
                                    onAddItem = { title, date, start, end, category, colorHex, icon, desc, taskId, habitId ->
                                        plannerViewModel.addItem(
                                            title = title,
                                            date = date,
                                            startTime = start,
                                            endTime = end,
                                            category = category,
                                            colorHex = colorHex,
                                            iconName = icon,
                                            description = desc,
                                            taskId = taskId,
                                            habitId = habitId
                                        )
                                    },
                                    onSetItemTime = { id, start, end ->
                                        plannerViewModel.setItemTime(id, start, end)
                                    },
                                    onSetTaskTime = { id, newTime ->
                                        plannerViewModel.setTaskTime(id, newTime)
                                    }
                                )
                            }
                            else -> {
                                HomeScreenContent(
                                    userStats = userStats,
                                    mainQuest = mainQuest,
                                    priorities = todayTasksAll.filter { !it.completed },
                                    habits = habits,
                                    todayXpEarned = todayXpEarned,
                                    todayCoinsEarned = todayCoinsEarned,
                                    completedCount = totalCompletedTasks,
                                    totalCount = totalTasksCount,
                                    progressPercent = todayProgressPercent,
                                    isDeleteMode = isDeleteMode,
                                    hasPlayedEntranceAnimation = hasPlayedEntranceAnimation,
                                    isLevelUpActive = showLevelUpOverlay,
                                    onEntranceAnimationComplete = { homeViewModel.markEntranceAnimationPlayed() },
                                    onPriorityToggle = { id ->
                                        homeViewModel.togglePriority(id)
                                        val isComp = priorities.find { it.id == id }?.completed == true
                                        plannerViewModel.syncTaskStatus(id, !isComp)
                                    },
                                    onHabitClick = { id ->
                                        homeViewModel.incrementHabit(id)
                                        val habit = habits.find { it.id == id }
                                        val willBeDone = (habit?.currentValue ?: 0f) + (habit?.incrementStep ?: 1f) >= (habit?.maxValue ?: 1f)
                                        plannerViewModel.syncHabitStatus(id, willBeDone)
                                    },
                                    onDeletePriority = { homeViewModel.deletePriorityTask(it) },
                                    onToggleDeleteMode = { isDeleteMode = !isDeleteMode },
                                    onClaimQuest = { homeViewModel.claimMainQuest() },
                                    onAddHabitClick = { currentSubScreen = "habits" },
                                    onEditMainQuestClick = { if (mainQuest != null) { selectedQuestId = mainQuest.id; currentSubScreen = "quest_details" } },
                                    onProfileClick = { currentSubScreen = "profile" },
                                    onCoinsClick = { showRewardHub = true },
                                    onMainQuestAnimationComplete = { homeViewModel.markMainQuestAnimationShown(it) },
                                    previousPercent = lastSeenProgressPercent,
                                    previousCompleted = lastSeenCompletedCount,
                                    recentlyCreatedIds = recentlyCreatedIds,
                                    onRemoveRecentlyCreatedId = { recentlyCreatedIds.remove(it) },
                                    onTodayProgressClick = { currentSubScreen = "today_progress" },
                                    plannerItems = plannerState.itemsForToday,
                                    currentTimeMinutes = plannerState.currentTimeMinutes,
                                    todayDate = plannerState.todayDate,
                                    onPlannerClick = {
                                        plannerViewModel.goToToday()
                                        currentSubScreen = "planner"
                                    },
                                    weeklyBudgetSummary = wealthState.currentWeeklyBudget,
                                    onWeeklyBudgetClick = {
                                        wealthReturnSubScreen = null
                                        currentSubScreen = "wealth"
                                    },
                                    onWorkspaceClick = {
                                        workspaceSelectedProjectId = null
                                        currentSubScreen = "workspace"
                                    },
                                    activeChallenge = challengeState.primaryActiveChallenge,
                                    onOpenChallengeDetail = { challengeId ->
                                        challengeReturnSubScreen = null
                                        challengeViewModel.openChallengeDetail(challengeId)
                                        currentSubScreen = "challenge_detail"
                                    },
                                    onExploreChallenges = {
                                        challengeViewModel.recalculateAll()
                                        challengeViewModel.selectTab(com.example.viewmodels.ChallengesMainTab.DISCOVER)
                                        currentSubScreen = "challenges"
                                    }
                                )
                            }
                        }
                    }
                    composable(Routes.TASKS) {
                        TasksScreenContent(
                            priorities = priorities,
                            onTaskClick = { task ->
                                taskToEdit = task
                                showTaskDialog = true
                            },
                            onAddTaskClick = {
                                taskToEdit = null
                                showTaskDialog = true
                            },
                            onProgressUpdate = { id, progress ->
                                taskViewModel.updateTaskProgress(id, progress)
                            },
                            onDeleteAllTasks = {
                                taskViewModel.deleteAllTasks()
                            },
                            onDeleteCompletedTasks = {
                                taskViewModel.deleteCompletedTasks()
                            },
                            recentlyCreatedIds = recentlyCreatedIds,
                            onRemoveRecentlyCreatedId = { recentlyCreatedIds.remove(it) }
                        )
                    }
                    composable(Routes.QUESTS) {
                        QuestsScreenContent(
                            viewModel = questViewModel,
                            currentSubScreen = currentSubScreen,
                            onSubScreenChanged = { currentSubScreen = it },
                            selectedQuestId = selectedQuestId,
                            onSelectedQuestIdChanged = { selectedQuestId = it },
                            onEditMainQuestClick = { if (mainQuest != null) { selectedQuestId = mainQuest.id; currentSubScreen = "edit_quest"; navController.navigate(Routes.QUESTS) } }
                        )
                    }
                    composable(Routes.PROGRESS) {
                        ProgressScreenContent(
                            userStats = userStats,
                            priorities = priorities,
                            habits = habits,
                            quests = quests,
                            todayXp = todayXpEarned,
                            todayCoins = todayCoinsEarned,
                            onCoinsClick = { showRewardHub = true }
                        )
                    }
                    composable(Routes.PROFILE) {
                        val skillsList by userViewModel.skills.collectAsState()
                        val skillHistoryMap by userViewModel.skillTrainingHistory.collectAsState()
                        ProfileScreenContent(
                            userStats = userStats,
                            settings = settings,
                            attributes = characterAttributes,
                            overallPower = characterViewModel.overallPower,
                            skills = skillsList,
                            skillTrainingHistory = skillHistoryMap,
                            onUpdateSettings = { userViewModel.updateSettings(it) },
                            onUpdateAvatar = { userViewModel.updateAvatar(it) },
                            onUpdateCustomAvatar = { userViewModel.updateCustomAvatar(it) },
                            onUpdateTitle = { userViewModel.updateSelectedTitle(it) },
                            onUpdateName = { userViewModel.updateProfileName(it) },
                            onTrainSkill = { id, mins, xp, notes -> userViewModel.trainSkill(id, mins, xp, notes) },
                            onAddSkill = { nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, cats ->
                                userViewModel.addCustomSkill(nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, cats)
                            },
                            onAddSkillWithParent = { nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, cats, parentId ->
                                userViewModel.addCustomSkill(nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, cats, parentId)
                            },
                            onUpdateSkill = { id, name, desc, emoji, colorHex, cats ->
                                userViewModel.updateSkill(id, name, desc, emoji, colorHex, cats)
                            },
                            onDeleteSkill = { id -> userViewModel.deleteSkill(id) },
                            onClaimBadge = { badgeId -> userViewModel.claimBadge(badgeId) },
                            completedTasksCount = priorities.count { it.completed },
                            hasCompletedMainQuest = mainQuest?.status == QuestStatus.COMPLETED || quests.any { it.status == QuestStatus.COMPLETED },
                            onCharacterClick = { /* Stays in Profile 2.0 without jumping to Character */ },
                            onAttributeClick = { attrType ->
                                selectedAttributeForDetail = attrType
                                attributeReturnSubScreen = "profile"
                                currentSubScreen = "attribute_detail"
                            },
                            onBack = {
                                if (navController.previousBackStackEntry != null) {
                                    navController.popBackStack()
                                } else {
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.HOME) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onResetAll = {
                                homeViewModel.resetAll()
                                taskViewModel.resetAll()
                                habitViewModel.resetAll()
                                questViewModel.resetAll()
                                progressViewModel.resetAll()
                                userViewModel.resetAll()
                                rewardViewModel.resetRewards()
                                characterViewModel.resetAll()
                                wealthViewModel.resetAll()
                                focusSessionManager.forceReset()
                            }
                        )
                    }
                }
                }

                // Dialog for adding or editing a task
                if (showTaskDialog) {
                    TaskDialog(
                        task = taskToEdit,
                        onDismiss = {
                            showTaskDialog = false
                            taskDialogDefaultProjectId = null
                        },
                        onConfirm = { title, level, icon, desc, xp, coins, time, date, progress, tags, repeat, attr ->
                            if (taskToEdit == null) {
                                taskViewModel.addPriorityTask(
                                    title, level, icon, desc, xp, coins, time, date, progress, tags, repeat, attr,
                                    projectId = pendingTaskProjectId
                                )
                            } else {
                                taskViewModel.updatePriorityTask(
                                    taskToEdit!!.id, title, level, icon, desc, xp, coins, time, date, progress, tags, repeat, attr,
                                    projectId = pendingTaskProjectId,
                                    updateProjectId = true
                                )
                            }
                            taskDialogDefaultProjectId = null
                            showTaskDialog = false
                        },
                        onDelete = taskToEdit?.let { task ->
                            {
                                taskViewModel.deletePriorityTask(task.id)
                                taskDialogDefaultProjectId = null
                                showTaskDialog = false
                            }
                        },
                        availableProjects = workspaceState.projectSummaries.map { it.project },
                        defaultProjectId = taskToEdit?.projectId ?: taskDialogDefaultProjectId,
                        onConfirmProject = { selectedProjId ->
                            pendingTaskProjectId = selectedProjId
                        }
                    )
                }

                // Completion Reward Summary Dialog
                rewardSummary?.let { summary ->
                    com.example.shared.components.dialogs.CompletionRewardDialog(
                        summary = summary,
                        onDismiss = { characterManager.dismissRewardSummary() }
                    )
                }

                // Quest Completion Summary Dialog (Solo Leveling RPG Quest Finished Celebration)
                questCompletionSummary?.let { summary ->
                    com.example.shared.components.dialogs.QuestCompletionDialog(
                        summary = summary,
                        onDismiss = { characterManager.dismissQuestCompletionSummary() }
                    )
                }

                // Dialog for adding a new habit
                if (showAddHabitDialog) {
                    HabitDialog(
                        onDismiss = { showAddHabitDialog = false },
                        onConfirm = { title, category, goal, currentValue, iconName, progress ->
                            showAddHabitDialog = false
                        }
                    )
                }

                // Dialog for editing the main quest (removed)

                if (showLevelUpOverlay) {
                    LevelUpCelebrationOverlay(
                        level = levelUpToDisplay,
                        userStats = userStats,
                        onDismiss = {
                            showLevelUpOverlay = false
                            homeViewModel.dismissLevelUp(levelUpToDisplay)
                            val title = levelTitles[levelUpToDisplay]
                            if (title != null) {
                                levelRewardLevelToDisplay = levelUpToDisplay
                                levelRewardTitleToDisplay = title
                                showLevelRewardDialog = true
                            }
                        }
                    )
                }

                if (showLevelRewardDialog) {
                    LevelRewardDialog(
                        level = levelRewardLevelToDisplay,
                        title = levelRewardTitleToDisplay,
                        onFinished = {
                            showLevelRewardDialog = false
                            equipTitleToDisplay = levelRewardTitleToDisplay
                            showEquipTitleDialog = true
                        }
                    )
                }

                if (showEquipTitleDialog) {
                    EquipTitleDialog(
                        title = equipTitleToDisplay,
                        onLater = {
                            showEquipTitleDialog = false
                        },
                        onEquip = {
                            userViewModel.updateSelectedTitle(equipTitleToDisplay)
                            showEquipTitleDialog = false
                        }
                    )
                }

                // Floating Active Focus Indicator
                val session = activeSessionState
                if (session != null && currentSubScreen != "focus_session" && currentSubScreen != "focus_config") {
                    val totalSecs = session.totalDurationMinutes * 60
                    val remMins = (totalSecs - session.elapsedSeconds) / 60
                    val remSecs = (totalSecs - session.elapsedSeconds) % 60
                    val timeFormatted = String.format("%02d:%02d", remMins.coerceAtLeast(0), remSecs.coerceAtLeast(0))

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 70.dp, end = 16.dp),
                        contentAlignment = Alignment.TopEnd
                    ) {
                        Surface(
                            onClick = { currentSubScreen = "focus_session" },
                            color = Color(0xFF1E1B4B),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color(0xFF8B5CF6)),
                            modifier = Modifier.testTag("active_focus_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "🔥 Focus",
                                    color = Color(0xFFA78BFA),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .height(12.dp)
                                        .width(1.dp)
                                        .background(Color(0xFF4C1D95))
                                )
                                Text(
                                    text = timeFormatted,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Create Menu Bottom Sheet
                if (showCreateMenu) {
                    CreateMenuOverlay(
                        onDismiss = { showCreateMenu = false },
                        onNewTask = {
                            showCreateMenu = false
                            taskToEdit = null
                            showTaskDialog = true
                        },
                        onNewQuest = {
                            showCreateMenu = false
                            navController.navigate(Routes.QUESTS)
                            currentSubScreen = "create_quest"
                        },
                        onStartFocus = {
                            showCreateMenu = false
                            currentSubScreen = "focus_config"
                        },
                        onNewVaultNote = {
                            showCreateMenu = false
                            currentSubScreen = "vault" // We can open vault first, or open vault and trigger create dialog. For now open vault
                        }
                    )
                }
            }
        }

        // Reward Hub Bottom Sheet Overlay
        AnimatedVisibility(
            visible = showRewardHub,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            RewardHubBottomSheet(
                userStats = userStats,
                rewardViewModel = rewardViewModel,
                onDismiss = { showRewardHub = false }
            )
        }

        // Modules Menu Bottom Sheet Overlay
        com.example.shared.components.bottomsheet.ModulesMenuBottomSheet(
            visible = showModulesMenu,
            onDismiss = { showModulesMenu = false },
            onSelectModule = { module ->
                showModulesMenu = false
                when (module) {
                    com.example.shared.components.bottomsheet.LevelUpModule.NUTRITION -> currentSubScreen = "nutrition"
                    com.example.shared.components.bottomsheet.LevelUpModule.SPORT -> currentSubScreen = "sport"
                    com.example.shared.components.bottomsheet.LevelUpModule.MEDICAL -> currentSubScreen = "medical"
                    com.example.shared.components.bottomsheet.LevelUpModule.WEALTH -> currentSubScreen = "wealth"
                    com.example.shared.components.bottomsheet.LevelUpModule.VAULT -> currentSubScreen = "vault"
                    com.example.shared.components.bottomsheet.LevelUpModule.STREAKS -> currentSubScreen = "streaks"
                    com.example.shared.components.bottomsheet.LevelUpModule.PROFILE -> currentSubScreen = "profile"
                    com.example.shared.components.bottomsheet.LevelUpModule.FOCUS -> currentSubScreen = "focus_config"
                    com.example.shared.components.bottomsheet.LevelUpModule.REWARDS -> showRewardHub = true
                    com.example.shared.components.bottomsheet.LevelUpModule.SEVEN_SINS -> currentSubScreen = "seven_sins"
                    com.example.shared.components.bottomsheet.LevelUpModule.CHALLENGES -> {
                        challengeViewModel.recalculateAll()
                        currentSubScreen = "challenges"
                    }
                }
            },
            hazeState = hazeState
        )

        // Global Challenge Completion Celebration Modal
        challengeState.recentlyCompletedChallenge?.let { completedChallenge ->
            com.example.features.challenges.ChallengeCompletedDialog(
                challenge = completedChallenge,
                onClaimRewards = { challengeViewModel.claimRewards(completedChallenge.id) },
                onDismiss = { challengeViewModel.dismissRecentlyCompleted() }
            )
        }

        // Floating Bottom Navigation Bar (hidden on Profile and overlays, returns on main sections)
        val showBottomBar = hasPlayedEntranceAnimation || currentRoute != Routes.HOME
        val shouldShowBottomBar = shouldShowGlobalBottomBar(
            showBottomBar = showBottomBar,
            currentRoute = currentRoute,
            currentSubScreen = currentSubScreen
        )
        AnimatedVisibility(
            visible = shouldShowBottomBar && !showRewardHub && !showModulesMenu,
            enter = fadeIn(animationSpec = tween(220)) + slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut(animationSpec = tween(180)) + slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(200)
            ),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            BottomBar(
                navController = navController,
                onOpenModules = { showModulesMenu = !showModulesMenu },
                isModulesOpen = showModulesMenu,
                modifier = Modifier,
                hazeState = hazeState
            )
        }

        // Global progressive frosted blur for the top edge across all screens
        com.example.ui.components.GlobalStatusBarBlur(
            hazeState = hazeState,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

internal fun shouldShowGlobalBottomBar(
    showBottomBar: Boolean,
    currentRoute: String?,
    currentSubScreen: String?
): Boolean {
    if (!showBottomBar) return false
    val isProfileOpen = currentRoute == Routes.PROFILE ||
        currentSubScreen == "profile" ||
        currentSubScreen == "character"
    if (isProfileOpen) return false
    if (currentSubScreen == "workspace" || currentSubScreen == "project_tasks" || currentSubScreen == "project_vault" || currentSubScreen == "challenges" || currentSubScreen == "challenge_detail") return false
    return currentSubScreen == null ||
        currentSubScreen == "habits" ||
        currentSubScreen == "weekly_list" ||
        currentSubScreen == "monthly_list" ||
        currentSubScreen == "special_list" ||
        currentSubScreen == "edit_quest" ||
        currentSubScreen == "create_quest" ||
        currentSubScreen == "quest_details" ||
        currentSubScreen == "today_progress"
}

@Composable
fun CreateMenuOverlay(
    onDismiss: () -> Unit,
    onNewTask: () -> Unit,
    onNewQuest: () -> Unit,
    onStartFocus: () -> Unit,
    onNewVaultNote: () -> Unit
) {
    val s = com.example.localization.LocalStrings.current
    val coroutineScope = rememberCoroutineScope()
    var selectedOptionId by remember { mutableStateOf<Int?>(null) }

    val option1Scale = remember { Animatable(0.85f) }
    val option1Alpha = remember { Animatable(0f) }
    val option1GlowAlpha = remember { Animatable(0f) }

    val option2Scale = remember { Animatable(0.85f) }
    val option2Alpha = remember { Animatable(0f) }
    val option2GlowAlpha = remember { Animatable(0f) }

    val option3Scale = remember { Animatable(0.85f) }
    val option3Alpha = remember { Animatable(0f) }
    val option3GlowAlpha = remember { Animatable(0f) }

    val option4Scale = remember { Animatable(0.85f) }
    val option4Alpha = remember { Animatable(0f) }
    val option4GlowAlpha = remember { Animatable(0f) }

    val fabCloseScale = remember { Animatable(0.8f) }
    val fabCloseRotation = remember { Animatable(-90f) }

    LaunchedEffect(Unit) {
        launch {
            fabCloseScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium))
        }
        launch {
            fabCloseRotation.animateTo(0f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium))
        }

        // Staggered bottom-to-top pop
        launch {
            option4Alpha.animateTo(1f, tween(150))
        }
        launch {
            option4Scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium))
        }
        delay(60)
        launch {
            option3Alpha.animateTo(1f, tween(150))
        }
        launch {
            option3Scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium))
        }
        delay(60)
        launch {
            option2Alpha.animateTo(1f, tween(150))
        }
        launch {
            option2Scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium))
        }
        delay(60)
        launch {
            option1Alpha.animateTo(1f, tween(150))
        }
        launch {
            option1Scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium))
        }
    }

    fun handleDismiss() {
        if (selectedOptionId != null) return
        coroutineScope.launch {
            launch { option1Alpha.animateTo(0f, tween(100)) }
            launch { option1Scale.animateTo(0.8f, tween(100)) }
            
            delay(40)
            launch { option2Alpha.animateTo(0f, tween(100)) }
            launch { option2Scale.animateTo(0.8f, tween(100)) }
            
            delay(40)
            launch { option3Alpha.animateTo(0f, tween(100)) }
            launch { option3Scale.animateTo(0.8f, tween(100)) }
            
            delay(40)
            launch { option4Alpha.animateTo(0f, tween(100)) }
            launch { option4Scale.animateTo(0.8f, tween(100)) }
            
            launch { fabCloseRotation.animateTo(-90f, tween(150)) }
            launch { fabCloseScale.animateTo(0.8f, tween(150)) }
            
            delay(120)
            onDismiss()
        }
    }

    fun handleItemClick(optionId: Int, action: () -> Unit) {
        if (selectedOptionId != null) return // Ignore double clicks
        selectedOptionId = optionId
        
        coroutineScope.launch {
            // Animate click scale and glow
            val scaleAnim = when(optionId) {
                1 -> option1Scale
                2 -> option2Scale
                3 -> option3Scale
                else -> option4Scale
            }
            val glowAnim = when(optionId) {
                1 -> option1GlowAlpha
                2 -> option2GlowAlpha
                3 -> option3GlowAlpha
                else -> option4GlowAlpha
            }
            
            launch {
                scaleAnim.animateTo(1.08f, tween(100)) // Slight overshoot for select
                scaleAnim.animateTo(1f, tween(100))
            }
            launch {
                glowAnim.animateTo(1f, tween(120))
            }
            
            // Staggered dismiss fade
            delay(150)
            launch { option1Alpha.animateTo(0f, tween(100)) }
            launch { option2Alpha.animateTo(0f, tween(100)) }
            launch { option3Alpha.animateTo(0f, tween(100)) }
            launch { option4Alpha.animateTo(0f, tween(100)) }
            launch { fabCloseScale.animateTo(0f, tween(100)) }
            
            delay(120)
            action()
        }
    }

    Dialog(
        onDismissRequest = { handleDismiss() },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = { handleDismiss() }
                )
        ) {
            // Column of menu items, right-aligned to match the FAB center
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(bottom = 184.dp, end = 12.dp), // Elevated from 96.dp to 184.dp to match the raised close FAB
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                // Option 1: Create Task
                MenuItemPill(
                    text = s.createTask,
                    badgeColor = Color(0xFF8D6EFD),
                    icon = Icons.Default.Check,
                    scale = option1Scale.value,
                    alpha = option1Alpha.value,
                    glowAlpha = option1GlowAlpha.value,
                    isSelected = selectedOptionId == 1,
                    onClick = { handleItemClick(1, onNewTask) }
                )

                // Option 2: Create Quest
                MenuItemPill(
                    text = s.createQuest,
                    badgeColor = Color(0xFF10B981),
                    icon = Icons.Default.Flag,
                    scale = option2Scale.value,
                    alpha = option2Alpha.value,
                    glowAlpha = option2GlowAlpha.value,
                    isSelected = selectedOptionId == 2,
                    onClick = { handleItemClick(2, onNewQuest) }
                )

                // Option 3: Focus Time
                MenuItemPill(
                    text = s.focusTime,
                    badgeColor = Color(0xFFFF9100),
                    icon = Icons.Default.Whatshot,
                    scale = option3Scale.value,
                    alpha = option3Alpha.value,
                    glowAlpha = option3GlowAlpha.value,
                    isSelected = selectedOptionId == 3,
                    onClick = { handleItemClick(3, onStartFocus) }
                )

                // Option 4: Vault Note
                MenuItemPill(
                    text = s.vaultNote,
                    badgeColor = Color(0xFF3F51B5),
                    icon = Icons.Default.FolderSpecial,
                    scale = option4Scale.value,
                    alpha = option4Alpha.value,
                    glowAlpha = option4GlowAlpha.value,
                    isSelected = selectedOptionId == 4,
                    onClick = { handleItemClick(4, onNewVaultNote) }
                )
            }

            // Close FAB at the bottom right, aligned exactly with the normal FAB
            FloatingActionButton(
                onClick = { handleDismiss() },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(bottom = 100.dp, end = 8.dp) // Elevated from 12.dp to 100.dp to sit above bottom navigation bar zone
                    .graphicsLayer {
                        scaleX = fabCloseScale.value
                        scaleY = fabCloseScale.value
                        rotationZ = fabCloseRotation.value
                    },
                shape = CircleShape,
                containerColor = Color.Transparent,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF8D6EFD), Color(0xFF8D6EFD))
                            ),
                            shape = CircleShape
                        )
                        .border(1.dp, Color(0xFF9F85FF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Menu",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuItemPill(
    text: String,
    badgeColor: Color,
    icon: ImageVector,
    scale: Float,
    alpha: Float,
    glowAlpha: Float,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .border(
                width = if (glowAlpha > 0f) (1.5 * glowAlpha).dp else 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFF8D6EFD).copy(alpha = glowAlpha), Color(0xFF00F0FF).copy(alpha = glowAlpha))
                ),
                shape = CircleShape
            )
            .clip(CircleShape)
            .background(
                if (isSelected) Color(0xFF26233B) else Color(0xFF12131F).copy(alpha = 0.9f)
            )
            .clickable(onClick = onClick)
            .padding(start = 20.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
        
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(badgeColor, CircleShape)
                .shadow(
                    elevation = if (glowAlpha > 0f) 8.dp else 0.dp,
                    shape = CircleShape,
                    spotColor = badgeColor,
                    ambientColor = badgeColor
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

data class TitleParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var alpha: Float,
    var size: Float,
    val color: Color
)

@Composable
fun TitleEmblemOld(level: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sx = w / 100f
        val sy = h / 100f

        // Premium multi-toned gradients for chiseled 3D rendering
        val steelLight = Brush.verticalGradient(
            colors = listOf(Color(0xFFF1F5F9), Color(0xFF94A3B8), Color(0xFF475569))
        )
        val steelDark = Brush.verticalGradient(
            colors = listOf(Color(0xFF475569), Color(0xFF334155), Color(0xFF0F172A))
        )
        val purpleLight = Brush.verticalGradient(
            colors = listOf(Color(0xFFF5F3FF), Color(0xFFC084FC), Color(0xFF7C3AED))
        )
        val purpleDark = Brush.verticalGradient(
            colors = listOf(Color(0xFF6D28D9), Color(0xFF4C1D95), Color(0xFF1E1B4B))
        )
        val goldLight = Brush.verticalGradient(
            colors = listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFCA8A04))
        )
        val goldDark = Brush.verticalGradient(
            colors = listOf(Color(0xFFCA8A04), Color(0xFF854D0E), Color(0xFF422006))
        )
        val cosmicCyan = Brush.verticalGradient(
            colors = listOf(Color(0xFFECFEFF), Color(0xFF22D3EE), Color(0xFF0891B2))
        )

        when (level) {
            5 -> {
                // 「Awakened」 - Level 5 (Wide elegant purple/violet crescent cup base with a thin glowing vertical cyan sword)
                
                // Outer shadow/glow of the crescent base for depth
                val crescentShadow = Path().apply {
                    moveTo(18f * sx, 28f * sy)
                    cubicTo(12f * sx, 55f * sy, 35f * sx, 84f * sy, 50f * sx, 84f * sy)
                    cubicTo(65f * sx, 84f * sy, 88f * sx, 55f * sy, 82f * sx, 28f * sy)
                    cubicTo(76f * sx, 38f * sy, 68f * sx, 54f * sy, 50f * sx, 72f * sy)
                    cubicTo(32f * sx, 54f * sy, 24f * sx, 38f * sy, 18f * sx, 28f * sy)
                    close()
                }
                drawPath(path = crescentShadow, color = Color(0x66000000))

                // Left wing of the crescent base (light violet/purple)
                val leftWing = Path().apply {
                    moveTo(20f * sx, 30f * sy)
                    cubicTo(14f * sx, 55f * sy, 35f * sx, 82f * sy, 50f * sx, 82f * sy)
                    lineTo(50f * sx, 70f * sy)
                    cubicTo(35f * sx, 70f * sy, 26f * sx, 45f * sy, 20f * sx, 30f * sy)
                    close()
                }
                drawPath(path = leftWing, brush = purpleLight)

                // Right wing of the crescent base (dark violet/purple, mirrored)
                val rightWing = Path().apply {
                    moveTo(80f * sx, 30f * sy)
                    cubicTo(86f * sx, 55f * sy, 65f * sx, 82f * sy, 50f * sx, 82f * sy)
                    lineTo(50f * sx, 70f * sy)
                    cubicTo(65f * sx, 70f * sy, 74f * sx, 45f * sy, 80f * sx, 30f * sy)
                    close()
                }
                drawPath(path = rightWing, brush = purpleDark)

                // A subtle inner rim highlight to give a sleek 3D crescent look
                val crescentRim = Path().apply {
                    moveTo(21f * sx, 32f * sy)
                    cubicTo(16f * sx, 54f * sy, 36f * sx, 80f * sy, 50f * sx, 80f * sy)
                    cubicTo(64f * sx, 80f * sy, 84f * sx, 54f * sy, 79f * sx, 32f * sy)
                    cubicTo(73f * sx, 44f * sy, 64f * sx, 68f * sy, 50f * sx, 68f * sy)
                    cubicTo(36f * sx, 68f * sy, 27f * sx, 44f * sy, 21f * sx, 32f * sy)
                    close()
                }
                drawPath(path = crescentRim, color = Color(0x33FFFFFF))

                // Bottom center connector accent (small horizontal/anchor joiner)
                val bottomConnector = Path().apply {
                    moveTo(45f * sx, 74f * sy)
                    lineTo(55f * sx, 74f * sy)
                    lineTo(50f * sx, 82f * sy)
                    close()
                }
                drawPath(path = bottomConnector, brush = purpleDark)

                // Central vertical glowing sword / needle
                // Outer bright cyan/blue glow layer
                val swordGlow = Path().apply {
                    moveTo(50f * sx, 15f * sy)
                    lineTo(52.5f * sx, 45f * sy)
                    lineTo(51f * sx, 75f * sy)
                    lineTo(49f * sx, 75f * sy)
                    lineTo(47.5f * sx, 45f * sy)
                    close()
                }
                drawPath(path = swordGlow, brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF22D3EE).copy(alpha = 0.8f), Color(0xFF0891B2).copy(alpha = 0.5f))
                ))

                // Inner sharp sword blade (left half - light)
                val swordLeft = Path().apply {
                    moveTo(50f * sx, 18f * sy)
                    lineTo(50f * sx, 72f * sy)
                    lineTo(48.5f * sx, 45f * sy)
                    close()
                }
                drawPath(path = swordLeft, brush = Brush.verticalGradient(
                    colors = listOf(Color.White, Color(0xFFECFEFF), Color(0xFF22D3EE))
                ))

                // Inner sharp sword blade (right half - dark)
                val swordRight = Path().apply {
                    moveTo(50f * sx, 18f * sy)
                    lineTo(51.5f * sx, 45f * sy)
                    lineTo(50f * sx, 72f * sy)
                    close()
                }
                drawPath(path = swordRight, brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF22D3EE), Color(0xFF0891B2), Color(0xFF0369A1))
                ))

                // Thin core needle light beam
                val coreBeam = Path().apply {
                    moveTo(50f * sx, 18f * sy)
                    lineTo(50.8f * sx, 45f * sy)
                    lineTo(50f * sx, 70f * sy)
                    lineTo(49.2f * sx, 45f * sy)
                    close()
                }
                drawPath(path = coreBeam, color = Color.White)

                // Horizontal crossguard bar at the bottom center of the sword (y = 65f)
                val crossGuard = Path().apply {
                    moveTo(42f * sx, 66f * sy)
                    lineTo(58f * sx, 66f * sy)
                    lineTo(50f * sx, 69f * sy)
                    close()
                }
                drawPath(path = crossGuard, brush = cosmicCyan)

                // Small central glowing gem or spark right at the crossguard center
                drawCircle(
                    color = Color.White,
                    radius = 2f * sx,
                    center = Offset(50f * sx, 66f * sy)
                )
                drawCircle(
                    color = Color(0xFF22D3EE).copy(alpha = 0.6f),
                    radius = 4f * sx,
                    center = Offset(50f * sx, 66f * sy)
                )
            }
            10 -> {
                // 「Hunter」 - Level 10 (Chiseled steel sword pointing down with detailed multi-layered steel feather wings)
                // Hilt grip pointing up
                drawRect(
                    brush = steelDark,
                    topLeft = Offset(48.5f * sx, 13f * sy),
                    size = Size(3f * sx, 15f * sy)
                )
                // Pommel top orbit
                drawCircle(
                    brush = goldLight,
                    radius = 2.5f * sx,
                    center = Offset(50f * sx, 12f * sy)
                )

                // Crossguard (hilt wings)
                val guardLeft = Path().apply {
                    moveTo(50f * sx, 28f * sy)
                    lineTo(30f * sx, 24f * sy)
                    lineTo(32f * sx, 29f * sy)
                    lineTo(50f * sx, 31f * sy)
                    close()
                }
                drawPath(path = guardLeft, brush = steelLight)

                val guardRight = Path().apply {
                    moveTo(50f * sx, 28f * sy)
                    lineTo(70f * sx, 24f * sy)
                    lineTo(68f * sx, 29f * sy)
                    lineTo(50f * sx, 31f * sy)
                    close()
                }
                drawPath(path = guardRight, brush = steelDark)

                // Center Guard Core Jewel
                val guardJewel = Path().apply {
                    moveTo(50f * sx, 26f * sy)
                    lineTo(52.5f * sx, 28.5f * sy)
                    lineTo(50f * sx, 31f * sy)
                    lineTo(47.5f * sx, 28.5f * sy)
                    close()
                }
                drawPath(path = guardJewel, brush = purpleLight)

                // Blade pointing down (chiseled halves)
                val bladeLeft = Path().apply {
                    moveTo(47.5f * sx, 31f * sy)
                    lineTo(50f * sx, 31f * sy)
                    lineTo(50f * sx, 82f * sy)
                    lineTo(48.5f * sx, 78f * sy)
                    close()
                }
                drawPath(path = bladeLeft, brush = steelLight)

                val bladeRight = Path().apply {
                    moveTo(50f * sx, 31f * sy)
                    lineTo(52.5f * sx, 31f * sy)
                    lineTo(51.5f * sx, 78f * sy)
                    lineTo(50f * sx, 82f * sy)
                    close()
                }
                drawPath(path = bladeRight, brush = steelDark)

                // Fuller bloodline
                val fuller = Path().apply {
                    moveTo(50f * sx, 33f * sy)
                    lineTo(50f * sx, 75f * sy)
                }
                drawPath(path = fuller, color = Color.White, style = Stroke(width = 0.8f * sx))

                // Left metallic feather wings
                val lFeather1 = Path().apply {
                    moveTo(33f * sx, 28f * sy)
                    cubicTo(8f * sx, 24f * sy, 6f * sx, 56f * sy, 30f * sx, 64f * sy)
                    cubicTo(18f * sx, 52f * sy, 18f * sx, 40f * sy, 33f * sx, 28f * sy)
                    close()
                }
                drawPath(path = lFeather1, brush = steelLight)

                val lFeather2 = Path().apply {
                    moveTo(31f * sx, 38f * sy)
                    cubicTo(10f * sx, 40f * sy, 10f * sx, 66f * sy, 32f * sx, 72f * sy)
                    cubicTo(20f * sx, 60f * sy, 20f * sx, 48f * sy, 31f * sx, 38f * sy)
                    close()
                }
                drawPath(path = lFeather2, brush = steelLight)

                val lFeather3 = Path().apply {
                    moveTo(31f * sx, 48f * sy)
                    cubicTo(14f * sx, 52f * sy, 16f * sx, 72f * sy, 34f * sx, 78f * sy)
                    cubicTo(24f * sx, 66f * sy, 24f * sx, 58f * sy, 31f * sx, 48f * sy)
                    close()
                }
                drawPath(path = lFeather3, brush = cosmicCyan)

                // Right metallic feather wings (mirror of left)
                val rFeather1 = Path().apply {
                    moveTo(67f * sx, 28f * sy)
                    cubicTo(92f * sx, 24f * sy, 94f * sx, 56f * sy, 70f * sx, 64f * sy)
                    cubicTo(82f * sx, 52f * sy, 82f * sx, 40f * sy, 67f * sx, 28f * sy)
                    close()
                }
                drawPath(path = rFeather1, brush = steelDark)

                val rFeather2 = Path().apply {
                    moveTo(69f * sx, 38f * sy)
                    cubicTo(90f * sx, 40f * sy, 90f * sx, 66f * sy, 68f * sx, 72f * sy)
                    cubicTo(80f * sx, 60f * sy, 80f * sx, 48f * sy, 69f * sx, 38f * sy)
                    close()
                }
                drawPath(path = rFeather2, brush = steelDark)

                val rFeather3 = Path().apply {
                    moveTo(69f * sx, 48f * sy)
                    cubicTo(86f * sx, 52f * sy, 84f * sx, 72f * sy, 66f * sx, 78f * sy)
                    cubicTo(76f * sx, 66f * sy, 76f * sx, 58f * sy, 69f * sx, 48f * sy)
                    close()
                }
                drawPath(path = rFeather3, brush = purpleDark)
            }
            20 -> {
                // 「Pathfinder」 - Level 20 (Ultra detailed dual-faceted Shaded Metallic Compass Star)
                translate(50f * sx, 50f * sy) {
                    // Outer structural gear ring
                    drawCircle(
                        brush = steelDark,
                        radius = 34f * sx,
                        style = Stroke(width = 2.5f * sx)
                    )
                    // Inner notched steel ring
                    drawCircle(
                        brush = steelLight,
                        radius = 28f * sx,
                        style = Stroke(width = 1.2f * sx)
                    )

                    // 4 major sharp needles
                    for (i in 0 until 4) {
                        rotate(i * 90f, pivot = Offset.Zero) {
                            val pathLeft = Path().apply {
                                moveTo(0f, -46f * sy)
                                lineTo(0f, 0f)
                                lineTo(-6.5f * sx, 0f)
                                close()
                            }
                            drawPath(pathLeft, steelLight)

                            val pathRight = Path().apply {
                                moveTo(0f, -46f * sy)
                                lineTo(6.5f * sx, 0f)
                                lineTo(0f, 0f)
                                close()
                            }
                            drawPath(pathRight, steelDark)
                        }
                    }

                    // 4 diagonal minor sharp needles
                    for (i in 0 until 4) {
                        rotate(i * 90f + 45f, pivot = Offset.Zero) {
                            val pathLeft = Path().apply {
                                moveTo(0f, -32f * sy)
                                lineTo(0f, 0f)
                                lineTo(-4.2f * sx, 0f)
                                close()
                            }
                            drawPath(pathLeft, steelLight)

                            val pathRight = Path().apply {
                                moveTo(0f, -32f * sy)
                                lineTo(4.2f * sx, 0f)
                                lineTo(0f, 0f)
                                close()
                            }
                            drawPath(pathRight, steelDark)
                        }
                    }

                    // Beveled golden center core frame
                    drawCircle(
                        brush = goldLight,
                        radius = 8f * sx,
                        style = Stroke(width = 1.5f * sx)
                    )
                    drawCircle(
                        brush = purpleLight,
                        radius = 6f * sx
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.5f * sx
                    )
                }
            }
            35 -> {
                // 「Relentless」 - Level 35 (Menacing spiked dark iron crown-halo with 3 vertical chiseled blades)
                // Heavy outer spiky halo ring
                drawCircle(
                    brush = steelDark,
                    radius = 30f * sx,
                    style = Stroke(width = 4f * sx)
                )
                drawCircle(
                    brush = purpleDark,
                    radius = 25f * sx,
                    style = Stroke(width = 1.5f * sx)
                )

                // 8 small thorn spikes on the halo ring
                for (i in 0 until 8) {
                    rotate(i * 45f, pivot = Offset(50f * sx, 50f * sy)) {
                        val thorn = Path().apply {
                            moveTo(50f * sx, 17f * sy)
                            lineTo(52.5f * sx, 21f * sy)
                            lineTo(47.5f * sx, 21f * sy)
                            close()
                        }
                        drawPath(path = thorn, brush = steelLight)
                    }
                }

                // Center main long blade pointing up
                val centerBladeLeft = Path().apply {
                    moveTo(50f * sx, 5f * sy)
                    lineTo(50f * sx, 52f * sy)
                    lineTo(45f * sx, 38f * sy)
                    close()
                }
                drawPath(path = centerBladeLeft, brush = steelLight)

                val centerBladeRight = Path().apply {
                    moveTo(50f * sx, 5f * sy)
                    lineTo(55f * sx, 38f * sy)
                    lineTo(50f * sx, 52f * sy)
                    close()
                }
                drawPath(path = centerBladeRight, brush = steelDark)

                // Center main blade cyan glowing core
                val centerBladeCore = Path().apply {
                    moveTo(50f * sx, 13f * sy)
                    lineTo(51.8f * sx, 38f * sy)
                    lineTo(50f * sx, 48f * sy)
                    lineTo(48.2f * sx, 38f * sy)
                    close()
                }
                drawPath(path = centerBladeCore, brush = cosmicCyan)

                // Left side blade (angled at -28 degrees)
                rotate(-28f, pivot = Offset(50f * sx, 50f * sy)) {
                    val leftSideBladeL = Path().apply {
                        moveTo(50f * sx, 7f * sy)
                        lineTo(50f * sx, 44f * sy)
                        lineTo(46f * sx, 34f * sy)
                        close()
                    }
                    drawPath(path = leftSideBladeL, brush = steelLight)

                    val leftSideBladeR = Path().apply {
                        moveTo(50f * sx, 7f * sy)
                        lineTo(54f * sx, 34f * sy)
                        lineTo(50f * sx, 44f * sy)
                        close()
                    }
                    drawPath(path = leftSideBladeR, brush = steelDark)
                }

                // Right side blade (angled at 28 degrees)
                rotate(28f, pivot = Offset(50f * sx, 50f * sy)) {
                    val rightSideBladeL = Path().apply {
                        moveTo(50f * sx, 7f * sy)
                        lineTo(50f * sx, 44f * sy)
                        lineTo(46f * sx, 34f * sy)
                        close()
                    }
                    drawPath(path = rightSideBladeL, brush = steelLight)

                    val rightSideBladeR = Path().apply {
                        moveTo(50f * sx, 7f * sy)
                        lineTo(54f * sx, 34f * sy)
                        lineTo(50f * sx, 44f * sy)
                        close()
                    }
                    drawPath(path = rightSideBladeR, brush = steelDark)
                }

                // Bottom heavy crescent guard
                val bottomCrescent = Path().apply {
                    moveTo(16f * sx, 56f * sy)
                    cubicTo(24f * sx, 88f * sy, 76f * sx, 88f * sy, 84f * sx, 56f * sy)
                    cubicTo(74f * sx, 76f * sy, 26f * sx, 76f * sy, 16f * sx, 56f * sy)
                    close()
                }
                drawPath(path = bottomCrescent, brush = steelDark)

                // 3 and 9 o'clock heavy curved side horns sweeping up
                val leftHorn = Path().apply {
                    moveTo(22f * sx, 48f * sy)
                    quadraticTo(6f * sx, 42f * sy, 14f * sx, 32f * sy)
                    quadraticTo(12f * sx, 42f * sy, 22f * sx, 48f * sy)
                    close()
                }
                drawPath(path = leftHorn, brush = steelLight)

                val rightHorn = Path().apply {
                    moveTo(78f * sx, 48f * sy)
                    quadraticTo(94f * sx, 42f * sy, 86f * sx, 32f * sy)
                    quadraticTo(88f * sx, 42f * sy, 78f * sx, 48f * sy)
                    close()
                }
                drawPath(path = rightHorn, brush = steelDark)

                // Central glowing diamond core gem
                val centerGem = Path().apply {
                    moveTo(50f * sx, 41f * sy)
                    lineTo(53.5f * sx, 45f * sy)
                    lineTo(50f * sx, 49f * sy)
                    lineTo(46.5f * sx, 45f * sy)
                    close()
                }
                drawPath(path = centerGem, brush = purpleLight)
            }
            50 -> {
                // 「Limit Breaker」 - Level 50 (Mega glowing violet energetic trident with triple-layered power wings)
                // Main central massive spear blade
                val centerSpearL = Path().apply {
                    moveTo(50f * sx, 8f * sy)
                    lineTo(50f * sx, 80f * sy)
                    lineTo(43f * sx, 44f * sy)
                    close()
                }
                drawPath(path = centerSpearL, brush = purpleLight)

                val centerSpearR = Path().apply {
                    moveTo(50f * sx, 8f * sy)
                    lineTo(57f * sx, 44f * sy)
                    lineTo(50f * sx, 80f * sy)
                    close()
                }
                drawPath(path = centerSpearR, brush = purpleDark)

                // Grand glowing inner energy core
                val centerSpearCore = Path().apply {
                    moveTo(50f * sx, 15f * sy)
                    lineTo(52.5f * sx, 44f * sy)
                    lineTo(50f * sx, 75f * sy)
                    lineTo(47.5f * sx, 44f * sy)
                    close()
                }
                drawPath(path = centerSpearCore, brush = cosmicCyan)

                // Left Wing Spike 1 (outermost sweeping up)
                val leftWing1 = Path().apply {
                    moveTo(42f * sx, 78f * sy)
                    cubicTo(4f * sx, 76f * sy, 6f * sx, 34f * sy, 12f * sx, 14f * sy)
                    cubicTo(16f * sx, 25f * sy, 22f * sx, 38f * sy, 42f * sx, 48f * sy)
                    cubicTo(26f * sx, 52f * sy, 28f * sx, 64f * sy, 42f * sx, 78f * sy)
                    close()
                }
                drawPath(path = leftWing1, brush = purpleLight)

                // Left Wing Spike 2 (middle)
                val leftWing2 = Path().apply {
                    moveTo(43f * sx, 74f * sy)
                    cubicTo(12f * sx, 68f * sy, 14f * sx, 42f * sy, 20f * sx, 26f * sy)
                    cubicTo(24f * sx, 34f * sy, 28f * sx, 44f * sy, 43f * sx, 52f * sy)
                    close()
                }
                drawPath(path = leftWing2, brush = purpleLight)

                // Left Wing Spike 3 (inner cyan glow)
                val leftWing3 = Path().apply {
                    moveTo(44f * sx, 70f * sy)
                    cubicTo(20f * sx, 62f * sy, 22f * sx, 48f * sy, 28f * sx, 36f * sy)
                    cubicTo(30f * sx, 42f * sy, 32f * sx, 50f * sy, 44f * sx, 56f * sy)
                    close()
                }
                drawPath(path = leftWing3, brush = cosmicCyan)

                // Right Wing Spike 1 (outermost sweeping up)
                val rightWing1 = Path().apply {
                    moveTo(58f * sx, 78f * sy)
                    cubicTo(96f * sx, 76f * sy, 94f * sx, 34f * sy, 88f * sx, 14f * sy)
                    cubicTo(84f * sx, 25f * sy, 78f * sx, 38f * sy, 58f * sx, 48f * sy)
                    cubicTo(74f * sx, 52f * sy, 72f * sx, 64f * sy, 58f * sx, 78f * sy)
                    close()
                }
                drawPath(path = rightWing1, brush = purpleDark)

                // Right Wing Spike 2 (middle)
                val rightWing2 = Path().apply {
                    moveTo(57f * sx, 74f * sy)
                    cubicTo(88f * sx, 68f * sy, 86f * sx, 42f * sy, 80f * sx, 26f * sy)
                    cubicTo(76f * sx, 34f * sy, 72f * sx, 44f * sy, 57f * sx, 52f * sy)
                    close()
                }
                drawPath(path = rightWing2, brush = purpleDark)

                // Right Wing Spike 3 (inner cyan glow)
                val rightWing3 = Path().apply {
                    moveTo(56f * sx, 70f * sy)
                    cubicTo(80f * sx, 62f * sy, 78f * sx, 48f * sy, 72f * sx, 36f * sy)
                    cubicTo(70f * sx, 42f * sy, 68f * sx, 50f * sy, 56f * sx, 56f * sy)
                    close()
                }
                drawPath(path = rightWing3, brush = cosmicCyan)

                // Heavy armor plate base guard support
                val baseLeft = Path().apply {
                    moveTo(50f * sx, 72f * sy)
                    lineTo(34f * sx, 70f * sy)
                    lineTo(40f * sx, 82f * sy)
                    lineTo(50f * sx, 84f * sy)
                    close()
                }
                drawPath(path = baseLeft, brush = purpleDark)

                val baseRight = Path().apply {
                    moveTo(50f * sx, 72f * sy)
                    lineTo(66f * sx, 70f * sy)
                    lineTo(60f * sx, 82f * sy)
                    lineTo(50f * sx, 84f * sy)
                    close()
                }
                drawPath(path = baseRight, brush = purpleDark)

                // Base Glowing Core Diamond Jewel
                val baseDiamond = Path().apply {
                    moveTo(50f * sx, 75f * sy)
                    lineTo(53.5f * sx, 78.5f * sy)
                    lineTo(50f * sx, 82f * sy)
                    lineTo(46.5f * sx, 78.5f * sy)
                    close()
                }
                drawPath(path = baseDiamond, brush = cosmicCyan)
            }
            65 -> {
                // 「Abyss Walker」 - Level 65 (Complex multi-layered swirling vortex storm with central 4-point star)
                translate(50f * sx, 50f * sy) {
                    // Swirling vortex wisps (8 dense outer tendrils)
                    for (i in 0 until 8) {
                        rotate(i * 45f, pivot = Offset.Zero) {
                            val wisp = Path().apply {
                                moveTo(0f, -12f * sy)
                                cubicTo(-22f * sx, -34f * sy, -44f * sx, -12f * sy, -32f * sx, 22f * sy)
                                cubicTo(-18f * sx, -6f * sy, -18f * sx, -6f * sy, 0f, -12f * sy)
                                close()
                            }
                            drawPath(path = wisp, brush = purpleDark)
                        }
                    }

                    // Inner vortex highlights (8 offset bright tendrils)
                    for (i in 0 until 8) {
                        rotate(i * 45f + 22.5f, pivot = Offset.Zero) {
                            val wispCore = Path().apply {
                                moveTo(0f, -8f * sy)
                                cubicTo(-14f * sx, -22f * sy, -28f * sx, -8f * sy, -20f * sx, 14f * sy)
                                cubicTo(-10f * sx, -4f * sy, -10f * sx, -4f * sy, 0f, -8f * sy)
                                close()
                            }
                            drawPath(path = wispCore, brush = purpleLight)
                        }
                    }

                    // Cosmic sparkles orbiting the core
                    for (i in 0 until 6) {
                        val angle = (i * 60f) * (Math.PI / 180f)
                        val radius = (24f + i * 2f) * sx
                        val cx = (kotlin.math.cos(angle) * radius).toFloat()
                        val cy = (kotlin.math.sin(angle) * radius).toFloat()
                        drawCircle(
                            color = if (i % 2 == 0) Color(0xFFC084FC) else Color(0xFF22D3EE),
                            radius = (1.5f + (i % 3) * 0.5f) * sx,
                            center = Offset(cx, cy)
                        )
                    }

                    // Star shadow/glow path for high contrast
                    val starShadow = Path().apply {
                        moveTo(0f, -22f * sy)
                        quadraticTo(5f * sx, -5f * sy, 22f * sx, 0f)
                        quadraticTo(5f * sx, 5f * sy, 0f, 22f * sy)
                        quadraticTo(-5f * sx, 5f * sy, -22f * sx, 0f)
                        quadraticTo(-5f * sx, -5f * sy, 0f, -22f * sy)
                        close()
                    }
                    drawPath(path = starShadow, color = Color(0x9903001C))

                    // 1. Top Point, Left Facet (Brightest, facing light source from Top-Left)
                    val facetTopLeft = Path().apply {
                        moveTo(0f, -18f * sy)
                        lineTo(-4f * sx, -4f * sy)
                        lineTo(0f, -3f * sy)
                        close()
                    }
                    drawPath(path = facetTopLeft, color = Color(0xFFC084FC))

                    // 2. Left Point, Top Facet (Very bright, facing light source)
                    val facetLeftTop = Path().apply {
                        moveTo(-18f * sx, 0f)
                        lineTo(-4f * sx, -4f * sy)
                        lineTo(-3f * sx, 0f)
                        close()
                    }
                    drawPath(path = facetLeftTop, color = Color(0xFF9F67FF))

                    // 3. Top Point, Right Facet (Medium-bright)
                    val facetTopRight = Path().apply {
                        moveTo(0f, -18f * sy)
                        lineTo(4f * sx, -4f * sy)
                        lineTo(0f, -3f * sy)
                        close()
                    }
                    drawPath(path = facetTopRight, color = Color(0xFF8B5CF6))

                    // 4. Left Point, Bottom Facet (Medium)
                    val facetLeftBottom = Path().apply {
                        moveTo(-18f * sx, 0f)
                        lineTo(-4f * sx, 4f * sy)
                        lineTo(-3f * sx, 0f)
                        close()
                    }
                    drawPath(path = facetLeftBottom, color = Color(0xFF7C3AED))

                    // 5. Right Point, Top Facet (Medium-dark)
                    val facetRightTop = Path().apply {
                        moveTo(18f * sx, 0f)
                        lineTo(4f * sx, -4f * sy)
                        lineTo(3f * sx, 0f)
                        close()
                    }
                    drawPath(path = facetRightTop, color = Color(0xFF6D28D9))

                    // 6. Bottom Point, Left Facet (Dark)
                    val facetBottomLeft = Path().apply {
                        moveTo(0f, 18f * sy)
                        lineTo(-4f * sx, 4f * sy)
                        lineTo(0f, 3f * sy)
                        close()
                    }
                    drawPath(path = facetBottomLeft, color = Color(0xFF5B21B6))

                    // 7. Right Point, Bottom Facet (Very dark)
                    val facetRightBottom = Path().apply {
                        moveTo(18f * sx, 0f)
                        lineTo(4f * sx, 4f * sy)
                        lineTo(3f * sx, 0f)
                        close()
                    }
                    drawPath(path = facetRightBottom, color = Color(0xFF4C1D95))

                    // 8. Bottom Point, Right Facet (Darkest)
                    val facetBottomRight = Path().apply {
                        moveTo(0f, 18f * sy)
                        lineTo(4f * sx, 4f * sy)
                        lineTo(0f, 3f * sy)
                        close()
                    }
                    drawPath(path = facetBottomRight, color = Color(0xFF3B0764))

                    // Central deep hollow core diamond
                    val centralCore = Path().apply {
                        moveTo(0f, -3f * sy)
                        lineTo(3f * sx, 0f)
                        lineTo(0f, 3f * sy)
                        lineTo(-3f * sx, 0f)
                        close()
                    }
                    drawPath(path = centralCore, color = Color(0xFF03001C))
                }
            }
            80 -> {
                // 「World Ascendant」 - Level 80 (Radiating 12-pointed cosmic star with nested rotated diamond frames)
                translate(50f * sx, 50f * sy) {
                    // Draw 12 radiating chiseled needles
                    for (i in 0 until 12) {
                        rotate(i * 30f, pivot = Offset.Zero) {
                            val length = when {
                                i % 3 == 0 -> 48f * sy
                                i % 3 == 1 -> 34f * sy
                                else -> 24f * sy
                            }
                            val width = when {
                                i % 3 == 0 -> 4.5f * sx
                                i % 3 == 1 -> 3.2f * sx
                                else -> 2.2f * sx
                            }

                            // Left face
                            val leftFace = Path().apply {
                                moveTo(0f, -length)
                                lineTo(0f, 0f)
                                lineTo(-width, 0f)
                                close()
                            }
                            drawPath(path = leftFace, brush = purpleLight)

                            // Right face
                            val rightFace = Path().apply {
                                moveTo(0f, -length)
                                lineTo(width, 0f)
                                lineTo(0f, 0f)
                                close()
                            }
                            drawPath(path = rightFace, brush = purpleDark)
                        }
                    }

                    // Concentric rotated square frames (Diamond shields)
                    // Outer frame
                    val outerDiamond = Path().apply {
                        moveTo(0f, -32f * sy)
                        lineTo(32f * sx, 0f)
                        lineTo(0f, 32f * sy)
                        lineTo(-32f * sx, 0f)
                        close()
                    }
                    drawPath(path = outerDiamond, brush = cosmicCyan, style = Stroke(width = 1.2f * sx))

                    // Middle frame (Thick)
                    val midDiamond = Path().apply {
                        moveTo(0f, -24f * sy)
                        lineTo(24f * sx, 0f)
                        lineTo(0f, 24f * sy)
                        lineTo(-24f * sx, 0f)
                        close()
                    }
                    drawPath(path = midDiamond, color = Color(0xFFC084FC), style = Stroke(width = 2.4f * sx))

                    // Inner frame
                    val innerDiamond = Path().apply {
                        moveTo(0f, -16f * sy)
                        lineTo(16f * sx, 0f)
                        lineTo(0f, 16f * sy)
                        lineTo(-16f * sx, 0f)
                        close()
                    }
                    drawPath(path = innerDiamond, color = Color.White, style = Stroke(width = 1f * sx))

                    // Central energy core
                    drawCircle(brush = purpleDark, radius = 7f * sx)
                    drawCircle(color = Color.White, radius = 4f * sx)
                }
            }
            100 -> {
                // 「The Honoured One」 - Level 100 (Majestic detailed crown with gold peaks, spires, and epic royal wings)
                // Background massive curved wings (Imperial majesty)
                val leftImperialWing = Path().apply {
                    moveTo(20f * sx, 74f * sy)
                    cubicTo(-8f * sx, 68f * sy, -4f * sx, 26f * sy, 8f * sx, 8f * sy)
                    cubicTo(18f * sx, 24f * sy, 18f * sx, 36f * sy, 20f * sx, 74f * sy)
                    close()
                }
                drawPath(path = leftImperialWing, brush = purpleLight)

                val rightImperialWing = Path().apply {
                    moveTo(80f * sx, 74f * sy)
                    cubicTo(108f * sx, 68f * sy, 104f * sx, 26f * sy, 92f * sx, 8f * sy)
                    cubicTo(82f * sx, 24f * sy, 82f * sx, 36f * sy, 80f * sx, 74f * sy)
                    close()
                }
                drawPath(path = rightImperialWing, brush = purpleDark)

                // Crown Inner backing dark web webbing connects spires
                val webL1 = Path().apply {
                    moveTo(16f * sx, 68f * sy)
                    lineTo(24f * sx, 44f * sy)
                    lineTo(32f * sx, 72f * sy)
                    close()
                }
                drawPath(webL1, brush = purpleDark)

                val webC1 = Path().apply {
                    moveTo(32f * sx, 72f * sy)
                    lineTo(41f * sx, 34f * sy)
                    lineTo(50f * sx, 74f * sy)
                    close()
                }
                drawPath(webC1, brush = purpleDark)

                val webC2 = Path().apply {
                    moveTo(50f * sx, 74f * sy)
                    lineTo(59f * sx, 34f * sy)
                    lineTo(68f * sx, 72f * sy)
                    close()
                }
                drawPath(webC2, brush = purpleDark)

                val webR1 = Path().apply {
                    moveTo(68f * sx, 72f * sy)
                    lineTo(76f * sx, 44f * sy)
                    lineTo(84f * sx, 68f * sy)
                    close()
                }
                drawPath(webR1, brush = purpleDark)

                // Crown Spires (5 chiseled main columns)
                // Spire 1 (Center)
                val spire1L = Path().apply {
                    moveTo(50f * sx, 12f * sy)
                    lineTo(50f * sx, 74f * sy)
                    lineTo(44f * sx, 56f * sy)
                    close()
                }
                drawPath(spire1L, brush = purpleLight)
                val spire1R = Path().apply {
                    moveTo(50f * sx, 12f * sy)
                    lineTo(56f * sx, 56f * sy)
                    lineTo(50f * sx, 74f * sy)
                    close()
                }
                drawPath(spire1R, brush = purpleDark)

                // Spire 2 (Mid-Left)
                val spire2L = Path().apply {
                    moveTo(32f * sx, 26f * sy)
                    lineTo(32f * sx, 72f * sy)
                    lineTo(27f * sx, 58f * sy)
                    close()
                }
                drawPath(spire2L, brush = purpleLight)
                val spire2R = Path().apply {
                    moveTo(32f * sx, 26f * sy)
                    lineTo(37f * sx, 58f * sy)
                    lineTo(32f * sx, 72f * sy)
                    close()
                }
                drawPath(spire2R, brush = purpleDark)

                // Spire 3 (Mid-Right)
                val spire3L = Path().apply {
                    moveTo(68f * sx, 26f * sy)
                    lineTo(68f * sx, 72f * sy)
                    lineTo(63f * sx, 58f * sy)
                    close()
                }
                drawPath(spire3L, brush = purpleLight)
                val spire3R = Path().apply {
                    moveTo(68f * sx, 26f * sy)
                    lineTo(73f * sx, 58f * sy)
                    lineTo(68f * sx, 72f * sy)
                    close()
                }
                drawPath(spire3R, brush = purpleDark)

                // Spire 4 (Outer-Left)
                val spire4L = Path().apply {
                    moveTo(16f * sx, 42f * sy)
                    lineTo(16f * sx, 68f * sy)
                    lineTo(12f * sx, 54f * sy)
                    close()
                }
                drawPath(spire4L, brush = purpleLight)
                val spire4R = Path().apply {
                    moveTo(16f * sx, 42f * sy)
                    lineTo(20f * sx, 54f * sy)
                    lineTo(16f * sx, 68f * sy)
                    close()
                }
                drawPath(spire4R, brush = purpleDark)

                // Spire 5 (Outer-Right)
                val spire5L = Path().apply {
                    moveTo(84f * sx, 42f * sy)
                    lineTo(84f * sx, 68f * sy)
                    lineTo(80f * sx, 54f * sy)
                    close()
                }
                drawPath(spire5L, brush = purpleLight)
                val spire5R = Path().apply {
                    moveTo(84f * sx, 42f * sy)
                    lineTo(88f * sx, 54f * sy)
                    lineTo(84f * sx, 68f * sy)
                    close()
                }
                drawPath(spire5R, brush = purpleDark)

                // Base Arch Band
                val baseBand = Path().apply {
                    moveTo(14f * sx, 74f * sy)
                    cubicTo(35f * sx, 82f * sy, 65f * sx, 82f * sy, 86f * sx, 74f * sy)
                    lineTo(84f * sx, 68f * sy)
                    cubicTo(65f * sx, 76f * sy, 35f * sx, 76f * sy, 16f * sx, 68f * sy)
                    close()
                }
                drawPath(path = baseBand, brush = goldLight)

                // Five Golden Star Ornaments on Base Band
                val baseOrnaments = listOf(26f, 38f, 50f, 62f, 74f)
                for (ox in baseOrnaments) {
                    drawCircle(
                        brush = goldDark,
                        radius = 1.8f * sx,
                        center = Offset(ox * sx, 74.5f * sy)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 0.8f * sx,
                        center = Offset(ox * sx, 74.5f * sy)
                    )
                }

                // Five glowing jewel crown diamonds on Peak Tips
                val gems = listOf(
                    Offset(50f * sx, 12f * sy),
                    Offset(32f * sx, 26f * sy),
                    Offset(68f * sx, 26f * sy),
                    Offset(18f * sx, 42f * sy),
                    Offset(82f * sx, 42f * sy)
                )
                for (gem in gems) {
                    val gemPath = Path().apply {
                        moveTo(gem.x, gem.y - 4f * sy)
                        lineTo(gem.x + 3f * sx, gem.y)
                        lineTo(gem.x, gem.y + 4f * sy)
                        lineTo(gem.x - 3f * sx, gem.y)
                        close()
                    }
                    drawPath(path = gemPath, brush = goldLight)
                    drawCircle(
                        color = Color.White,
                        radius = 1f * sx,
                        center = gem
                    )
                }

                // Sovereign Hanging Imperial Core Gem at Bottom Center
                val bottomHangingGem = Path().apply {
                    moveTo(50f * sx, 81f * sy)
                    lineTo(54f * sx, 86.5f * sy)
                    lineTo(50f * sx, 92f * sy)
                    lineTo(46f * sx, 86.5f * sy)
                    close()
                }
                drawPath(path = bottomHangingGem, brush = cosmicCyan)
                drawCircle(
                    color = Color.White,
                    radius = 1.2f * sx,
                    center = Offset(50f * sx, 86.5f * sy)
                )
            }
            else -> {
                val fallbackCrest = Path().apply {
                    moveTo(50f * sx, 15f * sy)
                    lineTo(80f * sx, 45f * sy)
                    lineTo(50f * sx, 75f * sy)
                    lineTo(20f * sx, 45f * sy)
                    close()
                }
                drawPath(path = fallbackCrest, brush = purpleLight)
            }
        }
    }
}

@Composable
fun LevelRewardDialog(
    level: Int,
    title: String,
    onFinished: () -> Unit
) {
    val backgroundAlpha = remember { Animatable(0f) }
    val systemAlpha = remember { Animatable(0f) }
    val levelRewardAlpha = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(0f) }
    val emblemAlpha = remember { Animatable(0f) }
    val levelReachedAlpha = remember { Animatable(0f) }
    val titleAcquiredAlpha = remember { Animatable(0f) }
    val titleTextAlpha = remember { Animatable(0f) }
    val rewardAlpha = remember { Animatable(0f) }

    val particles = remember { mutableStateListOf<TitleParticle>() }
    var particleTick by remember { mutableStateOf(0) }

    // Infinite transitions for glowing/pulsing effects
    val infiniteTransition = rememberInfiniteTransition(label = "emblem_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val pulseGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    LaunchedEffect(Unit) {
        // Sequential animation sequence
        // 1. Darken screen
        backgroundAlpha.animateTo(0.96f, animationSpec = tween(450))

        // 2. SYSTEM appears
        systemAlpha.animateTo(1f, animationSpec = tween(400))

        // 3. LEVEL REWARD subtitle
        levelRewardAlpha.animateTo(1f, animationSpec = tween(400))

        // 4. Emblem scale & alpha
        launch {
            emblemScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.65f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        emblemAlpha.animateTo(1f, animationSpec = tween(500))

        // 5. Level XX Reached
        levelReachedAlpha.animateTo(1f, animationSpec = tween(400))

        // 6. New Title Acquired
        titleAcquiredAlpha.animateTo(1f, animationSpec = tween(400))

        // 7. Title text
        titleTextAlpha.animateTo(1f, animationSpec = tween(500))

        // 8. Reward block
        rewardAlpha.animateTo(1f, animationSpec = tween(400))

        // Wait on the full-screen cinematic screen for 2200 milliseconds before completing
        delay(2200)
        onFinished()
    }

    // Continuous floating particle/ember animation loop
    LaunchedEffect(Unit) {
        val colors = listOf(Color(0xFF9E77FA), Color(0xFF06B6D4), Color.White, Color(0xFFE8D5FF))
        while (true) {
            if (emblemScale.value > 0.4f) {
                // Spawn 1-2 embers from the bottom of the emblem
                repeat(2) {
                    val angle = (Math.random() * 2 * Math.PI).toFloat()
                    val distance = (Math.random() * 22f).toFloat()
                    // Spawn near the center
                    val px = 50f + kotlin.math.cos(angle) * distance
                    val py = 50f + kotlin.math.sin(angle) * distance

                    // Velocity: rising upwards, slow drift
                    val pvx = (kotlin.math.cos(angle) * 0.4f + (Math.random() - 0.5f) * 0.6f).toFloat()
                    val pvy = (-1.2f - Math.random() * 1.8f).toFloat()

                    particles.add(
                        TitleParticle(
                            x = px,
                            y = py,
                            vx = pvx,
                            vy = pvy,
                            alpha = 0.8f + (Math.random() * 0.2f).toFloat(),
                            size = (1.5f + Math.random() * 3f).toFloat(),
                            color = colors.random()
                        )
                    )
                }
            }

            // Update positions and fade out
            val iterator = particles.iterator()
            while (iterator.hasNext()) {
                val p = iterator.next()
                p.x += p.vx
                p.y += p.vy
                p.alpha -= 0.018f
                if (p.alpha <= 0f || p.y < -15f || p.x < -15f || p.x > 115f) {
                    iterator.remove()
                }
            }

            particleTick++
            kotlinx.coroutines.delay(20)
        }
    }

    Dialog(
        onDismissRequest = {},
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF020205).copy(alpha = backgroundAlpha.value))
                .windowInsetsPadding(WindowInsets.displayCutout)
                .navigationBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Main content column stretching vertically to take the screen space
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // TOP HEADER BLOCK
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text(
                        text = "SYSTEM",
                        color = Color(0xFF7C3AED).copy(alpha = systemAlpha.value),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 6.sp,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = Shadow(
                                color = Color(0xFF7C3AED).copy(alpha = 0.5f),
                                offset = Offset(0f, 0f),
                                blurRadius = 10f
                            )
                        )
                    )

                    Text(
                        text = "LEVEL REWARD",
                        color = Color(0xFFE2E8F0).copy(alpha = levelRewardAlpha.value),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 3.sp,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = Shadow(
                                color = Color(0xFF8D6EFD).copy(alpha = 0.6f),
                                offset = Offset(0f, 0f),
                                blurRadius = 16f
                            )
                        )
                    )
                }

                // CENTER EMBLEM BLOCK
                Box(
                    modifier = Modifier
                        .fillMaxHeight(0.38f)
                        .aspectRatio(1f)
                        .graphicsLayer(
                            scaleX = emblemScale.value * pulseScale,
                            scaleY = emblemScale.value * pulseScale,
                            alpha = emblemAlpha.value
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Radial neon purple flare behind
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.9f)
                            .drawBehind {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF7C3AED).copy(alpha = emblemAlpha.value * pulseGlowAlpha * 0.45f),
                                            Color(0xFF00F0FF).copy(alpha = emblemAlpha.value * pulseGlowAlpha * 0.15f),
                                            Color.Transparent
                                        ),
                                        center = center,
                                        radius = size.minDimension * 0.65f
                                    )
                                )
                            }
                    )

                    // Title Emblem
                    TitleEmblem(
                        level = level,
                        modifier = Modifier.fillMaxSize(0.72f)
                    )

                    // Ember Particle Overlay
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val t = particleTick
                        for (p in particles) {
                            if (p.alpha > 0f) {
                                drawCircle(
                                    color = p.color.copy(alpha = p.alpha),
                                    radius = p.size.dp.toPx(),
                                    center = Offset(p.x * size.width / 100f, p.y * size.height / 100f)
                                )
                            }
                        }
                    }
                }

                // ACQUIRED INFO BLOCK
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Level $level Reached",
                        color = Color(0xFF94A3B8).copy(alpha = levelReachedAlpha.value),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = "New Title Acquired",
                        color = Color(0xFFCBD5E1).copy(alpha = titleAcquiredAlpha.value),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )

                    val formattedTitle = if (title.startsWith("「") && title.endsWith("」")) {
                        title
                    } else {
                        "「$title」"
                    }

                    val titleGradient = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFC084FC), Color(0xFFE8D5FF), Color(0xFF818CF8))
                    )
                    Text(
                        text = formattedTitle,
                        style = androidx.compose.ui.text.TextStyle(
                            brush = titleGradient,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            shadow = Shadow(
                                color = Color(0xFFC084FC).copy(alpha = 0.8f),
                                offset = Offset(0f, 0f),
                                blurRadius = 24f
                            )
                        ),
                        modifier = Modifier
                            .graphicsLayer(alpha = titleTextAlpha.value)
                            .padding(vertical = 4.dp)
                    )
                }

                // REWARD COMPONENT
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .graphicsLayer(alpha = rewardAlpha.value)
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFF3B2E6F), Color(0xFF1D1F30))
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .background(Color(0xFF0B071E).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 32.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "REWARD",
                        color = Color(0xFFA78BFA),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        com.example.ui.components.MonarchCoin(
                            size = 28.dp,
                            glow = true
                        )
                        Text(
                            text = "+500 Coins",
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                // Bottom spacer to offset the top header nicely and keep things vertically balanced
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun EquipTitleDialog(
    title: String,
    onLater: () -> Unit,
    onEquip: () -> Unit
) {
    val titleDisplay = if (title.startsWith("「") && title.endsWith("」")) {
        title
    } else {
        "「$title」"
    }

    Dialog(
        onDismissRequest = onLater,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF020205).copy(alpha = 0.85f))
                .windowInsetsPadding(WindowInsets.displayCutout)
                .navigationBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Dim SYSTEM Header at the very top
                Text(
                    text = "SYSTEM",
                    color = Color(0xFF7C3AED).copy(alpha = 0.25f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 6.sp,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(
                            color = Color(0xFF7C3AED).copy(alpha = 0.2f),
                            offset = Offset(0f, 0f),
                            blurRadius = 6f
                        )
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Glowing Container/Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(24.dp),
                            spotColor = Color(0xFF8D6EFD).copy(alpha = 0.3f),
                            ambientColor = Color(0xFF8D6EFD).copy(alpha = 0.1f)
                        )
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF141221),
                                    Color(0xFF0B0A14)
                                )
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF8D6EFD).copy(alpha = 0.4f),
                                    Color(0xFF1D1F30).copy(alpha = 0.8f)
                                )
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "New Title Acquired",
                            color = Color(0xFF94A3B8),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        val titleGradient = Brush.horizontalGradient(
                            colors = listOf(Color(0xFFC084FC), Color(0xFFE8D5FF), Color(0xFF818CF8))
                        )
                        Text(
                            text = titleDisplay,
                            style = androidx.compose.ui.text.TextStyle(
                                brush = titleGradient,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                shadow = Shadow(
                                    color = Color(0xFF8D6EFD).copy(alpha = 0.8f),
                                    offset = Offset(0f, 0f),
                                    blurRadius = 24f
                                )
                            ),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Text(
                            text = "Equip this title now?",
                            color = Color(0xFF93C5FD),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                // Action Buttons Row below the glowing container
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Later Button
                    OutlinedButton(
                        onClick = onLater,
                        border = BorderStroke(
                            width = 1.5.dp,
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFF3B2E6F).copy(alpha = 0.8f), Color(0xFF1D1F30).copy(alpha = 0.8f))
                            )
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF94A3B8),
                            containerColor = Color(0xFF0F0F1A).copy(alpha = 0.8f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Text(
                            text = "Later",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    // Equip Button
                    Button(
                        onClick = onEquip,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF8D6EFD),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(52.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(12.dp),
                                spotColor = Color(0xFF8D6EFD),
                                ambientColor = Color(0xFF8D6EFD)
                            )
                    ) {
                        Text(
                            text = "Equip",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}
