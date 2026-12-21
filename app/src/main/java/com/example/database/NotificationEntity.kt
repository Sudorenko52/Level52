package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String, // UUID
    val title: String,
    val message: String,
    val type: String, // e.g. "Task", "Habit", "Focus", "Daily", "Streak", "Quest", "Weekly", "Achievement", "LevelUp"
    val targetId: String? = null,
    val createdAt: Long, // timestamp
    val isRead: Boolean = false
)
