package com.example

import com.example.localization.getLocalizedTitle
import com.example.localization.getLocalizedDescription
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.draw.scale
import androidx.compose.ui.zIndex
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.CancellationException
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.geometry.*
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.shared.components.inputs.TagInputField
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.QuestViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.example.models.*



@Composable
fun QuestsScreenContent(
    viewModel: QuestViewModel,
    currentSubScreen: String?,
    onSubScreenChanged: (String?) -> Unit,
    selectedQuestId: String?,
    onSelectedQuestIdChanged: (String?) -> Unit,
    onEditMainQuestClick: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val quests = state.quests
    val userStats = state.userStats
    val pinnedQuestIds = state.pinnedQuestIds
    val isUk = com.example.localization.LocalAppLanguage.current == com.example.localization.AppLanguage.UK || java.util.Locale.getDefault().language == "uk"
    val onTogglePinQuest: (String) -> Unit = { id ->
        val success = viewModel.togglePinQuest(id)
        if (!success) {
            Toast.makeText(context, if (isUk) "Можна закріпити щонайбільше 3 квести" else "Maximum 3 quests can be pinned", Toast.LENGTH_SHORT).show()
        }
    }
    val onMovePinnedQuest: (String, Boolean) -> Unit = { id, moveUp ->
        viewModel.movePinnedQuest(id, moveUp)
    }
    val onReorderPinnedQuests: (List<String>) -> Unit = { newOrder ->
        viewModel.updatePinnedQuestsOrder(newOrder)
    }

    when (currentSubScreen) {
        "weekly_list" -> {
            QuestListScreen(
                title = if (isUk) "Тижневі квести" else "Weekly Quests",
                type = QuestType.WEEKLY,
                quests = quests.filter { it.type == QuestType.WEEKLY },
                pinnedQuestIds = pinnedQuestIds,
                onTogglePinQuest = onTogglePinQuest,
                onBack = { onSubScreenChanged(null) },
                onAddQuest = { onSubScreenChanged("create_quest") },
                onQuestClick = { id ->
                    onSelectedQuestIdChanged(id)
                    onSubScreenChanged("quest_details")
                }
            )
        }
        "monthly_list" -> {
            QuestListScreen(
                title = if (isUk) "Місячні квести" else "Monthly Quests",
                type = QuestType.MONTHLY,
                quests = quests.filter { it.type == QuestType.MONTHLY },
                pinnedQuestIds = pinnedQuestIds,
                onTogglePinQuest = onTogglePinQuest,
                onBack = { onSubScreenChanged(null) },
                onAddQuest = { onSubScreenChanged("create_quest") },
                onQuestClick = { id ->
                    onSelectedQuestIdChanged(id)
                    onSubScreenChanged("quest_details")
                }
            )
        }
        "special_list" -> {
            QuestListScreen(
                title = if (isUk) "Особливі квести" else "Special Quests",
                type = QuestType.SPECIAL,
                quests = quests.filter { it.type == QuestType.SPECIAL },
                pinnedQuestIds = pinnedQuestIds,
                onTogglePinQuest = onTogglePinQuest,
                onBack = { onSubScreenChanged(null) },
                onAddQuest = { onSubScreenChanged("create_quest") },
                onQuestClick = { id ->
                    onSelectedQuestIdChanged(id)
                    onSubScreenChanged("quest_details")
                }
            )
        }
        "quest_details" -> {
            val quest = quests.find { it.id == selectedQuestId }
            if (quest != null) {
                QuestDetailsScreen(
                    quest = quest,
                    isPinned = pinnedQuestIds.contains(quest.id),
                    onTogglePin = { onTogglePinQuest(quest.id) },
                    onBack = { 
                        onSubScreenChanged(null)
                    },
                    onEdit = { onSubScreenChanged("edit_quest") },
                    onDelete = {
                        viewModel.deleteQuest(quest.id)
                        onSubScreenChanged(null)
                    },
                    onComplete = {
                        viewModel.completeManualQuest(quest.id)
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    onSubScreenChanged(null)
                }
            }
        }
        "create_quest" -> {
            QuestCreatorScreen(
                quest = null,
                onBack = { onBackTarget ->
                    onSubScreenChanged(null)
                },
                onConfirm = { title, type, desc, target, current, xp, coins, chest, targetType, tags, duration, characteristic, targetDate, progressType, unit, streakResetMode ->
                    viewModel.addQuest(
                        title = title,
                        type = type,
                        description = desc,
                        targetValue = target,
                        currentValue = current,
                        xpReward = xp,
                        coinReward = coins,
                        chest = chest,
                        targetType = targetType,
                        tags = tags,
                        durationText = duration,
                        characteristic = characteristic,
                        targetDate = targetDate,
                        progressType = progressType,
                        unit = unit,
                        streakResetMode = streakResetMode
                    )
                    onSubScreenChanged(null)
                }
            )
        }
        "edit_quest" -> {
            val quest = quests.find { it.id == selectedQuestId }
            if (quest != null) {
                QuestCreatorScreen(
                    quest = quest,
                    onBack = { onBackTarget ->
                        if (onBackTarget == "delete") {
                            viewModel.deleteQuest(quest.id)
                            onSubScreenChanged(null)
                        } else {
                            onSubScreenChanged(null)
                        }
                    },
                    onConfirm = { title, type, desc, target, current, xp, coins, chest, targetType, tags, duration, characteristic, targetDate, progressType, unit, streakResetMode ->
                        viewModel.updateQuest(
                            id = quest.id,
                            title = title,
                            type = type,
                            description = desc,
                            targetValue = target,
                            currentValue = current,
                            xpReward = xp,
                            coinReward = coins,
                            chest = chest,
                            status = quest.status,
                            targetType = targetType,
                            tags = tags,
                            durationText = duration,
                            characteristic = characteristic,
                            targetDate = targetDate,
                            progressType = progressType,
                            unit = unit,
                            streakResetMode = streakResetMode
                        )
                        onSubScreenChanged(null)
                    },
                    onComplete = {
                        viewModel.completeManualQuest(quest.id)
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    onSubScreenChanged(null)
                }
            }
        }
        else -> {
            QuestsOverviewScreen(
                quests = quests,
                streak = userStats.streak,
                pinnedQuestIds = pinnedQuestIds,
                onTogglePinQuest = onTogglePinQuest,
                onMovePinnedQuest = onMovePinnedQuest,
                onReorderPinnedQuests = onReorderPinnedQuests,
                onClaimMainQuest = { viewModel.claimMainQuest() },
                onCategoryClick = { category ->
                    onSubScreenChanged(category + "_list")
                },
                onAddQuest = { onSubScreenChanged("create_quest") },
                onEditMainQuestClick = onEditMainQuestClick,
                onQuestClick = { id ->
                    onSelectedQuestIdChanged(id)
                    onSubScreenChanged("quest_details")
                }
            )
        }
    }
}


@Composable
fun QuestsOverviewScreen(
    quests: List<Quest>,
    streak: Int,
    pinnedQuestIds: List<String>,
    onTogglePinQuest: (String) -> Unit,
    onMovePinnedQuest: (String, Boolean) -> Unit = { _, _ -> },
    onReorderPinnedQuests: (List<String>) -> Unit = {},
    onClaimMainQuest: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onAddQuest: () -> Unit,
    onEditMainQuestClick: () -> Unit,
    onQuestClick: (String) -> Unit
) {
    var selectedTabState by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("Main") }
    var showManagePinnedDialog by remember { mutableStateOf(false) }
    var isDraggingPinnedQuest by remember { mutableStateOf(false) }
    val isUk = com.example.localization.LocalAppLanguage.current == com.example.localization.AppLanguage.UK || java.util.Locale.getDefault().language == "uk"

    val pinnedQuests = pinnedQuestIds.mapNotNull { id -> quests.find { it.id == id } }

    val topSafePadding = com.example.ui.components.getTopSafePadding(12.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState(), enabled = !isDraggingPinnedQuest)
            .padding(start = 16.dp, end = 16.dp, top = topSafePadding, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isUk) "Квести" else "Quests",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("quests_screen_title")
            )

            Box(
                modifier = Modifier
                    .background(Color(0xFF1E293B), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🔥", fontSize = 16.sp)
                    val streakText = if (isUk) "$streak дн." else "$streak Streak"
                    Text(
                        text = streakText,
                        color = Color(0xFFFFD700),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        GlassCategoryPanel(
            selectedCategory = selectedTabState,
            onCategorySelected = { selectedTabState = it }
        )

        when (selectedTabState) {
            "Main" -> {
                val mainQuest = quests.find { it.type == QuestType.MAIN && QuestDateHelper.isQuestForToday(it) } ?: (if (quests.any { it.type == QuestType.MAIN && QuestDateHelper.isQuestForTomorrow(it) }) null else quests.find { it.type == QuestType.MAIN })
                val tomorrowMainQuest = quests.find { it.type == QuestType.MAIN && QuestDateHelper.isQuestForTomorrow(it) }

                if (mainQuest != null) {
                    MainQuestHeroCard(
                        quest = mainQuest,
                        isTomorrow = false,
                        onCardClick = { onQuestClick(mainQuest.id) },
                        onEditClick = onEditMainQuestClick,
                        onClaimClick = if (mainQuest.status == QuestStatus.ACTIVE && (mainQuest.currentValue >= mainQuest.targetValue || mainQuest.isReadyToComplete)) onClaimMainQuest else null
                    )
                }

                if (tomorrowMainQuest != null) {
                    MainQuestHeroCard(
                        quest = tomorrowMainQuest,
                        isTomorrow = true,
                        onCardClick = { onQuestClick(tomorrowMainQuest.id) },
                        onEditClick = { onQuestClick(tomorrowMainQuest.id) },
                        onClaimClick = null
                    )
                }

                if (mainQuest == null && tomorrowMainQuest == null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFF8D6EFD).copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(Color(0xFF161726), CircleShape)
                                    .border(1.dp, Color(0xFF00F0FF).copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isUk) "Створіть свій Головний Квест" else "Create your Main Quest",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isUk) "Квести — це довгострокові цілі. Встановіть головний фокус для відстеження розвитку." else "Quests are long-term goals. Set a primary focus to track your growth.",
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Button(
                                onClick = onAddQuest,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                contentPadding = PaddingValues(),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(40.dp)
                                    .widthIn(min = 180.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(Color(0xFF8D6EFD), Color(0xFF00F0FF))
                                            )
                                        )
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(16.dp))
                                        Text(text = if (isUk) "Новий головний квест" else "New Main Quest", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val pinnedHeader = if (isUk) "📌 ЗАКРІПЛЕНІ КВЕСТИ (${pinnedQuests.size}/3)" else "📌 PINNED QUESTS (${pinnedQuests.size}/3)"
                    Text(
                        text = pinnedHeader,
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = if (isUk) "Керувати >" else "Manage >",
                        color = Color(0xFF8B5CF6),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { showManagePinnedDialog = true }
                            .padding(4.dp)
                    )
                }

                if (pinnedQuests.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0C0D1B), RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFF6D28D9).copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                            .clickable { showManagePinnedDialog = true }
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isUk) "Немає закріплених квестів" else "No pinned quests yet",
                                color = Color(0xFF9CA3AF),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = if (isUk) "Натисніть \"Керувати >\", щоб закріпити до 3 квестів" else "Click \"Manage >\" to pin up to 3 quests for quick access",
                                color = Color(0xFF64748B),
                                fontSize = 11.sp
                            )
                        }
                    }
                } else {
                    ReorderablePinnedQuestsList(
                        pinnedQuests = pinnedQuests,
                        onQuestClick = onQuestClick,
                        onUnpinQuest = onTogglePinQuest,
                        onReorder = onReorderPinnedQuests,
                        onDragActiveChanged = { isDraggingPinnedQuest = it }
                    )
                }
            }
            "Weekly" -> {
                QuestListTabContent(
                    title = if (isUk) "Тижневі квести" else "Weekly Quests",
                    type = QuestType.WEEKLY,
                    quests = quests.filter { it.type == QuestType.WEEKLY },
                    pinnedQuestIds = pinnedQuestIds,
                    onTogglePinQuest = onTogglePinQuest,
                    onCategoryClick = onCategoryClick,
                    onAddQuest = onAddQuest,
                    onQuestClick = onQuestClick
                )
            }
            "Monthly" -> {
                QuestListTabContent(
                    title = if (isUk) "Місячні квести" else "Monthly Quests",
                    type = QuestType.MONTHLY,
                    quests = quests.filter { it.type == QuestType.MONTHLY },
                    pinnedQuestIds = pinnedQuestIds,
                    onTogglePinQuest = onTogglePinQuest,
                    onCategoryClick = onCategoryClick,
                    onAddQuest = onAddQuest,
                    onQuestClick = onQuestClick
                )
            }
            "Special" -> {
                QuestListTabContent(
                    title = if (isUk) "Особливі квести" else "Special Quests",
                    type = QuestType.SPECIAL,
                    quests = quests.filter { it.type == QuestType.SPECIAL },
                    pinnedQuestIds = pinnedQuestIds,
                    onTogglePinQuest = onTogglePinQuest,
                    onCategoryClick = onCategoryClick,
                    onAddQuest = onAddQuest,
                    onQuestClick = onQuestClick
                )
            }
        }
        
        Spacer(modifier = Modifier.height(110.dp))
    }

    if (showManagePinnedDialog) {
        ManagePinnedQuestsDialog(
            quests = quests.filter { it.type != QuestType.MAIN && it.status != QuestStatus.COMPLETED },
            pinnedQuestIds = pinnedQuestIds,
            onTogglePin = onTogglePinQuest,
            onMovePinned = onMovePinnedQuest,
            onReorderPinned = onReorderPinnedQuests,
            onDismiss = { showManagePinnedDialog = false }
        )
    }
}

