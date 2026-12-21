package com.example.services.challenges

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import com.example.database.ChallengeRepository
import com.example.models.DailyRuleStatus
import com.example.models.SocialMediaDailyUsage
import com.example.models.SocialMediaLimitsConfig
import com.example.utils.PlannerDateHelper
import java.util.Calendar

/**
 * Integrates with Android UsageStatsManager for TikTok & Instagram daily screen-time tracking,
 * with user-configurable limits (defaults: TikTok 30 min, Instagram 30 min, Combined 60 min)
 * and clean manual log fallback (zero double-counting).
 */
object SocialMediaUsageTracker {

    private const val PREFS_NAME = "winter_arc_social_limits"
    private const val KEY_TIKTOK_LIMIT = "tiktok_limit_min"
    private const val KEY_INSTAGRAM_LIMIT = "instagram_limit_min"
    private const val KEY_COMBINED_LIMIT = "combined_limit_min"
    private const val KEY_CUTOFF_HOUR = "cutoff_hour"

    val TIKTOK_PACKAGES = setOf(
        "com.zhiliaoapp.musically",
        "com.ss.android.ugc.trill",
        "com.zhiliaoapp.musically.go"
    )

    val INSTAGRAM_PACKAGES = setOf(
        "com.instagram.android",
        "com.instagram.lite"
    )

    fun getLimits(context: Context): SocialMediaLimitsConfig {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return SocialMediaLimitsConfig(
            tiktokLimitMinutes = prefs.getInt(KEY_TIKTOK_LIMIT, 30).coerceAtLeast(1),
            instagramLimitMinutes = prefs.getInt(KEY_INSTAGRAM_LIMIT, 30).coerceAtLeast(1),
            combinedLimitMinutes = prefs.getInt(KEY_COMBINED_LIMIT, 60).coerceAtLeast(1),
            dayCutoffHour = prefs.getInt(KEY_CUTOFF_HOUR, 0).coerceIn(0, 23)
        )
    }

    fun saveLimits(context: Context, config: SocialMediaLimitsConfig) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putInt(KEY_TIKTOK_LIMIT, config.tiktokLimitMinutes.coerceAtLeast(1))
            .putInt(KEY_INSTAGRAM_LIMIT, config.instagramLimitMinutes.coerceAtLeast(1))
            .putInt(KEY_COMBINED_LIMIT, config.combinedLimitMinutes.coerceAtLeast(1))
            .putInt(KEY_CUTOFF_HOUR, config.dayCutoffHour.coerceIn(0, 23))
            .apply()
    }

    fun hasUsageAccessPermission(context: Context): Boolean {
        return try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
                ?: return false
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            }
            mode == AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) {
            false
        }
    }

    fun openUsageAccessSettings(context: Context): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Queries UsageStatsManager for the local day [dateIso] (00:00..23:59:59 or now).
     * Returns Pair(tiktokMinutes, instagramMinutes) if Usage Access is granted and readable,
     * otherwise null so the caller preserves manual/cached logs safely.
     */
    fun queryAndroidUsageForDate(context: Context, dateIso: String): Pair<Int, Int>? {
        if (!hasUsageAccessPermission(context)) return null
        return try {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return null
            val limits = getLimits(context)
            val startCal = PlannerDateHelper.parseIsoToCalendar(dateIso) ?: return null
            startCal.set(Calendar.HOUR_OF_DAY, limits.dayCutoffHour)
            startCal.set(Calendar.MINUTE, 0)
            startCal.set(Calendar.SECOND, 0)
            startCal.set(Calendar.MILLISECOND, 0)
            val startMs = startCal.timeInMillis
            val endCal = (startCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MILLISECOND, -1)
            }
            val nowMs = System.currentTimeMillis()
            val endMs = if (endCal.timeInMillis > nowMs && dateIso == PlannerDateHelper.getTodayIso()) {
                nowMs
            } else {
                endCal.timeInMillis
            }
            if (endMs <= startMs) return 0 to 0

            val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startMs, endMs).orEmpty()
            var tiktokMs = 0L
            var instagramMs = 0L
            stats.forEach { stat ->
                val pkg = stat.packageName ?: return@forEach
                val fg = stat.totalTimeInForeground.coerceAtLeast(0L)
                when {
                    pkg in TIKTOK_PACKAGES -> tiktokMs += fg
                    pkg in INSTAGRAM_PACKAGES -> instagramMs += fg
                }
            }
            val tiktokMin = (tiktokMs / 60_000L).toInt()
            val instaMin = (instagramMs / 60_000L).toInt()
            tiktokMin to instaMin
        } catch (_: Exception) {
            null
        }
    }

    suspend fun syncTodayFromAndroidUsageIfGranted(
        context: Context,
        repository: ChallengeRepository,
        dateIso: String = PlannerDateHelper.getTodayIso()
    ) {
        val measured = queryAndroidUsageForDate(context, dateIso) ?: return
        repository.saveSocialMediaLog(
            localDate = dateIso,
            tiktokMinutes = measured.first,
            instagramMinutes = measured.second,
            source = "USAGE_STATS"
        )
    }

    suspend fun getDailyUsage(
        context: Context,
        repository: ChallengeRepository,
        dateIso: String
    ): SocialMediaDailyUsage {
        val limits = getLimits(context)
        val hasPerm = hasUsageAccessPermission(context)

        if (hasPerm && dateIso == PlannerDateHelper.getTodayIso()) {
            syncTodayFromAndroidUsageIfGranted(context, repository, dateIso)
        }

        val logs = repository.getSocialMediaLogsForDay(dateIso)
        val usageLog = logs.firstOrNull { it.source == "USAGE_STATS" }
        val manualLog = logs.firstOrNull { it.source == "MANUAL" }

        if (usageLog == null && manualLog == null) {
            return SocialMediaDailyUsage(
                localDate = dateIso,
                tiktokMinutes = 0,
                instagramMinutes = 0,
                combinedMinutes = 0,
                source = if (hasPerm) "USAGE_STATS" else "NONE",
                limits = limits,
                hasUsagePermission = hasPerm,
                status = DailyRuleStatus.NOT_RECORDED
            )
        }

        // Prevent double-counting: take max of device UsageStats and explicit Manual entry when both exist
        val tiktok = maxOf(usageLog?.tiktokMinutes ?: 0, manualLog?.tiktokMinutes ?: 0)
        val instagram = maxOf(usageLog?.instagramMinutes ?: 0, manualLog?.instagramMinutes ?: 0)
        val combined = tiktok + instagram
        val source = when {
            usageLog != null && manualLog != null -> "MIXED"
            usageLog != null -> "USAGE_STATS"
            else -> "MANUAL"
        }
        val exceeded = isLimitExceeded(tiktok, instagram, combined, limits)
        return SocialMediaDailyUsage(
            localDate = dateIso,
            tiktokMinutes = tiktok,
            instagramMinutes = instagram,
            combinedMinutes = combined,
            source = source,
            limits = limits,
            hasUsagePermission = hasPerm,
            status = if (exceeded) DailyRuleStatus.VIOLATED else DailyRuleStatus.COMPLETED
        )
    }

    fun isLimitExceeded(
        tiktokMinutes: Int,
        instagramMinutes: Int,
        combinedMinutes: Int = tiktokMinutes + instagramMinutes,
        limits: SocialMediaLimitsConfig
    ): Boolean {
        return tiktokMinutes > limits.tiktokLimitMinutes ||
            instagramMinutes > limits.instagramLimitMinutes ||
            combinedMinutes > limits.combinedLimitMinutes
    }
}
