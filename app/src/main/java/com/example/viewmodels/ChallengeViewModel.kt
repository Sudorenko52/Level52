package com.example.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.AppDatabase
import com.example.database.FocusSessionEntity
import com.example.database.MedicalRepository
import com.example.models.*
import com.example.services.SkillManager
import com.example.services.challenges.*
import com.example.utils.PlannerDateHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class ChallengesMainTab(val label: String) {
    DISCOVER("DISCOVER"),
    MY_CHALLENGES("MY CHALLENGES"),
    CREATE("CREATE")
}

enum class MyChallengesFilter(val label: String) {
    ACTIVE("Active"),
    UPCOMING("Upcoming"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    HISTORY("History")
}

data class ChallengeUiState(
    val userChallenges: List<Challenge> = emptyList(),
    val discoverChallenges: List<Challenge> = emptyList(),
    val featuredChallenge: Challenge? = null,
    val primaryActiveChallenge: Challenge? = null,
    val dashboardStats: ChallengeDashboardStats = ChallengeDashboardStats(),
    val selectedChallenge: Challenge? = null,
    val selectedChallengeActivity: List<ChallengeActivityEntry> = emptyList(),
    val activeTab: ChallengesMainTab = ChallengesMainTab.DISCOVER,
    val selectedCategory: ChallengeCategory = ChallengeCategory.ALL,
    val myChallengesFilter: MyChallengesFilter = MyChallengesFilter.ACTIVE,
    val searchQuery: String = "",
    val recentlyCompletedChallenge: Challenge? = null,
    val lastClaimResult: ChallengeClaimResult? = null,
    // Winter Arc state
    val winterArcOverview: WinterArcOverviewStats = WinterArcOverviewStats(),
    val winterArcPeriodRecords: List<ObjectivePeriodRecord> = emptyList(),
    val winterArcManualCheckIns: List<ManualCheckIn> = emptyList(),
    val winterArcWeeklyReviews: List<WeeklyReview> = emptyList(),
    val winterArcWeekPeriods: List<ChallengeWeekPeriod> = emptyList(),
    val socialMediaTodayUsage: SocialMediaDailyUsage = SocialMediaDailyUsage(localDate = PlannerDateHelper.getTodayIso()),
    val selectedActivityFilter: WinterArcActivityFilter = WinterArcActivityFilter.ALL,
    val weeklyReviewDraftStats: WeeklyReviewStatsSnapshot = WeeklyReviewStatsSnapshot()
)

class ChallengeViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val db = AppDatabase.getDatabase(appContext)
    private val engine: ChallengeEngine = ChallengeEngine.getInstance(appContext)
    private val medicalRepository = MedicalRepository(db.medicalDao())

    private val _activeTab = MutableStateFlow(ChallengesMainTab.DISCOVER)
    private val _selectedCategory = MutableStateFlow(ChallengeCategory.ALL)
    private val _myFilter = MutableStateFlow(MyChallengesFilter.ACTIVE)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedChallengeId = MutableStateFlow<String?>(null)
    private val _selectedActivity = MutableStateFlow<List<ChallengeActivityEntry>>(emptyList())
    private val _lastClaimResult = MutableStateFlow<ChallengeClaimResult?>(null)

    private val _winterArcOverview = MutableStateFlow(WinterArcOverviewStats())
    private val _winterArcPeriodRecords = MutableStateFlow<List<ObjectivePeriodRecord>>(emptyList())
    private val _winterArcManualCheckIns = MutableStateFlow<List<ManualCheckIn>>(emptyList())
    private val _winterArcWeeklyReviews = MutableStateFlow<List<WeeklyReview>>(emptyList())
    private val _winterArcWeekPeriods = MutableStateFlow<List<ChallengeWeekPeriod>>(emptyList())
    private val _socialMediaTodayUsage = MutableStateFlow(SocialMediaDailyUsage(localDate = PlannerDateHelper.getTodayIso()))
    private val _selectedActivityFilter = MutableStateFlow(WinterArcActivityFilter.ALL)
    private val _weeklyReviewDraftStats = MutableStateFlow(WeeklyReviewStatsSnapshot())

    private val _uiState = MutableStateFlow(ChallengeUiState())
    val uiState: StateFlow<ChallengeUiState> = _uiState.asStateFlow()

