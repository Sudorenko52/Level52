package com.example.viewmodels

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.example.BaseViewModel
import com.example.database.*
import com.example.models.AttributeType
import com.example.services.CharacterManager
import com.example.services.HealthConnectAvailability
import com.example.services.HealthConnectManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

enum class MedicalTab(val label: String) {
    OVERVIEW("Overview"),
    SYMPTOMS("Symptoms"),
    CHECKUPS("Checkups"),
    MEDICATIONS("Medications")
}

data class HealthConnectUiState(
    val isAvailable: Boolean = true,
    val isConnected: Boolean = false,
    val lastSyncFormatted: String = "Not synced yet",
    val sourceName: String = "Zepp / Amazfit Active 2",
    val deviceName: String = "Amazfit Active 2",
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
    val grantedPermissions: Set<String> = emptySet()
)

data class MedicalUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val currentTab: MedicalTab = MedicalTab.OVERVIEW,
    val todaySymptoms: List<SymptomEntryEntity> = emptyList(),
    val allSymptoms: List<SymptomEntryEntity> = emptyList(),
    val activeSymptoms: List<SymptomEntryEntity> = emptyList(),
    val resolvedSymptoms: List<SymptomEntryEntity> = emptyList(),
    val medications: List<MedicationEntity> = emptyList(),
    val activeMedications: List<MedicationEntity> = emptyList(),
    val checkups: List<CheckupEntity> = emptyList(),
    val upcomingCheckups: List<CheckupEntity> = emptyList(),
    val pastCheckups: List<CheckupEntity> = emptyList(),
    val nextCheckup: CheckupEntity? = null,
    val notes: List<MedicalNoteEntity> = emptyList(),
    val vitalRecords: List<VitalRecordEntity> = emptyList(),
    val isSettingsOpen: Boolean = false,
    val healthConnect: HealthConnectUiState = HealthConnectUiState()
) {
    val formattedDateHeader: String = run {
        val dtf = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH)
        selectedDate.format(dtf)
    }

    // Latest individual vital metrics for Health Overview & Vitals block
    val latestBioCharge: VitalRecordEntity? = vitalRecords.firstOrNull { it.type == "BIOCHARGE" }
    val bioChargeCurrentValue: Int = latestBioCharge?.valuePrimary?.toInt() ?: 62

    // 7-day BioCharge History
    val bioCharge7DayHistory: List<BioChargeHistoryPoint> = run {
        val dtf = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)
        val isoDtf = DateTimeFormatter.ISO_LOCAL_DATE
        val allBio = vitalRecords.filter { it.type == "BIOCHARGE" }

        (6 downTo 0).map { daysAgo ->
            val dateObj = selectedDate.minusDays(daysAgo.toLong())
            val dateIso = dateObj.format(isoDtf)
            val dayLabel = dateObj.format(dtf)
            val match = allBio.firstOrNull { it.date == dateIso }
            val fallbackVal = when (daysAgo) {
                6 -> 61
                5 -> 72
                4 -> 58
                3 -> 76
                2 -> 71
                1 -> 63
                else -> bioChargeCurrentValue
            }
            val value = match?.valuePrimary?.toInt() ?: fallbackVal
            BioChargeHistoryPoint(
                date = dateIso,
                dayLabel = dayLabel,
                value = value.coerceIn(0, 100),
                isToday = (daysAgo == 0)
            )
        }
    }

    val bioChargeAverage: Int = run {
        if (bioCharge7DayHistory.isNotEmpty()) {
            bioCharge7DayHistory.map { it.value }.average().toInt()
        } else 66
    }

    val bioChargeHighest: Int = run {
        if (bioCharge7DayHistory.isNotEmpty()) {
            bioCharge7DayHistory.maxOf { it.value }
        } else 78
    }

    val bioChargeLowest: Int = run {
        if (bioCharge7DayHistory.isNotEmpty()) {
            bioCharge7DayHistory.minOf { it.value }
        } else 52
    }

    // All sleep records
    val allSleepRecords: List<VitalRecordEntity> = vitalRecords.filter { it.type == "SLEEP" }

    // Latest date with sleep data
    val latestSleepDate: String? = allSleepRecords.firstOrNull()?.date

    // Sleep records for the latest date
    val latestDateSleepSessions: List<VitalRecordEntity> = allSleepRecords.filter { it.date == latestSleepDate }

    // Main sleep session: longest session of the day per ТЗ (e.g. 11h 24m, not a 44m nap)
    val latestMainSleep: VitalRecordEntity? = latestDateSleepSessions.maxByOrNull {
        (it.valuePrimary * 60 + it.valueSecondary).toInt()
    } ?: allSleepRecords.firstOrNull()

    // Nap sessions for that day
    val latestDateNaps: List<VitalRecordEntity> = latestDateSleepSessions.filter { it.id != latestMainSleep?.id }

    // Total nap duration for that day in minutes
    val latestNapTotalMinutes: Int = latestDateNaps.sumOf {
        (it.valuePrimary * 60 + it.valueSecondary).toInt()
    }

    val latestNapDisplayValue: String? = if (latestNapTotalMinutes > 0) {
        val nh = latestNapTotalMinutes / 60
        val nm = latestNapTotalMinutes % 60
        when {
            nh > 0 && nm > 0 -> "${nh}h ${nm}m"
            nh > 0 -> "${nh}h"
            else -> "${nm}m"
        }
    } else null

    // Total sleep for today (main + nap)
    val totalSleepTodayMinutes: Int = run {
        val mainMins = latestMainSleep?.let { (it.valuePrimary * 60 + it.valueSecondary).toInt() } ?: 0
        mainMins + latestNapTotalMinutes
    }

    val totalSleepTodayDisplayValue: String = if (totalSleepTodayMinutes > 0) {
        val th = totalSleepTodayMinutes / 60
        val tm = totalSleepTodayMinutes % 60
        when {
            th > 0 && tm > 0 -> "${th}h ${tm}m"
            th > 0 -> "${th}h"
            else -> "${tm}m"
        }
    } else "No data"

    val latestRestingHr: VitalRecordEntity? = vitalRecords.firstOrNull { it.type == "RESTING_HR" }
    val latestHeartRate: VitalRecordEntity? = vitalRecords.firstOrNull { it.type == "HEART_RATE" }
    val latestSpo2: VitalRecordEntity? = vitalRecords.firstOrNull { it.type == "SPO2" }
    val latestSleep: VitalRecordEntity? = latestMainSleep
    val latestSteps: VitalRecordEntity? = vitalRecords.firstOrNull { it.type == "STEPS" || it.type == "ACTIVITY" }
    val latestCalories: VitalRecordEntity? = vitalRecords.firstOrNull { it.type == "CALORIES" }
    val latestWeight: VitalRecordEntity? = vitalRecords.firstOrNull { it.type == "WEIGHT" }
    val latestBp: VitalRecordEntity? = vitalRecords.firstOrNull { it.type == "BLOOD_PRESSURE" }
    val latestTemp: VitalRecordEntity? = vitalRecords.firstOrNull { it.type == "TEMPERATURE" }
    val latestRespiratoryRate: VitalRecordEntity? = vitalRecords.firstOrNull { it.type == "RESPIRATORY_RATE" }
    val latestHrv: VitalRecordEntity? = vitalRecords.firstOrNull { it.type == "HRV" }
    val latestVo2Max: VitalRecordEntity? = vitalRecords.firstOrNull { it.type == "VO2_MAX" }

    val mainSleepDisplayValue: String = latestMainSleep?.let { sleep ->
        val hours = sleep.valuePrimary.toInt()
        val mins = sleep.valueSecondary.toInt()
        when {
            hours > 0 && mins > 0 -> "${hours}h ${mins}m"
            hours > 0 -> "${hours}h"
            mins > 0 -> "${mins}m"
            else -> null
        }
    } ?: "No data"

    // Direct, real Health Connect values (no mock data; show "No data" if absent)
    // Sleep on Overview card shows total duration of all sleep sessions (including naps) for today per ТЗ
    val sleepDisplayValue: String = if (totalSleepTodayMinutes > 0) {
        totalSleepTodayDisplayValue
    } else mainSleepDisplayValue

    val heartRateDisplayValue: String = latestHeartRate?.let { hr ->
        val bpm = hr.valuePrimary.toInt()
        if (bpm > 0) "$bpm bpm" else null
    } ?: "No data"

    val restingHrDisplayValue: String = latestRestingHr?.let { rhr ->
        val bpm = rhr.valuePrimary.toInt()
        if (bpm > 0) "$bpm bpm" else null
    } ?: "No data"

    val spo2DisplayValue: String = latestSpo2?.let { spo2 ->
        val pct = spo2.valuePrimary.toInt()
        if (pct > 0) "$pct%" else null
    } ?: "No data"

    val stepsDisplayValue: String = latestSteps?.let { st ->
        val steps = st.valuePrimary.toLong()
        if (steps > 0) "%,d".format(Locale.US, steps) else null
    } ?: "No data"

    val caloriesDisplayValue: String = latestCalories?.let { cal ->
        val kcal = cal.valuePrimary.toInt()
        if (kcal > 0) "$kcal kcal" else null
    } ?: run {
        latestSteps?.let { act ->
            val calMatch = Regex("([0-9.]+)\\s*kcal").find(act.notes)
            calMatch?.groupValues?.get(1)?.toFloatOrNull()?.toInt()?.let {
                if (it > 0) "$it kcal" else null
            }
        } ?: "No data"
    }

    val respiratoryRateDisplayValue: String = latestRespiratoryRate?.let { rr ->
        val rate = rr.valuePrimary.toInt()
        if (rate > 0) "$rate rpm" else null
    } ?: "No data"

    val weightDisplayValue: String = latestWeight?.let { wt ->
        val w = wt.valuePrimary
        if (w > 0) {
            if (w % 1.0f == 0f) "${w.toInt()} kg" else "%.1f kg".format(Locale.US, w)
        } else null
    } ?: "No data"

    // Sleep stages parser
    val sleepDeepText: String = run {
        latestSleep?.notes?.let { notes ->
            val deepMatch = Regex("Deep\\s+([^,]+)").find(notes)
            deepMatch?.groupValues?.get(1)?.trim() ?: ""
        } ?: ""
    }

    val sleepRemText: String = run {
        latestSleep?.notes?.let { notes ->
            val remMatch = Regex("REM\\s+([^,]+)").find(notes)
            remMatch?.groupValues?.get(1)?.trim() ?: ""
        } ?: ""
    }

    val sleepLightText: String = run {
        latestSleep?.notes?.let { notes ->
            val lightMatch = Regex("Light\\s+([^,]+)").find(notes)
            lightMatch?.groupValues?.get(1)?.trim() ?: ""
        } ?: ""
    }

    // Heart Rate today range parser
    val heartRateTodayRangeText: String = run {
        latestHeartRate?.let { hr ->
            val min = hr.valueSecondary.toInt()
            val maxMatch = Regex("Range:\\s*(\\d+)–(\\d+)").find(hr.notes)
            if (maxMatch != null) {
                "${maxMatch.groupValues[1]}–${maxMatch.groupValues[2]} bpm"
            } else if (min > 0) {
                "$min–${hr.valuePrimary.toInt()} bpm"
            } else {
                ""
            }
        } ?: ""
    }

    // Activity metrics
    val activityStepsText: String = stepsDisplayValue

    val activityDistanceText: String = run {
        latestSteps?.let { act ->
            if (act.valueSecondary > 0f) "%.1f km".format(Locale.US, act.valueSecondary) else "No data"
        } ?: "No data"
    }

    val activityCaloriesText: String = caloriesDisplayValue

    val symptomsSummaryText: String = if (todaySymptoms.isEmpty()) {
        "No symptoms today"
    } else {
        "${todaySymptoms.size} logged today"
    }

    val medicationsSummaryText: String = if (activeMedications.isEmpty()) {
        "0 active"
    } else {
        val takenCount = activeMedications.count { it.todayStatus == "Taken" }
        if (takenCount == activeMedications.size) {
            "All taken today"
        } else {
            "$takenCount/${activeMedications.size} taken today"
        }
    }

    val checkupSummaryText: String = if (nextCheckup != null) {
        val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val st = nextCheckup.computedStatus(todayStr)
        try {
            val d = LocalDate.parse(nextCheckup.date)
            val f = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)
            val formatted = d.format(f)
            when (st) {
                "Today" -> "Today: ${nextCheckup.type}"
                "Overdue" -> "Overdue: ${nextCheckup.type}"
                else -> "${nextCheckup.type} • $formatted"
            }
        } catch (e: Exception) {
            "${nextCheckup.type} • ${nextCheckup.date}"
        }
    } else {
        "No upcoming checkups"
    }

    val notesSummaryText: String = "${notes.size} notes"
}

