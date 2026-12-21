package com.example.database

import kotlinx.coroutines.flow.Flow

class WorkspaceRepository(private val db: AppDatabase) {
    private val workspaceDao = db.workspaceDao()

    val allProjectsFlow: Flow<List<WorkspaceProjectEntity>> = workspaceDao.getAllProjectsFlow()
    val allGoalsFlow: Flow<List<WorkspaceGoalEntity>> = workspaceDao.getAllGoalsFlow()
    val allIdeasFlow: Flow<List<WorkspaceIdeaEntity>> = workspaceDao.getAllIdeasFlow()
    val allResourcesFlow: Flow<List<WorkspaceResourceEntity>> = workspaceDao.getAllResourcesFlow()

    suspend fun getProjectById(id: String): WorkspaceProjectEntity? = workspaceDao.getProjectById(id)

    suspend fun insertProject(project: WorkspaceProjectEntity) = workspaceDao.insertProject(project)

    suspend fun updateProject(project: WorkspaceProjectEntity) = workspaceDao.updateProject(project)

    suspend fun deleteProject(projectId: String) {
        db.runInTransaction {
            // Unlink related records across shared modules rather than destroying user tasks/notes
        }
        workspaceDao.clearProjectFromTasks(projectId)
        workspaceDao.clearProjectFromNotes(projectId)
        workspaceDao.clearProjectFromGoals(projectId)
        workspaceDao.clearProjectFromIdeas(projectId)
        workspaceDao.clearProjectFromResources(projectId)
        workspaceDao.deleteProjectById(projectId)
    }

    suspend fun insertGoal(goal: WorkspaceGoalEntity) = workspaceDao.insertGoal(goal)

    suspend fun updateGoal(goal: WorkspaceGoalEntity) = workspaceDao.updateGoal(goal)

    suspend fun deleteGoal(goalId: String) = workspaceDao.deleteGoalById(goalId)

    suspend fun insertIdea(idea: WorkspaceIdeaEntity) = workspaceDao.insertIdea(idea)

    suspend fun updateIdea(idea: WorkspaceIdeaEntity) = workspaceDao.updateIdea(idea)

    suspend fun deleteIdea(ideaId: String) = workspaceDao.deleteIdeaById(ideaId)

    suspend fun insertResource(resource: WorkspaceResourceEntity) = workspaceDao.insertResource(resource)

    suspend fun updateResource(resource: WorkspaceResourceEntity) = workspaceDao.updateResource(resource)

    suspend fun deleteResource(resourceId: String) = workspaceDao.deleteResourceById(resourceId)

    suspend fun buildBackupSnapshot(): WorkspaceBackupSnapshot {
        return WorkspaceBackupSnapshot(
            exportedAt = System.currentTimeMillis(),
            projects = workspaceDao.getAllProjectsDirect(),
            goals = workspaceDao.getAllGoalsDirect(),
            ideas = workspaceDao.getAllIdeasDirect(),
            resources = workspaceDao.getAllResourcesDirect(),
            linkedTaskCount = db.taskDao().getAllTasksDirect().count { !it.projectId.isNullOrBlank() },
            linkedNoteCount = db.vaultDao().getAllNotesDirect().count { !it.projectId.isNullOrBlank() }
        )
    }
}

data class WorkspaceBackupSnapshot(
    val exportedAt: Long,
    val projects: List<WorkspaceProjectEntity>,
    val goals: List<WorkspaceGoalEntity>,
    val ideas: List<WorkspaceIdeaEntity>,
    val resources: List<WorkspaceResourceEntity>,
    val linkedTaskCount: Int,
    val linkedNoteCount: Int
)
