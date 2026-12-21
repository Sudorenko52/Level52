package com.example

import android.app.Application
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TaskUiState(
    val priorities: List<PriorityTask> = emptyList(),
    val showTaskDialog: Boolean = false,
    val taskToEdit: PriorityTask? = null,
    val showDeleteDialog: Boolean = false,
    val taskToDeleteId: String? = null
)

class TaskViewModel(application: Application) : BaseViewModel(application) {

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    fun resetAll() {
        viewModelScope.launch {
            taskRepository.deleteAllTasks()
            _uiState.update { TaskUiState() }
        }
    }

    init {
        viewModelScope.launch {
            val prefs = getApplication<Application>().getSharedPreferences("task_prefs", android.content.Context.MODE_PRIVATE)
            val cleared = prefs.getBoolean("all_tasks_and_history_purged_v1", false)
            if (!cleared) {
                taskRepository.deleteAllTasks()
                prefs.edit()
                    .putBoolean("all_tasks_and_history_purged_v1", true)
                    .putBoolean("test_tasks_v2_seeded", true)
                    .apply()
            }
            taskRepository.allTasksFlow.collect { list ->
                _uiState.update { it.copy(priorities = list) }
            }
        }
    }

    fun deleteAllTasks() {
        viewModelScope.launch {
            taskRepository.deleteAllTasks()
            _uiState.update { it.copy(priorities = emptyList()) }
        }
    }

    fun deleteCompletedTasks() {
        viewModelScope.launch {
            taskRepository.deleteCompletedTasks()
        }
    }

    fun togglePriority(id: String) {
        viewModelScope.launch {
            gamificationService.toggleTask(id)
        }
    }

    fun updateTaskProgress(id: String, newProgress: Float) {
        viewModelScope.launch {
            gamificationService.updateTaskProgress(id, newProgress)
        }
    }

    fun addPriorityTask(
        title: String,
        level: PriorityLevel,
        iconName: String,
        description: String = "",
        xpReward: Int = 10,
        coinReward: Int = 2,
        time: String = "",
        date: String = com.example.utils.PlannerDateHelper.getTodayIso(),
        progress: Float = 0f,
        tags: List<String> = emptyList(),
        repeat: String = "Once",
        characterAttribute: String? = null,
        projectId: String? = null
    ) {
        val newId = System.currentTimeMillis().toString()
        val isCompleted = progress >= 1.0f
        val normalizedDate = com.example.utils.PlannerDateHelper.normalizeTaskDateForStorage(date)
        val newTask = PriorityTask(
            id = newId,
            title = title,
            level = level,
            iconName = iconName,
            completed = isCompleted,
            description = description,
            xpReward = xpReward,
            coinReward = coinReward,
            time = time,
            date = normalizedDate,
            progress = progress,
            tags = tags,
            repeat = repeat,
            characterAttribute = characterAttribute,
            projectId = projectId,
            createdAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            gamificationService.addTask(newTask)
        }
    }

    fun updatePriorityTask(
        id: String,
        title: String,
        level: PriorityLevel,
        iconName: String,
        description: String,
        xpReward: Int,
        coinReward: Int,
        time: String,
        date: String,
        progress: Float,
        tags: List<String>,
        repeat: String,
        characterAttribute: String? = null,
        projectId: String? = null,
        updateProjectId: Boolean = false
    ) {
        viewModelScope.launch {
            val task = _uiState.value.priorities.find { it.id == id } ?: return@launch
            val isNowCompleted = progress >= 1.0f
            val anchorCreatedAt = if (date == task.date) task.createdAt else 0L
            val normalizedDate = com.example.utils.PlannerDateHelper.normalizeTaskDateForStorage(
                rawDate = date,
                createdAt = anchorCreatedAt
            )
            val updatedStatus = when {
                isNowCompleted -> TaskStatus.COMPLETED
                task.status == TaskStatus.ARCHIVED_NOT_COMPLETED &&
                    !com.example.utils.PlannerDateHelper.isOverdue(normalizedDate, task.createdAt) -> TaskStatus.ACTIVE
                else -> task.status
            }
            val updatedTask = task.copy(
                title = title,
                level = level,
                iconName = iconName,
                description = description,
                xpReward = xpReward,
                coinReward = coinReward,
                time = time,
                date = normalizedDate,
                progress = progress,
                tags = tags,
                repeat = repeat,
                completed = isNowCompleted,
                status = updatedStatus,
                characterAttribute = characterAttribute,
                projectId = if (updateProjectId) projectId else (projectId ?: task.projectId)
            )
            gamificationService.updateTask(updatedTask, task)
        }
    }

    fun deletePriorityTask(id: String) {
        viewModelScope.launch {
            taskRepository.deleteTask(id)
        }
    }

    fun openTaskDialog(task: PriorityTask? = null) {
        _uiState.update { it.copy(showTaskDialog = true, taskToEdit = task) }
    }

    fun closeTaskDialog() {
        _uiState.update { it.copy(showTaskDialog = false, taskToEdit = null) }
    }

    fun openDeleteDialog(id: String) {
        _uiState.update { it.copy(showDeleteDialog = true, taskToDeleteId = id) }
    }

    fun closeDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = false, taskToDeleteId = null) }
    }
}
