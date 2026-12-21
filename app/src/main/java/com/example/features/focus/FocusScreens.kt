package com.example.features.focus

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.localization.LocalStrings
import com.example.services.FocusSessionManager
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FocusConfigScreen(
    onBack: () -> Unit,
    onStartSession: (name: String, minutes: Int, category: String) -> Unit
) {
    val s = LocalStrings.current
    val lang by com.example.localization.LanguageManager.currentLanguage.collectAsState()
    val isUk = lang == com.example.localization.AppLanguage.UK
    var sessionName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("General") }
    var selectedDurationMinutes by remember { mutableStateOf(25) }
    var showCustomDialog by remember { mutableStateOf(false) }
    var customMinutesInput by remember { mutableStateOf("30") }

    val presetDurations = listOf(15, 25, 45, 60, 90)
    val categories = remember(isUk) {
        listOf(
            "General" to (if (isUk) "Загальне" else "General"),
            "Reading" to (if (isUk) "Читання" else "Reading"),
            "Czech Learning" to (if (isUk) "Чеська мова" else "Czech Learning"),
            "Study" to (if (isUk) "Навчання" else "Study"),
            "Work" to (if (isUk) "Робота" else "Work")
        )
    }

    Scaffold(
        containerColor = Color(0xFF090A0F),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.displayCutout,
                title = { Text(s.setupFocusSession, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("focus_config_back")) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF090A0F))
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Hero Visual Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(Color(0xFF8B5CF6).copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = Color(0xFFA78BFA),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column {
                        Text(
                            text = s.enterFocusState,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = s.focusDescription,
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Category Selector
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isUk) "Категорія сесії" else "Session Category",
                    color = Color(0xFF9CA3AF),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { (key, label) ->
                        val isSelected = selectedCategory == key
                        val accent = when (key) {
                            "Reading" -> Color(0xFF38BDF8)
                            "Czech Learning" -> Color(0xFFA855F7)
                            "Study" -> Color(0xFF10B981)
                            "Work" -> Color(0xFFF59E0B)
                            else -> Color(0xFF8B5CF6)
                        }
                        Box(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) accent.copy(alpha = 0.24f) else Color(0xFF11121E))
                                .border(
                                    1.dp,
                                    if (isSelected) accent else Color(0xFF1D1F30),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    selectedCategory = key
                                    if (key == "Reading" || key == "Czech Learning") {
                                        if (sessionName.isBlank()) sessionName = key
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("focus_category_${key.lowercase().replace(" ", "_")}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else Color(0xFF9CA3AF),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Session Name Input
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.sessionNameOptional,
                    color = Color(0xFF9CA3AF),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                OutlinedTextField(
                    value = sessionName,
                    onValueChange = { sessionName = it },
                    placeholder = { Text(s.sessionNamePlaceholder, color = Color(0xFF4B5563)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("focus_session_name_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF8B5CF6),
                        unfocusedBorderColor = Color(0xFF1D1F30),
                        focusedContainerColor = Color(0xFF11121E),
                        unfocusedContainerColor = Color(0xFF11121E)
                    ),
                    singleLine = true
                )
            }

            // Duration Choices
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = s.selectDuration,
                    color = Color(0xFF9CA3AF),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )

                // Grid of options
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        presetDurations.take(3).forEach { duration ->
                            val isSelected = selectedDurationMinutes == duration
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0xFF8B5CF6) else Color(0xFF11121E))
                                    .border(1.dp, if (isSelected) Color(0xFFA78BFA) else Color(0xFF1D1F30), RoundedCornerShape(12.dp))
                                    .clickable { selectedDurationMinutes = duration }
                                    .testTag("duration_preset_$duration"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$duration ${s.minutesShort}",
                                    color = if (isSelected) Color.White else Color(0xFF9CA3AF),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        presetDurations.drop(3).forEach { duration ->
                            val isSelected = selectedDurationMinutes == duration
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0xFF8B5CF6) else Color(0xFF11121E))
                                    .border(1.dp, if (isSelected) Color(0xFFA78BFA) else Color(0xFF1D1F30), RoundedCornerShape(12.dp))
                                    .clickable { selectedDurationMinutes = duration }
                                    .testTag("duration_preset_$duration"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$duration ${s.minutesShort}",
                                    color = if (isSelected) Color.White else Color(0xFF9CA3AF),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        // Custom Option
                        val isCustomSelected = !presetDurations.contains(selectedDurationMinutes)
                        Box(
                            modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isCustomSelected) Color(0xFF8B5CF6) else Color(0xFF11121E))
                                    .border(1.dp, if (isCustomSelected) Color(0xFFA78BFA) else Color(0xFF1D1F30), RoundedCornerShape(12.dp))
                                    .clickable { showCustomDialog = true }
                                    .testTag("duration_custom_trigger"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isCustomSelected) "$selectedDurationMinutes ${s.minutesShort}" else s.custom,
                                color = if (isCustomSelected) Color.White else Color(0xFF9CA3AF),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Start Focus Session Button
            Button(
                onClick = { onStartSession(sessionName, selectedDurationMinutes, selectedCategory) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("start_focus_session_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF8B5CF6), Color(0xFF3B82F6))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                        Text(s.startFocusSession, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(110.dp))
        }

        // Custom duration dialog
        if (showCustomDialog) {
            Dialog(onDismissRequest = { showCustomDialog = false }) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF11121E),
                    border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = s.customDuration,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        OutlinedTextField(
                            value = customMinutesInput,
                            onValueChange = { customMinutesInput = it },
                            label = { Text(s.focusMinutes, color = Color(0xFF9CA3AF)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF8B5CF6),
                                unfocusedBorderColor = Color(0xFF1D1F30)
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("custom_duration_input")
                        )
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextButton(onClick = { showCustomDialog = false }) {
                                Text(s.cancel, color = Color(0xFF9CA3AF))
                            }
                            Button(
                                onClick = {
                                    val mins = customMinutesInput.toIntOrNull() ?: 25
                                    if (mins > 0) {
                                        selectedDurationMinutes = mins
                                    }
                                    showCustomDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6))
                            ) {
                                Text(s.save, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveFocusScreen(
    onBackToApp: () -> Unit
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val focusSessionManager = remember { FocusSessionManager.getInstance(context) }
    val activeSessionState by focusSessionManager.activeSession.collectAsState()

    var showRewardDialog by remember { mutableStateOf(false) }
    var earnedXp by remember { mutableStateOf(0) }
    var earnedCoins by remember { mutableStateOf(0) }

    // If activeSessionState is null, show fallback UI or close the screen
    if (activeSessionState == null && !showRewardDialog) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF090A0F)),
            contentAlignment = Alignment.Center
        ) {
            Text(s.unscheduled, color = Color.White)
            LaunchedEffect(Unit) {
                onBackToApp()
            }
        }
        return
    }

    val session = activeSessionState
    val elapsedSeconds = session?.elapsedSeconds ?: 0
    val totalSeconds = (session?.totalDurationMinutes ?: 25) * 60
    val progressFraction = if (totalSeconds > 0) elapsedSeconds.toFloat() / totalSeconds.toFloat() else 0f

    val remainingSeconds = (totalSeconds - elapsedSeconds).coerceAtLeast(0)
    val remMins = remainingSeconds / 60
    val remSecs = remainingSeconds % 60
    val timeFormatted = String.format("%02d:%02d", remMins, remSecs)

    Scaffold(
        containerColor = Color(0xFF090A0F)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToApp, modifier = Modifier.testTag("active_focus_minimize")) {
                    Icon(imageVector = Icons.Default.Minimize, contentDescription = "Minimize Screen", tint = Color.White)
                }
                Text(
                    text = s.focusMode,
                    color = Color(0xFF8B5CF6),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    letterSpacing = 2.sp
                )
                Box(modifier = Modifier.size(48.dp)) // Equalizer placeholder
            }

            // Central Area with Radial Progress Ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(280.dp)
                    .padding(16.dp)
            ) {
                // Background Track Glow Circle
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color(0xFF11121E),
                        radius = size.minDimension / 2
                    )
                    drawCircle(
                        color = Color(0xFF1D1F30),
                        radius = size.minDimension / 2,
                        style = Stroke(width = 12.dp.toPx())
                    )
                }

                // Dynamic Progress Arc
                val animateProgress by animateFloatAsState(
                    targetValue = progressFraction,
                    animationSpec = tween(durationMillis = 500, easing = LinearEasing),
                    label = "Progress"
                )

                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color(0xFF8B5CF6), Color(0xFF00F0FF), Color(0xFF8B5CF6))
                        ),
                        startAngle = -90f,
                        sweepAngle = animateProgress * 360f,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Ticker Content Inside Circle
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = timeFormatted,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 44.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (session?.isPaused == true) s.paused else s.active,
                        color = if (session?.isPaused == true) Color(0xFFEF4444) else Color(0xFF10B981),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Session Name Panel
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = session?.name?.ifBlank { s.focusSession } ?: s.focusSession,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )
                if (!session?.category.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFF8B5CF6).copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = session!!.category,
                            color = Color(0xFFC4B5FD),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = "${s.target}: ${session?.totalDurationMinutes} ${s.minutesShort}",
                    color = Color(0xFF9CA3AF),
                    fontSize = 14.sp
                )
            }

            // Media & Finish Controls Buttons
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (session?.isPaused == true) {
                    // Resume Button
                    Button(
                        onClick = { focusSessionManager.resumeSession() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(70.dp)
                            .testTag("resume_focus_button"),
                        contentPadding = PaddingValues()
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = s.resume, tint = Color.White, modifier = Modifier.size(36.dp))
                    }
                } else {
                    // Pause Button
                    Button(
                        onClick = { focusSessionManager.pauseSession() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(70.dp)
                            .testTag("pause_focus_button"),
                        contentPadding = PaddingValues()
                    ) {
                        Icon(imageVector = Icons.Default.Pause, contentDescription = s.pause, tint = Color.White, modifier = Modifier.size(36.dp))
                    }
                }

                // Finish / Stop Button
                Button(
                    onClick = {
                        focusSessionManager.finishSession { xp, coins ->
                            earnedXp = xp
                            earnedCoins = coins
                            showRewardDialog = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(70.dp)
                        .testTag("finish_focus_button"),
                    contentPadding = PaddingValues()
                ) {
                    Icon(imageVector = Icons.Default.Stop, contentDescription = s.stop, tint = Color.White, modifier = Modifier.size(36.dp))
                }
            }
        }

        // Beautiful Reward Claim overlay dialogue
        if (showRewardDialog) {
            Dialog(onDismissRequest = {
                showRewardDialog = false
                onBackToApp()
            }) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF11121E),
                    border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(Color(0xFF10B981).copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(40.dp))
                        }

                        Text(
                            text = s.focusCompleted,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = s.focusCompletedRewardDesc,
                            color = Color(0xFF9CA3AF),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            // XP reward card
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1D1F30)),
                                border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("XP", color = Color(0xFFA78BFA), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text("+$earnedXp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                                }
                            }

                            // Coin reward card
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1D1F30)),
                                border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(s.coinsEarned.uppercase(), color = Color(0xFFFBBF24), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text("+$earnedCoins", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                                }
                            }
                        }

                        Button(
                            onClick = {
                                showRewardDialog = false
                                onBackToApp()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(s.claimAndReturn, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