    init {
        engine.startListeningToEventBus()
        recalculateAll()

        viewModelScope.launch {
            val baseFlow = combine(
                engine.repository.allChallengesFlow,
                engine.repository.allEventsFlow,
                _activeTab,
                _selectedCategory,
                _myFilter
            ) { challenges, events, tab, category, myFilter ->
                Tuple5(challenges, events, tab, category, myFilter)
            }

            val filterFlow = combine(
                _searchQuery,
                _selectedChallengeId,
                engine.recentlyCompletedChallenge,
                _selectedActivity,
                _lastClaimResult
            ) { query, selectedId, recentlyCompleted, activity, claimResult ->
                Tuple5(query, selectedId, recentlyCompleted, activity, claimResult)
            }

            val winterFlow1 = combine(
                _winterArcOverview,
                _winterArcPeriodRecords,
                _winterArcManualCheckIns,
                _winterArcWeeklyReviews,
                _winterArcWeekPeriods
            ) { overview, periodRecords, checkIns, reviews, weekPeriods ->
                Tuple5(overview, periodRecords, checkIns, reviews, weekPeriods)
            }

            val winterFlow2 = combine(
                _socialMediaTodayUsage,
                _selectedActivityFilter,
                _weeklyReviewDraftStats
            ) { smUsage, actFilter, wrStats ->
                Triple(smUsage, actFilter, wrStats)
            }

            combine(baseFlow, filterFlow, winterFlow1, winterFlow2) { base, filt, w1, w2 ->
                val (challenges, events, tab, category, myFilter) = base
                val (query, selectedId, recentlyCompleted, activity, claimResult) = filt
                val (overview, periodRecords, checkIns, reviews, weekPeriods) = w1
                val (smUsage, actFilter, wrStats) = w2

                val todayIso = PlannerDateHelper.getTodayIso()
                val templates = ChallengeTemplates.getDiscoverTemplates(todayIso)

                val mergedDiscover = templates.map { tpl ->
                    val existingInstance = challenges.firstOrNull { ch ->
                        ch.templateId == tpl.id && ch.status != ChallengeStatus.CANCELLED
                    }
                    existingInstance?.copy(
                        isFeatured = tpl.isFeatured,
                        coverImage = tpl.coverImage.ifBlank { existingInstance.coverImage }
                    ) ?: tpl
                }

                val featured = mergedDiscover.firstOrNull { it.isFeatured } ?: mergedDiscover.firstOrNull()
                val recommended = mergedDiscover.filter { !it.isFeatured }

                val stats = ChallengeEngine.computeDashboardStats(challenges, events, todayIso)
                val primaryActive = challenges
                    .filter { it.status == ChallengeStatus.ACTIVE }
                    .sortedWith(compareByDescending<Challenge> { it.isFeatured }.thenByDescending { it.updatedAt })
                    .firstOrNull()

                val selectedChallenge = when {
                    selectedId == null -> null
                    else -> challenges.firstOrNull { it.id == selectedId }
                        ?: mergedDiscover.firstOrNull { it.id == selectedId || it.templateId == selectedId }
                }

                ChallengeUiState(
                    userChallenges = challenges,
                    discoverChallenges = recommended,
                    featuredChallenge = featured,
                    primaryActiveChallenge = primaryActive,
                    dashboardStats = stats,
                    selectedChallenge = selectedChallenge,
                    selectedChallengeActivity = activity,
                    activeTab = tab,
                    selectedCategory = category,
                    myChallengesFilter = myFilter,
                    searchQuery = query,
                    recentlyCompletedChallenge = recentlyCompleted,
                    lastClaimResult = claimResult,
                    winterArcOverview = overview,
                    winterArcPeriodRecords = periodRecords,
                    winterArcManualCheckIns = checkIns,
                    winterArcWeeklyReviews = reviews,
                    winterArcWeekPeriods = weekPeriods,
                    socialMediaTodayUsage = smUsage,
                    selectedActivityFilter = actFilter,
                    weeklyReviewDraftStats = wrStats
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun selectTab(tab: ChallengesMainTab) {
        _activeTab.value = tab
    }

    fun selectCategory(category: ChallengeCategory) {
        _selectedCategory.value = category
    }

    fun selectMyFilter(filter: MyChallengesFilter) {
        _myFilter.value = filter
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setActivityFilter(filter: WinterArcActivityFilter) {
        _selectedActivityFilter.value = filter
        _selectedChallengeId.value?.let { id ->
            viewModelScope.launch(Dispatchers.IO) {
                refreshSelectedActivity(id)
            }
        }
    }

    fun recalculateAll() {
        viewModelScope.launch(Dispatchers.IO) {
            engine.recalculateAll()
            _selectedChallengeId.value?.let { id ->
                refreshWinterArcDetails(id)
                refreshSelectedActivity(id)
            }
        }
    }

    fun openChallengeDetail(challengeId: String) {
        _selectedChallengeId.value = challengeId
        viewModelScope.launch(Dispatchers.IO) {
            val recalculated = engine.recalculateChallengeById(challengeId)
            val target = recalculated ?: _uiState.value.selectedChallenge
            if (target != null) {
                _selectedActivity.value = engine.getActivityForChallenge(target, _selectedActivityFilter.value)
                refreshWinterArcForChallenge(target)
            } else {
                _selectedActivity.value = emptyList()
            }
        }
    }

    fun closeChallengeDetail() {
        _selectedChallengeId.value = null
        _selectedActivity.value = emptyList()
    }

    private suspend fun refreshSelectedActivity(challengeId: String) {
        val ch = engine.repository.getChallengeById(challengeId)
            ?: _uiState.value.selectedChallenge
            ?: return
        _selectedActivity.value = engine.getActivityForChallenge(ch, _selectedActivityFilter.value)
    }

    private suspend fun refreshWinterArcDetails(challengeId: String) {
        val ch = engine.repository.getChallengeById(challengeId)
            ?: _uiState.value.selectedChallenge
            ?: return
        refreshWinterArcForChallenge(ch)
    }

    private suspend fun refreshWinterArcForChallenge(challenge: Challenge) {
        val isWinter = challenge.templateId == "tpl_winter_arc" || challenge.objectives.any { it.ruleGroup != null }
        if (!isWinter) return
        val todayIso = PlannerDateHelper.getTodayIso()
        _winterArcWeekPeriods.value = ChallengeTemplates.calculateChallengeWeekPeriods(challenge.startDate, challenge.endDate, todayIso)
        _winterArcPeriodRecords.value = engine.repository.getPeriodRecordsDirect(challenge.id)
        _winterArcManualCheckIns.value = engine.repository.getManualCheckInsDirect(challenge.id)
        _winterArcWeeklyReviews.value = engine.repository.getWeeklyReviewsDirect(challenge.id)
        _socialMediaTodayUsage.value = SocialMediaUsageTracker.getDailyUsage(appContext, engine.repository, todayIso)
        _winterArcOverview.value = engine.computeWinterArcOverview(challenge, todayIso)
    }

    fun joinChallenge(template: Challenge, onJoined: (Challenge) -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            val created = engine.joinTemplate(template)
            _selectedChallengeId.value = created.id
            _selectedActivity.value = engine.getActivityForChallenge(created, _selectedActivityFilter.value)
            refreshWinterArcForChallenge(created)
            launch(Dispatchers.Main) {
                onJoined(created)
            }
        }
    }

    fun createCustomChallenge(
        title: String,
        description: String,
        icon: String,
        category: ChallengeCategory,
        difficulty: ChallengeDifficulty,
        startDateIso: String,
        endDateIso: String,
        objectives: List<ChallengeObjective>,
        rewards: List<ChallengeReward>,
        accentColorHex: Long = category.accentHex,
        notificationsEnabled: Boolean = true,
        onCreated: (Challenge) -> Unit = {}
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val created = engine.createCustomChallenge(
                title = title,
                description = description,
                icon = icon,
                category = category,
                difficulty = difficulty,
                startDateIso = startDateIso,
                endDateIso = endDateIso,
                objectives = objectives,
                rewards = rewards,
                accentColorHex = accentColorHex,
                notificationsEnabled = notificationsEnabled
            )
            _activeTab.value = ChallengesMainTab.MY_CHALLENGES
            _myFilter.value = if (created.status == ChallengeStatus.UPCOMING) MyChallengesFilter.UPCOMING else MyChallengesFilter.ACTIVE
            _selectedChallengeId.value = created.id
            _selectedActivity.value = engine.getActivityForChallenge(created, _selectedActivityFilter.value)
            launch(Dispatchers.Main) {
                onCreated(created)
            }
        }
    }

    fun updateManualProgress(challengeId: String, objectiveId: String, delta: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            engine.updateManualObjectiveProgress(challengeId, objectiveId, delta)
            refreshWinterArcDetails(challengeId)
            refreshSelectedActivity(challengeId)
        }
    }

    // === Winter Arc Interactive Actions (One Source of Truth — writes directly to real module tables) ===

    fun logManualSleep(dateIso: String, hours: Int, minutes: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            medicalRepository.addManualSleepEntry(dateIso = dateIso, hours = hours, minutes = minutes)
            _selectedChallengeId.value?.let { id ->
                engine.recalculateChallengeById(id)
                refreshWinterArcDetails(id)
                refreshSelectedActivity(id)
            }
        }
    }

    fun logManualReadingSession(dateIso: String, minutes: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val safeMin = minutes.coerceAtLeast(1)
            val cal = PlannerDateHelper.parseIsoToCalendar(dateIso)?.apply {
                set(java.util.Calendar.HOUR_OF_DAY, 12)
            }
            val timestamp = cal?.timeInMillis ?: System.currentTimeMillis()
            val sessionId = "focus_manual_read_${System.currentTimeMillis()}"
            db.focusSessionDao().insertFocusSession(
                FocusSessionEntity(
                    id = sessionId,
                    name = "Reading Session",
                    durationMinutes = safeMin,
                    elapsedSeconds = safeMin * 60,
                    createdAt = timestamp,
                    completed = true,
                    category = "Reading"
                )
            )
            ChallengeEventBus.emitFocusSessionCompleted(
                sessionId = sessionId,
                sessionName = "Reading Session",
                minutes = safeMin,
                category = "Reading"
            )
            _selectedChallengeId.value?.let { id ->
                engine.recalculateChallengeById(id)
                refreshWinterArcDetails(id)
                refreshSelectedActivity(id)
            }
        }
    }