@Composable
fun ReorderablePinnedQuestsList(
    pinnedQuests: List<Quest>,
    onQuestClick: (String) -> Unit,
    onUnpinQuest: (String) -> Unit,
    onReorder: (List<String>) -> Unit,
    onDragActiveChanged: (Boolean) -> Unit = {}
) {
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var itemHeightPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val spacingPx = with(density) { 8.dp.toPx() }
    val haptic = LocalHapticFeedback.current

    val currentPinnedQuests by rememberUpdatedState(pinnedQuests)
    val currentOnReorder by rememberUpdatedState(onReorder)
    val currentOnDragActiveChanged by rememberUpdatedState(onDragActiveChanged)

    val dragIndex = draggingId?.let { id -> currentPinnedQuests.indexOfFirst { it.id == id } }?.takeIf { it >= 0 }
    val slotDistance = if (itemHeightPx > 0f) itemHeightPx + spacingPx else with(density) { 88.dp.toPx() }

    val targetIndex = if (dragIndex != null && slotDistance > 0f) {
        val rawDelta = (dragOffsetY / slotDistance).roundToInt()
        (dragIndex + rawDelta).coerceIn(0, currentPinnedQuests.lastIndex)
    } else {
        dragIndex ?: 0
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        pinnedQuests.forEachIndexed { index, quest ->
            val isDragging = draggingId == quest.id

            // Calculate animated offset for smooth shifting of non-dragged items
            val targetShiftY = when {
                dragIndex == null -> 0f
                isDragging -> 0f
                dragIndex < targetIndex && index in (dragIndex + 1)..targetIndex -> -slotDistance
                dragIndex > targetIndex && index in targetIndex until dragIndex -> slotDistance
                else -> 0f
            }

            val animatedShiftY by animateFloatAsState(
                targetValue = targetShiftY,
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "shift_${quest.id}"
            )

            val scale by animateFloatAsState(
                targetValue = if (isDragging) 1.035f else 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "scale_${quest.id}"
            )

            val elevation by animateDpAsState(
                targetValue = if (isDragging) 14.dp else 0.dp,
                label = "elevation_${quest.id}"
            )

            val categoryColor = when (quest.type) {
                QuestType.MAIN -> Color(0xFF8B5CF6)
                QuestType.WEEKLY -> Color(0xFF38BDF8)
                QuestType.MONTHLY -> Color(0xFFA78BFA)
                QuestType.SPECIAL -> Color(0xFFFBBF24)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(if (isDragging) 10f else 1f)
                    .offset {
                        IntOffset(
                            x = 0,
                            y = if (isDragging) dragOffsetY.roundToInt() else animatedShiftY.roundToInt()
                        )
                    }
                    .scale(scale)
                    .shadow(
                        elevation = if (isDragging) 8.dp else 0.dp,
                        shape = RoundedCornerShape(16.dp),
                        spotColor = categoryColor.copy(alpha = 0.35f)
                    )
                    .onGloballyPositioned { coords ->
                        if (!isDragging && coords.size.height > 0) {
                            itemHeightPx = coords.size.height.toFloat()
                        }
                    }
            ) {
                PinnedQuestCard(
                    quest = quest,
                    isDragging = isDragging,
                    onClick = {
                        if (draggingId == null) {
                            onQuestClick(quest.id)
                        }
                    },
                    onUnpin = {
                        if (draggingId == null) {
                            onUnpinQuest(quest.id)
                        }
                    },
                    onStartDrag = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        draggingId = quest.id
                        dragOffsetY = 0f
                        currentOnDragActiveChanged(true)
                    },
                    onDragDelta = { deltaY ->
                        dragOffsetY += deltaY
                    },
                    onEndDrag = {
                        val currentList = currentPinnedQuests
                        val id = draggingId
                        if (id != null) {
                            val curIndex = currentList.indexOfFirst { it.id == id }
                            if (curIndex >= 0 && slotDistance > 0f) {
                                val rawDelta = (dragOffsetY / slotDistance).roundToInt()
                                val finalTarget = (curIndex + rawDelta).coerceIn(0, currentList.lastIndex)
                                if (finalTarget != curIndex) {
                                    val mutableList = currentList.toMutableList()
                                    val movedItem = mutableList.removeAt(curIndex)
                                    mutableList.add(finalTarget, movedItem)
                                    currentOnReorder(mutableList.map { it.id })
                                }
                            }
                        }
                        draggingId = null
                        dragOffsetY = 0f
                        currentOnDragActiveChanged(false)
                    },
                    onCancelDrag = {
                        draggingId = null
                        dragOffsetY = 0f
                        currentOnDragActiveChanged(false)
                    }
                )
            }
        }
    }
}

