package com.example.localization

import androidx.compose.runtime.staticCompositionLocalOf

fun pluralizeUk(count: Int, one: String, few: String, many: String): String {
    val abs = Math.abs(count)
    val rem10 = abs % 10
    val rem100 = abs % 100
    return when {
        rem100 in 11..14 -> "$count $many"
        rem10 == 1 -> "$count $one"
        rem10 in 2..4 -> "$count $few"
        else -> "$count $many"
    }
}

interface AppStrings {
    val languageName: String
    val navHome: String
    val navTasks: String
    val navModules: String
    val navQuests: String
    val navProgress: String
    val modules: String
    val moduleNutrition: String
    val moduleSport: String
    val moduleMedical: String
    val moduleWealth: String
    val moduleProfile: String
    val moduleFocus: String
    val moduleRewards: String
    val moduleSevenSins: String
    val moduleStreaks: String
    val level: String
    val xp: String
    val coins: String
    val dayStreak: String
    val activeStreak: String
    val gameMaster: String
    val strength: String
    val intelligence: String
    val discipline: String
    val vitality: String
    val wealth: String
    val charisma: String
    val quests: String
    val mainQuest: String
    val weeklyQuest: String
    val monthlyQuest: String
    val specialQuest: String
    val dailyQuests: String
    val claimReward: String
    val claimed: String
    val inProgress: String
    val completed: String
    val upcoming: String
    val unscheduled: String
    val allQuestsCompleted: String
    val noActiveQuests: String
    val questDetails: String
    val requirements: String
    val rewards: String
    val createQuest: String
    val tasks: String
    val todaysTasks: String
    val noTasksToday: String
    val allTasksCompleted: String
    val addTask: String
    val editTask: String
    val createTask: String
    val taskTitle: String
    val taskTitlePlaceholder: String
    val notes: String
    val notesPlaceholder: String
    val priority: String
    val priorityHigh: String
    val priorityMedium: String
    val priorityLow: String
    val priorityAll: String
    val dueDate: String
    val noDate: String
    val today: String
    val tomorrow: String
    val selectDate: String
    val selectTime: String
    val noSpecificTime: String
    val attributeTag: String
    val searchTasksPlaceholder: String
    val noTasksFound: String
    val deleteMode: String
    val done: String
    val delete: String
    val edit: String
    val markCompleted: String
    val deleteTaskTitle: String
    val deleteTaskConfirmation: String
    val planner: String
    val previousDay: String
    val nextDay: String
    val noItemsScheduled: String
    val addToPlanner: String
    val timeline: String
    val habits: String
    val all: String
    val high: String
    val med: String
    val low: String
    val createHabit: String
    val editHabit: String
    val habitName: String
    val frequency: String
    val daily: String
    val weekly: String
    val weekdays: String
    val weekends: String
    val deleteHabitTitle: String
    val deleteHabitConfirmation: String
    val activeHabits: String
    val noHabitsYet: String
    val progress: String
    val todaysProgress: String
    val characterLevel: String
    val totalXp: String
    val totalCoins: String
    val statistics: String
    val tasksCompletedStat: String
    val habitsMaintainedStat: String
    val questsCompletedStat: String
    val totalFocusTimeStat: String
    val achievements: String
    val activityHistory: String
    val weeklyOverview: String
    val focusTime: String
    val startFocus: String
    val pause: String
    val resume: String
    val stop: String
    val sessionCompleted: String
    val focusMinutes: String
    val earnedXp: String
    val rewardHub: String
    val availableCoins: String
    val redeem: String
    val customRewards: String
    val createReward: String
    val cost: String
    val notEnoughCoins: String
    val settings: String
    val profileSettings: String
    val appSettings: String
    val language: String
    val soundEffects: String
    val hapticFeedback: String
    val notifications: String
    val taskReminders: String
    val habitReminders: String
    val focusNotifications: String
    val dailyReminder: String
    val streakWarning: String
    val questReminders: String
    val weeklySummary: String
    val achievementsLevelUp: String
    val reduceMotion: String
    val testNotification: String
    val close: String
    val save: String
    val cancel: String
    val confirm: String
    val resetGameStats: String
    val resetConfirmation: String
    val wealthMenu: String
    val todaysPlan: String
    val planDay: String
    val noPlansForToday: String
    val tapToScheduleTasksHabits: String
    val planYourDay: String
    val allPlannedTasksCompleted: String
    val viewSchedule: String
    val nowBadge: String
    val nextBadge: String
    val upcomingBadge: String
    val topPriorities: String
    val manage: String
    val completedToday: String
    val mainQuestCompleted: String
    val completeTodayGoal: String
    val goodMorning: String
    val goodAfternoon: String
    val goodEvening: String
    val goodNight: String
    val player: String
    val coinsEarned: String
    val tasksDone: String
    val todaysXp: String
    val critical: String
    val important: String
    val normal: String
    val search: String
    val openProfile: String
    val skip: String
    val nowOrNever: String
    val createNewTask: String
    val taskDialogPriority: String
    val scheduleAndDate: String
    val rewardXp: String
    val rewardCoins: String
    val repeat: String
    val repeatNone: String
    val repeatDaily: String
    val repeatWeekly: String
    val repeatMonthly: String
    val tags: String
    val targetAttribute: String
    val saveChanges: String
    val setTime: String
    val pickDate: String
    val clearCompletedHistory: String
    val deleteAllTasks: String
    val createFirstTask: String
    val noTasksYet: String
    val addTasksToOrganize: String
    val searchTasksPrompt: String
    val filterTabToday: String
    val filterTabTomorrow: String
    val filterTabUpcoming: String
    val filterTabNoDate: String
    val filterTabCompleted: String
    val completedTasksCountHeader: (Int) -> String
    val deleteAllTasksPrompt: String
    val deleteAllTasksConfirmMsg: String
    val clearCompletedPrompt: String
    val clearCompletedConfirmMsg: String
    val questCreator: String
    val questBasics: String
    val questTitle: String
    val questTitlePlaceholder: String
    val questDescription: String
    val questCategory: String
    val questProgressType: String
    val unitName: String
    val unitNamePlaceholder: String
    val timeUnit: String
    val timeUnitMinutes: String
    val timeUnitHours: String
    val streakResetMode: String
    val resetIfBroken: String
    val keepHighest: String
    val target: String
    val currentProgress: String
    val reset: String
    val rarity: String
    val actions: String
    val completeQuest: String
    val deleteQuest: String
    val saveQuest: String
    val rarityNone: String
    val questProgressTypeManual: String
    val questProgressTypeManualDesc: String
    val questProgressTypeQuantity: String
    val questProgressTypeQuantityDesc: String
    val questProgressTypeTasks: String
    val questProgressTypeTasksDesc: String
    val questProgressTypeHabits: String
    val questProgressTypeHabitsDesc: String
    val questProgressTypeDays: String
    val questProgressTypeDaysDesc: String
    val questProgressTypeStreak: String
    val questProgressTypeStreakDesc: String
    val questProgressTypeFocus: String
    val questProgressTypeFocusDesc: String
    val questCategoryMain: String
    val questCategoryWeekly: String
    val questCategoryMonthly: String
    val questCategorySpecial: String
    val setupFocusSession: String
    val enterFocusState: String
    val focusDescription: String
    val sessionNameOptional: String
    val sessionNamePlaceholder: String
    val selectDuration: String
    val custom: String
    val startFocusSession: String
    val customDuration: String
    val focusMode: String
    val paused: String
    val active: String
    val focusSession: String
    val focusCompleted: String
    val focusCompletedRewardDesc: String
    val claimAndReturn: String
    val minutesShort: String
    val vault: String
    val vaultSubtitle: String
    val searchNotes: String
    val sortNewest: String
    val sortOldest: String
    val sortAlphabetical: String
    val vaultEmpty: String
    val vaultEmptySubtitle: String
    val createNote: String
    val newNote: String
    val editNote: String
    val noteTitle: String
    val startWriting: String
    val untitledNote: String
    val deleteNote: String
    val deleteNoteWarning: String
    val pin: String
    val unpin: String
    val addCheckbox: String
    val addBullet: String
    val categoryAll: String
    val categoryShopping: String
    val categoryPersonal: String
    val categoryWork: String
    val categoryStudy: String
    val categoryFinance: String
    val categoryIdeas: String
    val timeYesterday: String
    val timeJustNow: String
    val timeHoursAgoFormat: (Long) -> String
    val timeMinutesAgoFormat: (Long) -> String
    val wealthTitle: String
    val netWorth: String
    val financialRank: String
    val wealthLevel: String
    val accounts: String
    val accountsOverview: String
    val addAccount: String
    val editAccount: String
    val deleteAccount: String
    val accountName: String
    val accountType: String
    val initialBalance: String
    val currency: String
    val income: String
    val expenses: String
    val saved: String
    val savingsGoals: String
    val newGoal: String
    val editGoal: String
    val fundGoal: String
    val goalName: String
    val targetAmount: String
    val currentAmount: String
    val addIncome: String
    val addExpense: String
    val transfer: String
    val quickActions: String
    val recentTransactions: String
    val allTransactions: String
    val noTransactionsYet: String
    val exchangeRates: String
    val amount: String
    val categoryLabel: String
    val fromAccount: String
    val toAccount: String
    val noteLabel: String
    val netWorthBreakdown: String
    val cash: String
    val bank: String
    val crypto: String
    val investment: String
    val manageAccounts: String
    val viewAll: String
    val accountDetails: String
    val balance: String
    val totalBalance: String
    val fundGoalPrompt: String
    val createSavingsGoal: String
    val deleteGoalConfirmation: String
    val deleteAccountConfirmation: String
    val vaultNote: String
    val netWorthGrowth: String
    val thisMonth: String
    val monthlySavings: String
    val activeGoals: String
    val trackYourIncome: String
    val moveMoney: String
    val trackYourSpending: String
    val createSavingsGoalDesc: String
    val noActiveGoals: String
    val remaining: String
    val goalAchieved: String
    val addMoney: String
    val month: String
    val monthlyIncome: String
    val last30Days: String
    val monthlyExpenses: String
    val surplus: String
    val deficit: String
    val incomeVsExpenses: String
    val spendingByCategory: String
    val total: String
    val noExpensesLogged: String
    val noRecentTransactions: String
    val bankAccounts: String
    val otherAssets: String
    val liabilities: String
    val loans: String
    val creditCards: String
    val debts: String
    val assets: String
    val bankAccountType: String
    val cryptoExchangeType: String
    val investmentType: String
    val cashType: String
    val otherAssetType: String
    val creditCardType: String
    val loanType: String
    val debtType: String
    val myAccounts: String
    val noAccountsLogged: String
    val viewDetails: String
    val deleteAccountPrompt: String
    val currentBalance: String
    val initialBalanceLabel: String
    val transactionHistory: String
    val noTransactionsForAccount: String
    val financialMasterProgress: String
    val rank: String
    val allTransactionsTitle: String
    val noTransactionsRecorded: String
    val deleteAccountWarning: (String) -> String
    val baseCurrencyUah: String
    val executeTransfer: String
    val willReceive: String
    val transferRate: String
    val selectSourceAccount: String
    val selectTargetAccount: String
    val depositAmount: String
    val addMoneyToGoal: String
    val optional: String
    val optionalParentheses: String
    val date: String
    val saveIncome: String
    val saveExpense: String
    val saveGoal: String
    val updateGoal: String
    val deleteGoal: String
    val iconEmoji: String
    val createAccountAction: String
    val updateAccountAction: String
    val confirmDeletion: String
    val selectCategory: String
    val selectAccountTypePrompt: String
    val selectCurrencyPrompt: String
    val selectAccountPrompt: String
    val changeProgressType: String
    val changeProgressTypeWarning: (String) -> String
    val changeAndReset: String
    val selectProgressType: String
    val xpReward: String
    val coinsReward: String
    val mainGoal: String
    val daysRemaining: String
    val thirtyDaysRemaining: String
    val noLimit: String
    val basicInformation: String
    val questName: String
    val enterQuestName: String
    val descriptionOptional: String
    val addDescriptionForQuest: String
    val characteristicSix: String
    val saveQuestBtn: String
    val deleteQuestBtn: String
    val editQuest: String
    val newQuest: String
    val strengthWithEmoji: String
    val intelligenceWithEmoji: String
    val disciplineWithEmoji: String
    val vitalityWithEmoji: String
    val wealthWithEmoji: String
    val charismaWithEmoji: String
    val tasksCompletedFormat: (Int) -> String
    val dayStreakFormat: (Int) -> String
    val daysRemainingFormat: (Int) -> String
    val coinsFormat: (Int) -> String
    val levelFormat: (Int) -> String
    val xpGainFormat: (Int) -> String
    val itemsFormat: (Int) -> String
    val hoursFormat: (Int) -> String
    val minutesFormat: (Int) -> String
    val itemsDoneTodayFormat: (completed: Int, total: Int) -> String
    val completedCountFormat: (completed: Int, total: Int) -> String
    val fullDateFormat: (year: Int, month: Int, day: Int, dayOfWeek: Int) -> String
    val shortMonthDayFormat: (month: Int, day: Int) -> String
    val dayOfWeekShort: (Int) -> String

