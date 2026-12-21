package com.example

import android.app.Application
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import android.content.Context
import android.content.SharedPreferences

data class QuestUiState(
    val quests: List<Quest> = emptyList(),
    val userStats: UserStats = UserStats(),
    val showMainQuestDialog: Boolean = false,
    val pinnedQuestIds: List<String> = emptyList()
)

class QuestViewModel(application: Application) : BaseViewModel(application) {

    private val prefs: SharedPreferences = application.getSharedPreferences("pinned_quests_pref", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(QuestUiState(pinnedQuestIds = loadPinnedQuestIds()))
    val uiState: StateFlow<QuestUiState> = _uiState.asStateFlow()

    private fun loadPinnedQuestIds(): List<String> {
        val raw = prefs.getString("pinned_ids", null) ?: return listOf("q1", "q2")
        if (raw.isEmpty()) return emptyList()
        return raw.split(",").filter { it.isNotBlank() }.distinct().take(3)
    }

    private fun savePinnedQuestIds(ids: List<String>) {
        prefs.edit().putString("pinned_ids", ids.joinToString(",")).apply()
    }

    private var hasSeededQuests = false

    fun resetAll() {
        hasSeededQuests = false
        val prefs = getApplication<Application>().getSharedPreferences("quest_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().putBoolean("test_quests_v2_seeded", false).apply()
        seedDefaultQuests()
        _uiState.update { QuestUiState(pinnedQuestIds = loadPinnedQuestIds()) }
    }

    init {
        viewModelScope.launch {
            val prefs = getApplication<Application>().getSharedPreferences("quest_prefs", android.content.Context.MODE_PRIVATE)
            val seeded = prefs.getBoolean("test_quests_v2_seeded", false)
            if (!seeded) {
                seedDefaultQuests()
                prefs.edit().putBoolean("test_quests_v2_seeded", true).apply()
            }
            questRepository.allQuestsFlow.collect { list ->
                if (list.size < 5 && !hasSeededQuests) {
                    seedDefaultQuests()
                } else {
                    _uiState.update { it.copy(quests = list) }
                    val oldDefault = list.find { it.id == "q_main" && it.title == "Become a Flutter Developer" }
                    if (oldDefault != null) {
                        viewModelScope.launch {
                            questRepository.updateQuest(
                                oldDefault.copy(
                                    title = "Study CZ",
                                    description = "Complete today's study goal",
                                    targetValue = 10f,
                                    currentValue = 0f
                                )
                            )
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            userRepository.userStatsFlow.collect { stats ->
                if (stats != null) {
                    _uiState.update { it.copy(userStats = stats) }
                }
            }
        }
    }

    private fun seedDefaultQuests() {
        if (hasSeededQuests) return
        hasSeededQuests = true
        viewModelScope.launch {
            val defaults = listOf(
                Quest(
                    id = "q_main",
                    title = "Study CZ",
                    type = QuestType.MAIN,
                    description = "Complete today's study goal",
                    targetValue = 10f,
                    currentValue = 0f,
                    xpReward = 500,
                    coinReward = 200,
                    chest = RewardChest.EPIC,
                    status = QuestStatus.ACTIVE,
                    targetType = "Tasks",
                    progressType = "TASKS",
                    tags = listOf("Learning"),
                    durationText = "Today",
                    characteristic = "INTELLIGENCE",
                    targetDate = QuestDateHelper.getTodayDate()
                ),
                Quest(
                    id = "q1",
                    title = "The Waterboy",
                    type = QuestType.WEEKLY,
                    description = "Log Water intake habit 7 times this week",
                    targetValue = 7f,
                    currentValue = 3f,
                    xpReward = 100,
                    coinReward = 30,
                    chest = RewardChest.SILVER,
                    status = QuestStatus.ACTIVE,
                    targetType = "Habits",
                    progressType = "HABITS",
                    tags = listOf("Water"),
                    durationText = "3 days remaining",
                    characteristic = "VITALITY"
                ),
                Quest(
                    id = "q2",
                    title = "Study Monster",
                    type = QuestType.WEEKLY,
                    description = "Complete 5 Study tasks",
                    targetValue = 5f,
                    currentValue = 2f,
                    xpReward = 150,
                    coinReward = 50,
                    chest = RewardChest.GOLD,
                    status = QuestStatus.ACTIVE,
                    targetType = "Tasks",
                    progressType = "TASKS",
                    tags = listOf("Study"),
                    durationText = "4 days remaining",
                    characteristic = "INTELLIGENCE"
                ),
                Quest(
                    id = "q3",
                    title = "Gym Rat Workout",
                    type = QuestType.SPECIAL,
                    description = "Complete Gym tasks or Fitness habits",
                    targetValue = 15f,
                    currentValue = 6f,
                    xpReward = 300,
                    coinReward = 100,
                    chest = RewardChest.EPIC,
                    status = QuestStatus.ACTIVE,
                    targetType = "Tasks",
                    progressType = "TASKS",
                    tags = listOf("Gym", "Fitness"),
                    durationText = "No limit",
                    characteristic = "STRENGTH"
                ),
                Quest(
                    id = "q4",
                    title = "Scholarship Journey",
                    type = QuestType.MONTHLY,
                    description = "Read 30 pages of literature",
                    targetValue = 30f,
                    currentValue = 12f,
                    xpReward = 400,
                    coinReward = 150,
                    chest = RewardChest.EPIC,
                    status = QuestStatus.ACTIVE,
                    targetType = "Quantity",
                    progressType = "QUANTITY",
                    unit = "Pages",
                    tags = emptyList(),
                    durationText = "19 days remaining",
                    characteristic = "DISCIPLINE"
                )
            )
            val current = questRepository.getAllQuestsDirect()
            for (q in defaults) {
                if (current.none { it.id == q.id }) {
                    questRepository.insertQuest(q)
                }
            }
        }
    }

    fun addQuest(
        title: String,
        type: QuestType,
        description: String,
        targetValue: Float,
        currentValue: Float = 0f,
        xpReward: Int,
        coinReward: Int,
        chest: RewardChest,
        targetType: String = "Tasks",
        tags: List<String>,
        durationText: String,
        characteristic: String? = null,
        targetDate: String? = null,
        progressType: String = "TASKS",
        unit: String? = null,
        streakResetMode: String = "RESET"
    ) {
        val id = if (type == QuestType.MAIN) "q_main_" + System.currentTimeMillis() else "q_" + System.currentTimeMillis() + "_" + (1..1000).random()
        val isCompleted = currentValue >= targetValue && targetValue > 0
        val finalTargetDate = if (type == QuestType.MAIN) (targetDate ?: QuestDateHelper.getTodayDate()) else null
        val newQuest = Quest(
            id = id,
            title = title,
            type = type,
            description = description,
            targetValue = targetValue,
            currentValue = currentValue,
            xpReward = xpReward,
            coinReward = coinReward,
            chest = chest,
            status = if (isCompleted) QuestStatus.COMPLETED else QuestStatus.ACTIVE,
            targetType = targetType,
            progressType = progressType,
            unit = unit,
            streakResetMode = streakResetMode,
            tags = tags,
            durationText = durationText,
            characteristic = characteristic,
            createdAt = System.currentTimeMillis(),
            completedAt = if (isCompleted) System.currentTimeMillis() else null,
            targetDate = finalTargetDate
        )
        viewModelScope.launch {
            gamificationService.addQuest(newQuest, _uiState.value.quests)
        }
    }

    fun updateQuest(
        id: String,
        title: String,
        type: QuestType,
        description: String,
        targetValue: Float,
        currentValue: Float,
        xpReward: Int,
        coinReward: Int,
        chest: RewardChest,
        status: QuestStatus,
        targetType: String = "Tasks",
        tags: List<String>,
        durationText: String,
        characteristic: String? = null,
        targetDate: String? = null,
        progressType: String = "TASKS",
        unit: String? = null,
        streakResetMode: String = "RESET"
    ) {
        viewModelScope.launch {
            val quest = _uiState.value.quests.find { it.id == id } ?: return@launch
            val isNowCompleted = status == QuestStatus.COMPLETED || currentValue >= targetValue
            val finalStatus = if (isNowCompleted) QuestStatus.COMPLETED else status
            val finalTargetDate = if (type == QuestType.MAIN) (targetDate ?: quest.targetDate ?: QuestDateHelper.getTodayDate()) else null
            val updated = quest.copy(
                title = title,
                type = type,
                description = description,
                targetValue = targetValue,
                currentValue = currentValue,
                xpReward = xpReward,
                coinReward = coinReward,
                chest = chest,
                status = finalStatus,
                targetType = targetType,
                progressType = progressType,
                unit = unit,
                streakResetMode = streakResetMode,
                tags = tags,
                durationText = durationText,
                characteristic = characteristic ?: quest.characteristic,
                completedAt = if (isNowCompleted && quest.status != QuestStatus.COMPLETED) System.currentTimeMillis() else quest.completedAt,
                targetDate = finalTargetDate
            )
            gamificationService.updateQuestDetails(updated, quest, _uiState.value.quests)
        }
    }

    fun deleteQuest(id: String) {
        viewModelScope.launch {
            questRepository.deleteQuest(id)
        }
    }

    fun completeManualQuest(id: String) {
        viewModelScope.launch {
            gamificationService.claimQuest(id)
        }
    }

    fun forceCompleteAndClaimQuest(
        id: String,
        title: String,
        description: String,
        targetValue: Float,
        xpReward: Int,
        coinReward: Int,
        chest: RewardChest,
        characteristic: String? = null
    ) {
        viewModelScope.launch {
            gamificationService.forceCompleteAndClaimQuest(
                id = id,
                title = title,
                description = description,
                targetValue = targetValue,
                xpReward = xpReward,
                coinReward = coinReward,
                chest = chest,
                characteristic = characteristic
            )
        }
    }

    fun updateMainQuest(
        title: String,
        description: String,
        targetValue: Float,
        currentValue: Float,
        xpReward: Int,
        coinReward: Int,
        chest: RewardChest,
        characteristic: String? = null,
        targetDate: String? = null,
        progressType: String = "TASKS",
        unit: String? = null,
        streakResetMode: String = "RESET"
    ) {
        val existingMainQuest = _uiState.value.quests.find { it.type == QuestType.MAIN && QuestDateHelper.isQuestForToday(it) }
        val finalDate = targetDate ?: existingMainQuest?.targetDate ?: QuestDateHelper.getTodayDate()
        if (existingMainQuest != null) {
            updateQuest(
                id = existingMainQuest.id,
                title = title,
                type = QuestType.MAIN,
                description = description,
                targetValue = targetValue,
                currentValue = currentValue,
                xpReward = xpReward,
                coinReward = coinReward,
                chest = chest,
                status = if (currentValue >= targetValue) QuestStatus.COMPLETED else QuestStatus.ACTIVE,
                targetType = existingMainQuest.targetType,
                tags = existingMainQuest.tags,
                durationText = existingMainQuest.durationText,
                characteristic = characteristic ?: existingMainQuest.characteristic,
                targetDate = finalDate,
                progressType = progressType,
                unit = unit,
                streakResetMode = streakResetMode
            )
        } else {
            addQuest(
                title = title,
                type = QuestType.MAIN,
                description = description,
                targetValue = targetValue,
                xpReward = xpReward,
                coinReward = coinReward,
                chest = chest,
                targetType = "Tasks",
                tags = emptyList(),
                durationText = "No limit",
                characteristic = characteristic,
                targetDate = finalDate,
                progressType = progressType,
                unit = unit,
                streakResetMode = streakResetMode
            )
        }
    }

    fun claimMainQuest() {
        viewModelScope.launch {
            val quest = _uiState.value.quests.find { it.type == QuestType.MAIN && QuestDateHelper.isQuestForToday(it) && it.status == QuestStatus.ACTIVE } ?: return@launch
            if (quest.currentValue >= quest.targetValue) {
                completeManualQuest(quest.id)
            }
        }
    }

    fun openMainQuestDialog() {
        _uiState.update { it.copy(showMainQuestDialog = true) }
    }

    fun closeMainQuestDialog() {
        _uiState.update { it.copy(showMainQuestDialog = false) }
    }

    fun isQuestPinned(questId: String): Boolean {
        return _uiState.value.pinnedQuestIds.contains(questId)
    }

    fun togglePinQuest(questId: String): Boolean {
        val current = _uiState.value.pinnedQuestIds.toMutableList()
        val isCurrentlyPinned = current.contains(questId)
        if (isCurrentlyPinned) {
            current.remove(questId)
            savePinnedQuestIds(current)
            _uiState.update { it.copy(pinnedQuestIds = current) }
            return true
        } else {
            if (current.size >= 3) {
                // Cannot pin more than 3
                return false
            }
            current.add(questId)
            savePinnedQuestIds(current)
            _uiState.update { it.copy(pinnedQuestIds = current) }
            return true
        }
    }

    fun unpinQuest(questId: String) {
        val current = _uiState.value.pinnedQuestIds.toMutableList()
        if (current.remove(questId)) {
            savePinnedQuestIds(current)
            _uiState.update { it.copy(pinnedQuestIds = current) }
        }
    }

    fun pinQuest(questId: String): Boolean {
        val current = _uiState.value.pinnedQuestIds.toMutableList()
        if (current.contains(questId)) return true
        if (current.size >= 3) return false
        current.add(questId)
        savePinnedQuestIds(current)
        _uiState.update { it.copy(pinnedQuestIds = current) }
        return true
    }

    fun movePinnedQuest(questId: String, moveUp: Boolean) {
        val current = _uiState.value.pinnedQuestIds.toMutableList()
        val index = current.indexOf(questId)
        if (index == -1) return
        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex in current.indices) {
            val item = current.removeAt(index)
            current.add(targetIndex, item)
            savePinnedQuestIds(current)
            _uiState.update { it.copy(pinnedQuestIds = current) }
        }
    }

    fun updatePinnedQuestsOrder(newOrder: List<String>) {
        val sanitized = newOrder.distinct().take(3)
        savePinnedQuestIds(sanitized)
        _uiState.update { it.copy(pinnedQuestIds = sanitized) }
    }
}
