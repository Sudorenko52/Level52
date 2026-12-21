package com.example.database

import kotlinx.coroutines.flow.Flow

class VaultRepository(private val vaultDao: VaultDao) {
    fun getAllNotesFlow(): Flow<List<VaultNoteEntity>> {
        return vaultDao.getAllNotesFlow()
    }

    suspend fun insertNote(note: VaultNoteEntity) {
        vaultDao.insertNote(note)
    }

    suspend fun updateNote(note: VaultNoteEntity) {
        vaultDao.updateNote(note)
    }

    suspend fun deleteNote(note: VaultNoteEntity) {
        vaultDao.deleteNote(note)
    }
}
