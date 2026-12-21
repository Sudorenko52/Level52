package com.example.features.workspace

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.PriorityTask
import com.example.database.VaultNoteEntity
import com.example.database.WorkspaceGoalEntity
import com.example.database.WorkspaceIdeaEntity
import com.example.database.WorkspaceProjectEntity
import com.example.database.WorkspaceResourceEntity
import com.example.features.vault.VaultNoteEditor
import com.example.viewmodels.WorkspaceSection
import com.example.viewmodels.WorkspaceUiState

private sealed interface WorkspaceInternalRoute {
    data class MainTab(val section: WorkspaceSection) : WorkspaceInternalRoute
    data class ProjectDetail(val projectId: String) : WorkspaceInternalRoute
    data class MoreScreen(val destination: WorkspaceMoreDestination) : WorkspaceInternalRoute
}

@Composable
fun WorkspaceScreen(
    uiState: WorkspaceUiState,
    initialSelectedProjectId: String? = null,
    onSelectedProjectChanged: (String?) -> Unit = {},
    onBack: () -> Unit,
    onOpenAllTasks: () -> Unit,
    onOpenProjectTasks: (String) -> Unit,
    onOpenProjectNotes: (String) -> Unit,
    onOpenWealth: () -> Unit,
    onToggleTask: (String) -> Unit,
    onOpenTaskDialog: (PriorityTask?, String?) -> Unit,
    onSaveNewNote: (title: String, content: String, category: String, projectId: String?) -> Unit,
    onCreateProject: (
        title: String,
        subtitle: String,
        category: String,
        description: String,
        status: String,
        priority: String,
        deadline: String,
        owner: String,
        tagsCsv: String,
        iconName: String,
        colorHex: Long,
        manualProgress: Int?
    ) -> Unit,
    onUpdateProject: (WorkspaceProjectEntity) -> Unit,
    onDeleteProject: (String) -> Unit,
    onUpdateProjectStreamProgress: (WorkspaceProjectEntity, String, Int) -> Unit,
    onUpdateProjectCollaborators: (WorkspaceProjectEntity, List<String>) -> Unit,
    onCreateGoal: (title: String, desc: String, projectId: String?, progress: Int, deadline: String) -> Unit,
    onUpdateGoal: (WorkspaceGoalEntity) -> Unit,
    onToggleGoalCompleted: (WorkspaceGoalEntity) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onCreateIdea: (title: String, desc: String, category: String, status: String, projectId: String?) -> Unit,
    onUpdateIdea: (WorkspaceIdeaEntity) -> Unit,
    onDeleteIdea: (String) -> Unit,
    onCreateResource: (title: String, desc: String, urlOrRef: String, category: String, projectId: String?) -> Unit,
    onUpdateResource: (WorkspaceResourceEntity) -> Unit,
    onDeleteResource: (String) -> Unit,
    onUpdateSearchQuery: (String) -> Unit,
    onUpdateSettings: (com.example.viewmodels.WorkspaceSettingsState) -> Unit,
    onExportBackupJson: suspend () -> String,
    onTriggerManualSync: () -> Unit
) {
    var route by remember(initialSelectedProjectId) {
        mutableStateOf<WorkspaceInternalRoute>(
            if (initialSelectedProjectId != null) {
                WorkspaceInternalRoute.ProjectDetail(initialSelectedProjectId)
            } else {
                WorkspaceInternalRoute.MainTab(WorkspaceSection.OVERVIEW)
            }
        )
    }

    LaunchedEffect(route) {
        onSelectedProjectChanged((route as? WorkspaceInternalRoute.ProjectDetail)?.projectId)
    }

    var showSearch by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }

    // Dialog states
    var showProjectDialog by remember { mutableStateOf(false) }
    var editingProject by remember { mutableStateOf<WorkspaceProjectEntity?>(null) }

    var showGoalDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<WorkspaceGoalEntity?>(null) }
    var goalDefaultProjectId by remember { mutableStateOf<String?>(null) }

    var showIdeaDialog by remember { mutableStateOf(false) }
    var editingIdea by remember { mutableStateOf<WorkspaceIdeaEntity?>(null) }
    var ideaDefaultProjectId by remember { mutableStateOf<String?>(null) }

    var showResourceDialog by remember { mutableStateOf(false) }
    var editingResource by remember { mutableStateOf<WorkspaceResourceEntity?>(null) }
    var resourceDefaultProjectId by remember { mutableStateOf<String?>(null) }

    var showQuickNoteDialog by remember { mutableStateOf(false) }
    var noteDefaultProjectId by remember { mutableStateOf<String?>(null) }

    val projects = remember(uiState.projectSummaries) { uiState.projectSummaries.map { it.project } }
    val projectTitleMap = remember(projects) { projects.associate { it.id to it.title } }

    fun handleInternalBack() {
        when (val r = route) {
            is WorkspaceInternalRoute.ProjectDetail -> {
                route = WorkspaceInternalRoute.MainTab(WorkspaceSection.PROJECTS)
            }
            is WorkspaceInternalRoute.MoreScreen -> {
                route = WorkspaceInternalRoute.MainTab(WorkspaceSection.OVERVIEW)
            }
            is WorkspaceInternalRoute.MainTab -> {
                if (r.section != WorkspaceSection.OVERVIEW) {
                    route = WorkspaceInternalRoute.MainTab(WorkspaceSection.OVERVIEW)
                } else {
                    onBack()
                }
            }
        }
    }

    BackHandler {
        handleInternalBack()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        WorkspaceAtmosphericBackground()

        val topSafePadding = com.example.ui.components.getTopSafePadding(8.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = topSafePadding, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Action Row (< Back | LevelUP | Search + More)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { handleInternalBack() },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(WorkspaceColors.SurfaceElevated.copy(alpha = 0.85f))
                        .border(1.dp, WorkspaceColors.Border, CircleShape)
                        .testTag("workspace_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = WorkspaceColors.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "LevelUP",
                    color = WorkspaceColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = {
                            showSearch = !showSearch
                            if (!showSearch) onUpdateSearchQuery("")
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(WorkspaceColors.SurfaceElevated.copy(alpha = 0.85f))
                            .border(
                                1.dp,
                                if (showSearch) WorkspaceColors.NeonGreen else WorkspaceColors.Border,
                                CircleShape
                            )
                            .testTag("workspace_search_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Workspace",
                            tint = if (showSearch) WorkspaceColors.NeonGreen else WorkspaceColors.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { showMoreSheet = true },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(WorkspaceColors.SurfaceElevated.copy(alpha = 0.85f))
                            .border(1.dp, WorkspaceColors.Border, CircleShape)
                            .testTag("workspace_more_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Workspace More",
                            tint = WorkspaceColors.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Hero Header: WORKSPACE + subtitle
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = WorkspaceColors.TextPrimary, fontWeight = FontWeight.Black)) {
                            append("WORK")
                        }
                        withStyle(SpanStyle(color = WorkspaceColors.NeonGreen, fontWeight = FontWeight.Black)) {
                            append("SPACE")
                        }
                    },
                    fontSize = 31.sp,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Your personal command center",
                    color = WorkspaceColors.TextSecondary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Collapsible Search Input
            AnimatedVisibility(visible = showSearch) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onUpdateSearchQuery,
                        placeholder = { Text("Search projects, tasks, notes, goals, ideas...", color = WorkspaceColors.TextMuted, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = WorkspaceColors.NeonGreen) },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onUpdateSearchQuery("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear Search", tint = WorkspaceColors.TextMuted)
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_workspace_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WorkspaceColors.NeonGreen,
                            unfocusedBorderColor = WorkspaceColors.Border,
                            focusedContainerColor = WorkspaceColors.Surface,
                            unfocusedContainerColor = WorkspaceColors.Surface,
                            focusedTextColor = WorkspaceColors.TextPrimary,
                            unfocusedTextColor = WorkspaceColors.TextPrimary
                        )
                    )

                    if (uiState.searchQuery.isNotBlank()) {
                        WorkspaceSearchResultsCard(
                            query = uiState.searchQuery,
                            uiState = uiState,
                            onOpenProject = { projId ->
                                onUpdateSearchQuery("")
                                showSearch = false
                                route = WorkspaceInternalRoute.ProjectDetail(projId)
                            },
                            onOpenTask = { task ->
                                onOpenTaskDialog(task, task.projectId)
                            },
                            onOpenGoals = {
                                onUpdateSearchQuery("")
                                showSearch = false
                                route = WorkspaceInternalRoute.MainTab(WorkspaceSection.GOALS)
                            },
                            onOpenIdeas = {
                                onUpdateSearchQuery("")
                                showSearch = false
                                route = WorkspaceInternalRoute.MainTab(WorkspaceSection.IDEAS)
                            },
                            onOpenResources = {
                                onUpdateSearchQuery("")
                                showSearch = false
                                route = WorkspaceInternalRoute.MainTab(WorkspaceSection.RESOURCES)
                            }
                        )
                    }
                }
            }

            // Top 6-tile Navigation Strip: Overview | Projects | Goals | Ideas | Resources | More
            val currentMainSection = (route as? WorkspaceInternalRoute.MainTab)?.section
            val isMoreActive = route is WorkspaceInternalRoute.MoreScreen
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WorkspaceTopNavTile(
                    label = "Overview",
                    icon = Icons.Default.Home,
                    selected = currentMainSection == WorkspaceSection.OVERVIEW,
                    tag = "ws_tab_overview",
                    modifier = Modifier.weight(1f),
                    onClick = { route = WorkspaceInternalRoute.MainTab(WorkspaceSection.OVERVIEW) }
                )
                WorkspaceTopNavTile(
                    label = "Projects",
                    icon = Icons.Default.Folder,
                    selected = currentMainSection == WorkspaceSection.PROJECTS || route is WorkspaceInternalRoute.ProjectDetail,
                    tag = "ws_tab_projects",
                    modifier = Modifier.weight(1f),
                    onClick = { route = WorkspaceInternalRoute.MainTab(WorkspaceSection.PROJECTS) }
                )
                WorkspaceTopNavTile(
                    label = "Goals",
                    icon = Icons.Default.TrackChanges,
                    selected = currentMainSection == WorkspaceSection.GOALS,
                    tag = "ws_tab_goals",
                    modifier = Modifier.weight(1f),
                    onClick = { route = WorkspaceInternalRoute.MainTab(WorkspaceSection.GOALS) }
                )
                WorkspaceTopNavTile(
                    label = "Ideas",
                    icon = Icons.Default.Lightbulb,
                    selected = currentMainSection == WorkspaceSection.IDEAS,
                    tag = "ws_tab_ideas",
                    modifier = Modifier.weight(1f),
                    onClick = { route = WorkspaceInternalRoute.MainTab(WorkspaceSection.IDEAS) }
                )
                WorkspaceTopNavTile(
                    label = "Res.",
                    icon = Icons.Default.FolderCopy,
                    selected = currentMainSection == WorkspaceSection.RESOURCES,
                    tag = "ws_tab_resources",
                    modifier = Modifier.weight(1f),
                    onClick = { route = WorkspaceInternalRoute.MainTab(WorkspaceSection.RESOURCES) }
                )
                WorkspaceTopNavTile(
                    label = "More",
                    icon = Icons.Default.GridView,
                    selected = isMoreActive,
                    tag = "ws_tab_more",
                    modifier = Modifier.weight(1f),
                    onClick = { showMoreSheet = true }
                )
            }

            // Content Area
            when (val r = route) {
                is WorkspaceInternalRoute.MainTab -> {
                    when (r.section) {
                        WorkspaceSection.OVERVIEW -> {
                            WorkspaceOverviewTab(
                                uiState = uiState,
                                onOpenProject = { projId ->
                                    route = WorkspaceInternalRoute.ProjectDetail(projId)
                                },
                                onNewProjectClick = {
                                    editingProject = null
                                    showProjectDialog = true
                                },
                                onToggleTask = onToggleTask,
                                onOpenTask = { task -> onOpenTaskDialog(task, task.projectId) },
                                onOpenAllTasks = onOpenAllTasks,
                                onQuickCaptureTask = { onOpenTaskDialog(null, null) },
                                onQuickCaptureNote = {
                                    noteDefaultProjectId = null
                                    showQuickNoteDialog = true
                                },
                                onQuickCaptureIdea = {
                                    editingIdea = null
                                    ideaDefaultProjectId = null
                                    showIdeaDialog = true
                                },
                                onViewAllGoals = {
                                    route = WorkspaceInternalRoute.MainTab(WorkspaceSection.GOALS)
                                },
                                onToggleGoal = onToggleGoalCompleted,
                                onOpenGoal = { goal ->
                                    editingGoal = goal
                                    goalDefaultProjectId = goal.projectId
                                    showGoalDialog = true
                                },
                                onOpenFinance = onOpenWealth,
                                onOpenCalendar = {
                                    route = WorkspaceInternalRoute.MoreScreen(WorkspaceMoreDestination.CALENDAR)
                                }
                            )
                        }

                        WorkspaceSection.PROJECTS -> {
                            WorkspaceProjectsTab(
                                summaries = uiState.projectSummaries,
                                onOpenProject = { projId ->
                                    route = WorkspaceInternalRoute.ProjectDetail(projId)
                                },
                                onNewProject = {
                                    editingProject = null
                                    showProjectDialog = true
                                }
                            )
                        }

                        WorkspaceSection.GOALS -> {
                            WorkspaceGoalsTab(
                                goals = uiState.goals,
                                projectTitleMap = projectTitleMap,
                                onNewGoal = {
                                    editingGoal = null
                                    goalDefaultProjectId = null
                                    showGoalDialog = true
                                },
                                onToggleGoal = onToggleGoalCompleted,
                                onEditGoal = { goal ->
                                    editingGoal = goal
                                    goalDefaultProjectId = goal.projectId
                                    showGoalDialog = true
                                },
                                onDeleteGoal = onDeleteGoal
                            )
                        }

                        WorkspaceSection.IDEAS -> {
                            WorkspaceIdeasTab(
                                ideas = uiState.ideas,
                                projectTitleMap = projectTitleMap,
                                onNewIdea = {
                                    editingIdea = null
                                    ideaDefaultProjectId = null
                                    showIdeaDialog = true
                                },
                                onEditIdea = { idea ->
                                    editingIdea = idea
                                    ideaDefaultProjectId = idea.projectId
                                    showIdeaDialog = true
                                },
                                onCycleStatus = { idea ->
                                    val next = when (idea.status) {
                                        "NEW" -> "IN_PROGRESS"
                                        "IN_PROGRESS" -> "ARCHIVED"
                                        else -> "NEW"
                                    }
                                    onUpdateIdea(idea.copy(status = next))
                                },
                                onDeleteIdea = onDeleteIdea
                            )
                        }

                        WorkspaceSection.RESOURCES -> {
                            WorkspaceResourcesTab(
                                resources = uiState.resources,
                                projectTitleMap = projectTitleMap,
                                onNewResource = {
                                    editingResource = null
                                    resourceDefaultProjectId = null
                                    showResourceDialog = true
                                },
                                onEditResource = { res ->
                                    editingResource = res
                                    resourceDefaultProjectId = res.projectId
                                    showResourceDialog = true
                                },
                                onDeleteResource = onDeleteResource
                            )
                        }
                    }
                }

                is WorkspaceInternalRoute.ProjectDetail -> {
                    val summary = uiState.projectSummaries.find { it.project.id == r.projectId }
                    if (summary == null) {
                        LaunchedEffect(r.projectId) {
                            route = WorkspaceInternalRoute.MainTab(WorkspaceSection.PROJECTS)
                        }
                    } else {
                        val pId = summary.project.id
                        ProjectDetailScreen(
                            summary = summary,
                            linkedTasks = uiState.allTasks.filter { it.projectId == pId },
                            linkedNotes = uiState.allNotes.filter { it.projectId == pId },
                            linkedGoals = uiState.goals.filter { it.projectId == pId },
                            linkedIdeas = uiState.ideas.filter { it.projectId == pId && it.status != "ARCHIVED" },
                            linkedResources = uiState.resources.filter { it.projectId == pId },
                            onBack = { route = WorkspaceInternalRoute.MainTab(WorkspaceSection.PROJECTS) },
                            onEditProject = {
                                editingProject = summary.project
                                showProjectDialog = true
                            },
                            onOpenTasks = { onOpenProjectTasks(pId) },
                            onOpenNotes = { onOpenProjectNotes(pId) },
                            onAddTask = { onOpenTaskDialog(null, pId) },
                            onToggleTask = onToggleTask,
                            onOpenTask = { task -> onOpenTaskDialog(task, task.projectId ?: pId) },
                            onAddNote = {
                                noteDefaultProjectId = pId
                                showQuickNoteDialog = true
                            },
                            onAddGoal = {
                                editingGoal = null
                                goalDefaultProjectId = pId
                                showGoalDialog = true
                            },
                            onToggleGoal = onToggleGoalCompleted,
                            onEditGoal = { g ->
                                editingGoal = g
                                goalDefaultProjectId = pId
                                showGoalDialog = true
                            },
                            onDeleteGoal = onDeleteGoal,
                            onAddIdea = {
                                editingIdea = null
                                ideaDefaultProjectId = pId
                                showIdeaDialog = true
                            },
                            onEditIdea = { idea ->
                                editingIdea = idea
                                ideaDefaultProjectId = pId
                                showIdeaDialog = true
                            },
                            onCycleIdeaStatus = { idea ->
                                val next = when (idea.status) {
                                    "NEW" -> "IN_PROGRESS"
                                    "IN_PROGRESS" -> "ARCHIVED"
                                    else -> "NEW"
                                }
                                onUpdateIdea(idea.copy(status = next))
                            },
                            onDeleteIdea = onDeleteIdea,
                            onAddResource = {
                                editingResource = null
                                resourceDefaultProjectId = pId
                                showResourceDialog = true
                            },
                            onEditResource = { res ->
                                editingResource = res
                                resourceDefaultProjectId = pId
                                showResourceDialog = true
                            },
                            onDeleteResource = onDeleteResource,
                            onUpdateStreamProgress = onUpdateProjectStreamProgress,
                            onOpenTeamSharing = {
                                route = WorkspaceInternalRoute.MoreScreen(WorkspaceMoreDestination.TEAM_SHARING)
                            }
                        )
                    }
                }

                is WorkspaceInternalRoute.MoreScreen -> {
                    when (r.destination) {
                        WorkspaceMoreDestination.CALENDAR -> {
                            WorkspaceCalendarScreen(
                                events = uiState.calendarEvents,
                                onBack = { route = WorkspaceInternalRoute.MainTab(WorkspaceSection.OVERVIEW) },
                                onAddTask = { onOpenTaskDialog(null, null) },
                                onToggleTask = onToggleTask,
                                onOpenTask = { task -> onOpenTaskDialog(task, task.projectId) }
                            )
                        }
                        WorkspaceMoreDestination.RESOURCES -> {
                            LaunchedEffect(Unit) {
                                route = WorkspaceInternalRoute.MainTab(WorkspaceSection.RESOURCES)
                            }
                        }
                        WorkspaceMoreDestination.TEAM_SHARING -> {
                            WorkspaceTeamScreen(
                                summaries = uiState.projectSummaries,
                                onBack = { route = WorkspaceInternalRoute.MainTab(WorkspaceSection.OVERVIEW) },
                                onUpdateCollaborators = onUpdateProjectCollaborators
                            )
                        }
                        WorkspaceMoreDestination.ARCHIVE -> {
                            WorkspaceArchiveScreen(
                                archivedProjects = uiState.projectSummaries.filter { it.project.status == "ARCHIVED" },
                                archivedIdeas = uiState.ideas.filter { it.status == "ARCHIVED" },
                                onBack = { route = WorkspaceInternalRoute.MainTab(WorkspaceSection.OVERVIEW) },
                                onRestoreProject = { onUpdateProject(it.copy(status = "ACTIVE")) },
                                onDeleteProject = onDeleteProject,
                                onRestoreIdea = { onUpdateIdea(it.copy(status = "NEW")) },
                                onDeleteIdea = onDeleteIdea
                            )
                        }
                        WorkspaceMoreDestination.SETTINGS -> {
                            WorkspaceSettingsScreen(
                                settings = uiState.settings,
                                onBack = { route = WorkspaceInternalRoute.MainTab(WorkspaceSection.OVERVIEW) },
                                onUpdateSettings = onUpdateSettings
                            )
                        }
                        WorkspaceMoreDestination.EXPORT_BACKUP -> {
                            WorkspaceExportBackupScreen(
                                lastBackupTimestamp = uiState.settings.lastBackupTimestamp,
                                onBack = { route = WorkspaceInternalRoute.MainTab(WorkspaceSection.OVERVIEW) },
                                onExportJson = onExportBackupJson
                            )
                        }
                        WorkspaceMoreDestination.SYNC -> {
                            WorkspaceSyncScreen(
                                uiState = uiState,
                                onBack = { route = WorkspaceInternalRoute.MainTab(WorkspaceSection.OVERVIEW) },
                                onTriggerSync = onTriggerManualSync
                            )
                        }
                    }
                }
            }
        }

        if (showMoreSheet) {
            WorkspaceMoreBottomSheet(
                onDismiss = { showMoreSheet = false },
                onSelect = { dest ->
                    if (dest == WorkspaceMoreDestination.RESOURCES) {
                        route = WorkspaceInternalRoute.MainTab(WorkspaceSection.RESOURCES)
                    } else {
                        route = WorkspaceInternalRoute.MoreScreen(dest)
                    }
                }
            )
        }

        if (showProjectDialog) {
            ProjectEditorDialog(
                initialProject = editingProject,
                onDismiss = { showProjectDialog = false },
                onSave = { title, subtitle, cat, desc, status, priority, deadline, owner, tags, icon, color, manualProg ->
                    val existing = editingProject
                    if (existing == null) {
                        onCreateProject(title, subtitle, cat, desc, status, priority, deadline, owner, tags, icon, color, manualProg)
                    } else {
                        onUpdateProject(
                            existing.copy(
                                title = title.trim(),
                                subtitle = subtitle.trim().ifBlank { cat.trim() },
                                category = cat.trim(),
                                description = desc.trim(),
                                status = status,
                                priority = priority,
                                deadline = deadline.trim(),
                                owner = owner.trim(),
                                tagsCsv = tags.trim(),
                                iconName = icon,
                                colorHex = color,
                                manualProgress = manualProg
                            )
                        )
                    }
                    showProjectDialog = false
                },
                onDelete = editingProject?.let { existing ->
                    {
                        onDeleteProject(existing.id)
                        showProjectDialog = false
                        if ((route as? WorkspaceInternalRoute.ProjectDetail)?.projectId == existing.id) {
                            route = WorkspaceInternalRoute.MainTab(WorkspaceSection.PROJECTS)
                        }
                    }
                }
            )
        }

        if (showGoalDialog) {
            GoalEditorDialog(
                initialGoal = editingGoal,
                projects = projects,
                defaultProjectId = goalDefaultProjectId,
                onDismiss = { showGoalDialog = false },
                onSave = { title, desc, projId, progress, deadline ->
                    val existing = editingGoal
                    if (existing == null) {
                        onCreateGoal(title, desc, projId, progress, deadline)
                    } else {
                        onUpdateGoal(
                            existing.copy(
                                title = title.trim(),
                                description = desc.trim(),
                                projectId = projId,
                                progressPercent = progress,
                                isCompleted = progress >= 100,
                                deadline = deadline.trim()
                            )
                        )
                    }
                    showGoalDialog = false
                },
                onDelete = editingGoal?.let { existing ->
                    {
                        onDeleteGoal(existing.id)
                        showGoalDialog = false
                    }
                }
            )
        }

        if (showIdeaDialog) {
            IdeaEditorDialog(
                initialIdea = editingIdea,
                projects = projects,
                defaultProjectId = ideaDefaultProjectId,
                onDismiss = { showIdeaDialog = false },
                onSave = { title, desc, cat, status, projId ->
                    val existing = editingIdea
                    if (existing == null) {
                        onCreateIdea(title, desc, cat, status, projId)
                    } else {
                        onUpdateIdea(
                            existing.copy(
                                title = title.trim(),
                                description = desc.trim(),
                                category = cat,
                                status = status,
                                projectId = projId
                            )
                        )
                    }
                    showIdeaDialog = false
                },
                onDelete = editingIdea?.let { existing ->
                    {
                        onDeleteIdea(existing.id)
                        showIdeaDialog = false
                    }
                }
            )
        }

        if (showResourceDialog) {
            ResourceEditorDialog(
                initialResource = editingResource,
                projects = projects,
                defaultProjectId = resourceDefaultProjectId,
                onDismiss = { showResourceDialog = false },
                onSave = { title, desc, urlOrRef, cat, projId ->
                    val existing = editingResource
                    if (existing == null) {
                        onCreateResource(title, desc, urlOrRef, cat, projId)
                    } else {
                        onUpdateResource(
                            existing.copy(
                                title = title.trim(),
                                description = desc.trim(),
                                urlOrRef = urlOrRef.trim(),
                                category = cat,
                                projectId = projId
                            )
                        )
                    }
                    showResourceDialog = false
                },
                onDelete = editingResource?.let { existing ->
                    {
                        onDeleteResource(existing.id)
                        showResourceDialog = false
                    }
                }
            )
        }

        if (showQuickNoteDialog) {
            VaultNoteEditor(
                initialNote = null,
                onDismiss = { showQuickNoteDialog = false },
                onSave = { title, content, category, projId ->
                    onSaveNewNote(title, content, category, projId)
                    showQuickNoteDialog = false
                },
                availableProjects = projects,
                defaultProjectId = noteDefaultProjectId
            )
        }
    }
}

