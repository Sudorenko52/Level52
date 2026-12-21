package com.example.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserEntity::class,
        TaskEntity::class,
        HabitEntity::class,
        QuestEntity::class,
        AchievementEntity::class,
        ActivityLogEntity::class,
        SettingsEntity::class,
        TagEntity::class,
        TaskTagCrossRef::class,
        HabitTagCrossRef::class,
        FocusSessionEntity::class,
        NotificationEntity::class,
        RewardEntity::class,
        RedeemedRewardEntity::class,
        AccountEntity::class,
        WealthTransactionEntity::class,
        SavingsGoalEntity::class,
        VaultNoteEntity::class,
        PlannerItemEntity::class,
        WeeklyBudgetEntity::class,
        NutritionGoalsEntity::class,
        MealEntryEntity::class,
        WaterEntryEntity::class,
        SavedMealEntity::class,
        FoodItemEntity::class,
        MedicalProfileEntity::class,
        SymptomEntryEntity::class,
        MedicationEntity::class,
        CheckupEntity::class,
        MedicalNoteEntity::class,
        VitalEntryEntity::class,
        VitalRecordEntity::class,
        WorkspaceProjectEntity::class,
        WorkspaceGoalEntity::class,
        WorkspaceIdeaEntity::class,
        WorkspaceResourceEntity::class,
        ChallengeEntity::class,
        ChallengeEventEntity::class,
        ObjectivePeriodRecordEntity::class,
        ManualCheckInEntity::class,
        WeeklyReviewEntity::class,
        SocialMediaLogEntity::class,
        SportWorkoutEntity::class
    ],
    version = 27,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun taskDao(): TaskDao
    abstract fun habitDao(): HabitDao
    abstract fun questDao(): QuestDao
    abstract fun achievementDao(): AchievementDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun settingsDao(): SettingsDao
    abstract fun tagDao(): TagDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun notificationDao(): NotificationDao
    abstract fun rewardDao(): RewardDao
    abstract fun redeemedRewardDao(): RedeemedRewardDao
    abstract fun wealthDao(): WealthDao
    abstract fun vaultDao(): VaultDao
    abstract fun plannerDao(): PlannerDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun medicalDao(): MedicalDao
    abstract fun workspaceDao(): WorkspaceDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun winterArcDao(): WinterArcDao

    fun clearProgressData() {
        runInTransaction {
            val sdb = openHelper.writableDatabase
            sdb.execSQL("DELETE FROM task_tags")
            sdb.execSQL("DELETE FROM habit_tags")
            sdb.execSQL("DELETE FROM achievements")
            sdb.execSQL("DELETE FROM activity_logs")
            sdb.execSQL("DELETE FROM focus_sessions")
            sdb.execSQL("DELETE FROM quests")
            sdb.execSQL("DELETE FROM tasks")
            sdb.execSQL("DELETE FROM habits")
            sdb.execSQL("DELETE FROM notifications")
            sdb.execSQL("DELETE FROM rewards")
            sdb.execSQL("DELETE FROM redeemed_rewards")
            sdb.execSQL("DELETE FROM wealth_accounts")
            sdb.execSQL("DELETE FROM wealth_transactions")
            sdb.execSQL("DELETE FROM savings_goals")
            sdb.execSQL("DELETE FROM wealth_weekly_budgets")
            sdb.execSQL("DELETE FROM meal_entries")
            sdb.execSQL("DELETE FROM water_entries")
            sdb.execSQL("DELETE FROM saved_meals")
            sdb.execSQL("DELETE FROM nutrition_goals")
            sdb.execSQL("DELETE FROM food_items")
            sdb.execSQL("DELETE FROM medical_profile")
            sdb.execSQL("DELETE FROM symptom_entries")
            sdb.execSQL("DELETE FROM medications")
            sdb.execSQL("DELETE FROM checkups")
            sdb.execSQL("DELETE FROM medical_notes")
            sdb.execSQL("DELETE FROM vital_entries")
            sdb.execSQL("DELETE FROM users")
            sdb.execSQL("DELETE FROM vault_notes")
            sdb.execSQL("DELETE FROM planner_items")
            sdb.execSQL("DELETE FROM workspace_projects")
            sdb.execSQL("DELETE FROM workspace_goals")
            sdb.execSQL("DELETE FROM workspace_ideas")
            sdb.execSQL("DELETE FROM workspace_resources")
            sdb.execSQL("DELETE FROM challenges")
            sdb.execSQL("DELETE FROM challenge_events")
            sdb.execSQL("DELETE FROM objective_period_records")
            sdb.execSQL("DELETE FROM manual_checkins")
            sdb.execSQL("DELETE FROM weekly_reviews")
            sdb.execSQL("DELETE FROM social_media_logs")
            sdb.execSQL("DELETE FROM sport_workouts")
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_status` ON `tasks` (`status`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_dueDate` ON `tasks` (`dueDate`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_createdAt` ON `tasks` (`createdAt`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_habits_status` ON `habits` (`status`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_habits_createdAt` ON `habits` (`createdAt`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_quests_status` ON `quests` (`status`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_quests_type` ON `quests` (`type`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_quests_createdAt` ON `quests` (`createdAt`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_logs_createdAt` ON `activity_logs` (`createdAt`)")
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_users_id` ON `users` (`id`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_userId` ON `tasks` (`userId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_status` ON `tasks` (`status`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_dueDate` ON `tasks` (`dueDate`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_createdAt` ON `tasks` (`createdAt`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_habits_userId` ON `habits` (`userId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_habits_status` ON `habits` (`status`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_habits_createdAt` ON `habits` (`createdAt`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_quests_userId` ON `quests` (`userId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_quests_status` ON `quests` (`status`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_quests_type` ON `quests` (`type`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_quests_createdAt` ON `quests` (`createdAt`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_logs_createdAt` ON `activity_logs` (`createdAt`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_task_tags_taskId` ON `task_tags` (`taskId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_task_tags_tagId` ON `task_tags` (`tagId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_habit_tags_habitId` ON `habit_tags` (`habitId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_habit_tags_tagId` ON `habit_tags` (`tagId`)")
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `users` ADD COLUMN `lastShownLevel` INTEGER NOT NULL DEFAULT 1")
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `quests` ADD COLUMN `isAnimShown` INTEGER NOT NULL DEFAULT 0")
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `focus_sessions` (" +
                        "`id` TEXT NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`durationMinutes` INTEGER NOT NULL, " +
                        "`elapsedSeconds` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, " +
                        "`completed` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`)" +
                        ")"
                    )
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `settings` ADD COLUMN `taskRemindersEnabled` INTEGER NOT NULL DEFAULT 1")
                    db.execSQL("ALTER TABLE `settings` ADD COLUMN `habitRemindersEnabled` INTEGER NOT NULL DEFAULT 1")
                    db.execSQL("ALTER TABLE `settings` ADD COLUMN `focusNotificationsEnabled` INTEGER NOT NULL DEFAULT 1")
                    db.execSQL("ALTER TABLE `settings` ADD COLUMN `dailyReminderEnabled` INTEGER NOT NULL DEFAULT 1")
                    db.execSQL("ALTER TABLE `settings` ADD COLUMN `streakWarningEnabled` INTEGER NOT NULL DEFAULT 1")
                    db.execSQL("ALTER TABLE `settings` ADD COLUMN `questRemindersEnabled` INTEGER NOT NULL DEFAULT 1")
                    db.execSQL("ALTER TABLE `settings` ADD COLUMN `weeklySummaryEnabled` INTEGER NOT NULL DEFAULT 1")
                    db.execSQL("ALTER TABLE `settings` ADD COLUMN `achievementNotificationsEnabled` INTEGER NOT NULL DEFAULT 1")
                    db.execSQL("ALTER TABLE `settings` ADD COLUMN `levelUpNotificationsEnabled` INTEGER NOT NULL DEFAULT 1")

                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `notifications` (" +
                        "`id` TEXT NOT NULL, " +
                        "`title` TEXT NOT NULL, " +
                        "`message` TEXT NOT NULL, " +
                        "`type` TEXT NOT NULL, " +
                        "`targetId` TEXT, " +
                        "`createdAt` INTEGER NOT NULL, " +
                        "`isRead` INTEGER NOT NULL DEFAULT 0, " +
                        "PRIMARY KEY(`id`)" +
                        ")"
                    )
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `settings` ADD COLUMN `reduceMotionEnabled` INTEGER NOT NULL DEFAULT 0")
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `vault_notes` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`title` TEXT NOT NULL, " +
                        "`content` TEXT NOT NULL, " +
                        "`category` TEXT NOT NULL, " +
                        "`isPinned` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, " +
                        "`updatedAt` INTEGER NOT NULL" +
                        ")"
                    )
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `wealth_transactions` ADD COLUMN `targetAmount` REAL DEFAULT NULL")
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `quests` ADD COLUMN `characteristic` TEXT DEFAULT NULL")
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `quests` ADD COLUMN `targetDate` TEXT DEFAULT NULL")
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `quests` ADD COLUMN `progressType` TEXT DEFAULT NULL")
                    db.execSQL("ALTER TABLE `quests` ADD COLUMN `unit` TEXT DEFAULT NULL")
                    db.execSQL("ALTER TABLE `quests` ADD COLUMN `streakResetMode` TEXT DEFAULT NULL")
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `planner_items` (" +
                        "`id` TEXT NOT NULL PRIMARY KEY, " +
                        "`title` TEXT NOT NULL, " +
                        "`date` TEXT NOT NULL, " +
                        "`startTime` TEXT NOT NULL, " +
                        "`endTime` TEXT NOT NULL, " +
                        "`category` TEXT NOT NULL, " +
                        "`colorHex` INTEGER NOT NULL, " +
                        "`iconName` TEXT NOT NULL, " +
                        "`description` TEXT NOT NULL, " +
                        "`status` TEXT NOT NULL, " +
                        "`taskId` TEXT, " +
                        "`habitId` TEXT, " +
                        "`createdAt` INTEGER NOT NULL" +
                        ")"
                    )
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_planner_items_date` ON `planner_items` (`date`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_planner_items_taskId` ON `planner_items` (`taskId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_planner_items_habitId` ON `planner_items` (`habitId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_planner_items_status` ON `planner_items` (`status`)")
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `wealth_weekly_budgets` (" +
                        "`id` TEXT NOT NULL PRIMARY KEY, " +
                        "`weekKey` TEXT NOT NULL, " +
                        "`startDate` INTEGER NOT NULL, " +
                        "`endDate` INTEGER NOT NULL, " +
                        "`weekLabel` TEXT NOT NULL, " +
                        "`budgetAmount` REAL NOT NULL, " +
                        "`currency` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL" +
                        ")"
                    )
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_wealth_weekly_budgets_weekKey` ON `wealth_weekly_budgets` (`weekKey`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_wealth_weekly_budgets_startDate` ON `wealth_weekly_budgets` (`startDate`)")
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_21_22 = object : Migration(21, 22) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `meal_entries` ADD COLUMN `photoUri` TEXT DEFAULT NULL")
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
        }

        val MIGRATION_22_23 = object : Migration(22, 23) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `vital_records` (" +
                        "`id` TEXT NOT NULL, " +
                        "`type` TEXT NOT NULL, " +
                        "`date` TEXT NOT NULL, " +
                        "`time` TEXT NOT NULL, " +
                        "`valuePrimary` REAL NOT NULL, " +
                        "`valueSecondary` REAL NOT NULL DEFAULT 0, " +
                        "`unit` TEXT NOT NULL, " +
                        "`notes` TEXT NOT NULL DEFAULT '', " +
                        "`dataSource` TEXT NOT NULL DEFAULT 'MANUAL', " +
                        "`timestamp` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`)" +
                        ")"
                    )
                } catch (e: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `symptom_entries` ADD COLUMN `category` TEXT NOT NULL DEFAULT 'General'")
                } catch (e: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `symptom_entries` ADD COLUMN `duration` TEXT NOT NULL DEFAULT ''")
                } catch (e: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `symptom_entries` ADD COLUMN `status` TEXT NOT NULL DEFAULT 'Active'")
                } catch (e: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `symptom_entries` ADD COLUMN `dataSource` TEXT NOT NULL DEFAULT 'MANUAL'")
                } catch (e: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `medications` ADD COLUMN `unit` TEXT NOT NULL DEFAULT 'mg'")
                } catch (e: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `medications` ADD COLUMN `todayStatus` TEXT NOT NULL DEFAULT 'Upcoming'")
                } catch (e: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `medications` ADD COLUMN `lastActionDate` TEXT NOT NULL DEFAULT ''")
                } catch (e: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `medications` ADD COLUMN `dataSource` TEXT NOT NULL DEFAULT 'MANUAL'")
                } catch (e: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `checkups` ADD COLUMN `time` TEXT NOT NULL DEFAULT ''")
                } catch (e: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `checkups` ADD COLUMN `repeatInterval` TEXT NOT NULL DEFAULT ''")
                } catch (e: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `checkups` ADD COLUMN `dataSource` TEXT NOT NULL DEFAULT 'MANUAL'")
                } catch (e: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `medical_notes` ADD COLUMN `category` TEXT NOT NULL DEFAULT 'General'")
                } catch (e: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `medical_notes` ADD COLUMN `dataSource` TEXT NOT NULL DEFAULT 'MANUAL'")
                } catch (e: Exception) {}
            }
        }

        val MIGRATION_23_24 = object : Migration(23, 24) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `vital_records` ADD COLUMN `healthConnectRecordId` TEXT DEFAULT NULL")
                } catch (e: Exception) {}
                try {
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_vital_records_healthConnectRecordId` ON `vital_records` (`healthConnectRecordId`)")
                } catch (e: Exception) {}
            }
        }

        val MIGRATION_24_25 = object : Migration(24, 25) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `tasks` ADD COLUMN `projectId` TEXT DEFAULT NULL")
                } catch (_: Exception) {}
                try {
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_projectId` ON `tasks` (`projectId`)")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE `vault_notes` ADD COLUMN `projectId` TEXT DEFAULT NULL")
                } catch (_: Exception) {}
                try {
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_vault_notes_projectId` ON `vault_notes` (`projectId`)")
                } catch (_: Exception) {}
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `workspace_projects` (" +
                            "`id` TEXT NOT NULL PRIMARY KEY, " +
                            "`title` TEXT NOT NULL, " +
                            "`subtitle` TEXT NOT NULL DEFAULT '', " +
                            "`category` TEXT NOT NULL DEFAULT 'Development', " +
                            "`description` TEXT NOT NULL DEFAULT '', " +
                            "`status` TEXT NOT NULL DEFAULT 'ACTIVE', " +
                            "`priority` TEXT NOT NULL DEFAULT 'MEDIUM', " +
                            "`deadline` TEXT NOT NULL DEFAULT '', " +
                            "`owner` TEXT NOT NULL DEFAULT 'Me', " +
                            "`tagsCsv` TEXT NOT NULL DEFAULT '', " +
                            "`iconName` TEXT NOT NULL DEFAULT 'rocket', " +
                            "`colorHex` INTEGER NOT NULL DEFAULT 4288931381, " +
                            "`manualProgress` INTEGER DEFAULT NULL, " +
                            "`progressStreamsSerialized` TEXT NOT NULL DEFAULT 'Development:0|Design / UI:0|Features:0|Testing:0', " +
                            "`collaboratorsCsv` TEXT NOT NULL DEFAULT '', " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL" +
                            ")"
                    )
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_workspace_projects_status` ON `workspace_projects` (`status`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_workspace_projects_createdAt` ON `workspace_projects` (`createdAt`)")
                } catch (_: Exception) {}
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `workspace_goals` (" +
                            "`id` TEXT NOT NULL PRIMARY KEY, " +
                            "`title` TEXT NOT NULL, " +
                            "`description` TEXT NOT NULL DEFAULT '', " +
                            "`projectId` TEXT DEFAULT NULL, " +
                            "`progressPercent` INTEGER NOT NULL DEFAULT 0, " +
                            "`currentValue` INTEGER NOT NULL DEFAULT 0, " +
                            "`targetValue` INTEGER NOT NULL DEFAULT 100, " +
                            "`unit` TEXT NOT NULL DEFAULT '%', " +
                            "`deadline` TEXT NOT NULL DEFAULT '', " +
                            "`isCompleted` INTEGER NOT NULL DEFAULT 0, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL" +
                            ")"
                    )
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_workspace_goals_projectId` ON `workspace_goals` (`projectId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_workspace_goals_isCompleted` ON `workspace_goals` (`isCompleted`)")
                } catch (_: Exception) {}
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `workspace_ideas` (" +
                            "`id` TEXT NOT NULL PRIMARY KEY, " +
                            "`title` TEXT NOT NULL, " +
                            "`description` TEXT NOT NULL DEFAULT '', " +
                            "`category` TEXT NOT NULL DEFAULT 'Feature', " +
                            "`status` TEXT NOT NULL DEFAULT 'NEW', " +
                            "`projectId` TEXT DEFAULT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL" +
                            ")"
                    )
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_workspace_ideas_projectId` ON `workspace_ideas` (`projectId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_workspace_ideas_status` ON `workspace_ideas` (`status`)")
                } catch (_: Exception) {}
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `workspace_resources` (" +
                            "`id` TEXT NOT NULL PRIMARY KEY, " +
                            "`title` TEXT NOT NULL, " +
                            "`description` TEXT NOT NULL DEFAULT '', " +
                            "`urlOrRef` TEXT NOT NULL DEFAULT '', " +
                            "`category` TEXT NOT NULL DEFAULT 'LINKS', " +
                            "`projectId` TEXT DEFAULT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL" +
                            ")"
                    )
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_workspace_resources_projectId` ON `workspace_resources` (`projectId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_workspace_resources_category` ON `workspace_resources` (`category`)")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_25_26 = object : Migration(25, 26) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `challenges` (" +
                            "`id` TEXT NOT NULL PRIMARY KEY, " +
                            "`userId` TEXT NOT NULL DEFAULT 'default_user_id', " +
                            "`templateId` TEXT DEFAULT NULL, " +
                            "`title` TEXT NOT NULL, " +
                            "`description` TEXT NOT NULL, " +
                            "`icon` TEXT NOT NULL DEFAULT 'trophy', " +
                            "`coverImage` TEXT NOT NULL DEFAULT '', " +
                            "`category` TEXT NOT NULL DEFAULT 'DISCIPLINE', " +
                            "`tagsCsv` TEXT NOT NULL DEFAULT '', " +
                            "`difficulty` TEXT NOT NULL DEFAULT 'INTERMEDIATE', " +
                            "`type` TEXT NOT NULL DEFAULT 'STANDARD', " +
                            "`startDate` TEXT NOT NULL, " +
                            "`endDate` TEXT NOT NULL, " +
                            "`durationDays` INTEGER NOT NULL DEFAULT 30, " +
                            "`status` TEXT NOT NULL DEFAULT 'ACTIVE', " +
                            "`objectivesJson` TEXT NOT NULL DEFAULT '[]', " +
                            "`rulesJson` TEXT NOT NULL DEFAULT '[]', " +
                            "`rewardsJson` TEXT NOT NULL DEFAULT '[]', " +
                            "`progress` REAL NOT NULL DEFAULT 0.0, " +
                            "`accentColorHex` INTEGER NOT NULL DEFAULT 4287323382, " +
                            "`linkedAttribute` TEXT DEFAULT NULL, " +
                            "`notificationsEnabled` INTEGER NOT NULL DEFAULT 1, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL, " +
                            "`joinedAt` INTEGER DEFAULT NULL, " +
                            "`completedAt` INTEGER DEFAULT NULL, " +
                            "`rewardClaimed` INTEGER NOT NULL DEFAULT 0, " +
                            "`isFeatured` INTEGER NOT NULL DEFAULT 0, " +
                            "`allowRestart` INTEGER NOT NULL DEFAULT 1, " +
                            "`notifiedMilestonesCsv` TEXT NOT NULL DEFAULT ''" +
                            ")"
                    )
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_challenges_status` ON `challenges` (`status`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_challenges_category` ON `challenges` (`category`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_challenges_templateId` ON `challenges` (`templateId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_challenges_createdAt` ON `challenges` (`createdAt`)")
                } catch (_: Exception) {}
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `challenge_events` (" +
                            "`eventId` TEXT NOT NULL PRIMARY KEY, " +
                            "`eventType` TEXT NOT NULL, " +
                            "`sourceModule` TEXT NOT NULL, " +
                            "`sourceMetric` TEXT NOT NULL, " +
                            "`value` REAL NOT NULL DEFAULT 1.0, " +
                            "`unit` TEXT NOT NULL DEFAULT '', " +
                            "`title` TEXT NOT NULL DEFAULT '', " +
                            "`subtitle` TEXT NOT NULL DEFAULT '', " +
                            "`dateIso` TEXT NOT NULL, " +
                            "`timestamp` INTEGER NOT NULL, " +
                            "`referenceId` TEXT DEFAULT NULL, " +
                            "`challengeId` TEXT DEFAULT NULL, " +
                            "`metadataJson` TEXT NOT NULL DEFAULT '{}'" +
                            ")"
                    )
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_challenge_events_sourceModule` ON `challenge_events` (`sourceModule`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_challenge_events_sourceMetric` ON `challenge_events` (`sourceMetric`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_challenge_events_dateIso` ON `challenge_events` (`dateIso`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_challenge_events_timestamp` ON `challenge_events` (`timestamp`)")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_26_27 = object : Migration(26, 27) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE `focus_sessions` ADD COLUMN `category` TEXT NOT NULL DEFAULT 'General'")
                } catch (_: Exception) {}
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `objective_period_records` (" +
                            "`id` TEXT NOT NULL PRIMARY KEY, " +
                            "`challengeId` TEXT NOT NULL, " +
                            "`objectiveId` TEXT NOT NULL, " +
                            "`periodKey` TEXT NOT NULL, " +
                            "`periodStart` TEXT NOT NULL, " +
                            "`periodEnd` TEXT NOT NULL, " +
                            "`measuredValue` REAL NOT NULL, " +
                            "`targetValue` REAL NOT NULL, " +
                            "`status` TEXT NOT NULL, " +
                            "`detailNote` TEXT NOT NULL DEFAULT '', " +
                            "`updatedAt` INTEGER NOT NULL" +
                            ")"
                    )
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_objective_period_records_challengeId_objectiveId_periodKey` ON `objective_period_records` (`challengeId`, `objectiveId`, `periodKey`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_objective_period_records_challengeId` ON `objective_period_records` (`challengeId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_objective_period_records_periodStart` ON `objective_period_records` (`periodStart`)")
                } catch (_: Exception) {}
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `manual_checkins` (" +
                            "`id` TEXT NOT NULL PRIMARY KEY, " +
                            "`challengeId` TEXT NOT NULL, " +
                            "`objectiveId` TEXT NOT NULL, " +
                            "`ruleTitle` TEXT NOT NULL, " +
                            "`localDate` TEXT NOT NULL, " +
                            "`status` TEXT NOT NULL, " +
                            "`note` TEXT NOT NULL DEFAULT '', " +
                            "`isPrivate` INTEGER NOT NULL DEFAULT 0, " +
                            "`historyJson` TEXT NOT NULL DEFAULT '[]', " +
                            "`updatedAt` INTEGER NOT NULL" +
                            ")"
                    )
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_manual_checkins_challengeId_objectiveId_localDate` ON `manual_checkins` (`challengeId`, `objectiveId`, `localDate`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_manual_checkins_challengeId` ON `manual_checkins` (`challengeId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_manual_checkins_localDate` ON `manual_checkins` (`localDate`)")
                } catch (_: Exception) {}
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `weekly_reviews` (" +
                            "`id` TEXT NOT NULL PRIMARY KEY, " +
                            "`challengeId` TEXT NOT NULL, " +
                            "`weekNumber` INTEGER NOT NULL, " +
                            "`periodStart` TEXT NOT NULL, " +
                            "`periodEnd` TEXT NOT NULL, " +
                            "`wentWell` TEXT NOT NULL DEFAULT '', " +
                            "`failedAndWhy` TEXT NOT NULL DEFAULT '', " +
                            "`bestAchievement` TEXT NOT NULL DEFAULT '', " +
                            "`shouldImprove` TEXT NOT NULL DEFAULT '', " +
                            "`nextWeekGoalsJson` TEXT NOT NULL DEFAULT '[]', " +
                            "`statsSnapshotJson` TEXT NOT NULL DEFAULT '{}', " +
                            "`completedAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL" +
                            ")"
                    )
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_weekly_reviews_challengeId_weekNumber` ON `weekly_reviews` (`challengeId`, `weekNumber`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_weekly_reviews_challengeId` ON `weekly_reviews` (`challengeId`)")
                } catch (_: Exception) {}
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `social_media_logs` (" +
                            "`id` TEXT NOT NULL PRIMARY KEY, " +
                            "`localDate` TEXT NOT NULL, " +
                            "`tiktokMinutes` INTEGER NOT NULL DEFAULT 0, " +
                            "`instagramMinutes` INTEGER NOT NULL DEFAULT 0, " +
                            "`source` TEXT NOT NULL DEFAULT 'MANUAL', " +
                            "`updatedAt` INTEGER NOT NULL" +
                            ")"
                    )
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_social_media_logs_localDate_source` ON `social_media_logs` (`localDate`, `source`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_social_media_logs_localDate` ON `social_media_logs` (`localDate`)")
                } catch (_: Exception) {}
                try {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `sport_workouts` (" +
                            "`id` TEXT NOT NULL PRIMARY KEY, " +
                            "`title` TEXT NOT NULL, " +
                            "`durationMinutes` INTEGER NOT NULL DEFAULT 45, " +
                            "`dateIso` TEXT NOT NULL, " +
                            "`status` TEXT NOT NULL DEFAULT 'COMPLETED', " +
                            "`createdAt` INTEGER NOT NULL" +
                            ")"
                    )
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_sport_workouts_dateIso` ON `sport_workouts` (`dateIso`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_sport_workouts_status` ON `sport_workouts` (`status`)")
                } catch (_: Exception) {}
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                try {
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "levelup_bible_database"
                    )
                    .addMigrations(
                        MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6,
                        MIGRATION_6_7, MIGRATION_8_9, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15,
                        MIGRATION_15_16, MIGRATION_16_17, MIGRATION_17_18, MIGRATION_18_19, MIGRATION_21_22,
                        MIGRATION_22_23, MIGRATION_23_24, MIGRATION_24_25, MIGRATION_25_26, MIGRATION_26_27
                    )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            val now = System.currentTimeMillis()
                            db.execSQL(
                                "INSERT OR IGNORE INTO users (id, name, avatar, level, xp, coins, currentStreak, createdAt, updatedAt, selectedTitle, unlockedTitlesJson, unlockedBadgesJson, totalXp, todayXpEarned, todayCoinsEarned, lastShownLevel) " +
                                "VALUES ('default_user_id', 'Hunter', '0', 1, 0, 0, 0, $now, $now, '「Beginner」', '', '', 0, 0, 0, 1)"
                            )
                        }
                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            val now = System.currentTimeMillis()
                            db.execSQL(
                                "INSERT OR IGNORE INTO users (id, name, avatar, level, xp, coins, currentStreak, createdAt, updatedAt, selectedTitle, unlockedTitlesJson, unlockedBadgesJson, totalXp, todayXpEarned, todayCoinsEarned, lastShownLevel) " +
                                "VALUES ('default_user_id', 'Hunter', '0', 1, 0, 0, 0, $now, $now, '「Beginner」', '', '', 0, 0, 0, 1)"
                            )
                            try {
                                val prefs = context.applicationContext.getSharedPreferences("task_prefs", Context.MODE_PRIVATE)
                                if (!prefs.getBoolean("all_tasks_and_history_purged_v1", false)) {
                                    db.execSQL("DELETE FROM task_tags")
                                    db.execSQL("DELETE FROM tasks")
                                    db.execSQL("DELETE FROM planner_items WHERE (id LIKE 'planner_task_%' OR (taskId IS NOT NULL AND taskId != ''))")
                                    db.execSQL("DELETE FROM activity_logs WHERE type = 'TASK'")
                                    db.execSQL("DELETE FROM notifications WHERE type = 'Task'")
                                    prefs.edit()
                                        .putBoolean("all_tasks_and_history_purged_v1", true)
                                        .putBoolean("test_tasks_v2_seeded", true)
                                        .apply()
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()
                    
                    // Force open/migration check
                    instance.openHelper.writableDatabase
                    
                    INSTANCE = instance
                    instance
                } catch (e: Exception) {
                    try {
                        context.deleteDatabase("levelup_bible_database")
                    } catch (ex: Exception) {
                        ex.printStackTrace()
                    }
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "levelup_bible_database"
                    )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            val now = System.currentTimeMillis()
                            db.execSQL(
                                "INSERT OR IGNORE INTO users (id, name, avatar, level, xp, coins, currentStreak, createdAt, updatedAt, selectedTitle, unlockedTitlesJson, unlockedBadgesJson, totalXp, todayXpEarned, todayCoinsEarned, lastShownLevel) " +
                                "VALUES ('default_user_id', 'Hunter', '0', 1, 0, 0, 0, $now, $now, '「Beginner」', '', '', 0, 0, 0, 1)"
                            )
                        }
                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            val now = System.currentTimeMillis()
                            db.execSQL(
                                "INSERT OR IGNORE INTO users (id, name, avatar, level, xp, coins, currentStreak, createdAt, updatedAt, selectedTitle, unlockedTitlesJson, unlockedBadgesJson, totalXp, todayXpEarned, todayCoinsEarned, lastShownLevel) " +
                                "VALUES ('default_user_id', 'Hunter', '0', 1, 0, 0, 0, $now, $now, '「Beginner」', '', '', 0, 0, 0, 1)"
                            )
                            try {
                                val prefs = context.applicationContext.getSharedPreferences("task_prefs", Context.MODE_PRIVATE)
                                if (!prefs.getBoolean("all_tasks_and_history_purged_v1", false)) {
                                    db.execSQL("DELETE FROM task_tags")
                                    db.execSQL("DELETE FROM tasks")
                                    db.execSQL("DELETE FROM planner_items WHERE (id LIKE 'planner_task_%' OR (taskId IS NOT NULL AND taskId != ''))")
                                    db.execSQL("DELETE FROM activity_logs WHERE type = 'TASK'")
                                    db.execSQL("DELETE FROM notifications WHERE type = 'Task'")
                                    prefs.edit()
                                        .putBoolean("all_tasks_and_history_purged_v1", true)
                                        .putBoolean("test_tasks_v2_seeded", true)
                                        .apply()
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()
                    INSTANCE = instance
                    instance
                }
            }
        }
    }
}