@OptIn(ExperimentalCoroutinesApi::class)
class MedicalViewModel(application: Application) : BaseViewModel(application) {

    private val repository = MedicalRepository(
        medicalDao = db.medicalDao()
    )

    val healthConnectManager = HealthConnectManager(
        context = application,
        medicalRepository = repository
    )

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _currentTab = MutableStateFlow(MedicalTab.OVERVIEW)
    private val _isSettingsOpen = MutableStateFlow(false)

    private val _healthConnectState = MutableStateFlow(
        HealthConnectUiState(
            isAvailable = healthConnectManager.checkAvailability() == HealthConnectAvailability.AVAILABLE,
            isConnected = healthConnectManager.isConnected(),
            lastSyncFormatted = healthConnectManager.getLastSyncFormatted(),
            sourceName = healthConnectManager.getSourceName(),
            deviceName = healthConnectManager.getDeviceName()
        )
    )

    private val _dateString = _selectedDate.map { it.format(DateTimeFormatter.ISO_LOCAL_DATE) }

    val allSymptomsFlow = repository.getAllSymptomsFlow()
    val todaySymptomsFlow = _dateString.flatMapLatest { date -> repository.getSymptomsForDate(date) }
    val allMedsFlow = repository.allMedicationsFlow
    val activeMedsFlow = repository.activeMedicationsFlow
    val allCheckupsFlow = repository.allCheckupsFlow
    val nextCheckupFlow = repository.nextUpcomingCheckupFlow
    val allNotesFlow = repository.allNotesFlow
    val allVitalRecordsFlow = repository.allVitalRecordsFlow

