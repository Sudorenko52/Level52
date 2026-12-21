package com.example

import android.app.Application
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val userStats: UserStats = UserStats(),
    val mainQuest: MainQuest? = null,
    val priorities: List<PriorityTask> = emptyList(),
    val habits: List<Habit> = emptyList(),
    val quests: List<Quest> = emptyList(),
    val selectedTab: AppTab = AppTab.HOME,
    val todayXpEarned: Int = 0,
    val todayCoinsEarned: Int = 0
)

class HomeViewModel(application: Application) : BaseViewModel(application) {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _hasPlayedEntranceAnimation = MutableStateFlow(false)
    val hasPlayedEntranceAnimation: StateFlow<Boolean> = _hasPlayedEntranceAnimation.asStateFlow()

    fun markEntranceAnimationPlayed() {
        _hasPlayedEntranceAnimation.value = true
    }

    init {
        com.example.services.DailyCheckpointManager.getInstance(getApplication()).checkAndPerformRollover()
        viewModelScope.launch {
            userRepository.userStatsFlow.collect { stats ->
                if (stats != null) {
                    _uiState.update { it.copy(
                        userStats = stats,
                        todayXpEarned = stats.todayXpEarned,
                        todayCoinsEarned = stats.todayCoinsEarned
                    )}
                } else {
                    userRepository.saveUserStats(UserStats())
                }
            }
        }
        viewModelScope.launch {
            taskRepository.allTasksFlow.collect { list ->
                _uiState.update { it.copy(priorities = list) }
            }
        }
        viewModelScope.launch {
            habitRepository.allHabitsFlow.collect { list ->
                _uiState.update { it.copy(habits = list) }
            }
        }
        viewModelScope.launch {
            questRepository.allQuestsFlow.collect { list ->
                _uiState.update { it.copy(quests = list) }
                val mq = list.find { it.type == QuestType.MAIN && QuestDateHelper.isQuestForToday(it) }
                if (mq != null) {
                    _uiState.update { it.copy(
                        mainQuest = MainQuest(
                            id = mq.id,
                            title = mq.title,
                            description = mq.description,
                            progress = (if (mq.targetValue > 0) mq.currentValue / mq.targetValue else 0f).coerceIn(0f, 1f),
                            xpReward = mq.xpReward,
                            coinReward = mq.coinReward,
                            isAnimShown = mq.isAnimShown,
                            status = mq.status,
                            targetDate = mq.targetDate
                        )
                    )}
                } else {
                    _uiState.update { it.copy(mainQuest = null) }
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun togglePriority(id: String) {
        viewModelScope.launch {
            gamificationService.toggleTask(id)
        }
    }

    fun incrementHabit(id: String) {
        viewModelScope.launch {
            gamificationService.incrementHabit(id)
        }
    }

    fun toggleHabitCompletion(id: String, completed: Boolean) {
        viewModelScope.launch {
            gamificationService.toggleHabitCompletion(id, completed)
        }
    }

    fun deletePriorityTask(id: String) {
        viewModelScope.launch {
            taskRepository.deleteTask(id)
        }
    }

    fun claimMainQuest() {
        viewModelScope.launch {
            val quest = _uiState.value.quests.find { it.type == QuestType.MAIN && QuestDateHelper.isQuestForToday(it) && it.status == QuestStatus.ACTIVE } ?: return@launch
            gamificationService.claimQuest(quest.id)
        }
    }

    fun resetAll() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val currentStats = userRepository.getUserStatsDirect()
                db.clearProgressData()

                try {
                    getApplication<Application>().getSharedPreferences("wealth_prefs", android.content.Context.MODE_PRIVATE).edit().clear().apply()
                    getApplication<Application>().getSharedPreferences("focus_session_prefs", android.content.Context.MODE_PRIVATE).edit().clear().apply()
                    com.example.services.CharacterManager.getInstance(getApplication()).resetAll()
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                val resetUser = UserStats(
                    name = currentStats?.name ?: "Anton",
                    level = 1,
                    xp = 0,
                    maxXp = 1000,
                    coins = 0,
                    streak = 0,
                    selectedTitle = "",
                    unlockedTitles = emptyList(),
                    unlockedBadges = emptyList(),
                    totalXp = 0,
                    avatarId = currentStats?.avatarId ?: 0,
                    customAvatarUri = currentStats?.customAvatarUri,
                    todayXpEarned = 0,
                    todayCoinsEarned = 0,
                    lastShownLevel = 1
                )
                userRepository.saveUserStats(resetUser)
                _uiState.update { HomeUiState(userStats = resetUser) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun dismissLevelUp(level: Int) {
        viewModelScope.launch {
            userRepository.updateLastShownLevel(level)
        }
    }

    fun markMainQuestAnimationShown(questId: String) {
        viewModelScope.launch {
            val quest = questRepository.getQuestById(questId)
            if (quest != null) {
                questRepository.updateQuest(quest.copy(isAnimShown = true))
            }
        }
    }
}
