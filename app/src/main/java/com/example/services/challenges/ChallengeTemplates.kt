package com.example.services.challenges

import com.example.models.*
import com.example.utils.PlannerDateHelper
import java.util.Calendar

/**
 * Curated Discover Challenge templates including the flagship Seasonal WINTER ARC
 * and multi-module templates wired directly to existing LevelUP systems.
 */
object ChallengeTemplates {

    fun getDiscoverTemplates(todayIso: String = PlannerDateHelper.getTodayIso()): List<Challenge> {
        val todayCal = PlannerDateHelper.parseIsoToCalendar(todayIso) ?: Calendar.getInstance()
        val year = todayCal.get(Calendar.YEAR)
        val month = todayCal.get(Calendar.MONTH) // 0-based (Calendar.DECEMBER == 11)

        // Seasonal Winter Arc dates: Dec 1 -> Feb 28 (exact local ISO dates)
        val winterStartYear = if (month <= Calendar.FEBRUARY) year - 1 else year
        val winterStartIso = String.format(java.util.Locale.US, "%04d-12-01", winterStartYear)
        val winterEndIso = PlannerDateHelper.addDays(winterStartIso, 89) // 90 inclusive days
        val winterWeeks = ChallengeEngine.weeksInChallenge(winterStartIso, winterEndIso) // 13 weeks
        val budgetWeeks = calculateCalendarWeeksMonSun(winterStartIso, winterEndIso, todayIso).size.coerceAtLeast(winterWeeks)

        return listOf(
            // 1. FEATURED SEASONAL: WINTER ARC (90-Day, 11 Rules, 4 Groups)
            Challenge(
                id = "tpl_winter_arc",
                templateId = "tpl_winter_arc",
                title = "WINTER ARC",
                description = "90-day personal discipline protocol across Body & Health, Mind & Discipline, Nutrition, and Finance — synced live with LevelUP.",
                icon = "snowflake",
                coverImage = "img_winter_arc_banner",
                category = ChallengeCategory.SEASONAL,
                tags = listOf("Discipline", "Fitness", "Health", "Finance"),
                difficulty = ChallengeDifficulty.EXTREME,
                type = ChallengeType.SEASONAL,
                startDate = winterStartIso,
                endDate = winterEndIso,
                durationDays = 90,
                status = ChallengeStatus.NOT_STARTED,
                accentColorHex = 0xFF00E5FFL,
                linkedAttribute = "discipline",
                isFeatured = true,
                isTemplate = true,
                objectives = listOf(
                    // Group 1: BODY & HEALTH
                    ChallengeObjective(
                        id = "wa_workouts",
                        challengeId = "tpl_winter_arc",
                        title = "40 Workouts",
                        description = "Complete 40 workouts in Sport across the 90 days",
                        type = ObjectiveType.COUNT,
                        sourceModule = ChallengeSourceModule.SPORT,
                        sourceMetric = ChallengeSourceMetric.WORKOUT_COMPLETED,
                        targetValue = 40.0,
                        unit = "workouts",
                        frequency = "TOTAL",
                        weight = 1f,
                        dailyThreshold = 1.0,
                        iconName = "fitness",
                        ruleGroup = RuleGroup.BODY_HEALTH
                    ),
                    ChallengeObjective(
                        id = "wa_sleep",
                        challengeId = "tpl_winter_arc",
                        title = "Sleep 7+ Hours",
                        description = "Get at least 7 hours (420 min) of sleep per day",
                        type = ObjectiveType.DAILY,
                        sourceModule = ChallengeSourceModule.MEDICAL,
                        sourceMetric = ChallengeSourceMetric.SLEEP_DURATION,
                        targetValue = 90.0,
                        unit = "days",
                        frequency = "DAILY",
                        weight = 1f,
                        dailyThreshold = 420.0,
                        iconName = "sleep",
                        ruleGroup = RuleGroup.BODY_HEALTH
                    ),
                    // Group 2: MIND & DISCIPLINE
                    ChallengeObjective(
                        id = "wa_reading",
                        challengeId = "tpl_winter_arc",
                        title = "Reading 15 Minutes Daily",
                        description = "Complete 15+ minutes of Reading Focus sessions per day",
                        type = ObjectiveType.DAILY,
                        sourceModule = ChallengeSourceModule.FOCUS,
                        sourceMetric = ChallengeSourceMetric.READING_DURATION,
                        targetValue = 90.0,
                        unit = "days",
                        frequency = "DAILY",
                        weight = 1f,
                        dailyThreshold = 15.0,
                        iconName = "book",
                        ruleGroup = RuleGroup.MIND_DISCIPLINE
                    ),
                    ChallengeObjective(
                        id = "wa_czech",
                        challengeId = "tpl_winter_arc",
                        title = "Czech Learning 15 Minutes Daily",
                        description = "Study Czech for 15+ minutes daily in Focus or Czech skill",
                        type = ObjectiveType.DAILY,
                        sourceModule = ChallengeSourceModule.FOCUS,
                        sourceMetric = ChallengeSourceMetric.CZECH_LEARNING_DURATION,
                        targetValue = 90.0,
                        unit = "days",
                        frequency = "DAILY",
                        weight = 1f,
                        dailyThreshold = 15.0,
                        skillId = "czech_language",
                        iconName = "language",
                        ruleGroup = RuleGroup.MIND_DISCIPLINE
                    ),
                    ChallengeObjective(
                        id = "wa_social_media",
                        challengeId = "tpl_winter_arc",
                        title = "Social Media Limits",
                        description = "TikTok <= 30m, Instagram <= 30m, Combined <= 60m per day",
                        type = ObjectiveType.DAILY,
                        sourceModule = ChallengeSourceModule.ANDROID_USAGE,
                        sourceMetric = ChallengeSourceMetric.SOCIAL_MEDIA_LIMITS,
                        targetValue = 90.0,
                        unit = "days",
                        frequency = "DAILY",
                        weight = 1f,
                        dailyThreshold = 60.0,
                        iconName = "phone",
                        ruleGroup = RuleGroup.MIND_DISCIPLINE
                    ),
                    ChallengeObjective(
                        id = "wa_habits",
                        challengeId = "tpl_winter_arc",
                        title = "Complete All Habits",
                        description = "Complete 100% of active scheduled Habits each day",
                        type = ObjectiveType.DAILY,
                        sourceModule = ChallengeSourceModule.HABITS,
                        sourceMetric = ChallengeSourceMetric.DAILY_HABIT_COMPLETION,
                        targetValue = 90.0,
                        unit = "days",
                        frequency = "DAILY",
                        weight = 1f,
                        dailyThreshold = 100.0,
                        iconName = "habits",
                        ruleGroup = RuleGroup.MIND_DISCIPLINE
                    ),
                    ChallengeObjective(
                        id = "wa_weekly_review",
                        challengeId = "tpl_winter_arc",
                        title = "Weekly Review",
                        description = "Complete your structured weekly reflection and next-week goals",
                        type = ObjectiveType.WEEKLY,
                        sourceModule = ChallengeSourceModule.CHALLENGE,
                        sourceMetric = ChallengeSourceMetric.WEEKLY_REVIEW_COMPLETED,
                        targetValue = winterWeeks.toDouble(),
                        unit = "weeks",
                        frequency = "WEEKLY",
                        weight = 1f,
                        dailyThreshold = 1.0,
                        iconName = "review",
                        ruleGroup = RuleGroup.MIND_DISCIPLINE
                    ),
                    // Group 3: NUTRITION
                    ChallengeObjective(
                        id = "wa_no_sugar",
                        challengeId = "tpl_winter_arc",
                        title = "No Sugar",
                        description = "Zero added sugar, sweets, or sugary drinks. Whole fruits allowed.",
                        type = ObjectiveType.DAILY_CHECK_IN,
                        sourceModule = ChallengeSourceModule.MANUAL,
                        sourceMetric = ChallengeSourceMetric.NO_SUGAR_COMPLIANCE,
                        targetValue = 90.0,
                        unit = "days",
                        frequency = "DAILY",
                        weight = 1f,
                        dailyThreshold = 1.0,
                        iconName = "no_sugar",
                        ruleGroup = RuleGroup.NUTRITION
                    ),
                    ChallengeObjective(
                        id = "wa_no_fast_food",
                        challengeId = "tpl_winter_arc",
                        title = "No Fast Food",
                        description = "Zero fast food, chips, or junk food. Homemade meals allowed.",
                        type = ObjectiveType.DAILY_CHECK_IN,
                        sourceModule = ChallengeSourceModule.MANUAL,
                        sourceMetric = ChallengeSourceMetric.NO_FAST_FOOD_COMPLIANCE,
                        targetValue = 90.0,
                        unit = "days",
                        frequency = "DAILY",
                        weight = 1f,
                        dailyThreshold = 1.0,
                        iconName = "no_fast_food",
                        ruleGroup = RuleGroup.NUTRITION
                    ),
                    ChallengeObjective(
                        id = "wa_no_nnn",
                        challengeId = "tpl_winter_arc",
                        title = "No NNN",
                        description = "Private daily self-control discipline check-in",
                        type = ObjectiveType.DAILY_CHECK_IN,
                        sourceModule = ChallengeSourceModule.MANUAL,
                        sourceMetric = ChallengeSourceMetric.NO_NNN_COMPLIANCE,
                        targetValue = 90.0,
                        unit = "days",
                        frequency = "DAILY",
                        weight = 1f,
                        dailyThreshold = 1.0,
                        iconName = "lock",
                        ruleGroup = RuleGroup.NUTRITION,
                        isPrivate = true
                    ),
                    // Group 4: FINANCE
                    ChallengeObjective(
                        id = "wa_weekly_budget",
                        challengeId = "tpl_winter_arc",
                        title = "Weekly Budget",
                        description = "Keep Wealth weekly expenses <= 2,000 Kč (Mon–Sun)",
                        type = ObjectiveType.WEEKLY,
                        sourceModule = ChallengeSourceModule.WEALTH,
                        sourceMetric = ChallengeSourceMetric.WEEKLY_EXPENSES,
                        targetValue = budgetWeeks.toDouble(),
                        unit = "weeks",
                        frequency = "WEEKLY",
                        weight = 1f,
                        dailyThreshold = 2000.0,
                        currency = "Kč",
                        iconName = "wallet",
                        ruleGroup = RuleGroup.FINANCE
                    )
                ),
                rules = listOf(
                    ChallengeRule("r_wa_1", "fitness", "40 Workouts", "Complete 40 workouts in Sport (0/40)", "wa_workouts", ruleGroup = RuleGroup.BODY_HEALTH),
                    ChallengeRule("r_wa_2", "sleep", "Sleep 7+ Hours", "Tracked from Sleep logs (420+ min daily)", "wa_sleep", ruleGroup = RuleGroup.BODY_HEALTH),
                    ChallengeRule("r_wa_3", "book", "Reading 15 Minutes Daily", "Tracked from Focus Reading sessions", "wa_reading", ruleGroup = RuleGroup.MIND_DISCIPLINE),
                    ChallengeRule("r_wa_4", "language", "Czech Learning 15 Minutes Daily", "Tracked from Focus & Czech skill logs", "wa_czech", ruleGroup = RuleGroup.MIND_DISCIPLINE),
                    ChallengeRule("r_wa_5", "phone", "Social Media Limits", "TikTok 30m • Instagram 30m • Combined 60m", "wa_social_media", ruleGroup = RuleGroup.MIND_DISCIPLINE),
                    ChallengeRule("r_wa_6", "habits", "Complete All Habits", "100% of active scheduled Habits daily", "wa_habits", ruleGroup = RuleGroup.MIND_DISCIPLINE),
                    ChallengeRule("r_wa_7", "review", "Weekly Review", "Structured reflection + goals each week", "wa_weekly_review", ruleGroup = RuleGroup.MIND_DISCIPLINE),
                    ChallengeRule("r_wa_8", "no_sugar", "No Sugar", "Daily manual check-in (whole fruit allowed)", "wa_no_sugar", ruleGroup = RuleGroup.NUTRITION),
                    ChallengeRule("r_wa_9", "no_fast_food", "No Fast Food", "Daily manual check-in (homemade allowed)", "wa_no_fast_food", ruleGroup = RuleGroup.NUTRITION),
                    ChallengeRule("r_wa_10", "lock", "No NNN", "Private daily discipline check-in", "wa_no_nnn", ruleGroup = RuleGroup.NUTRITION, isPrivate = true),
                    ChallengeRule("r_wa_11", "wallet", "Weekly Budget", "Stay <= 2,000 Kč/week in Wealth expenses", "wa_weekly_budget", ruleGroup = RuleGroup.FINANCE)
                ),
                rewards = listOf(
                    ChallengeReward("rw_wa_xp", ChallengeRewardType.XP, "2500"),
                    ChallengeReward("rw_wa_coins", ChallengeRewardType.COINS, "1000"),
                    ChallengeReward("rw_wa_title", ChallengeRewardType.TITLE, "「Winter Arc Monarch」"),
                    ChallengeReward("rw_wa_badge", ChallengeRewardType.BADGE, "90 DAYS • 11 RULES")
                )
            ),

            // 2. DISCIPLINE: 30 DAY DISCIPLINE
            Challenge(
                id = "tpl_30_day_discipline",
                templateId = "tpl_30_day_discipline",
                title = "30 DAY DISCIPLINE",
                description = "Build consistency for 30 days through daily habits, tasks, and an unbroken streak.",
                icon = "shield",
                category = ChallengeCategory.DISCIPLINE,
                tags = listOf("Discipline", "Habits", "Streaks"),
                difficulty = ChallengeDifficulty.HARD,
                type = ChallengeType.STANDARD,
                startDate = todayIso,
                endDate = PlannerDateHelper.addDays(todayIso, 29),
                durationDays = 30,
                status = ChallengeStatus.NOT_STARTED,
                accentColorHex = 0xFF8B5CF6L,
                linkedAttribute = "discipline",
                isTemplate = true,
                objectives = listOf(
                    ChallengeObjective(
                        id = "d30_streak",
                        challengeId = "tpl_30_day_discipline",
                        title = "Maintain 30-Day Streak",
                        description = "Reads directly from your Streaks module",
                        type = ObjectiveType.STREAK,
                        sourceModule = ChallengeSourceModule.STREAKS,
                        sourceMetric = ChallengeSourceMetric.STREAK_DAYS,
                        targetValue = 30.0,
                        unit = "days",
                        weight = 0.50f,
                        iconName = "flame"
                    ),
                    ChallengeObjective(
                        id = "d30_tasks",
                        challengeId = "tpl_30_day_discipline",
                        title = "Complete 30 Tasks",
                        description = "Tracked automatically when completing Tasks",
                        type = ObjectiveType.COMPLETION,
                        sourceModule = ChallengeSourceModule.TASKS,
                        sourceMetric = ChallengeSourceMetric.TASK_COMPLETED,
                        targetValue = 30.0,
                        unit = "tasks",
                        weight = 0.50f,
                        iconName = "check"
                    )
                ),
                rules = listOf(
                    ChallengeRule("r_d30_1", "flame", "Maintain active streak", "Tracked from Streaks module", "d30_streak"),
                    ChallengeRule("r_d30_2", "check", "Finish at least 30 tasks", "Tracked from Tasks module", "d30_tasks")
                ),
                rewards = listOf(
                    ChallengeReward("rw_d30_xp", ChallengeRewardType.XP, "500"),
                    ChallengeReward("rw_d30_coins", ChallengeRewardType.COINS, "300"),
                    ChallengeReward("rw_d30_badge", ChallengeRewardType.BADGE, "30 DAY IRON WILL")
                )
            ),

            // 3. FITNESS: 30 WORKOUTS
            Challenge(
                id = "tpl_30_workouts",
                templateId = "tpl_30_workouts",
                title = "30 WORKOUTS",
                description = "Complete 30 training sessions in Sport within 60 days to forge physical strength.",
                icon = "fitness",
                category = ChallengeCategory.FITNESS,
                tags = listOf("Fitness", "Sport"),
                difficulty = ChallengeDifficulty.HARD,
                type = ChallengeType.STANDARD,
                startDate = todayIso,
                endDate = PlannerDateHelper.addDays(todayIso, 59),
                durationDays = 60,
                status = ChallengeStatus.NOT_STARTED,
                accentColorHex = 0xFFF97316L,
                linkedAttribute = "vitality",
                isTemplate = true,
                objectives = listOf(
                    ChallengeObjective(
                        id = "w30_sport",
                        challengeId = "tpl_30_workouts",
                        title = "Complete 30 Workouts",
                        description = "Auto-tracked every time you finish a workout in Sport",
                        type = ObjectiveType.COUNT,
                        sourceModule = ChallengeSourceModule.SPORT,
                        sourceMetric = ChallengeSourceMetric.WORKOUT_COMPLETED,
                        targetValue = 30.0,
                        unit = "workouts",
                        iconName = "fitness"
                    )
                ),
                rules = listOf(
                    ChallengeRule("r_w30_1", "fitness", "Complete 30 workouts", "Connected directly to Sport module", "w30_sport")
                ),
                rewards = listOf(
                    ChallengeReward("rw_w30_xp", ChallengeRewardType.XP, "600"),
                    ChallengeReward("rw_w30_coins", ChallengeRewardType.COINS, "350"),
                    ChallengeReward("rw_w30_badge", ChallengeRewardType.BADGE, "30 WORKOUTS TITAN")
                )
            ),

            // 4. PRODUCTIVITY: COMPLETE 100 TASKS
            Challenge(
                id = "tpl_100_tasks",
                templateId = "tpl_100_tasks",
                title = "COMPLETE 100 TASKS",
                description = "Clear 100 real tasks across 30 days and achieve peak execution speed.",
                icon = "check",
                category = ChallengeCategory.PRODUCTIVITY,
                tags = listOf("Productivity", "Tasks"),
                difficulty = ChallengeDifficulty.HARD,
                type = ChallengeType.STANDARD,
                startDate = todayIso,
                endDate = PlannerDateHelper.addDays(todayIso, 29),
                durationDays = 30,
                status = ChallengeStatus.NOT_STARTED,
                accentColorHex = 0xFF6366F1L,
                linkedAttribute = "discipline",
                isTemplate = true,
                objectives = listOf(
                    ChallengeObjective(
                        id = "t100_tasks",
                        challengeId = "tpl_100_tasks",
                        title = "Complete 100 Tasks",
                        description = "Every completed task in Tasks increments your count",
                        type = ObjectiveType.COMPLETION,
                        sourceModule = ChallengeSourceModule.TASKS,
                        sourceMetric = ChallengeSourceMetric.TASK_COMPLETED,
                        targetValue = 100.0,
                        unit = "tasks",
                        iconName = "check"
                    )
                ),
                rules = listOf(
                    ChallengeRule("r_t100_1", "check", "Complete 100 existing tasks", "Zero duplicate lists — uses your real Tasks", "t100_tasks")
                ),
                rewards = listOf(
                    ChallengeReward("rw_t100_xp", ChallengeRewardType.XP, "550"),
                    ChallengeReward("rw_t100_coins", ChallengeRewardType.COINS, "280"),
                    ChallengeReward("rw_t100_title", ChallengeRewardType.TITLE, "「Execution Master」")
                )
            ),

            // 5. FINANCE: SAVE 5,000 Kč
            Challenge(
                id = "tpl_save_5000",
                templateId = "tpl_save_5000",
                title = "SAVE 5,000 Kč",
                description = "Grow your savings by 5,000 Kč in 30 days. Tracked live from your Wealth transactions.",
                icon = "wallet",
                category = ChallengeCategory.FINANCE,
                tags = listOf("Finance", "Wealth"),
                difficulty = ChallengeDifficulty.INTERMEDIATE,
                type = ChallengeType.STANDARD,
                startDate = todayIso,
                endDate = PlannerDateHelper.addDays(todayIso, 29),
                durationDays = 30,
                status = ChallengeStatus.NOT_STARTED,
                accentColorHex = 0xFF10B981L,
                linkedAttribute = "intelligence",
                isTemplate = true,
                objectives = listOf(
                    ChallengeObjective(
                        id = "f5000_wealth",
                        challengeId = "tpl_save_5000",
                        title = "Save 5,000 Kč",
                        description = "Calculated live from Wealth deposits & net savings",
                        type = ObjectiveType.VALUE,
                        sourceModule = ChallengeSourceModule.WEALTH,
                        sourceMetric = ChallengeSourceMetric.MONEY_SAVED,
                        targetValue = 5000.0,
                        unit = "Kč",
                        currency = "Kč",
                        iconName = "wallet"
                    )
                ),
                rules = listOf(
                    ChallengeRule("r_f5000_1", "wallet", "Save 5,000 Kč in Wealth", "Auto-recalculates if transactions change or are deleted", "f5000_wealth")
                ),
                rewards = listOf(
                    ChallengeReward("rw_f5000_xp", ChallengeRewardType.XP, "450"),
                    ChallengeReward("rw_f5000_coins", ChallengeRewardType.COINS, "300"),
                    ChallengeReward("rw_f5000_title", ChallengeRewardType.TITLE, "「Vault Builder」")
                )
            ),

            // 6. LEARNING / FOCUS: 20 HOURS FOCUS
            Challenge(
                id = "tpl_20_hours_focus",
                templateId = "tpl_20_hours_focus",
                title = "20 HOURS FOCUS",
                description = "Accumulate 1,200 minutes of deep uninterrupted work inside the Focus Timer.",
                icon = "timer",
                category = ChallengeCategory.LEARNING,
                tags = listOf("Focus", "Learning"),
                difficulty = ChallengeDifficulty.INTERMEDIATE,
                type = ChallengeType.STANDARD,
                startDate = todayIso,
                endDate = PlannerDateHelper.addDays(todayIso, 29),
                durationDays = 30,
                status = ChallengeStatus.NOT_STARTED,
                accentColorHex = 0xFF38BDF8L,
                linkedAttribute = "intelligence",
                isTemplate = true,
                objectives = listOf(
                    ChallengeObjective(
                        id = "fc20_minutes",
                        challengeId = "tpl_20_hours_focus",
                        title = "Focus for 1,200 Minutes",
                        description = "Tracked automatically from completed Focus sessions",
                        type = ObjectiveType.DURATION,
                        sourceModule = ChallengeSourceModule.FOCUS,
                        sourceMetric = ChallengeSourceMetric.FOCUS_MINUTES,
                        targetValue = 1200.0,
                        unit = "min",
                        iconName = "timer"
                    )
                ),
                rules = listOf(
                    ChallengeRule("r_fc20_1", "timer", "Accumulate 20 hours (1,200 min)", "Every finished Focus Timer session adds minutes", "fc20_minutes")
                ),
                rewards = listOf(
                    ChallengeReward("rw_fc20_xp", ChallengeRewardType.XP, "500"),
                    ChallengeReward("rw_fc20_coins", ChallengeRewardType.COINS, "260")
                )
            ),

            // 7. LEARNING: READ 10 BOOKS
            Challenge(
                id = "tpl_read_10_books",
                templateId = "tpl_read_10_books",
                title = "READ 10 BOOKS",
                description = "Commit to reading 20 minutes daily and finish 10 books over 90 days.",
                icon = "book",
                category = ChallengeCategory.LEARNING,
                tags = listOf("Learning", "Reading"),
                difficulty = ChallengeDifficulty.HARD,
                type = ChallengeType.STANDARD,
                startDate = todayIso,
                endDate = PlannerDateHelper.addDays(todayIso, 89),
                durationDays = 90,
                status = ChallengeStatus.NOT_STARTED,
                accentColorHex = 0xFF38BDF8L,
                linkedAttribute = "intelligence",
                isTemplate = true,
                objectives = listOf(
                    ChallengeObjective(
                        id = "rb_daily",
                        challengeId = "tpl_read_10_books",
                        title = "Read 20 min/day",
                        description = "Daily reading sessions in Focus",
                        type = ObjectiveType.DAILY,
                        sourceModule = ChallengeSourceModule.FOCUS,
                        sourceMetric = ChallengeSourceMetric.READING_TIME,
                        targetValue = 45.0,
                        unit = "days",
                        frequency = "DAILY",
                        dailyThreshold = 20.0,
                        weight = 0.50f,
                        iconName = "book"
                    ),
                    ChallengeObjective(
                        id = "rb_books",
                        challengeId = "tpl_read_10_books",
                        title = "Finish 10 Books",
                        description = "Log each finished book manually",
                        type = ObjectiveType.COUNT,
                        sourceModule = ChallengeSourceModule.MANUAL,
                        sourceMetric = ChallengeSourceMetric.MANUAL_PROGRESS,
                        targetValue = 10.0,
                        unit = "books",
                        weight = 0.50f,
                        iconName = "book"
                    )
                ),
                rules = listOf(
                    ChallengeRule("r_rb_1", "book", "Read 20+ min per day", "Auto-tracked via Focus Reading sessions", "rb_daily"),
                    ChallengeRule("r_rb_2", "star", "Log 10 completed books", "Update your book counter upon finishing each book", "rb_books")
                ),
                rewards = listOf(
                    ChallengeReward("rw_rb_xp", ChallengeRewardType.XP, "700"),
                    ChallengeReward("rw_rb_coins", ChallengeRewardType.COINS, "400"),
                    ChallengeReward("rw_rb_title", ChallengeRewardType.TITLE, "「Grand Scholar」")
                )
            ),

            // 8. SKILLS: LEVEL UP ONE SKILL
            Challenge(
                id = "tpl_level_up_skill",
                templateId = "tpl_level_up_skill",
                title = "LEVEL UP ONE SKILL",
                description = "Earn 500 Skill XP in 30 days through real practice sessions in your Skills network.",
                icon = "spark",
                category = ChallengeCategory.SKILLS,
                tags = listOf("Skills", "Mastery"),
                difficulty = ChallengeDifficulty.BEGINNER,
                type = ChallengeType.STANDARD,
                startDate = todayIso,
                endDate = PlannerDateHelper.addDays(todayIso, 29),
                durationDays = 30,
                status = ChallengeStatus.NOT_STARTED,
                accentColorHex = 0xFFA855F7L,
                linkedAttribute = "intelligence",
                isTemplate = true,
                objectives = listOf(
                    ChallengeObjective(
                        id = "sk_xp",
                        challengeId = "tpl_level_up_skill",
                        title = "Gain 500 Skill XP",
                        description = "Tracked directly from your Skills practice logs",
                        type = ObjectiveType.VALUE,
                        sourceModule = ChallengeSourceModule.SKILLS,
                        sourceMetric = ChallengeSourceMetric.SKILL_XP_GAINED,
                        targetValue = 500.0,
                        unit = "XP",
                        iconName = "spark"
                    )
                ),
                rules = listOf(
                    ChallengeRule("r_sk_1", "spark", "Practice skills regularly", "Every skill training session adds XP progress", "sk_xp")
                ),
                rewards = listOf(
                    ChallengeReward("rw_sk_xp", ChallengeRewardType.XP, "400"),
                    ChallengeReward("rw_sk_coins", ChallengeRewardType.COINS, "200"),
                    ChallengeReward("rw_sk_sxp", ChallengeRewardType.SKILL_XP, "100", label = "Cooking", skillId = "cooking")
                )
            ),

            // 9. HEALTH / LIFESTYLE: 7-DAY HYDRATION & NUTRITION RESET
            Challenge(
                id = "tpl_health_reset",
                templateId = "tpl_health_reset",
                title = "7-DAY NUTRITION RESET",
                description = "Log your meals and hit 2L daily hydration for 7 straight days.",
                icon = "heart",
                category = ChallengeCategory.HEALTH,
                tags = listOf("Health", "Lifestyle", "Nutrition"),
                difficulty = ChallengeDifficulty.BEGINNER,
                type = ChallengeType.STANDARD,
                startDate = todayIso,
                endDate = PlannerDateHelper.addDays(todayIso, 6),
                durationDays = 7,
                status = ChallengeStatus.NOT_STARTED,
                accentColorHex = 0xFFF43F5EL,
                linkedAttribute = "vitality",
                isTemplate = true,
                objectives = listOf(
                    ChallengeObjective(
                        id = "hr_meals",
                        challengeId = "tpl_health_reset",
                        title = "Log 21 Meals",
                        description = "Tracked live from Nutrition meal entries",
                        type = ObjectiveType.COUNT,
                        sourceModule = ChallengeSourceModule.NUTRITION,
                        sourceMetric = ChallengeSourceMetric.MEAL_LOGGED,
                        targetValue = 21.0,
                        unit = "meals",
                        weight = 0.50f,
                        iconName = "heart"
                    ),
                    ChallengeObjective(
                        id = "hr_water",
                        challengeId = "tpl_health_reset",
                        title = "Drink 2L Water Daily",
                        description = "Days hitting 2.0L in Nutrition water tracker",
                        type = ObjectiveType.DAILY,
                        sourceModule = ChallengeSourceModule.NUTRITION,
                        sourceMetric = ChallengeSourceMetric.WATER_LITERS,
                        targetValue = 7.0,
                        unit = "days",
                        frequency = "DAILY",
                        dailyThreshold = 2.0,
                        weight = 0.50f,
                        iconName = "water"
                    )
                ),
                rules = listOf(
                    ChallengeRule("r_hr_1", "heart", "Log 3 balanced meals daily", "Connected to Nutrition module", "hr_meals"),
                    ChallengeRule("r_hr_2", "water", "Reach 2L water every day", "Connected to Nutrition hydration tracker", "hr_water")
                ),
                rewards = listOf(
                    ChallengeReward("rw_hr_xp", ChallengeRewardType.XP, "250"),
                    ChallengeReward("rw_hr_coins", ChallengeRewardType.COINS, "150")
                )
            )
        )
    }