@Composable
private fun WorkspaceTopNavTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(60.dp)
            .testTag(tag)
            .then(
                if (selected) {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(13.dp),
                        spotColor = WorkspaceColors.NeonGreen,
                        ambientColor = WorkspaceColors.NeonGreen
                    )
                } else Modifier
            )
            .clickable(onClick = onClick),
        color = if (selected) WorkspaceColors.NeonGreen.copy(alpha = 0.14f) else WorkspaceColors.Surface.copy(alpha = 0.90f),
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color = if (selected) WorkspaceColors.NeonGreen else WorkspaceColors.Border
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) WorkspaceColors.NeonGreen else WorkspaceColors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = if (selected) WorkspaceColors.NeonGreen else WorkspaceColors.TextSecondary,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WorkspaceSearchResultsCard(
    query: String,
    uiState: WorkspaceUiState,
    onOpenProject: (String) -> Unit,
    onOpenTask: (PriorityTask) -> Unit,
    onOpenGoals: () -> Unit,
    onOpenIdeas: () -> Unit,
    onOpenResources: () -> Unit
) {
    val q = query.trim().lowercase()
    val matchedProjects = uiState.projectSummaries.filter {
        it.project.title.lowercase().contains(q) || it.project.category.lowercase().contains(q)
    }.take(3)
    val matchedTasks = uiState.allTasks.filter { it.title.lowercase().contains(q) }.take(3)
    val matchedNotes = uiState.allNotes.filter {
        it.title.lowercase().contains(q) || it.content.lowercase().contains(q)
    }.take(2)
    val matchedGoals = uiState.goals.filter { it.title.lowercase().contains(q) }.take(2)
    val matchedIdeas = uiState.ideas.filter { it.title.lowercase().contains(q) }.take(2)
    val matchedResources = uiState.resources.filter { it.title.lowercase().contains(q) }.take(2)

    Surface(
        color = WorkspaceColors.Surface.copy(alpha = 0.96f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, WorkspaceColors.NeonGreen.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Search Results", color = WorkspaceColors.NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            if (matchedProjects.isEmpty() && matchedTasks.isEmpty() && matchedNotes.isEmpty() &&
                matchedGoals.isEmpty() && matchedIdeas.isEmpty() && matchedResources.isEmpty()
            ) {
                Text("No matches for \"$query\"", color = WorkspaceColors.TextMuted, fontSize = 12.sp)
            } else {
                matchedProjects.forEach { s ->
                    SearchResultRow("Project", s.project.title, Color(s.project.colorHex)) { onOpenProject(s.project.id) }
                }
                matchedTasks.forEach { t ->
                    SearchResultRow("Task", t.title, WorkspaceColors.NeonGreen) { onOpenTask(t) }
                }
                matchedNotes.forEach { n ->
                    SearchResultRow("Note", n.title, WorkspaceColors.Cyan) {
                        n.projectId?.let(onOpenProject)
                    }
                }
                matchedGoals.forEach { g ->
                    SearchResultRow("Goal", g.title, WorkspaceColors.Emerald) { onOpenGoals() }
                }
                matchedIdeas.forEach { i ->
                    SearchResultRow("Idea", i.title, WorkspaceColors.Amber) { onOpenIdeas() }
                }
                matchedResources.forEach { r ->
                    SearchResultRow("Resource", r.title, WorkspaceColors.Purple) { onOpenResources() }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(kind: String, title: String, color: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatusPillBadge(kind, color)
        Text(title, color = WorkspaceColors.TextPrimary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
