package com.example

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.example.database.NotificationEntity
import com.example.database.SettingsEntity
import com.example.services.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

import com.example.models.Skill
import com.example.models.SkillCategory
import com.example.models.SkillTrainingRecord
import com.example.models.AttributeType
import com.example.services.SkillManager
import com.example.services.SkillTrainResult
import com.example.services.LevelService

data class ProfileUiState(
    val userStats: UserStats = UserStats(),
    val showMiniProfile: Boolean = false
)

typealias UserUiState = ProfileUiState

class ProfileViewModel(application: Application) : BaseViewModel(application) {

    private val skillManager = SkillManager.getInstance(application)
    val skills: StateFlow<List<Skill>> = skillManager.skills
    val skillTrainingHistory: StateFlow<Map<String, List<SkillTrainingRecord>>> = skillManager.trainingHistory

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    val settingsFlow: StateFlow<SettingsEntity> = userRepository.settingsFlow
        .map { it ?: SettingsEntity(id = "default_settings", soundEnabled = true, notificationsEnabled = true, hapticFeedback = true, createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SettingsEntity(id = "default_settings", soundEnabled = true, notificationsEnabled = true, hapticFeedback = true, createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis())
        )

    fun updateSettings(settings: SettingsEntity) {
        viewModelScope.launch {
            userRepository.saveSettings(settings)
            NotificationHelper.scheduleAllReminders(getApplication())
        }
    }

    val unreadNotificationsCount: StateFlow<Int> = db.notificationDao().getUnreadCountFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val allNotifications: StateFlow<List<NotificationEntity>> = db.notificationDao().getAllNotificationsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            db.notificationDao().markAllAsRead()
        }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch {
            db.notificationDao().deleteNotificationById(id)
        }
    }

    init {
        viewModelScope.launch {
            userRepository.userStatsFlow.collect { stats ->
                if (stats != null) {
                    _uiState.update { it.copy(userStats = stats) }
                }
            }
        }
    }

    fun updateProfileName(newName: String) {
        val cleanName = newName.trim().ifBlank { "Hunter" }
        _uiState.update { it.copy(userStats = it.userStats.copy(name = cleanName)) }
        viewModelScope.launch {
            val current = userRepository.getUserStatsDirect() ?: _uiState.value.userStats
            val updated = current.copy(name = cleanName)
            userRepository.saveUserStats(updated)
            _uiState.update { it.copy(userStats = updated) }
        }
    }

    fun updateAvatar(newAvatarId: Int) {
        _uiState.update {
            it.copy(userStats = it.userStats.copy(avatarId = newAvatarId, customAvatarUri = null))
        }
        viewModelScope.launch {
            val current = userRepository.getUserStatsDirect() ?: _uiState.value.userStats
            val updated = current.copy(avatarId = newAvatarId, customAvatarUri = null)
            userRepository.saveUserStats(updated)
            _uiState.update { it.copy(userStats = updated) }
        }
    }

    fun updateCustomAvatar(uri: String) {
        _uiState.update {
            it.copy(userStats = it.userStats.copy(avatarId = -1, customAvatarUri = uri))
        }
        viewModelScope.launch {
            val current = userRepository.getUserStatsDirect() ?: _uiState.value.userStats
            val updated = current.copy(avatarId = -1, customAvatarUri = uri)
            userRepository.saveUserStats(updated)
            _uiState.update { it.copy(userStats = updated) }
        }
    }

    fun updateSelectedTitle(newTitle: String) {
        _uiState.update { it.copy(userStats = it.userStats.copy(selectedTitle = newTitle)) }
        viewModelScope.launch {
            val current = userRepository.getUserStatsDirect() ?: _uiState.value.userStats
            val updated = current.copy(selectedTitle = newTitle)
            userRepository.saveUserStats(updated)
            _uiState.update { it.copy(userStats = updated) }
        }
    }

    fun earnXpAndCoins(xpGained: Int, coinsGained: Int) {
        viewModelScope.launch {
            val current = userRepository.getUserStatsDirect() ?: _uiState.value.userStats
            val (newLevel, newXp) = LevelService().checkLevelUp(current.level, current.xp, xpGained)
            val updated = current.copy(
                level = newLevel,
                xp = newXp,
                coins = current.coins + coinsGained,
                totalXp = current.totalXp + xpGained,
                todayXpEarned = current.todayXpEarned + xpGained,
                todayCoinsEarned = current.todayCoinsEarned + coinsGained
            )
            userRepository.saveUserStats(updated)
            _uiState.update { it.copy(userStats = updated) }
        }
    }

    fun claimBadge(badgeId: String, rewardXp: Int = 50, rewardCoins: Int = 20) {
        val snapshot = _uiState.value.userStats
        if (snapshot.unlockedBadges.contains(badgeId)) return
        _uiState.update {
            if (it.userStats.unlockedBadges.contains(badgeId)) it
            else it.copy(userStats = it.userStats.copy(unlockedBadges = it.userStats.unlockedBadges + badgeId))
        }
        viewModelScope.launch {
            val current = userRepository.getUserStatsDirect() ?: snapshot
            if (current.unlockedBadges.contains(badgeId)) return@launch
            val (newLevel, newXp) = LevelService().checkLevelUp(current.level, current.xp, rewardXp)
            val updated = current.copy(
                unlockedBadges = current.unlockedBadges + badgeId,
                level = newLevel,
                xp = newXp,
                coins = current.coins + rewardCoins,
                totalXp = current.totalXp + rewardXp,
                todayXpEarned = current.todayXpEarned + rewardXp,
                todayCoinsEarned = current.todayCoinsEarned + rewardCoins
            )
            userRepository.saveUserStats(updated)
            _uiState.update { it.copy(userStats = updated) }
        }
    }

    fun trainSkill(
        skillId: String,
        minutes: Int,
        xpEarned: Int,
        notes: String = ""
    ): SkillTrainResult? {
        val result = skillManager.trainSkill(skillId, minutes, xpEarned, notes)
        if (result != null) {
            earnXpAndCoins(xpEarned, (xpEarned / 5).coerceAtLeast(1))
        }
        return result
    }

    fun addCustomSkill(
        nameEn: String,
        nameUk: String,
        category: SkillCategory,
        linkedAttribute: AttributeType,
        iconEmoji: String,
        descriptionEn: String = "",
        descriptionUk: String = "",
        colorHex: Long = 0xFF8B3DFFL,
        categories: List<String> = emptyList(),
        parentSkillId: String? = null
    ): Skill {
        return skillManager.addCustomSkill(
            nameEn = nameEn,
            nameUk = nameUk,
            category = category,
            linkedAttribute = linkedAttribute,
            iconEmoji = iconEmoji,
            descriptionEn = descriptionEn,
            descriptionUk = descriptionUk,
            colorHex = colorHex,
            categories = categories,
            parentSkillId = parentSkillId
        )
    }

    fun updateSkill(
        skillId: String,
        name: String,
        description: String,
        iconEmoji: String,
        colorHex: Long,
        categories: List<String>
    ) {
        skillManager.updateSkill(
            skillId = skillId,
            name = name,
            description = description,
            iconEmoji = iconEmoji,
            colorHex = colorHex,
            categories = categories
        )
    }

    fun deleteSkill(skillId: String) {
        skillManager.deleteSkill(skillId)
    }

    fun resetAll() {
        viewModelScope.launch {
            skillManager.resetAll()
            val currentStats = userRepository.getUserStatsDirect()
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
            _uiState.update { ProfileUiState(userStats = resetUser) }
        }
    }

    fun openMiniProfile() {
        _uiState.update { it.copy(showMiniProfile = true) }
    }

    fun closeMiniProfile() {
        _uiState.update { it.copy(showMiniProfile = false) }
    }
}

typealias UserViewModel = ProfileViewModel
