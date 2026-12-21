package com.example.viewmodels

import android.app.Application
import android.content.Context
import androidx.lifecycle.viewModelScope
import com.example.BaseViewModel
import com.example.PriorityTask
import com.example.WealthUiState
import com.example.database.VaultNoteEntity
import com.example.database.VaultRepository
import com.example.database.WorkspaceGoalEntity
import com.example.database.WorkspaceIdeaEntity
import com.example.database.WorkspaceProjectEntity
import com.example.database.WorkspaceResourceEntity
import com.example.models.PlannerItem
import com.example.models.PlannerItemStatus
import com.example.utils.PlannerDateHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class WorkspaceSection {
    OVERVIEW,
    PROJECTS,
    GOALS,
    IDEAS,
    RESOURCES
}

enum class WorkspaceProjectFilter {
    ALL, ACTIVE, PLANNING, COMPLETED, ARCHIVED
}

enum class WorkspaceGoalFilter {
    ALL, ACTIVE, COMPLETED
}

enum class WorkspaceIdeaFilter {
    ALL, NEW, IN_PROGRESS, ARCHIVED
}

enum class WorkspaceResourceCategory(val key: String, val labelEn: String, val labelUk: String) {
    ALL("ALL", "All", "Усі"),
    LINKS("LINKS", "Links", "Посилання"),
    DOCUMENTS("DOCUMENTS", "Documents", "Документи"),
    DESIGN("DESIGN", "Design", "Дизайн"),
    REFERENCES("REFERENCES", "References", "Референси"),
    TEMPLATES("TEMPLATES", "Templates", "Шаблони")
}

data class ProgressStreamItem(
    val name: String,
    val percent: Int
)

data class WorkspaceProjectSummary(
    val project: WorkspaceProjectEntity,
    val progressPercent: Int,
    val linkedTasksCount: Int,
    val completedTasksCount: Int,
    val linkedNotesCount: Int,
    val linkedGoalsCount: Int,
    val completedGoalsCount: Int,
    val linkedIdeasCount: Int,
    val linkedResourcesCount: Int,
    val progressStreams: List<ProgressStreamItem>,
    val tags: List<String>,
    val collaborators: List<String>
)

data class WorkspaceFinanceSummary(
    val netWorthUah: Double = 0.0,
    val monthIncomeUah: Double = 0.0,
    val monthExpensesUah: Double = 0.0,
    val financialRank: String = "E",
    val accountsCount: Int = 0
)

enum class WorkspaceCalendarSource {
    TASK, PLANNER, PROJECT_DEADLINE, GOAL_DEADLINE
}

data class WorkspaceCalendarEvent(
    val id: String,
    val title: String,
    val dateIso: String,
    val time: String,
    val source: WorkspaceCalendarSource,
    val projectId: String? = null,
    val projectTitle: String? = null,
    val isCompleted: Boolean = false,
    val accentColorHex: Long = 0xFFA3E635L,
    val taskRef: PriorityTask? = null
)

data class WorkspaceSettingsState(
    val showFinanceSummaryInOverview: Boolean = true,
    val autoComputeProjectProgress: Boolean = true,
    val autoSyncEnabled: Boolean = true,
    val lastSyncTimestamp: Long = 0L,
    val lastBackupTimestamp: Long = 0L
)

data class WorkspaceUiState(
    val projectSummaries: List<WorkspaceProjectSummary> = emptyList(),
    val goals: List<WorkspaceGoalEntity> = emptyList(),
    val ideas: List<WorkspaceIdeaEntity> = emptyList(),
    val resources: List<WorkspaceResourceEntity> = emptyList(),
    val allTasks: List<PriorityTask> = emptyList(),
    val thisWeekTasks: List<PriorityTask> = emptyList(),
    val allNotes: List<VaultNoteEntity> = emptyList(),
    val calendarEvents: List<WorkspaceCalendarEvent> = emptyList(),
    val financeSummary: WorkspaceFinanceSummary = WorkspaceFinanceSummary(),
    val settings: WorkspaceSettingsState = WorkspaceSettingsState(),
    val searchQuery: String = "",
    val isLoading: Boolean = false
)

