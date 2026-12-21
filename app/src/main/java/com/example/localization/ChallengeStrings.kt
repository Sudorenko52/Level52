package com.example.localization

import com.example.models.*
import com.example.viewmodels.ChallengesMainTab
import com.example.viewmodels.MyChallengesFilter
import java.util.Locale

/**
 * Full EN / UK localization and pluralization helper for the Challenges module.
 * Uses the app's existing [LanguageManager] and [pluralizeUk].
 */
object ChallengeStrings {

    fun isUk(lang: AppLanguage = LanguageManager.currentLanguage.value): Boolean = lang == AppLanguage.UK

    fun formatPercent1Decimal(ratio: Float): String {
        val pct = (ratio.coerceIn(0f, 1f) * 100.0)
        val rounded = kotlin.math.round(pct * 10.0) / 10.0
        return String.format(Locale.US, "%.1f%%", rounded)
    }

    fun formatDays(count: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        return if (isUk(lang)) {
            pluralizeUk(count, "день", "дні", "днів")
        } else {
            if (count == 1) "1 day" else "$count days"
        }
    }

    fun formatDaysUpper(count: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        return formatDays(count, lang).uppercase(if (isUk(lang)) Locale("uk", "UA") else Locale.US)
    }

    fun formatWeeks(count: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        return if (isUk(lang)) {
            pluralizeUk(count, "тиждень", "тижні", "тижнів")
        } else {
            if (count == 1) "1 week" else "$count weeks"
        }
    }

    fun formatWorkouts(count: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        return if (isUk(lang)) {
            pluralizeUk(count, "тренування", "тренування", "тренувань")
        } else {
            if (count == 1) "1 workout" else "$count workouts"
        }
    }

    fun formatTasks(count: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        return if (isUk(lang)) {
            pluralizeUk(count, "завдання", "завдання", "завдань")
        } else {
            if (count == 1) "1 task" else "$count tasks"
        }
    }

    fun formatRemainingDays(count: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        return if (isUk(lang)) {
            val word = when {
                count % 100 in 11..14 -> "залишилось"
                count % 10 == 1 -> "залишився"
                else -> "залишилось"
            }
            "$word ${formatDays(count, lang)}"
        } else {
            "${formatDays(count, lang)} remaining"
        }
    }

    fun formatDayOfTotal(dayNum: Int, totalDays: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        return if (isUk(lang)) "День $dayNum з $totalDays" else "Day $dayNum of $totalDays"
    }

    fun formatDaysProgressHeader(dayNum: Int, totalDays: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        return if (isUk(lang)) {
            "$dayNum / ${formatDaysUpper(totalDays, lang)}"
        } else {
            "$dayNum / $totalDays DAYS"
        }
    }

    fun formatDayChallengeSubtitle(durationDays: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        return if (isUk(lang)) {
            "ЧЕЛЕНДЖ НА ${formatDaysUpper(durationDays, lang)}"
        } else {
            "$durationDays DAY CHALLENGE"
        }
    }

    fun localizeUnit(unit: String, value: Double, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        val count = value.toInt()
        return when (unit.lowercase(Locale.US)) {
            "days", "day" -> if (isUk(lang)) pluralizeUk(count, "день", "дні", "днів").substringAfter(" ") else if (count == 1) "day" else "days"
            "weeks", "week" -> if (isUk(lang)) pluralizeUk(count, "тиждень", "тижні", "тижнів").substringAfter(" ") else if (count == 1) "week" else "weeks"
            "workouts", "workout" -> if (isUk(lang)) pluralizeUk(count, "тренування", "тренування", "тренувань").substringAfter(" ") else if (count == 1) "workout" else "workouts"
            "tasks", "task" -> if (isUk(lang)) pluralizeUk(count, "завдання", "завдання", "завдань").substringAfter(" ") else if (count == 1) "task" else "tasks"
            "min", "minutes" -> if (isUk(lang)) "хв" else "min"
            "sessions" -> if (isUk(lang)) pluralizeUk(count, "сесія", "сесії", "сесій").substringAfter(" ") else "sessions"
            "meals" -> if (isUk(lang)) pluralizeUk(count, "прийом", "прийоми", "прийомів").substringAfter(" ") else "meals"
            "books" -> if (isUk(lang)) pluralizeUk(count, "книга", "книги", "книг").substringAfter(" ") else "books"
            "levels" -> if (isUk(lang)) pluralizeUk(count, "рівень", "рівні", "рівнів").substringAfter(" ") else "levels"
            "units" -> if (isUk(lang)) "од." else "units"
            else -> unit
        }
    }

