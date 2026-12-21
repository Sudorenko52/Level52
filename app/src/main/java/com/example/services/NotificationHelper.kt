package com.example.services

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

object NotificationHelper {

    fun scheduleAllReminders(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(context)

                // 1. Schedule Task Reminders
                val tasks = db.taskDao().getAllTasksDirect()
                for (task in tasks) {
                    if (task.status == com.example.TaskStatus.ACTIVE) {
                        val taskCal = getCalendarForTaskTime(task.dueDate, task.dueTime) ?: continue
                        
                        // 15 minutes before starting
                        val preTime = taskCal.timeInMillis - (15 * 60 * 1000)
                        if (preTime > System.currentTimeMillis()) {
                            scheduleAlarm(
                                context,
                                preTime,
                                (task.id.hashCode() * 31 + 1),
                                "⏰ Upcoming Task",
                                "${task.title} starts in 15 minutes.",
                                "Task",
                                task.id
                            )
                        }

                        // 30 minutes after starting
                        val postTime = taskCal.timeInMillis + (30 * 60 * 1000)
                        if (postTime > System.currentTimeMillis()) {
                            scheduleAlarm(
                                context,
                                postTime,
                                (task.id.hashCode() * 31 + 2),
                                "⚠️ Task Reminder",
                                "${task.title} is still waiting.",
                                "Task",
                                task.id
                            )
                        }
                    }
                }

                // 2. Schedule Habit Reminders
                val habits = db.habitDao().getAllHabitsDirect()
                for (habit in habits) {
                    val reminderTime = habit.reminderTime
                    if (!reminderTime.isNullOrEmpty() && !habit.completed) {
                        val habitCal = getCalendarForHabitTime(reminderTime) ?: continue
                        if (habitCal.timeInMillis > System.currentTimeMillis()) {
                            val iconEmoji = when (habit.icon.lowercase()) {
                                "water" -> "💧"
                                "sleep" -> "📖"
                                "reading" -> "📖"
                                "creatine" -> "💪"
                                "meditate" -> "🧘"
                                "exercise" -> "🏋️"
                                "vitamins" -> "💊"
                                else -> "🔥"
                            }
                            val message = when (habit.icon.lowercase()) {
                                "water" -> "Don't forget today's water goal."
                                "reading" -> "Time to continue today's read."
                                else -> "Time for today's ${habit.title}."
                            }
                            scheduleAlarm(
                                context,
                                habitCal.timeInMillis,
                                (habit.id.hashCode() * 31 + 3),
                                "$iconEmoji ${habit.title}",
                                message,
                                "Habit",
                                habit.id
                            )
                        }
                    }
                }

                // 3. Daily reminder at 19:00
                val dailyCal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 19)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (dailyCal.timeInMillis < System.currentTimeMillis()) {
                    dailyCal.add(Calendar.DAY_OF_YEAR, 1)
                }
                scheduleAlarm(
                    context,
                    dailyCal.timeInMillis,
                    10001,
                    "🔥 Don't break your streak!",
                    "Complete at least one task today.",
                    "Daily"
                )

                // 4. Streak Warning at 22:00
                val streakCal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 22)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (streakCal.timeInMillis < System.currentTimeMillis()) {
                    streakCal.add(Calendar.DAY_OF_YEAR, 1)
                }
                scheduleAlarm(
                    context,
                    streakCal.timeInMillis,
                    10002,
                    "⚠️ Last chance!",
                    "Complete one task to keep your streak.",
                    "Streak"
                )

                // 5. Quest Reminder (every 7 days if main quest is inactive, checked daily)
                val questCal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (questCal.timeInMillis < System.currentTimeMillis()) {
                    questCal.add(Calendar.DAY_OF_YEAR, 1)
                }
                scheduleAlarm(
                    context,
                    questCal.timeInMillis,
                    10003,
                    "⭐ Main Quest",
                    "Your journey is waiting.",
                    "Quest"
                )

                // 6. Weekly Summary on Sunday evening at 18:00
                val weeklyCal = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
                    set(Calendar.HOUR_OF_DAY, 18)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (weeklyCal.timeInMillis < System.currentTimeMillis()) {
                    weeklyCal.add(Calendar.WEEK_OF_YEAR, 1)
                }
                scheduleAlarm(
                    context,
                    weeklyCal.timeInMillis,
                    10004,
                    "📊 Weekly Summary",
                    "See how much progress you've made this week.",
                    "Weekly"
                )

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun triggerInstantTestNotification(context: Context) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("notif_title", "🧪 Test Notification")
            putExtra("notif_message", "Notification system is fully working!")
            putExtra("notif_type", "General")
            putExtra("notif_id", 9999)
        }
        context.sendBroadcast(intent)
    }

    fun triggerFocusCompletedNotification(context: Context, durationMin: Int, xpEarned: Int) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("notif_title", "🧘 Focus Completed!")
            putExtra("notif_message", "Great job staying focused for $durationMin minutes! You earned +$xpEarned XP.")
            putExtra("notif_type", "Focus")
            putExtra("notif_id", 8888)
        }
        context.sendBroadcast(intent)
    }

    fun triggerAchievementNotification(context: Context, badgeName: String, xp: Int) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("notif_title", "🏆 Achievement Unlocked!")
            putExtra("notif_message", "Unlocked: $badgeName. Earned +$xp XP.")
            putExtra("notif_type", "Achievement")
            putExtra("notif_id", 7777 + badgeName.hashCode())
        }
        context.sendBroadcast(intent)
    }

    fun triggerLevelUpNotification(context: Context, level: Int) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("notif_title", "🎉 Level Up!")
            putExtra("notif_message", "Congratulations! You reached Level $level!")
            putExtra("notif_type", "LevelUp")
            putExtra("notif_id", 6666)
        }
        context.sendBroadcast(intent)
    }

    private fun scheduleAlarm(
        context: Context,
        triggerAtMillis: Long,
        requestCode: Int,
        title: String,
        message: String,
        type: String,
        targetId: String? = null
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("notif_title", title)
            putExtra("notif_message", message)
            putExtra("notif_type", type)
            putExtra("notif_target_id", targetId)
            putExtra("notif_id", requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (e: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun getCalendarForTaskTime(dueDate: String, dueTime: String): Calendar? {
        if (dueTime.isEmpty() || !dueTime.contains(":")) return null
        val parts = dueTime.split(":")
        val hour = parts[0].trim().toIntOrNull() ?: return null
        val minute = parts[1].trim().toIntOrNull() ?: return null

        val resolvedIso = com.example.utils.PlannerDateHelper.resolveTaskDateIso(dueDate)
        val cal = if (resolvedIso.isNotBlank()) {
            (com.example.utils.PlannerDateHelper.parseIsoToCalendar(resolvedIso) ?: Calendar.getInstance()).apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        } else {
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }

        return cal
    }

    private fun getCalendarForHabitTime(reminderTime: String): Calendar? {
        if (reminderTime.isEmpty() || !reminderTime.contains(":")) return null
        val parts = reminderTime.split(":")
        val hour = parts[0].trim().toIntOrNull() ?: return null
        val minute = parts[1].trim().toIntOrNull() ?: return null

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (cal.timeInMillis < System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }

        return cal
    }
}
