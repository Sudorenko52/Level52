package com.example.viewmodels

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.example.BaseViewModel
import com.example.database.VaultNoteEntity
import com.example.database.VaultRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class VaultCategory(val title: String, val iconRes: String, val color: Long) {
    ALL("All", "🗂️", 0xFF8D6EFD),
    SHOPPING("Shopping", "🛒", 0xFF9C27B0),
    PERSONAL("Personal", "👤", 0xFF4CAF50),
    WORK("Work", "💼", 0xFFFF9800),
    STUDY("Study", "📚", 0xFF3F51B5),
    FINANCE("Finance", "💰", 0xFFF44336),
    IDEAS("Ideas", "💡", 0xFF03A9F4)
}

enum class VaultSortOrder {
    NEWEST, OLDEST, ALPHABETICAL
}

data class VaultUiState(
    val notes: List<VaultNoteEntity> = emptyList(),
    val selectedCategory: VaultCategory = VaultCategory.ALL,
    val searchQuery: String = "",
    val sortOrder: VaultSortOrder = VaultSortOrder.NEWEST,
    val projectFilterId: String? = null,
    val isLoading: Boolean = false
)

class VaultViewModel(application: Application) : BaseViewModel(application) {
    private val vaultRepository = VaultRepository(db.vaultDao())

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow(VaultCategory.ALL)
    private val _sortOrder = MutableStateFlow(VaultSortOrder.NEWEST)
    private val _projectFilterId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<VaultUiState> = combine(
        vaultRepository.getAllNotesFlow(),
        _selectedCategory,
        _searchQuery,
        _sortOrder,
        _projectFilterId
    ) { allNotes, category, query, sort, projectFilterId ->
        val filtered = allNotes.filter { note ->
            val matchesProject = projectFilterId == null || note.projectId == projectFilterId
            val matchesCategory = category == VaultCategory.ALL || note.category == category.title
            val matchesQuery = query.isBlank() ||
                note.title.contains(query, ignoreCase = true) ||
                note.content.contains(query, ignoreCase = true)
            matchesProject && matchesCategory && matchesQuery
        }.sortedWith(Comparator { a, b ->
            if (a.isPinned && !b.isPinned) return@Comparator -1
            if (!a.isPinned && b.isPinned) return@Comparator 1

            when (sort) {
                VaultSortOrder.NEWEST -> b.updatedAt.compareTo(a.updatedAt)
                VaultSortOrder.OLDEST -> a.updatedAt.compareTo(b.updatedAt)
                VaultSortOrder.ALPHABETICAL -> a.title.compareTo(b.title, ignoreCase = true)
            }
        })

        VaultUiState(
            notes = filtered,
            selectedCategory = category,
            searchQuery = query,
            sortOrder = sort,
            projectFilterId = projectFilterId,
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VaultUiState(isLoading = true))

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: VaultCategory) {
        _selectedCategory.value = category
    }

    fun setSortOrder(sortOrder: VaultSortOrder) {
        _sortOrder.value = sortOrder
    }

    fun setProjectFilter(projectId: String?) {
        _projectFilterId.value = projectId
    }

    fun addNote(title: String, content: String, category: String, projectId: String? = null) {
        viewModelScope.launch {
            vaultRepository.insertNote(
                VaultNoteEntity(
                    title = title,
                    content = content,
                    category = category,
                    isPinned = false,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    projectId = projectId
                )
            )
        }
    }

    fun updateNote(
        note: VaultNoteEntity,
        newTitle: String,
        newContent: String,
        newCategory: String,
        projectId: String? = note.projectId,
        updateProjectLink: Boolean = false
    ) {
        viewModelScope.launch {
            vaultRepository.updateNote(
                note.copy(
                    title = newTitle,
                    content = newContent,
                    category = newCategory,
                    projectId = if (updateProjectLink) projectId else (projectId ?: note.projectId),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun togglePin(note: VaultNoteEntity) {
        viewModelScope.launch {
            vaultRepository.updateNote(
                note.copy(
                    isPinned = !note.isPinned,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteNote(note: VaultNoteEntity) {
        viewModelScope.launch {
            vaultRepository.deleteNote(note)
        }
    }
}
