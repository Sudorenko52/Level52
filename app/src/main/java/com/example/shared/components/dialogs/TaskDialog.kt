package com.example.shared.components.dialogs

import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.SolidColor
import com.example.utils.PlannerDateHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.PriorityLevel
import com.example.PriorityTask
import com.example.shared.components.bottomsheet.AttributeSelectionBottomSheet
import com.example.shared.components.bottomsheet.AttributeSelectorField
import com.example.shared.components.inputs.TagInputField
import com.example.localization.LocalStrings
import com.example.localization.LocalAppLanguage
import com.example.localization.AppLanguage
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDialog(
    task: PriorityTask?,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        level: PriorityLevel,
        iconName: String,
        description: String,
        xpReward: Int,
        coinReward: Int,
        time: String,
        date: String,
        progress: Float,
        tags: List<String>,
        repeat: String,
        characterAttribute: String?
    ) -> Unit,
    onDelete: (() -> Unit)?,
    availableProjects: List<com.example.database.WorkspaceProjectEntity> = emptyList(),
    defaultProjectId: String? = null,
    onConfirmProject: ((String?) -> Unit)? = null
) {
    val s = LocalStrings.current
    val lang = LocalAppLanguage.current
    var title by remember { mutableStateOf(task?.title ?: "") }
    var description by remember { mutableStateOf(task?.description ?: "") }
    var selectedLevel by remember { mutableStateOf(task?.level ?: PriorityLevel.NORMAL) }
    var selectedIcon by remember { mutableStateOf(task?.iconName ?: "Work") }
    var xpReward by remember { mutableStateOf(task?.xpReward ?: 10) }
    var coinReward by remember { mutableStateOf(task?.coinReward ?: 2) }
    val todayIso = com.example.utils.rememberCurrentLocalDateIso()
    var time by remember { mutableStateOf(task?.time?.let { if (PlannerDateHelper.isNoSpecificTime(it)) "" else it.trim() } ?: "") }
    var selectedDate by remember {
        mutableStateOf(
            if (task == null) {
                todayIso
            } else if (PlannerDateHelper.isNoDate(task.date)) {
                "No Date"
            } else {
                PlannerDateHelper.resolveTaskDateIso(task.date, task.createdAt, todayIso).ifBlank { todayIso }
            }
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }
    var progressValue by remember { mutableStateOf(task?.progress ?: 0f) }
    var tagsList by remember { mutableStateOf(task?.tags ?: emptyList<String>()) }
    var selectedRepeat by remember { mutableStateOf(task?.repeat ?: "None") }
    var selectedAttribute by remember { mutableStateOf<String?>(task?.characterAttribute) }
    var selectedProjectId by remember { mutableStateOf<String?>(task?.projectId ?: defaultProjectId) }
    // Dynamically adjust rewards for non-edited tasks based on selected level
    LaunchedEffect(selectedLevel) {
        if (task == null) {
            when (selectedLevel) {
                PriorityLevel.CRITICAL -> {
                    xpReward = 30
                    coinReward = 5
                }
                PriorityLevel.IMPORTANT -> {
                    xpReward = 20
                    coinReward = 3
                }
                PriorityLevel.NORMAL -> {
                    xpReward = 10
                    coinReward = 2
                }
            }
        }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            // Main Bottom Sheet container card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1122)),
                border = BorderStroke(1.dp, Color(0xFF1E213D)),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {} // block clicks on sheet from dismissing
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Drag Handle
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(5.dp)
                            .background(Color(0xFF334155), CircleShape)
                            .align(Alignment.CenterHorizontally)
                    )
                    // 2. Title and Close Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (task == null) s.createNewTask else s.editTask,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(0xFF1E213D), CircleShape)
                                .clickable { onDismiss() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = s.close,
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    // 3. Task Name Input (Custom design with prefix edit icon)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF16192E), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF262A4E), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = Color(0xFF8D6EFD),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (title.isEmpty()) {
                                Text(
                                    text = s.taskTitlePlaceholder,
                                    color = Color(0xFF64748B),
                                    fontSize = 15.sp
                                )
                            }
                            androidx.compose.foundation.text.BasicTextField(
                                value = title,
                                onValueChange = { title = it },
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                singleLine = true,
                                cursorBrush = Brush.linearGradient(listOf(Color(0xFF8D6EFD), Color(0xFF8D6EFD))),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    // 4. Category and Priority Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.categoryLabel,
                            color = Color(0xFF94A3B8),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(5f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = s.priority,
                            color = Color(0xFF94A3B8),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(3f)
                        )
                    }
                    // 5. Category (Left, 5 items) & Priority (Right, 3 items) selectors
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Category Selectors
                        Row(
                            modifier = Modifier.weight(5f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val categoryOptions = listOf(
                                Triple("Work", Icons.Default.Work, Color(0xFF818CF8)),
                                Triple("Study", Icons.Default.School, Color(0xFF3B82F6)),
                                Triple("Health", Icons.Default.Favorite, Color(0xFF22C55E)),
                                Triple("Personal", Icons.Default.Person, Color(0xFFA855F7)),
                                Triple("Other", Icons.Default.MoreHoriz, Color(0xFF94A3B8))
                            )
                            categoryOptions.forEach { (name, iconVector, color) ->
                                val isSelected = selectedIcon == name
                                val displayName = when (name) {
                                    "Work" -> if (lang == AppLanguage.UK) "Робота" else "Work"
                                    "Study" -> if (lang == AppLanguage.UK) "Навчання" else "Study"
                                    "Health" -> if (lang == AppLanguage.UK) "Здоров'я" else "Health"
                                    "Personal" -> if (lang == AppLanguage.UK) "Особисте" else "Person"
                                    else -> if (lang == AppLanguage.UK) "Інше" else "Other"
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .background(
                                            color = if (isSelected) color.copy(alpha = 0.12f) else Color(0xFF13162C),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) color else Color(0xFF1E213D),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedIcon = name }
                                        .padding(vertical = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = iconVector,
                                        contentDescription = name,
                                        tint = if (isSelected) color else color.copy(alpha = 0.5f),
                                        modifier = Modifier.size(16.dp)
                                     )
                                     Spacer(modifier = Modifier.height(2.dp))
                                     Text(
                                        text = displayName,
                                        color = if (isSelected) color else color.copy(alpha = 0.5f),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        // Priority Selectors
                        Row(
                            modifier = Modifier.weight(3f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val priorityOptions = listOf(
                                Triple(PriorityLevel.CRITICAL, Color(0xFFEF4444), Icons.Default.RadioButtonChecked),
                                Triple(PriorityLevel.IMPORTANT, Color(0xFFF97316), Icons.Default.ErrorOutline),
                                Triple(PriorityLevel.NORMAL, Color(0xFF22C55E), Icons.Default.RadioButtonUnchecked)
                            )
                            priorityOptions.forEach { (level, color, iconVector) ->
                                val isSelected = selectedLevel == level
                                val displayName = when (level) {
                                    PriorityLevel.CRITICAL -> if (lang == AppLanguage.UK) "Крит" else "Crit"
                                    PriorityLevel.IMPORTANT -> if (lang == AppLanguage.UK) "Важл" else "Import"
                                    PriorityLevel.NORMAL -> if (lang == AppLanguage.UK) "Звич" else "Normal"
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .background(
                                            color = if (isSelected) color.copy(alpha = 0.12f) else Color(0xFF13162C),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) color else Color(0xFF1E213D),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedLevel = level }
                                        .padding(vertical = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = iconVector,
                                        contentDescription = level.displayName,
                                        tint = if (isSelected) color else color.copy(alpha = 0.5f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = displayName,
                                        color = if (isSelected) color else color.copy(alpha = 0.5f),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    // 6. Sparkling Critical Tasks Reward Label
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFC084FC),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (selectedLevel == PriorityLevel.CRITICAL) {
                                    if (lang == AppLanguage.UK) "Критичні завдання дають більше XP та монет" else "Critical tasks give more XP and Coins"
                                } else {
                                    if (lang == AppLanguage.UK) "Отримуйте нагороди за виконання завдань" else "Earn rewards by completing tasks"
                                },
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "+$xpReward XP",
                                color = Color(0xFF8D6EFD),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .background(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(Color(0xFFFFD54F), Color(0xFFF57F17))
                                            ),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("$", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Black)
                                }
                                Text(
                                    text = "+$coinReward",
                                    color = Color(0xFFFFB300),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    // 7. Date and Time side-by-side
                    val isDateNoDate = PlannerDateHelper.isNoDate(selectedDate)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Date Column
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.dueDate,
                                color = Color(0xFF94A3B8),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            var dateExpanded by remember { mutableStateOf(false) }
                            val displayDateText = PlannerDateHelper.formatForTaskDisplay(
                                dateStr = selectedDate,
                                language = lang,
                                todayIso = todayIso,
                                isCompleted = task?.completed == true
                            )
                            Box {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF13162C), RoundedCornerShape(10.dp))
                                        .border(1.dp, Color(0xFF1E213D), RoundedCornerShape(10.dp))
                                        .clickable { dateExpanded = true }
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f, fill = false)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DateRange,
                                            contentDescription = null,
                                            tint = if (isDateNoDate) Color(0xFF64748B) else Color(0xFF8D6EFD),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = displayDateText,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = dateExpanded,
                                    onDismissRequest = { dateExpanded = false },
                                    modifier = Modifier.background(Color(0xFF1B1E3B))
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(s.today, color = Color.White) },
                                        onClick = {
                                            selectedDate = todayIso
                                            dateExpanded = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(s.tomorrow, color = Color.White) },
                                        onClick = {
                                            selectedDate = PlannerDateHelper.addDays(todayIso, 1)
                                            dateExpanded = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (lang == AppLanguage.UK) "Заплановані (обрати дату...)" else "Upcoming (Pick date...)", color = Color(0xFF8D6EFD), fontWeight = FontWeight.SemiBold) },
                                        onClick = {
                                            dateExpanded = false
                                            showDatePicker = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(s.noDate, color = Color(0xFF94A3B8)) },
                                        onClick = {
                                            selectedDate = "No Date"
                                            time = ""
                                            dateExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Time Column
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.selectTime,
                                color = Color(0xFF94A3B8),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            var timeExpanded by remember { mutableStateOf(false) }
                            val displayTimeText = if (isDateNoDate || PlannerDateHelper.isNoSpecificTime(time)) {
                                s.noSpecificTime
                            } else {
                                time
                            }

                            Box {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isDateNoDate) Color(0xFF0D0F1E) else Color(0xFF13162C),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (isDateNoDate) Color(0xFF171A30) else Color(0xFF1E213D),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable(enabled = !isDateNoDate) { timeExpanded = true }
                                        .padding(horizontal = 10.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f, fill = false)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = null,
                                            tint = if (isDateNoDate) Color(0xFF475569) else if (PlannerDateHelper.isNoSpecificTime(time)) Color(0xFF64748B) else Color(0xFF8D6EFD),
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = displayTimeText,
                                            color = if (isDateNoDate) Color(0xFF475569) else if (PlannerDateHelper.isNoSpecificTime(time)) Color(0xFF94A3B8) else Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                    if (!isDateNoDate && !PlannerDateHelper.isNoSpecificTime(time)) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear time",
                                            tint = Color(0xFF94A3B8),
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clickable { time = "" }
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = if (isDateNoDate) Color(0xFF334155) else Color(0xFF64748B),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                if (!isDateNoDate) {
                                    DropdownMenu(
                                        expanded = timeExpanded,
                                        onDismissRequest = { timeExpanded = false },
                                        modifier = Modifier.background(Color(0xFF1B1E3B))
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text(s.noSpecificTime, color = Color(0xFF94A3B8)) },
                                            onClick = {
                                                time = ""
                                                timeExpanded = false
                                            }
                                        )
                                        val commonTimes = listOf(
                                            "09:00" to (if (lang == AppLanguage.UK) "Ранок" else "Morning"),
                                            "12:00" to (if (lang == AppLanguage.UK) "Полудень" else "Noon"),
                                            "15:00" to (if (lang == AppLanguage.UK) "День" else "Afternoon"),
                                            "18:00" to (if (lang == AppLanguage.UK) "Вечір" else "Evening"),
                                            "21:00" to (if (lang == AppLanguage.UK) "Ніч" else "Night")
                                        )
                                        commonTimes.forEach { (t, label) ->
                                            DropdownMenuItem(
                                                text = { Text("$t ($label)", color = Color.White) },
                                                onClick = {
                                                    time = t
                                                    timeExpanded = false
                                                }
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { Text(if (lang == AppLanguage.UK) "Власний час..." else "Custom time...", color = Color(0xFF8D6EFD), fontWeight = FontWeight.SemiBold) },
                                            onClick = {
                                                timeExpanded = false
                                                showTimeDialog = true
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Material 3 Date Picker Dialog
                    if (showDatePicker) {
                        val initialPickerIso = if (PlannerDateHelper.isNoDate(selectedDate)) todayIso else selectedDate
                        val datePickerState = rememberDatePickerState(
                            initialSelectedDateMillis = PlannerDateHelper.localIsoToUtcMidnightMillis(initialPickerIso)
                        )
                        DatePickerDialog(
                            onDismissRequest = { showDatePicker = false },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        datePickerState.selectedDateMillis?.let { millis ->
                                            selectedDate = PlannerDateHelper.utcMidnightMillisToIso(millis)
                                        }
                                        showDatePicker = false
                                    }
                                ) {
                                    Text(s.confirm, color = Color(0xFF8D6EFD), fontWeight = FontWeight.Bold)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showDatePicker = false }) {
                                    Text(s.cancel, color = Color(0xFF9CA3AF))
                                }
                            },
                            colors = DatePickerDefaults.colors(
                                containerColor = Color(0xFF161826)
                            )
                        ) {
                            DatePicker(
                                state = datePickerState,
                                colors = DatePickerDefaults.colors(
                                    containerColor = Color(0xFF161826),
                                    titleContentColor = Color.White,
                                    headlineContentColor = Color.White,
                                    weekdayContentColor = Color(0xFF9CA3AF),
                                    subheadContentColor = Color(0xFF9CA3AF),
                                    yearContentColor = Color.White,
                                    currentYearContentColor = Color(0xFF8D6EFD),
                                    selectedYearContentColor = Color.White,
                                    selectedYearContainerColor = Color(0xFF8D6EFD),
                                    dayContentColor = Color.White,
                                    selectedDayContentColor = Color.White,
                                    selectedDayContainerColor = Color(0xFF8D6EFD),
                                    todayContentColor = Color(0xFF8D6EFD),
                                    todayDateBorderColor = Color(0xFF8D6EFD)
                                )
                            )
                        }
                    }

                    // Custom Time Input Dialog
                    if (showTimeDialog) {
                        CustomTimeDialog(
                            initialTime = if (PlannerDateHelper.isNoSpecificTime(time)) "18:00" else time,
                            onDismiss = { showTimeDialog = false },
                            onConfirm = { pickedTime ->
                                time = pickedTime
                                showTimeDialog = false
                            }
                        )
                    }
                    // 8. Repeat Row
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = s.repeat,
                            color = Color(0xFF94A3B8),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        var repeatExpanded by remember { mutableStateOf(false) }
                        val displayRepeat = when (selectedRepeat) {
                            "Daily" -> s.repeatDaily
                            "Weekly" -> s.repeatWeekly
                            "Monthly" -> s.repeatMonthly
                            else -> s.repeatNone
                        }
                        Box {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF13162C), RoundedCornerShape(10.dp))
                                    .border(1.dp, Color(0xFF1E213D), RoundedCornerShape(10.dp))
                                    .clickable { repeatExpanded = true }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = displayRepeat,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = repeatExpanded,
                                onDismissRequest = { repeatExpanded = false },
                                modifier = Modifier.background(Color(0xFF1B1E3B))
                            ) {
                                val repeatOptions = listOf(
                                    "None" to s.repeatNone,
                                    "Daily" to s.repeatDaily,
                                    "Weekly" to s.repeatWeekly,
                                    "Monthly" to s.repeatMonthly
                                )
                                repeatOptions.forEach { (optionKey, optionLabel) ->
                                    DropdownMenuItem(
                                        text = { Text(optionLabel, color = Color.White) },
                                        onClick = {
                                            selectedRepeat = optionKey
                                            repeatExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    // 9. Character Attribute Selection
                    var showAttributeBottomSheet by remember { mutableStateOf(false) }
                    AttributeSelectorField(
                        selectedAttributeId = selectedAttribute,
                        onFieldClick = { showAttributeBottomSheet = true },
                        label = s.attributeTag,
                        optionalTag = if (lang == AppLanguage.UK) "(необов'язково)" else "(optional)"
                    )
                    if (showAttributeBottomSheet) {
                        AttributeSelectionBottomSheet(
                            selectedAttributeId = selectedAttribute,
                            onAttributeSelected = { attr ->
                                selectedAttribute = attr
                            },
                            onDismiss = { showAttributeBottomSheet = false }
                        )
                    }
                    // Tags field
                    TagInputField(
                        tags = tagsList,
                        onTagsChanged = { tagsList = it },
                        label = if (lang == AppLanguage.UK) "Теги (необов'язково)" else "Tags (optional)",
                        placeholder = if (lang == AppLanguage.UK) "напр. Навчання, Спорт" else "e.g. Study, Fitness",
                        accentColor = Color(0xFF8D6EFD),
                        containerColor = Color(0xFF13162C),
                        borderColor = Color(0xFF1E213D),
                        cornerRadius = 10.dp
                    )
                    // Optional Workspace Project Selector
                    if (availableProjects.isNotEmpty()) {
                        var projectExpanded by remember { mutableStateOf(false) }
                        val selectedProject = availableProjects.find { it.id == selectedProjectId }
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (lang == AppLanguage.UK) "Проєкт Workspace (необов'язково)" else "Workspace Project (optional)",
                                color = Color(0xFF94A3B8),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF13162C), RoundedCornerShape(10.dp))
                                        .border(
                                            1.dp,
                                            if (selectedProject != null) Color(0xFFA3E635).copy(alpha = 0.65f) else Color(0xFF1E213D),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { projectExpanded = true }
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FolderOpen,
                                            contentDescription = null,
                                            tint = if (selectedProject != null) Color(0xFFA3E635) else Color(0xFF64748B),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = selectedProject?.title ?: if (lang == AppLanguage.UK) "Без проєкту" else "No Project",
                                            color = if (selectedProject != null) Color.White else Color(0xFF94A3B8),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = projectExpanded,
                                    onDismissRequest = { projectExpanded = false },
                                    modifier = Modifier.background(Color(0xFF1B1E3B))
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (lang == AppLanguage.UK) "Без проєкту" else "No Project",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        onClick = {
                                            selectedProjectId = null
                                            projectExpanded = false
                                        }
                                    )
                                    availableProjects.filter { it.status != "ARCHIVED" }.forEach { proj ->
                                        DropdownMenuItem(
                                            text = { Text(proj.title, color = Color.White) },
                                            onClick = {
                                                selectedProjectId = proj.id
                                                projectExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    // 10. Notes field
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (lang == AppLanguage.UK) "Нотатки (необов'язково)" else "Notes (optional)",
                            color = Color(0xFF94A3B8),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF13162C), RoundedCornerShape(10.dp))
                                .border(1.dp, Color(0xFF1E213D), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notes,
                                contentDescription = null,
                                tint = Color(0xFF64748B),
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 60.dp)
                            ) {
                                if (description.isEmpty()) {
                                    Text(text = s.notesPlaceholder, color = Color(0xFF64748B), fontSize = 14.sp)
                                }
                                androidx.compose.foundation.text.BasicTextField(
                                    value = description,
                                    onValueChange = { description = it },
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    minLines = 3,
                                    maxLines = 6,
                                    cursorBrush = Brush.linearGradient(listOf(Color(0xFF8D6EFD), Color(0xFF8D6EFD))),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    // 11. Actions block (Delete & Save Task CTAs)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onDelete != null) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(Color(0x1AE53935), RoundedCornerShape(14.dp))
                                    .border(1.dp, Color(0xFFE53935).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                    .clickable { onDelete() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = s.delete,
                                    tint = Color(0xFFE53935),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFF3F8CFF), Color(0xFF1E64FF))
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = title.isNotBlank()) {
                                    val finalDate = PlannerDateHelper.normalizeTaskDateForStorage(selectedDate, todayIso)
                                    val finalTime = if (PlannerDateHelper.isNoDate(finalDate) || PlannerDateHelper.isNoSpecificTime(time)) "" else time.trim()
                                    onConfirmProject?.invoke(selectedProjectId)
                                    onConfirm(
                                        title,
                                        selectedLevel,
                                        selectedIcon,
                                        description,
                                        xpReward,
                                        coinReward,
                                        finalTime,
                                        finalDate,
                                        progressValue,
                                        tagsList,
                                        selectedRepeat,
                                        selectedAttribute
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (task == null) s.save else s.saveChanges,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomTimeDialog(
    initialTime: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val s = LocalStrings.current
    val parts = initialTime.split(":")
    var hour by remember { mutableStateOf(parts.firstOrNull()?.toIntOrNull() ?: 18) }
    var minute by remember { mutableStateOf(parts.getOrNull(1)?.toIntOrNull() ?: 0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161826)),
            border = BorderStroke(1.dp, Color(0xFF26293D)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = s.selectTime,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Time Display Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Hour Box
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { hour = (hour + 1) % 24 },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Hour up", tint = Color.White)
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF1E213D), RoundedCornerShape(10.dp))
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = String.format(Locale.US, "%02d", hour),
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = { hour = if (hour > 0) hour - 1 else 23 },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Hour down", tint = Color.White)
                        }
                    }

                    Text(
                        text = ":",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    // Minute Box
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { minute = (minute + 5) % 60 },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Minute up", tint = Color.White)
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF1E213D), RoundedCornerShape(10.dp))
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = String.format(Locale.US, "%02d", minute),
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = { minute = if (minute >= 5) minute - 5 else 55 },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Minute down", tint = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick Presets Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quickHours = listOf(9, 12, 18, 21)
                    quickHours.forEach { qh ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (hour == qh && minute == 0) Color(0xFF8D6EFD) else Color(0xFF1E213D))
                                .clickable {
                                    hour = qh
                                    minute = 0
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = String.format(Locale.US, "%02d:00", qh),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(s.cancel, color = Color(0xFF9CA3AF))
                    }
                    Button(
                        onClick = {
                            val formatted = String.format(Locale.US, "%02d:%02d", hour, minute)
                            onConfirm(formatted)
                        },
                        modifier = Modifier.weight(1.2f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(s.setTime, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
