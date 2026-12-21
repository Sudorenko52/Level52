package com.example.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LanguageManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class TaskDateBucket {
    OVERDUE,
    TODAY,
    TOMORROW,
    UPCOMING,
    NO_DATE
}

object PlannerDateHelper {
    private val ISO_DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    private fun newLocalIsoFormatter(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getDefault()
            isLenient = false
        }
    }

    private fun formatCalendarLocalIso(cal: Calendar): String {
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun getTodayIso(): String = formatCalendarLocalIso(Calendar.getInstance())

    fun getTomorrowIso(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 1)
        return formatCalendarLocalIso(cal)
    }

    fun getDayAfterTomorrowIso(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 2)
        return formatCalendarLocalIso(cal)
    }

    fun addDays(isoDate: String, days: Int): String {
        val cal = parseIsoToCalendar(isoDate) ?: Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, days)
        return formatCalendarLocalIso(cal)
    }

    fun millisUntilNextLocalMidnight(): Long {
        val now = Calendar.getInstance()
        val nextMidnight = (now.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 1)
            set(Calendar.MILLISECOND, 0)
        }
        return (nextMidnight.timeInMillis - now.timeInMillis).coerceAtLeast(1_000L)
    }

    fun localIsoToUtcMidnightMillis(isoDate: String): Long {
        val localCal = parseIsoToCalendar(isoDate) ?: Calendar.getInstance()
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(Calendar.YEAR, localCal.get(Calendar.YEAR))
            set(Calendar.MONTH, localCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, localCal.get(Calendar.DAY_OF_MONTH))
        }
        return utcCal.timeInMillis
    }

    fun utcMidnightMillisToIso(utcMillis: Long): String {
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            utcCal.get(Calendar.YEAR),
            utcCal.get(Calendar.MONTH) + 1,
            utcCal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun getDayOfWeek1to7(isoDate: String): Int {
        val cal = parseIsoToCalendar(isoDate) ?: return 1
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        return if (dow == Calendar.SUNDAY) 7 else (dow - 1)
    }

    fun getMondayOfCurrentWeekIso(todayIso: String = getTodayIso()): String {
        val cal = parseIsoToCalendar(todayIso) ?: Calendar.getInstance()
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val daysSinceMonday = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
        cal.add(Calendar.DAY_OF_YEAR, -daysSinceMonday)
        return formatCalendarLocalIso(cal)
    }

    fun parseIsoToCalendar(isoDate: String): Calendar? {
        return try {
            val trimmed = isoDate.trim()
            if (!ISO_DATE_REGEX.matches(trimmed)) return null
            val parts = trimmed.split("-")
            val year = parts[0].toInt()
            val month = parts[1].toInt() - 1
            val day = parts[2].toInt()
            Calendar.getInstance().apply {
                isLenient = false
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                // Validate calendar fields strictly
                time
            }
        } catch (_: Exception) {
            null
        }
    }

    fun formatEpochToIso(epochMillis: Long): String {
        if (epochMillis <= 0) return getTodayIso()
        val cal = Calendar.getInstance().apply {
            timeInMillis = epochMillis
        }
        return formatCalendarLocalIso(cal)
    }

    fun isNoDate(taskDueDate: String?): Boolean {
        if (taskDueDate == null) return true
        val trimmed = taskDueDate.trim()
        return trimmed.isEmpty() ||
                trimmed.equals("No Date", ignoreCase = true) ||
                trimmed.equals("Без дати", ignoreCase = true) ||
                trimmed.equals("none", ignoreCase = true)
    }

    /**
     * Resolves a stored task date to its exact local calendar ISO date ("yyyy-MM-dd"),
     * or empty string if the task has no date.
     *
     * - Exact ISO dates ("2026-11-20") are returned verbatim without modification.
     * - Legacy relative strings ("Today", "Tomorrow", "Yesterday", "Upcoming") are anchored
     *   to [createdAt] (in local device time) when [createdAt] > 0, or to [todayIso] otherwise.
     */
    fun resolveTaskDateIso(
        rawDate: String?,
        createdAt: Long = 0L,
        todayIso: String = getTodayIso()
    ): String {
        if (isNoDate(rawDate)) return ""
        val trimmed = rawDate!!.trim()
        if (ISO_DATE_REGEX.matches(trimmed)) {
            return trimmed
        }

        val anchorIso = if (createdAt > 0L) formatEpochToIso(createdAt) else todayIso
        val lower = trimmed.lowercase(Locale.getDefault())
        when (lower) {
            "daily" -> return todayIso
            "today", "сьогодні" -> return anchorIso
            "tomorrow", "завтра" -> return addDays(anchorIso, 1)
            "yesterday", "вчора" -> return addDays(anchorIso, -1)
            "upcoming" -> return addDays(anchorIso, 2)
        }

        val anchorYear = parseIsoToCalendar(anchorIso)?.get(Calendar.YEAR)
            ?: Calendar.getInstance().get(Calendar.YEAR)

        val formats = listOf(
            "dd.MM.yyyy", "yyyy/MM/dd", "dd/MM/yyyy", "MM/dd/yyyy",
            "MMMM d, yyyy", "MMM d, yyyy", "d MMMM yyyy", "d MMM yyyy",
            "MMMM d", "MMM d", "d MMMM", "d MMM",
            "EEE, MMM d", "EEE d MMM"
        )
        val locales = listOf(Locale.ENGLISH, Locale.getDefault()).distinct()
        for (locale in locales) {
            for (pattern in formats) {
                try {
                    val parser = SimpleDateFormat(pattern, locale).apply {
                        timeZone = TimeZone.getDefault()
                        isLenient = false
                    }
                    val parsed = parser.parse(trimmed)
                    if (parsed != null) {
                        val cal = Calendar.getInstance().apply { time = parsed }
                        if (!pattern.contains("yyyy")) {
                            cal.set(Calendar.YEAR, anchorYear)
                        }
                        return formatCalendarLocalIso(cal)
                    }
                } catch (_: Exception) {
                }
            }
        }
        return ""
    }

    /**
     * Recovers the earliest trustworthy creation timestamp for legacy tasks that stored
     * relative date labels ("Today"/"Tomorrow"). Earlier builds overwrote `createdAt`
     * on update while `TaskViewModel` assigned `id = System.currentTimeMillis().toString()`.
     */
    fun resolveEffectiveCreatedAt(id: String, createdAt: Long): Long {
        val minReasonableEpoch = 1_577_836_800_000L // 2020-01-01 UTC
        val maxReasonableEpoch = 4_102_444_800_000L // 2100-01-01 UTC
        val idEpoch = id.toLongOrNull()?.takeIf { it in minReasonableEpoch..maxReasonableEpoch }
        return when {
            createdAt > 0L && idEpoch != null -> minOf(createdAt, idEpoch)
            createdAt > 0L -> createdAt
            idEpoch != null -> idEpoch
            else -> 0L
        }
    }

    /**
     * Normalizes a user-selected or incoming task date for persistent storage:
     * never stores relative labels like "Today" or "Tomorrow" — always persists
     * an exact calendar ISO date ("yyyy-MM-dd") or "No Date".
     */
    fun normalizeTaskDateForStorage(
        rawDate: String?,
        todayIso: String = getTodayIso(),
        createdAt: Long = 0L
    ): String {
        if (isNoDate(rawDate)) return "No Date"
        val resolved = resolveTaskDateIso(rawDate, createdAt = createdAt, todayIso = todayIso)
        return resolved.ifBlank { todayIso }
    }

    /**
     * Dynamically classifies a task into OVERDUE / TODAY / TOMORROW / UPCOMING / NO_DATE
     * by comparing its calendar due date against the current local device date [todayIso].
     */
    fun classifyTaskDate(
        rawDate: String?,
        createdAt: Long = 0L,
        todayIso: String = getTodayIso()
    ): TaskDateBucket {
        val iso = resolveTaskDateIso(rawDate, createdAt, todayIso)
        if (iso.isBlank()) return TaskDateBucket.NO_DATE
        val tomorrowIso = addDays(todayIso, 1)
        return when {
            iso < todayIso -> TaskDateBucket.OVERDUE
            iso == todayIso -> TaskDateBucket.TODAY
            iso == tomorrowIso -> TaskDateBucket.TOMORROW
            else -> TaskDateBucket.UPCOMING
        }
    }

    fun isToday(
        taskDueDate: String?,
        createdAt: Long = 0L,
        todayIso: String = getTodayIso()
    ): Boolean = classifyTaskDate(taskDueDate, createdAt, todayIso) == TaskDateBucket.TODAY

    fun isTomorrow(
        taskDueDate: String?,
        createdAt: Long = 0L,
        todayIso: String = getTodayIso()
    ): Boolean = classifyTaskDate(taskDueDate, createdAt, todayIso) == TaskDateBucket.TOMORROW

    fun isOverdue(
        taskDueDate: String?,
        createdAt: Long = 0L,
        todayIso: String = getTodayIso()
    ): Boolean = classifyTaskDate(taskDueDate, createdAt, todayIso) == TaskDateBucket.OVERDUE

    fun isNoSpecificTime(timeStr: String?): Boolean {
        if (timeStr == null) return true
        val trimmed = timeStr.trim()
        return trimmed.isEmpty() ||
                trimmed.equals("No specific time", ignoreCase = true) ||
                trimmed.equals("Без точного часу", ignoreCase = true) ||
                trimmed.equals("none", ignoreCase = true)
    }

    fun formatForTaskDisplay(
        dateStr: String,
        language: AppLanguage = LanguageManager.currentLanguage.value,
        todayIso: String = getTodayIso(),
        createdAt: Long = 0L,
        isCompleted: Boolean = false
    ): String {
        val s = AppStrings.get(language)
        if (isNoDate(dateStr)) return s.noDate
        val iso = resolveTaskDateIso(dateStr, createdAt, todayIso)
        if (iso.isBlank()) return dateStr.trim()

        val tomorrowIso = addDays(todayIso, 1)
        val yesterdayIso = addDays(todayIso, -1)
        return when {
            iso == todayIso -> s.today
            iso == tomorrowIso -> s.tomorrow
            iso < todayIso -> {
                if (!isCompleted) {
                    if (language == AppLanguage.UK) "Прострочено" else "Overdue"
                } else if (iso == yesterdayIso) {
                    s.timeYesterday
                } else {
                    val cal = parseIsoToCalendar(iso)
                    if (cal != null) {
                        s.shortMonthDayFormat(cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
                    } else {
                        iso
                    }
                }
            }
            else -> {
                val cal = parseIsoToCalendar(iso)
                if (cal != null) {
                    s.shortMonthDayFormat(cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
                } else {
                    iso
                }
            }
        }
    }

    fun formatForTimeDisplay(
        timeStr: String?,
        language: AppLanguage = LanguageManager.currentLanguage.value
    ): String {
        val s = AppStrings.get(language)
        return if (isNoSpecificTime(timeStr)) s.noSpecificTime else timeStr!!.trim()
    }

    /**
     * Converts any task date string ("Today", "Tomorrow", "Upcoming", "September 11", "2026-09-11")
     * into a standard ISO "yyyy-MM-dd" date.
     * Returns empty string if the task has No Date.
     */
    fun toIsoDate(taskDate: String, todayIso: String = getTodayIso(), createdAt: Long = 0L): String {
        if (isNoDate(taskDate)) return ""
        val resolved = resolveTaskDateIso(taskDate, createdAt, todayIso)
        return resolved.ifBlank { todayIso }
    }

    /**
     * Persists calendar ISO date directly instead of relative strings like "Today" / "Tomorrow".
     */
    fun toTaskDate(isoDate: String, todayIso: String = getTodayIso()): String {
        return normalizeTaskDateForStorage(isoDate, todayIso)
    }

    /**
     * Determines whether a regular or recurring task should appear on [targetDate].
     */
    fun isTaskScheduledForDate(
        taskDueDate: String,
        repeatType: String,
        createdAt: Long,
        targetDate: String,
        todayIso: String = getTodayIso()
    ): Boolean {
        // Requirement 7: Tasks with No Date should NEVER be scheduled on any date in the timeline!
        if (isNoDate(taskDueDate)) {
            return false
        }

        // Base scheduled date for the task
        val baseDate = resolveTaskDateIso(taskDueDate, createdAt, todayIso)
        if (baseDate.isBlank()) return false

        val repeat = repeatType.split("|").firstOrNull()?.trim() ?: "None"
        val isRecurring = !repeat.equals("None", ignoreCase = true) &&
                !repeat.equals("Once", ignoreCase = true) &&
                repeat.isNotBlank()

        if (!isRecurring) {
            // Regular non-recurring task: MUST match exact date
            return targetDate == baseDate
        }

        // Recurring task: must be on or after the base date
        if (targetDate < baseDate) {
            return false
        }

        val targetCal = parseIsoToCalendar(targetDate) ?: return false
        val baseCal = parseIsoToCalendar(baseDate) ?: targetCal
        val targetDayOfWeek = targetCal.get(Calendar.DAY_OF_WEEK)

        val rLower = repeat.lowercase(Locale.getDefault())
        return when {
            rLower.contains("daily") || rLower.contains("every day") || rLower.contains("everyday") -> true
            rLower.contains("weekday") -> targetDayOfWeek in Calendar.MONDAY..Calendar.FRIDAY
            rLower.contains("weekend") -> targetDayOfWeek == Calendar.SATURDAY || targetDayOfWeek == Calendar.SUNDAY
            rLower.contains("weekly") -> targetDayOfWeek == baseCal.get(Calendar.DAY_OF_WEEK)
            rLower.contains("monthly") -> targetCal.get(Calendar.DAY_OF_MONTH) == baseCal.get(Calendar.DAY_OF_MONTH)
            else -> true
        }
    }

    /**
     * Checks if a habit should appear on [targetDate] based on its schedule pattern.
     */
    fun isHabitScheduledForDate(schedule: String, targetDate: String): Boolean {
        val s = schedule.trim().lowercase(Locale.getDefault())
        if (s.isEmpty() || s.contains("every day") || s.contains("everyday") || s.contains("daily")) {
            return true
        }
        val cal = parseIsoToCalendar(targetDate) ?: return true
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // SUNDAY=1, MONDAY=2, ... SATURDAY=7

        if (s.contains("weekday")) {
            return dayOfWeek in Calendar.MONDAY..Calendar.FRIDAY
        }
        if (s.contains("weekend")) {
            return dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY
        }

        // Check specific days in schedule (e.g. "Mon, Wed, Fri")
        var matches = false
        if (s.contains("mon") && dayOfWeek == Calendar.MONDAY) matches = true
        if (s.contains("tue") && dayOfWeek == Calendar.TUESDAY) matches = true
        if (s.contains("wed") && dayOfWeek == Calendar.WEDNESDAY) matches = true
        if (s.contains("thu") && dayOfWeek == Calendar.THURSDAY) matches = true
        if (s.contains("fri") && dayOfWeek == Calendar.FRIDAY) matches = true
        if (s.contains("sat") && dayOfWeek == Calendar.SATURDAY) matches = true
        if (s.contains("sun") && dayOfWeek == Calendar.SUNDAY) matches = true

        return matches
    }
}

/**
 * Observes the current local device calendar date ("yyyy-MM-dd"), automatically refreshing on:
 * - composition entry (e.g., reopening Tasks tab)
 * - lifecycle ON_START / ON_RESUME
 * - Android system broadcasts ACTION_DATE_CHANGED, ACTION_TIME_CHANGED, ACTION_TIMEZONE_CHANGED
 * - local midnight rollover (with periodic wall-clock checks to avoid Doze timer drift)
 */
@Composable
fun rememberCurrentLocalDateIso(): String {
    var todayIso by remember { mutableStateOf(PlannerDateHelper.getTodayIso()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    fun refreshToday() {
        val latest = PlannerDateHelper.getTodayIso()
        if (latest != todayIso) {
            todayIso = latest
        }
    }

    LaunchedEffect(Unit) {
        refreshToday()
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START || event == Lifecycle.Event.ON_RESUME) {
                refreshToday()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        val dateChangeReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                refreshToday()
            }
        }
        val intentFilter = IntentFilter().apply {
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        val registered = try {
            ContextCompat.registerReceiver(
                context,
                dateChangeReceiver,
                intentFilter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            true
        } catch (_: Exception) {
            false
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (registered) {
                try {
                    context.unregisterReceiver(dateChangeReceiver)
                } catch (_: Exception) {
                }
            }
        }
    }

    LaunchedEffect(todayIso) {
        while (isActive) {
            val waitMs = PlannerDateHelper.millisUntilNextLocalMidnight().coerceAtMost(30_000L)
            delay(waitMs)
            refreshToday()
        }
    }

    return todayIso
}
