package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val durationMinutes: Int,
    val elapsedSeconds: Int,
    val createdAt: Long,
    val completed: Boolean,
    val category: String = "General"
)