class WorkspaceViewModel(application: Application) : BaseViewModel(application) {

    private val vaultRepository = VaultRepository(db.vaultDao())
    private val prefs = application.getSharedPreferences("workspace_prefs", Context.MODE_PRIVATE)

    private val _searchQuery = MutableStateFlow("")
    private val _settings = MutableStateFlow(loadSettings())
    private val _uiState = MutableStateFlow(WorkspaceUiState(settings = _settings.value, isLoading = true))
    val uiState: StateFlow<WorkspaceUiState> = _uiState.asStateFlow()

    init {
        observeUnifiedWorkspaceData()
    }

    private fun loadSettings(): WorkspaceSettingsState {
        return WorkspaceSettingsState(
            showFinanceSummaryInOverview = prefs.getBoolean("show_finance_summary", true),
            autoComputeProjectProgress = prefs.getBoolean("auto_compute_progress", true),
            autoSyncEnabled = prefs.getBoolean("auto_sync", true),
            lastSyncTimestamp = prefs.getLong("last_sync_ts", System.currentTimeMillis()),
            lastBackupTimestamp = prefs.getLong("last_backup_ts", 0L)
        )
    }

    private data class CoreWorkspaceInputs(
        val projects: List<WorkspaceProjectEntity>,
        val goals: List<WorkspaceGoalEntity>,
        val ideas: List<WorkspaceIdeaEntity>,
        val resources: List<WorkspaceResourceEntity>,
        val tasks: List<PriorityTask>,
        val notes: List<VaultNoteEntity>,
        val plannerItems: List<PlannerItem>
    )