    /**
     * Generates sequential 7-day challenge week periods covering [startIso]..[endIso]
     * (including a trailing partial week, e.g., Week 13 on a 90-day challenge).
     */
    fun calculateChallengeWeekPeriods(
        startIso: String,
        endIso: String,
        todayIso: String = PlannerDateHelper.getTodayIso()
    ): List<ChallengeWeekPeriod> {
        if (startIso.isBlank() || endIso.isBlank() || startIso > endIso) return emptyList()
        val list = mutableListOf<ChallengeWeekPeriod>()
        var cursor = startIso
        var weekNum = 1
        while (cursor <= endIso) {
            val rawEnd = PlannerDateHelper.addDays(cursor, 6)
            val actualEnd = if (rawEnd > endIso) endIso else rawEnd
            val daysLen = ChallengeEngine.daysBetweenInclusive(cursor, actualEnd)
            list.add(
                ChallengeWeekPeriod(
                    weekNumber = weekNum,
                    startDate = cursor,
                    endDate = actualEnd,
                    isPartial = daysLen < 7,
                    isCurrent = todayIso in cursor..actualEnd,
                    isCompleted = todayIso > actualEnd
                )
            )
            weekNum++
            cursor = PlannerDateHelper.addDays(actualEnd, 1)
        }
        return list
    }

