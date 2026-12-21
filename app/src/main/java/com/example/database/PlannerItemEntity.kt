package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import com.example.models.PlannerItemStatus

@Entity(
    tableName = "planner_items",
    indices = [
        Index(value = ["date"]),
        Index(value = ["taskId"]),
        Index(value = ["habitId"]),
        Index(value = ["status"])
    ]
)
data class PlannerItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val category: String,
    val colorHex: Long,
    val iconName: String,
    val description: String,
    val status: PlannerItemStatus,
    val taskId: String? = null,
    val habitId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
