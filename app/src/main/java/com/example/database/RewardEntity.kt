package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rewards")
data class RewardEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val category: String, // Entertainment, Food & Drinks, Relax, Custom
    val coinCost: Int,
    val icon: String, // Emoji or icon code
    val isCustom: Boolean
)

@Entity(tableName = "redeemed_rewards")
data class RedeemedRewardEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val rewardId: String,
    val name: String,
    val icon: String,
    val coinsSpent: Int,
    val redeemedAt: Long
)
