package com.example.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workspace_projects",
    indices = [
        Index(value = ["status"]),
        Index(value = ["createdAt"])
    ]
)
data class WorkspaceProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String = "",
    val category: String = "Development",
    val description: String = "",
    val status: String = "ACTIVE", // ACTIVE, PLANNING, COMPLETED, ARCHIVED
    val priority: String = "MEDIUM", // CRITICAL, HIGH, MEDIUM, LOW
    val deadline: String = "",
    val owner: String = "Me",
    val tagsCsv: String = "",
    val iconName: String = "rocket",
    val colorHex: Long = 0xFFA3E635L,
    val manualProgress: Int? = null, // null -> compute from tasks/goals/streams
    val progressStreamsSerialized: String = "Development:0|Design / UI:0|Features:0|Testing:0",
    val collaboratorsCsv: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "workspace_goals",
    indices = [
        Index(value = ["projectId"]),
        Index(value = ["isCompleted"])
    ]
)
data class WorkspaceGoalEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
    val projectId: String? = null,
    val progressPercent: Int = 0,
    val currentValue: Int = 0,
    val targetValue: Int = 100,
    val unit: String = "%",
    val deadline: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "workspace_ideas",
    indices = [
        Index(value = ["projectId"]),
        Index(value = ["status"])
    ]
)
data class WorkspaceIdeaEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
    val category: String = "Feature",
    val status: String = "NEW", // NEW, IN_PROGRESS, ARCHIVED
    val projectId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "workspace_resources",
    indices = [
        Index(value = ["projectId"]),
        Index(value = ["category"])
    ]
)
data class WorkspaceResourceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
    val urlOrRef: String = "",
    val category: String = "LINKS", // LINKS, DOCUMENTS, DESIGN, REFERENCES, TEMPLATES
    val projectId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
