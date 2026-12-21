package com.example.database

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart

class RewardRepository(private val db: AppDatabase) {
    private val rewardDao = db.rewardDao()
    private val redeemedRewardDao = db.redeemedRewardDao()

    val allRewards: Flow<List<RewardEntity>> = rewardDao.getAllRewardsFlow()
        .onStart { seedIfNeeded() }

    val allRedeemedRewards: Flow<List<RedeemedRewardEntity>> = redeemedRewardDao.getAllRedeemedRewardsFlow()

    suspend fun seedIfNeeded() {
        val existing = rewardDao.getAllRewardsDirect()
        val standardIds = listOf("std_1", "std_2", "std_3", "std_4", "std_5")
        val hasStandards = existing.any { it.id in standardIds }
        if (!hasStandards) {
            val defaults = listOf(
                RewardEntity(
                    id = "std_1",
                    name = "Play Games (60 min)",
                    description = "Take some time to enjoy your favorite games.",
                    category = "Entertainment",
                    coinCost = 100,
                    icon = "🎮",
                    isCustom = false
                ),
                RewardEntity(
                    id = "std_2",
                    name = "Any Soda 0.5L",
                    description = "Enjoy a refreshing soda with your favorite meal.",
                    category = "Food & Drinks",
                    coinCost = 50,
                    icon = "🥤",
                    isCustom = false
                ),
                RewardEntity(
                    id = "std_3",
                    name = "Energy Drink 0.5L",
                    description = "Boost your energy and stay focused.",
                    category = "Food & Drinks",
                    coinCost = 90,
                    icon = "⚡",
                    isCustom = false
                ),
                RewardEntity(
                    id = "std_4",
                    name = "Food Delivery (1 time)",
                    description = "Treat yourself to any food you love. One delivery.",
                    category = "Food & Drinks",
                    coinCost = 250,
                    icon = "🍔",
                    isCustom = false
                ),
                RewardEntity(
                    id = "std_5",
                    name = "Watch a Movie",
                    description = "Relax and enjoy a great movie or series.",
                    category = "Entertainment",
                    coinCost = 150,
                    icon = "🎬",
                    isCustom = false
                )
            )
            rewardDao.insertRewards(defaults)
        }
    }

    suspend fun saveReward(reward: RewardEntity) {
        rewardDao.insertReward(reward)
    }

    suspend fun updateReward(reward: RewardEntity) {
        rewardDao.updateReward(reward)
    }

    suspend fun deleteRewardById(id: String) {
        rewardDao.deleteRewardById(id)
    }

    suspend fun insertRedeemedReward(redeemed: RedeemedRewardEntity) {
        redeemedRewardDao.insertRedeemedReward(redeemed)
    }

    suspend fun resetAll() {
        rewardDao.deleteAllCustomRewards()
        val standardIds = listOf("std_1", "std_2", "std_3", "std_4", "std_5")
        standardIds.forEach { rewardDao.deleteRewardById(it) }
        seedIfNeeded()
        redeemedRewardDao.clearAllRedeemedRewards()
    }
}
