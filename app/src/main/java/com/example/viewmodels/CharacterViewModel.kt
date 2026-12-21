package com.example.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.models.AttributeType
import com.example.models.CharacterAttributeState
import com.example.services.CharacterManager
import com.example.services.CompletionRewardSummary
import kotlinx.coroutines.flow.StateFlow

class CharacterViewModel(application: Application) : AndroidViewModel(application) {

    private val characterManager = CharacterManager.getInstance(application)

    val attributes: StateFlow<Map<AttributeType, CharacterAttributeState>> = characterManager.attributes
    val levelUpMessage: StateFlow<String?> = characterManager.levelUpMessage
    val rewardSummary: StateFlow<CompletionRewardSummary?> = characterManager.rewardSummary

    val overallPower: Int
        get() {
            val currentMap = attributes.value
            val totalLevels = currentMap.values.sumOf { it.level }
            val totalAllTimeXp = currentMap.values.sumOf { it.allTimeXp }
            return (totalLevels * 50) + (totalAllTimeXp / 52)
        }

    fun dismissLevelUpToast() {
        characterManager.dismissLevelUpToast()
    }

    fun dismissRewardSummary() {
        characterManager.dismissRewardSummary()
    }

    fun resetAll() {
        characterManager.resetAll()
    }

    fun recordActivityCompleted(
        type: AttributeType,
        primaryXp: Int,
        secondaryXp: Int = 2,
        activityName: String
    ) {
        characterManager.recordCompletion(
            title = activityName,
            isTask = true,
            xpEarned = primaryXp,
            coinsEarned = 2,
            characterAttributeString = type.id,
            primaryXp = primaryXp,
            disciplineXp = secondaryXp
        )
    }
}

