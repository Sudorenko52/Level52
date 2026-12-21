package com.example.features.medical

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.database.CheckupEntity
import com.example.database.MedicationEntity
import com.example.database.MedicalNoteEntity
import com.example.database.SymptomEntryEntity
import com.example.services.HealthConnectManager
import com.example.viewmodels.MedicalTab
import com.example.viewmodels.MedicalUiState
import com.example.viewmodels.MedicalViewModel

@Composable
fun MedicalScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MedicalViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onMedicalScreenOpened()
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        viewModel.onHealthConnectPermissionsResult(granted)
    }

    var showAddVitalDialog by remember { mutableStateOf(false) }
    var selectedVitalTypeForAdd by remember { mutableStateOf("RESTING_HR") }

    var showVitalHistoryDialog by remember { mutableStateOf(false) }
    var selectedVitalTypeForHistory by remember { mutableStateOf("RESTING_HR") }

    var showAddBioChargeDialog by remember { mutableStateOf(false) }
    var showBioChargeDetailDialog by remember { mutableStateOf(false) }

    var showAddSymptomDialog by remember { mutableStateOf(false) }
    var showAddMedDialog by remember { mutableStateOf(false) }
    var showAddCheckupDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showNotesModal by remember { mutableStateOf(false) }

    var selectedMedForDetail by remember { mutableStateOf<MedicationEntity?>(null) }
    var selectedCheckupForDetail by remember { mutableStateOf<CheckupEntity?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MedicalBgColor)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. TOP BRANDING BAR (Identical to LevelUP Nutrition & Home)
            item {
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
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF161426))
                                .border(1.dp, Color(0xFF2E264E), RoundedCornerShape(10.dp))
                                .clickable { onBack() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("👑", fontSize = 13.sp)
                                Text(
                                    text = "LevelUP",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Text(
                                text = "MORE THAN A APP",
                                color = Color(0xFFA78BFA),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "DISCIPLINE",
                            color = Color(0xFF94A3B8),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "BUILDS",
                            color = Color(0xFF94A3B8),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "FREEDOM",
                            color = Color(0xFFA78BFA),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }

            // 2. MEDICAL TITLE BAR
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MedicalHeartEcgIcon(size = 46.dp)
                        Column {
                            Text(
                                text = "MEDICAL",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp
                            )
                            Text(
                                text = "YOUR HEALTH, YOUR DATA",
                                color = Color(0xFFA78BFA),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.toggleSettings(true) },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF161426))
                            .border(1.dp, Color(0xFF2E264E), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Medical Settings",
                            tint = Color(0xFFA78BFA),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 3. TAB BAR (Overview, Symptoms, Checkups, Medications)
            // MANDATORY RULE: "Жодних переносів слів на вкладках — «Medications» має бути в один рядок."
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF131126))
                        .border(1.dp, Color(0xFF2E264E), RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MedicalTab.values().forEach { tab ->
                        val isSelected = uiState.currentTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0xFF7C3AED) else Color.Transparent)
                                .clickable { viewModel.selectTab(tab) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // 4. MAIN BODY BASED ON SELECTED TAB
            when (uiState.currentTab) {
                MedicalTab.OVERVIEW -> {
                    // 1. BIOCHARGE CARD (Energy & Recovery readiness)
                    item {
                        BioChargeCard(
                            currentValue = uiState.bioChargeCurrentValue,
                            onDetailsClick = { showBioChargeDetailDialog = true },
                            onAddClick = { showAddBioChargeDialog = true }
                        )
                    }

                    // 2. HEALTH METRICS (Interactive cards with detailed statistics upon click)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "HEALTH METRICS",
                                    color = Color(0xFFA78BFA),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )

                                Text(
                                    text = "+ Add manually",
                                    color = Color(0xFFC084FC),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        selectedVitalTypeForAdd = "WEIGHT"
                                        showAddVitalDialog = true
                                    }
                                )
                            }

                            // Sleep & Steps
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                VitalMetricCard(
                                    icon = "🌙",
                                    label = "Sleep",
                                    value = uiState.sleepDisplayValue,
                                    onClick = {
                                        selectedVitalTypeForHistory = "SLEEP"
                                        showVitalHistoryDialog = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                VitalMetricCard(
                                    icon = "🚶",
                                    label = "Steps",
                                    value = uiState.stepsDisplayValue,
                                    onClick = {
                                        selectedVitalTypeForHistory = "STEPS"
                                        showVitalHistoryDialog = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Heart Rate & Resting HR
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                VitalMetricCard(
                                    icon = "❤️",
                                    label = "Heart Rate",
                                    value = uiState.heartRateDisplayValue,
                                    onClick = {
                                        selectedVitalTypeForHistory = "HEART_RATE"
                                        showVitalHistoryDialog = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                VitalMetricCard(
                                    icon = "💓",
                                    label = "Resting HR",
                                    value = uiState.restingHrDisplayValue,
                                    onClick = {
                                        selectedVitalTypeForHistory = "RESTING_HR"
                                        showVitalHistoryDialog = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Blood Oxygen & Calories
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                VitalMetricCard(
                                    icon = "🫁",
                                    label = "Blood Oxygen",
                                    value = uiState.spo2DisplayValue,
                                    onClick = {
                                        selectedVitalTypeForHistory = "SPO2"
                                        showVitalHistoryDialog = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                VitalMetricCard(
                                    icon = "🔥",
                                    label = "Calories",
                                    value = uiState.caloriesDisplayValue,
                                    onClick = {
                                        selectedVitalTypeForHistory = "CALORIES"
                                        showVitalHistoryDialog = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Respiratory Rate & Weight
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                VitalMetricCard(
                                    icon = "💨",
                                    label = "Respiratory Rate",
                                    value = uiState.respiratoryRateDisplayValue,
                                    onClick = {
                                        selectedVitalTypeForHistory = "RESPIRATORY_RATE"
                                        showVitalHistoryDialog = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                VitalMetricCard(
                                    icon = "⚖️",
                                    label = "Weight",
                                    value = uiState.weightDisplayValue,
                                    onClick = {
                                        selectedVitalTypeForHistory = "WEIGHT"
                                        showVitalHistoryDialog = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Optional Blood Pressure & Body Temp if recorded
                            if (uiState.latestBp != null || uiState.latestTemp != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val bp = uiState.latestBp
                                    if (bp != null) {
                                        VitalMetricCard(
                                            icon = "🩺",
                                            label = "Blood Pressure",
                                            value = "${bp.valuePrimary.toInt()}/${bp.valueSecondary.toInt()} mmHg",
                                            onClick = {
                                                selectedVitalTypeForHistory = "BLOOD_PRESSURE"
                                                showVitalHistoryDialog = true
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    val temp = uiState.latestTemp
                                    if (temp != null) {
                                        VitalMetricCard(
                                            icon = "🌡️",
                                            label = "Body Temp",
                                            value = "%.1f °C".format(temp.valuePrimary),
                                            onClick = {
                                                selectedVitalTypeForHistory = "TEMPERATURE"
                                                showVitalHistoryDialog = true
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else if (bp != null) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // TODAY SECTION WITH DYNAMIC DATE
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "TODAY",
                                    color = Color(0xFFA78BFA),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChevronLeft,
                                        contentDescription = "Previous Day",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable { viewModel.previousDay() }
                                    )
                                    Text(
                                        text = uiState.formattedDateHeader,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { viewModel.goToToday() }
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "Next Day",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable { viewModel.nextDay() }
                                    )
                                }
                            }

                            // 4 Module Rows
                            MedicalRowItemCard(
                                icon = "📋",
                                title = "Symptoms",
                                subtitle = "Track how you feel",
                                statusText = uiState.symptomsSummaryText,
                                onClick = { viewModel.selectTab(MedicalTab.SYMPTOMS) }
                            )

                            MedicalRowItemCard(
                                icon = "💊",
                                title = "Medications",
                                subtitle = "Manage your medications",
                                statusText = uiState.medicationsSummaryText,
                                onClick = { viewModel.selectTab(MedicalTab.MEDICATIONS) }
                            )

                            MedicalRowItemCard(
                                icon = "🩺",
                                title = "Checkups",
                                subtitle = "Upcoming and past checkups",
                                statusText = uiState.checkupSummaryText,
                                onClick = { viewModel.selectTab(MedicalTab.CHECKUPS) }
                            )

                            MedicalRowItemCard(
                                icon = "📑",
                                title = "Notes",
                                subtitle = "Personal medical notes",
                                statusText = uiState.notesSummaryText,
                                onClick = { showNotesModal = true }
                            )
                        }
                    }

                    // HEALTH CONTRIBUTION CARD (Discipline & Vitality — No water references)
                    item {
                        HealthContributionCard()
                    }

                    // QUICK LOG SECTION
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "QUICK LOG",
                                color = Color(0xFFA78BFA),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                QuickLogButton(
                                    icon = "📋",
                                    label = "+ Symptom",
                                    onClick = { showAddSymptomDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                                QuickLogButton(
                                    icon = "💊",
                                    label = "+ Medication",
                                    onClick = { showAddMedDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                                QuickLogButton(
                                    icon = "❤️",
                                    label = "+ Vital",
                                    onClick = {
                                        selectedVitalTypeForAdd = "RESTING_HR"
                                        showAddVitalDialog = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                QuickLogButton(
                                    icon = "📝",
                                    label = "+ Note",
                                    onClick = { showAddNoteDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // QUOTE BAR
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF100E21)),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFF251E3F))
                        ) {
                            Text(
                                text = "❝ A HEALTHY MIND LIVES IN A HEALTHY BODY. —",
                                color = Color(0xFF94A3B8),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.8.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 16.dp)
                            )
                        }
                    }
                }

                MedicalTab.SYMPTOMS -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ACTIVE SYMPTOMS",
                                color = Color(0xFFA78BFA),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Button(
                                onClick = { showAddSymptomDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("+ Add Symptom", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (uiState.activeSymptoms.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color(0xFF2E264E))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("✨", fontSize = 28.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No active symptoms",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "All clear! Log any sensations or symptoms whenever they arise.",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.5.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(uiState.activeSymptoms, key = { it.id }) { symptom ->
                            SymptomCard(
                                symptom = symptom,
                                onResolve = { viewModel.resolveSymptom(symptom.id) },
                                onDelete = { viewModel.deleteSymptom(symptom.id) }
                            )
                        }
                    }

                    if (uiState.resolvedSymptoms.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "SYMPTOM HISTORY",
                                color = Color(0xFFA78BFA),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        items(uiState.resolvedSymptoms, key = { it.id }) { symptom ->
                            SymptomCard(
                                symptom = symptom,
                                onResolve = {},
                                onDelete = { viewModel.deleteSymptom(symptom.id) }
                            )
                        }
                    }
                }

                MedicalTab.MEDICATIONS -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ACTIVE MEDICATIONS",
                                color = Color(0xFFA78BFA),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Button(
                                onClick = { showAddMedDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("+ Add Medication", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (uiState.activeMedications.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color(0xFF2E264E))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("💊", fontSize = 28.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No active medications",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Track your vitamins, supplements, and prescriptions daily.",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.5.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(uiState.activeMedications, key = { it.id }) { med ->
                            MedicationItemCard(
                                medication = med,
                                onTaken = { viewModel.markMedicationTaken(med) },
                                onSkip = { viewModel.skipMedication(med) },
                                onClick = { selectedMedForDetail = med }
                            )
                        }
                    }
                }

                MedicalTab.CHECKUPS -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SCHEDULED CHECKUPS",
                                color = Color(0xFFA78BFA),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Button(
                                onClick = { showAddCheckupDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("+ Add Checkup", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (uiState.upcomingCheckups.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color(0xFF2E264E))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("🩺", fontSize = 28.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No upcoming checkups",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Schedule preventative doctor visits, dentist visits, and lab tests.",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.5.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(uiState.upcomingCheckups, key = { it.id }) { checkup ->
                            CheckupItemCard(
                                checkup = checkup,
                                onComplete = { viewModel.completeCheckup(checkup) },
                                onClick = { selectedCheckupForDetail = checkup }
                            )
                        }
                    }

                    if (uiState.pastCheckups.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "PAST CHECKUPS & RESULTS",
                                color = Color(0xFFA78BFA),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        items(uiState.pastCheckups, key = { it.id }) { checkup ->
                            CheckupItemCard(
                                checkup = checkup,
                                onComplete = {},
                                onClick = { selectedCheckupForDetail = checkup }
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // DIALOGS & MODALS
        if (showAddVitalDialog) {
            AddVitalDialog(
                initialType = selectedVitalTypeForAdd,
                onDismiss = { showAddVitalDialog = false },
                onSave = { type, val1, val2, unit, date, time, notes ->
                    viewModel.addVitalRecord(type, val1, val2, unit, date, time, notes)
                    showAddVitalDialog = false
                }
            )
        }

        if (showAddSymptomDialog) {
            AddSymptomDialog(
                onDismiss = { showAddSymptomDialog = false },
                onSave = { name, cat, sev, dur, notes, start, time ->
                    viewModel.addSymptom(name, cat, sev, dur, notes, start, time)
                    showAddSymptomDialog = false
                }
            )
        }

        if (showAddMedDialog) {
            AddMedicationDialog(
                onDismiss = { showAddMedDialog = false },
                onSave = { name, dose, unit, freq, time, start, end, notes ->
                    viewModel.addMedication(name, dose, unit, freq, time, start, end, notes)
                    showAddMedDialog = false
                }
            )
        }

        if (showAddCheckupDialog) {
            AddCheckupDialog(
                onDismiss = { showAddCheckupDialog = false },
                onSave = { type, date, time, doc, notes, repeat ->
                    viewModel.addCheckup(type, date, time, doc, notes, repeat)
                    showAddCheckupDialog = false
                }
            )
        }

        if (showAddNoteDialog) {
            AddNoteDialog(
                onDismiss = { showAddNoteDialog = false },
                onSave = { title, text, cat ->
                    viewModel.addNote(title, text, cat)
                    showAddNoteDialog = false
                }
            )
        }

        if (showNotesModal) {
            MedicalNotesListModal(
                notes = uiState.notes,
                onDismiss = { showNotesModal = false },
                onAddNote = { showAddNoteDialog = true },
                onDeleteNote = { viewModel.deleteNote(it) }
            )
        }

        selectedMedForDetail?.let { med ->
            MedicationDetailDialog(
                medication = med,
                onDismiss = { selectedMedForDetail = null },
                onTaken = {
                    viewModel.markMedicationTaken(med)
                    selectedMedForDetail = null
                },
                onSkip = {
                    viewModel.skipMedication(med)
                    selectedMedForDetail = null
                },
                onDelete = {
                    viewModel.deleteMedication(med.id)
                    selectedMedForDetail = null
                }
            )
        }

        selectedCheckupForDetail?.let { checkup ->
            CheckupDetailDialog(
                checkup = checkup,
                onDismiss = { selectedCheckupForDetail = null },
                onComplete = { result ->
                    viewModel.completeCheckup(checkup, result)
                    selectedCheckupForDetail = null
                },
                onDelete = {
                    viewModel.deleteCheckup(checkup.id)
                    selectedCheckupForDetail = null
                }
            )
        }

        if (uiState.isSettingsOpen) {
            MedicalSettingsDialog(
                healthConnectState = uiState.healthConnect,
                onSyncNow = { viewModel.syncHealthConnectNow() },
                onRequestPermissions = { permissionsLauncher.launch(HealthConnectManager.REQUIRED_PERMISSIONS) },
                onDismiss = { viewModel.toggleSettings(false) }
            )
        }

        if (showAddBioChargeDialog) {
            AddBioChargeDialog(
                initialValue = uiState.bioChargeCurrentValue,
                onDismiss = { showAddBioChargeDialog = false },
                onSave = { value, date, time ->
                    viewModel.addBioCharge(value, date, time)
                    showAddBioChargeDialog = false
                }
            )
        }

        if (showBioChargeDetailDialog) {
            BioChargeDetailDialog(
                currentValue = uiState.bioChargeCurrentValue,
                history = uiState.bioCharge7DayHistory,
                average = uiState.bioChargeAverage,
                highest = uiState.bioChargeHighest,
                lowest = uiState.bioChargeLowest,
                onAddClick = {
                    showBioChargeDetailDialog = false
                    showAddBioChargeDialog = true
                },
                onDismiss = { showBioChargeDetailDialog = false }
            )
        }

        if (showVitalHistoryDialog) {
            VitalHistoryDialog(
                vitalType = selectedVitalTypeForHistory,
                uiState = uiState,
                allRecords = uiState.vitalRecords,
                onAddClick = {
                    showVitalHistoryDialog = false
                    selectedVitalTypeForAdd = selectedVitalTypeForHistory
                    showAddVitalDialog = true
                },
                onDeleteRecord = { viewModel.deleteVitalRecord(it) },
                onDismiss = { showVitalHistoryDialog = false }
            )
        }
    }
}

// NOTES LIST MODAL
@Composable
private fun MedicalNotesListModal(
    notes: List<MedicalNoteEntity>,
    onDismiss: () -> Unit,
    onAddNote: () -> Unit,
    onDeleteNote: (String) -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF2E264E))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Medical Notes",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = onAddNote,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("+ Add Note", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (notes.isEmpty()) {
                    Text(
                        text = "No medical notes recorded yet.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(notes, key = { it.id }) { note ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1733)),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF2E264E))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = note.title,
                                            color = Color.White,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = formatCheckupDate(note.date),
                                            color = Color(0xFFA78BFA),
                                            fontSize = 10.5.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = note.text,
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 11.5.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Text(
                                            text = "Delete",
                                            color = Color(0xFFEF4444),
                                            fontSize = 11.sp,
                                            modifier = Modifier.clickable { onDeleteNote(note.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF332A59)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close", color = Color.White)
                }
            }
        }
    }
}
