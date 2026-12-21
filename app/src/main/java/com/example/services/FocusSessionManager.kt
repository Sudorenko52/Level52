package com.example.services

import android.content.Context
import android.content.SharedPreferences
import com.example.database.AppDatabase
import com.example.database.FocusSessionEntity
import com.example.database.ActivityLogEntity
import com.example.database.UserRepository
import com.example.ActivityLogType
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class FocusSessionManager private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val db = AppDatabase.getDatabase(appContext)
    private val userRepository = UserRepository(db)
    private val prefs: SharedPreferences = appContext.getSharedPreferences("focus_session_prefs", Context.MODE_PRIVATE)

    data class ActiveSessionState(
        val id: String,
        val name: String,
        val category: String = "General",
        val totalDurationMinutes: Int,
        val elapsedSeconds: Int,
        val isPaused: Boolean,
        val lastTickTime: Long
    )

    private val _activeSession = MutableStateFlow<ActiveSessionState?>(null)
    val activeSession: StateFlow<ActiveSessionState?> = _activeSession.asStateFlow()

    private val coroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var tickerJob: Job? = null

    init {
        loadSessionFromPrefs()
    }

    private fun loadSessionFromPrefs() {
        val id = prefs.getString("active_id", null)
        if (id != null) {
            val name = prefs.getString("active_name", "") ?: ""
            val category = prefs.getString("active_category", "General") ?: "General"
            val totalMins = prefs.getInt("active_total_mins", 25)
            val elapsedSecs = prefs.getInt("active_elapsed_secs", 0)
            val isPaused = prefs.getBoolean("active_is_paused", true)
            val lastTickTime = prefs.getLong("active_last_tick", System.currentTimeMillis())

            var finalElapsed = elapsedSecs
            var currentPaused = isPaused
            if (!isPaused) {
                val now = System.currentTimeMillis()
                val diffSecs = ((now - lastTickTime) / 1000).toInt()
                if (diffSecs > 0) {
                    finalElapsed += diffSecs
                }
                if (finalElapsed >= totalMins * 60) {
                    finalElapsed = totalMins * 60
                    currentPaused = true
                }
            }

            _activeSession.value = ActiveSessionState(
                id = id,
                name = name,
                category = category,
                totalDurationMinutes = totalMins,
                elapsedSeconds = finalElapsed,
                isPaused = currentPaused,
                lastTickTime = System.currentTimeMillis()
            )

            if (!currentPaused) {
                startTicker()
            }
        }
    }

    private fun saveSessionToPrefs(state: ActiveSessionState?) {
        val editor = prefs.edit()
        if (state != null) {
            editor.putString("active_id", state.id)
            editor.putString("active_name", state.name)
            editor.putString("active_category", state.category)
            editor.putInt("active_total_mins", state.totalDurationMinutes)
            editor.putInt("active_elapsed_secs", state.elapsedSeconds)
            editor.putBoolean("active_is_paused", state.isPaused)
            editor.putLong("active_last_tick", state.lastTickTime)
        } else {
            editor.clear()
        }
        editor.apply()
    }

    fun startSession(name: String, durationMinutes: Int, category: String = "General") {
        tickerJob?.cancel()
        val resolvedCategory = category.ifBlank { "General" }
        val resolvedName = name.ifBlank {
            if (resolvedCategory == "General") "Focus Session" else resolvedCategory
        }
        val newState = ActiveSessionState(
            id = UUID.randomUUID().toString(),
            name = resolvedName,
            category = resolvedCategory,
            totalDurationMinutes = durationMinutes,
            elapsedSeconds = 0,
            isPaused = false,
            lastTickTime = System.currentTimeMillis()
        )
        _activeSession.value = newState
        saveSessionToPrefs(newState)
        startTicker()
    }

    fun pauseSession() {
        val current = _activeSession.value ?: return
        if (!current.isPaused) {
            tickerJob?.cancel()
            val elapsedSinceLast = ((System.currentTimeMillis() - current.lastTickTime) / 1000).toInt().coerceAtLeast(0)
            val newElapsed = (current.elapsedSeconds + elapsedSinceLast).coerceAtMost(current.totalDurationMinutes * 60)
            val updated = current.copy(
                isPaused = true,
                elapsedSeconds = newElapsed,
                lastTickTime = System.currentTimeMillis()
            )
            _activeSession.value = updated
            saveSessionToPrefs(updated)
        }
    }

    fun resumeSession() {
        val current = _activeSession.value ?: return
        if (current.isPaused) {
            val updated = current.copy(
                isPaused = false,
                lastTickTime = System.currentTimeMillis()
            )
            _activeSession.value = updated
            saveSessionToPrefs(updated)
            startTicker()
        }
    }

    fun finishSession(onEarnedRewards: (xp: Int, coins: Int) -> Unit) {
        val current = _activeSession.value ?: return
        tickerJob?.cancel()
        _activeSession.value = null
        saveSessionToPrefs(null)

        coroutineScope.launch(Dispatchers.IO) {
            val elapsedSecs = current.elapsedSeconds
            val elapsedMins = elapsedSecs / 60
            val targetMins = current.totalDurationMinutes

            val xpReward = when {
                elapsedMins >= 90 -> 15
                elapsedMins >= 60 -> 10
                elapsedMins >= 45 -> 7
                elapsedMins >= 30 -> 5
                elapsedMins >= 15 -> 2
                else -> (elapsedMins * 2 / 15).coerceAtLeast(0)
            }

            val coinReward = elapsedMins / 5

            val isCompleted = elapsedSecs >= (targetMins * 60 - 5)
            val creditedMinutes = if (isCompleted) maxOf(elapsedMins, targetMins) else elapsedMins

            val entity = FocusSessionEntity(
                id = current.id,
                name = current.name,
                durationMinutes = targetMins,
                elapsedSeconds = elapsedSecs,
                createdAt = System.currentTimeMillis(),
                completed = isCompleted,
                category = current.category
            )
            db.focusSessionDao().insertFocusSession(entity)

            val logEntity = ActivityLogEntity(
                id = UUID.randomUUID().toString(),
                type = ActivityLogType.FOCUS,
                referenceId = current.id,
                xpChange = xpReward,
                coinChange = coinReward,
                createdAt = System.currentTimeMillis()
            )
            db.activityLogDao().insertLog(logEntity)

            val currentStats = userRepository.getUserStatsDirect() ?: com.example.UserStats()
            var newXp = currentStats.xp + xpReward
            var newLevel = currentStats.level
            var newMaxXp = currentStats.maxXp
            
            while (newXp >= newMaxXp) {
                newXp -= newMaxXp
                newLevel += 1
                newMaxXp = (newMaxXp * 1.2f).toInt() / 50 * 50
            }

            val updatedStats = currentStats.copy(
                xp = newXp,
                level = newLevel,
                maxXp = newMaxXp,
                totalXp = currentStats.totalXp + xpReward,
                coins = currentStats.coins + coinReward,
                todayXpEarned = currentStats.todayXpEarned + xpReward,
                todayCoinsEarned = currentStats.todayCoinsEarned + coinReward
            )
            userRepository.saveUserStats(updatedStats)

            // Trigger local push notification on Focus completed
            NotificationHelper.triggerFocusCompletedNotification(appContext, elapsedMins, xpReward)
            if (newLevel > currentStats.level) {
                NotificationHelper.triggerLevelUpNotification(appContext, newLevel)
            }
            // Reschedule reminders
            NotificationHelper.scheduleAllReminders(appContext)

            // Trigger QuestEngine for Focus Time
            try {
                val questRepo = com.example.database.QuestRepository(db)
                val allQuests = questRepo.getAllQuestsDirect()
                allQuests.forEach { quest ->
                    if (quest.status == com.example.QuestStatus.ACTIVE && quest.progressTypeEnum == com.example.QuestProgressType.FOCUS_TIME) {
                        val matches = quest.tags.isEmpty() || quest.tags.any { tag ->
                            current.name.contains(tag, ignoreCase = true) || current.category.contains(tag, ignoreCase = true)
                        }
                        if (matches && creditedMinutes > 0) {
                            val nextVal = (quest.currentValue + creditedMinutes).coerceAtMost(quest.targetValue)
                            questRepo.updateQuest(quest.copy(currentValue = nextVal))
                        }
                    }
                }
            } catch (e: Exception) {
                // Ignore fallback
            }

            // If Czech Learning category, idempotently award XP to Skills ("czech_language") once
            if (current.category.equals("Czech Learning", ignoreCase = true) && creditedMinutes > 0) {
                try {
                    SkillManager.getInstance(appContext).trainSkill(
                        skillId = "czech_language",
                        minutes = creditedMinutes,
                        xpEarned = (creditedMinutes * 2).coerceAtLeast(10),
                        notes = current.name.ifBlank { "Czech Learning Focus" },
                        recordId = "focus_${current.id}"
                    )
                } catch (_: Exception) {
                }
            }

            // Emit Challenge Engine event for Focus / Reading / Czech objectives
            com.example.services.challenges.ChallengeEventBus.emitFocusSessionCompleted(
                sessionId = current.id,
                sessionName = current.name,
                minutes = creditedMinutes.coerceAtLeast(1),
                category = current.category
            )

            withContext(Dispatchers.Main) {
                onEarnedRewards(xpReward, coinReward)
            }
        }
    }

    fun forceReset() {
        tickerJob?.cancel()
        _activeSession.value = null
        saveSessionToPrefs(null)
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = coroutineScope.launch {
            while (isActive) {
                delay(1000)
                val current = _activeSession.value
                if (current != null && !current.isPaused) {
                    val now = System.currentTimeMillis()
                    val diffSecs = ((now - current.lastTickTime) / 1000).toInt().coerceAtLeast(0)
                    
                    if (diffSecs >= 1) {
                        val newElapsed = (current.elapsedSeconds + diffSecs).coerceAtMost(current.totalDurationMinutes * 60)
                        val isFinished = newElapsed >= current.totalDurationMinutes * 60

                        val updated = current.copy(
                            elapsedSeconds = newElapsed,
                            lastTickTime = now
                        )
                        _activeSession.value = updated
                        saveSessionToPrefs(updated)

                        if (isFinished) {
                            _activeSession.value = updated.copy(isPaused = true)
                            saveSessionToPrefs(updated.copy(isPaused = true))
                            break
                        }
                    }
                }
            }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: FocusSessionManager? = null

        fun getInstance(context: Context): FocusSessionManager {
            return INSTANCE ?: synchronized(this) {
                val instance = FocusSessionManager(context)
                INSTANCE = instance
                instance
            }
        }
    }
}
