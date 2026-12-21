package com.example.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.database.AppDatabase
import com.example.database.NotificationEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val title = intent.getStringExtra("notif_title")
        val message = intent.getStringExtra("notif_message")
        val type = intent.getStringExtra("notif_type") ?: "General"
        val targetId = intent.getStringExtra("notif_target_id")
        val notifId = intent.getIntExtra("notif_id", 1000)

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val settings = db.settingsDao().getSettingsDirect()

                // 1. Global and category-specific settings check
                val isEnabledInSettings = settings == null || (settings.notificationsEnabled && when (type) {
                    "Task" -> settings.taskRemindersEnabled
                    "Habit" -> settings.habitRemindersEnabled
                    "Focus" -> settings.focusNotificationsEnabled
                    "Daily" -> settings.dailyReminderEnabled
                    "Streak" -> settings.streakWarningEnabled
                    "Quest" -> settings.questRemindersEnabled
                    "Weekly" -> settings.weeklySummaryEnabled
                    "Achievement" -> settings.achievementNotificationsEnabled
                    "LevelUp" -> settings.levelUpNotificationsEnabled
                    else -> true
                })

                if (!isEnabledInSettings) {
                    return@launch
                }

                // 2. Dynamic state validation checks
                var shouldShow = true
                when (type) {
                    "Task" -> {
                        if (targetId != null) {
                            val task = db.taskDao().getTaskById(targetId)
                            if (task == null || task.status == com.example.TaskStatus.COMPLETED) {
                                shouldShow = false
                            }
                        }
                    }
                    "Habit" -> {
                        if (targetId != null) {
                            val habit = db.habitDao().getHabitById(targetId)
                            if (habit == null || habit.completed) {
                                shouldShow = false
                            }
                        }
                    }
                    "Daily" -> {
                        val tasks = db.taskDao().getAllTasksDirect()
                        val completedToday = tasks.any { it.status == com.example.TaskStatus.COMPLETED && isToday(it.completedAt) }
                        if (completedToday) {
                            shouldShow = false
                        }
                    }
                    "Streak" -> {
                        val tasks = db.taskDao().getAllTasksDirect()
                        val completedToday = tasks.any { it.status == com.example.TaskStatus.COMPLETED && isToday(it.completedAt) }
                        if (completedToday) {
                            shouldShow = false
                        }
                    }
                    "Quest" -> {
                        val quest = db.questDao().getQuestById("q_main")
                        if (quest != null) {
                            val lastUpdate = quest.completedAt ?: quest.createdAt
                            val daysDiff = (System.currentTimeMillis() - lastUpdate) / (1000 * 60 * 60 * 24)
                            if (daysDiff < 7) {
                                shouldShow = false
                            }
                        }
                    }
                }

                if (!shouldShow) {
                    return@launch
                }

                // 3. Write to in-app Notification Center database
                val notifEntity = NotificationEntity(
                    id = UUID.randomUUID().toString(),
                    title = title ?: "",
                    message = message ?: "",
                    type = type,
                    targetId = targetId,
                    createdAt = System.currentTimeMillis(),
                    isRead = false
                )
                db.notificationDao().insertNotification(notifEntity)

                // 4. Post system push notification
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channelId = "levelup_notifications"

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val channelName = "LevelUp Reminders"
                    val importance = NotificationManager.IMPORTANCE_DEFAULT
                    val channel = NotificationChannel(channelId, channelName, importance)
                    notificationManager.createNotificationChannel(channel)
                }

                val mainIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    putExtra("navigate_to", when (type) {
                        "Task" -> "tasks"
                        "Habit" -> "home"
                        "Quest" -> "quests"
                        "Weekly" -> "progress"
                        "Achievement" -> "progress"
                        "LevelUp" -> "progress"
                        else -> "home"
                    })
                    putExtra("target_id", targetId)
                }

                val pendingIntent = PendingIntent.getActivity(
                    context,
                    notifId,
                    mainIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
                )

                val builder = NotificationCompat.Builder(context, channelId)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)

                notificationManager.notify(notifId, builder.build())

            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun isToday(time: Long?): Boolean {
        if (time == null) return false
        val cal1 = Calendar.getInstance()
        val cal2 = Calendar.getInstance().apply { timeInMillis = time }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}
