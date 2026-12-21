package com.example.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {
    @Query("SELECT * FROM vault_notes ORDER BY isPinned DESC, createdAt DESC")
    fun getAllNotesFlow(): Flow<List<VaultNoteEntity>>

    @Query("SELECT * FROM vault_notes ORDER BY isPinned DESC, createdAt DESC")
    suspend fun getAllNotesDirect(): List<VaultNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: VaultNoteEntity)

    @Update
    suspend fun updateNote(note: VaultNoteEntity)

    @Delete
    suspend fun deleteNote(note: VaultNoteEntity)
    
    @Query("DELETE FROM vault_notes")
    suspend fun clearVault()
}
