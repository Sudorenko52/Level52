package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkspaceDao {
    // Projects
    @Query("SELECT * FROM workspace_projects ORDER BY updatedAt DESC, createdAt DESC")
    fun getAllProjectsFlow(): Flow<List<WorkspaceProjectEntity>>

    @Query("SELECT * FROM workspace_projects ORDER BY updatedAt DESC, createdAt DESC")
    suspend fun getAllProjectsDirect(): List<WorkspaceProjectEntity>

    @Query("SELECT * FROM workspace_projects WHERE id = :id")
    suspend fun getProjectById(id: String): WorkspaceProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: WorkspaceProjectEntity)

    @Update
    suspend fun updateProject(project: WorkspaceProjectEntity)

    @Query("DELETE FROM workspace_projects WHERE id = :id")
    suspend fun deleteProjectById(id: String)

    // Goals
    @Query("SELECT * FROM workspace_goals ORDER BY isCompleted ASC, updatedAt DESC")
    fun getAllGoalsFlow(): Flow<List<WorkspaceGoalEntity>>

    @Query("SELECT * FROM workspace_goals ORDER BY updatedAt DESC")
    suspend fun getAllGoalsDirect(): List<WorkspaceGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: WorkspaceGoalEntity)

    @Update
    suspend fun updateGoal(goal: WorkspaceGoalEntity)

    @Query("DELETE FROM workspace_goals WHERE id = :id")
    suspend fun deleteGoalById(id: String)

    // Ideas
    @Query("SELECT * FROM workspace_ideas ORDER BY updatedAt DESC")
    fun getAllIdeasFlow(): Flow<List<WorkspaceIdeaEntity>>

    @Query("SELECT * FROM workspace_ideas ORDER BY updatedAt DESC")
    suspend fun getAllIdeasDirect(): List<WorkspaceIdeaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdea(idea: WorkspaceIdeaEntity)

    @Update
    suspend fun updateIdea(idea: WorkspaceIdeaEntity)

    @Query("DELETE FROM workspace_ideas WHERE id = :id")
    suspend fun deleteIdeaById(id: String)

    // Resources
    @Query("SELECT * FROM workspace_resources ORDER BY updatedAt DESC")
    fun getAllResourcesFlow(): Flow<List<WorkspaceResourceEntity>>

    @Query("SELECT * FROM workspace_resources ORDER BY updatedAt DESC")
    suspend fun getAllResourcesDirect(): List<WorkspaceResourceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResource(resource: WorkspaceResourceEntity)

    @Update
    suspend fun updateResource(resource: WorkspaceResourceEntity)

    @Query("DELETE FROM workspace_resources WHERE id = :id")
    suspend fun deleteResourceById(id: String)

    // Unlink helpers on project deletion
    @Query("UPDATE tasks SET projectId = NULL WHERE projectId = :projectId")
    suspend fun clearProjectFromTasks(projectId: String)

    @Query("UPDATE vault_notes SET projectId = NULL WHERE projectId = :projectId")
    suspend fun clearProjectFromNotes(projectId: String)

    @Query("UPDATE workspace_goals SET projectId = NULL WHERE projectId = :projectId")
    suspend fun clearProjectFromGoals(projectId: String)

    @Query("UPDATE workspace_ideas SET projectId = NULL WHERE projectId = :projectId")
    suspend fun clearProjectFromIdeas(projectId: String)

    @Query("UPDATE workspace_resources SET projectId = NULL WHERE projectId = :projectId")
    suspend fun clearProjectFromResources(projectId: String)
}