@Composable
fun PinnedQuestCard(
    quest: Quest,
    isDragging: Boolean = false,
    onClick: () -> Unit,
    onUnpin: () -> Unit,
    onStartDrag: () -> Unit = {},
    onDragDelta: (Float) -> Unit = {},
    onEndDrag: () -> Unit = {},
    onCancelDrag: () -> Unit = {}
) {
    val progressPercent = if (quest.targetValue > 0) (quest.currentValue / quest.targetValue).coerceIn(0f, 1f) else 0f
    val isCompleted = quest.status == QuestStatus.COMPLETED

    val categoryColor = when (quest.type) {
        QuestType.MAIN -> Color(0xFF8B5CF6)
        QuestType.WEEKLY -> Color(0xFF38BDF8)
        QuestType.MONTHLY -> Color(0xFFA78BFA)
        QuestType.SPECIAL -> Color(0xFFFBBF24)
    }

    val icon = when (quest.targetType.lowercase()) {
        "workout", "exercise", "training" -> Icons.Default.FitnessCenter
        "read", "reading", "book" -> Icons.Default.MenuBook
        "code", "coding", "dev" -> Icons.Default.Code
        "meditate", "meditation" -> Icons.Default.SelfImprovement
        "water", "hydration" -> Icons.Default.WaterDrop
        "walk", "steps", "running" -> Icons.Default.DirectionsRun
        else -> Icons.Default.Star
    }

    val currentStartDrag by rememberUpdatedState(onStartDrag)
    val currentDragDelta by rememberUpdatedState(onDragDelta)
    val currentEndDrag by rememberUpdatedState(onEndDrag)
    val currentCancelDrag by rememberUpdatedState(onCancelDrag)
    val currentOnClick by rememberUpdatedState(onClick)
    val haptic = LocalHapticFeedback.current
    val isUk = com.example.localization.LocalAppLanguage.current == com.example.localization.AppLanguage.UK || java.util.Locale.getDefault().language == "uk"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(quest.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        currentStartDrag()
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        currentDragDelta(dragAmount.y)
                    },
                    onDragEnd = { currentEndDrag() },
                    onDragCancel = { currentCancelDrag() }
                )
            }
            .clickable(enabled = !isDragging, onClick = currentOnClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDragging) Color(0xFF14152A) else Color(0xFF0C0D1B)
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDragging) Color(0xFF8B5CF6) else Color(0xFF6D28D9).copy(alpha = 0.22f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Category icon box
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(categoryColor.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                        .border(1.dp, categoryColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = quest.type.name,
                        tint = categoryColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = quest.title,
                        color = Color.White,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val typeLabel = when (quest.type) {
                        QuestType.MAIN -> if (isUk) "Головний" else "Main"
                        QuestType.WEEKLY -> if (isUk) "Тижневий" else "Weekly"
                        QuestType.MONTHLY -> if (isUk) "Місячний" else "Monthly"
                        QuestType.SPECIAL -> if (isUk) "Особливий" else "Special"
                    }
                    val descOrType = if (quest.description.isNotBlank()) "$typeLabel • +${quest.xpReward} XP • ${quest.description}" else "$typeLabel • +${quest.xpReward} XP"
                    Text(
                        text = descOrType,
                        color = Color(0xFF94A3B8),
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Trailing action: Chevron to open details (no separate drag handle or pin icon)
                IconButton(
                    onClick = onClick,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "View Quest Details",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Progress row - matching Main Quest progress bar style
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Progress bar track & fill
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF140E2C))
                ) {
                    if (progressPercent > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressPercent)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    if (isCompleted) {
                                        Brush.horizontalGradient(listOf(Color(0xFF059669), Color(0xFF10B981)))
                                    } else {
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xFF581C87),
                                                categoryColor
                                            )
                                        )
                                    }
                                )
                        )
                    }
                }

                Text(
                    text = if (isCompleted) (if (isUk) "Виконано" else "Completed") else "${quest.currentValue.toInt()} / ${quest.targetValue.toInt()}",
                    color = if (isCompleted) Color(0xFF10B981) else Color(0xFF94A3B8),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ManagePinnedQuestsReorderableList(
    pinnedQuests: List<Quest>,
    onTogglePin: (String) -> Unit,
    onReorder: (List<String>) -> Unit,
    onDragActiveChanged: (Boolean) -> Unit = {}
) {
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var itemHeightPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val spacingPx = with(density) { 6.dp.toPx() }
    val haptic = LocalHapticFeedback.current

    val currentPinnedQuests by rememberUpdatedState(pinnedQuests)
    val currentOnReorder by rememberUpdatedState(onReorder)
    val currentOnDragActiveChanged by rememberUpdatedState(onDragActiveChanged)

    val dragIndex = draggingId?.let { id -> currentPinnedQuests.indexOfFirst { it.id == id } }?.takeIf { it >= 0 }
    val slotDistance = if (itemHeightPx > 0f) itemHeightPx + spacingPx else with(density) { 54.dp.toPx() }

    val targetIndex = if (dragIndex != null && slotDistance > 0f) {
        val rawDelta = (dragOffsetY / slotDistance).roundToInt()
        (dragIndex + rawDelta).coerceIn(0, currentPinnedQuests.lastIndex)
    } else {
        dragIndex ?: 0
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        pinnedQuests.forEachIndexed { index, quest ->
            val isDragging = draggingId == quest.id
            val catColor = when (quest.type) {
                QuestType.WEEKLY -> Color(0xFF38BDF8)
                QuestType.MONTHLY -> Color(0xFFA78BFA)
                QuestType.SPECIAL -> Color(0xFFFBBF24)
                else -> Color(0xFF8B5CF6)
            }

            val targetShiftY = when {
                dragIndex == null -> 0f
                isDragging -> 0f
                dragIndex < targetIndex && index in (dragIndex + 1)..targetIndex -> -slotDistance
                dragIndex > targetIndex && index in targetIndex until dragIndex -> slotDistance
                else -> 0f
            }

            val animatedShiftY by animateFloatAsState(
                targetValue = targetShiftY,
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "dialog_shift_${quest.id}"
            )

            val scale by animateFloatAsState(
                targetValue = if (isDragging) 1.03f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "dialog_scale_${quest.id}"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(if (isDragging) 10f else 1f)
                    .offset {
                        IntOffset(
                            x = 0,
                            y = if (isDragging) dragOffsetY.roundToInt() else animatedShiftY.roundToInt()
                        )
                    }
                    .scale(scale)
                    .shadow(
                        elevation = if (isDragging) 8.dp else 0.dp,
                        shape = RoundedCornerShape(12.dp),
                        spotColor = catColor.copy(alpha = 0.35f)
                    )
                    .background(
                        if (isDragging) Color(0xFF181932) else Color(0xFF101124),
                        RoundedCornerShape(12.dp)
                    )
                    .border(
                        1.dp,
                        if (isDragging) Color(0xFF8B5CF6) else Color(0xFF6D28D9).copy(alpha = 0.22f),
                        RoundedCornerShape(12.dp)
                    )
                    .onGloballyPositioned { coords ->
                        if (!isDragging && coords.size.height > 0) {
                            itemHeightPx = coords.size.height.toFloat()
                        }
                    }
                    .pointerInput(quest.id) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                draggingId = quest.id
                                dragOffsetY = 0f
                                currentOnDragActiveChanged(true)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragOffsetY += dragAmount.y
                            },
                            onDragEnd = {
                                val currentList = currentPinnedQuests
                                val id = draggingId
                                if (id != null) {
                                    val curIndex = currentList.indexOfFirst { it.id == id }
                                    if (curIndex >= 0 && slotDistance > 0f) {
                                        val rawDelta = (dragOffsetY / slotDistance).roundToInt()
                                        val finalTarget = (curIndex + rawDelta).coerceIn(0, currentList.lastIndex)
                                        if (finalTarget != curIndex) {
                                            val mutable = currentList.toMutableList()
                                            val moved = mutable.removeAt(curIndex)
                                            mutable.add(finalTarget, moved)
                                            currentOnReorder(mutable.map { it.id })
                                        }
                                    }
                                }
                                draggingId = null
                                dragOffsetY = 0f
                                currentOnDragActiveChanged(false)
                            },
                            onDragCancel = {
                                draggingId = null
                                dragOffsetY = 0f
                                currentOnDragActiveChanged(false)
                            }
                        )
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Order rank badge
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(catColor.copy(alpha = 0.15f), CircleShape)
                        .border(1.dp, catColor.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#${index + 1}",
                        color = catColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = quest.title,
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = quest.type.name.lowercase().replaceFirstChar { it.uppercase() } + " • +${quest.xpReward} XP",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp
                    )
                }

                // Unpin button (subtle close icon, perfectly centered)
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1B113B).copy(alpha = 0.6f))
                        .border(
                            1.dp,
                            Color(0xFF6D28D9).copy(alpha = 0.35f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable(
                            role = Role.Button,
                            onClick = { onTogglePin(quest.id) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Unpin quest",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ManagePinnedQuestsDialog(
    quests: List<Quest>,
    pinnedQuestIds: List<String>,
    onTogglePin: (String) -> Unit,
    onMovePinned: (String, Boolean) -> Unit = { _, _ -> },
    onReorderPinned: (List<String>) -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isUk = com.example.localization.LocalAppLanguage.current == com.example.localization.AppLanguage.UK || java.util.Locale.getDefault().language == "uk"
    val pinnedQuests = pinnedQuestIds.mapNotNull { id -> quests.find { it.id == id } }
    val unpinnedQuests = quests.filter { !pinnedQuestIds.contains(it.id) }
    var isDraggingInDialog by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 16.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B0C18)),
            border = BorderStroke(1.dp, Color(0xFF6D28D9).copy(alpha = 0.32f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color(0xFF1A1138), CircleShape)
                                .border(1.dp, Color(0xFF6D28D9).copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = null,
                                tint = Color(0xFFA78BFA),
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Column {
                            Text(
                                text = if (isUk) "Керування закріпленими квестами" else "Manage Pinned Quests",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isUk) "${pinnedQuestIds.size}/3 закріплено (макс. 3)" else "${pinnedQuestIds.size}/3 pinned (max 3)",
                                color = if (pinnedQuestIds.size >= 3) Color(0xFFFBBF24) else Color(0xFF8B5CF6),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF15162D))
                            .clickable(role = Role.Button, onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (pinnedQuestIds.size >= 3) {
                    Surface(
                        color = Color(0xFF19142E),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "ℹ️", fontSize = 12.sp)
                            Text(
                                text = if (isUk) "Максимум 3 квести закріплено. Відкріпіть один для заміни." else "Maximum 3 quests pinned. Unpin one to replace.",
                                color = Color(0xFFFBBF24),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                if (quests.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isUk) "Немає активних квестів для закріплення." else "No active quests available to pin.",
                            color = Color(0xFF94A3B8),
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        userScrollEnabled = !isDraggingInDialog,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (pinnedQuests.isNotEmpty()) {
                            item {
                                Text(
                                    text = if (isUk) "ЗАКРІПЛЕНІ (${pinnedQuests.size}/3)" else "PINNED (${pinnedQuests.size}/3)",
                                    color = Color(0xFF8B5CF6),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                                )
                            }
                            item {
                                ManagePinnedQuestsReorderableList(
                                    pinnedQuests = pinnedQuests,
                                    onTogglePin = onTogglePin,
                                    onReorder = onReorderPinned,
                                    onDragActiveChanged = { isDraggingInDialog = it }
                                )
                            }
                        }

                        if (unpinnedQuests.isNotEmpty()) {
                            item {
                                Text(
                                    text = if (isUk) "ДОСТУПНІ КВЕСТИ (${unpinnedQuests.size})" else "AVAILABLE QUESTS (${unpinnedQuests.size})",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                                )
                            }
                            items(unpinnedQuests) { quest ->
                                val catColor = when (quest.type) {
                                    QuestType.WEEKLY -> Color(0xFF38BDF8)
                                    QuestType.MONTHLY -> Color(0xFFA78BFA)
                                    QuestType.SPECIAL -> Color(0xFFFBBF24)
                                    else -> Color(0xFF8B5CF6)
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Color(0xFF101124),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            1.dp,
                                            Color(0xFF6D28D9).copy(alpha = 0.22f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            if (pinnedQuestIds.size >= 3) {
                                                Toast.makeText(context, if (isUk) "Можна закріпити щонайбільше 3 квести" else "Maximum 3 quests can be pinned", Toast.LENGTH_SHORT).show()
                                            } else {
                                                onTogglePin(quest.id)
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(catColor, CircleShape)
                                    )

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = quest.title,
                                            color = Color.White,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val typeNameUk = when (quest.type) {
                                            QuestType.MAIN -> if (isUk) "Головний" else "Main"
                                            QuestType.WEEKLY -> if (isUk) "Тижневий" else "Weekly"
                                            QuestType.MONTHLY -> if (isUk) "Місячний" else "Monthly"
                                            QuestType.SPECIAL -> if (isUk) "Особливий" else "Special"
                                        }
                                        Text(
                                            text = "$typeNameUk • +${quest.xpReward} XP",
                                            color = Color(0xFF94A3B8),
                                            fontSize = 11.sp
                                        )
                                    }

                                    // Pin / Add button (+, perfectly centered)
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (pinnedQuestIds.size < 3) Color(0xFF1B1238) else Color(0xFF141526)
                                            )
                                            .border(
                                                1.dp,
                                                if (pinnedQuestIds.size < 3) Color(0xFF6D28D9).copy(alpha = 0.35f) else Color.Transparent,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable(
                                                role = Role.Button,
                                                onClick = {
                                                    if (pinnedQuestIds.size >= 3) {
                                                        Toast.makeText(context, if (isUk) "Можна закріпити щонайбільше 3 квести" else "Maximum 3 quests can be pinned", Toast.LENGTH_SHORT).show()
                                                    } else {
                                                        onTogglePin(quest.id)
                                                    }
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Pin quest",
                                            tint = if (pinnedQuestIds.size < 3) Color(0xFFA78BFA) else Color(0xFF64748B),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7C3AED),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (isUk) "Готово" else "Done",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}


@Composable
fun CategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0D1B)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF6D28D9).copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(iconColor.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                        .border(1.dp, iconColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = subtitle,
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open",
                tint = Color(0xFF64748B)
            )
        }
    }
}


@Composable
fun QuestListTabContent(
    title: String,
    type: QuestType,
    quests: List<Quest>,
    pinnedQuestIds: List<String> = emptyList(),
    onTogglePinQuest: ((String) -> Unit)? = null,
    onCategoryClick: (String) -> Unit,
    onAddQuest: () -> Unit,
    onQuestClick: (String) -> Unit
) {
    val isUk = com.example.localization.LocalAppLanguage.current == com.example.localization.AppLanguage.UK || java.util.Locale.getDefault().language == "uk"
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isUk) "Активні квести" else "Active Quests",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = onAddQuest,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1B1238),
                    contentColor = Color(0xFFA78BFA)
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFF6D28D9).copy(alpha = 0.35f)),
                modifier = Modifier.height(34.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(14.dp))
                    Text(text = if (isUk) "Додати квест" else "Add Quest", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCategoryClick(type.name.lowercase()) },
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0D1B)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF6D28D9).copy(alpha = 0.22f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (isUk) "Відкрити список: $title" else "Open $title List",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isUk) "Керуйте квестами, переглядайте трекери та отримуйте нагороди." else "Manage quests, view detail trackers, and claim milestones.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open",
                    tint = Color(0xFF8B5CF6)
                )
            }
        }

        if (quests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = if (isUk) "Квестів ще немає." else "No quests added yet.", color = Color(0xFF94A3B8), fontSize = 13.sp)
            }
        } else {
            quests.forEach { quest ->
                QuestItemRow(
                    quest = quest,
                    isPinned = pinnedQuestIds.contains(quest.id),
                    onTogglePin = onTogglePinQuest?.let { { it(quest.id) } },
                    onClick = { onQuestClick(quest.id) }
                )
            }
        }
    }
}