    companion object {
        val English: AppStrings by lazy { EnglishStrings() }
        val Ukrainian: AppStrings by lazy { UkrainianStrings() }

        fun forLanguage(lang: AppLanguage): AppStrings = when (lang) {
            AppLanguage.EN -> English
            AppLanguage.UK -> Ukrainian
        }

        fun get(language: AppLanguage): AppStrings = forLanguage(language)
    }
}

private class EnglishStrings : AppStrings {
    override val languageName: String = "English"
    override val navHome: String = "Home"
    override val navTasks: String = "Tasks"
    override val navModules: String = "Modules"
    override val navQuests: String = "Quests"
    override val navProgress: String = "Progress"
    override val modules: String = "Modules"
    override val moduleNutrition: String = "Nutrition"
    override val moduleSport: String = "Sport"
    override val moduleMedical: String = "Medical"
    override val moduleWealth: String = "Wealth"
    override val moduleProfile: String = "Profile"
    override val moduleFocus: String = "Focus"
    override val moduleRewards: String = "Rewards"
    override val moduleSevenSins: String = "7 Sins"
    override val moduleStreaks: String = "Streaks"
    override val level: String = "Level"
    override val xp: String = "XP"
    override val coins: String = "Coins"
    override val dayStreak: String = "Day Streak"
    override val activeStreak: String = "Active Streak"
    override val gameMaster: String = "Game Master"
    override val strength: String = "Strength"
    override val intelligence: String = "Intelligence"
    override val discipline: String = "Discipline"
    override val vitality: String = "Vitality"
    override val wealth: String = "Wealth"
    override val charisma: String = "Charisma"
    override val quests: String = "Quests"
    override val mainQuest: String = "Main Quest"
    override val weeklyQuest: String = "Weekly Quest"
    override val monthlyQuest: String = "Monthly Quest"
    override val specialQuest: String = "Special Quest"
    override val dailyQuests: String = "Daily Quests"
    override val claimReward: String = "Claim Reward"
    override val claimed: String = "Claimed"
    override val inProgress: String = "In Progress"
    override val completed: String = "Completed"
    override val upcoming: String = "Upcoming"
    override val unscheduled: String = "Unscheduled"
    override val allQuestsCompleted: String = "All quests completed!"
    override val noActiveQuests: String = "No active quests"
    override val questDetails: String = "Quest Details"
    override val requirements: String = "Requirements"
    override val rewards: String = "Rewards"
    override val createQuest: String = "Create Quest"
    override val tasks: String = "Tasks"
    override val todaysTasks: String = "Today's Tasks"
    override val noTasksToday: String = "No tasks for today"
    override val allTasksCompleted: String = "All tasks completed!"
    override val addTask: String = "Add Task"
    override val editTask: String = "Edit Task"
    override val createTask: String = "Create Task"
    override val taskTitle: String = "Task Title"
    override val taskTitlePlaceholder: String = "Enter task title..."
    override val notes: String = "Notes"
    override val notesPlaceholder: String = "Add details or notes..."
    override val priority: String = "Priority"
    override val priorityHigh: String = "High"
    override val priorityMedium: String = "Medium"
    override val priorityLow: String = "Low"
    override val priorityAll: String = "All"
    override val dueDate: String = "Due Date"
    override val noDate: String = "No Date"
    override val today: String = "Today"
    override val tomorrow: String = "Tomorrow"
    override val selectDate: String = "Select Date"
    override val selectTime: String = "Select Time"
    override val noSpecificTime: String = "No specific time"
    override val attributeTag: String = "Attribute"
    override val searchTasksPlaceholder: String = "Search tasks..."
    override val noTasksFound: String = "No tasks found"
    override val deleteMode: String = "Delete Mode"
    override val done: String = "Done"
    override val delete: String = "Delete"
    override val edit: String = "Edit"
    override val markCompleted: String = "Mark as completed"
    override val deleteTaskTitle: String = "Delete Task"
    override val deleteTaskConfirmation: String = "Are you sure you want to delete this task?"
    override val planner: String = "Planner"
    override val previousDay: String = "Previous Day"
    override val nextDay: String = "Next Day"
    override val noItemsScheduled: String = "No items scheduled"
    override val addToPlanner: String = "Add to Planner"
    override val timeline: String = "Timeline"
    override val habits: String = "Habits"
    override val all: String = "ALL"
    override val high: String = "HIGH"
    override val med: String = "MED"
    override val low: String = "LOW"
    override val createHabit: String = "Create Habit"
    override val editHabit: String = "Edit Habit"
    override val habitName: String = "Habit Name"
    override val frequency: String = "Frequency"
    override val daily: String = "Daily"
    override val weekly: String = "Weekly"
    override val weekdays: String = "Weekdays"
    override val weekends: String = "Weekends"
    override val deleteHabitTitle: String = "Delete Habit"
    override val deleteHabitConfirmation: String = "Are you sure you want to delete this habit?"
    override val activeHabits: String = "Active Habits"
    override val noHabitsYet: String = "No habits created yet"
    override val progress: String = "Progress"
    override val todaysProgress: String = "Today's Progress"
    override val characterLevel: String = "Character Level"
    override val totalXp: String = "Total XP"
    override val totalCoins: String = "Total Coins Accumulated"
    override val statistics: String = "Statistics"
    override val tasksCompletedStat: String = "Tasks Completed"
    override val habitsMaintainedStat: String = "Habits Maintained"
    override val questsCompletedStat: String = "Quests Completed"
    override val totalFocusTimeStat: String = "Total Focus Time"
    override val achievements: String = "Achievements"
    override val activityHistory: String = "Activity History"
    override val weeklyOverview: String = "Weekly Overview"
    override val focusTime: String = "Focus Time"
    override val startFocus: String = "Start Focus"
    override val pause: String = "Pause"
    override val resume: String = "Resume"
    override val stop: String = "Stop"
    override val sessionCompleted: String = "Focus Session Completed!"
    override val focusMinutes: String = "Focus Minutes"
    override val earnedXp: String = "Earned XP"
    override val rewardHub: String = "Reward Hub"
    override val availableCoins: String = "Available Coins"
    override val redeem: String = "Redeem"
    override val customRewards: String = "Custom Rewards"
    override val createReward: String = "Create Reward"
    override val cost: String = "Cost"
    override val notEnoughCoins: String = "Not enough coins"
    override val settings: String = "Settings"
    override val profileSettings: String = "Profile Settings"
    override val appSettings: String = "App Settings"
    override val language: String = "Language"
    override val soundEffects: String = "Sound Effects"
    override val hapticFeedback: String = "Haptic Feedback"
    override val notifications: String = "Notifications"
    override val taskReminders: String = "Task Reminders"
    override val habitReminders: String = "Habit Reminders"
    override val focusNotifications: String = "Focus Notifications"
    override val dailyReminder: String = "Daily Reminder"
    override val streakWarning: String = "Streak Warning"
    override val questReminders: String = "Quest Reminders"
    override val weeklySummary: String = "Weekly Summary"
    override val achievementsLevelUp: String = "Achievements & Level Up"
    override val reduceMotion: String = "Reduce Motion"
    override val testNotification: String = "Test Notification"
    override val close: String = "Close"
    override val save: String = "Save"
    override val cancel: String = "Cancel"
    override val confirm: String = "Confirm"
    override val resetGameStats: String = "Reset Game & Stats"
    override val resetConfirmation: String = "Are you sure you want to reset all game data and progress?"
    override val wealthMenu: String = "Wealth"
    override val todaysPlan: String = "TODAY'S PLAN"
    override val planDay: String = "Plan day"
    override val noPlansForToday: String = "No plans for today"
    override val tapToScheduleTasksHabits: String = "Tap to schedule your tasks & habits"
    override val planYourDay: String = "Plan your day →"
    override val allPlannedTasksCompleted: String = "All planned tasks completed ✓"
    override val viewSchedule: String = "View schedule →"
    override val nowBadge: String = "NOW"
    override val nextBadge: String = "NEXT"
    override val upcomingBadge: String = "UPCOMING"
    override val topPriorities: String = "TOP PRIORITIES"
    override val manage: String = "Manage"
    override val completedToday: String = "Completed Today"
    override val mainQuestCompleted: String = "MAIN QUEST COMPLETED!"
    override val completeTodayGoal: String = "Complete today's study goal"
    override val goodMorning: String = "Good morning"
    override val goodAfternoon: String = "Good afternoon"
    override val goodEvening: String = "Good evening"
    override val goodNight: String = "Good night"
    override val player: String = "Player"
    override val coinsEarned: String = "Coins Earned"
    override val tasksDone: String = "Tasks Done"
    override val todaysXp: String = "Today's XP"
    override val critical: String = "Critical"
    override val important: String = "Important"
    override val normal: String = "Normal"
    override val search: String = "Search"
    override val openProfile: String = "Open Profile"
    override val skip: String = "Skip"
    override val nowOrNever: String = "Now or never"
    override val createNewTask: String = "Create New Task"
    override val taskDialogPriority: String = "Priority Level"
    override val scheduleAndDate: String = "Schedule & Date"
    override val rewardXp: String = "Reward XP"
    override val rewardCoins: String = "Reward Coins"
    override val repeat: String = "Repeat"
    override val repeatNone: String = "None"
    override val repeatDaily: String = "Daily"
    override val repeatWeekly: String = "Weekly"
    override val repeatMonthly: String = "Monthly"
    override val tags: String = "Tags"
    override val targetAttribute: String = "Target Attribute"
    override val saveChanges: String = "Save Changes"
    override val setTime: String = "Set time"
    override val pickDate: String = "Pick Date"
    override val clearCompletedHistory: String = "Clear Completed History"
    override val deleteAllTasks: String = "Delete All Tasks"
    override val createFirstTask: String = "Create your first task"
    override val noTasksYet: String = "No tasks yet"
    override val addTasksToOrganize: String = "Add tasks to organize your day and earn XP"
    override val searchTasksPrompt: String = "Search tasks..."
    override val filterTabToday: String = "Today"
    override val filterTabTomorrow: String = "Tomorrow"
    override val filterTabUpcoming: String = "Upcoming"
    override val filterTabNoDate: String = "No Date"
    override val filterTabCompleted: String = "Completed"
    override val completedTasksCountHeader: (Int) -> String = { count -> "COMPLETED ($count)" }
    override val deleteAllTasksPrompt: String = "Delete All Tasks"
    override val deleteAllTasksConfirmMsg: String = "Are you sure you want to delete all tasks? This action cannot be undone."
    override val clearCompletedPrompt: String = "Clear Completed Tasks"
    override val clearCompletedConfirmMsg: String = "Are you sure you want to remove all completed tasks?"
    override val questCreator: String = "Quest Creator"
    override val questBasics: String = "Quest Basics"
    override val questTitle: String = "Quest Title"
    override val questTitlePlaceholder: String = "Enter quest title..."
    override val questDescription: String = "Description & Objective"
    override val questCategory: String = "Category"
    override val questProgressType: String = "Progress Type (What to track)"
    override val unitName: String = "Unit Name"
    override val unitNamePlaceholder: String = "e.g. pages, reps, km"
    override val timeUnit: String = "Time Unit"
    override val timeUnitMinutes: String = "Minutes"
    override val timeUnitHours: String = "Hours"
    override val streakResetMode: String = "Streak Reset Mode"
    override val resetIfBroken: String = "Reset if broken"
    override val keepHighest: String = "Keep highest"
    override val target: String = "Target"
    override val currentProgress: String = "Current Progress"
    override val reset: String = "Reset"
    override val rarity: String = "Rarity"
    override val actions: String = "Actions"
    override val completeQuest: String = "Complete Quest"
    override val deleteQuest: String = "Delete Quest"
    override val saveQuest: String = "Save Quest"
    override val rarityNone: String = "None"
    override val questProgressTypeManual: String = "Manual"
    override val questProgressTypeManualDesc: String = "Manual progress management with +/- controls"
    override val questProgressTypeQuantity: String = "Quantity"
    override val questProgressTypeQuantityDesc: String = "Universal numeric progress with units"
    override val questProgressTypeTasks: String = "Tasks"
    override val questProgressTypeTasksDesc: String = "Progress increases for completed Tasks"
    override val questProgressTypeHabits: String = "Habits"
    override val questProgressTypeHabitsDesc: String = "Progress increases for completed Habits"
    override val questProgressTypeDays: String = "Days"
    override val questProgressTypeDaysDesc: String = "Progress measured in completed/active days"
    override val questProgressTypeStreak: String = "Streak"
    override val questProgressTypeStreakDesc: String = "Progress depends on continuous streak"
    override val questProgressTypeFocus: String = "Focus Time"
    override val questProgressTypeFocusDesc: String = "Progress from time in Focus sessions"
    override val questCategoryMain: String = "Main Quest"
    override val questCategoryWeekly: String = "Weekly Quest"
    override val questCategoryMonthly: String = "Monthly Quest"
    override val questCategorySpecial: String = "Special Quest"
    override val setupFocusSession: String = "Setup Focus Session"
    override val enterFocusState: String = "Enter Focus State"
    override val focusDescription: String = "Configure your session, block out distractions, and earn extra XP for complete dedication."
    override val sessionNameOptional: String = "Session Name (Optional)"
    override val sessionNamePlaceholder: String = "e.g. Flutter Development, Reading, Gym..."
    override val selectDuration: String = "Select Duration"
    override val custom: String = "Custom"
    override val startFocusSession: String = "Start Focus Session"
    override val customDuration: String = "Custom Duration"
    override val focusMode: String = "FOCUS MODE"
    override val paused: String = "PAUSED"
    override val active: String = "ACTIVE"
    override val focusSession: String = "Focus Session"
    override val focusCompleted: String = "Focus Completed!"
    override val focusCompletedRewardDesc: String = "Amazing focus session! Here are your well-earned rewards:"
    override val claimAndReturn: String = "Claim & Return"
    override val minutesShort: String = "min"
    override val vault: String = "Vault"
    override val vaultSubtitle: String = "Your notes, lists & ideas"
    override val searchNotes: String = "Search notes..."
    override val sortNewest: String = "Newest"
    override val sortOldest: String = "Oldest"
    override val sortAlphabetical: String = "Alphabetical"
    override val vaultEmpty: String = "Vault is empty"
    override val vaultEmptySubtitle: String = "Create your first note."
    override val createNote: String = "Create Note"
    override val newNote: String = "New Note"
    override val editNote: String = "Edit Note"
    override val noteTitle: String = "Note Title"
    override val startWriting: String = "Start writing..."
    override val untitledNote: String = "Untitled Note"
    override val deleteNote: String = "Delete Note"
    override val deleteNoteWarning: String = "This action cannot be undone."
    override val pin: String = "Pin"
    override val unpin: String = "Unpin"
    override val addCheckbox: String = "Add checkbox"
    override val addBullet: String = "Add bullet"
    override val categoryAll: String = "All"
    override val categoryShopping: String = "Shopping"
    override val categoryPersonal: String = "Personal"
    override val categoryWork: String = "Work"
    override val categoryStudy: String = "Study"
    override val categoryFinance: String = "Finance"
    override val categoryIdeas: String = "Ideas"
    override val timeYesterday: String = "Yesterday"
    override val timeJustNow: String = "Just now"
    override val timeHoursAgoFormat: (Long) -> String = { h -> if (h == 1L) "1h ago" else "${h}h ago" }
    override val timeMinutesAgoFormat: (Long) -> String = { m -> if (m == 1L) "1m ago" else "${m}m ago" }
    override val wealthTitle: String = "Wealth"
    override val netWorth: String = "Net Worth"
    override val financialRank: String = "Financial Rank"
    override val wealthLevel: String = "Wealth Level"
    override val accounts: String = "Accounts"
    override val accountsOverview: String = "Accounts Overview"
    override val addAccount: String = "Add Account"
    override val editAccount: String = "Edit Account"
    override val deleteAccount: String = "Delete Account"
    override val accountName: String = "Account Name"
    override val accountType: String = "Account Type"
    override val initialBalance: String = "Initial Balance"
    override val currency: String = "Currency"
    override val income: String = "Income"
    override val expenses: String = "Expenses"
    override val saved: String = "Saved"
    override val savingsGoals: String = "Savings Goals"
    override val newGoal: String = "New Goal"
    override val editGoal: String = "Edit Goal"
    override val fundGoal: String = "Fund Goal"
    override val goalName: String = "Goal Name"
    override val targetAmount: String = "Target Amount"
    override val currentAmount: String = "Current Amount"
    override val addIncome: String = "Add Income"
    override val addExpense: String = "Add Expense"
    override val transfer: String = "Transfer"
    override val quickActions: String = "Quick Actions"
    override val recentTransactions: String = "Recent Transactions"
    override val allTransactions: String = "All Transactions"
    override val noTransactionsYet: String = "No transactions yet"
    override val exchangeRates: String = "Exchange Rates"
    override val amount: String = "Amount"
    override val categoryLabel: String = "Category"
    override val fromAccount: String = "From Account"
    override val toAccount: String = "To Account"
    override val noteLabel: String = "Note"
    override val netWorthBreakdown: String = "Net Worth Breakdown"
    override val cash: String = "Cash"
    override val bank: String = "Bank"
    override val crypto: String = "Crypto"
    override val investment: String = "Investment"
    override val manageAccounts: String = "Manage Accounts"
    override val viewAll: String = "View All"
    override val accountDetails: String = "Account Details"
    override val balance: String = "Balance"
    override val totalBalance: String = "Total Balance"
    override val fundGoalPrompt: String = "Fund Goal"
    override val createSavingsGoal: String = "Create Savings Goal"
    override val deleteGoalConfirmation: String = "Are you sure you want to delete this savings goal?"
    override val deleteAccountConfirmation: String = "Are you sure you want to delete this account? All associated transactions will remain."
    override val vaultNote: String = "Vault Note"
    override val netWorthGrowth: String = "Net Worth Growth"
    override val thisMonth: String = "this month"
    override val monthlySavings: String = "Monthly Savings"
    override val activeGoals: String = "Active Goals"
    override val trackYourIncome: String = "Track your income"
    override val moveMoney: String = "Move money"
    override val trackYourSpending: String = "Track your spending"
    override val createSavingsGoalDesc: String = "Create savings goal"
    override val noActiveGoals: String = "No active savings goals."
    override val remaining: String = "Remaining"
    override val goalAchieved: String = "Goal Achieved! 🎉"
    override val addMoney: String = "Add Money"
    override val month: String = "Month"
    override val monthlyIncome: String = "Monthly Income"
    override val last30Days: String = "Last 30 days"
    override val monthlyExpenses: String = "Monthly Expenses"
    override val surplus: String = "Surplus"
    override val deficit: String = "Deficit"
    override val incomeVsExpenses: String = "Income vs Expenses"
    override val spendingByCategory: String = "Spending by Category"
    override val total: String = "Total"
    override val noExpensesLogged: String = "No expenses logged"
    override val noRecentTransactions: String = "No recent transactions."
    override val bankAccounts: String = "Bank Accounts"
    override val otherAssets: String = "Other Assets"
    override val liabilities: String = "Liabilities"
    override val loans: String = "Loans"
    override val creditCards: String = "Credit Cards"
    override val debts: String = "Debts"
    override val assets: String = "Assets"
    override val bankAccountType: String = "Bank Account"
    override val cryptoExchangeType: String = "Crypto Exchange"
    override val investmentType: String = "Investment"
    override val cashType: String = "Cash"
    override val otherAssetType: String = "Other Asset"
    override val creditCardType: String = "Credit Card"
    override val loanType: String = "Loan"
    override val debtType: String = "Debt"
    override val myAccounts: String = "My Accounts"
    override val noAccountsLogged: String = "No accounts logged yet."
    override val viewDetails: String = "View Details"
    override val deleteAccountPrompt: String = "Delete Account"
    override val currentBalance: String = "Current Balance"
    override val initialBalanceLabel: String = "Initial Balance"
    override val transactionHistory: String = "Transaction History"
    override val noTransactionsForAccount: String = "No transactions found for this account."
    override val financialMasterProgress: String = "Financial Master Progress"
    override val rank: String = "Rank"
    override val allTransactionsTitle: String = "All Transactions"
    override val noTransactionsRecorded: String = "No transactions recorded yet."
    override val deleteAccountWarning: (String) -> String = { name ->
        "Are you sure you want to delete $name? This will permanently remove the account and its transaction history."
    }
    override val baseCurrencyUah: String = "Base Currency: UAH"
    override val executeTransfer: String = "Execute Transfer"
    override val willReceive: String = "Will Receive"
    override val transferRate: String = "Transfer Rate"
    override val selectSourceAccount: String = "Select Source Account"
    override val selectTargetAccount: String = "Select Target Account"
    override val depositAmount: String = "Deposit Amount"
    override val addMoneyToGoal: String = "Add Money to Goal"
    override val optional: String = "Optional"
    override val optionalParentheses: String = "(Optional)"
    override val date: String = "Date"
    override val saveIncome: String = "Save Income"
    override val saveExpense: String = "Save Expense"
    override val saveGoal: String = "Save Goal"
    override val updateGoal: String = "Update Goal"
    override val deleteGoal: String = "Delete Goal"
    override val iconEmoji: String = "Icon / Emoji"
    override val createAccountAction: String = "Create Account"
    override val updateAccountAction: String = "Update Account"
    override val confirmDeletion: String = "Confirm Deletion"
    override val selectCategory: String = "Select Category"
    override val selectAccountTypePrompt: String = "Select Account Type"
    override val selectCurrencyPrompt: String = "Select Currency"
    override val selectAccountPrompt: String = "Select Account"
    override val changeProgressType: String = "Change Progress Type"
    override val changeProgressTypeWarning: (String) -> String = { currentVal ->
        "Changing the progress type will reset your current progress ($currentVal) to 0. Continue?"
    }
    override val changeAndReset: String = "Change & Reset"
    override val selectProgressType: String = "Select Progress Type"
    override val xpReward: String = "XP Reward"
    override val coinsReward: String = "Coins Reward"
    override val mainGoal: String = "Main Goal"
    override val daysRemaining: String = "7 days remaining"
    override val thirtyDaysRemaining: String = "30 days remaining"
    override val noLimit: String = "No limit"
    override val basicInformation: String = "Basic Information"
    override val questName: String = "Quest Name"
    override val enterQuestName: String = "Enter quest name..."
    override val descriptionOptional: String = "Description (optional)"
    override val addDescriptionForQuest: String = "Add a description for your quest..."
    override val characteristicSix: String = "Characteristic (6 Characteristics)"
    override val saveQuestBtn: String = "Save Quest"
    override val deleteQuestBtn: String = "Delete Quest"
    override val editQuest: String = "Edit Quest"
    override val newQuest: String = "New Quest"
    override val strengthWithEmoji: String = "💪 Strength"
    override val intelligenceWithEmoji: String = "🧠 Intellect"
    override val disciplineWithEmoji: String = "🎯 Discipline"
    override val vitalityWithEmoji: String = "❤️ Vitality"
    override val wealthWithEmoji: String = "💰 Wealth"
    override val charismaWithEmoji: String = "👑 Charisma"
    override val tasksCompletedFormat: (Int) -> String = { count ->
                if (count == 1) "1 Task completed" else "$count Tasks completed"
            }
    override val dayStreakFormat: (Int) -> String = { days ->
                "$days Day Streak"
            }
    override val daysRemainingFormat: (Int) -> String = { days ->
                if (days == 1) "1 day remaining" else "$days days remaining"
            }
    override val coinsFormat: (Int) -> String = { count ->
                "$count Coins"
            }
    override val levelFormat: (Int) -> String = { lvl ->
                "Level $lvl"
            }
    override val xpGainFormat: (Int) -> String = { xp ->
                "+$xp XP"
            }
    override val itemsFormat: (Int) -> String = { count ->
                if (count == 1) "1 item" else "$count items"
            }
    override val hoursFormat: (Int) -> String = { hours ->
                if (hours == 1) "1 hour" else "$hours hours"
            }
    override val minutesFormat: (Int) -> String = { mins ->
                if (mins == 1) "1 minute" else "$mins minutes"
            }
    override val itemsDoneTodayFormat: (completed: Int, total: Int) -> String = { completed, total ->
                "$completed of $total items done today"
            }
    override val completedCountFormat: (completed: Int, total: Int) -> String = { completed, total ->
                "$completed / $total completed"
            }
    override val fullDateFormat: (year: Int, month: Int, day: Int, dayOfWeek: Int) -> String = { year, month, day, dayOfWeek ->
                val daysEn = listOf("", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
                val monthsEn = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
                val dayName = daysEn.getOrElse(dayOfWeek) { "" }
                val monthName = monthsEn.getOrElse(month) { "" }
                "$dayName, $monthName $day, $year"
            }
    override val shortMonthDayFormat: (month: Int, day: Int) -> String = { month, day ->
                val monthsEn = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
                "${monthsEn.getOrElse(month) { "" }} $day"
            }
    override val dayOfWeekShort: (Int) -> String = { dayOfWeek ->
                when (dayOfWeek) {
                    2 -> "Mon"
                    3 -> "Tue"
                    4 -> "Wed"
                    5 -> "Thu"
                    6 -> "Fri"
                    7 -> "Sat"
                    1 -> "Sun"
                    else -> ""
                }
            }
}

private class UkrainianStrings : AppStrings {
    override val languageName: String = "Українська"
    override val navHome: String = "Головна"
    override val navTasks: String = "Завдання"
    override val navModules: String = "Модулі"
    override val navQuests: String = "Квести"
    override val navProgress: String = "Прогрес"
    override val modules: String = "Модулі"
    override val moduleNutrition: String = "Харчування"
    override val moduleSport: String = "Спорт"
    override val moduleMedical: String = "Медицина"
    override val moduleWealth: String = "Фінанси"
    override val moduleProfile: String = "Профіль"
    override val moduleFocus: String = "Фокус"
    override val moduleRewards: String = "Нагороди"
    override val moduleSevenSins: String = "7 Гріхів"
    override val moduleStreaks: String = "Streaks"
    override val level: String = "Рівень"
    override val xp: String = "XP"
    override val coins: String = "Монети"
    override val dayStreak: String = "Серія днів"
    override val activeStreak: String = "Активна серія"
    override val gameMaster: String = "Game Master"
    override val strength: String = "Сила"
    override val intelligence: String = "Інтелект"
    override val discipline: String = "Дисципліна"
    override val vitality: String = "Життєва сила"
    override val wealth: String = "Фінанси"
    override val charisma: String = "Харизма"
    override val quests: String = "Квести"
    override val mainQuest: String = "Головний квест"
    override val weeklyQuest: String = "Тижневий квест"
    override val monthlyQuest: String = "Місячний квест"
    override val specialQuest: String = "Особливий квест"
    override val dailyQuests: String = "Щоденні квести"
    override val claimReward: String = "Отримати нагороду"
    override val claimed: String = "Отримано"
    override val inProgress: String = "У процесі"
    override val completed: String = "Виконано"
    override val upcoming: String = "Заплановано"
    override val unscheduled: String = "Без часу"
    override val allQuestsCompleted: String = "Усі квести виконано!"
    override val noActiveQuests: String = "Немає активних квестів"
    override val questDetails: String = "Деталі квесту"
    override val requirements: String = "Вимоги"
    override val rewards: String = "Нагороди"
    override val createQuest: String = "Створити квест"
    override val tasks: String = "Завдання"
    override val todaysTasks: String = "Завдання на сьогодні"
    override val noTasksToday: String = "Немає завдань на сьогодні"
    override val allTasksCompleted: String = "Усі завдання виконано!"
    override val addTask: String = "Додати завдання"
    override val editTask: String = "Редагувати завдання"
    override val createTask: String = "Створити завдання"
    override val taskTitle: String = "Назва завдання"
    override val taskTitlePlaceholder: String = "Введіть назву завдання..."
    override val notes: String = "Нотатки"
    override val notesPlaceholder: String = "Додайте опис або нотатки..."
    override val priority: String = "Пріоритет"
    override val priorityHigh: String = "Високий"
    override val priorityMedium: String = "Середній"
    override val priorityLow: String = "Низький"
    override val priorityAll: String = "Всі"
    override val dueDate: String = "Термін виконання"
    override val noDate: String = "Без дати"
    override val today: String = "Сьогодні"
    override val tomorrow: String = "Завтра"
    override val selectDate: String = "Оберіть дату"
    override val selectTime: String = "Оберіть час"
    override val noSpecificTime: String = "Без точного часу"
    override val attributeTag: String = "Характеристика"
    override val searchTasksPlaceholder: String = "Пошук завдань..."
    override val noTasksFound: String = "Завдань не знайдено"
    override val deleteMode: String = "Режим видалення"
    override val done: String = "Готово"
    override val delete: String = "Видалити"
    override val edit: String = "Редагувати"
    override val markCompleted: String = "Позначити виконаним"
    override val deleteTaskTitle: String = "Видалити завдання"
    override val deleteTaskConfirmation: String = "Ви впевнені, що хочете видалити це завдання?"
    override val planner: String = "Планувальник"
    override val previousDay: String = "Попередній день"
    override val nextDay: String = "Наступний день"
    override val noItemsScheduled: String = "Немає запланованих подій"
    override val addToPlanner: String = "Додати до планувальника"
    override val timeline: String = "Розклад дня"
    override val habits: String = "Звички"
    override val all: String = "ВСІ"
    override val high: String = "ВИСОКИЙ"
    override val med: String = "СЕРЕДНІЙ"
    override val low: String = "НИЗЬКИЙ"
    override val createHabit: String = "Створити звичку"
    override val editHabit: String = "Редагувати звичку"
    override val habitName: String = "Назва звички"
    override val frequency: String = "Періодичність"
    override val daily: String = "Щодня"
    override val weekly: String = "Щотижня"
    override val weekdays: String = "У будні"
    override val weekends: String = "У вихідні"
    override val deleteHabitTitle: String = "Видалити звичку"
    override val deleteHabitConfirmation: String = "Ви впевнені, що хочете видалити цю звичку?"
    override val activeHabits: String = "Активні звички"
    override val noHabitsYet: String = "Звичок ще не створено"
    override val progress: String = "Прогрес"
    override val todaysProgress: String = "Сьогоднішній прогрес"
    override val characterLevel: String = "Рівень персонажа"
    override val totalXp: String = "Загальний XP"
    override val totalCoins: String = "Усього монет"
    override val statistics: String = "Статистика"
    override val tasksCompletedStat: String = "Виконано завдань"
    override val habitsMaintainedStat: String = "Активні звички"
    override val questsCompletedStat: String = "Виконано квестів"
    override val totalFocusTimeStat: String = "Загальний час фокусу"
    override val achievements: String = "Досягнення"
    override val activityHistory: String = "Історія активності"
    override val weeklyOverview: String = "Тижневий огляд"
    override val focusTime: String = "Час фокусу"
    override val startFocus: String = "Почати фокус"
    override val pause: String = "Пауза"
    override val resume: String = "Продовжити"
    override val stop: String = "Зупинити"
    override val sessionCompleted: String = "Сесію фокусу завершено!"
    override val focusMinutes: String = "Хвилини фокусу"
    override val earnedXp: String = "Отримано XP"
    override val rewardHub: String = "Центр нагород"
    override val availableCoins: String = "Доступні монети"
    override val redeem: String = "Отримати"
    override val customRewards: String = "Власні нагороди"
    override val createReward: String = "Створити нагороду"
    override val cost: String = "Вартість"
    override val notEnoughCoins: String = "Недостатньо монет"
    override val settings: String = "Налаштування"
    override val profileSettings: String = "Налаштування профілю"
    override val appSettings: String = "Налаштування застосунку"
    override val language: String = "Мова"
    override val soundEffects: String = "Звукові ефекти"
    override val hapticFeedback: String = "Тактильний відгук"
    override val notifications: String = "Сповіщення"
    override val taskReminders: String = "Нагадування про завдання"
    override val habitReminders: String = "Нагадування про звички"
    override val focusNotifications: String = "Сповіщення фокусу"
    override val dailyReminder: String = "Щоденне нагадування"
    override val streakWarning: String = "Попередження про серію"
    override val questReminders: String = "Нагадування про квести"
    override val weeklySummary: String = "Тижневий підсумок"
    override val achievementsLevelUp: String = "Досягнення та новий рівень"
    override val reduceMotion: String = "Зменшити анімацію"
    override val testNotification: String = "Тестове сповіщення"
    override val close: String = "Закрити"
    override val save: String = "Зберегти"
    override val cancel: String = "Скасувати"
    override val confirm: String = "Підтвердити"
    override val resetGameStats: String = "Скинути гру та статистику"
    override val resetConfirmation: String = "Ви впевнені, що хочете скинути всі дані гри та прогрес?"
    override val wealthMenu: String = "Фінанси"
    override val todaysPlan: String = "ПЛАН НА СЬОГОДНІ"
    override val planDay: String = "Спланувати день"
    override val noPlansForToday: String = "Немає планів на сьогодні"
    override val tapToScheduleTasksHabits: String = "Натисніть, щоб запланувати задачі та звички"
    override val planYourDay: String = "Спланувати день →"
    override val allPlannedTasksCompleted: String = "Усі заплановані задачі виконано ✓"
    override val viewSchedule: String = "Переглянути розклад →"
    override val nowBadge: String = "ЗАРАЗ"
    override val nextBadge: String = "ДАЛІ"
    override val upcomingBadge: String = "СКОРО"
    override val topPriorities: String = "ГОЛОВНІ ПРІОРИТЕТИ"
    override val manage: String = "Керувати"
    override val completedToday: String = "Виконано сьогодні"
    override val mainQuestCompleted: String = "ГОЛОВНИЙ КВЕСТ ВИКОНАНО!"
    override val completeTodayGoal: String = "Виконайте мету на сьогодні"
    override val goodMorning: String = "Доброго ранку"
    override val goodAfternoon: String = "Доброго дня"
    override val goodEvening: String = "Доброго вечора"
    override val goodNight: String = "Доброї ночі"
    override val player: String = "Гравець"
    override val coinsEarned: String = "Отримано монет"
    override val tasksDone: String = "Виконано завдань"
    override val todaysXp: String = "XP за сьогодні"
    override val critical: String = "Критичний"
    override val important: String = "Важливий"
    override val normal: String = "Звичайний"
    override val search: String = "Пошук"
    override val openProfile: String = "Відкрити профіль"
    override val skip: String = "Пропустити"
    override val nowOrNever: String = "Зараз або ніколи"
    override val createNewTask: String = "Створити завдання"
    override val taskDialogPriority: String = "Рівень пріоритету"
    override val scheduleAndDate: String = "Дата та розклад"
    override val rewardXp: String = "Нагорода XP"
    override val rewardCoins: String = "Нагорода Монети"
    override val repeat: String = "Повторення"
    override val repeatNone: String = "Не повторювати"
    override val repeatDaily: String = "Щодня"
    override val repeatWeekly: String = "Щотижня"
    override val repeatMonthly: String = "Щомісяця"
    override val tags: String = "Теги"
    override val targetAttribute: String = "Цільова характеристика"
    override val saveChanges: String = "Зберегти зміни"
    override val setTime: String = "Вказати час"
    override val pickDate: String = "Обрати дату"
    override val clearCompletedHistory: String = "Очистити виконані"
    override val deleteAllTasks: String = "Видалити всі завдання"
    override val createFirstTask: String = "Створіть своє перше завдання"
    override val noTasksYet: String = "Завдань ще немає"
    override val addTasksToOrganize: String = "Додайте завдання, щоб організувати день і отримувати XP"
    override val searchTasksPrompt: String = "Пошук завдань..."
    override val filterTabToday: String = "Сьогодні"
    override val filterTabTomorrow: String = "Завтра"
    override val filterTabUpcoming: String = "Заплановані"
    override val filterTabNoDate: String = "Без дати"
    override val filterTabCompleted: String = "Виконані"
    override val completedTasksCountHeader: (Int) -> String = { count -> "ВИКОНАНО ($count)" }
    override val deleteAllTasksPrompt: String = "Видалити всі завдання"
    override val deleteAllTasksConfirmMsg: String = "Ви впевнені, що хочете видалити всі завдання? Цю дію неможливо скасувати."
    override val clearCompletedPrompt: String = "Очистити виконані завдання"
    override val clearCompletedConfirmMsg: String = "Ви впевнені, що хочете видалити всі виконані завдання?"
    override val questCreator: String = "Конструктор квестів"
    override val questBasics: String = "Основи квесту"
    override val questTitle: String = "Назва квесту"
    override val questTitlePlaceholder: String = "Введіть назву квесту..."
    override val questDescription: String = "Опис та мета"
    override val questCategory: String = "Категорія"
    override val questProgressType: String = "Тип прогресу (Що рахуємо)"
    override val unitName: String = "Одиниця виміру"
    override val unitNamePlaceholder: String = "напр. сторінки, км, склянки"
    override val timeUnit: String = "Одиниця часу"
    override val timeUnitMinutes: String = "Хвилини"
    override val timeUnitHours: String = "Години"
    override val streakResetMode: String = "Режим Streak при пропуску"
    override val resetIfBroken: String = "Скидати при пропуску"
    override val keepHighest: String = "Зберігати максимум"
    override val target: String = "Ціль"
    override val currentProgress: String = "Поточний прогрес"
    override val reset: String = "Скинути"
    override val rarity: String = "Рідкість"
    override val actions: String = "Дії"
    override val completeQuest: String = "Виконати квест"
    override val deleteQuest: String = "Видалити квест"
    override val saveQuest: String = "Зберегти квест"
    override val rarityNone: String = "Звичайна"
    override val questProgressTypeManual: String = "Вручну"
    override val questProgressTypeManualDesc: String = "Керування прогресом кнопками +/-"
    override val questProgressTypeQuantity: String = "Кількість"
    override val questProgressTypeQuantityDesc: String = "Числовий прогрес із власними одиницями"
    override val questProgressTypeTasks: String = "Завдання"
    override val questProgressTypeTasksDesc: String = "Прогрес зростає за виконані завдання"
    override val questProgressTypeHabits: String = "Звички"
    override val questProgressTypeHabitsDesc: String = "Прогрес зростає за виконані звички"
    override val questProgressTypeDays: String = "Дні"
    override val questProgressTypeDaysDesc: String = "Прогрес вимірюється в активних днях"
    override val questProgressTypeStreak: String = "Серія"
    override val questProgressTypeStreakDesc: String = "Прогрес залежить від безперервної серії"
    override val questProgressTypeFocus: String = "Час фокусу"
    override val questProgressTypeFocusDesc: String = "Прогрес від проведеного часу в сесіях фокусу"
    override val questCategoryMain: String = "Головний квест"
    override val questCategoryWeekly: String = "Тижневий квест"
    override val questCategoryMonthly: String = "Місячний квест"
    override val questCategorySpecial: String = "Особливий квест"
    override val setupFocusSession: String = "Налаштування фокусу"
    override val enterFocusState: String = "Увійти в стан фокусу"
    override val focusDescription: String = "Налаштуйте сесію, приберіть відволікання та заробляйте XP за повну концентрацію."
    override val sessionNameOptional: String = "Назва сесії (Необов'язково)"
    override val sessionNamePlaceholder: String = "напр., Розробка, Читання, Спортзал..."
    override val selectDuration: String = "Оберіть тривалість"
    override val custom: String = "Власний"
    override val startFocusSession: String = "Почати сесію фокусу"
    override val customDuration: String = "Власна тривалість"
    override val focusMode: String = "РЕЖИМ ФОКУСУ"
    override val paused: String = "ПАУЗА"
    override val active: String = "АКТИВНО"
    override val focusSession: String = "Сесія фокусу"
    override val focusCompleted: String = "Фокус завершено!"
    override val focusCompletedRewardDesc: String = "Чудова сесія фокусу! Ось ваші зароблені нагороди:"
    override val claimAndReturn: String = "Забрати та повернутися"
    override val minutesShort: String = "хв"
    override val vault: String = "Сховище"
    override val vaultSubtitle: String = "Ваші нотатки, списки та ідеї"
    override val searchNotes: String = "Пошук нотаток..."
    override val sortNewest: String = "Найновіші"
    override val sortOldest: String = "Найстаріші"
    override val sortAlphabetical: String = "За алфавітом"
    override val vaultEmpty: String = "Сховище порожнє"
    override val vaultEmptySubtitle: String = "Створіть свою першу нотатку."
    override val createNote: String = "Створити нотатку"
    override val newNote: String = "Нова нотатка"
    override val editNote: String = "Редагувати нотатку"
    override val noteTitle: String = "Назва нотатки"
    override val startWriting: String = "Почніть писати..."
    override val untitledNote: String = "Нотатка без назви"
    override val deleteNote: String = "Видалити нотатку"
    override val deleteNoteWarning: String = "Цю дію неможливо скасувати."
    override val pin: String = "Закріпити"
    override val unpin: String = "Відкріпити"
    override val addCheckbox: String = "Додати чекбокс"
    override val addBullet: String = "Додати пункт списку"
    override val categoryAll: String = "Всі"
    override val categoryShopping: String = "Покупки"
    override val categoryPersonal: String = "Особисте"
    override val categoryWork: String = "Робота"
    override val categoryStudy: String = "Навчання"
    override val categoryFinance: String = "Фінанси"
    override val categoryIdeas: String = "Ідеї"
    override val timeYesterday: String = "Вчора"
    override val timeJustNow: String = "Щойно"
    override val timeHoursAgoFormat: (Long) -> String = { h -> "$h год тому" }
    override val timeMinutesAgoFormat: (Long) -> String = { m -> "$m хв тому" }
    override val wealthTitle: String = "Фінанси"
    override val netWorth: String = "Капітал"
    override val financialRank: String = "Фінансовий ранг"
    override val wealthLevel: String = "Рівень фінансів"
    override val accounts: String = "Рахунки"
    override val accountsOverview: String = "Огляд рахунків"
    override val addAccount: String = "Додати рахунок"
    override val editAccount: String = "Редагувати рахунок"
    override val deleteAccount: String = "Видалити рахунок"
    override val accountName: String = "Назва рахунку"
    override val accountType: String = "Тип рахунку"
    override val initialBalance: String = "Початковий баланс"
    override val currency: String = "Валюта"
    override val income: String = "Доходи"
    override val expenses: String = "Витрати"
    override val saved: String = "Заощаджено"
    override val savingsGoals: String = "Фінансові цілі"
    override val newGoal: String = "Нова ціль"
    override val editGoal: String = "Редагувати ціль"
    override val fundGoal: String = "Поповнити ціль"
    override val goalName: String = "Назва цілі"
    override val targetAmount: String = "Цільова сума"
    override val currentAmount: String = "Поточна сума"
    override val addIncome: String = "Додати дохід"
    override val addExpense: String = "Додати витрату"
    override val transfer: String = "Переказ"
    override val quickActions: String = "Швидкі дії"
    override val recentTransactions: String = "Останні транзакції"
    override val allTransactions: String = "Всі транзакції"
    override val noTransactionsYet: String = "Транзакцій ще немає"
    override val exchangeRates: String = "Курси валют"
    override val amount: String = "Сума"
    override val categoryLabel: String = "Категорія"
    override val fromAccount: String = "З рахунку"
    override val toAccount: String = "На рахунок"
    override val noteLabel: String = "Примітка"
    override val netWorthBreakdown: String = "Структура капіталу"
    override val cash: String = "Готівка"
    override val bank: String = "Банк"
    override val crypto: String = "Криптовалюта"
    override val investment: String = "Інвестиції"
    override val manageAccounts: String = "Керувати рахунками"
    override val viewAll: String = "Дивитися всі"
    override val accountDetails: String = "Деталі рахунку"
    override val balance: String = "Баланс"
    override val totalBalance: String = "Загальний баланс"
    override val fundGoalPrompt: String = "Поповнити ціль"
    override val createSavingsGoal: String = "Створити фінансову ціль"
    override val deleteGoalConfirmation: String = "Ви впевнені, що хочете видалити цю ціль заощаджень?"
    override val deleteAccountConfirmation: String = "Ви впевнені, що хочете видалити цей рахунок? Усі пов'язані транзакції збережуться."
    override val vaultNote: String = "Нотатка сховища"
    override val netWorthGrowth: String = "Зростання капіталу"
    override val thisMonth: String = "цього місяця"
    override val monthlySavings: String = "Місячні заощадження"
    override val activeGoals: String = "Активні цілі"
    override val trackYourIncome: String = "Внести доходи"
    override val moveMoney: String = "Переказ між рахунками"
    override val trackYourSpending: String = "Внести витрати"
    override val createSavingsGoalDesc: String = "Створити ціль заощаджень"
    override val noActiveGoals: String = "Немає активних цілей заощаджень."
    override val remaining: String = "Залишилось"
    override val goalAchieved: String = "Ціль досягнуто! 🎉"
    override val addMoney: String = "Поповнити"
    override val month: String = "Місяць"
    override val monthlyIncome: String = "Дохід за місяць"
    override val last30Days: String = "За останні 30 днів"
    override val monthlyExpenses: String = "Витрати за місяць"
    override val surplus: String = "Профіцит"
    override val deficit: String = "Дефіцит"
    override val incomeVsExpenses: String = "Доходи та витрати"
    override val spendingByCategory: String = "Витрати за категоріями"
    override val total: String = "Всього"
    override val noExpensesLogged: String = "Немає витрат"
    override val noRecentTransactions: String = "Немає останніх транзакцій."
    override val bankAccounts: String = "Банківські рахунки"
    override val otherAssets: String = "Інші активи"
    override val liabilities: String = "Зобов'язання"
    override val loans: String = "Кредити"
    override val creditCards: String = "Кредитні картки"
    override val debts: String = "Борги"
    override val assets: String = "Активи"
    override val bankAccountType: String = "Банківський рахунок"
    override val cryptoExchangeType: String = "Криптобіржа"
    override val investmentType: String = "Інвестиції"
    override val cashType: String = "Готівка"
    override val otherAssetType: String = "Інший актив"
    override val creditCardType: String = "Кредитна картка"
    override val loanType: String = "Кредит"
    override val debtType: String = "Борг"
    override val myAccounts: String = "Мої рахунки"
    override val noAccountsLogged: String = "Рахунки ще не додані."
    override val viewDetails: String = "Деталі рахунку"
    override val deleteAccountPrompt: String = "Видалити рахунок"
    override val currentBalance: String = "Поточний баланс"
    override val initialBalanceLabel: String = "Початковий баланс"
    override val transactionHistory: String = "Історія транзакцій"
    override val noTransactionsForAccount: String = "Немає транзакцій для цього рахунку."
    override val financialMasterProgress: String = "Прогрес фінансового майстра"
    override val rank: String = "Ранг"
    override val allTransactionsTitle: String = "Всі транзакції"
    override val noTransactionsRecorded: String = "Транзакцій ще немає."
    override val deleteAccountWarning: (String) -> String = { name ->
        "Ви впевнені, що хочете видалити $name? Це безповоротно видалить рахунок та всю історію транзакцій."
    }
    override val baseCurrencyUah: String = "Базова валюта: UAH"
    override val executeTransfer: String = "Здійснити переказ"
    override val willReceive: String = "Буде отримано"
    override val transferRate: String = "Курс конвертації"
    override val selectSourceAccount: String = "Оберіть рахунок відправника"
    override val selectTargetAccount: String = "Оберіть рахунок отримувача"
    override val depositAmount: String = "Сума поповнення"
    override val addMoneyToGoal: String = "Поповнити ціль"
    override val optional: String = "Необов'язково"
    override val optionalParentheses: String = "(Необов'язково)"
    override val date: String = "Дата"
    override val saveIncome: String = "Зберегти дохід"
    override val saveExpense: String = "Зберегти витрати"
    override val saveGoal: String = "Зберегти ціль"
    override val updateGoal: String = "Оновити ціль"
    override val deleteGoal: String = "Видалити ціль"
    override val iconEmoji: String = "Іконка / Емодзі"
    override val createAccountAction: String = "Створити рахунок"
    override val updateAccountAction: String = "Оновити рахунок"
    override val confirmDeletion: String = "Підтвердження видалення"
    override val selectCategory: String = "Оберіть категорію"
    override val selectAccountTypePrompt: String = "Оберіть тип рахунку"
    override val selectCurrencyPrompt: String = "Оберіть валюту"
    override val selectAccountPrompt: String = "Оберіть рахунок"
    override val changeProgressType: String = "Зміна типу прогресу"
    override val changeProgressTypeWarning: (String) -> String = { currentVal ->
        "Зміна типу прогресу скине поточний прогрес ($currentVal) до 0. Продовжити?"
    }
    override val changeAndReset: String = "Змінити та скинути"
    override val selectProgressType: String = "Виберіть тип прогресу"
    override val xpReward: String = "Нагорода XP"
    override val coinsReward: String = "Нагорода монет"
    override val mainGoal: String = "Головна ціль"
    override val daysRemaining: String = "7 днів"
    override val thirtyDaysRemaining: String = "30 днів"
    override val noLimit: String = "Без ліміту"
    override val basicInformation: String = "Основна інформація"
    override val questName: String = "Назва квесту"
    override val enterQuestName: String = "Введіть назву..."
    override val descriptionOptional: String = "Опис (необов'язково)"
    override val addDescriptionForQuest: String = "Додайте опис для вашого квесту..."
    override val characteristicSix: String = "Характеристика (6 Характеристик)"
    override val saveQuestBtn: String = "Зберегти"
    override val deleteQuestBtn: String = "Видалити"
    override val editQuest: String = "Редагувати квест"
    override val newQuest: String = "Новий квест"
    override val strengthWithEmoji: String = "💪 Сила"
    override val intelligenceWithEmoji: String = "🧠 Інтелект"
    override val disciplineWithEmoji: String = "🎯 Дисципліна"
    override val vitalityWithEmoji: String = "❤️ Енергія"
    override val wealthWithEmoji: String = "💰 Багатство"
    override val charismaWithEmoji: String = "👑 Харизма"
    override val tasksCompletedFormat: (Int) -> String = { count ->
                val abs = Math.abs(count)
                val rem10 = abs % 10
                val rem100 = abs % 100
                val word = when {
                    rem100 in 11..14 -> "завдань"
                    rem10 == 1 -> "завдання"
                    rem10 in 2..4 -> "завдання"
                    else -> "завдань"
                }
                "Виконано $count $word"
            }
    override val dayStreakFormat: (Int) -> String = { days ->
                val abs = Math.abs(days)
                val rem10 = abs % 10
                val rem100 = abs % 100
                val word = when {
                    rem100 in 11..14 -> "днів"
                    rem10 == 1 -> "день"
                    rem10 in 2..4 -> "дні"
                    else -> "днів"
                }
                "Серія: $days $word"
            }
    override val daysRemainingFormat: (Int) -> String = { days ->
                val abs = Math.abs(days)
                val rem10 = abs % 10
                val rem100 = abs % 100
                when {
                    rem100 in 11..14 -> "Залишилось $days днів"
                    rem10 == 1 -> "Залишився 1 день"
                    rem10 in 2..4 -> "Залишилось $days дні"
                    else -> "Залишилось $days днів"
                }
            }
    override val coinsFormat: (Int) -> String = { count ->
                val abs = Math.abs(count)
                val rem10 = abs % 10
                val rem100 = abs % 100
                val word = when {
                    rem100 in 11..14 -> "монет"
                    rem10 == 1 -> "монета"
                    rem10 in 2..4 -> "монети"
                    else -> "монет"
                }
                "$count $word"
            }
    override val levelFormat: (Int) -> String = { lvl ->
                "Рівень $lvl"
            }
    override val xpGainFormat: (Int) -> String = { xp ->
                "+$xp XP"
            }
    override val itemsFormat: (Int) -> String = { count ->
                pluralizeUk(count, "елемент", "елементи", "елементів")
            }
    override val hoursFormat: (Int) -> String = { hours ->
                pluralizeUk(hours, "година", "години", "годин")
            }
    override val minutesFormat: (Int) -> String = { mins ->
                pluralizeUk(mins, "хвилина", "хвилини", "хвилин")
            }
    override val itemsDoneTodayFormat: (completed: Int, total: Int) -> String = { completed, total ->
                "$completed з $total виконано сьогодні"
            }
    override val completedCountFormat: (completed: Int, total: Int) -> String = { completed, total ->
                "$completed / $total виконано"
            }
    override val fullDateFormat: (year: Int, month: Int, day: Int, dayOfWeek: Int) -> String = { year, month, day, dayOfWeek ->
                val daysUk = listOf("", "Неділя", "Понеділок", "Вівторок", "Середа", "Четвер", "П'ятниця", "Субота")
                val monthsUk = listOf("січня", "лютого", "березня", "квітня", "травня", "червня", "липня", "серпня", "вересня", "жовтня", "листопада", "грудня")
                val dayName = daysUk.getOrElse(dayOfWeek) { "" }
                val monthName = monthsUk.getOrElse(month) { "" }
                "$dayName, $day $monthName $year"
            }
    override val shortMonthDayFormat: (month: Int, day: Int) -> String = { month, day ->
                val monthsUk = listOf("січня", "лютого", "березня", "квітня", "травня", "червня", "липня", "серпня", "вересня", "жовтня", "листопада", "грудня")
                "$day ${monthsUk.getOrElse(month) { "" }}"
            }
    override val dayOfWeekShort: (Int) -> String = { dayOfWeek ->
                when (dayOfWeek) {
                    2 -> "Пн"
                    3 -> "Вт"
                    4 -> "Ср"
                    5 -> "Чт"
                    6 -> "Пт"
                    7 -> "Сб"
                    1 -> "Нд"
                    else -> ""
                }
            }
}

val LocalStrings = staticCompositionLocalOf { AppStrings.English }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }

fun com.example.QuestProgressType.getLocalizedTitle(s: AppStrings): String = when (this) {
    com.example.QuestProgressType.TASKS -> s.questProgressTypeTasks
    com.example.QuestProgressType.HABITS -> s.questProgressTypeHabits
    com.example.QuestProgressType.QUESTS -> s.quests
    com.example.QuestProgressType.DAYS -> s.questProgressTypeDays
    com.example.QuestProgressType.STREAK -> s.questProgressTypeStreak
    com.example.QuestProgressType.FOCUS_TIME -> s.questProgressTypeFocus
    com.example.QuestProgressType.QUANTITY -> s.questProgressTypeQuantity
    com.example.QuestProgressType.MANUAL -> s.questProgressTypeManual
}

fun com.example.QuestProgressType.getLocalizedDescription(s: AppStrings): String = when (this) {
    com.example.QuestProgressType.TASKS -> s.questProgressTypeTasksDesc
    com.example.QuestProgressType.HABITS -> s.questProgressTypeHabitsDesc
    com.example.QuestProgressType.QUESTS -> s.questProgressTypeTasksDesc
    com.example.QuestProgressType.DAYS -> s.questProgressTypeDaysDesc
    com.example.QuestProgressType.STREAK -> s.questProgressTypeStreakDesc
    com.example.QuestProgressType.FOCUS_TIME -> s.questProgressTypeFocusDesc
    com.example.QuestProgressType.QUANTITY -> s.questProgressTypeQuantityDesc
    com.example.QuestProgressType.MANUAL -> s.questProgressTypeManualDesc
}

fun com.example.QuestType.getLocalizedName(s: AppStrings): String = when (this) {
    com.example.QuestType.MAIN -> s.mainQuest
    com.example.QuestType.WEEKLY -> s.weeklyQuest
    com.example.QuestType.MONTHLY -> s.monthlyQuest
    com.example.QuestType.SPECIAL -> s.specialQuest
}

fun com.example.viewmodels.VaultCategory.getLocalizedTitle(s: AppStrings): String = when (this) {
    com.example.viewmodels.VaultCategory.ALL -> s.categoryAll
    com.example.viewmodels.VaultCategory.SHOPPING -> s.categoryShopping
    com.example.viewmodels.VaultCategory.PERSONAL -> s.categoryPersonal
    com.example.viewmodels.VaultCategory.WORK -> s.categoryWork
    com.example.viewmodels.VaultCategory.STUDY -> s.categoryStudy
    com.example.viewmodels.VaultCategory.FINANCE -> s.categoryFinance
    com.example.viewmodels.VaultCategory.IDEAS -> s.categoryIdeas
}