    fun logManualCzechSession(dateIso: String, minutes: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val safeMin = minutes.coerceAtLeast(1)
            val cal = PlannerDateHelper.parseIsoToCalendar(dateIso)?.apply {
                set(java.util.Calendar.HOUR_OF_DAY, 12)
            }
            val timestamp = cal?.timeInMillis ?: System.currentTimeMillis()
            val sessionId = "focus_manual_czech_${System.currentTimeMillis()}"
            db.focusSessionDao().insertFocusSession(
                FocusSessionEntity(
                    id = sessionId,
                    name = "Czech Learning",
                    durationMinutes = safeMin,
                    elapsedSeconds = safeMin * 60,
                    createdAt = timestamp,
                    completed = true,
                    category = "Czech Learning"
                )
            )
            SkillManager.getInstance(appContext).trainSkill(
                skillId = "czech_language",
                minutes = safeMin,
                xpEarned = (safeMin * 2).coerceAtLeast(10),
                notes = "Czech Learning: $safeMin min",
                recordId = "focus_$sessionId"
            )
            ChallengeEventBus.emitFocusSessionCompleted(
                sessionId = sessionId,
                sessionName = "Czech Learning",
                minutes = safeMin,
                category = "Czech Learning"
            )
            _selectedChallengeId.value?.let { id ->
                engine.recalculateChallengeById(id)
                refreshWinterArcDetails(id)
                refreshSelectedActivity(id)
            }
        }
    }

    fun logManualSocialMedia(dateIso: String, tiktokMinutes: Int, instagramMinutes: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            engine.repository.saveSocialMediaLog(
                localDate = dateIso,
                tiktokMinutes = tiktokMinutes,
                instagramMinutes = instagramMinutes,
                source = "MANUAL"
            )
            ChallengeEventBus.emitSocialMediaUpdated(dateIso, tiktokMinutes + instagramMinutes)
            _selectedChallengeId.value?.let { id ->
                engine.recalculateChallengeById(id)
                refreshWinterArcDetails(id)
                refreshSelectedActivity(id)
            }
        }
    }

    fun updateSocialMediaLimits(config: SocialMediaLimitsConfig) {
        viewModelScope.launch(Dispatchers.IO) {
            SocialMediaUsageTracker.saveLimits(appContext, config)
            _selectedChallengeId.value?.let { id ->
                engine.recalculateChallengeById(id)
                refreshWinterArcDetails(id)
            }
        }
    }

    fun refreshUsageStats() {
        viewModelScope.launch(Dispatchers.IO) {
            val todayIso = PlannerDateHelper.getTodayIso()
            SocialMediaUsageTracker.syncTodayFromAndroidUsageIfGranted(appContext, engine.repository, todayIso)
            _selectedChallengeId.value?.let { id ->
                engine.recalculateChallengeById(id)
                refreshWinterArcDetails(id)
            }
        }
    }

    fun openUsageAccessSettings(): Boolean = SocialMediaUsageTracker.openUsageAccessSettings(appContext)

    fun submitManualCheckIn(
        challengeId: String,
        objectiveId: String,
        ruleTitle: String,
        localDate: String,
        status: CheckInStatus,
        note: String = "",
        isPrivate: Boolean = false
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            engine.repository.saveManualCheckIn(
                challengeId = challengeId,
                objectiveId = objectiveId,
                ruleTitle = ruleTitle,
                localDate = localDate,
                status = status,
                note = note,
                isPrivate = isPrivate
            )
            ChallengeEventBus.emitManualCheckInUpdated(
                challengeId = challengeId,
                ruleTitle = ruleTitle,
                dateIso = localDate,
                statusLabel = status.name,
                isPrivate = isPrivate
            )
            engine.recalculateChallengeById(challengeId)
            refreshWinterArcDetails(challengeId)
            refreshSelectedActivity(challengeId)
        }
    }

    fun loadWeeklyReviewStats(challenge: Challenge, weekPeriod: ChallengeWeekPeriod) {
        viewModelScope.launch(Dispatchers.IO) {
            _weeklyReviewDraftStats.value = engine.buildWeeklyReviewStats(challenge, weekPeriod)
        }
    }

    fun saveWeeklyReview(
        challenge: Challenge,
        weekPeriod: ChallengeWeekPeriod,
        wentWell: String,
        failedAndWhy: String,
        bestAchievement: String,
        shouldImprove: String,
        nextWeekGoals: List<String>,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val liveStats = engine.buildWeeklyReviewStats(challenge, weekPeriod)
            val existing = engine.repository.getWeeklyReviewForWeek(challenge.id, weekPeriod.weekNumber)
            val review = WeeklyReview(
                id = existing?.id ?: "wr_${challenge.id}_w${weekPeriod.weekNumber}",
                challengeId = challenge.id,
                weekNumber = weekPeriod.weekNumber,
                periodStart = weekPeriod.startDate,
                periodEnd = weekPeriod.endDate,
                wentWell = wentWell.trim(),
                failedAndWhy = failedAndWhy.trim(),
                bestAchievement = bestAchievement.trim(),
                shouldImprove = shouldImprove.trim(),
                nextWeekGoals = (nextWeekGoals + listOf("", "", "")).take(3),
                statsSnapshot = liveStats,
                completedAt = existing?.completedAt?.takeIf { it > 0L } ?: System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            engine.repository.saveWeeklyReview(review)
            ChallengeEventBus.emitWeeklyReviewUpdated(challenge.id, weekPeriod.weekNumber)
            engine.recalculateChallengeById(challenge.id)
            refreshWinterArcDetails(challenge.id)
            refreshSelectedActivity(challenge.id)
            launch(Dispatchers.Main) { onSaved() }
        }
    }

    fun leaveChallenge(challengeId: String, onLeft: () -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            engine.leaveChallenge(challengeId)
            launch(Dispatchers.Main) { onLeft() }
        }
    }

    fun restartChallenge(challengeId: String, onRestarted: (Challenge) -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            val restarted = engine.restartChallenge(challengeId)
            if (restarted != null) {
                _selectedChallengeId.value = restarted.id
                _selectedActivity.value = engine.getActivityForChallenge(restarted, _selectedActivityFilter.value)
                refreshWinterArcForChallenge(restarted)
                launch(Dispatchers.Main) { onRestarted(restarted) }
            }
        }
    }

    fun claimRewards(challengeId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val res = engine.rewardManager.claimRewards(challengeId)
            if (res.success) {
                _lastClaimResult.value = res
                engine.dismissRecentlyCompleted()
            }
        }
    }

    fun toggleNotifications(challengeId: String, enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            engine.toggleNotifications(challengeId, enabled)
        }
    }

    fun dismissRecentlyCompleted() {
        engine.dismissRecentlyCompleted()
    }

    fun dismissClaimResult() {
        _lastClaimResult.value = null
    }

    private data class Tuple5<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)
}
