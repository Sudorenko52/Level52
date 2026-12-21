package com.example.features.planner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.Habit
import com.example.PriorityTask
import com.example.models.PlannerItem
import com.example.models.PlannerItemStatus
import com.example.viewmodels.PlannerViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    items: List<PlannerItem>,
    selectedDate: String,
    todayDate: String,
    currentTimeMinutes: Int,
    currentTimeString: String,
    availableTasks: List<PriorityTask>,
    availableHabits: List<Habit>,
    onBack: () -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onGoToToday: () -> Unit,
    onToggleCompleted: (PlannerItem) -> Unit,
    onReschedule: (id: String, newDate: String, newStartTime: String, newEndTime: String) -> Unit,
    onSkip: (id: String) -> Unit,
    onDelete: (id: String) -> Unit,
    onAddItem: (title: String, date: String, startTime: String, endTime: String, category: String, colorHex: Long, iconName: String, description: String, taskId: String?, habitId: String?) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    onSetItemTime: (id: String, startTime: String, endTime: String) -> Unit = { _, _, _ -> },
    onSetTaskTime: (id: String, newTime: String) -> Unit = { _, _ -> },
    onSelectDate: (String) -> Unit = {}
) {
    var itemToReschedule by remember { mutableStateOf<PlannerItem?>(null) }
    var itemToDetail by remember { mutableStateOf<PlannerItem?>(null) }
    var itemToSetTime by remember { mutableStateOf<PlannerItem?>(null) }
    var isUnscheduledExpanded by rememberSaveable { mutableStateOf(true) }

    val isViewingToday = selectedDate == todayDate

    // Separate scheduled items from unscheduled ones (completed items without time are hidden from unscheduled)
    val scheduledItems = remember(items) {
        items.filter { it.startTime.isNotBlank() }.sortedBy { PlannerViewModel.parseTimeToMinutes(it.startTime) }
    }
    val unscheduledItems = remember(items) {
        items.filter { it.startTime.isBlank() && it.status != PlannerItemStatus.COMPLETED }
    }

    // Determine timeline hour range (e.g. 07:00 to 22:00, or expanded if items exist outside)
    val timelineHours = remember(scheduledItems) {
        val minHour = scheduledItems.map { PlannerViewModel.parseTimeToMinutes(it.startTime) / 60 }
            .filter { it >= 0 }.minOrNull()?.coerceAtMost(7) ?: 7
        val maxHour = scheduledItems.map {
            val endM = PlannerViewModel.parseTimeToMinutes(it.endTime)
            val startM = PlannerViewModel.parseTimeToMinutes(it.startTime)
            val effectiveM = if (endM > startM) endM else startM
            (effectiveM + 59) / 60
        }.filter { it >= 0 }.maxOrNull()?.coerceAtLeast(22) ?: 22
        (minHour..maxHour).toList()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF0B0B0F),
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            PlannerTopBar(
                selectedDate = selectedDate,
                todayDate = todayDate,
                onBack = onBack,
                onPreviousDay = onPreviousDay,
                onNextDay = onNextDay,
                onGoToToday = onGoToToday,
                onSelectDate = onSelectDate
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (scheduledItems.isEmpty() && unscheduledItems.isEmpty()) {
                EmptyTimelineState()
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 40.dp)
                ) {
                    // Requirement: Unscheduled / No specific time Section placed at the TOP of the selected day
                    if (unscheduledItems.isNotEmpty()) {
                        item {
                            UnscheduledTasksSection(
                                tasks = unscheduledItems,
                                isExpanded = isUnscheduledExpanded,
                                onToggleExpanded = { isUnscheduledExpanded = !isUnscheduledExpanded },
                                onToggleCompleted = onToggleCompleted,
                                onSetTimeClick = { itemToSetTime = it },
                                onItemClick = { itemToDetail = it }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    // Chronological Timeline (completed items stay in their chronological slots)
                    items(timelineHours) { hour ->
                        val hourStr = String.format(Locale.getDefault(), "%02d:00", hour)
                        val nextHourStr = String.format(Locale.getDefault(), "%02d:00", hour + 1)
                        val hourMinutesStart = hour * 60
                        val hourMinutesEnd = (hour + 1) * 60

                        // Check if current time falls in this hour slot for live indicator
                        val showCurrentTimeHere = isViewingToday && (currentTimeMinutes in hourMinutesStart until hourMinutesEnd)

                        // Items that start in this hour
                        val itemsInHour = scheduledItems.filter { item ->
                            val startMin = PlannerViewModel.parseTimeToMinutes(item.startTime)
                            startMin in hourMinutesStart until hourMinutesEnd
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Hour Header & Spine
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = hourStr,
                                    color = Color(0xFF6B7280),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.width(44.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color(0xFF374151), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(1.dp)
                                        .background(Color(0xFF1D1F30))
                                )
                            }

                            // Current time line if in this hour, before or between items
                            if (showCurrentTimeHere) {
                                CurrentTimeIndicatorLine(currentTimeString = currentTimeString)
                            }

                            // Items in this hour slot
                            if (itemsInHour.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 51.dp, top = 6.dp, bottom = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (item in itemsInHour) {
                                        val effectiveStatus = PlannerViewModel.getEffectiveStatus(
                                            item = item,
                                            selectedDate = selectedDate,
                                            todayDate = todayDate,
                                            currentMinutes = currentTimeMinutes
                                        )

                                        TimelineItemCard(
                                            item = item,
                                            effectiveStatus = effectiveStatus,
                                            onToggleCompleted = { onToggleCompleted(item) },
                                            onReschedule = { itemToReschedule = item },
                                            onSkip = { onSkip(item.id) },
                                            onCardClick = { itemToDetail = item }
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.height(28.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal: Reschedule Task
    itemToReschedule?.let { item ->
        RescheduleDialog(
            item = item,
            selectedDate = selectedDate,
            existingItems = items,
            onDismiss = { itemToReschedule = null },
            onConfirm = { newDate, newStart, newEnd ->
                onReschedule(item.id, newDate, newStart, newEnd)
                itemToReschedule = null
            }
        )
    }

    // Modal: Item Details / Edit
    itemToDetail?.let { item ->
        ItemDetailSheet(
            item = item,
            onDismiss = { itemToDetail = null },
            onToggleCompleted = {
                onToggleCompleted(item)
                itemToDetail = null
            },
            onReschedule = {
                itemToDetail = null
                itemToReschedule = item
            },
            onSkip = {
                onSkip(item.id)
                itemToDetail = null
            },
            onDelete = {
                onDelete(item.id)
                itemToDetail = null
            }
        )
    }

    // Modal: Set Time for Unscheduled Task or Habit
    itemToSetTime?.let { item ->
        SetTimeDialog(
            item = item,
            onDismiss = { itemToSetTime = null },
            onConfirm = { startTime, endTime ->
                onSetItemTime(item.id, startTime, endTime)
                onSetTaskTime(item.id, startTime)
                itemToSetTime = null
            }
        )
    }
}

data class PlannerDayItem(
    val dateStr: String,
    val dayOfWeek: String,
    val dayOfMonth: String,
    val weekMondayDateStr: String
)

fun generateDaysRange(centerDateStr: String, language: com.example.localization.AppLanguage = com.example.localization.AppLanguage.EN): List<PlannerDayItem> {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val baseDate = try { sdf.parse(centerDateStr) } catch (_: Exception) { null } ?: Date()
    val cal = Calendar.getInstance()
    cal.firstDayOfWeek = Calendar.MONDAY
    cal.time = baseDate
    cal.add(Calendar.DAY_OF_YEAR, -90)

    val strings = com.example.localization.AppStrings.get(language)
    val list = ArrayList<PlannerDayItem>(181)
    for (i in 0 until 181) {
        val currentDate = cal.time
        val dateStr = sdf.format(currentDate)
        val dayOfWeekVal = cal.get(Calendar.DAY_OF_WEEK)
        val dayOfWeek = strings.dayOfWeekShort(dayOfWeekVal)
        val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH).toString()

        val weekCal = Calendar.getInstance()
        weekCal.firstDayOfWeek = Calendar.MONDAY
        weekCal.time = currentDate
        val dayOfWeekVal2 = weekCal.get(Calendar.DAY_OF_WEEK)
        val daysFromMonday = if (dayOfWeekVal2 == Calendar.SUNDAY) 6 else dayOfWeekVal2 - Calendar.MONDAY
        weekCal.add(Calendar.DAY_OF_YEAR, -daysFromMonday)
        val mondayStr = sdf.format(weekCal.time)

        list.add(PlannerDayItem(dateStr, dayOfWeek, dayOfMonth, mondayStr))
        cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    return list
}

fun formatPlannerFullDate(dateStr: String, language: com.example.localization.AppLanguage = com.example.localization.AppLanguage.EN): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val parsedDate = try { sdf.parse(dateStr) } catch (_: Exception) { null } ?: Date()
    val cal = Calendar.getInstance().apply { time = parsedDate }
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH)
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val strings = com.example.localization.AppStrings.get(language)
    return strings.fullDateFormat(year, month, day, dayOfWeek)
}

@Composable
private fun PlannerTopBar(
    selectedDate: String,
    todayDate: String,
    onBack: () -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onGoToToday: () -> Unit,
    onSelectDate: (String) -> Unit
) {
    val currentLang = com.example.localization.LocalAppLanguage.current
    val s = com.example.localization.LocalStrings.current

    val daysList = remember(todayDate, currentLang) {
        generateDaysRange(todayDate, currentLang)
    }
    val listState = rememberLazyListState()

    val fullDateString = remember(selectedDate, currentLang) {
        formatPlannerFullDate(selectedDate, currentLang)
    }

    // Scroll to Monday of selected week when selectedDate changes
    LaunchedEffect(selectedDate) {
        val selectedDayItem = daysList.find { it.dateStr == selectedDate }
        val mondayDateStr = selectedDayItem?.weekMondayDateStr ?: selectedDate
        val mondayIndex = daysList.indexOfFirst { it.dateStr == mondayDateStr }
        if (mondayIndex >= 0) {
            listState.animateScrollToItem(mondayIndex)
        }
    }

    Surface(
        color = Color(0xFF0C0D16),
        modifier = Modifier.fillMaxWidth()
    ) {
        val cutoutTop = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
        // Lower planner a bit down so it sits naturally below top edge and camera cutout
        val topSafePadding = maxOf(cutoutTop + 10.dp, 28.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, top = topSafePadding, bottom = 6.dp)
        ) {
            // Row 1: Back (circle dark button), Title (Planner), Today (pill button)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back button
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF141624))
                        .border(BorderStroke(1.dp, Color(0xFF24263B)), CircleShape)
                        .clickable { onBack() }
                        .testTag("planner_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = s.planner,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.weight(1f))

                // Today Pill Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF241C48))
                        .border(BorderStroke(1.dp, Color(0xFF3E2F70)), RoundedCornerShape(16.dp))
                        .clickable { onGoToToday() }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("planner_jump_today_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = s.today,
                        color = Color(0xFFB39DDB),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Row 2: Day Selector with ‹, horizontal days, ›
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // ‹ button
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF141624))
                        .border(BorderStroke(1.dp, Color(0xFF24263B)), CircleShape)
                        .clickable { onPreviousDay() }
                        .testTag("planner_prev_day"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = s.previousDay,
                        tint = Color(0xFF8E93A8),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Days Row
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                ) {
                    val dayWidth = (maxWidth / 7f).coerceAtLeast(38.dp)

                    LazyRow(
                        state = listState,
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(
                            count = daysList.size,
                            key = { daysList[it].dateStr }
                        ) { index ->
                            val day = daysList[index]
                            val isSelected = day.dateStr == selectedDate

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .width(dayWidth)
                                        .height(64.dp)
                                        .padding(horizontal = 2.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0xFF7E57C2), Color(0xFF5E35B1))
                                            )
                                        )
                                        .border(BorderStroke(1.dp, Color(0xFF9C7CF8).copy(alpha = 0.4f)), RoundedCornerShape(16.dp))
                                        .clickable { onSelectDate(day.dateStr) }
                                        .testTag("planner_day_${day.dateStr}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = day.dayOfWeek,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = day.dayOfMonth,
                                            color = Color.White,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(4.dp)
                                                .background(Color.White, CircleShape)
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .width(dayWidth)
                                        .height(64.dp)
                                        .padding(horizontal = 2.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onSelectDate(day.dateStr) }
                                        .testTag("planner_day_${day.dateStr}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = day.dayOfWeek,
                                            color = Color(0xFF7C8098),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Normal
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = day.dayOfMonth,
                                            color = Color(0xFFC4C7D8),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Spacer(modifier = Modifier.size(4.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // › button
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF141624))
                        .border(BorderStroke(1.dp, Color(0xFF24263B)), CircleShape)
                        .clickable { onNextDay() }
                        .testTag("planner_next_day"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = s.nextDay,
                        tint = Color(0xFF8E93A8),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Row 3: Full date display
            Text(
                text = fullDateString,
                color = Color(0xFF7E849E),
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 2.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CurrentTimeIndicatorLine(currentTimeString: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 38.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .alpha(dotAlpha)
                .background(Color(0xFF8D6EFD), CircleShape)
        )
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(2.dp)
                .background(Color(0xFF8D6EFD))
        )
        Box(
            modifier = Modifier
                .background(Color(0xFF8D6EFD), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = currentTimeString,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF8D6EFD), Color.Transparent)
                    )
                )
        )
    }
}

@Composable
private fun TimelineItemCard(
    item: PlannerItem,
    effectiveStatus: PlannerItemStatus,
    onToggleCompleted: () -> Unit,
    onReschedule: () -> Unit,
    onSkip: () -> Unit,
    onCardClick: () -> Unit
) {
    val isCompleted = effectiveStatus == PlannerItemStatus.COMPLETED
    val isCurrent = effectiveStatus == PlannerItemStatus.CURRENT
    val isMissed = effectiveStatus == PlannerItemStatus.MISSED
    val isSkipped = effectiveStatus == PlannerItemStatus.SKIPPED

    val categoryColor = Color(item.colorHex)
    val categoryIcon = getPlannerIcon(item.iconName, item.category)

    val cardAlpha = when {
        isCompleted -> 0.65f
        isSkipped -> 0.5f
        else -> 1f
    }

    val borderColor = when {
        isCurrent -> Color(0xFF8D6EFD)
        isMissed -> Color(0xFFEF4444).copy(alpha = 0.8f)
        isCompleted -> Color(0xFF10B981).copy(alpha = 0.5f)
        else -> Color(0xFF1D1F30)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(cardAlpha)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCardClick() }
            .testTag("timeline_item_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
        border = BorderStroke(if (isCurrent) 1.5.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Top Row: Time, Category Icon, Title, Status & Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Checkbox toggle
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .border(
                            1.5.dp,
                            if (isCompleted) Color(0xFF10B981) else Color(0xFF4B5563),
                            CircleShape
                        )
                        .background(
                            if (isCompleted) Color(0xFF10B981) else Color.Transparent,
                            CircleShape
                        )
                        .clickable { onToggleCompleted() },
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Category Icon
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(categoryColor.copy(alpha = 0.2f), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon,
                        contentDescription = null,
                        tint = categoryColor,
                        modifier = Modifier.size(14.dp)
                    )
                }

                // Title and Time
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        color = if (isCompleted) Color(0xFF9CA3AF) else Color(0xFFF3F4F6),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val timeText = when {
                        item.startTime.isBlank() -> "Unscheduled"
                        item.endTime.isBlank() || item.endTime == item.startTime -> item.startTime
                        else -> "${item.startTime} – ${item.endTime}"
                    }
                    Text(
                        text = timeText,
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )
                }

                // Status Badge
                StatusBadge(status = effectiveStatus)
            }

            // Description if present
            if (item.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.description,
                    color = Color(0xFF6B7280),
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 32.dp)
                )
            }

            // Missed Actions Row: Mark as completed, Reschedule, Skip
            if (isMissed) {
                val currentLang = com.example.localization.LocalAppLanguage.current
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1F151B), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (currentLang == com.example.localization.AppLanguage.UK) "Пропущено" else "Missed",
                        color = Color(0xFFEF4444),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Mark as completed
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF10B981).copy(alpha = 0.2f))
                                .clickable { onToggleCompleted() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (currentLang == com.example.localization.AppLanguage.UK) "Виконати" else "Complete",
                                color = Color(0xFF10B981),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Reschedule
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF8D6EFD).copy(alpha = 0.2f))
                                .clickable { onReschedule() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (currentLang == com.example.localization.AppLanguage.UK) "Перенести" else "Reschedule",
                                color = Color(0xFFB593FF),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Skip
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF374151))
                                .clickable { onSkip() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (currentLang == com.example.localization.AppLanguage.UK) "Пропустити" else "Skip",
                                color = Color(0xFF9CA3AF),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: PlannerItemStatus) {
    val currentLang = com.example.localization.LocalAppLanguage.current
    val (text, color, bg) = when (status) {
        PlannerItemStatus.CURRENT -> Triple(if (currentLang == com.example.localization.AppLanguage.UK) "ЗАРАЗ" else "NOW", Color(0xFF8D6EFD), Color(0xFF8D6EFD).copy(alpha = 0.2f))
        PlannerItemStatus.PLANNED -> Triple(if (currentLang == com.example.localization.AppLanguage.UK) "Заплановано" else "Planned", Color(0xFF60A5FA), Color(0xFF60A5FA).copy(alpha = 0.15f))
        PlannerItemStatus.COMPLETED -> Triple(if (currentLang == com.example.localization.AppLanguage.UK) "Виконано ✓" else "Done ✓", Color(0xFF10B981), Color(0xFF10B981).copy(alpha = 0.15f))
        PlannerItemStatus.MISSED -> Triple(if (currentLang == com.example.localization.AppLanguage.UK) "Пропущено" else "Missed", Color(0xFFEF4444), Color(0xFFEF4444).copy(alpha = 0.15f))
        PlannerItemStatus.SKIPPED -> Triple(if (currentLang == com.example.localization.AppLanguage.UK) "Пропущено" else "Skipped", Color(0xFF9CA3AF), Color(0xFF374151))
    }

    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EmptyTimelineState() {
    val currentLang = com.example.localization.LocalAppLanguage.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(Color(0xFF161826), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = Color(0xFF8D6EFD),
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (currentLang == com.example.localization.AppLanguage.UK) "Немає запланованих завдань чи звичок" else "No tasks or habits planned",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (currentLang == com.example.localization.AppLanguage.UK) "Встановіть час для завдань або звичок, щоб бачити їх у щоденному розкладі." else "Set a time on your tasks or habits to see them on your daily schedule.",
            color = Color(0xFF9CA3AF),
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 16.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPlannerItemSheet(
    selectedDate: String,
    availableTasks: List<PriorityTask>,
    availableHabits: List<Habit>,
    existingItems: List<PlannerItem>,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        date: String,
        startTime: String,
        endTime: String,
        category: String,
        colorHex: Long,
        iconName: String,
        description: String,
        taskId: String?,
        habitId: String?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Task, 1: Habit, 2: New Block

    // Common fields
    var title by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("10:00") }
    var endTime by remember { mutableStateOf("11:00") }
    var category by remember { mutableStateOf("Study") }
    var colorHex by remember { mutableStateOf(0xFF8D6EFD) }
    var iconName by remember { mutableStateOf("Study") }
    var description by remember { mutableStateOf("") }
    var linkedTaskId by remember { mutableStateOf<String?>(null) }
    var linkedHabitId by remember { mutableStateOf<String?>(null) }

    // Check for overlap conflict
    val conflictingItem = remember(startTime, endTime, existingItems, selectedDate) {
        PlannerViewModel.checkOverlap(
            items = existingItems,
            targetItemId = null,
            date = selectedDate,
            startTime = startTime,
            endTime = endTime
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF12131F),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Add to Schedule",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Tabs: Existing Task, Existing Habit, New Block
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF161826),
                contentColor = Color.White,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Color(0xFF8D6EFD)
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Task", fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Habit", fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("New Block", fontSize = 13.sp) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (selectedTab) {
                // Tab 0: Pick from Tasks
                0 -> {
                    if (availableTasks.isEmpty()) {
                        Text(
                            text = "No active tasks found. Create a new block below.",
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Text(
                            text = "Select an existing task:",
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(availableTasks) { task ->
                                val isSelected = linkedTaskId == task.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) Color(0xFF8D6EFD).copy(alpha = 0.25f) else Color(0xFF181A29))
                                        .border(
                                            1.dp,
                                            if (isSelected) Color(0xFF8D6EFD) else Color(0xFF26293D),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            linkedTaskId = task.id
                                            linkedHabitId = null
                                            title = task.title
                                            description = task.description
                                            category = task.iconName.ifEmpty { "General" }
                                            iconName = task.iconName
                                            colorHex = 0xFF8D6EFD
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = task.title,
                                        color = if (isSelected) Color(0xFFB593FF) else Color(0xFFE5E7EB),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF8D6EFD),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab 1: Pick from Habits
                1 -> {
                    if (availableHabits.isEmpty()) {
                        Text(
                            text = "No habits found. Create a new block below.",
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Text(
                            text = "Select an existing habit:",
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(availableHabits) { habit ->
                                val isSelected = linkedHabitId == habit.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) Color(habit.colorHex).copy(alpha = 0.25f) else Color(0xFF181A29))
                                        .border(
                                            1.dp,
                                            if (isSelected) Color(habit.colorHex) else Color(0xFF26293D),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            linkedHabitId = habit.id
                                            linkedTaskId = null
                                            title = habit.title
                                            description = habit.description
                                            category = habit.iconName
                                            iconName = habit.iconName
                                            colorHex = habit.colorHex
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = habit.title,
                                        color = if (isSelected) Color(habit.colorHex) else Color(0xFFE5E7EB),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color(habit.colorHex),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab 2: New Block
                2 -> {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        placeholder = { Text("e.g. Study Czech, Gym, Work") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("planner_new_title_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF8D6EFD),
                            unfocusedBorderColor = Color(0xFF26293D),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Category Presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val categories = listOf(
                            Triple("Study", 0xFF8D6EFD, "Study"),
                            Triple("Gym", 0xFFFF5722, "Gym"),
                            Triple("Work", 0xFF00F0FF, "Work"),
                            Triple("Routine", 0xFF4CAF50, "Clean")
                        )
                        for ((catName, color, icon) in categories) {
                            val isCatSelected = category == catName
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isCatSelected) Color(color).copy(alpha = 0.25f) else Color(0xFF181A29))
                                    .border(
                                        1.dp,
                                        if (isCatSelected) Color(color) else Color(0xFF26293D),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        category = catName
                                        colorHex = color
                                        iconName = icon
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = catName,
                                    color = if (isCatSelected) Color(color) else Color(0xFF9CA3AF),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Time Selector Row (Start Time & End Time)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = { Text("Start Time") },
                    placeholder = { Text("HH:mm") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("planner_start_time_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color(0xFF26293D),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    value = endTime,
                    onValueChange = { endTime = it },
                    label = { Text("End Time") },
                    placeholder = { Text("HH:mm") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("planner_end_time_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color(0xFF26293D),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
            }

            // Quick preset time slots
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val presets = listOf(
                    Pair("09:00", "10:00"),
                    Pair("14:00", "15:00"),
                    Pair("17:00", "18:30"),
                    Pair("20:00", "21:00")
                )
                for ((pStart, pEnd) in presets) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF181A29))
                            .clickable {
                                startTime = pStart
                                endTime = pEnd
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$pStart–$pEnd",
                            color = Color(0xFF9CA3AF),
                            fontSize = 10.sp
                        )
                    }
                }
            }

            // Conflict Warning if overlapping
            if (conflictingItem != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF2D1F18), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = "Conflict",
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Schedule conflict",
                            color = Color(0xFFF59E0B),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "This task overlaps with \"${conflictingItem.title}\" (${conflictingItem.startTime} – ${conflictingItem.endTime}).",
                            color = Color(0xFFD1D5DB),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel", color = Color(0xFF9CA3AF))
                }

                Button(
                    onClick = {
                        val finalTitle = title.ifEmpty {
                            when (selectedTab) {
                                0 -> availableTasks.find { it.id == linkedTaskId }?.title ?: "Task"
                                1 -> availableHabits.find { it.id == linkedHabitId }?.title ?: "Habit"
                                else -> "Planned Item"
                            }
                        }
                        onConfirm(
                            finalTitle,
                            selectedDate,
                            startTime,
                            endTime,
                            category,
                            colorHex,
                            iconName,
                            description,
                            linkedTaskId,
                            linkedHabitId
                        )
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("planner_confirm_add_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (conflictingItem != null) Color(0xFFF59E0B) else Color(0xFF8D6EFD)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (conflictingItem != null) "Keep Both" else "Add to Schedule",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun RescheduleDialog(
    item: PlannerItem,
    selectedDate: String,
    existingItems: List<PlannerItem>,
    onDismiss: () -> Unit,
    onConfirm: (newDate: String, newStartTime: String, newEndTime: String) -> Unit
) {
    var newStart by remember { mutableStateOf(item.startTime) }
    var newEnd by remember { mutableStateOf(item.endTime) }
    var newDate by remember { mutableStateOf(item.date) }

    val conflictingItem = remember(newStart, newEnd, newDate, existingItems, item.id) {
        PlannerViewModel.checkOverlap(
            items = existingItems,
            targetItemId = item.id,
            date = newDate,
            startTime = newStart,
            endTime = newEnd
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161826)),
        border = BorderStroke(1.dp, Color(0xFF26293D)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = "Reschedule Task",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = item.title,
                color = Color(0xFF8D6EFD),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Time inputs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newStart,
                    onValueChange = { newStart = it },
                    label = { Text("Start Time") },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color(0xFF26293D),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                OutlinedTextField(
                    value = newEnd,
                    onValueChange = { newEnd = it },
                    label = { Text("End Time") },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color(0xFF26293D),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }

            if (conflictingItem != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Schedule conflict: Overlaps with \"${conflictingItem.title}\"",
                    color = Color(0xFFF59E0B),
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = Color(0xFF9CA3AF))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onConfirm(newDate, newStart, newEnd) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Save Time")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItemDetailSheet(
    item: PlannerItem,
    onDismiss: () -> Unit,
    onToggleCompleted: () -> Unit,
    onReschedule: () -> Unit,
    onSkip: () -> Unit,
    onDelete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF12131F),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = item.title,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    val timeDesc = when {
                        item.startTime.isBlank() -> "Unscheduled • ${item.category}"
                        item.endTime.isBlank() || item.endTime == item.startTime -> "${item.startTime} • ${item.category}"
                        else -> "${item.startTime} – ${item.endTime} • ${item.category}"
                    }
                    Text(
                        text = timeDesc,
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp
                    )
                }

                StatusBadge(status = item.status)
            }

            if (item.description.isNotEmpty()) {
                Text(
                    text = item.description,
                    color = Color(0xFFD1D5DB),
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleCompleted,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (item.status == PlannerItemStatus.COMPLETED) Color(0xFF374151) else Color(0xFF10B981)
                    ),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (item.status == PlannerItemStatus.COMPLETED) "Unmark" else "Complete")
                }

                Button(
                    onClick = onReschedule,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD)),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reschedule")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Skip Task", color = Color(0xFF9CA3AF))
                }

                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Delete", color = Color(0xFFEF4444))
                }
            }
        }
    }
}

fun formatPlannerHeaderDate(dateStr: String, todayStr: String): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val parsedDate = try { sdf.parse(dateStr) } catch (_: Exception) { null } ?: Date()
    val dayOfWeekMonth = SimpleDateFormat("EEEE, MMMM d", Locale.ENGLISH).format(parsedDate)

    return when (dateStr) {
        todayStr -> dayOfWeekMonth
        else -> {
            val cal = Calendar.getInstance()
            cal.time = Date()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterdayStr = sdf.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 2)
            val tomorrowStr = sdf.format(cal.time)
            when (dateStr) {
                yesterdayStr -> "Yesterday · $dayOfWeekMonth"
                tomorrowStr -> "Tomorrow · $dayOfWeekMonth"
                else -> dayOfWeekMonth
            }
        }
    }
}

@Composable
private fun UnscheduledTasksSection(
    tasks: List<PlannerItem>,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onToggleCompleted: (PlannerItem) -> Unit,
    onSetTimeClick: (PlannerItem) -> Unit,
    onItemClick: (PlannerItem) -> Unit
) {
    val currentLang = com.example.localization.LocalAppLanguage.current
    if (tasks.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF131524), RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFF26283D), RoundedCornerShape(14.dp))
            .animateContentSize()
    ) {
        // Entire header is clickable to open/close the unscheduled list
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("unscheduled_header")
                .clip(RoundedCornerShape(14.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = Color(0xFF8D6EFD).copy(alpha = 0.2f)),
                    onClick = onToggleExpanded
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(Color(0xFF8D6EFD).copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = Color(0xFF8D6EFD),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = if (currentLang == com.example.localization.AppLanguage.UK) "БЕЗ ЧАСУ" else "UNSCHEDULED",
                    color = Color(0xFFF3F4F6),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Box(
                    modifier = Modifier
                        .background(Color(0xFF22253B), RoundedCornerShape(10.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${tasks.size}",
                        color = Color(0xFFB593FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            val chevronRotation by animateFloatAsState(
                targetValue = if (isExpanded) 180f else 0f,
                animationSpec = tween(durationMillis = 250),
                label = "unscheduled_chevron_rotation"
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = if (isExpanded) {
                    if (currentLang == com.example.localization.AppLanguage.UK) "Згорнути" else "Collapse unscheduled items"
                } else {
                    if (currentLang == com.example.localization.AppLanguage.UK) "Розгорнути" else "Expand unscheduled items"
                },
                tint = Color(0xFF9CA3AF),
                modifier = Modifier
                    .size(22.dp)
                    .rotate(chevronRotation)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(animationSpec = tween(250)) + fadeIn(animationSpec = tween(250)),
            exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(200))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
            ) {
                Text(
                    text = if (currentLang == com.example.localization.AppLanguage.UK) "Без точного часу" else "No specific time",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    tasks.forEach { item ->
                        UnscheduledTaskItemRow(
                            item = item,
                            onToggleCompleted = { onToggleCompleted(item) },
                            onSetTimeClick = { onSetTimeClick(item) },
                            onItemClick = { onItemClick(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnscheduledTaskItemRow(
    item: PlannerItem,
    onToggleCompleted: () -> Unit,
    onSetTimeClick: () -> Unit,
    onItemClick: () -> Unit
) {
    val currentLang = com.example.localization.LocalAppLanguage.current
    val isCompleted = item.status == PlannerItemStatus.COMPLETED
    val categoryIcon = getPlannerIcon(item.iconName, item.category)
    val categoryColor = Color(item.colorHex)
    val isHabit = item.habitId != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF191B2E))
            .clickable { onItemClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Checkbox
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = if (isCompleted) Color(0xFF10B981) else Color(0xFF6B7280),
                    shape = CircleShape
                )
                .background(if (isCompleted) Color(0xFF10B981) else Color.Transparent)
                .clickable { onToggleCompleted() },
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = if (currentLang == com.example.localization.AppLanguage.UK) "Виконано" else "Completed",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Category / Type Icon
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(categoryColor.copy(alpha = 0.2f), RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = categoryIcon,
                contentDescription = null,
                tint = categoryColor,
                modifier = Modifier.size(14.dp)
            )
        }

        // Title and description / type
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.title,
                    color = if (isCompleted) Color(0xFF9CA3AF) else Color(0xFFF3F4F6),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isHabit) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF8D6EFD).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (currentLang == com.example.localization.AppLanguage.UK) "Звичка" else "Habit",
                            color = Color(0xFFB593FF),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            val noSpecificTimeLabel = if (currentLang == com.example.localization.AppLanguage.UK) "Без точного часу" else "No specific time"
            val dailyHabitLabel = if (currentLang == com.example.localization.AppLanguage.UK) "Щоденна звичка" else "Daily Habit"
            val subtitleText = when {
                item.startTime.isBlank() -> if (item.description.isNotBlank()) "$noSpecificTimeLabel • ${item.description}" else noSpecificTimeLabel
                item.description.isNotBlank() -> item.description
                isHabit -> "$dailyHabitLabel • ${item.category}"
                else -> item.category
            }
            Text(
                text = subtitleText,
                color = Color(0xFF6B7280),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Set Time button
        Button(
            onClick = onSetTimeClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD).copy(alpha = 0.25f)),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.height(30.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = null,
                tint = Color(0xFFB593FF),
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (currentLang == com.example.localization.AppLanguage.UK) "Вказати час" else "Set time",
                color = Color(0xFFB593FF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun calculateEndTime(startTime: String, minutesToAdd: Int): String {
    val totalMinutes = PlannerViewModel.parseTimeToMinutes(startTime)
    if (totalMinutes < 0) return ""
    val target = (totalMinutes + minutesToAdd) % (24 * 60)
    val h = target / 60
    val m = target % 60
    return String.format(Locale.getDefault(), "%02d:%02d", h, m)
}

@Composable
private fun SetTimeDialog(
    item: PlannerItem,
    onDismiss: () -> Unit,
    onConfirm: (startTime: String, endTime: String) -> Unit
) {
    var startTimeInput by remember {
        mutableStateOf(if (item.startTime.isNotBlank()) item.startTime else "09:00")
    }
    var endTimeInput by remember {
        mutableStateOf(item.endTime)
    }

    val presets = listOf("09:00", "12:00", "15:00", "18:00", "20:00")
    val durationOptions = listOf(
        "Point in time" to 0,
        "+15m" to 15,
        "+30m" to 30,
        "+45m" to 45,
        "+1h" to 60
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF161826),
        title = {
            Column {
                Text(
                    text = if (item.habitId != null) "Schedule Habit" else "Schedule Task",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.title,
                    color = Color(0xFF8D6EFD),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Quick Start Times Presets
                Text(
                    text = "Quick Start Times:",
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { preset ->
                        val isSelected = startTimeInput == preset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0xFF8D6EFD).copy(alpha = 0.3f) else Color(0xFF202236))
                                .border(1.dp, if (isSelected) Color(0xFF8D6EFD) else Color.Transparent, RoundedCornerShape(8.dp))
                                .clickable { startTimeInput = preset }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = preset,
                                color = if (isSelected) Color(0xFFB593FF) else Color(0xFFE5E7EB),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Start Time Field
                OutlinedTextField(
                    value = startTimeInput,
                    onValueChange = { startTimeInput = it },
                    label = { Text("Start Time (HH:mm)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color(0xFF26293D),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color(0xFF8D6EFD),
                        unfocusedLabelColor = Color(0xFF9CA3AF)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Duration presets
                Text(
                    text = "Duration / End Time (Optional):",
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    durationOptions.forEach { (label, minutes) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF202236))
                                .clickable {
                                    endTimeInput = if (minutes == 0) {
                                        ""
                                    } else {
                                        calculateEndTime(startTimeInput, minutes)
                                    }
                                }
                                .padding(horizontal = 7.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = label,
                                color = Color(0xFFE5E7EB),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // End Time Field
                OutlinedTextField(
                    value = endTimeInput,
                    onValueChange = { endTimeInput = it },
                    label = { Text("End Time (HH:mm) - optional") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color(0xFF26293D),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color(0xFF8D6EFD),
                        unfocusedLabelColor = Color(0xFF9CA3AF)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (startTimeInput.isNotBlank()) {
                        onConfirm(startTimeInput.trim(), endTimeInput.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD))
            ) {
                Text("Schedule")
            }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (item.startTime.isNotBlank()) {
                    TextButton(onClick = {
                        onConfirm("", "")
                    }) {
                        Text("Unschedule", color = Color(0xFFEF4444))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = Color(0xFF9CA3AF))
                }
            }
        }
    )
}
