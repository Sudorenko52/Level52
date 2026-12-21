package com.example.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "objective_period_records",
    indices = [
        Index(value = ["challengeId", "objectiveId", "periodKey"], unique = true),
        Index(value = ["challengeId"]),
        Index(value = ["periodStart"])
    ]
)
data class ObjectivePeriodRecordEntity(
    @PrimaryKey val id: String,
    val challengeId: String,
    val objectiveId: String,
    val periodKey: String,
    val periodStart: String,
    val periodEnd: String,
    val measuredValue: Double,
    val targetValue: Double,
    val status: String, // NOT_RECORDED, IN_PROGRESS, COMPLETED, VIOLATED
    val detailNote: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "manual_checkins",
    indices = [
        Index(value = ["challengeId", "objectiveId", "localDate"], unique = true),
        Index(value = ["challengeId"]),
        Index(value = ["localDate"])
    ]
)
data class ManualCheckInEntity(
    @PrimaryKey val id: String,
    val challengeId: String,
    val objectiveId: String,
    val ruleTitle: String,
    val localDate: String,
    val status: String, // NOT_RECORDED, COMPLETED, VIOLATED
    val note: String = "",
    val isPrivate: Boolean = false,
    val historyJson: String = "[]",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "weekly_reviews",
    indices = [
        Index(value = ["challengeId", "weekNumber"], unique = true),
        Index(value = ["challengeId"])
    ]
)
data class WeeklyReviewEntity(
    @PrimaryKey val id: String,
    val challengeId: String,
    val weekNumber: Int,
    val periodStart: String,
    val periodEnd: String,
    val wentWell: String = "",
    val failedAndWhy: String = "",
    val bestAchievement: String = "",
    val shouldImprove: String = "",
    val nextWeekGoalsJson: String = "[]",
    val statsSnapshotJson: String = "{}",
    val completedAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "social_media_logs",
    indices = [
        Index(value = ["localDate", "source"], unique = true),
        Index(value = ["localDate"])
    ]
)
data class SocialMediaLogEntity(
    @PrimaryKey val id: String,
    val localDate: String,
    val tiktokMinutes: Int = 0,
    val instagramMinutes: Int = 0,
    val source: String = "MANUAL", // USAGE_STATS or MANUAL
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "sport_workouts",
    indices = [
        Index(value = ["dateIso"]),
        Index(value = ["status"])
    ]
)
data class SportWorkoutEntity(
    @PrimaryKey val id: String,
    val title: String,
    val durationMinutes: Int = 45,
    val dateIso: String,
    val status: String = "COMPLETED", // COMPLETED or CANCELLED
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface WinterArcDao {
    // Objective Period Records
    @Query("SELECT * FROM objective_period_records WHERE challengeId = :challengeId ORDER BY periodStart DESC")
    fun getPeriodRecordsFlow(challengeId: String): Flow<List<ObjectivePeriodRecordEntity>>

    @Query("SELECT * FROM objective_period_records WHERE challengeId = :challengeId AND objectiveId = :objectiveId ORDER BY periodStart DESC")
    suspend fun getPeriodRecordsForObjectiveDirect(challengeId: String, objectiveId: String): List<ObjectivePeriodRecordEntity>

    @Query("SELECT * FROM objective_period_records WHERE challengeId = :challengeId ORDER BY periodStart DESC")
    suspend fun getPeriodRecordsDirect(challengeId: String): List<ObjectivePeriodRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPeriodRecords(records: List<ObjectivePeriodRecordEntity>)

    @Query("DELETE FROM objective_period_records WHERE challengeId = :challengeId")
    suspend fun deletePeriodRecordsForChallenge(challengeId: String)

    // Manual Check-Ins
    @Query("SELECT * FROM manual_checkins WHERE challengeId = :challengeId ORDER BY localDate DESC")
    fun getManualCheckInsFlow(challengeId: String): Flow<List<ManualCheckInEntity>>

    @Query("SELECT * FROM manual_checkins WHERE challengeId = :challengeId ORDER BY localDate DESC")
    suspend fun getManualCheckInsDirect(challengeId: String): List<ManualCheckInEntity>

    @Query("SELECT * FROM manual_checkins WHERE challengeId = :challengeId AND objectiveId = :objectiveId ORDER BY localDate DESC")
    suspend fun getManualCheckInsForObjectiveDirect(challengeId: String, objectiveId: String): List<ManualCheckInEntity>

    @Query("SELECT * FROM manual_checkins WHERE challengeId = :challengeId AND objectiveId = :objectiveId AND localDate = :localDate LIMIT 1")
    suspend fun getManualCheckInForDay(challengeId: String, objectiveId: String, localDate: String): ManualCheckInEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertManualCheckIn(entity: ManualCheckInEntity)

    @Query("DELETE FROM manual_checkins WHERE id = :id")
    suspend fun deleteManualCheckInById(id: String)

    // Weekly Reviews
    @Query("SELECT * FROM weekly_reviews WHERE challengeId = :challengeId ORDER BY weekNumber DESC")
    fun getWeeklyReviewsFlow(challengeId: String): Flow<List<WeeklyReviewEntity>>

    @Query("SELECT * FROM weekly_reviews WHERE challengeId = :challengeId ORDER BY weekNumber DESC")
    suspend fun getWeeklyReviewsDirect(challengeId: String): List<WeeklyReviewEntity>

    @Query("SELECT * FROM weekly_reviews WHERE challengeId = :challengeId AND weekNumber = :weekNumber LIMIT 1")
    suspend fun getWeeklyReviewForWeek(challengeId: String, weekNumber: Int): WeeklyReviewEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyReview(entity: WeeklyReviewEntity)

    // Social Media Logs
    @Query("SELECT * FROM social_media_logs ORDER BY localDate DESC")
    fun getAllSocialMediaLogsFlow(): Flow<List<SocialMediaLogEntity>>

    @Query("SELECT * FROM social_media_logs WHERE localDate BETWEEN :startDate AND :endDate ORDER BY localDate DESC")
    suspend fun getSocialMediaLogsInRange(startDate: String, endDate: String): List<SocialMediaLogEntity>

    @Query("SELECT * FROM social_media_logs WHERE localDate = :localDate")
    suspend fun getSocialMediaLogsForDay(localDate: String): List<SocialMediaLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSocialMediaLog(entity: SocialMediaLogEntity)

    @Query("DELETE FROM social_media_logs WHERE localDate = :localDate AND source = :source")
    suspend fun deleteSocialMediaLogByDayAndSource(localDate: String, source: String)

    // Sport Workouts (source-of-truth table for Sport module)
    @Query("SELECT * FROM sport_workouts ORDER BY createdAt DESC")
    fun getAllSportWorkoutsFlow(): Flow<List<SportWorkoutEntity>>

    @Query("SELECT * FROM sport_workouts ORDER BY createdAt DESC")
    suspend fun getAllSportWorkoutsDirect(): List<SportWorkoutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSportWorkout(entity: SportWorkoutEntity)

    @Query("UPDATE sport_workouts SET status = :status WHERE id = :id")
    suspend fun updateSportWorkoutStatus(id: String, status: String)

    @Query("DELETE FROM sport_workouts WHERE id = :id")
    suspend fun deleteSportWorkoutById(id: String)
}
