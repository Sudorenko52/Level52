package com.example.services

import android.content.Context
import android.content.SharedPreferences
import com.example.models.AttributeType
import com.example.models.CharacterAttributeState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CompletionRewardSummary(
    val title: String,
    val isTask: Boolean,
    val xpEarned: Int,
    val coinsEarned: Int,
    val primaryAttribute: AttributeType?,
    val primaryAttributeXp: Int,
    val disciplineXp: Int,
    val levelUpNotice: String? = null
)

data class QuestCompletionSummary(
    val questId: String,
    val questTitle: String,
    val xpEarned: Int,
    val coinsEarned: Int,
    val chest: com.example.RewardChest,
    val primaryAttribute: AttributeType?,
    val primaryAttributeXp: Int,
    val levelUpNotice: String? = null,
    val playerLevelUp: Boolean = false,
    val newPlayerLevel: Int = 1
)

class CharacterManager private constructor(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("character_attributes_prefs", Context.MODE_PRIVATE)

    private val _attributes = MutableStateFlow<Map<AttributeType, CharacterAttributeState>>(loadAttributes())
    val attributes: StateFlow<Map<AttributeType, CharacterAttributeState>> = _attributes.asStateFlow()

    private val _rewardSummary = MutableStateFlow<CompletionRewardSummary?>(null)
    val rewardSummary: StateFlow<CompletionRewardSummary?> = _rewardSummary.asStateFlow()

    private val _questCompletionSummary = MutableStateFlow<QuestCompletionSummary?>(null)
    val questCompletionSummary: StateFlow<QuestCompletionSummary?> = _questCompletionSummary.asStateFlow()

    private val _levelUpMessage = MutableStateFlow<String?>(null)
    val levelUpMessage: StateFlow<String?> = _levelUpMessage.asStateFlow()

    fun dismissRewardSummary() {
        _rewardSummary.value = null
    }

    fun dismissQuestCompletionSummary() {
        _questCompletionSummary.value = null
    }

    fun dismissLevelUpToast() {
        _levelUpMessage.value = null
    }

    fun resetAll() {
        prefs.edit().clear().apply()
        val resetStates = AttributeType.values().associateWith { type ->
            CharacterAttributeState(
                type = type,
                level = 1,
                currentXp = 0,
                maxXp = 100,
                todayXp = 0,
                weekXp = 0,
                allTimeXp = 0
            )
        }
        _attributes.value = resetStates
        resetStates.values.forEach { saveAttribute(it) }
    }

    private fun loadAttributes(): Map<AttributeType, CharacterAttributeState> {
        return AttributeType.values().associateWith { type ->
            val lvl = prefs.getInt("attr_${type.id}_level", type.defaultLevel)
            val currXp = prefs.getInt("attr_${type.id}_curr_xp", type.defaultXp)
            val maxXp = prefs.getInt("attr_${type.id}_max_xp", type.defaultMaxXp)
            val todayXp = prefs.getInt("attr_${type.id}_today_xp", type.defaultTodayXp)
            val weekXp = prefs.getInt("attr_${type.id}_week_xp", type.defaultWeekXp)
            val allTimeXp = prefs.getInt("attr_${type.id}_all_time_xp", type.defaultAllTimeXp)

            CharacterAttributeState(
                type = type,
                level = lvl,
                currentXp = currXp,
                maxXp = maxXp,
                todayXp = todayXp,
                weekXp = weekXp,
                allTimeXp = allTimeXp
            )
        }
    }

    private fun saveAttribute(state: CharacterAttributeState) {
        prefs.edit()
            .putInt("attr_${state.type.id}_level", state.level)
            .putInt("attr_${state.type.id}_curr_xp", state.currentXp)
            .putInt("attr_${state.type.id}_max_xp", state.maxXp)
            .putInt("attr_${state.type.id}_today_xp", state.todayXp)
            .putInt("attr_${state.type.id}_week_xp", state.weekXp)
            .putInt("attr_${state.type.id}_all_time_xp", state.allTimeXp)
            .apply()
    }

    fun recordCompletion(
        title: String,
        isTask: Boolean,
        xpEarned: Int,
        coinsEarned: Int,
        characterAttributeString: String?,
        primaryXp: Int = xpEarned,
        disciplineXp: Int = 2
    ) {
        val primaryType = characterAttributeString?.let { str ->
            AttributeType.values().find { it.id.equals(str, ignoreCase = true) || it.displayName.equals(str, ignoreCase = true) }
        }

        var levelUpNotice: String? = null

        // 1. Add XP to primary attribute if specified (and not Discipline itself)
        if (primaryType != null && primaryType != AttributeType.DISCIPLINE) {
            val notice = addXpToAttribute(primaryType, primaryXp)
            if (notice != null) levelUpNotice = notice
        }

        // 2. Add Discipline XP automatically for all completions
        val discNotice = addXpToAttribute(AttributeType.DISCIPLINE, disciplineXp)
        if (discNotice != null && levelUpNotice == null) {
            levelUpNotice = discNotice
        }

        // 3. Reward summary is not posted for normal inline tasks so task ticking is instant as per reference video
    }

    fun recordQuestCompletion(
        questId: String,
        title: String,
        xpEarned: Int,
        coinsEarned: Int,
        chest: com.example.RewardChest,
        characteristicString: String?,
        playerLevelUp: Boolean = false,
        newPlayerLevel: Int = 1
    ): QuestCompletionSummary {
        val primaryType = characteristicString?.let { str ->
            AttributeType.values().find {
                it.id.equals(str, ignoreCase = true) ||
                it.displayName.equals(str, ignoreCase = true) ||
                it.name.equals(str, ignoreCase = true)
            }
        }

        var levelUpNotice: String? = null
        val statXpAmount = 5

        if (primaryType != null && primaryType != AttributeType.DISCIPLINE) {
            val notice = addXpToAttribute(primaryType, statXpAmount)
            if (notice != null) levelUpNotice = notice
        }

        val discNotice = addXpToAttribute(AttributeType.DISCIPLINE, 5)
        if (discNotice != null && levelUpNotice == null) {
            levelUpNotice = discNotice
        }

        val summary = QuestCompletionSummary(
            questId = questId,
            questTitle = title,
            xpEarned = xpEarned,
            coinsEarned = coinsEarned,
            chest = chest,
            primaryAttribute = if (primaryType != AttributeType.DISCIPLINE) primaryType else null,
            primaryAttributeXp = if (primaryType != null && primaryType != AttributeType.DISCIPLINE) statXpAmount else 0,
            levelUpNotice = levelUpNotice,
            playerLevelUp = playerLevelUp,
            newPlayerLevel = newPlayerLevel
        )
        _questCompletionSummary.value = summary
        return summary
    }

    fun addXpToAttribute(type: AttributeType, xpAmount: Int): String? {
        if (xpAmount <= 0) return null
        var levelUpNotice: String? = null

        _attributes.update { currentMap ->
            val currentState = currentMap[type] ?: CharacterAttributeState(type)
            var newXp = currentState.currentXp + xpAmount
            var newLevel = currentState.level
            var newMaxXp = currentState.maxXp
            val newTodayXp = currentState.todayXp + xpAmount
            val newWeekXp = currentState.weekXp + xpAmount
            val newAllTimeXp = currentState.allTimeXp + xpAmount

            if (newXp >= newMaxXp) {
                newXp -= newMaxXp
                newLevel += 1
                newMaxXp = (newMaxXp * 1.15).toInt()
                levelUpNotice = "${type.displayName} Level Up! Lv. $newLevel 🎉"
                _levelUpMessage.value = levelUpNotice
            }

            val newState = currentState.copy(
                level = newLevel,
                currentXp = newXp,
                maxXp = newMaxXp,
                todayXp = newTodayXp,
                weekXp = newWeekXp,
                allTimeXp = newAllTimeXp
            )
            saveAttribute(newState)

            currentMap.toMutableMap().apply {
                put(type, newState)
            }
        }

        return levelUpNotice
    }

    companion object {
        @Volatile
        private var INSTANCE: CharacterManager? = null

        fun getInstance(context: Context): CharacterManager {
            return INSTANCE ?: synchronized(this) {
                val instance = CharacterManager(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