@Composable
fun QuestItemRow(
    quest: Quest,
    isPinned: Boolean = false,
    onTogglePin: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val isUk = com.example.localization.LocalAppLanguage.current == com.example.localization.AppLanguage.UK || java.util.Locale.getDefault().language == "uk"
    val progressPercent = (quest.currentValue / quest.targetValue).coerceIn(0f, 1f)
    val isCompleted = quest.status == QuestStatus.COMPLETED

    val icon = when (quest.targetType.lowercase()) {
        "water" -> Icons.Default.Opacity
        "sleep" -> Icons.Default.Bedtime
        "reading", "read", "book" -> Icons.Default.MenuBook
        "habits", "workout", "exercise" -> Icons.Default.FitnessCenter
        "xp gained" -> Icons.Default.OfflineBolt
        "level" -> Icons.Default.WorkspacePremium
        "streak" -> Icons.Default.LocalFireDepartment
        "code", "coding" -> Icons.Default.Code
        "meditate" -> Icons.Default.SelfImprovement
        "walk", "steps", "running" -> Icons.Default.DirectionsRun
        else -> Icons.Default.Assignment
    }

    val iconColor = when (quest.type) {
        QuestType.WEEKLY -> Color(0xFF38BDF8)
        QuestType.MONTHLY -> Color(0xFFA78BFA)
        QuestType.SPECIAL -> Color(0xFFFBBF24)
        else -> when (quest.targetType.lowercase()) {
            "water" -> Color(0xFF38BDF8)
            "sleep" -> Color(0xFFA78BFA)
            "reading", "read", "book" -> Color(0xFFFBBF24)
            "habits", "workout", "exercise" -> Color(0xFF34D399)
            "xp gained" -> Color(0xFF8B5CF6)
            "level" -> Color(0xFFFBBF24)
            "streak" -> Color(0xFFF87171)
            else -> Color(0xFF8B5CF6)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF0C0D1B)
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) Color(0xFF10B981).copy(alpha = 0.25f) else Color(0xFF6D28D9).copy(alpha = 0.22f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(iconColor.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                            .border(1.dp, iconColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = quest.targetType,
                            tint = iconColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = quest.title,
                            color = Color.White,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (quest.description.isNotEmpty()) {
                            Text(
                                text = quest.description,
                                color = Color(0xFF94A3B8),
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "+${quest.xpReward} XP",
                            color = Color(0xFFA78BFA),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            com.example.ui.components.MonarchCoin(
                                size = 12.dp,
                                glow = true
                            )
                            Text(
                                text = "+${quest.coinReward}",
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (onTogglePin != null && quest.type != QuestType.MAIN) {
                        IconButton(
                            onClick = onTogglePin,
                            modifier = Modifier
                                .size(30.dp)
                                .background(
                                    if (isPinned) Color(0xFF1B113B).copy(alpha = 0.6f) else Color(0xFF14152A),
                                    RoundedCornerShape(8.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isPinned) Color(0xFF6D28D9).copy(alpha = 0.4f) else Color(0xFF271C48),
                                    RoundedCornerShape(8.dp)
                                )
                        ) {
                            Text(
                                text = if (isPinned) "📌" else "📍",
                                fontSize = 13.sp,
                                modifier = if (!isPinned) Modifier.alpha(0.45f) else Modifier
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Uniform thin progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF140E2C))
                ) {
                    if (progressPercent > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressPercent)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    if (isCompleted) {
                                        Brush.horizontalGradient(listOf(Color(0xFF059669), Color(0xFF10B981)))
                                    } else {
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xFF581C87),
                                                iconColor
                                            )
                                        )
                                    }
                                )
                        )
                    }
                }

                Text(
                    text = if (isCompleted) (if (isUk) "Виконано" else "Completed") else "${quest.currentValue.toInt()} / ${quest.targetValue.toInt()}",
                    color = if (isCompleted) Color(0xFF10B981) else Color(0xFF94A3B8),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}


@Composable
fun QuestListScreen(
    title: String,
    type: QuestType,
    quests: List<Quest>,
    pinnedQuestIds: List<String> = emptyList(),
    onTogglePinQuest: ((String) -> Unit)? = null,
    onBack: () -> Unit,
    onAddQuest: () -> Unit,
    onQuestClick: (String) -> Unit
) {
    val isUk = com.example.localization.LocalAppLanguage.current == com.example.localization.AppLanguage.UK || java.util.Locale.getDefault().language == "uk"
    val totalCount = quests.size
    val completedCount = quests.count { it.status == QuestStatus.COMPLETED }
    val progressPercent = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

    val topSafePadding = com.example.ui.components.getTopSafePadding(12.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = topSafePadding, bottom = 8.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(onClick = onAddQuest) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Quest", tint = Color(0xFF00F0FF))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (type == QuestType.WEEKLY || type == QuestType.MONTHLY) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF141F5E)),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFF8D6EFD).copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val bannerTitle = if (type == QuestType.WEEKLY) {
                                    if (isUk) "ТИЖНЕВА НАГОРОДА" else "WEEKLY REWARD"
                                } else {
                                    if (isUk) "МІСЯЧНА НАГОРОДА" else "MONTHLY REWARD"
                                }
                                Text(
                                    text = bannerTitle,
                                    color = Color(0xFF00F0FF),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                val bannerSubtitle = if (isUk) {
                                    "Виконайте всі активні квести цієї категорії, щоб отримати Срібну скриню з бонусними XP та Монетами!"
                                } else {
                                    "Complete all active quests of this category to claim a Silver Chest of bonus XP & Coins!"
                                }
                                Text(
                                    text = bannerSubtitle,
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 13.sp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val countText = if (isUk) "$completedCount / $totalCount виконано" else "$completedCount / $totalCount completed"
                                    Text(
                                        text = countText,
                                        color = Color(0xFF9CA3AF),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${(progressPercent * 100).toInt()}%",
                                        color = Color(0xFF00F0FF),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { progressPercent },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = Color(0xFF8D6EFD),
                                    trackColor = Color(0x22FFFFFF)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(Color(0xFF8D6EFD).copy(alpha = 0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Redeem,
                                        contentDescription = "Chest",
                                        tint = if (progressPercent >= 1.0f) Color(0xFFFFD700) else Color(0xFFC0C0C0),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                val chestStatus = if (progressPercent >= 1.0f) {
                                    if (isUk) "ДОСТУПНО" else "CLAIMABLE"
                                } else {
                                    if (isUk) "ЗАБЛОКОВАНО" else "LOCKED"
                                }
                                Text(
                                    text = chestStatus,
                                    color = if (progressPercent >= 1.0f) Color(0xFFFFD700) else Color(0xFF9CA3AF),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (quests.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val emptyCategoryText = if (isUk) {
                            "У цій категорії немає квестів. Натисніть '+', щоб додати!"
                        } else {
                            "No quests in this category. Click '+' to add one!"
                        }
                        Text(text = emptyCategoryText, color = Color(0xFF9CA3AF), fontSize = 14.sp)
                    }
                }
            } else {
                items(quests) { quest ->
                    QuestItemRow(
                        quest = quest,
                        isPinned = pinnedQuestIds.contains(quest.id),
                        onTogglePin = onTogglePinQuest?.let { { it(quest.id) } },
                        onClick = { onQuestClick(quest.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(110.dp))
            }
        }
    }
}


@Composable
fun QuestDetailsScreen(
    quest: Quest,
    isPinned: Boolean = false,
    onTogglePin: (() -> Unit)? = null,
    onBack: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    onComplete: () -> Unit
) {
    val isUk = com.example.localization.LocalAppLanguage.current == com.example.localization.AppLanguage.UK || java.util.Locale.getDefault().language == "uk"
    val progressPercent = (quest.currentValue / quest.targetValue.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val isCompleted = quest.status == QuestStatus.COMPLETED
    val isReady = quest.isReadyToComplete
    val progressTypeEnum = quest.progressTypeEnum

    val topSafePadding = com.example.ui.components.getTopSafePadding(12.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = topSafePadding, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = if (isUk) "Деталі квесту" else "Quest Details",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onTogglePin != null && quest.type != QuestType.MAIN) {
                    Surface(
                        onClick = onTogglePin,
                        shape = RoundedCornerShape(8.dp),
                        color = if (isPinned) Color(0xFF00F0FF).copy(alpha = 0.2f) else Color(0xFF334155).copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, if (isPinned) Color(0xFF00F0FF) else Color(0xFF475569))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = "📌", fontSize = 13.sp)
                            Text(
                                text = if (isPinned) (if (isUk) "Закріплено" else "Pinned") else (if (isUk) "Закріпити" else "Pin quest"),
                                color = if (isPinned) Color(0xFF00F0FF) else Color(0xFFE2E8F0),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                if (onEdit != null) {
                    IconButton(onClick = onEdit) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Quest", tint = Color(0xFF00F0FF))
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.6f)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, if (isReady) Color(0xFF00F0FF).copy(alpha = 0.6f) else Color(0xFF334155).copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val typeLabel = when (quest.type) {
                        QuestType.MAIN -> if (isUk) "Головний" else "Main"
                        QuestType.WEEKLY -> if (isUk) "Тижневий" else "Weekly"
                        QuestType.MONTHLY -> if (isUk) "Місячний" else "Monthly"
                        QuestType.SPECIAL -> if (isUk) "Особливий" else "Special"
                    }
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF8D6EFD).copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = typeLabel,
                            color = Color(0xFFC084FC),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val statusColor = when {
                        isCompleted -> Color(0xFF34D399)
                        isReady -> Color(0xFF00F0FF)
                        quest.status == QuestStatus.ACTIVE -> Color(0xFF38BDF8)
                        else -> Color(0xFFF87171)
                    }
                    val statusText = when {
                        isCompleted -> if (isUk) "ВИКОНАНО" else "COMPLETED"
                        isReady -> if (isUk) "ГОТОВО ДО НАГОРОДИ" else "READY TO CLAIM"
                        quest.status == QuestStatus.ACTIVE -> if (isUk) "АКТИВНИЙ" else "ACTIVE"
                        else -> quest.status.name
                    }
                    Box(
                        modifier = Modifier
                            .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = statusText,
                            color = statusColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = quest.title,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                if (quest.description.isNotEmpty()) {
                    Text(
                        text = quest.description,
                        color = Color(0xFF9CA3AF),
                        fontSize = 14.sp
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUk) "ПРОГРЕС" else "PROGRESS",
                            color = Color(0xFF00F0FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        val unitSuffix = if (quest.displayUnit.isNotBlank()) " ${quest.displayUnit}" else ""
                        Text(
                            text = "${quest.currentValue.toInt()} / ${quest.targetValue.toInt()}$unitSuffix",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progressPercent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape),
                        color = if (isCompleted) Color(0xFF10B981) else if (isReady) Color(0xFF00F0FF) else Color(0xFF8D6EFD),
                        trackColor = Color(0xFF0F172A)
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.3f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isUk) "ТИП ПРОГРЕСУ" else "PROGRESS TYPE",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = progressTypeEnum.emoji, fontSize = 16.sp)
                    Text(
                        text = progressTypeEnum.localizedTitle(isUk),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = progressTypeEnum.localizedDescription(isUk),
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.3f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isUk) "ТЕГИ ДЛЯ ПІДРАХУНКУ (ФІЛЬТР)" else "COUNTED TAGS (FILTER)",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                if (quest.tags.isEmpty()) {
                    val ptTitle = progressTypeEnum.localizedTitle(isUk)
                    Text(
                        text = if (isUk) "Враховуються всі $ptTitle (без фільтра тегів)." else "Counts all $ptTitle (No tag filter applied).",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        quest.tags.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF8D6EFD).copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = tag,
                                    color = Color(0xFFA78BFA),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.3f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isUk) "НАГОРОДА" else "REWARD",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.OfflineBolt, contentDescription = "XP", tint = Color(0xFF8D6EFD), modifier = Modifier.size(16.dp))
                        Text(text = "+${quest.xpReward} XP", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        com.example.ui.components.MonarchCoin(
                            size = 15.dp,
                            glow = true
                        )
                        val coinWord = if (isUk) "монет" else "Coins"
                        Text(text = "+${quest.coinReward} $coinWord", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    if (quest.chest != RewardChest.NONE) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Redeem,
                                contentDescription = "Chest",
                                tint = when (quest.chest) {
                                    RewardChest.SILVER -> Color(0xFFC0C0C0)
                                    RewardChest.GOLD -> Color(0xFFFFD700)
                                    RewardChest.EPIC -> Color(0xFF9333EA)
                                    else -> Color.White
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            val chestName = when (quest.chest) {
                                RewardChest.NONE -> if (isUk) "Немає" else "None"
                                RewardChest.SILVER -> if (isUk) "Срібна скриня" else "Silver Chest"
                                RewardChest.GOLD -> if (isUk) "Золота скриня" else "Gold Chest"
                                RewardChest.EPIC -> if (isUk) "Епічна скриня" else "Epic Chest"
                            }
                            Text(
                                text = chestName,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.3f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isUk) "ТЕРМІН / ДАТА" else "DURATION LIMIT / DATE",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                val displayDateText = if (quest.type == QuestType.MAIN) {
                    if (com.example.QuestDateHelper.isQuestForTomorrow(quest)) {
                        if (isUk) "ЗАВТРА" else "TOMORROW"
                    } else {
                        if (isUk) "СЬОГОДНІ" else "TODAY"
                    }
                } else quest.durationText
                Text(
                    text = displayDateText,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        quest.characteristic?.let { charKey ->
            val (name, emoji, color) = when (charKey.uppercase()) {
                "STRENGTH" -> Triple(if (isUk) "Сила" else "Strength", "💪", Color(0xFFFF3B30))
                "INTELLIGENCE" -> Triple(if (isUk) "Інтелект" else "Intelligence", "🧠", Color(0xFF007AFF))
                "DISCIPLINE" -> Triple(if (isUk) "Дисципліна" else "Discipline", "🎯", Color(0xFFFFCC00))
                "VITALITY" -> Triple(if (isUk) "Енергія" else "Vitality", "❤️", Color(0xFF34C759))
                "WEALTH" -> Triple(if (isUk) "Багатство" else "Wealth", "💰", Color(0xFFFF9500))
                "CHARISMA" -> Triple(if (isUk) "Харизма" else "Charisma", "👑", Color(0xFFAF52DE))
                else -> Triple(charKey, "⚡", Color(0xFF8D6EFD))
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = emoji, fontSize = 16.sp)
                        Text(
                            text = if (isUk) "ХАРАКТЕРИСТИКА ДЛЯ XP" else "CHARACTERISTIC XP",
                            color = Color(0xFF9CA3AF),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = name,
                        color = color,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (quest.type != QuestType.MAIN && quest.status == QuestStatus.ACTIVE) {
            val buttonColor = if (isReady) Color(0xFF00F0FF) else Color(0xFF10B981)
            val buttonTextColor = if (isReady) Color.Black else Color.White
            Button(
                onClick = onComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("complete_quest_button"),
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (isReady) (if (isUk) "Забрати нагороду і завершити" else "Claim Reward & Complete") else (if (isUk) "Завершити квест" else "Complete Quest"),
                    color = buttonTextColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (onDelete != null) {
            Button(
                onClick = onDelete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(text = if (isUk) "Видалити квест" else "Delete Quest", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(110.dp))
    }
}


@Composable
fun QuestCreatorScreen(
    quest: Quest?,
    onBack: (String) -> Unit,
    onConfirm: (
        title: String,
        type: QuestType,
        description: String,
        targetValue: Float,
        currentValue: Float,
        xpReward: Int,
        coinReward: Int,
        chest: RewardChest,
        targetType: String,
        tags: List<String>,
        durationText: String,
        characteristic: String?,
        targetDate: String?,
        progressType: String,
        unit: String?,
        streakResetMode: String
    ) -> Unit,
    onComplete: (() -> Unit)? = null
) {
    val s = com.example.localization.LocalStrings.current
    val isUk = com.example.localization.LocalAppLanguage.current == com.example.localization.AppLanguage.UK

    var title by remember { mutableStateOf(quest?.title ?: "") }
    var description by remember { mutableStateOf(quest?.description ?: "") }
    var type by remember { mutableStateOf(quest?.type ?: QuestType.MAIN) }
    var targetDateOption by remember {
        mutableStateOf(
            if (quest?.targetDate == QuestDateHelper.getTomorrowDate()) "Tomorrow" else "Today"
        )
    }
    var targetValueString by remember { mutableStateOf(quest?.targetValue?.toInt()?.toString() ?: "10") }
    var currentValueString by remember { mutableStateOf(quest?.currentValue?.toInt()?.toString() ?: "0") }
    var progressType by remember { mutableStateOf(quest?.progressTypeEnum ?: QuestProgressType.TASKS) }
    var unitString by remember { mutableStateOf(quest?.unit ?: "") }
    var streakResetMode by remember { mutableStateOf(quest?.streakResetMode ?: "RESET") }

    var showProgressTypeDialog by remember { mutableStateOf(false) }
    var showResetWarningDialog by remember { mutableStateOf(false) }
    var pendingProgressType by remember { mutableStateOf<QuestProgressType?>(null) }

    var xpRewardString by remember {
        mutableStateOf(
            quest?.xpReward?.toString() ?: when (type) {
                QuestType.MAIN -> "500"
                QuestType.WEEKLY -> "100"
                QuestType.MONTHLY -> "300"
                QuestType.SPECIAL -> "150"
            }
        )
    }
    var coinRewardString by remember {
        mutableStateOf(
            quest?.coinReward?.toString() ?: when (type) {
                QuestType.MAIN -> "200"
                QuestType.WEEKLY -> "30"
                QuestType.MONTHLY -> "100"
                QuestType.SPECIAL -> "50"
            }
        )
    }
    var chest by remember {
        mutableStateOf(
            quest?.chest ?: when (type) {
                QuestType.MAIN -> RewardChest.EPIC
                QuestType.MONTHLY -> RewardChest.GOLD
                QuestType.WEEKLY -> RewardChest.SILVER
                QuestType.SPECIAL -> RewardChest.NONE
            }
        )
    }
    var targetType by remember { mutableStateOf(quest?.targetType ?: "Tasks") }
    var durationText by remember {
        mutableStateOf(
            quest?.durationText ?: when (type) {
                QuestType.MAIN -> s.mainGoal
                QuestType.WEEKLY -> s.daysRemaining
                QuestType.MONTHLY -> s.thirtyDaysRemaining
                QuestType.SPECIAL -> s.noLimit
            }
        )
    }
    var selectedCharacteristic by remember { mutableStateOf(quest?.characteristic) }

    var tags by remember { mutableStateOf(quest?.tags ?: emptyList<String>()) }

    val chests = listOf(RewardChest.NONE, RewardChest.SILVER, RewardChest.GOLD, RewardChest.EPIC)
    var showChestDropdown by remember { mutableStateOf(false) }

    var isProgressExpanded by remember { mutableStateOf(true) }
    var showXpEditDialog by remember { mutableStateOf(false) }
    var showCoinEditDialog by remember { mutableStateOf(false) }

    val txtEditQuest = if (quest != null) s.editQuest else s.createQuest
    val txtBasicInfo = s.basicInformation
    val txtQuestName = s.questName
    val txtQuestNameHint = s.enterQuestName
    val txtDescription = s.descriptionOptional
    val txtDescriptionHint = s.addDescriptionForQuest
    val txtCharacteristics = s.characteristicSix
    val txtProgress = s.progress
    val txtCurrentProgress = s.currentProgress
    val txtReset = s.reset
    val txtTarget = s.target
    val txtRewards = s.rewards
    val txtActions = s.actions
    val txtCompleted = s.completed
    val txtSaveQuest = s.saveQuestBtn
    val txtDeleteQuest = s.deleteQuestBtn

    val attrList = listOf(
        Triple("STRENGTH", s.strengthWithEmoji, Color(0xFFFF3B30)),
        Triple("INTELLIGENCE", s.intelligenceWithEmoji, Color(0xFF007AFF)),
        Triple("DISCIPLINE", s.disciplineWithEmoji, Color(0xFFFFCC00)),
        Triple("VITALITY", s.vitalityWithEmoji, Color(0xFF34C759)),
        Triple("WEALTH", s.wealthWithEmoji, Color(0xFFFF9500)),
        Triple("CHARISMA", s.charismaWithEmoji, Color(0xFFAF52DE))
    )

    if (showResetWarningDialog && pendingProgressType != null) {
        AlertDialog(
            onDismissRequest = { showResetWarningDialog = false },
            title = {
                Text(
                    text = s.changeProgressType,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = s.changeProgressTypeWarning(currentValueString),
                    color = Color(0xFF9CA3AF),
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        progressType = pendingProgressType!!
                        currentValueString = "0"
                        if (progressType == QuestProgressType.FOCUS_TIME && unitString.isEmpty()) unitString = "mins"
                        showResetWarningDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text(s.changeAndReset, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetWarningDialog = false }) {
                    Text(s.cancel, color = Color.White.copy(alpha = 0.7f))
                }
            },
            containerColor = Color(0xFF1E293B)
        )
    }

    if (showProgressTypeDialog) {
        AlertDialog(
            onDismissRequest = { showProgressTypeDialog = false },
            title = {
                Text(
                    text = s.selectProgressType,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val allTypes = listOf(
                        QuestProgressType.TASKS,
                        QuestProgressType.HABITS,
                        QuestProgressType.QUESTS,
                        QuestProgressType.DAYS,
                        QuestProgressType.STREAK,
                        QuestProgressType.FOCUS_TIME,
                        QuestProgressType.QUANTITY,
                        QuestProgressType.MANUAL
                    )
                    allTypes.forEach { pType ->
                        val isSelected = progressType == pType
                        Card(
                            onClick = {
                                val curVal = currentValueString.toFloatOrNull() ?: 0f
                                if (pType != progressType && curVal > 0f) {
                                    pendingProgressType = pType
                                    showProgressTypeDialog = false
                                    showResetWarningDialog = true
                                } else {
                                    progressType = pType
                                    if (pType == QuestProgressType.FOCUS_TIME && unitString.isEmpty()) unitString = "mins"
                                    showProgressTypeDialog = false
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFF8D6EFD).copy(alpha = 0.25f) else Color(0xFF0F172A)
                            ),
                            border = BorderStroke(1.dp, if (isSelected) Color(0xFF8D6EFD) else Color(0xFF334155).copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(text = pType.emoji, fontSize = 22.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pType.getLocalizedTitle(s),
                                        color = if (isSelected) Color(0xFF8D6EFD) else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = pType.getLocalizedDescription(s),
                                        color = Color(0xFF9CA3AF),
                                        fontSize = 11.sp
                                    )
                                }
                                if (isSelected) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color(0xFF8D6EFD), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showProgressTypeDialog = false }) {
                    Text(s.close, color = Color(0xFF8D6EFD))
                }
            },
            containerColor = Color(0xFF1E293B)
        )
    }

    if (showXpEditDialog) {
        var tempXp by remember { mutableStateOf(xpRewardString) }
        AlertDialog(
            onDismissRequest = { showXpEditDialog = false },
            title = { Text(s.xpReward, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tempXp,
                    onValueChange = { tempXp = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF8D6EFD), unfocusedBorderColor = Color(0xFF1D1F30)
                    )
                )
            },
            confirmButton = {
                Button(onClick = { xpRewardString = tempXp; showXpEditDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD))) {
                    Text(s.save, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showXpEditDialog = false }) { Text(s.cancel, color = Color.White.copy(alpha = 0.6f)) }
            },
            containerColor = Color(0xFF12131F)
        )
    }

    if (showCoinEditDialog) {
        var tempCoins by remember { mutableStateOf(coinRewardString) }
        AlertDialog(
            onDismissRequest = { showCoinEditDialog = false },
            title = { Text(s.coinsReward, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tempCoins,
                    onValueChange = { tempCoins = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF8D6EFD), unfocusedBorderColor = Color(0xFF1D1F30)
                    )
                )
            },
            confirmButton = {
                Button(onClick = { coinRewardString = tempCoins; showCoinEditDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD))) {
                    Text(s.save, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCoinEditDialog = false }) { Text(s.cancel, color = Color.White.copy(alpha = 0.6f)) }
            },
            containerColor = Color(0xFF12131F)
        )
    }

    val saveAction = {
        val finalTitle = title.trim().ifEmpty { s.newQuest }
        val targetVal = targetValueString.toFloatOrNull()?.takeIf { it > 0 } ?: 10f
        val currentVal = currentValueString.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
        val xpVal = xpRewardString.toIntOrNull()?.coerceAtLeast(0) ?: (if (type == QuestType.MAIN) 500 else 100)
        val coinVal = coinRewardString.toIntOrNull()?.coerceAtLeast(0) ?: (if (type == QuestType.MAIN) 200 else 50)
        val finalDuration = durationText.trim().ifEmpty {
            when (type) {
                QuestType.MAIN -> s.mainGoal
                QuestType.WEEKLY -> s.daysRemaining
                QuestType.MONTHLY -> s.thirtyDaysRemaining
                QuestType.SPECIAL -> s.noLimit
            }
        }
        val finalTargetType = targetType.trim().ifEmpty { "Tasks" }

        val finalTargetDate = if (type == QuestType.MAIN) {
            if (targetDateOption == "Tomorrow") QuestDateHelper.getTomorrowDate() else QuestDateHelper.getTodayDate()
        } else {
            null
        }

        onConfirm(
            finalTitle,
            type,
            description.trim(),
            targetVal,
            currentVal,
            xpVal,
            coinVal,
            chest,
            finalTargetType,
            tags,
            finalDuration,
            selectedCharacteristic,
            finalTargetDate,
            progressType.name,
            unitString.trim().ifBlank { null },
            streakResetMode
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000).copy(alpha = 0.8f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF090A0F)),
            border = BorderStroke(1.2.dp, Color(0xFF1F2035)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.95f)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = txtEditQuest,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(onClick = { onBack("") }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // --- SECTION 1: Basic Information ---
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFF8D6EFD), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("1", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = Color(0xFF8D6EFD),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(txtBasicInfo, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F101A)),
                        border = BorderStroke(1.dp, Color(0xFF1F2035)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Quest Type Selector (Main, Weekly, Monthly, Special)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    if (isUk) "Тип квесту" else "Quest Type",
                                    color = Color(0xFF8E92B2),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(QuestType.MAIN, QuestType.WEEKLY, QuestType.MONTHLY, QuestType.SPECIAL).forEach { qType ->
                                        val isSelected = type == qType
                                        val typeName = when (qType) {
                                            QuestType.MAIN -> if (isUk) "Головний" else "Main"
                                            QuestType.WEEKLY -> if (isUk) "Тижневий" else "Weekly"
                                            QuestType.MONTHLY -> if (isUk) "Місячний" else "Monthly"
                                            QuestType.SPECIAL -> if (isUk) "Особливий" else "Special"
                                        }
                                        val typeColor = when (qType) {
                                            QuestType.MAIN -> Color(0xFFFFD700)
                                            QuestType.WEEKLY -> Color(0xFF38BDF8)
                                            QuestType.MONTHLY -> Color(0xFFA78BFA)
                                            QuestType.SPECIAL -> Color(0xFFF472B6)
                                        }
                                        Surface(
                                            onClick = {
                                                type = qType
                                                if (quest == null) {
                                                    when (qType) {
                                                        QuestType.MAIN -> {
                                                            xpRewardString = "500"
                                                            coinRewardString = "200"
                                                            chest = RewardChest.EPIC
                                                            durationText = if (isUk) "Головна ціль" else "Main Goal"
                                                        }
                                                        QuestType.WEEKLY -> {
                                                            xpRewardString = "100"
                                                            coinRewardString = "30"
                                                            chest = RewardChest.SILVER
                                                            durationText = if (isUk) "7 днів" else "7 days remaining"
                                                        }
                                                        QuestType.MONTHLY -> {
                                                            xpRewardString = "300"
                                                            coinRewardString = "100"
                                                            chest = RewardChest.GOLD
                                                            durationText = if (isUk) "30 днів" else "30 days remaining"
                                                        }
                                                        QuestType.SPECIAL -> {
                                                            xpRewardString = "150"
                                                            coinRewardString = "50"
                                                            chest = RewardChest.NONE
                                                            durationText = if (isUk) "Без ліміту" else "No limit"
                                                        }
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) typeColor.copy(alpha = 0.2f) else Color(0xFF1E293B).copy(alpha = 0.4f),
                                            border = BorderStroke(1.dp, if (isSelected) typeColor else Color(0xFF334155)),
                                            modifier = Modifier.height(38.dp)
                                        ) {
                                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = typeName,
                                                    color = if (isSelected) typeColor else Color(0xFF9CA3AF),
                                                    fontSize = 13.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Main Quest Today / Tomorrow Selector
                            if (type == QuestType.MAIN) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        if (isUk) "Головний квест для:" else "Main Quest for:",
                                        color = Color(0xFF8E92B2),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFF1E293B).copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        listOf("Today", "Tomorrow").forEach { opt ->
                                            val isSelected = targetDateOption == opt
                                            val label = when (opt) {
                                                "Today" -> if (isUk) "Сьогодні" else "Today"
                                                "Tomorrow" -> if (isUk) "Завтра" else "Tomorrow"
                                                else -> opt
                                            }
                                            Surface(
                                                onClick = { targetDateOption = opt },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isSelected) Color(0xFFFFD700).copy(alpha = 0.25f) else Color.Transparent,
                                                border = if (isSelected) BorderStroke(1.dp, Color(0xFFFFD700)) else null,
                                                modifier = Modifier.weight(1f).height(36.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = label,
                                                        color = if (isSelected) Color(0xFFFFD700) else Color(0xFF9CA3AF),
                                                        fontSize = 13.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Quest Name Field
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(txtQuestName, color = Color(0xFF8E92B2), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { if (it.length <= 60) title = it },
                                    placeholder = { Text(text = txtQuestNameHint, color = Color(0xFF4B5563), fontSize = 13.sp) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFF8D6EFD), unfocusedBorderColor = Color(0xFF1F2035),
                                        focusedContainerColor = Color(0xFF090A0F), unfocusedContainerColor = Color(0xFF090A0F)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "${title.length}/60",
                                    color = Color(0xFF6B7280),
                                    fontSize = 11.sp,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }

                            // Description Field
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(txtDescription, color = Color(0xFF8E92B2), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = description,
                                    onValueChange = { if (it.length <= 120) description = it },
                                    placeholder = { Text(text = txtDescriptionHint, color = Color(0xFF4B5563), fontSize = 13.sp) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFF8D6EFD), unfocusedBorderColor = Color(0xFF1F2035),
                                        focusedContainerColor = Color(0xFF090A0F), unfocusedContainerColor = Color(0xFF090A0F)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(100.dp)
                                )
                                Text(
                                    text = "${description.length}/120",
                                    color = Color(0xFF6B7280),
                                    fontSize = 11.sp,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }

                            // Tags Field
                            TagInputField(
                                tags = tags,
                                onTagsChanged = { tags = it },
                                label = if (isUk) "Теги" else "Tags",
                                placeholder = if (isUk) "Додати тег..." else "Add tags...",
                                accentColor = Color(0xFF8D6EFD),
                                containerColor = Color(0xFF090A0F),
                                borderColor = Color(0xFF1F2035),
                                cornerRadius = 10.dp
                            )

                            // Characteristic selector
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(txtCharacteristics, color = Color(0xFF8E92B2), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val isNoneSelected = selectedCharacteristic == null
                                    Surface(
                                        onClick = { selectedCharacteristic = null },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isNoneSelected) Color(0xFF2A2B3D) else Color(0xFF1E293B).copy(alpha = 0.4f),
                                        border = BorderStroke(1.dp, if (isNoneSelected) Color(0xFF8D6EFD) else Color(0xFF334155)),
                                        modifier = Modifier.height(38.dp)
                                    ) {
                                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                            Text(if (isUk) "Немає" else "None", color = if (isNoneSelected) Color.White else Color(0xFF9CA3AF), fontSize = 13.sp, fontWeight = if (isNoneSelected) FontWeight.Bold else FontWeight.Medium)
                                        }
                                    }
                                    attrList.forEach { (attrKey, label, color) ->
                                        val isSelected = selectedCharacteristic.equals(attrKey, ignoreCase = true)
                                        Surface(
                                            onClick = { selectedCharacteristic = if (isSelected) null else attrKey },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) Color(0xFF2A2B3D) else Color(0xFF1E293B).copy(alpha = 0.4f),
                                            border = BorderStroke(1.dp, if (isSelected) color else Color(0xFF334155)),
                                            modifier = Modifier.height(38.dp)
                                        ) {
                                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                                Text(label, color = if (isSelected) color else Color.White.copy(alpha = 0.8f), fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // --- SECTION 2: Progress ---
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().clickable { isProgressExpanded = !isProgressExpanded }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier.size(28.dp).background(Color(0xFF8D6EFD), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("2", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Icon(imageVector = Icons.Default.TrendingUp, contentDescription = null, tint = Color(0xFF8D6EFD), modifier = Modifier.size(20.dp))
                            Text(txtProgress, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Icon(imageVector = if (isProgressExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = Color.White)
                    }

                    if (isProgressExpanded) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F101A)),
                            border = BorderStroke(1.dp, Color(0xFF1F2035)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // 1. Progress Type Field
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (isUk) "Тип прогресу (Що рахуємо)" else "Progress Type (What to track)",
                                        color = Color(0xFF8E92B2),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Card(
                                        onClick = { showProgressTypeDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF141624)),
                                        border = BorderStroke(1.dp, Color(0xFF8D6EFD).copy(alpha = 0.6f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text(text = progressType.emoji, fontSize = 24.sp)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = progressType.localizedTitle(isUk),
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = progressType.localizedDescription(isUk),
                                                    color = Color(0xFF9CA3AF),
                                                    fontSize = 11.sp
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Default.ChevronRight,
                                                contentDescription = "Select",
                                                tint = Color(0xFF8D6EFD),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }

                                // 2. Specific Config for Progress Type
                                if (progressType == QuestProgressType.QUANTITY) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = if (isUk) "Одиниця виміру" else "Unit Name",
                                            color = Color(0xFF8E92B2),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        OutlinedTextField(
                                            value = unitString,
                                            onValueChange = { unitString = it },
                                            placeholder = { Text(if (isUk) "сторінки, км, повторення, склянки..." else "pages, km, reps, glasses...", color = Color(0xFF4B5563), fontSize = 13.sp) },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                                focusedBorderColor = Color(0xFF8D6EFD), unfocusedBorderColor = Color(0xFF1F2035),
                                                focusedContainerColor = Color(0xFF090A0F), unfocusedContainerColor = Color(0xFF090A0F)
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                } else if (progressType == QuestProgressType.FOCUS_TIME) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = if (isUk) "Одиниця часу" else "Time Unit",
                                            color = Color(0xFF8E92B2),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val timeUnits = listOf("mins" to (if (isUk) "Хвилини" else "Minutes"), "hours" to (if (isUk) "Години" else "Hours"))
                                            timeUnits.forEach { (unitKey, label) ->
                                                val isSelected = unitString == unitKey || (unitString.isEmpty() && unitKey == "mins")
                                                Surface(
                                                    onClick = { unitString = unitKey },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (isSelected) Color(0xFF8D6EFD).copy(alpha = 0.25f) else Color(0xFF1A1C29),
                                                    border = BorderStroke(1.dp, if (isSelected) Color(0xFF8D6EFD) else Color(0xFF334155)),
                                                    modifier = Modifier.weight(1f).height(38.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(label, color = if (isSelected) Color(0xFF8D6EFD) else Color(0xFF9CA3AF), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else if (progressType == QuestProgressType.STREAK) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = if (isUk) "Режим Streak при пропуску" else "Streak Reset Mode",
                                            color = Color(0xFF8E92B2),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val modes = listOf(
                                                "RESET" to (if (isUk) "Скидати при пропуску" else "Reset if broken"),
                                                "KEEP_MAX" to (if (isUk) "Зберігати максимум" else "Keep highest")
                                            )
                                            modes.forEach { (modeKey, label) ->
                                                val isSelected = streakResetMode == modeKey
                                                Surface(
                                                    onClick = { streakResetMode = modeKey },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (isSelected) Color(0xFF8D6EFD).copy(alpha = 0.25f) else Color(0xFF1A1C29),
                                                    border = BorderStroke(1.dp, if (isSelected) Color(0xFF8D6EFD) else Color(0xFF334155)),
                                                    modifier = Modifier.weight(1f).height(38.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(label, color = if (isSelected) Color(0xFF8D6EFD) else Color(0xFF9CA3AF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // 3. Tracking Helper Banner
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF13172A), RoundedCornerShape(8.dp))
                                        .border(1.dp, Color(0xFF222B45), RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                ) {
                                    val ptTitle = progressType.localizedTitle(isUk)
                                    val ruleText = if (tags.isEmpty()) {
                                        if (isUk) "💡 Зараховуються всі об'єкти типу: $ptTitle."
                                        else "💡 Counts all items of type: $ptTitle."
                                    } else {
                                        if (isUk) "💡 Зараховуються $ptTitle з будь-яким із тегів: ${tags.joinToString(", ")} (логіка OR)."
                                        else "💡 Counts $ptTitle matching any tag: ${tags.joinToString(", ")} (OR logic)."
                                    }
                                    Text(
                                        text = ruleText,
                                        color = Color(0xFFA5B4FC),
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )
                                }

                                // 4. Target Field
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    val activeUnit = when {
                                        unitString.isNotBlank() -> unitString
                                        progressType.defaultUnit.isNotBlank() -> progressType.defaultUnit
                                        else -> null
                                    }
                                    val targetLabel = if (activeUnit != null) "$txtTarget ($activeUnit)" else txtTarget
                                    Text(targetLabel, color = Color(0xFF8E92B2), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    OutlinedTextField(
                                        value = targetValueString,
                                        onValueChange = { targetValueString = it },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                            focusedBorderColor = Color(0xFF8D6EFD), unfocusedBorderColor = Color(0xFF1F2035),
                                            focusedContainerColor = Color(0xFF090A0F), unfocusedContainerColor = Color(0xFF090A0F)
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        trailingIcon = { Icon(imageVector = Icons.Default.Adjust, contentDescription = null, tint = Color(0xFF8D6EFD)) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                // 5. Current Progress Adjuster
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(txtCurrentProgress, color = Color(0xFF8E92B2), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier.size(44.dp).background(Color(0xFF1A1C29), CircleShape).clickable {
                                                    val current = currentValueString.toFloatOrNull() ?: 0f
                                                    if (current > 0) currentValueString = (current - 1).toString().removeSuffix(".0")
                                                },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease", tint = Color.White)
                                            }
                                            Text(text = currentValueString, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                                            Box(
                                                modifier = Modifier.size(44.dp).background(Color(0xFF1A1C29), CircleShape).clickable {
                                                    val current = currentValueString.toFloatOrNull() ?: 0f
                                                    currentValueString = (current + 1).toString().removeSuffix(".0")
                                                },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(imageVector = Icons.Default.Add, contentDescription = "Increase", tint = Color.White)
                                            }
                                            Text(text = "/ $targetValueString", color = Color(0xFF6B7280), fontSize = 18.sp, fontWeight = FontWeight.Medium)
                                        }
                                        OutlinedButton(
                                            onClick = { currentValueString = "0" },
                                            border = BorderStroke(1.dp, Color(0xFF8D6EFD).copy(alpha = 0.5f)),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF8D6EFD))
                                        ) {
                                            Text(txtReset)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(-10, -1, 1, 10).forEach { amount ->
                                            Surface(
                                                onClick = {
                                                    val current = currentValueString.toFloatOrNull() ?: 0f
                                                    val newVal = (current + amount).coerceAtLeast(0f)
                                                    currentValueString = newVal.toString().removeSuffix(".0")
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFF1A1C29),
                                                modifier = Modifier.weight(1f).height(36.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(text = if (amount > 0) "+$amount" else "$amount", color = Color(0xFFA78BFA), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                                    ) {
                                        val currentNum = currentValueString.toFloatOrNull() ?: 0f
                                        val targetNum = targetValueString.toFloatOrNull() ?: 1f
                                        val progressPercent = if (targetNum > 0) (currentNum / targetNum).coerceIn(0f, 1f) else 0f
                                        Box(
                                            modifier = Modifier.weight(1f).height(8.dp).background(Color(0xFF1F2035), RoundedCornerShape(4.dp))
                                        ) {
                                            Box(
                                                modifier = Modifier.fillMaxHeight().fillMaxWidth(progressPercent).background(
                                                    brush = Brush.horizontalGradient(colors = listOf(Color(0xFF38BDF8), Color(0xFF00E0FF))),
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                            )
                                        }
                                        Text(
                                            text = "${(progressPercent * 100).toInt()}%",
                                            color = Color(0xFF00E0FF),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // --- SECTION 3: Rewards ---
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier.size(28.dp).background(Color(0xFF8D6EFD), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("3", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Icon(imageVector = Icons.Default.CardGiftcard, contentDescription = null, tint = Color(0xFF8D6EFD), modifier = Modifier.size(20.dp))
                        Text(txtRewards, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F101A)),
                        border = BorderStroke(1.dp, Color(0xFF1F2035)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // XP Card
                            Card(
                                modifier = Modifier.weight(1f).height(95.dp).clickable { showXpEditDialog = true },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF090A0F)),
                                border = BorderStroke(1.dp, Color(0xFF8D6EFD).copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.fillMaxSize().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Text("XP", color = Color(0xFFA78BFA), fontSize = 18.sp, fontWeight = FontWeight.Black)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("+$xpRewardString", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("XP", color = Color(0xFF6B7280), fontSize = 9.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            // Coins Card
                            Card(
                                modifier = Modifier.weight(1f).height(95.dp).clickable { showCoinEditDialog = true },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF090A0F)),
                                border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.fillMaxSize().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    com.example.ui.components.MonarchCoin(size = 26.dp, glow = true)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("+$coinRewardString", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(if (isUk) "Монети" else "Coins", color = Color(0xFF6B7280), fontSize = 9.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            // Chest Card
                            Card(
                                modifier = Modifier.weight(1f).height(95.dp).clickable { showChestDropdown = true },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF090A0F)),
                                border = BorderStroke(1.dp, Color(0xFF1F2035)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.fillMaxSize().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Redeem, contentDescription = null,
                                        tint = when (chest) {
                                            RewardChest.SILVER -> Color(0xFFC0C0C0)
                                            RewardChest.GOLD -> Color(0xFFFFD700)
                                            RewardChest.EPIC -> Color(0xFF9333EA)
                                            else -> Color(0xFF9CA3AF)
                                        },
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val chestLabel = when (chest) {
                                        RewardChest.NONE -> if (isUk) "Немає" else "None"
                                        RewardChest.SILVER -> if (isUk) "Срібна" else "Silver"
                                        RewardChest.GOLD -> if (isUk) "Золота" else "Gold"
                                        RewardChest.EPIC -> if (isUk) "Епічна" else "Epic"
                                    }
                                    Text(chestLabel, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(if (isUk) "Рідкість" else "Rarity", color = Color(0xFF6B7280), fontSize = 9.sp, fontWeight = FontWeight.Medium)
                                }
                                DropdownMenu(
                                    expanded = showChestDropdown,
                                    onDismissRequest = { showChestDropdown = false },
                                    modifier = Modifier.background(Color(0xFF1E293B))
                                ) {
                                    chests.forEach { c ->
                                        val cLabel = when (c) {
                                            RewardChest.NONE -> if (isUk) "Немає" else "None"
                                            RewardChest.SILVER -> if (isUk) "Срібна" else "Silver"
                                            RewardChest.GOLD -> if (isUk) "Золота" else "Gold"
                                            RewardChest.EPIC -> if (isUk) "Епічна" else "Epic"
                                        }
                                        DropdownMenuItem(
                                            text = { Text(text = cLabel, color = Color.White) },
                                            onClick = { chest = c; showChestDropdown = false }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (quest != null) {
                    // --- SECTION 4: Actions ---
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier.size(28.dp).background(Color(0xFF8D6EFD), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("4", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Icon(imageVector = Icons.Default.Bolt, contentDescription = null, tint = Color(0xFF8D6EFD), modifier = Modifier.size(20.dp))
                            Text(txtActions, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val isCompleted = quest.status == QuestStatus.COMPLETED
                            Button(
                                onClick = {
                                    if (!isCompleted) {
                                        onComplete?.invoke()
                                    }
                                },
                                modifier = Modifier.weight(1f).height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = if (isCompleted) Color(0xFF10B981) else Color(0xFF8D6EFD)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.Check, 
                                    contentDescription = null, 
                                    tint = Color.White, 
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isCompleted) txtCompleted else (if (isUk) "Завершити квест" else "Complete Quest"), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            
                            Button(
                                onClick = {
                                    onBack("delete") 
                                },
                                modifier = Modifier.weight(1f).height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(txtDeleteQuest, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                
                // MAIN SAVE BUTTON AT THE BOTTOM
                Button(
                    onClick = { saveAction() },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(txtSaveQuest, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(110.dp))
            }
        }
    }
}







@Composable
fun GlassCategoryPanel(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val isUk = com.example.localization.LocalAppLanguage.current == com.example.localization.AppLanguage.UK || java.util.Locale.getDefault().language == "uk"
    val tabs = listOf(
        "Main" to androidx.compose.material.icons.Icons.Default.GpsFixed,
        "Weekly" to androidx.compose.material.icons.Icons.Outlined.DateRange,
        "Monthly" to androidx.compose.material.icons.Icons.Outlined.CalendarMonth,
        "Special" to androidx.compose.material.icons.Icons.Outlined.Star
    )
    val selectedTabIndex = tabs.indexOfFirst { it.first == selectedCategory }.takeIf { it >= 0 } ?: 0

    val density = androidx.compose.ui.platform.LocalDensity.current
    var containerCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var tabPositions by remember { mutableStateOf(List(tabs.size) { Rect.Zero }) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Color(0xFF0F172A).copy(alpha = 0.45f))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(26.dp)
            )
            .onGloballyPositioned { containerCoords = it }
    ) {
        // Animated Pill
        if (tabPositions.isNotEmpty() && tabPositions[selectedTabIndex] != Rect.Zero) {
            val currentRect = tabPositions[selectedTabIndex]
            val animatedLeft by animateFloatAsState(
                targetValue = currentRect.left,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow), label = "left"
            )
            val animatedRight by animateFloatAsState(
                targetValue = currentRect.right,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow), label = "right"
            )
            val animatedTop by animateFloatAsState(
                targetValue = currentRect.top,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow), label = "top"
            )
            val animatedBottom by animateFloatAsState(
                targetValue = currentRect.bottom,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow), label = "bottom"
            )

            Box(
                modifier = Modifier
                    .offset { IntOffset(animatedLeft.roundToInt(), animatedTop.roundToInt()) }
                    .size(
                        width = with(density) { (animatedRight - animatedLeft).toDp() },
                        height = with(density) { (animatedBottom - animatedTop).toDp() }
                    )
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(24.dp),
                        spotColor = Color(0xFF8D6EFD),
                        ambientColor = Color(0xFF8D6EFD)
                    )
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF8D6EFD), Color(0xFF6366F1))
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
            )
        }

        // Tabs Row
        Row(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, (title, icon) ->
                val isSelected = selectedTabIndex == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onCategorySelected(title)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .onGloballyPositioned { coords ->
                                containerCoords?.let { container ->
                                    if (container.isAttached && coords.isAttached) {
                                        val bounds = container.localBoundingBoxOf(coords)
                                        val newPositions = tabPositions.toMutableList()
                                        newPositions[index] = bounds
                                        tabPositions = newPositions
                                    }
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        val iconColor by animateColorAsState(if (isSelected) Color.White else Color(0xFF8E95A5), label = "iconColor")
                        val textColor by animateColorAsState(if (isSelected) Color.White else Color(0xFF8E95A5), label = "textColor")

                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = iconColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        val displayTitle = when (title) {
                            "Main" -> if (isUk) "Головні" else "Main"
                            "Weekly" -> if (isUk) "Тижневі" else "Weekly"
                            "Monthly" -> if (isUk) "Місячні" else "Monthly"
                            "Special" -> if (isUk) "Особливі" else "Special"
                            else -> title
                        }
                        Text(
                            text = displayTitle,
                            color = textColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Visible
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainQuestHeroCard(
    quest: Quest,
    isTomorrow: Boolean = false,
    onCardClick: () -> Unit,
    onEditClick: () -> Unit,
    onClaimClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isUk = com.example.localization.LocalAppLanguage.current == com.example.localization.AppLanguage.UK || java.util.Locale.getDefault().language == "uk"
    val isCompleted = quest.status == QuestStatus.COMPLETED
    val progressPercent = if (isCompleted) 1f else (quest.currentValue / quest.targetValue.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val isReady = !isCompleted && (progressPercent >= 1f || quest.isReadyToComplete)
    val animatedProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = progressPercent,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 650, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "main_quest_progress"
    )

    // Dynamic motivational text based on quest progress
    val dynamicMotivationalText = when {
        progressPercent >= 1.0f -> if (isUk) "КВЕСТ ВИКОНАНО!" else "QUEST COMPLETE!"
        progressPercent > 0.75f -> if (isUk) "Майже готово. Завершуйте!" else "Almost there. Finish it!"
        progressPercent > 0.50f -> if (isUk) "Продовжуйте в тому ж дусі!" else "Keep going, you're on fire!"
        progressPercent > 0.25f -> if (isUk) "Ви робите успіхи." else "You're making progress."
        else -> if (isUk) "Подорож розпочалась." else "The journey has begun."
    }
    val subtitleText = if (quest.description.isNotBlank()) quest.description else dynamicMotivationalText

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF060512)),
        border = BorderStroke(1.dp, Color(0xFF6D28D9).copy(alpha = 0.45f))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Background Image - shifted to the right to leave space for text
            Image(
                painter = painterResource(id = com.example.R.drawable.bg_main_questquests),
                contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.FillHeight,
                alignment = Alignment.CenterEnd,
                modifier = Modifier
                    .matchParentSize()
                    .align(Alignment.CenterEnd)
                    .graphicsLayer {
                        translationX = size.width * 0.14f
                    }
            )

            // Scrim to make text readable on the left, fading cleanly before the character
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color(0xFF060512),
                            0.38f to Color(0xFF060512).copy(alpha = 0.95f),
                            0.56f to Color(0xFF060512).copy(alpha = 0.35f),
                            0.72f to Color.Transparent,
                            1.0f to Color.Transparent
                        )
                    )
            )

            // Content Column
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Badge + Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .background(Color(0xFF160E2E), CircleShape)
                                .border(1.dp, Color(0xFF6D28D9).copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = "Crown",
                                tint = Color(0xFFA78BFA),
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        val badgeText = if (isTomorrow) {
                            if (isUk) "ГОЛОВНИЙ КВЕСТ (ЗАВТРА)" else "MAIN QUEST (TOMORROW)"
                        } else {
                            if (isUk) "ГОЛОВНИЙ КВЕСТ (СЬОГОДНІ)" else "MAIN QUEST (TODAY)"
                        }
                        Text(
                            text = badgeText,
                            color = Color(0xFF8B5CF6),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp
                        )
                    }

                    // Compact Edit Button
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF130D26).copy(alpha = 0.85f))
                            .border(1.dp, Color(0xFF3B1869).copy(alpha = 0.5f), CircleShape)
                            .clickable(onClick = onEditClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Main Quest",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Title & Subtitle (Proportional font size and spacing)
                Column(
                    modifier = Modifier.fillMaxWidth(0.65f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = quest.title,
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 24.sp,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitleText,
                        color = Color(0xFF94A3B8),
                        fontSize = 12.5.sp,
                        lineHeight = 16.sp,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }

                // Progress Info & Bar (Full width across card, matching reference)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val defaultUnit = if (isUk) " Завдань" else " Tasks"
                        val unitSuffix = if (quest.displayUnit.isNotBlank()) " ${quest.displayUnit}" else defaultUnit
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${if (isCompleted) quest.targetValue.toInt() else quest.currentValue.toInt()}",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "/ ${quest.targetValue.toInt()}$unitSuffix",
                                color = Color(0xFF94A3B8),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 1.dp)
                            )
                        }

                        Text(
                            text = "${(progressPercent * 100).toInt()}%",
                            color = Color(0xFF38BDF8),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }

                    // Progress Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        // Track
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF140E2C))
                        )

                        // Fill
                        if (animatedProgress > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedProgress)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFF581C87),
                                                Color(0xFF38BDF8)
                                            )
                                        )
                                    )
                            )
                        }

                        // Glowing dot
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress.coerceIn(0.02f, 1f)),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(Color(0xFF38BDF8), CircleShape)
                                    .border(1.dp, Color.White, CircleShape)
                            )
                        }
                    }
                }

                // Reward Container (Compact dark inset panel, no border, harmonious integration)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF090618),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = if (isUk) "НАГОРОДА" else "REWARD",
                            color = Color(0xFF645C80),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // XP
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "✦",
                                    color = Color(0xFFA78BFA),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "+${quest.xpReward} XP",
                                    color = Color(0xFFA78BFA),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            // Divider |
                            Text(
                                text = "|",
                                color = Color(0xFF3B2E58),
                                fontSize = 11.sp
                            )

                            // Coins
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                com.example.ui.components.MonarchCoin(
                                    size = 14.dp,
                                    glow = true
                                )
                                val coinWord = if (isUk) "монет" else "Coins"
                                Text(
                                    text = "+${quest.coinReward} $coinWord",
                                    color = Color(0xFFE2E8F0),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            // Divider |
                            val chestToDisplay = if (quest.chest != RewardChest.NONE) quest.chest else RewardChest.EPIC
                            Text(
                                text = "|",
                                color = Color(0xFF3B2E58),
                                fontSize = 11.sp
                            )

                            // Chest
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "🎁",
                                    fontSize = 12.sp
                                )
                                val chestName = when (chestToDisplay) {
                                    RewardChest.NONE -> if (isUk) "Немає" else "None"
                                    RewardChest.SILVER -> if (isUk) "Срібна скриня" else "Silver Chest"
                                    RewardChest.GOLD -> if (isUk) "Золота скриня" else "Gold Chest"
                                    RewardChest.EPIC -> if (isUk) "Епічна скриня" else "Epic Chest"
                                }
                                Text(
                                    text = chestName,
                                    color = Color(0xFFA78BFA),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                // Claim Button
                if (!isCompleted && onClaimClick != null && isReady) {
                    Button(
                        onClick = onClaimClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00F0FF),
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    ) {
                        Text(
                            text = if (isUk) "Забрати нагороду" else "Claim Reward",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
