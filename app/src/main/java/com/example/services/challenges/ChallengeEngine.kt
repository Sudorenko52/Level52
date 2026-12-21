package com.example.services.challenges

import android.content.Context
import com.example.database.AppDatabase
import com.example.database.ChallengeEventEntity
import com.example.database.ChallengeRepository
import com.example.database.NotificationEntity
import com.example.models.*
import com.example.utils.PlannerDateHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Core Challenge Engine:
 * - Listens to [ChallengeEventBus] and selectively recalculates only affected challenges
 * - Recalculates progress live from source modules via [ObjectiveResolver]
 * - Computes local-date status (UPCOMING / ACTIVE / COMPLETED / FAILED / CANCELLED)
 * - Calculates equal or weighted objective progress
 * - Manages Join, Leave, Restart, Create, Manual Progress, Notifications, and History
 */
class ChallengeEngine(
    private val context: Context,
    private val db: AppDatabase = AppDatabase.getDatabase(context),
    val repository: ChallengeRepository = ChallengeRepository(db),
    val objectiveResolver: ObjectiveResolver = ObjectiveResolver(context, db, repository),
    val winterArcEvaluator: WinterArcEvaluator = WinterArcEvaluator(context, db, repository),
    val rewardManager: ChallengeRewardManager = ChallengeRewardManager(context, db, repository)
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _recentlyCompletedChallenge = MutableStateFlow<Challenge?>(null)
    val recentlyCompletedChallenge: StateFlow<Challenge?> = _recentlyCompletedChallenge.asStateFlow()

    @Volatile
    private var busStarted = false

    fun startListeningToEventBus() {
        if (busStarted) return
        synchronized(this) {
            if (busStarted) return
            busStarted = true
            scope.launch {
                ChallengeEventBus.events.collect { event ->
                    processEvent(event)
                }
            }
        }
    }

    fun dismissRecentlyCompleted() {
        _recentlyCompletedChallenge.value = null
    }

    /**
     * Processes a single module event:
     * 1. Deduplicates by eventId in Room (Section 55)
     * 2. Selectively recalculates ONLY challenges listening to this sourceModule / sourceMetric (Section 58)
     */
    suspend fun processEvent(
        event: ChallengeEvent,
        todayIso: String = PlannerDateHelper.getTodayIso()
    ): List<Challenge> {
        // Persist event with unique eventId deduplication
        if (event.type != ChallengeEventType.TASK_UPDATED && event.type != ChallengeEventType.WEALTH_CHANGED) {
            repository.recordEventIfNew(event)
        } else {
            // Still store update/recalculation trigger metadata without blocking recalculation
            repository.recordEventIfNew(event)
        }

        val allChallenges = repository.getAllChallengesDirect()
        val affected = allChallenges.filter { challenge ->
            if (challenge.status == ChallengeStatus.CANCELLED || challenge.status == ChallengeStatus.FAILED) {
                return@filter false
            }
            if (challenge.status == ChallengeStatus.COMPLETED && challenge.rewardClaimed) {
                return@filter false
            }
            if (event.challengeId != null && challenge.id != event.challengeId) {
                return@filter false
            }
            challenge.objectives.any { obj ->
                obj.sourceModule == event.sourceModule ||
                    obj.sourceMetric == event.sourceMetric
            }
        }

        val updatedList = mutableListOf<Challenge>()
        for (challenge in affected) {
            val recalculated = recalculateChallengeInternal(challenge, todayIso)
            updatedList.add(recalculated)
        }
        return updatedList
    }

    /**
     * Recalculates every non-cancelled user challenge against live source module data.
     */
    suspend fun recalculateAll(todayIso: String = PlannerDateHelper.getTodayIso()): List<Challenge> {
        val all = repository.getAllChallengesDirect()
        return all.map { challenge ->
            if (challenge.status == ChallengeStatus.CANCELLED) {
                challenge
            } else {
                recalculateChallengeInternal(challenge, todayIso)
            }
        }
    }

    suspend fun recalculateChallengeById(
        challengeId: String,
        todayIso: String = PlannerDateHelper.getTodayIso()
    ): Challenge? {
        val existing = repository.getChallengeById(challengeId) ?: return null
        if (existing.status == ChallengeStatus.CANCELLED) return existing
        return recalculateChallengeInternal(existing, todayIso)
    }

    private suspend fun recalculateChallengeInternal(
        rawChallenge: Challenge,
        todayIso: String
    ): Challenge {
        val challenge = if (rawChallenge.templateId == "tpl_winter_arc" && rawChallenge.objectives.size < 11) {
            val freshTpl = ChallengeTemplates.getDiscoverTemplates(todayIso).firstOrNull { it.id == "tpl_winter_arc" }
            if (freshTpl != null) {
                rawChallenge.copy(
                    description = freshTpl.description,
                    tags = freshTpl.tags,
                    objectives = freshTpl.objectives.map { it.copy(challengeId = rawChallenge.id) },
                    rules = freshTpl.rules,
                    rewards = freshTpl.rewards
                )
            } else rawChallenge
        } else {
            rawChallenge
        }
        // Keep historical record immutable once already completed & claimed, or already failed/cancelled
        if (challenge.status == ChallengeStatus.CANCELLED) return challenge
        if (challenge.status == ChallengeStatus.COMPLETED && challenge.rewardClaimed) return challenge

        val allPeriodRecords = mutableListOf<ObjectivePeriodRecord>()
        val resolvedObjectives = challenge.objectives.map { obj ->
            val resolved = objectiveResolver.resolveObjective(challenge, obj, todayIso)
            allPeriodRecords.addAll(resolved.periodRecords)
            obj.copy(
                currentValue = resolved.currentValue,
                completed = resolved.completed,
                detailNote = resolved.detailNote,
                dailyStatus = resolved.dailyStatus,
                statusBadgeText = resolved.statusBadgeText
            )
        }
        if (allPeriodRecords.isNotEmpty()) {
            repository.upsertPeriodRecords(allPeriodRecords)
        }

        val progress = calculateOverallProgress(resolvedObjectives)
        val allCompleted = resolvedObjectives.isNotEmpty() && resolvedObjectives.all { it.completed }
        val newStatus = computeStatus(
            currentStatus = challenge.status,
            startDate = challenge.startDate,
            endDate = challenge.endDate,
            allObjectivesCompleted = allCompleted,
            todayIso = todayIso,
            rewardClaimed = challenge.rewardClaimed
        )

        val updatedRules = challenge.rules.map { rule ->
            val linkedObj = resolvedObjectives.firstOrNull { it.id == rule.linkedObjectiveId }
            if (linkedObj != null) {
                rule.copy(
                    progressText = linkedObj.statusBadgeText.ifBlank { linkedObj.formattedProgress() },
                    isCompleted = linkedObj.completed,
                    dailyStatus = linkedObj.dailyStatus
                )
            } else {
                rule.copy(isCompleted = allCompleted)
            }
        }

        val justCompleted = newStatus == ChallengeStatus.COMPLETED && challenge.status != ChallengeStatus.COMPLETED
        val notifiedMilestones = challenge.notifiedMilestones.toMutableSet()

        if (challenge.notificationsEnabled) {
            emitOptionalMilestones(
                challenge = challenge,
                newStatus = newStatus,
                progress = progress,
                objectives = resolvedObjectives,
                todayIso = todayIso,
                notifiedMilestones = notifiedMilestones
            )
        }

        val updated = challenge.copy(
            objectives = resolvedObjectives,
            rules = updatedRules,
            progress = progress,
            status = newStatus,
            completedAt = if (justCompleted) System.currentTimeMillis() else challenge.completedAt,
            updatedAt = System.currentTimeMillis(),
            notifiedMilestones = notifiedMilestones
        )

        repository.updateChallenge(updated)

        if (justCompleted && !updated.rewardClaimed) {
            _recentlyCompletedChallenge.value = updated
        }

        return updated
    }

    /**
     * Joins a Discover template (creates an active or upcoming user Challenge instance
     * with exact local ISO start/end dates and triggers initial recalculation).
     */
    suspend fun joinTemplate(
        template: Challenge,
        startDateIso: String? = null,
        todayIso: String = PlannerDateHelper.getTodayIso()
    ): Challenge {
        val now = System.currentTimeMillis()
        val effectiveStart = when {
            !startDateIso.isNullOrBlank() -> startDateIso
            template.type == ChallengeType.SEASONAL -> template.startDate
            else -> todayIso
        }
        val effectiveEnd = when {
            !startDateIso.isNullOrBlank() -> PlannerDateHelper.addDays(effectiveStart, (template.durationDays - 1).coerceAtLeast(0))
            template.type == ChallengeType.SEASONAL -> template.endDate
            else -> PlannerDateHelper.addDays(effectiveStart, (template.durationDays - 1).coerceAtLeast(0))
        }
        val instanceId = "ch_${UUID.randomUUID()}"
        val initialStatus = if (todayIso < effectiveStart) ChallengeStatus.UPCOMING else ChallengeStatus.ACTIVE

        val instance = template.copy(
            id = instanceId,
            templateId = template.templateId ?: template.id,
            startDate = effectiveStart,
            endDate = effectiveEnd,
            status = initialStatus,
            objectives = template.objectives.map {
                it.copy(
                    challengeId = instanceId,
                    currentValue = 0.0,
                    completed = false,
                    dailyStatus = DailyRuleStatus.NOT_RECORDED,
                    statusBadgeText = ""
                )
            },
            rewards = template.rewards.map { it.copy(claimed = false) },
            progress = 0f,
            createdAt = now,
            updatedAt = now,
            joinedAt = now,
            completedAt = null,
            rewardClaimed = false,
            isTemplate = false,
            notifiedMilestones = emptySet()
        )
        repository.saveChallenge(instance)

        if (instance.notificationsEnabled && initialStatus == ChallengeStatus.ACTIVE) {
            postNotification(
                title = "Challenge Started",
                message = "${instance.title} has started.",
                targetId = instance.id
            )
            repository.updateChallenge(instance.copy(notifiedMilestones = setOf("STARTED")))
        }

        return recalculateChallengeInternal(
            instance.copy(notifiedMilestones = if (initialStatus == ChallengeStatus.ACTIVE) setOf("STARTED") else emptySet()),
            todayIso
        )
    }

    /**
     * Creates a user-authored Custom Challenge and immediately joins it.
     */
    suspend fun createCustomChallenge(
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
        todayIso: String = PlannerDateHelper.getTodayIso()
    ): Challenge {
        val now = System.currentTimeMillis()
        val id = "ch_custom_${UUID.randomUUID()}"
        val safeStart = PlannerDateHelper.normalizeTaskDateForStorage(startDateIso, todayIso)
        val safeEnd = PlannerDateHelper.normalizeTaskDateForStorage(endDateIso, todayIso)
        val duration = daysBetweenInclusive(safeStart, safeEnd).coerceAtLeast(1)
        val initialStatus = if (todayIso < safeStart) ChallengeStatus.UPCOMING else ChallengeStatus.ACTIVE

        val boundObjectives = objectives.map { it.copy(challengeId = id) }
        val generatedRules = boundObjectives.mapIndexed { idx, obj ->
            ChallengeRule(
                id = "rule_${id}_$idx",
                iconName = obj.iconName,
                title = obj.title,
                description = obj.description.ifBlank { "Tracked via ${obj.sourceModule.displayName}" },
                linkedObjectiveId = obj.id
            )
        }

        val challenge = Challenge(
            id = id,
            title = title.trim(),
            description = description.trim(),
            icon = icon,
            category = category,
            tags = listOf(category.displayName, "Custom"),
            difficulty = difficulty,
            type = ChallengeType.CUSTOM,
            startDate = safeStart,
            endDate = safeEnd,
            durationDays = duration,
            status = initialStatus,
            objectives = boundObjectives,
            rules = generatedRules,
            rewards = rewards,
            progress = 0f,
            accentColorHex = accentColorHex,
            notificationsEnabled = notificationsEnabled,
            createdAt = now,
            updatedAt = now,
            joinedAt = now,
            isTemplate = false,
            allowRestart = true
        )
        repository.saveChallenge(challenge)
        return recalculateChallengeInternal(challenge, todayIso)
    }

    /**
     * Updates a MANUAL objective's progress (Section 23 — allowed only for MANUAL sourceModule).
     */
    suspend fun updateManualObjectiveProgress(
        challengeId: String,
        objectiveId: String,
        delta: Double,
        todayIso: String = PlannerDateHelper.getTodayIso()
    ): Challenge? {
        val existing = repository.getChallengeById(challengeId) ?: return null
        val targetObj = existing.objectives.firstOrNull { it.id == objectiveId } ?: return existing
        if (targetObj.sourceModule != ChallengeSourceModule.MANUAL) return existing

        val newVal = (targetObj.currentValue + delta).coerceAtLeast(0.0)
        val updatedObjectives = existing.objectives.map {
            if (it.id == objectiveId) it.copy(currentValue = newVal) else it
        }
        val preSaved = existing.copy(objectives = updatedObjectives, updatedAt = System.currentTimeMillis())
        repository.updateChallenge(preSaved)

        repository.recordEventIfNew(
            ChallengeEvent(
                eventId = "manual_${challengeId}_${objectiveId}_${System.currentTimeMillis()}",
                type = ChallengeEventType.MANUAL_UPDATED,
                sourceModule = ChallengeSourceModule.MANUAL,
                sourceMetric = ChallengeSourceMetric.MANUAL_PROGRESS,
                value = delta,
                unit = targetObj.unit,
                title = targetObj.title,
                subtitle = if (delta >= 0) "+${formatDelta(delta)} ${targetObj.unit}" else "${formatDelta(delta)} ${targetObj.unit}",
                dateIso = todayIso,
                challengeId = challengeId
            )
        )

        return recalculateChallengeInternal(preSaved, todayIso)
    }

    /**
     * Leaves an active/upcoming challenge (marks status = CANCELLED, preserves history).
     */
    suspend fun leaveChallenge(challengeId: String): Challenge? {
        val existing = repository.getChallengeById(challengeId) ?: return null
        val cancelled = existing.copy(
            status = ChallengeStatus.CANCELLED,
            updatedAt = System.currentTimeMillis()
        )
        repository.updateChallenge(cancelled)
        return cancelled
    }

    /**
     * Restarts / Try Again by creating a brand new Challenge instance while keeping
     * the historical Completed / Failed / Cancelled record intact (Sections 62 & 64).
     */
    suspend fun restartChallenge(
        oldChallengeId: String,
        todayIso: String = PlannerDateHelper.getTodayIso()
    ): Challenge? {
        val old = repository.getChallengeById(oldChallengeId) ?: return null
        if (!old.allowRestart) return null
        return joinTemplate(
            template = old.copy(type = if (old.type == ChallengeType.SEASONAL) ChallengeType.STANDARD else old.type),
            startDateIso = todayIso,
            todayIso = todayIso
        )
    }

    suspend fun toggleNotifications(challengeId: String, enabled: Boolean): Challenge? {
        val existing = repository.getChallengeById(challengeId) ?: return null
        val updated = existing.copy(notificationsEnabled = enabled, updatedAt = System.currentTimeMillis())
        repository.updateChallenge(updated)
        return updated
    }

    /**
     * Builds the Activity Feed for a specific challenge strictly from existing module events
     * that match its objectives and date window. Private objectives (No NNN) are strictly
     * excluded from notifications and external summaries.
     */
    suspend fun getActivityForChallenge(
        challenge: Challenge,
        filter: WinterArcActivityFilter = WinterArcActivityFilter.ALL
    ): List<ChallengeActivityEntry> {
        val listeningModules = challenge.objectives.map { it.sourceModule.name }.toSet()
        val privateCheckIns = repository.getManualCheckInsDirect(challenge.id)
            .filter { it.localDate in challenge.startDate..challenge.endDate && !it.isPrivate }

        val events = repository.getAllEventsDirect().filter { ev ->
            val inWindow = ev.dateIso in challenge.startDate..challenge.endDate
            val matchesChallenge = ev.challengeId == null || ev.challengeId == challenge.id
            val isNoNnnLeak = ev.title.contains("NNN", ignoreCase = true) ||
                ev.subtitle.contains("NNN", ignoreCase = true) ||
                ev.title == "Private Daily Check-In"
            inWindow && matchesChallenge && listeningModules.contains(ev.sourceModule) && !isNoNnnLeak
        }

        val eventEntries = events.map { ev ->
            val mod = ChallengeSourceModule.fromNameOrDefault(ev.sourceModule)
            val met = ChallengeSourceMetric.fromNameOrDefault(ev.sourceMetric)
            val deltaLabel = when {
                ev.value <= 0.0 -> "Updated"
                ev.unit.isNotBlank() -> "+${formatDelta(ev.value)} ${ev.unit}"
                else -> "+${formatDelta(ev.value)} progress"
            }
            ChallengeActivityEntry(
                id = ev.eventId,
                eventId = ev.eventId,
                challengeId = challenge.id,
                title = ev.title.ifBlank { met.displayName },
                subtitle = ev.subtitle.ifBlank { mod.displayName },
                deltaText = deltaLabel,
                dateIso = ev.dateIso,
                timestamp = ev.timestamp,
                sourceModule = mod,
                sourceMetric = met
            )
        }

        val checkInEntries = privateCheckIns.map { ci ->
            ChallengeActivityEntry(
                id = ci.id,
                eventId = ci.id,
                challengeId = challenge.id,
                title = ci.ruleTitle,
                subtitle = ci.note.ifBlank { ci.status.name },
                deltaText = ci.status.name,
                dateIso = ci.localDate,
                timestamp = ci.updatedAt,
                sourceModule = ChallengeSourceModule.MANUAL,
                sourceMetric = ChallengeSourceMetric.MANUAL_PROGRESS
            )
        }

        val combined = (eventEntries + checkInEntries)
            .distinctBy { it.id }
            .sortedByDescending { it.timestamp }

        return when (filter) {
            WinterArcActivityFilter.ALL -> combined
            WinterArcActivityFilter.COMPLETED -> combined.filter {
                !it.deltaText.contains("VIOLATED", ignoreCase = true)
            }
            WinterArcActivityFilter.VIOLATIONS -> combined.filter {
                it.deltaText.contains("VIOLATED", ignoreCase = true) ||
                    it.deltaText.contains("EXCEEDED", ignoreCase = true)
            }
            WinterArcActivityFilter.MANUAL_CHECKINS -> checkInEntries.sortedByDescending { it.timestamp }
            WinterArcActivityFilter.WORKOUTS -> combined.filter { it.sourceModule == ChallengeSourceModule.SPORT }
            WinterArcActivityFilter.LEARNING -> combined.filter {
                it.sourceModule == ChallengeSourceModule.FOCUS || it.sourceModule == ChallengeSourceModule.SKILLS
            }
            WinterArcActivityFilter.FINANCE -> combined.filter { it.sourceModule == ChallengeSourceModule.WEALTH }
        }.take(40)
    }

    suspend fun computeWinterArcOverview(
        challenge: Challenge,
        todayIso: String = PlannerDateHelper.getTodayIso()
    ): WinterArcOverviewStats {
        return winterArcEvaluator.computeOverviewStats(challenge, todayIso)
    }

    suspend fun buildWeeklyReviewStats(
        challenge: Challenge,
        weekPeriod: ChallengeWeekPeriod
    ): WeeklyReviewStatsSnapshot {
        return winterArcEvaluator.computeWeeklyStatsSnapshot(challenge, weekPeriod)
    }

    private suspend fun emitOptionalMilestones(
        challenge: Challenge,
        newStatus: ChallengeStatus,
        progress: Float,
        objectives: List<ChallengeObjective>,
        todayIso: String,
        notifiedMilestones: MutableSet<String>
    ) {
        if (newStatus == ChallengeStatus.ACTIVE && !notifiedMilestones.contains("STARTED")) {
            postNotification("Challenge Started", "${challenge.title} has started.", challenge.id)
            notifiedMilestones.add("STARTED")
        }
        if (newStatus == ChallengeStatus.ACTIVE && progress >= 0.5f && !notifiedMilestones.contains("HALF")) {
            postNotification("Challenge Milestone", "${challenge.title}: 50% completed.", challenge.id)
            notifiedMilestones.add("HALF")
        }
        if (newStatus == ChallengeStatus.ACTIVE && progress >= 0.85f && !notifiedMilestones.contains("ALMOST")) {
            // Strict privacy guard: NEVER mention isPrivate (e.g. No NNN) in notifications
            val remainingObj = objectives.firstOrNull { !it.completed && !it.isPrivate }
            val msg = if (remainingObj != null) {
                val left = (remainingObj.targetValue - remainingObj.currentValue).coerceAtLeast(1.0)
                "You're ${formatDelta(left)} ${remainingObj.unit.ifBlank { "steps" }} away from completing ${challenge.title}."
            } else {
                "Almost there on ${challenge.title}!"
            }
            postNotification("Almost Complete", msg, challenge.id)
            notifiedMilestones.add("ALMOST")
        }
        if (newStatus == ChallengeStatus.COMPLETED && !notifiedMilestones.contains("COMPLETED")) {
            postNotification("Challenge Completed", "${challenge.title} completed! Claim your rewards.", challenge.id)
            notifiedMilestones.add("COMPLETED")
        }
        val remainingDays = remainingDaysInclusive(todayIso, challenge.endDate)
        if (newStatus == ChallengeStatus.ACTIVE && remainingDays in 1..3 && !notifiedMilestones.contains("EXPIRING")) {
            postNotification("Challenge Expiring", "${challenge.title}: $remainingDays days remaining.", challenge.id)
            notifiedMilestones.add("EXPIRING")
        }
    }

    private suspend fun postNotification(title: String, message: String, targetId: String) {
        try {
            db.notificationDao().insertNotification(
                NotificationEntity(
                    id = "ch_notif_${UUID.randomUUID()}",
                    title = title,
                    message = message,
                    type = "Challenge",
                    targetId = targetId,
                    createdAt = System.currentTimeMillis(),
                    isRead = false
                )
            )
        } catch (_: Exception) {
        }
    }

    private fun formatDelta(v: Double): String {
        return if (v % 1.0 == 0.0) v.toLong().toString() else String.format(java.util.Locale.US, "%.1f", v)
    }

    companion object {
        @Volatile
        private var INSTANCE: ChallengeEngine? = null

        fun getInstance(context: Context): ChallengeEngine {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ChallengeEngine(context.applicationContext).also {
                    it.startListeningToEventBus()
                    INSTANCE = it
                }
            }
        }

        /**
         * Pure weighted/equal progress calculation (Section 26).
         */
        fun calculateOverallProgress(objectives: List<ChallengeObjective>): Float {
            if (objectives.isEmpty()) return 0f
            if (objectives.size == 1) return objectives.first().progressRatio
            val totalWeight = objectives.sumOf { it.weight.toDouble().coerceAtLeast(0.0) }
            if (totalWeight <= 0.0) {
                return (objectives.sumOf { it.progressRatio.toDouble() } / objectives.size).toFloat().coerceIn(0f, 1f)
            }
            val weightedSum = objectives.sumOf { it.progressRatio.toDouble() * it.weight.toDouble().coerceAtLeast(0.0) }
            return (weightedSum / totalWeight).toFloat().coerceIn(0f, 1f)
        }

        /**
         * Pure status calculation based on local device date (Section 25).
         */
        fun computeStatus(
            currentStatus: ChallengeStatus,
            startDate: String,
            endDate: String,
            allObjectivesCompleted: Boolean,
            todayIso: String = PlannerDateHelper.getTodayIso(),
            rewardClaimed: Boolean = false
        ): ChallengeStatus {
            if (currentStatus == ChallengeStatus.CANCELLED) return ChallengeStatus.CANCELLED
            if ((currentStatus == ChallengeStatus.COMPLETED && rewardClaimed) || allObjectivesCompleted) return ChallengeStatus.COMPLETED
            return when {
                todayIso < startDate -> ChallengeStatus.UPCOMING
                todayIso > endDate -> ChallengeStatus.FAILED
                else -> ChallengeStatus.ACTIVE
            }
        }

        fun daysBetweenInclusive(startIso: String, endIso: String): Int {
            val s = PlannerDateHelper.parseIsoToCalendar(startIso) ?: return 1
            val e = PlannerDateHelper.parseIsoToCalendar(endIso) ?: return 1
            val diffMs = e.timeInMillis - s.timeInMillis
            val days = TimeUnit.MILLISECONDS.toDays(diffMs).toInt() + 1
            return days.coerceAtLeast(1)
        }

        fun currentDayNumber(startIso: String, endIso: String, todayIso: String = PlannerDateHelper.getTodayIso()): Int {
            val total = daysBetweenInclusive(startIso, endIso)
            if (todayIso < startIso) return 0
            if (todayIso > endIso) return total
            return daysBetweenInclusive(startIso, todayIso).coerceIn(1, total)
        }

        /**
         * Calendar progress ratio: currentDay / totalDays (e.g., 1 / 90 = 0.01111 -> 1.1%).
         * Kept strictly distinct from Objective completion progress.
         */
        fun calendarProgress(startIso: String, endIso: String, todayIso: String = PlannerDateHelper.getTodayIso()): Float {
            val total = daysBetweenInclusive(startIso, endIso)
            if (total <= 0) return 0f
            val day = currentDayNumber(startIso, endIso, todayIso)
            return (day.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }

        /**
         * Number of weekly periods spanned by a Challenge (e.g., 90 days -> 13 weeks).
         */
        fun weeksInChallenge(startIso: String, endIso: String): Int {
            val totalDays = daysBetweenInclusive(startIso, endIso)
            return ((totalDays + 6) / 7).coerceAtLeast(1)
        }

        /**
         * 0-based weekly period index relative to challenge startDate (Week 0 = days 0..6, Week 1 = days 7..13, ...).
         */
        fun challengeWeekIndex(startIso: String, dateIso: String): Int {
            if (dateIso < startIso) return 0
            val dayOffset = (daysBetweenInclusive(startIso, dateIso) - 1).coerceAtLeast(0)
            return dayOffset / 7
        }

        fun remainingDaysInclusive(todayIso: String, endIso: String): Int {
            if (todayIso > endIso) return 0
            val t = PlannerDateHelper.parseIsoToCalendar(todayIso) ?: return 0
            val e = PlannerDateHelper.parseIsoToCalendar(endIso) ?: return 0
            val diffDays = TimeUnit.MILLISECONDS.toDays(e.timeInMillis - t.timeInMillis).toInt()
            return diffDays.coerceAtLeast(0)
        }

        fun computeDashboardStats(
            userChallenges: List<Challenge>,
            events: List<ChallengeEventEntity>,
            todayIso: String = PlannerDateHelper.getTodayIso()
        ): ChallengeDashboardStats {
            val activeCount = userChallenges.count { it.status == ChallengeStatus.ACTIVE }
            val completedCount = userChallenges.count { it.status == ChallengeStatus.COMPLETED }

            // Compute current challenge streak from consecutive local dates with challenge-relevant events
            val activeEventDates = events.map { it.dateIso }.distinct().toSet()
            var streak = 0
            var cursor = todayIso
            if (!activeEventDates.contains(cursor)) {
                cursor = PlannerDateHelper.addDays(todayIso, -1)
            }
            while (activeEventDates.contains(cursor)) {
                streak++
                cursor = PlannerDateHelper.addDays(cursor, -1)
            }
            // Fallback to days elapsed in longest active challenge if joined today with progress
            if (streak == 0 && activeCount > 0) {
                val hasActiveProgress = userChallenges.any { it.status == ChallengeStatus.ACTIVE && it.progress > 0f }
                if (hasActiveProgress) streak = 1
            }

            return ChallengeDashboardStats(
                activeCount = activeCount,
                totalCompletedCount = completedCount,
                currentChallengeStreakDays = streak
            )
        }
    }
}
