package com.example.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users LIMIT 1")
    fun getUserFlow(): Flow<UserEntity?>

    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getUserDirect(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasksFlow(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks")
    suspend fun getAllTasksDirect(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: String)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    @Query("DELETE FROM tasks WHERE status IN ('COMPLETED', 'ARCHIVED_COMPLETED')")
    suspend fun deleteCompletedTasks()

    // Task tags N:M helpers
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaskTag(crossRef: TaskTagCrossRef)

    @Query("DELETE FROM task_tags WHERE taskId = :taskId")
    suspend fun deleteTagsForTask(taskId: String)

    @Query("DELETE FROM task_tags")
    suspend fun deleteAllTaskTags()

    @Query("SELECT t.* FROM tags t INNER JOIN task_tags tt ON t.id = tt.tagId WHERE tt.taskId = :taskId")
    fun getTagsForTaskFlow(taskId: String): Flow<List<TagEntity>>
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun getAllHabitsFlow(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits")
    suspend fun getAllHabitsDirect(): List<HabitEntity>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabitById(id: String): HabitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabitById(id: String)

    // Habit tags N:M helpers
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitTag(crossRef: HabitTagCrossRef)

    @Query("DELETE FROM habit_tags WHERE habitId = :habitId")
    suspend fun deleteTagsForHabit(habitId: String)

    @Query("SELECT t.* FROM tags t INNER JOIN habit_tags ht ON t.id = ht.tagId WHERE ht.habitId = :habitId")
    fun getTagsForHabitFlow(habitId: String): Flow<List<TagEntity>>
}

@Dao
interface QuestDao {
    @Query("SELECT * FROM quests ORDER BY createdAt DESC")
    fun getAllQuestsFlow(): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests")
    suspend fun getAllQuestsDirect(): List<QuestEntity>

    @Query("SELECT * FROM quests WHERE id = :id")
    suspend fun getQuestById(id: String): QuestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuest(quest: QuestEntity)

    @Update
    suspend fun updateQuest(quest: QuestEntity)

    @Query("DELETE FROM quests WHERE id = :id")
    suspend fun deleteQuestById(id: String)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements")
    fun getAllAchievementsFlow(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: AchievementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Update
    suspend fun updateAchievement(achievement: AchievementEntity)
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY createdAt DESC")
    fun getAllLogsFlow(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActivityLogEntity)

    @Query("DELETE FROM activity_logs")
    suspend fun clearLogs()

    @Query("DELETE FROM activity_logs WHERE type = 'TASK'")
    suspend fun deleteTaskLogs()

    @Query("DELETE FROM activity_logs WHERE type = 'TASK' AND referenceId = :taskId")
    suspend fun deleteLogsForTask(taskId: String)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings LIMIT 1")
    fun getSettingsFlow(): Flow<SettingsEntity?>

    @Query("SELECT * FROM settings LIMIT 1")
    suspend fun getSettingsDirect(): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: SettingsEntity)

    @Update
    suspend fun updateSettings(settings: SettingsEntity)
}

@Dao
interface TagDao {
    @Query("SELECT * FROM tags")
    fun getAllTagsFlow(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tags")
    suspend fun getAllTagsDirect(): List<TagEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTag(tag: TagEntity)

    @Query("SELECT * FROM tags WHERE name = :name LIMIT 1")
    suspend fun getTagByName(name: String): TagEntity?

    @Query("DELETE FROM tags WHERE id = :id")
    suspend fun deleteTagById(id: String)
}

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions ORDER BY createdAt DESC")
    fun getAllFocusSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions ORDER BY createdAt DESC")
    suspend fun getAllFocusSessionsDirect(): List<FocusSessionEntity>

    @Query("SELECT * FROM focus_sessions WHERE category = :category ORDER BY createdAt DESC")
    suspend fun getFocusSessionsByCategoryDirect(category: String): List<FocusSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSession(session: FocusSessionEntity)

    @Query("DELETE FROM focus_sessions WHERE id = :id")
    suspend fun deleteFocusSessionById(id: String)

    @Query("DELETE FROM focus_sessions")
    suspend fun clearAllFocusSessions()
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun getAllNotificationsFlow(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun getUnreadCountFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteNotificationById(id: String)

    @Query("DELETE FROM notifications")
    suspend fun clearAllNotifications()

    @Query("DELETE FROM notifications WHERE type = 'Task'")
    suspend fun deleteTaskNotifications()
}

@Dao
interface RewardDao {
    @Query("SELECT * FROM rewards")
    fun getAllRewardsFlow(): Flow<List<RewardEntity>>

    @Query("SELECT * FROM rewards")
    suspend fun getAllRewardsDirect(): List<RewardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReward(reward: RewardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRewards(rewards: List<RewardEntity>)

    @Update
    suspend fun updateReward(reward: RewardEntity)

    @Query("DELETE FROM rewards WHERE id = :id")
    suspend fun deleteRewardById(id: String)

    @Query("DELETE FROM rewards WHERE isCustom = 1")
    suspend fun deleteAllCustomRewards()
}

@Dao
interface RedeemedRewardDao {
    @Query("SELECT * FROM redeemed_rewards ORDER BY redeemedAt DESC")
    fun getAllRedeemedRewardsFlow(): Flow<List<RedeemedRewardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRedeemedReward(redeemed: RedeemedRewardEntity)

    @Query("DELETE FROM redeemed_rewards")
    suspend fun clearAllRedeemedRewards()
}

@Dao
interface PlannerDao {
    @Query("SELECT * FROM planner_items ORDER BY startTime ASC")
    fun getAllPlannerItemsFlow(): Flow<List<PlannerItemEntity>>

    @Query("SELECT * FROM planner_items WHERE date = :date ORDER BY startTime ASC")
    fun getPlannerItemsForDateFlow(date: String): Flow<List<PlannerItemEntity>>

    @Query("SELECT * FROM planner_items WHERE id = :id")
    suspend fun getPlannerItemById(id: String): PlannerItemEntity?

    @Query("SELECT * FROM planner_items WHERE taskId = :taskId LIMIT 1")
    suspend fun getPlannerItemByTaskId(taskId: String): PlannerItemEntity?

    @Query("SELECT * FROM planner_items WHERE taskId = :taskId AND date = :date LIMIT 1")
    suspend fun getPlannerItemByTaskIdAndDate(taskId: String, date: String): PlannerItemEntity?

    @Query("SELECT * FROM planner_items WHERE taskId = :taskId")
    suspend fun getAllPlannerItemsByTaskId(taskId: String): List<PlannerItemEntity>

    @Query("SELECT * FROM planner_items WHERE habitId = :habitId LIMIT 1")
    suspend fun getPlannerItemByHabitId(habitId: String): PlannerItemEntity?

    @Query("SELECT * FROM planner_items WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun getPlannerItemByHabitIdAndDate(habitId: String, date: String): PlannerItemEntity?

    @Query("SELECT * FROM planner_items WHERE habitId = :habitId")
    suspend fun getAllPlannerItemsByHabitId(habitId: String): List<PlannerItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlannerItem(item: PlannerItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlannerItems(items: List<PlannerItemEntity>)

    @Update
    suspend fun updatePlannerItem(item: PlannerItemEntity)

    @Query("DELETE FROM planner_items WHERE id = :id")
    suspend fun deletePlannerItemById(id: String)

    @Query("DELETE FROM planner_items WHERE taskId = :taskId")
    suspend fun deletePlannerItemByTaskId(taskId: String)

    @Query("DELETE FROM planner_items WHERE taskId = :taskId AND date = :date")
    suspend fun deletePlannerItemByTaskIdAndDate(taskId: String, date: String)

    @Query("DELETE FROM planner_items WHERE habitId = :habitId")
    suspend fun deletePlannerItemByHabitId(habitId: String)

    @Query("DELETE FROM planner_items WHERE habitId = :habitId AND date = :date")
    suspend fun deletePlannerItemByHabitIdAndDate(habitId: String, date: String)

    @Query("SELECT * FROM planner_items")
    suspend fun getAllPlannerItemsDirect(): List<PlannerItemEntity>

    @Query("SELECT * FROM planner_items WHERE date = :date")
    suspend fun getPlannerItemsForDateDirect(date: String): List<PlannerItemEntity>

    @Query("DELETE FROM planner_items WHERE id IN ('seed_study_czech', 'seed_gym')")
    suspend fun deleteSampleDuplicates()

    @Query("DELETE FROM planner_items WHERE (id LIKE 'planner_task_%' OR (taskId IS NOT NULL AND taskId != ''))")
    suspend fun deleteAllTaskPlannerItems()

    @Query("DELETE FROM planner_items WHERE (id LIKE 'planner_task_%' OR (taskId IS NOT NULL AND taskId != '')) AND status = 'COMPLETED'")
    suspend fun deleteCompletedTaskPlannerItems()
}