    fun formatObjectiveProgress(objective: ChallengeObjective, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        val cur = formatNum(objective.currentValue)
        val tgt = formatNum(objective.targetValue)
        val suffix = when {
            objective.currency.isNotBlank() -> " ${objective.currency}"
            objective.unit.isNotBlank() -> " ${localizeUnit(objective.unit, objective.targetValue, lang)}"
            else -> ""
        }
        return "$cur / $tgt$suffix"
    }

    private fun formatNum(v: Double): String =
        if (v % 1.0 == 0.0) v.toLong().toString() else String.format(Locale.US, "%.1f", v)

    fun screenTitle(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Челенджі" else "Challenges"

    fun screenSubtitle(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Вийди за межі своїх можливостей." else "Push yourself beyond your limits."

    fun searchPlaceholder(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Пошук челенджів, категорій, тегів..." else "Search challenges, categories, tags..."

    fun tabLabel(tab: ChallengesMainTab, lang: AppLanguage = LanguageManager.currentLanguage.value): String = when (tab) {
        ChallengesMainTab.DISCOVER -> if (isUk(lang)) "ОГЛЯД" else "DISCOVER"
        ChallengesMainTab.MY_CHALLENGES -> if (isUk(lang)) "МОЇ" else "MY CHALLENGES"
        ChallengesMainTab.CREATE -> if (isUk(lang)) "СТВОРИТИ" else "CREATE"
    }

    fun myFilterLabel(filter: MyChallengesFilter, lang: AppLanguage = LanguageManager.currentLanguage.value): String = when (filter) {
        MyChallengesFilter.ACTIVE -> if (isUk(lang)) "Активні" else "Active"
        MyChallengesFilter.UPCOMING -> if (isUk(lang)) "Заплановані" else "Upcoming"
        MyChallengesFilter.COMPLETED -> if (isUk(lang)) "Завершені" else "Completed"
        MyChallengesFilter.FAILED -> if (isUk(lang)) "Провалені" else "Failed"
        MyChallengesFilter.HISTORY -> if (isUk(lang)) "Історія" else "History"
    }

    fun categoryLabel(category: ChallengeCategory, lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (!isUk(lang)) category.displayName else when (category) {
            ChallengeCategory.ALL -> "Усі"
            ChallengeCategory.FITNESS -> "Фітнес"
            ChallengeCategory.DISCIPLINE -> "Дисципліна"
            ChallengeCategory.PRODUCTIVITY -> "Продуктивність"
            ChallengeCategory.LEARNING -> "Навчання"
            ChallengeCategory.FINANCE -> "Фінанси"
            ChallengeCategory.HEALTH -> "Здоров'я"
            ChallengeCategory.SKILLS -> "Навички"
            ChallengeCategory.LIFESTYLE -> "Стиль життя"
            ChallengeCategory.SEASONAL -> "Сезонні"
            ChallengeCategory.CUSTOM -> "Власні"
        }

    fun difficultyLabel(difficulty: ChallengeDifficulty, lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (!isUk(lang)) difficulty.displayName else when (difficulty) {
            ChallengeDifficulty.BEGINNER -> "Початківець"
            ChallengeDifficulty.INTERMEDIATE -> "Середній"
            ChallengeDifficulty.HARD -> "Складний"
            ChallengeDifficulty.EXTREME -> "Екстрим"
        }

    fun sourceModuleLabel(module: ChallengeSourceModule, lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (!isUk(lang)) module.displayName else when (module) {
            ChallengeSourceModule.TASKS -> "Завдання"
            ChallengeSourceModule.HABITS -> "Звички"
            ChallengeSourceModule.STREAKS -> "Стріки"
            ChallengeSourceModule.SPORT -> "Спорт"
            ChallengeSourceModule.FOCUS -> "Фокус"
            ChallengeSourceModule.WEALTH -> "Фінанси"
            ChallengeSourceModule.NUTRITION -> "Харчування"
            ChallengeSourceModule.SKILLS -> "Навички"
            ChallengeSourceModule.MEDICAL -> "Здоров'я"
            ChallengeSourceModule.ANDROID_USAGE -> "Екранний час"
            ChallengeSourceModule.CHALLENGE -> "Тижневий огляд"
            ChallengeSourceModule.MANUAL -> "Вручну"
        }

    fun statusBadgeLabel(status: ChallengeStatus, lang: AppLanguage = LanguageManager.currentLanguage.value): String = when (status) {
        ChallengeStatus.NOT_STARTED -> if (isUk(lang)) "ПРИЄДНАТИСЬ" else "JOIN CHALLENGE"
        ChallengeStatus.ACTIVE -> if (isUk(lang)) "В ПРОЦЕСІ" else "IN PROGRESS"
        ChallengeStatus.COMPLETED -> if (isUk(lang)) "ЗАВЕРШЕНО" else "COMPLETED"
        ChallengeStatus.FAILED -> if (isUk(lang)) "ПРОВАЛЕНО" else "FAILED"
        ChallengeStatus.UPCOMING -> if (isUk(lang)) "СКОРО СТАРТ" else "STARTS SOON"
        ChallengeStatus.CANCELLED -> if (isUk(lang)) "СКАСОВАНО" else "CANCELLED"
    }

    fun categoriesHeader(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "КАТЕГОРІЇ" else "CATEGORIES"

    fun recommendedHeader(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "РЕКОМЕНДОВАНІ ДЛЯ ТЕБЕ" else "RECOMMENDED FOR YOU"

    fun viewChallenge(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ВІДКРИТИ" else "VIEW CHALLENGE"

    fun joinChallenge(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ПРИЄДНАТИСЬ" else "JOIN CHALLENGE"

    fun continueLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ПРОДОВЖИТИ" else "CONTINUE"

    fun syncLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ОНОВИТИ" else "SYNC"

    fun leaveLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Покинути" else "Leave"

    fun leaveDialogTitle(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Покинути челендж" else "Leave Challenge"

    fun leaveDialogMessage(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Ви впевнені, що хочете покинути цей челендж?" else "Are you sure you want to leave this Challenge?"

    fun cancelLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Скасувати" else "Cancel"

    fun claimRewards(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ЗАБРАТИ НАГОРОДИ" else "CLAIM REWARDS"

    fun rewardsClaimed(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "НАГОРОДИ ОТРИМАНО" else "REWARDS CLAIMED"

    fun restartChallenge(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ПОЧАТИ ЗНОВУ" else "RESTART CHALLENGE"

    fun tryAgain(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "СПРОБУВАТИ ЗНОВУ" else "TRY AGAIN"

    fun objectivesHeader(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ЦІЛІ" else "OBJECTIVES"

    fun rulesHeader(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ПРАВИЛА" else "RULES"

    fun rewardsHeader(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "НАГОРОДИ" else "REWARDS"

    fun activityHeader(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "АКТИВНІСТЬ" else "ACTIVITY"

    fun activeStatLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "АКТИВНІ" else "ACTIVE"

    fun completedStatLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ЗАВЕРШЕНІ" else "COMPLETED"

    fun streakStatLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "СТРІК" else "STREAK"

    fun activeChallengeHomeLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "АКТИВНИЙ ЧЕЛЕНДЖ" else "ACTIVE CHALLENGE"

    fun noActiveChallengesHome(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Немає активних челенджів" else "No active challenges"

    fun exploreChallenges(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Оглянути челенджі" else "Explore Challenges"

    fun viewArrow(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Відкрити →" else "View →"

    fun progressLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Прогрес" else "Progress"

    fun coinsWord(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Монет" else "Coins"

    fun noChallengesFound(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Челенджів не знайдено." else "No challenges found."

    fun tryAnotherFilter(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Спробуйте іншу категорію або пошуковий запит." else "Try another category or search term."

    fun resetFilters(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Скинути фільтри" else "Reset Filters"

    fun emptyMyChallengesTitle(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Ви ще не приєдналися до жодного челенджу." else "You haven't joined any challenges yet."

    fun emptyMyChallengesSubtitle(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Оберіть готовий челендж або створіть власний із синхронізацією з Tasks, Sport, Focus і Wealth." else "Pick a curated challenge or build your own synced with Tasks, Sport, Focus, and Wealth."

    fun emptyCompletedTitle(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Завершених челенджів ще немає." else "No completed challenges yet."

    fun emptyCompletedSubtitle(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Завершіть активні челенджі, щоб отримати XP, монети, титули та значки." else "Finish your active challenges to unlock XP, Coins, Titles, and Badges."

    fun challengeCompletedTitle(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ЧЕЛЕНДЖ ЗАВЕРШЕНО" else "CHALLENGE COMPLETED"

    fun challengeFailedTitle(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Челендж провалено" else "Challenge Failed"

    fun manualCheckIn(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Ручна відмітка:" else "Manual check-in:"

    fun emptyActivityText(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Виконуйте дії в модулях LevelUP (Tasks, Habits, Sport, Focus, Wealth, Streaks), і прогрес автоматично з'явиться тут." else "Complete actions in your linked LevelUP modules (Tasks, Habits, Sport, Focus, Wealth, Streaks) and your challenge activity will appear here automatically."

    fun eventsCount(count: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) pluralizeUk(count, "подія", "події", "подій")
        else if (count == 1) "1 event" else "$count events"

    fun unlockOnCompletion(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "НАГОРОДА ЗА ЗАВЕРШЕННЯ" else "UNLOCK ON COMPLETION"

    fun claimedBadge(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ОТРИМАНО" else "CLAIMED"

    // Create screen labels
    fun basicInfoHeader(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ОСНОВНА ІНФОРМАЦІЯ" else "BASIC INFORMATION"

    fun challengeNameLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Назва челенджу (напр. 30 ДНІВ ДИСЦИПЛІНИ)" else "Challenge Name (e.g. 30 DAY GRIND)"

    fun descriptionLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Опис" else "Description"

    fun iconLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Іконка" else "Icon"

    fun categoryLabelHeader(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Категорія" else "Category"

    fun difficultyLabelHeader(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Складність" else "Difficulty"

    fun durationDatesHeader(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ТРИВАЛІСТЬ ТА ДАТИ" else "DURATION & DATES"

    fun startDateLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Дата початку" else "Start Date"

    fun endDateLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Дата завершення" else "End Date"

    fun addObjectiveLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Додати ціль" else "Add Objective"

    fun createChallengeCta(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "+ СТВОРИТИ ЧЕЛЕНДЖ" else "+ CREATE CHALLENGE"

    fun milestoneNotificationsLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Сповіщення про етапи" else "Milestone Notifications"

    fun milestoneNotificationsSub(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "50%, майже завершено, скоро кінець і завершення" else "50%, Almost Complete, Expiring & Completed"

    fun optionalTitleLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Титул (опц.)" else "Optional Title"

    fun optionalBadgeLabel(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Значок (опц.)" else "Optional Badge"

    // Live detail notes (localized)
    fun thisWeekWorkoutsNote(done: Int, target: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        val check = if (done >= target) " ✓" else ""
        return if (isUk(lang)) {
            "Цього тижня: $done / ${formatWorkouts(target, lang)}$check"
        } else {
            "This week: $done / ${formatWorkouts(target, lang)}$check"
        }
    }

    fun todayReadingMinutesNote(doneMin: Int, targetMin: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        val check = if (doneMin >= targetMin) " ✓" else ""
        return if (isUk(lang)) {
            "Сьогодні: $doneMin / $targetMin хв$check"
        } else {
            "Today: $doneMin / $targetMin min$check"
        }
    }

    fun todayDailyTaskNote(doneCount: Int, targetCount: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        val check = if (doneCount >= targetCount) " ✓" else ""
        return if (isUk(lang)) {
            "Сьогодні: $doneCount / ${formatTasks(targetCount, lang)}$check"
        } else {
            "Today: $doneCount / ${formatTasks(targetCount, lang)}$check"
        }
    }

    fun activeStreakNote(days: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        return if (isUk(lang)) {
            "Поточний стрік: ${formatDays(days, lang)}"
        } else {
            "Active streak: ${formatDays(days, lang)}"
        }
    }

    fun thisWeekLabelShort(done: Int, target: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Тиждень: $done / $target" else "This week: $done / $target"

    // === Winter Arc 11-Rule Localization ===

    fun ruleGroupTitle(group: RuleGroup, lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) group.displayNameUk else group.displayNameEn

    fun localizedRuleTitle(objective: ChallengeObjective, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        if (!isUk(lang)) return objective.title
        return when (objective.sourceMetric) {
            ChallengeSourceMetric.WORKOUT_COMPLETED -> "40 тренувань"
            ChallengeSourceMetric.SLEEP_DURATION -> "Сон 7+ годин"
            ChallengeSourceMetric.READING_DURATION -> "Читання 15 хв щодня"
            ChallengeSourceMetric.CZECH_LEARNING_DURATION -> "Чеська мова 15 хв щодня"
            ChallengeSourceMetric.SOCIAL_MEDIA_LIMITS -> "Ліміти соцмереж"
            ChallengeSourceMetric.DAILY_HABIT_COMPLETION -> "Виконати всі звички"
            ChallengeSourceMetric.WEEKLY_REVIEW_COMPLETED -> "Тижневий огляд"
            ChallengeSourceMetric.NO_SUGAR_COMPLIANCE -> "Без цукру"
            ChallengeSourceMetric.NO_FAST_FOOD_COMPLIANCE -> "Без фаст-фуду"
            ChallengeSourceMetric.NO_NNN_COMPLIANCE -> "No NNN"
            ChallengeSourceMetric.WEEKLY_EXPENSES -> "Тижневий бюджет"
            else -> objective.title
        }
    }

    fun localizedRuleDesc(objective: ChallengeObjective, lang: AppLanguage = LanguageManager.currentLanguage.value): String {
        if (!isUk(lang)) return objective.description
        return when (objective.sourceMetric) {
            ChallengeSourceMetric.WORKOUT_COMPLETED -> "Виконайте 40 тренувань у Sport за 90 днів"
            ChallengeSourceMetric.SLEEP_DURATION -> "Спіть щонайменше 7 годин (420 хв) щодня"
            ChallengeSourceMetric.READING_DURATION -> "Щодня 15+ хв читання у Focus"
            ChallengeSourceMetric.CZECH_LEARNING_DURATION -> "Щодня 15+ хв вивчення чеської (Focus / Навички)"
            ChallengeSourceMetric.SOCIAL_MEDIA_LIMITS -> "TikTok ≤ 30 хв, Instagram ≤ 30 хв, разом ≤ 60 хв/день"
            ChallengeSourceMetric.DAILY_HABIT_COMPLETION -> "100% активних запланованих звичок на день"
            ChallengeSourceMetric.WEEKLY_REVIEW_COMPLETED -> "Структурований підсумок тижня та цілі на наступний"
            ChallengeSourceMetric.NO_SUGAR_COMPLIANCE -> "Без доданого цукру та солодощів (цілі фрукти можна)"
            ChallengeSourceMetric.NO_FAST_FOOD_COMPLIANCE -> "Без фаст-фуду, чіпсів і джанк-фуду (домашня їжа можна)"
            ChallengeSourceMetric.NO_NNN_COMPLIANCE -> "Приватна щоденна відмітка самоконтролю"
            ChallengeSourceMetric.WEEKLY_EXPENSES -> "Витрати у Wealth ≤ 2 000 Kč на тиждень (Пн–Нд)"
            else -> objective.description
        }
    }

    fun noWorkoutsYet(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ЩЕ НЕМАЄ ТРЕНУВАНЬ" else "NO WORKOUTS YET"

    fun noSleepData(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "НЕМАЄ ДАНИХ ПРО СОН" else "NO SLEEP DATA"

    fun noDataBadge(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "НЕМАЄ ДАНИХ" else "NO DATA"

    fun notRecordedBadge(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "НЕ ЗАФІКСОВАНО" else "NOT RECORDED"

    fun noScheduledHabits(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "НЕМАЄ ЗАПЛАНОВАНИХ ЗВИЧОК" else "NO SCHEDULED HABITS"

    fun weeklyReviewPending(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ОГЛЯД ОЧІКУЄ" else "WEEKLY REVIEW PENDING"

    fun withinLimitBadge(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "В МЕЖАХ ЛІМІТУ" else "WITHIN LIMIT"

    fun limitExceededBadge(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ЛІМІТ ПЕРЕВИЩЕНО" else "LIMIT EXCEEDED"

    fun completedWord(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ВИКОНАНО" else "COMPLETED"

    fun violatedWord(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ПОРУШЕНО" else "VIOLATED"

    fun inProgressWord(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "В ПРОЦЕСІ" else "IN PROGRESS"

    fun todayWord(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Сьогодні" else "Today"

    fun minutesShort(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "хв" else "min"

    fun todayMinutesProgress(doneMin: Int, targetMin: Int, lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Сьогодні: $doneMin / $targetMin хв" else "Today: $doneMin / $targetMin min"

    fun winterOverviewTab(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ОГЛЯД" else "OVERVIEW"

    fun winterRulesTab(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ПРАВИЛА" else "RULES"

    fun winterActivityTab(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "АКТИВНІСТЬ" else "ACTIVITY"

    fun calendarProgressTitle(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Календар" else "Calendar"

    fun ruleComplianceTitle(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "Виконання правил" else "Compliance"

    fun weeklyReviewCta(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ЗАПОВНИТИ ТИЖНЕВИЙ ОГЛЯД" else "COMPLETE WEEKLY REVIEW"

    fun viewEditWeeklyReviewCta(lang: AppLanguage = LanguageManager.currentLanguage.value): String =
        if (isUk(lang)) "ПЕРЕГЛЯНУТИ / РЕДАГУВАТИ ОГЛЯД" else "VIEW / EDIT WEEKLY REVIEW"

    fun weeklyReviewQuestions(lang: AppLanguage = LanguageManager.currentLanguage.value): List<String> =
        if (isUk(lang)) listOf(
            "1. Що вдалося найкраще цього тижня?",
            "2. Де були збої і чому?",
            "3. Яке найбільше досягнення тижня?",
            "4. Що варто покращити наступного тижня?",
            "5. Топ-3 цілі на наступний тиждень"
        ) else listOf(
            "1. What went well this week?",
            "2. Where did I fail and why?",
            "3. Best achievement of the week",
            "4. What should be improved next week?",
            "5. Top 3 goals for next week"
        )

    fun activityFilterLabel(filter: WinterArcActivityFilter, lang: AppLanguage = LanguageManager.currentLanguage.value): String = when (filter) {
        WinterArcActivityFilter.ALL -> if (isUk(lang)) "Усі" else "All"
        WinterArcActivityFilter.COMPLETED -> if (isUk(lang)) "Виконані" else "Completed"
        WinterArcActivityFilter.VIOLATIONS -> if (isUk(lang)) "Порушення" else "Violations"
        WinterArcActivityFilter.MANUAL_CHECKINS -> if (isUk(lang)) "Відмітки" else "Check-ins"
        WinterArcActivityFilter.WORKOUTS -> if (isUk(lang)) "Тренування" else "Workouts"
        WinterArcActivityFilter.LEARNING -> if (isUk(lang)) "Навчання" else "Learning"
        WinterArcActivityFilter.FINANCE -> if (isUk(lang)) "Фінанси" else "Finance"
    }
}
