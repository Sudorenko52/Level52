package com.example.database

import com.example.models.*
import com.example.services.challenges.ChallengeEvent
import com.example.services.challenges.ChallengeEventType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class ChallengeRepository(private val db: AppDatabase) {
    private val challengeDao = db.challengeDao()

    val allChallengesFlow: Flow<List<Challenge>> = challengeDao.getAllChallengesFlow().map { list ->
        list.map { it.toDomain() }
    }

    val allEventsFlow: Flow<List<ChallengeEventEntity>> = challengeDao.getAllEventsFlow()

    suspend fun getAllChallengesDirect(): List<Challenge> {
        return challengeDao.getAllChallengesDirect().map { it.toDomain() }
    }

    suspend fun getChallengeById(id: String): Challenge? {
        return challengeDao.getChallengeById(id)?.toDomain()
    }

    suspend fun saveChallenge(challenge: Challenge) {
        challengeDao.insertChallenge(challenge.toEntity())
    }

    suspend fun updateChallenge(challenge: Challenge) {
        challengeDao.updateChallenge(challenge.toEntity())
    }

    suspend fun deleteChallenge(id: String) {
        challengeDao.deleteChallengeById(id)
    }

    /**
     * Inserts a deduplicated event keyed by [ChallengeEvent.eventId].
     * Returns true if newly recorded, false if already existed (conflict resolution).
     */
    suspend fun recordEventIfNew(event: ChallengeEvent): Boolean {
        val metaObj = JSONObject()
        event.metadata.forEach { (k, v) -> metaObj.put(k, v) }
        val rowId = challengeDao.insertEventIgnoreDuplicate(
            ChallengeEventEntity(
                eventId = event.eventId,
                eventType = event.type.name,
                sourceModule = event.sourceModule.name,
                sourceMetric = event.sourceMetric.name,
                value = event.value,
                unit = event.unit,
                title = event.title,
                subtitle = event.subtitle,
                dateIso = event.dateIso,
                timestamp = event.timestamp,
                referenceId = event.referenceId,
                challengeId = event.challengeId,
                metadataJson = metaObj.toString()
            )
        )
        return rowId != -1L
    }

    suspend fun getAllEventsDirect(): List<ChallengeEventEntity> = challengeDao.getAllEventsDirect()

    suspend fun getEventsForModuleInRange(
        module: ChallengeSourceModule,
        startDate: String,
        endDate: String
    ): List<ChallengeEventEntity> {
        return challengeDao.getEventsForModuleInRange(module.name, startDate, endDate)
    }

    suspend fun deleteEventsByReference(referenceId: String, module: ChallengeSourceModule) {
        challengeDao.deleteEventsByReference(referenceId, module.name)
    }

    private fun ChallengeEntity.toDomain(): Challenge {
        val objectives = parseObjectives(objectivesJson, id)
        val rules = parseRules(rulesJson)
        val rewards = parseRewards(rewardsJson)
        val tags = if (tagsCsv.isBlank()) emptyList() else tagsCsv.split("|").filter { it.isNotBlank() }
        val notified = if (notifiedMilestonesCsv.isBlank()) emptySet() else notifiedMilestonesCsv.split("|").filter { it.isNotBlank() }.toSet()
        return Challenge(
            id = id,
            userId = userId,
            templateId = templateId,
            title = title,
            description = description,
            icon = icon,
            coverImage = coverImage,
            category = ChallengeCategory.fromNameOrDefault(category),
            tags = tags,
            difficulty = ChallengeDifficulty.fromNameOrDefault(difficulty),
            type = ChallengeType.fromNameOrDefault(type),
            startDate = startDate,
            endDate = endDate,
            durationDays = durationDays,
            status = ChallengeStatus.fromNameOrDefault(status),
            objectives = objectives,
            rules = rules,
            rewards = rewards,
            progress = progress,
            accentColorHex = accentColorHex,
            linkedAttribute = linkedAttribute,
            notificationsEnabled = notificationsEnabled,
            createdAt = createdAt,
            updatedAt = updatedAt,
            joinedAt = joinedAt,
            completedAt = completedAt,
            rewardClaimed = rewardClaimed,
            isFeatured = isFeatured,
            isTemplate = false,
            allowRestart = allowRestart,
            notifiedMilestones = notified
        )
    }

    private fun Challenge.toEntity(): ChallengeEntity {
        return ChallengeEntity(
            id = id,
            userId = userId,
            templateId = templateId,
            title = title,
            description = description,
            icon = icon,
            coverImage = coverImage,
            category = category.name,
            tagsCsv = tags.joinToString("|"),
            difficulty = difficulty.name,
            type = type.name,
            startDate = startDate,
            endDate = endDate,
            durationDays = durationDays,
            status = status.name,
            objectivesJson = serializeObjectives(objectives),
            rulesJson = serializeRules(rules),
            rewardsJson = serializeRewards(rewards),
            progress = progress,
            accentColorHex = accentColorHex,
            linkedAttribute = linkedAttribute,
            notificationsEnabled = notificationsEnabled,
            createdAt = createdAt,
            updatedAt = updatedAt,
            joinedAt = joinedAt,
            completedAt = completedAt,
            rewardClaimed = rewardClaimed,
            isFeatured = isFeatured,
            allowRestart = allowRestart,
            notifiedMilestonesCsv = notifiedMilestones.joinToString("|")
        )
    }

    private fun serializeObjectives(list: List<ChallengeObjective>): String {
        val arr = JSONArray()
        list.forEach { o ->
            arr.put(
                JSONObject().apply {
                    put("id", o.id)
                    put("challengeId", o.challengeId)
                    put("title", o.title)
                    put("description", o.description)
                    put("type", o.type.name)
                    put("sourceModule", o.sourceModule.name)
                    put("sourceMetric", o.sourceMetric.name)
                    put("targetValue", o.targetValue)
                    put("currentValue", o.currentValue)
                    put("unit", o.unit)
                    put("frequency", o.frequency)
                    put("weight", o.weight.toDouble())
                    put("completed", o.completed)
                    put("dailyThreshold", o.dailyThreshold)
                    put("currency", o.currency)
                    put("skillId", o.skillId ?: "")
                    put("iconName", o.iconName)
                    put("detailNote", o.detailNote)
                    put("ruleGroup", o.ruleGroup?.name ?: "")
                    put("isPrivate", o.isPrivate)
                    put("dailyStatus", o.dailyStatus.name)
                    put("statusBadgeText", o.statusBadgeText)
                }
            )
        }
        return arr.toString()
    }

    private fun parseObjectives(json: String, challengeId: String): List<ChallengeObjective> {
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                ChallengeObjective(
                    id = o.optString("id", "obj_$i"),
                    challengeId = o.optString("challengeId", challengeId),
                    title = o.optString("title", "Objective"),
                    description = o.optString("description", ""),
                    type = ObjectiveType.fromNameOrDefault(o.optString("type")),
                    sourceModule = ChallengeSourceModule.fromNameOrDefault(o.optString("sourceModule")),
                    sourceMetric = ChallengeSourceMetric.fromNameOrDefault(o.optString("sourceMetric")),
                    targetValue = o.optDouble("targetValue", 1.0),
                    currentValue = o.optDouble("currentValue", 0.0),
                    unit = o.optString("unit", ""),
                    frequency = o.optString("frequency", "TOTAL"),
                    weight = o.optDouble("weight", 1.0).toFloat(),
                    completed = o.optBoolean("completed", false),
                    dailyThreshold = o.optDouble("dailyThreshold", 1.0),
                    currency = o.optString("currency", ""),
                    skillId = o.optString("skillId", "").ifBlank { null },
                    iconName = o.optString("iconName", "target"),
                    detailNote = o.optString("detailNote", ""),
                    ruleGroup = RuleGroup.fromNameOrNull(o.optString("ruleGroup", "")),
                    isPrivate = o.optBoolean("isPrivate", false),
                    dailyStatus = DailyRuleStatus.fromNameOrDefault(o.optString("dailyStatus", "")),
                    statusBadgeText = o.optString("statusBadgeText", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeRules(list: List<ChallengeRule>): String {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("iconName", r.iconName)
                    put("title", r.title)
                    put("description", r.description)
                    put("linkedObjectiveId", r.linkedObjectiveId ?: "")
                    put("progressText", r.progressText)
                    put("isCompleted", r.isCompleted)
                    put("ruleGroup", r.ruleGroup?.name ?: "")
                    put("isPrivate", r.isPrivate)
                    put("dailyStatus", r.dailyStatus.name)
                }
            )
        }
        return arr.toString()
    }

    private fun parseRules(json: String): List<ChallengeRule> {
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val r = arr.getJSONObject(i)
                ChallengeRule(
                    id = r.optString("id", "rule_$i"),
                    iconName = r.optString("iconName", "shield"),
                    title = r.optString("title", ""),
                    description = r.optString("description", ""),
                    linkedObjectiveId = r.optString("linkedObjectiveId", "").ifBlank { null },
                    progressText = r.optString("progressText", ""),
                    isCompleted = r.optBoolean("isCompleted", false),
                    ruleGroup = RuleGroup.fromNameOrNull(r.optString("ruleGroup", "")),
                    isPrivate = r.optBoolean("isPrivate", false),
                    dailyStatus = DailyRuleStatus.fromNameOrDefault(r.optString("dailyStatus", ""))
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeRewards(list: List<ChallengeReward>): String {
        val arr = JSONArray()
        list.forEach { rw ->
            arr.put(
                JSONObject().apply {
                    put("id", rw.id)
                    put("type", rw.type.name)
                    put("value", rw.value)
                    put("label", rw.label)
                    put("claimed", rw.claimed)
                    put("skillId", rw.skillId ?: "")
                }
            )
        }
        return arr.toString()
    }

    private fun parseRewards(json: String): List<ChallengeReward> {
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val rw = arr.getJSONObject(i)
                ChallengeReward(
                    id = rw.optString("id", "rew_$i"),
                    type = ChallengeRewardType.fromNameOrDefault(rw.optString("type")),
                    value = rw.optString("value", "0"),
                    label = rw.optString("label", ""),
                    claimed = rw.optBoolean("claimed", false),
                    skillId = rw.optString("skillId", "").ifBlank { null }
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    // === Winter Arc Period Records, Check-Ins, Weekly Reviews, Social Media & Sport Workouts ===

    private val winterArcDao = db.winterArcDao()

    fun getPeriodRecordsFlow(challengeId: String): Flow<List<ObjectivePeriodRecord>> {
        return winterArcDao.getPeriodRecordsFlow(challengeId).map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun getPeriodRecordsDirect(challengeId: String): List<ObjectivePeriodRecord> {
        return winterArcDao.getPeriodRecordsDirect(challengeId).map { it.toDomain() }
    }

    suspend fun getPeriodRecordsForObjective(challengeId: String, objectiveId: String): List<ObjectivePeriodRecord> {
        return winterArcDao.getPeriodRecordsForObjectiveDirect(challengeId, objectiveId).map { it.toDomain() }
    }

    suspend fun upsertPeriodRecords(records: List<ObjectivePeriodRecord>) {
        if (records.isEmpty()) return
        winterArcDao.upsertPeriodRecords(records.map { it.toEntity() })
    }

    fun getManualCheckInsFlow(challengeId: String): Flow<List<ManualCheckIn>> {
        return winterArcDao.getManualCheckInsFlow(challengeId).map { list -> list.map { it.toDomain() } }
    }

    suspend fun getManualCheckInsDirect(challengeId: String): List<ManualCheckIn> {
        return winterArcDao.getManualCheckInsDirect(challengeId).map { it.toDomain() }
    }

    suspend fun getManualCheckInsForObjective(challengeId: String, objectiveId: String): List<ManualCheckIn> {
        return winterArcDao.getManualCheckInsForObjectiveDirect(challengeId, objectiveId).map { it.toDomain() }
    }

    suspend fun getManualCheckInForDay(challengeId: String, objectiveId: String, localDate: String): ManualCheckIn? {
        return winterArcDao.getManualCheckInForDay(challengeId, objectiveId, localDate)?.toDomain()
    }

    suspend fun saveManualCheckIn(
        challengeId: String,
        objectiveId: String,
        ruleTitle: String,
        localDate: String,
        status: CheckInStatus,
        note: String = "",
        isPrivate: Boolean = false
    ): ManualCheckIn {
        val now = System.currentTimeMillis()
        val existing = winterArcDao.getManualCheckInForDay(challengeId, objectiveId, localDate)?.toDomain()
        val updatedHistory = (existing?.history ?: emptyList()) + CheckInHistoryEntry(
            status = status,
            note = note,
            changedAt = now
        )
        val id = existing?.id ?: "chk_${challengeId}_${objectiveId}_$localDate"
        val domain = ManualCheckIn(
            id = id,
            challengeId = challengeId,
            objectiveId = objectiveId,
            ruleTitle = ruleTitle,
            localDate = localDate,
            status = status,
            note = note,
            isPrivate = isPrivate,
            updatedAt = now,
            history = updatedHistory
        )
        winterArcDao.upsertManualCheckIn(domain.toEntity())
        return domain
    }

    fun getWeeklyReviewsFlow(challengeId: String): Flow<List<WeeklyReview>> {
        return winterArcDao.getWeeklyReviewsFlow(challengeId).map { list -> list.map { it.toDomain() } }
    }

    suspend fun getWeeklyReviewsDirect(challengeId: String): List<WeeklyReview> {
        return winterArcDao.getWeeklyReviewsDirect(challengeId).map { it.toDomain() }
    }

    suspend fun getWeeklyReviewForWeek(challengeId: String, weekNumber: Int): WeeklyReview? {
        return winterArcDao.getWeeklyReviewForWeek(challengeId, weekNumber)?.toDomain()
    }

    suspend fun saveWeeklyReview(review: WeeklyReview): WeeklyReview {
        val now = System.currentTimeMillis()
        val normalized = review.copy(
            id = review.id.ifBlank { "wr_${review.challengeId}_w${review.weekNumber}" },
            completedAt = if (review.completedAt > 0L) review.completedAt else now,
            updatedAt = now
        )
        winterArcDao.upsertWeeklyReview(normalized.toEntity())
        return normalized
    }

    fun getAllSocialMediaLogsFlow(): Flow<List<SocialMediaLogEntity>> = winterArcDao.getAllSocialMediaLogsFlow()

    suspend fun getSocialMediaLogsInRange(startDate: String, endDate: String): List<SocialMediaLogEntity> {
        return winterArcDao.getSocialMediaLogsInRange(startDate, endDate)
    }

    suspend fun getSocialMediaLogsForDay(localDate: String): List<SocialMediaLogEntity> {
        return winterArcDao.getSocialMediaLogsForDay(localDate)
    }

    suspend fun saveSocialMediaLog(
        localDate: String,
        tiktokMinutes: Int,
        instagramMinutes: Int,
        source: String = "MANUAL"
    ) {
        winterArcDao.upsertSocialMediaLog(
            SocialMediaLogEntity(
                id = "sm_${localDate}_$source",
                localDate = localDate,
                tiktokMinutes = tiktokMinutes.coerceAtLeast(0),
                instagramMinutes = instagramMinutes.coerceAtLeast(0),
                source = source,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteSocialMediaLogForDay(localDate: String, source: String = "MANUAL") {
        winterArcDao.deleteSocialMediaLogByDayAndSource(localDate, source)
    }

    fun getAllSportWorkoutsFlow(): Flow<List<SportWorkout>> {
        return winterArcDao.getAllSportWorkoutsFlow().map { list -> list.map { it.toDomain() } }
    }

    suspend fun getAllSportWorkoutsDirect(): List<SportWorkout> {
        return winterArcDao.getAllSportWorkoutsDirect().map { it.toDomain() }
    }

    suspend fun insertSportWorkout(workout: SportWorkout) {
        winterArcDao.insertSportWorkout(
            SportWorkoutEntity(
                id = workout.id,
                title = workout.title,
                durationMinutes = workout.durationMinutes,
                dateIso = workout.dateIso,
                status = workout.status,
                createdAt = workout.createdAt
            )
        )
    }

    suspend fun cancelOrDeleteSportWorkout(id: String, deletePermanently: Boolean = true) {
        if (deletePermanently) {
            winterArcDao.deleteSportWorkoutById(id)
        } else {
            winterArcDao.updateSportWorkoutStatus(id, "CANCELLED")
        }
    }

    private fun ObjectivePeriodRecordEntity.toDomain() = ObjectivePeriodRecord(
        id = id,
        challengeId = challengeId,
        objectiveId = objectiveId,
        periodKey = periodKey,
        periodStart = periodStart,
        periodEnd = periodEnd,
        measuredValue = measuredValue,
        targetValue = targetValue,
        status = DailyRuleStatus.fromNameOrDefault(status),
        detailNote = detailNote,
        updatedAt = updatedAt
    )

    private fun ObjectivePeriodRecord.toEntity() = ObjectivePeriodRecordEntity(
        id = id,
        challengeId = challengeId,
        objectiveId = objectiveId,
        periodKey = periodKey,
        periodStart = periodStart,
        periodEnd = periodEnd,
        measuredValue = measuredValue,
        targetValue = targetValue,
        status = status.name,
        detailNote = detailNote,
        updatedAt = updatedAt
    )

    private fun ManualCheckInEntity.toDomain(): ManualCheckIn {
        val parsedHistory = try {
            val arr = JSONArray(historyJson)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                CheckInHistoryEntry(
                    status = CheckInStatus.fromNameOrDefault(obj.optString("status")),
                    note = obj.optString("note", ""),
                    changedAt = obj.optLong("changedAt", 0L)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
        return ManualCheckIn(
            id = id,
            challengeId = challengeId,
            objectiveId = objectiveId,
            ruleTitle = ruleTitle,
            localDate = localDate,
            status = CheckInStatus.fromNameOrDefault(status),
            note = note,
            isPrivate = isPrivate,
            updatedAt = updatedAt,
            history = parsedHistory
        )
    }

    private fun ManualCheckIn.toEntity(): ManualCheckInEntity {
        val arr = JSONArray()
        history.forEach { h ->
            arr.put(
                JSONObject().apply {
                    put("status", h.status.name)
                    put("note", h.note)
                    put("changedAt", h.changedAt)
                }
            )
        }
        return ManualCheckInEntity(
            id = id,
            challengeId = challengeId,
            objectiveId = objectiveId,
            ruleTitle = ruleTitle,
            localDate = localDate,
            status = status.name,
            note = note,
            isPrivate = isPrivate,
            historyJson = arr.toString(),
            updatedAt = updatedAt
        )
    }

    private fun WeeklyReviewEntity.toDomain(): WeeklyReview {
        val goals = try {
            val arr = JSONArray(nextWeekGoalsJson)
            List(3) { idx -> if (idx < arr.length()) arr.optString(idx, "") else "" }
        } catch (_: Exception) {
            listOf("", "", "")
        }
        val stats = try {
            val obj = JSONObject(statsSnapshotJson)
            WeeklyReviewStatsSnapshot(
                workoutsCount = obj.optInt("workoutsCount", 0),
                tasksCompletedCount = obj.optInt("tasksCompletedCount", 0),
                habitsCompletionPercent = obj.optInt("habitsCompletionPercent", 0),
                totalFocusMinutes = obj.optInt("totalFocusMinutes", 0),
                readingMinutes = obj.optInt("readingMinutes", 0),
                czechMinutes = obj.optInt("czechMinutes", 0),
                wealthExpensesCzk = obj.optDouble("wealthExpensesCzk", 0.0),
                winterArcCompliancePercent = obj.optDouble("winterArcCompliancePercent", 0.0).toFloat(),
                sleepTargetDays = obj.optInt("sleepTargetDays", 0),
                socialMediaWithinLimitDays = obj.optInt("socialMediaWithinLimitDays", 0)
            )
        } catch (_: Exception) {
            WeeklyReviewStatsSnapshot()
        }
        return WeeklyReview(
            id = id,
            challengeId = challengeId,
            weekNumber = weekNumber,
            periodStart = periodStart,
            periodEnd = periodEnd,
            wentWell = wentWell,
            failedAndWhy = failedAndWhy,
            bestAchievement = bestAchievement,
            shouldImprove = shouldImprove,
            nextWeekGoals = goals,
            statsSnapshot = stats,
            completedAt = completedAt,
            updatedAt = updatedAt
        )
    }

    private fun WeeklyReview.toEntity(): WeeklyReviewEntity {
        val goalsArr = JSONArray().apply { nextWeekGoals.forEach { put(it) } }
        val statsObj = JSONObject().apply {
            put("workoutsCount", statsSnapshot.workoutsCount)
            put("tasksCompletedCount", statsSnapshot.tasksCompletedCount)
            put("habitsCompletionPercent", statsSnapshot.habitsCompletionPercent)
            put("totalFocusMinutes", statsSnapshot.totalFocusMinutes)
            put("readingMinutes", statsSnapshot.readingMinutes)
            put("czechMinutes", statsSnapshot.czechMinutes)
            put("wealthExpensesCzk", statsSnapshot.wealthExpensesCzk)
            put("winterArcCompliancePercent", statsSnapshot.winterArcCompliancePercent.toDouble())
            put("sleepTargetDays", statsSnapshot.sleepTargetDays)
            put("socialMediaWithinLimitDays", statsSnapshot.socialMediaWithinLimitDays)
        }
        return WeeklyReviewEntity(
            id = id,
            challengeId = challengeId,
            weekNumber = weekNumber,
            periodStart = periodStart,
            periodEnd = periodEnd,
            wentWell = wentWell,
            failedAndWhy = failedAndWhy,
            bestAchievement = bestAchievement,
            shouldImprove = shouldImprove,
            nextWeekGoalsJson = goalsArr.toString(),
            statsSnapshotJson = statsObj.toString(),
            completedAt = completedAt,
            updatedAt = updatedAt
        )
    }

    private fun SportWorkoutEntity.toDomain() = SportWorkout(
        id = id,
        title = title,
        durationMinutes = durationMinutes,
        dateIso = dateIso,
        status = status,
        createdAt = createdAt
    )
}