    /**
     * Generates Mon–Sun calendar weeks intersecting [startIso]..[endIso] (clamped to challenge dates).
     * Used for Rule 11 (Weekly Budget) matching Wealth WeekUtils Mon–Sun windows.
     */
    fun calculateCalendarWeeksMonSun(
        startIso: String,
        endIso: String,
        todayIso: String = PlannerDateHelper.getTodayIso()
    ): List<ChallengeWeekPeriod> {
        if (startIso.isBlank() || endIso.isBlank() || startIso > endIso) return emptyList()
        val list = mutableListOf<ChallengeWeekPeriod>()
        var mon = PlannerDateHelper.getMondayOfCurrentWeekIso(startIso)
        var weekNum = 1
        while (mon <= endIso) {
            val sun = PlannerDateHelper.addDays(mon, 6)
            val clampedStart = if (mon < startIso) startIso else mon
            val clampedEnd = if (sun > endIso) endIso else sun
            if (clampedStart <= clampedEnd) {
                val daysLen = ChallengeEngine.daysBetweenInclusive(clampedStart, clampedEnd)
                list.add(
                    ChallengeWeekPeriod(
                        weekNumber = weekNum,
                        startDate = clampedStart,
                        endDate = clampedEnd,
                        isPartial = daysLen < 7,
                        isCurrent = todayIso in clampedStart..clampedEnd,
                        isCompleted = todayIso > clampedEnd
                    )
                )
                weekNum++
            }
            mon = PlannerDateHelper.addDays(mon, 7)
        }
        return list
    }
}
