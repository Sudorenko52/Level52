package com.example.viewmodels

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.example.BaseViewModel
import com.example.models.PlannerItem
import com.example.models.PlannerItemStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

data class PlannerUiState(
    val selectedDate: String = "",
    val todayDate: String = "",
    val itemsForSelectedDate: List<PlannerItem> = emptyList(),
    val itemsForToday: List<PlannerItem> = emptyList(),
    val allItems: List<PlannerItem> = emptyList(),
    val currentTimeMinutes: Int = 0,
    val currentTimeString: String = "12:00"
)

class PlannerViewModel(application: Application) : BaseViewModel(application) {

    private val _uiState = MutableStateFlow(PlannerUiState())
    val uiState: StateFlow<PlannerUiState> = _uiState.asStateFlow()

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    init {
        val today = getTodayFormatted()
        _uiState.update {
            it.copy(
                selectedDate = today,
                todayDate = today,
                currentTimeMinutes = getCurrentMinutes(),
                currentTimeString = getCurrentTimeStr()
            )
        }

        // Seed initial items for today if empty
        viewModelScope.launch {
            plannerRepository.seedInitialItemsIfEmpty(today)
        }

        // Collect all items from database
        viewModelScope.launch {
            plannerRepository.allPlannerItemsFlow.collect { list ->
                _uiState.update { current ->
                    val todayItems = list.filter { it.date == current.todayDate }.sortedBy { parseTimeToMinutes(it.startTime) }
                    val selectedItems = list.filter { it.date == current.selectedDate }.sortedBy { parseTimeToMinutes(it.startTime) }
                    current.copy(
                        allItems = list,
                        itemsForToday = todayItems,
                        itemsForSelectedDate = selectedItems
                    )
                }
            }
        }

        // Observe task & habit changes to keep planner items synced
        viewModelScope.launch {
            db.taskDao().getAllTasksFlow().collect {
                plannerRepository.syncPlannerForWindow(_uiState.value.todayDate.ifBlank { today })
            }
        }
        viewModelScope.launch {
            db.habitDao().getAllHabitsFlow().collect {
                plannerRepository.syncPlannerForWindow(_uiState.value.todayDate.ifBlank { today })
            }
        }

        // Tick current time every 30 seconds for live line & NOW/NEXT updates
        viewModelScope.launch {
            while (isActive) {
                val today = getTodayFormatted()
                _uiState.update {
                    it.copy(
                        todayDate = today,
                        currentTimeMinutes = getCurrentMinutes(),
                        currentTimeString = getCurrentTimeStr()
                    )
                }
                delay(30_000L)
            }
        }
    }

    private fun getTodayFormatted(): String {
        return dateFormatter.format(Date())
    }

