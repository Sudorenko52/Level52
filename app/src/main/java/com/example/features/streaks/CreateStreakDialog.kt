package com.example.features.streaks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalContext
import com.example.Habit
import com.example.PriorityTask
import com.example.models.StreakFrequencyType
import com.example.models.StreakItem
import com.example.models.StreakLinkedType
import com.example.services.StreakManager

val STREAK_ICON_OPTIONS = listOf(
    "Flame" to "🔥",
    "Workout" to "🏋️",
    "Reading" to "📖",
    "Meditation" to "🧘",
    "Water" to "💧",
    "Running" to "🏃",
    "Code" to "💻",
    "Brain" to "🧠",
    "Energy" to "⚡",
    "Sleep" to "🛌",
    "Heart" to "❤️",
    "Target" to "🎯"
)

val STREAK_COLOR_OPTIONS = listOf(
    0xFFFF5722 to "Orange",
    0xFF8B5CF6 to "Purple",
    0xFF00E5FF to "Cyan",
    0xFF10B981 to "Emerald",
    0xFFEC4899 to "Pink",
    0xFFF59E0B to "Amber",
    0xFF3B82F6 to "Blue"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateStreakDialog(
    initialStreak: StreakItem? = null,
    availableHabits: List<Habit> = emptyList(),
    availableTasks: List<PriorityTask> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        iconName: String,
        colorHex: Long,
        frequencyType: StreakFrequencyType,
        selectedDays: List<Int>,
        goalDescription: String,
        tags: List<String>,
        linkedType: StreakLinkedType,
        linkedId: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val streakManager = remember { StreakManager.getInstance(context) }

    var name by remember { mutableStateOf(initialStreak?.name ?: "") }
    var selectedIcon by remember { mutableStateOf(initialStreak?.iconName ?: "Flame") }
    var selectedColor by remember { mutableStateOf(initialStreak?.colorHex ?: 0xFFFF5722) }
    var frequencyType by remember { mutableStateOf(initialStreak?.frequencyType ?: StreakFrequencyType.EVERY_DAY) }
    var selectedDays by remember {
        mutableStateOf(initialStreak?.selectedDays ?: listOf(1, 2, 3, 4, 5, 6, 7))
    }
    var goalDescription by remember { mutableStateOf(initialStreak?.goalDescription ?: "") }
    var selectedTags by remember { mutableStateOf(initialStreak?.tags ?: emptyList<String>()) }
    var showTagSelector by remember { mutableStateOf(false) }

    var allAvailableTags by remember { mutableStateOf(emptyList<String>()) }
    LaunchedEffect(Unit) {
        val habitTags = availableHabits.flatMap { it.tags }
        val taskTags = availableTasks.flatMap { it.tags }
        allAvailableTags = streakManager.getAllKnownTags(listOf(habitTags, taskTags))
    }

    var linkedType by remember { mutableStateOf(initialStreak?.linkedType ?: StreakLinkedType.NONE) }
    var linkedId by remember { mutableStateOf<String?>(initialStreak?.linkedId) }

    val isEdit = initialStreak != null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    BorderStroke(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(Color(0xFF8B5CF6).copy(alpha = 0.6f), Color(0xFF1E2034))
                        )
                    ),
                    RoundedCornerShape(24.dp)
                ),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F111A))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEdit) "Edit Streak" else "Create Streak",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_streak_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Form content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Name Field
                    Column {
                        Text(
                            text = "Streak Name",
                            color = Color(0xFFA78BFA),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            placeholder = { Text("e.g. Workout, Reading, Drink Water", color = Color(0xFF64748B)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF8B5CF6),
                                unfocusedBorderColor = Color(0xFF2E334D),
                                focusedContainerColor = Color(0xFF161928),
                                unfocusedContainerColor = Color(0xFF161928)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("streak_name_input")
                        )
                    }

                    // Icon Selector
                    Column {
                        Text(
                            text = "Choose Icon",
                            color = Color(0xFFA78BFA),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(STREAK_ICON_OPTIONS) { (iconKey, emoji) ->
                                val isSelected = selectedIcon == iconKey
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) Color(0xFF8B5CF6).copy(alpha = 0.35f)
                                            else Color(0xFF161928)
                                        )
                                        .border(
                                            BorderStroke(
                                                if (isSelected) 2.dp else 1.dp,
                                                if (isSelected) Color(0xFFA78BFA) else Color(0xFF2E334D)
                                            ),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { selectedIcon = iconKey },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = emoji, fontSize = 20.sp)
                                }
                            }
                        }
                    }

                    // Color Selector
                    Column {
                        Text(
                            text = "Color Accent",
                            color = Color(0xFFA78BFA),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            STREAK_COLOR_OPTIONS.forEach { (colorLong, _) ->
                                val isSelected = selectedColor == colorLong
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(colorLong))
                                        .border(
                                            BorderStroke(
                                                if (isSelected) 3.dp else 1.dp,
                                                if (isSelected) Color.White else Color.Transparent
                                            ),
                                            CircleShape
                                        )
                                        .clickable { selectedColor = colorLong },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Frequency Selector
                    Column {
                        Text(
                            text = "Frequency",
                            color = Color(0xFFA78BFA),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StreakFrequencyType.values().forEach { type ->
                                val isSelected = frequencyType == type
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) Color(0xFF8B5CF6) else Color(0xFF161928)
                                        )
                                        .border(
                                            BorderStroke(
                                                1.dp,
                                                if (isSelected) Color(0xFFA78BFA) else Color(0xFF2E334D)
                                            ),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { frequencyType = type }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = type.displayNameEn,
                                        color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // Specific Days Picker
                    if (frequencyType == StreakFrequencyType.SPECIFIC_DAYS) {
                        Column {
                            Text(
                                text = "Select Target Days",
                                color = Color(0xFFA78BFA),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val dayNames = listOf("M", "T", "W", "T", "F", "S", "S")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                (1..7).forEach { dayNum ->
                                    val isDaySelected = selectedDays.contains(dayNum)
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isDaySelected) Color(0xFF8B5CF6) else Color(0xFF161928)
                                            )
                                            .border(
                                                BorderStroke(
                                                    1.dp,
                                                    if (isDaySelected) Color(0xFFA78BFA) else Color(0xFF2E334D)
                                                ),
                                                CircleShape
                                            )
                                            .clickable {
                                                selectedDays = if (isDaySelected) {
                                                    if (selectedDays.size > 1) selectedDays - dayNum else selectedDays
                                                } else {
                                                    selectedDays + dayNum
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayNames[dayNum - 1],
                                            color = if (isDaySelected) Color.White else Color(0xFF94A3B8),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Goal Definition
                    Column {
                        Text(
                            text = "Goal / Definition of Completion",
                            color = Color(0xFFA78BFA),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = goalDescription,
                            onValueChange = { goalDescription = it },
                            placeholder = { Text("e.g. 30 minutes, 20 pages, Complete", color = Color(0xFF64748B)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF8B5CF6),
                                unfocusedBorderColor = Color(0xFF2E334D),
                                focusedContainerColor = Color(0xFF161928),
                                unfocusedContainerColor = Color(0xFF161928)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("streak_goal_input")
                        )
                    }

                    // Tags Section
                    Column {
                        Text(
                            text = "Tags",
                            color = Color(0xFFA78BFA),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            selectedTags.forEach { tag ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF8B5CF6).copy(alpha = 0.2f))
                                        .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                                        .testTag("streak_tag_$tag")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = tag,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .clickable { selectedTags = selectedTags.filter { it != tag } },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove $tag",
                                                tint = Color(0xFFCBD5E1),
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // [ + Add tag ] Button
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1E2138))
                                    .border(1.dp, Color(0xFF383D60), RoundedCornerShape(8.dp))
                                    .clickable { showTagSelector = true }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("add_streak_tag_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color(0xFFA78BFA),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "+ Add tag",
                                        color = Color(0xFFA78BFA),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    // Optional Link with Habit
                    if (availableHabits.isNotEmpty()) {
                        Column {
                            Text(
                                text = "Link to Habit (Auto-sync)",
                                color = Color(0xFFA78BFA),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                item {
                                    val isNone = linkedType == StreakLinkedType.NONE
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isNone) Color(0xFF8B5CF6).copy(alpha = 0.3f) else Color(0xFF161928))
                                            .border(
                                                BorderStroke(1.dp, if (isNone) Color(0xFFA78BFA) else Color(0xFF2E334D)),
                                                RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                linkedType = StreakLinkedType.NONE
                                                linkedId = null
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("None (Standalone)", color = if (isNone) Color.White else Color(0xFF94A3B8), fontSize = 12.sp)
                                    }
                                }
                                items(availableHabits) { habit ->
                                    val isSelected = linkedType == StreakLinkedType.HABIT && linkedId == habit.id
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) Color(0xFF8B5CF6).copy(alpha = 0.3f) else Color(0xFF161928))
                                            .border(
                                                BorderStroke(1.dp, if (isSelected) Color(0xFFA78BFA) else Color(0xFF2E334D)),
                                                RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                linkedType = StreakLinkedType.HABIT
                                                linkedId = habit.id
                                                if (name.isEmpty()) name = habit.title
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(habit.title, color = if (isSelected) Color.White else Color(0xFF94A3B8), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF33384F)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF94A3B8))
                    ) {
                        Text("Cancel", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onSave(
                                    name.trim(),
                                    selectedIcon,
                                    selectedColor,
                                    frequencyType,
                                    selectedDays,
                                    goalDescription.ifEmpty { "Complete" },
                                    selectedTags,
                                    linkedType,
                                    linkedId
                                )
                            }
                        },
                        enabled = name.isNotBlank(),
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp)
                            .testTag("save_streak_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF8B5CF6),
                            disabledContainerColor = Color(0xFF2A283E),
                            contentColor = Color.White,
                            disabledContentColor = Color(0xFF64748B)
                        )
                    ) {
                        Text(if (isEdit) "Save Changes" else "Create Streak", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showTagSelector) {
        TagSelectorDialog(
            selectedTags = selectedTags,
            allAvailableTags = allAvailableTags,
            onTagsConfirmed = { confirmedTags ->
                selectedTags = confirmedTags
                showTagSelector = false
            },
            onCreateNewTag = { newTag ->
                streakManager.registerTag(newTag)
                if (!allAvailableTags.any { it.equals(newTag, ignoreCase = true) }) {
                    allAvailableTags = (allAvailableTags + newTag).distinct()
                }
            },
            onDismiss = { showTagSelector = false }
        )
    }
}

@Composable
fun TagSelectorDialog(
    selectedTags: List<String>,
    allAvailableTags: List<String>,
    onTagsConfirmed: (List<String>) -> Unit,
    onCreateNewTag: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var tempSelected by remember { mutableStateOf(selectedTags.toSet()) }
    var newTagInput by remember { mutableStateOf("") }
    var availableList by remember(allAvailableTags) {
        mutableStateOf(
            if (allAvailableTags.isEmpty()) {
                listOf("Fitness", "Health", "Reading", "Study", "Nutrition", "Strength", "Intelligence", "Discipline")
            } else {
                allAvailableTags
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .heightIn(max = 520.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(BorderStroke(1.dp, Color(0xFF2E334D)), RoundedCornerShape(22.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131522))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header: "Select Tags" + Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Tags",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Scrollable List of Checkboxes (Existing Tags)
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    availableList.forEach { tag ->
                        val isChecked = tempSelected.contains(tag)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isChecked) Color(0xFF8B5CF6).copy(alpha = 0.12f) else Color.Transparent)
                                .clickable {
                                    tempSelected = if (isChecked) {
                                        tempSelected - tag
                                    } else {
                                        tempSelected + tag
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    tempSelected = if (checked) tempSelected + tag else tempSelected - tag
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Color(0xFF8B5CF6),
                                    uncheckedColor = Color(0xFF64748B),
                                    checkmarkColor = Color.White
                                ),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = tag,
                                color = if (isChecked) Color.White else Color(0xFFCBD5E1),
                                fontSize = 14.sp,
                                fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color(0xFF1E2138), thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                // "+ Create new tag" section
                Text(
                    text = "+ Create new tag",
                    color = Color(0xFFA78BFA),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newTagInput,
                        onValueChange = { newTagInput = it },
                        placeholder = { Text("Tag name...", color = Color(0xFF64748B), fontSize = 12.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF8B5CF6),
                            unfocusedBorderColor = Color(0xFF2E334D),
                            focusedContainerColor = Color(0xFF161928),
                            unfocusedContainerColor = Color(0xFF161928)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )

                    Button(
                        onClick = {
                            val clean = newTagInput.trim().replace("#", "").replace(",", "").trim()
                            if (clean.isNotBlank()) {
                                if (!availableList.any { it.equals(clean, ignoreCase = true) }) {
                                    availableList = availableList + clean
                                }
                                tempSelected = tempSelected + clean
                                onCreateNewTag(clean)
                                newTagInput = ""
                            }
                        },
                        enabled = newTagInput.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF8B5CF6),
                            disabledContainerColor = Color(0xFF252238),
                            contentColor = Color.White,
                            disabledContentColor = Color(0xFF64748B)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("+ Add", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Done Button
                Button(
                    onClick = {
                        onTagsConfirmed(tempSelected.toList())
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6))
                ) {
                    Text("Done", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