    val uiState: StateFlow<MedicalUiState> = combine(
        combine(_selectedDate, _currentTab, _isSettingsOpen, _healthConnectState) { date, tab, settings, hcState ->
            Quadruple(date, tab, settings, hcState)
        },
        combine(todaySymptomsFlow, allSymptomsFlow, allMedsFlow, activeMedsFlow) { ts, asym, meds, activeMeds ->
            SymptomsAndMeds(ts, asym, meds, activeMeds)
        },
        combine(allCheckupsFlow, nextCheckupFlow, allNotesFlow, allVitalRecordsFlow) { checkups, nextCheckup, notes, vitals ->
            CheckupsAndNotes(checkups, nextCheckup, notes, vitals)
        }
    ) { (date, tab, settings, hcState), sm, cn ->
        val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val activeSymptoms = sm.allSymptoms.filter { it.status == "Active" }
        val resolvedSymptoms = sm.allSymptoms.filter { it.status == "Resolved" }

        // Per ТЗ:
        // - майбутній прийом → Upcoming
        // - час настав, але препарат ще не прийнятий → Due
        // - користувач натиснув Taken → ✓ Taken
        // - користувач натиснув Skip → Skipped
        // Після Taken поточна доза не повинна залишатися Upcoming.
        val currentTimeStr = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        val processedActiveMeds = sm.activeMedications.map { med ->
            if (med.lastActionDate == todayStr) {
                // If user took or skipped it today, keep the user action status (Taken or Skipped)
                med
            } else {
                // Not acted today yet: if reminder time has arrived or passed, mark Due; otherwise Upcoming
                val isDue = try {
                    if (med.reminderTime.isNotBlank()) {
                        med.reminderTime <= currentTimeStr
                    } else false
                } catch (e: Exception) { false }

                med.copy(todayStatus = if (isDue) "Due" else "Upcoming")
            }
        }

        // Per ТЗ: Future -> Upcoming, Today -> Today, Past + incomplete -> Overdue, Completed only after manual confirmation.
        val scheduledCheckups = cn.checkups
            .filter { it.status != "Completed" && it.status != "Cancelled" }
            .sortedBy { it.date }
        val pastCheckups = cn.checkups
            .filter { it.status == "Completed" || it.status == "Cancelled" }
            .sortedByDescending { it.date }

        val nextUpcoming = scheduledCheckups.firstOrNull { it.date >= todayStr }
            ?: scheduledCheckups.firstOrNull()

        MedicalUiState(
            selectedDate = date,
            currentTab = tab,
            todaySymptoms = sm.todaySymptoms,
            allSymptoms = sm.allSymptoms,
            activeSymptoms = activeSymptoms,
            resolvedSymptoms = resolvedSymptoms,
            medications = sm.medications,
            activeMedications = processedActiveMeds,
            checkups = cn.checkups,
            upcomingCheckups = scheduledCheckups,
            pastCheckups = pastCheckups,
            nextCheckup = nextUpcoming,
            notes = cn.notes,
            vitalRecords = cn.vitalRecords,
            isSettingsOpen = settings,
            healthConnect = hcState
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        MedicalUiState()
    )

    init {
        viewModelScope.launch {
            val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            repository.initializeDefaultsIfNeeded(todayStr)
            checkAndAutoSyncHealthConnect()
        }
    }

    fun onMedicalScreenOpened() {
        viewModelScope.launch {
            checkAndAutoSyncHealthConnect()
        }
    }

    private suspend fun checkAndAutoSyncHealthConnect() {
        val availability = healthConnectManager.checkAvailability()
        val isAvail = availability == HealthConnectAvailability.AVAILABLE
        val hasPermissions = healthConnectManager.hasAllPermissions()
        val granted = healthConnectManager.getGrantedPermissions()

        _healthConnectState.update {
            it.copy(
                isAvailable = isAvail,
                isConnected = hasPermissions || it.isConnected,
                grantedPermissions = granted
            )
        }

        // Auto-sync if permissions are already present
        if (isAvail && granted.isNotEmpty()) {
            syncHealthConnectNow()
        }
    }

    fun onHealthConnectPermissionsResult(granted: Set<String>) {
        viewModelScope.launch {
            _healthConnectState.update {
                it.copy(
                    grantedPermissions = granted,
                    isConnected = granted.isNotEmpty()
                )
            }
            if (granted.isNotEmpty()) {
                syncHealthConnectNow()
            }
        }
    }

    fun syncHealthConnectNow() {
        viewModelScope.launch {
            _healthConnectState.update { it.copy(isSyncing = true, syncMessage = null) }
            val result = healthConnectManager.syncNow()
            val lastSync = healthConnectManager.getLastSyncFormatted()

            _healthConnectState.update {
                it.copy(
                    isSyncing = false,
                    isConnected = result.isSuccess || it.isConnected,
                    lastSyncFormatted = lastSync,
                    syncMessage = result.message
                )
            }

            // RPG Character Attribute boost on real health milestones
            if (result.isSuccess) {
                // Sleep: 7h+ gives Vitality boost
                result.sleep?.let { sleep ->
                    if (sleep.totalMinutes >= 420) {
                        CharacterManager.getInstance(getApplication()).recordCompletion(
                            title = "Healthy Sleep (7h+)",
                            isTask = true,
                            xpEarned = 15,
                            coinsEarned = 5,
                            characterAttributeString = "Vitality",
                            primaryXp = 15,
                            disciplineXp = 10
                        )
                        addUserXp(15)
                    }
                }

                // Activity: 8,000+ steps gives Discipline & Vitality boost
                result.activity?.let { act ->
                    if (act.steps >= 8000) {
                        CharacterManager.getInstance(getApplication()).recordCompletion(
                            title = "Step Goal Reached (8,000+)",
                            isTask = true,
                            xpEarned = 20,
                            coinsEarned = 10,
                            characterAttributeString = "Discipline",
                            primaryXp = 20,
                            disciplineXp = 20
                        )
                        addUserXp(20)
                    }
                }
            }
        }
    }

    fun selectTab(tab: MedicalTab) {
        _currentTab.value = tab
    }

    fun toggleSettings(open: Boolean) {
        _isSettingsOpen.value = open
    }

    fun previousDay() {
        _selectedDate.value = _selectedDate.value.minusDays(1)
    }

    fun nextDay() {
        _selectedDate.value = _selectedDate.value.plusDays(1)
    }

    fun goToToday() {
        _selectedDate.value = LocalDate.now()
    }

    fun setDate(date: LocalDate) {
        _selectedDate.value = date
    }

    // Symptoms
    fun addSymptom(
        name: String,
        category: String,
        severity: String,
        duration: String,
        notes: String,
        startDate: String,
        time: String
    ) {
        viewModelScope.launch {
            repository.insertSymptom(
                SymptomEntryEntity(
                    id = UUID.randomUUID().toString(),
                    date = startDate,
                    name = name,
                    category = category,
                    intensity = severity,
                    duration = duration,
                    description = notes,
                    time = time,
                    status = "Active",
                    dataSource = HealthDataSource.MANUAL,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun updateSymptom(symptom: SymptomEntryEntity) {
        viewModelScope.launch {
            repository.updateSymptom(symptom)
        }
    }

    fun resolveSymptom(id: String) {
        viewModelScope.launch {
            repository.resolveSymptom(id)
        }
    }

    fun deleteSymptom(id: String) {
        viewModelScope.launch {
            repository.deleteSymptom(id)
        }
    }

    // Medications
    fun addMedication(
        name: String,
        dosage: String,
        unit: String,
        frequency: String,
        reminderTime: String,
        startDate: String,
        endDate: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.insertMedication(
                MedicationEntity(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    dosage = dosage,
                    unit = unit,
                    frequency = frequency,
                    startDate = startDate,
                    endDate = endDate,
                    status = "Active",
                    todayStatus = "Upcoming",
                    notes = notes,
                    reminderTime = reminderTime,
                    isReminderEnabled = true,
                    dataSource = HealthDataSource.MANUAL,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    private suspend fun addUserXp(xpAmount: Int) {
        val user = db.userDao().getUserDirect()
        if (user != null) {
            db.userDao().updateUser(
                user.copy(
                    xp = user.xp + xpAmount,
                    totalXp = user.totalXp + xpAmount,
                    todayXpEarned = user.todayXpEarned + xpAmount
                )
            )
        }
    }

    fun markMedicationTaken(med: MedicationEntity) {
        viewModelScope.launch {
            val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            repository.markMedicationStatus(med.id, "Taken", todayStr)

            // Health Contribution: taking medication fuels Discipline & Vitality
            CharacterManager.getInstance(getApplication()).recordCompletion(
                title = "Medication Taken: ${med.name}",
                isTask = false,
                xpEarned = 15,
                coinsEarned = 5,
                characterAttributeString = "Vitality",
                primaryXp = 10,
                disciplineXp = 10
            )
            addUserXp(15)
        }
    }

    fun skipMedication(med: MedicationEntity) {
        viewModelScope.launch {
            val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            repository.markMedicationStatus(med.id, "Skipped", todayStr)
        }
    }

    fun updateMedication(med: MedicationEntity) {
        viewModelScope.launch {
            repository.updateMedication(med)
        }
    }

    fun deleteMedication(id: String) {
        viewModelScope.launch {
            repository.deleteMedication(id)
        }
    }

    // Checkups
    fun addCheckup(
        type: String,
        date: String,
        time: String,
        doctorOrClinic: String,
        notes: String,
        repeatInterval: String
    ) {
        viewModelScope.launch {
            repository.insertCheckup(
                CheckupEntity(
                    id = UUID.randomUUID().toString(),
                    type = type,
                    date = date,
                    time = time,
                    doctorOrClinic = doctorOrClinic,
                    notes = notes,
                    status = "Upcoming",
                    repeatInterval = repeatInterval,
                    hasReminder = true,
                    dataSource = HealthDataSource.MANUAL,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun completeCheckup(checkup: CheckupEntity, result: String = "") {
        viewModelScope.launch {
            repository.completeCheckup(checkup.id, result)

            // Completing medical checkup awards Discipline XP
            CharacterManager.getInstance(getApplication()).recordCompletion(
                title = "Checkup Completed: ${checkup.type}",
                isTask = false,
                xpEarned = 30,
                coinsEarned = 10,
                characterAttributeString = "Discipline",
                primaryXp = 20,
                disciplineXp = 20
            )
            addUserXp(30)
        }
    }

    fun updateCheckup(checkup: CheckupEntity) {
        viewModelScope.launch {
            repository.updateCheckup(checkup)
        }
    }

    fun deleteCheckup(id: String) {
        viewModelScope.launch {
            repository.deleteCheckup(id)
        }
    }

    // Notes
    fun addNote(title: String, text: String, category: String = "General") {
        viewModelScope.launch {
            val dateStr = _selectedDate.value.format(DateTimeFormatter.ISO_LOCAL_DATE)
            repository.insertNote(
                MedicalNoteEntity(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    text = text,
                    date = dateStr,
                    category = category,
                    dataSource = HealthDataSource.MANUAL,
                    timestamp = System.currentTimeMillis()
                )
            )

            // Logging health note gives Discipline XP
            CharacterManager.getInstance(getApplication()).recordCompletion(
                title = "Health Note Logged: $title",
                isTask = false,
                xpEarned = 5,
                coinsEarned = 2,
                characterAttributeString = "Discipline",
                primaryXp = 5,
                disciplineXp = 5
            )
            addUserXp(5)
        }
    }

    fun updateNote(note: MedicalNoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note)
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            repository.deleteNote(id)
        }
    }

    // Vital Records
    fun addVitalRecord(
        type: String,
        valuePrimary: Float,
        valueSecondary: Float = 0f,
        unit: String,
        date: String,
        time: String,
        notes: String = ""
    ) {
        viewModelScope.launch {
            repository.insertVitalRecord(
                VitalRecordEntity(
                    id = UUID.randomUUID().toString(),
                    type = type,
                    date = date,
                    time = time,
                    valuePrimary = valuePrimary,
                    valueSecondary = valueSecondary,
                    unit = unit,
                    notes = notes,
                    dataSource = HealthDataSource.MANUAL,
                    timestamp = System.currentTimeMillis()
                )
            )

            // Logging vital record gives Discipline & Vitality XP
            CharacterManager.getInstance(getApplication()).recordCompletion(
                title = "Vital Logged: $type",
                isTask = false,
                xpEarned = 10,
                coinsEarned = 5,
                characterAttributeString = "Vitality",
                primaryXp = 5,
                disciplineXp = 5
            )
            addUserXp(10)
        }
    }

    fun deleteVitalRecord(id: String) {
        viewModelScope.launch {
            repository.deleteVitalRecord(id)
        }
    }

    // BioCharge
    fun addBioCharge(value: Int, date: String, time: String) {
        viewModelScope.launch {
            repository.insertBioCharge(
                value = value,
                date = date,
                time = time,
                dataSource = HealthDataSource.MANUAL
            )
            CharacterManager.getInstance(getApplication()).recordCompletion(
                title = "BioCharge Logged: $value/100",
                isTask = false,
                xpEarned = 10,
                coinsEarned = 5,
                characterAttributeString = "Vitality",
                primaryXp = 10,
                disciplineXp = 5
            )
            addUserXp(10)
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

private data class SymptomsAndMeds(
    val todaySymptoms: List<SymptomEntryEntity>,
    val allSymptoms: List<SymptomEntryEntity>,
    val medications: List<MedicationEntity>,
    val activeMedications: List<MedicationEntity>
)

private data class CheckupsAndNotes(
    val checkups: List<CheckupEntity>,
    val nextCheckup: CheckupEntity?,
    val notes: List<MedicalNoteEntity>,
    val vitalRecords: List<VitalRecordEntity>
)