    private fun getCurrentMinutes(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    private fun getCurrentTimeStr(): String {
        val cal = Calendar.getInstance()
        return String.format(Locale.getDefault(), "%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }

    fun setSelectedDate(date: String) {
        _uiState.update { current ->
            val selectedItems = current.allItems.filter { it.date == date }.sortedBy { parseTimeToMinutes(it.startTime) }
            current.copy(
                selectedDate = date,
                itemsForSelectedDate = selectedItems
            )
        }
        viewModelScope.launch {
            plannerRepository.syncPlannerForDate(date, _uiState.value.todayDate)
        }
    }

    fun goToPreviousDay() {
        val currentCal = parseDateToCalendar(_uiState.value.selectedDate)
        currentCal.add(Calendar.DAY_OF_YEAR, -1)
        setSelectedDate(dateFormatter.format(currentCal.time))
    }

    fun goToNextDay() {
        val currentCal = parseDateToCalendar(_uiState.value.selectedDate)
        currentCal.add(Calendar.DAY_OF_YEAR, 1)
        setSelectedDate(dateFormatter.format(currentCal.time))
    }

    fun goToToday() {
        val today = getTodayFormatted()
        setSelectedDate(today)
    }

    private fun parseDateToCalendar(dateStr: String): Calendar {
        val cal = Calendar.getInstance()
        try {
            val date = dateFormatter.parse(dateStr)
            if (date != null) {
                cal.time = date
            }
        } catch (_: Exception) {}
        return cal
    }

    fun addItem(
        title: String,
        date: String,
        startTime: String,
        endTime: String,
        category: String,
        colorHex: Long,
        iconName: String,
        description: String = "",
        taskId: String? = null,
        habitId: String? = null
    ) {
        viewModelScope.launch {
            if (taskId != null) {
                val existingItem = _uiState.value.allItems.firstOrNull { it.taskId == taskId && it.date == date }
                if (existingItem != null) {
                    plannerRepository.updateItem(
                        existingItem.copy(
                            title = title.trim(),
                            date = date,
                            startTime = startTime.trim(),
                            endTime = endTime.trim(),
                            category = category,
                            colorHex = colorHex,
                            iconName = iconName,
                            description = description.trim(),
                            status = PlannerItemStatus.PLANNED
                        )
                    )
                    return@launch
                }
            }
            if (habitId != null) {
                val cleanStart = startTime.trim()
                val cleanEnd = endTime.trim()
                val targetId = "planner_habit_${habitId}_$date"
                val existingItem = _uiState.value.allItems.firstOrNull { it.habitId == habitId && it.date == date }
                val item = PlannerItem(
                    id = existingItem?.id ?: targetId,
                    title = title.trim(),
                    date = date,
                    startTime = cleanStart,
                    endTime = cleanEnd,
                    category = "Habit",
                    colorHex = colorHex,
                    iconName = iconName,
                    description = description.trim(),
                    status = existingItem?.status ?: PlannerItemStatus.PLANNED,
                    taskId = null,
                    habitId = habitId,
                    createdAt = existingItem?.createdAt ?: System.currentTimeMillis()
                )
                plannerRepository.insertItem(item)
                if (cleanStart.isNotBlank()) {
                    plannerRepository.syncHabitSchedule(habitId, cleanStart, cleanEnd)
                }
                return@launch
            }
            val item = PlannerItem(
                id = UUID.randomUUID().toString(),
                title = title.trim(),
                date = date,
                startTime = startTime.trim(),
                endTime = endTime.trim(),
                category = category,
                colorHex = colorHex,
                iconName = iconName,
                description = description.trim(),
                status = PlannerItemStatus.PLANNED,
                taskId = taskId,
                habitId = habitId,
                createdAt = System.currentTimeMillis()
            )
            plannerRepository.insertItem(item)
        }
    }

    fun updateItem(item: PlannerItem) {
        viewModelScope.launch {
            plannerRepository.updateItem(item)
        }
    }

    fun setItemTime(id: String, startTime: String, endTime: String = "") {
        viewModelScope.launch {
            plannerRepository.setItemTime(id, startTime, endTime)
        }
    }

    fun setTaskTime(id: String, newTime: String) {
        setItemTime(id, newTime, "")
    }

    fun deleteItem(id: String) {
        viewModelScope.launch {
            plannerRepository.deleteItem(id)
        }
    }

    fun toggleItemCompleted(
        item: PlannerItem,
        onTaskToggled: ((String) -> Unit)? = null,
        onHabitToggled: ((String, Boolean) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val isNowCompleted = item.status != PlannerItemStatus.COMPLETED
            val newStatus = if (isNowCompleted) PlannerItemStatus.COMPLETED else PlannerItemStatus.PLANNED
            plannerRepository.updateItem(item.copy(status = newStatus))

            // Only notify home gamification when toggling an item that belongs to today!
            if (item.date == _uiState.value.todayDate) {
                if (item.taskId != null && onTaskToggled != null) {
                    onTaskToggled(item.taskId)
                }
                if (item.habitId != null && onHabitToggled != null) {
                    onHabitToggled(item.habitId, isNowCompleted)
                }
            }
        }
    }

    fun rescheduleItem(id: String, newDate: String, newStartTime: String, newEndTime: String) {
        viewModelScope.launch {
            plannerRepository.rescheduleItem(id, newDate, newStartTime, newEndTime)
        }
    }

    fun skipItem(id: String) {
        viewModelScope.launch {
            val existing = plannerRepository.getItemById(id) ?: return@launch
            plannerRepository.updateItem(existing.copy(status = PlannerItemStatus.SKIPPED))
        }
    }

    fun syncTaskStatus(taskId: String, completed: Boolean) {
        viewModelScope.launch {
            plannerRepository.syncTaskCompletion(taskId, completed)
        }
    }

    fun syncHabitStatus(habitId: String, completed: Boolean) {
        viewModelScope.launch {
            plannerRepository.syncHabitCompletion(habitId, completed)
        }
    }

    companion object {
        fun parseTimeToMinutes(timeStr: String): Int {
            if (timeStr.isBlank()) return -1
            val parts = timeStr.trim().split(":")
            if (parts.size >= 2) {
                val h = parts[0].toIntOrNull() ?: 0
                val m = parts[1].toIntOrNull() ?: 0
                return h * 60 + m
            }
            return -1
        }

        fun checkOverlap(
            items: List<PlannerItem>,
            targetItemId: String?,
            date: String,
            startTime: String,
            endTime: String
        ): PlannerItem? {
            val startMin = parseTimeToMinutes(startTime)
            val endMin = parseTimeToMinutes(endTime)
            if (startMin < 0 || endMin <= startMin) return null
            return items.firstOrNull { other ->
                other.id != targetItemId &&
                other.date == date &&
                other.status != PlannerItemStatus.SKIPPED &&
                run {
                    val otherStart = parseTimeToMinutes(other.startTime)
                    val otherEnd = parseTimeToMinutes(other.endTime)
                    otherStart >= 0 && otherEnd > otherStart && startMin < otherEnd && otherStart < endMin
                }
            }
        }

        fun getEffectiveStatus(
            item: PlannerItem,
            selectedDate: String,
            todayDate: String,
            currentMinutes: Int
        ): PlannerItemStatus {
            if (item.status == PlannerItemStatus.COMPLETED) return PlannerItemStatus.COMPLETED
            if (item.status == PlannerItemStatus.SKIPPED) return PlannerItemStatus.SKIPPED

            val startMin = parseTimeToMinutes(item.startTime)
            if (startMin < 0) return PlannerItemStatus.PLANNED

            val hasInterval = item.endTime.isNotBlank() && item.endTime != item.startTime
            val endMin = if (hasInterval) parseTimeToMinutes(item.endTime) else startMin

            return when {
                selectedDate < todayDate -> PlannerItemStatus.MISSED
                selectedDate > todayDate -> PlannerItemStatus.PLANNED
                else -> {
                    if (hasInterval && endMin > startMin) {
                        when {
                            currentMinutes in startMin until endMin -> PlannerItemStatus.CURRENT
                            currentMinutes >= endMin -> PlannerItemStatus.MISSED
                            else -> PlannerItemStatus.PLANNED
                        }
                    } else {
                        // Point-in-time task: considered CURRENT around the scheduled time (-10 min to +30 min)
                        when {
                            currentMinutes in (startMin - 10)..(startMin + 30) -> PlannerItemStatus.CURRENT
                            currentMinutes > startMin + 30 -> PlannerItemStatus.MISSED
                            else -> PlannerItemStatus.PLANNED
                        }
                    }
                }
            }
        }
    }
}