    private fun observeUnifiedWorkspaceData() {
        val coreFlow: Flow<CoreWorkspaceInputs> = combine(
            workspaceRepository.allProjectsFlow,
            workspaceRepository.allGoalsFlow,
            workspaceRepository.allIdeasFlow,
            workspaceRepository.allResourcesFlow,
            taskRepository.allTasksFlow,
            vaultRepository.getAllNotesFlow(),
            plannerRepository.allPlannerItemsFlow
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            CoreWorkspaceInputs(
                projects = values[0] as List<WorkspaceProjectEntity>,
                goals = values[1] as List<WorkspaceGoalEntity>,
                ideas = values[2] as List<WorkspaceIdeaEntity>,
                resources = values[3] as List<WorkspaceResourceEntity>,
                tasks = values[4] as List<PriorityTask>,
                notes = values[5] as List<VaultNoteEntity>,
                plannerItems = values[6] as List<PlannerItem>
            )
        }

        val wealthFlow: Flow<WorkspaceFinanceSummary> = combine(
            wealthRepository.allAccounts,
            wealthRepository.allTransactions,
            wealthRepository.allGoals
        ) { accounts, txs, wealthGoals ->
            val wState = WealthUiState(
                accounts = accounts,
                transactions = txs,
                goals = wealthGoals
            )
            val net = wState.netWorth
            val rank = when {
                net >= 500000 -> "S"
                net >= 250000 -> "A"
                net >= 100000 -> "B"
                net >= 50000 -> "C"
                net >= 10000 -> "D"
                else -> "E"
            }
            WorkspaceFinanceSummary(
                netWorthUah = net,
                monthIncomeUah = wState.monthIncome,
                monthExpensesUah = wState.monthExpenses,
                financialRank = rank,
                accountsCount = accounts.size
            )
        }

        viewModelScope.launch {
            combine(coreFlow, wealthFlow, _settings, _searchQuery) { core, finance, settings, query ->
                val projectTitleMap = core.projects.associateBy { it.id }

                val summaries = core.projects.map { project ->
                    val projTasks = core.tasks.filter { it.projectId == project.id }
                    val projNotes = core.notes.filter { it.projectId == project.id }
                    val projGoals = core.goals.filter { it.projectId == project.id }
                    val projIdeas = core.ideas.filter { it.projectId == project.id && it.status != "ARCHIVED" }
                    val projResources = core.resources.filter { it.projectId == project.id }

                    val streams = parseProgressStreams(project.progressStreamsSerialized)
                    val totalLinkedItems = projTasks.size + projGoals.size
                    val computedProgress = when {
                        project.status == "COMPLETED" -> 100
                        project.manualProgress != null -> project.manualProgress.coerceIn(0, 100)
                        settings.autoComputeProjectProgress && totalLinkedItems > 0 -> {
                            val taskSum = projTasks.sumOf { t ->
                                if (t.completed) 100 else (t.progress * 100f).toInt().coerceIn(0, 100)
                            }
                            val goalSum = projGoals.sumOf { g ->
                                if (g.isCompleted) 100 else g.progressPercent.coerceIn(0, 100)
                            }
                            ((taskSum + goalSum).toFloat() / totalLinkedItems.toFloat()).toInt().coerceIn(0, 100)
                        }
                        streams.any { it.percent > 0 } -> streams.map { it.percent }.average().toInt().coerceIn(0, 100)
                        else -> 0
                    }

                    WorkspaceProjectSummary(
                        project = project,
                        progressPercent = computedProgress,
                        linkedTasksCount = projTasks.size,
                        completedTasksCount = projTasks.count { it.completed },
                        linkedNotesCount = projNotes.size,
                        linkedGoalsCount = projGoals.size,
                        completedGoalsCount = projGoals.count { it.isCompleted },
                        linkedIdeasCount = projIdeas.size,
                        linkedResourcesCount = projResources.size,
                        progressStreams = streams,
                        tags = project.tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                        collaborators = project.collaboratorsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    )
                }

                // This Week: real existing tasks sorted with active tasks first, then completed
                val todayIso = PlannerDateHelper.getTodayIso()
                val weekDates = (0..6).map { PlannerDateHelper.addDays(todayIso, it) }.toSet()
                val weekTasks = core.tasks.filter { task ->
                    val iso = PlannerDateHelper.toIsoDate(task.date, todayIso, task.createdAt)
                    task.date.equals("Daily", true) ||
                        iso in weekDates ||
                        !task.completed
                }.sortedWith(
                    compareBy<PriorityTask> { it.completed }
                        .thenByDescending { !it.projectId.isNullOrBlank() }
                        .thenBy { it.level.ordinal }
                )

                // Unified Calendar aggregator: Tasks + Planner + Project deadlines + Goal deadlines
                val events = mutableListOf<WorkspaceCalendarEvent>()
                val seenTaskPlannerIds = mutableSetOf<String>()

                core.tasks.forEach { task ->
                    if (!PlannerDateHelper.isNoDate(task.date)) {
                        val dateIso = PlannerDateHelper.toIsoDate(task.date, todayIso, task.createdAt)
                        if (dateIso.isNotBlank()) {
                            val proj = task.projectId?.let { projectTitleMap[it] }
                            seenTaskPlannerIds.add("${task.id}_$dateIso")
                            events.add(
                                WorkspaceCalendarEvent(
                                    id = "cal_task_${task.id}",
                                    title = task.title,
                                    dateIso = dateIso,
                                    time = task.time,
                                    source = WorkspaceCalendarSource.TASK,
                                    projectId = task.projectId,
                                    projectTitle = proj?.title,
                                    isCompleted = task.completed,
                                    accentColorHex = proj?.colorHex ?: 0xFFA3E635L,
                                    taskRef = task
                                )
                            )
                        }
                    }
                }

                core.plannerItems.forEach { pItem ->
                    val key = pItem.taskId?.let { "${it}_${pItem.date}" }
                    if (key == null || key !in seenTaskPlannerIds) {
                        events.add(
                            WorkspaceCalendarEvent(
                                id = "cal_plan_${pItem.id}",
                                title = pItem.title,
                                dateIso = pItem.date,
                                time = pItem.startTime,
                                source = WorkspaceCalendarSource.PLANNER,
                                isCompleted = pItem.status == PlannerItemStatus.COMPLETED,
                                accentColorHex = pItem.colorHex
                            )
                        )
                    }
                }

                core.projects.forEach { proj ->
                    if (proj.deadline.isNotBlank() && proj.status != "ARCHIVED") {
                        events.add(
                            WorkspaceCalendarEvent(
                                id = "cal_proj_${proj.id}",
                                title = "Deadline: ${proj.title}",
                                dateIso = proj.deadline.trim(),
                                time = "",
                                source = WorkspaceCalendarSource.PROJECT_DEADLINE,
                                projectId = proj.id,
                                projectTitle = proj.title,
                                isCompleted = proj.status == "COMPLETED",
                                accentColorHex = proj.colorHex
                            )
                        )
                    }
                }

                core.goals.forEach { goal ->
                    if (goal.deadline.isNotBlank()) {
                        val proj = goal.projectId?.let { projectTitleMap[it] }
                        events.add(
                            WorkspaceCalendarEvent(
                                id = "cal_goal_${goal.id}",
                                title = "Goal: ${goal.title}",
                                dateIso = goal.deadline.trim(),
                                time = "",
                                source = WorkspaceCalendarSource.GOAL_DEADLINE,
                                projectId = goal.projectId,
                                projectTitle = proj?.title,
                                isCompleted = goal.isCompleted,
                                accentColorHex = 0xFF38BDF8L
                            )
                        )
                    }
                }

                val sortedEvents = events.sortedWith(
                    compareBy<WorkspaceCalendarEvent> { it.dateIso }
                        .thenBy { it.time.ifBlank { "99:99" } }
                )

                WorkspaceUiState(
                    projectSummaries = summaries,
                    goals = core.goals,
                    ideas = core.ideas,
                    resources = core.resources,
                    allTasks = core.tasks,
                    thisWeekTasks = weekTasks,
                    allNotes = core.notes,
                    calendarEvents = sortedEvents,
                    financeSummary = finance,
                    settings = settings,
                    searchQuery = query,
                    isLoading = false
                )
            }.collect { nextState ->
                _uiState.value = nextState
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Projects CRUD ---
    fun createProject(
        title: String,
        subtitle: String,
        category: String,
        description: String = "",
        status: String = "ACTIVE",
        priority: String = "MEDIUM",
        deadline: String = "",
        owner: String = "Me",
        tagsCsv: String = "",
        iconName: String = "rocket",
        colorHex: Long = 0xFFA3E635L,
        manualProgress: Int? = null
    ) {
        if (title.isBlank()) return
        val now = System.currentTimeMillis()
        val project = WorkspaceProjectEntity(
            id = "proj_${UUID.randomUUID()}",
            title = title.trim(),
            subtitle = subtitle.trim().ifBlank { category.trim() },
            category = category.trim().ifBlank { "Development" },
            description = description.trim(),
            status = status,
            priority = priority,
            deadline = deadline.trim(),
            owner = owner.trim().ifBlank { "Me" },
            tagsCsv = tagsCsv.trim(),
            iconName = iconName,
            colorHex = colorHex,
            manualProgress = manualProgress,
            createdAt = now,
            updatedAt = now
        )
        viewModelScope.launch {
            workspaceRepository.insertProject(project)
        }
    }

    fun updateProject(project: WorkspaceProjectEntity) {
        viewModelScope.launch {
            workspaceRepository.updateProject(project.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun updateProjectStreamProgress(project: WorkspaceProjectEntity, streamName: String, percent: Int) {
        val current = parseProgressStreams(project.progressStreamsSerialized).toMutableList()
        val idx = current.indexOfFirst { it.name == streamName }
        val clamped = percent.coerceIn(0, 100)
        if (idx >= 0) {
            current[idx] = current[idx].copy(percent = clamped)
        } else {
            current.add(ProgressStreamItem(streamName, clamped))
        }
        val serialized = current.joinToString("|") { "${it.name.replace("|", " ").replace(":", " ")}:${it.percent}" }
        updateProject(project.copy(progressStreamsSerialized = serialized))
    }

    fun updateProjectCollaborators(project: WorkspaceProjectEntity, collaborators: List<String>) {
        val csv = collaborators.map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString(", ")
        updateProject(project.copy(collaboratorsCsv = csv))
    }

    fun archiveProject(project: WorkspaceProjectEntity) {
        updateProject(project.copy(status = "ARCHIVED"))
    }

    fun restoreProject(project: WorkspaceProjectEntity) {
        updateProject(project.copy(status = "ACTIVE"))
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            workspaceRepository.deleteProject(projectId)
        }
    }

    // --- Goals CRUD ---
    fun createGoal(
        title: String,
        description: String = "",
        projectId: String? = null,
        progressPercent: Int = 0,
        targetValue: Int = 100,
        unit: String = "%",
        deadline: String = ""
    ) {
        if (title.isBlank()) return
        val now = System.currentTimeMillis()
        val safeTarget = targetValue.coerceAtLeast(1)
        val clampedPct = progressPercent.coerceIn(0, 100)
        val currentVal = ((clampedPct / 100f) * safeTarget).toInt()
        val goal = WorkspaceGoalEntity(
            id = "wgoal_${UUID.randomUUID()}",
            title = title.trim(),
            description = description.trim(),
            projectId = projectId,
            progressPercent = clampedPct,
            currentValue = currentVal,
            targetValue = safeTarget,
            unit = unit.ifBlank { "%" },
            deadline = deadline.trim(),
            isCompleted = clampedPct >= 100,
            createdAt = now,
            updatedAt = now
        )
        viewModelScope.launch {
            workspaceRepository.insertGoal(goal)
        }
    }

    fun updateGoal(goal: WorkspaceGoalEntity) {
        viewModelScope.launch {
            workspaceRepository.updateGoal(goal.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun toggleGoalCompleted(goal: WorkspaceGoalEntity) {
        val nextDone = !goal.isCompleted
        val nextPct = if (nextDone) 100 else if (goal.progressPercent >= 100) 50 else goal.progressPercent
        updateGoal(goal.copy(isCompleted = nextDone, progressPercent = nextPct))
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            workspaceRepository.deleteGoal(goalId)
        }
    }

    // --- Ideas CRUD ---
    fun createIdea(
        title: String,
        description: String = "",
        category: String = "Feature",
        status: String = "NEW",
        projectId: String? = null
    ) {
        if (title.isBlank()) return
        val now = System.currentTimeMillis()
        val idea = WorkspaceIdeaEntity(
            id = "widea_${UUID.randomUUID()}",
            title = title.trim(),
            description = description.trim(),
            category = category.ifBlank { "Feature" },
            status = status,
            projectId = projectId,
            createdAt = now,
            updatedAt = now
        )
        viewModelScope.launch {
            workspaceRepository.insertIdea(idea)
        }
    }

    fun updateIdea(idea: WorkspaceIdeaEntity) {
        viewModelScope.launch {
            workspaceRepository.updateIdea(idea.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteIdea(ideaId: String) {
        viewModelScope.launch {
            workspaceRepository.deleteIdea(ideaId)
        }
    }

    // --- Resources CRUD ---
    fun createResource(
        title: String,
        description: String = "",
        urlOrRef: String = "",
        category: String = "LINKS",
        projectId: String? = null
    ) {
        if (title.isBlank()) return
        val now = System.currentTimeMillis()
        val res = WorkspaceResourceEntity(
            id = "wres_${UUID.randomUUID()}",
            title = title.trim(),
            description = description.trim(),
            urlOrRef = urlOrRef.trim(),
            category = category.ifBlank { "LINKS" },
            projectId = projectId,
            createdAt = now,
            updatedAt = now
        )
        viewModelScope.launch {
            workspaceRepository.insertResource(res)
        }
    }

    fun updateResource(resource: WorkspaceResourceEntity) {
        viewModelScope.launch {
            workspaceRepository.updateResource(resource.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteResource(resourceId: String) {
        viewModelScope.launch {
            workspaceRepository.deleteResource(resourceId)
        }
    }

    // --- Settings, Sync & Export ---
    fun updateSettings(updated: WorkspaceSettingsState) {
        prefs.edit()
            .putBoolean("show_finance_summary", updated.showFinanceSummaryInOverview)
            .putBoolean("auto_compute_progress", updated.autoComputeProjectProgress)
            .putBoolean("auto_sync", updated.autoSyncEnabled)
            .apply()
        _settings.value = updated
    }

    fun triggerManualSync() {
        val now = System.currentTimeMillis()
        prefs.edit().putLong("last_sync_ts", now).apply()
        _settings.update { it.copy(lastSyncTimestamp = now) }
    }

    suspend fun exportWorkspaceJson(): String {
        val snap = workspaceRepository.buildBackupSnapshot()
        val now = System.currentTimeMillis()
        prefs.edit().putLong("last_backup_ts", now).apply()
        _settings.update { it.copy(lastBackupTimestamp = now) }

        val root = JSONObject()
        root.put("exportedAt", snap.exportedAt)
        root.put("linkedTaskCount", snap.linkedTaskCount)
        root.put("linkedNoteCount", snap.linkedNoteCount)

        val projArr = JSONArray()
        snap.projects.forEach { p ->
            projArr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("title", p.title)
                    put("category", p.category)
                    put("status", p.status)
                    put("priority", p.priority)
                    put("deadline", p.deadline)
                }
            )
        }
        root.put("projects", projArr)

        val goalArr = JSONArray()
        snap.goals.forEach { g ->
            goalArr.put(
                JSONObject().apply {
                    put("id", g.id)
                    put("title", g.title)
                    put("projectId", g.projectId ?: JSONObject.NULL)
                    put("progressPercent", g.progressPercent)
                    put("isCompleted", g.isCompleted)
                }
            )
        }
        root.put("goals", goalArr)

        val ideaArr = JSONArray()
        snap.ideas.forEach { i ->
            ideaArr.put(
                JSONObject().apply {
                    put("id", i.id)
                    put("title", i.title)
                    put("status", i.status)
                    put("projectId", i.projectId ?: JSONObject.NULL)
                }
            )
        }
        root.put("ideas", ideaArr)

        val resArr = JSONArray()
        snap.resources.forEach { r ->
            resArr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("title", r.title)
                    put("category", r.category)
                    put("urlOrRef", r.urlOrRef)
                    put("projectId", r.projectId ?: JSONObject.NULL)
                }
            )
        }
        root.put("resources", resArr)
        return root.toString(2)
    }

    companion object {
        fun parseProgressStreams(serialized: String): List<ProgressStreamItem> {
            if (serialized.isBlank()) {
                return listOf(
                    ProgressStreamItem("Development", 0),
                    ProgressStreamItem("Design / UI", 0),
                    ProgressStreamItem("Features", 0),
                    ProgressStreamItem("Testing", 0)
                )
            }
            return serialized.split("|").mapNotNull { entry ->
                val idx = entry.lastIndexOf(':')
                if (idx <= 0) null
                else {
                    val name = entry.substring(0, idx).trim()
                    val pct = entry.substring(idx + 1).trim().toIntOrNull()?.coerceIn(0, 100) ?: 0
                    if (name.isBlank()) null else ProgressStreamItem(name, pct)
                }
            }.ifEmpty {
                listOf(
                    ProgressStreamItem("Development", 0),
                    ProgressStreamItem("Design / UI", 0),
                    ProgressStreamItem("Features", 0),
                    ProgressStreamItem("Testing", 0)
                )
            }
        }
    }
}
