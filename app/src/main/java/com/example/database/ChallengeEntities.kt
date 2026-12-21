package com.example.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "challenges",
    indices = [
        Index(value = ["status"]),
        Index(value = ["category"]),
        Index(value = ["templateId"]),
        Index(value = ["createdAt"])
    ]
)
data class ChallengeEntity(
    @PrimaryKey val id: String,
    val userId: String = "default_user_id",
    val templateId: String? = null,
    val title: String,
    val description: String,
    val icon: String = "trophy",
    val coverImage: String = "",
    val category: String = "DISCIPLINE",
    val tagsCsv: String = "",
    val difficulty: String = "INTERMEDIATE",
    val type: String = "STANDARD",
    val startDate: String, // Always local ISO YYYY-MM-DD
    val endDate: String,   // Always local ISO YYYY-MM-DD
    val durationDays: Int = 30,
    val status: String = "ACTIVE",
    val objectivesJson: String = "[]",
    val rulesJson: String = "[]",
    val rewardsJson: String = "[]",
    val progress: Float = 0f,
    val accentColorHex: Long = 0xFF8B5CF6L,
    val linkedAttribute: String? = null,
    val notificationsEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val joinedAt: Long? = null,
    val completedAt: Long? = null,
    val rewardClaimed: Boolean = false,
    val isFeatured: Boolean = false,
    val allowRestart: Boolean = true,
    val notifiedMilestonesCsv: String = ""
)

@Entity(
    tableName = "challenge_events",
    indices = [
        Index(value = ["sourceModule"]),
        Index(value = ["sourceMetric"]),
        Index(value = ["dateIso"]),
        Index(value = ["timestamp"])
    ]
)
data class ChallengeEventEntity(
    @PrimaryKey val eventId: String,
    val eventType: String,
    val sourceModule: String,
    val sourceMetric: String,
    val value: Double = 1.0,
    val unit: String = "",
    val title: String = "",
    val subtitle: String = "",
    val dateIso: String, // Always local ISO YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis(),
    val referenceId: String? = null,
    val challengeId: String? = null,
    val metadataJson: String = "{}"
)

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenges ORDER BY updatedAt DESC")
    fun getAllChallengesFlow(): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges ORDER BY updatedAt DESC")
    suspend fun getAllChallengesDirect(): List<ChallengeEntity>

    @Query("SELECT * FROM challenges WHERE id = :id LIMIT 1")
    suspend fun getChallengeById(id: String): ChallengeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: ChallengeEntity)

    @Update
    suspend fun updateChallenge(challenge: ChallengeEntity)

    @Query("DELETE FROM challenges WHERE id = :id")
    suspend fun deleteChallengeById(id: String)

    @Query("DELETE FROM challenges")
    suspend fun deleteAllChallenges()

    @Query("SELECT * FROM challenge_events ORDER BY timestamp DESC")
    fun getAllEventsFlow(): Flow<List<ChallengeEventEntity>>

    @Query("SELECT * FROM challenge_events ORDER BY timestamp DESC")
    suspend fun getAllEventsDirect(): List<ChallengeEventEntity>

    @Query("SELECT * FROM challenge_events WHERE sourceModule = :module AND dateIso BETWEEN :startDate AND :endDate ORDER BY timestamp DESC")
    suspend fun getEventsForModuleInRange(module: String, startDate: String, endDate: String): List<ChallengeEventEntity>

    @Query("SELECT * FROM challenge_events WHERE eventId = :eventId LIMIT 1")
    suspend fun getEventById(eventId: String): ChallengeEventEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEventIgnoreDuplicate(event: ChallengeEventEntity): Long

    @Query("DELETE FROM challenge_events WHERE referenceId = :referenceId AND sourceModule = :module")
    suspend fun deleteEventsByReference(referenceId: String, module: String)

    @Query("DELETE FROM challenge_events")
    suspend fun deleteAllEvents()
}
