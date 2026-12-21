package com.example.viewmodels

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.example.BaseViewModel
import com.example.database.RewardEntity
import com.example.database.RedeemedRewardEntity
import com.example.database.RewardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RewardUiState(
    val rewards: List<RewardEntity> = emptyList(),
    val redeemedRewards: List<RedeemedRewardEntity> = emptyList(),
    val selectedCategory: String = "All",
    val snackbarMessage: String? = null
)

class RewardViewModel(application: Application) : BaseViewModel(application) {

    private val rewardRepository = RewardRepository(db)

    private val _uiState = MutableStateFlow(RewardUiState())
    val uiState: StateFlow<RewardUiState> = _uiState.asStateFlow()

    init {
        // Collect rewards
        viewModelScope.launch {
            rewardRepository.allRewards.collect { list ->
                _uiState.update { it.copy(rewards = list) }
            }
        }
        // Collect history
        viewModelScope.launch {
            rewardRepository.allRedeemedRewards.collect { history ->
                _uiState.update { it.copy(redeemedRewards = history) }
            }
        }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun addCustomReward(name: String, description: String, category: String, coinCost: Int, icon: String) {
        viewModelScope.launch {
            val id = "custom_" + System.currentTimeMillis()
            val reward = RewardEntity(
                id = id,
                name = name,
                description = description,
                category = category,
                coinCost = coinCost,
                icon = icon,
                isCustom = true
            )
            rewardRepository.saveReward(reward)
        }
    }

    fun updateReward(id: String, name: String, description: String, category: String, coinCost: Int, icon: String, isCustom: Boolean) {
        viewModelScope.launch {
            val reward = RewardEntity(
                id = id,
                name = name,
                description = description,
                category = category,
                coinCost = coinCost,
                icon = icon,
                isCustom = isCustom
            )
            rewardRepository.updateReward(reward)
        }
    }

    fun deleteReward(id: String) {
        viewModelScope.launch {
            rewardRepository.deleteRewardById(id)
        }
    }

    fun redeemReward(reward: RewardEntity, onCompleted: (Boolean) -> Unit) {
        viewModelScope.launch {
            val stats = userRepository.getUserStatsDirect()
            if (stats == null) {
                onCompleted(false)
                return@launch
            }
            if (stats.coins < reward.coinCost) {
                onCompleted(false)
                return@launch
            }

            // Deduct coins
            val updated = stats.copy(coins = stats.coins - reward.coinCost)
            userRepository.saveUserStats(updated)

            // Log redemption
            val redeemed = RedeemedRewardEntity(
                rewardId = reward.id,
                name = reward.name,
                icon = reward.icon,
                coinsSpent = reward.coinCost,
                redeemedAt = System.currentTimeMillis()
            )
            rewardRepository.insertRedeemedReward(redeemed)

            // Trigger snackbar
            _uiState.update { it.copy(snackbarMessage = "Reward Redeemed: -${reward.coinCost} Coins") }
            onCompleted(true)
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun resetRewards() {
        viewModelScope.launch {
            rewardRepository.resetAll()
            userRepository.getUserStatsDirect()?.let {
                userRepository.saveUserStats(it.copy(coins = 0))
            }
        }
    }
}
