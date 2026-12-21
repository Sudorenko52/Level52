package com.example.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vault_notes",
    indices = [Index(value = ["projectId"])]
)
data class VaultNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val category: String, // "Shopping", "Personal", "Work", "Study", "Finance", "Ideas", "Other"
    val isPinned: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val projectId: String? = null
)
