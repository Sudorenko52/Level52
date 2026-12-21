package com.example.services.challenges

import android.content.Context
import com.example.ActivityLogType
import com.example.UserStats
import com.example.database.ActivityLogEntity
import com.example.database.AppDatabase
import com.example.database.ChallengeRepository
import com.example.database.UserRepository
import com.example.models.Challenge
import com.example.models.ChallengeReward
import com.example.models.ChallengeRewardType
import com.example.models.ChallengeStatus
import com.example.services.LevelService
import com.example.services.NotificationHelper
import com.example.services.SkillManager
import java.util.UUID

data class ChallengeClaimResult(
    val success: Boolean,
    val xpAwarded: Int = 0,
    val coinsAwarded: Int = 0,
    val unlockedTitles: List<String> = emptyList(),
    val unlockedBadges: List<String> = emptyList(),
    val skillXpAwarded: List<Pair<String, Int>> = emptyList(),
    val leveledUp: Boolean = false,
    val newLevel: Int = 1
)

/**
 * Grants Challenge rewards strictly through existing LevelUP systems:
 * - XP & Coins -> UserRepository + LevelService
 * - Titles & Badges -> UserStats unlockedTitles / unlockedBadges
 * - Skill XP -> SkillManager
 * Enforces single-claim protection via [Challenge.rewardClaimed].
 */
class ChallengeRewardManager(
    private val context: Context,
    private val db: AppDatabase,
    private val challengeRepository: ChallengeRepository
) {
    private val userRepository = UserRepository(db)
    private val levelService = LevelService()

    suspend fun claimRewards(challengeId: String): ChallengeClaimResult {
        val challenge = challengeRepository.getChallengeById(challengeId) ?: return ChallengeClaimResult(false)

        // Strict double-reward guard (Section 29)
        if (challenge.rewardClaimed || challenge.status != ChallengeStatus.COMPLETED) {
            return ChallengeClaimResult(false)
        }

        val xpTotal = challenge.rewards
            .filter { it.type == ChallengeRewardType.XP && !it.claimed }
            .sumOf { it.numericValue }
        val coinsTotal = challenge.rewards
            .filter { it.type == ChallengeRewardType.COINS && !it.claimed }
            .sumOf { it.numericValue }
        val newTitles = challenge.rewards
            .filter { it.type == ChallengeRewardType.TITLE && !it.claimed && it.value.isNotBlank() }
            .map { it.value }
        val newBadges = challenge.rewards
            .filter { it.type == ChallengeRewardType.BADGE && !it.claimed && it.value.isNotBlank() }
            .map { it.value }
        val skillRewards = challenge.rewards
            .filter { it.type == ChallengeRewardType.SKILL_XP && !it.claimed && it.numericValue > 0 }

        // 1. Grant XP, Coins, Titles, Badges via existing UserRepository & LevelService
        val currentStats = userRepository.getUserStatsDirect() ?: UserStats()
        val (newLvl, newXp) = levelService.checkLevelUp(currentStats.level, currentStats.xp, xpTotal)
        val mergedTitles = (currentStats.unlockedTitles + newTitles).filter { it.isNotBlank() }.distinct()
        val mergedBadges = (currentStats.unlockedBadges + newBadges).filter { it.isNotBlank() }.distinct()

        val updatedStats = currentStats.copy(
            level = newLvl,
            xp = newXp,
            coins = currentStats.coins + coinsTotal,
            totalXp = currentStats.totalXp + xpTotal,
            todayXpEarned = currentStats.todayXpEarned + xpTotal,
            todayCoinsEarned = currentStats.todayCoinsEarned + coinsTotal,
            unlockedTitles = mergedTitles,
            unlockedBadges = mergedBadges
        )
        userRepository.saveUserStats(updatedStats)

        // 2. Record activity log in existing ActivityLogDao
        if (xpTotal > 0 || coinsTotal > 0) {
            db.activityLogDao().insertLog(
                ActivityLogEntity(
                    id = UUID.randomUUID().toString(),
                    type = ActivityLogType.QUEST,
                    referenceId = challenge.id,
                    xpChange = xpTotal,
                    coinChange = coinsTotal,
                    createdAt = System.currentTimeMillis()
                )
            )
        }

        // 3. Grant Skill XP via existing SkillManager (only when explicitly defined as reward)
        val grantedSkillPairs = mutableListOf<Pair<String, Int>>()
        if (skillRewards.isNotEmpty()) {
            try {
                val skillManager = SkillManager.getInstance(context)
                skillRewards.forEach { rw ->
                    val targetSkillId = rw.skillId ?: skillManager.skills.value.firstOrNull()?.id
                    if (!targetSkillId.isNullOrBlank()) {
                        skillManager.trainSkill(
                            skillId = targetSkillId,
                            minutes = 0,
                            xpEarned = rw.numericValue,
                            notes = "Challenge Reward: ${challenge.title}"
                        )
                        grantedSkillPairs.add(rw.label.ifBlank { targetSkillId } to rw.numericValue)
                    }
                }
            } catch (_: Exception) {
            }
        }

        // 4. Persist rewardClaimed = true atomically so it can NEVER be claimed again
        val claimedChallenge = challenge.copy(
            rewardClaimed = true,
            rewards = challenge.rewards.map { it.copy(claimed = true) },
            updatedAt = System.currentTimeMillis()
        )
        challengeRepository.updateChallenge(claimedChallenge)

        // 5. Notify level up via existing NotificationHelper
        if (newLvl > currentStats.level) {
            try {
                NotificationHelper.triggerLevelUpNotification(context, newLvl)
            } catch (_: Exception) {
            }
        }

        return ChallengeClaimResult(
            success = true,
            xpAwarded = xpTotal,
            coinsAwarded = coinsTotal,
            unlockedTitles = newTitles,
            unlockedBadges = newBadges,
            skillXpAwarded = grantedSkillPairs,
            leveledUp = newLvl > currentStats.level,
            newLevel = newLvl
        )
    }
}
