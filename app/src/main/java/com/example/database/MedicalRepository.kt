package com.example.database

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

class MedicalRepository(
    private val medicalDao: MedicalDao
) {
    val profileFlow: Flow<MedicalProfileEntity?> = medicalDao.getProfileFlow()
    val allMedicationsFlow: Flow<List<MedicationEntity>> = medicalDao.getAllMedicationsFlow()
    val activeMedicationsFlow: Flow<List<MedicationEntity>> = medicalDao.getActiveMedicationsFlow()
    val allCheckupsFlow: Flow<List<CheckupEntity>> = medicalDao.getAllCheckupsFlow()
    val nextUpcomingCheckupFlow: Flow<CheckupEntity?> = medicalDao.getAllCheckupsFlow().map { checkups ->
        val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        checkups.filter { it.status != "Completed" && it.status != "Cancelled" && it.date >= todayStr }.minByOrNull { it.date }
            ?: checkups.filter { it.status != "Completed" && it.status != "Cancelled" }.minByOrNull { it.date }
    }
    val allNotesFlow: Flow<List<MedicalNoteEntity>> = medicalDao.getAllNotesFlow()
    val allVitalRecordsFlow: Flow<List<VitalRecordEntity>> = medicalDao.getAllVitalRecordsFlow()

    fun getSymptomsForDate(date: String): Flow<List<SymptomEntryEntity>> =
        medicalDao.getSymptomsByDateFlow(date)

    fun getAllSymptomsFlow(): Flow<List<SymptomEntryEntity>> =
        medicalDao.getAllSymptomsFlow()

    fun getActiveSymptomsFlow(): Flow<List<SymptomEntryEntity>> =
        medicalDao.getActiveSymptomsFlow()

    fun getVitalRecordsByType(type: String): Flow<List<VitalRecordEntity>> =
        medicalDao.getVitalRecordsByTypeFlow(type)

    fun getLatestVitalRecord(type: String): Flow<VitalRecordEntity?> =
        medicalDao.getLatestVitalRecordFlow(type)

    fun getVitalForDate(date: String): Flow<VitalEntryEntity?> =
        medicalDao.getVitalByDateFlow(date)

    suspend fun initializeDefaultsIfNeeded(todayDate: String) = withContext(Dispatchers.IO) {
        val today = LocalDate.now()
        val dtf = DateTimeFormatter.ISO_LOCAL_DATE

        // 1. Initialize Sample Medication if empty
        val existingMeds = medicalDao.getAllMedicationsFlow().firstOrNull() ?: emptyList()
        if (existingMeds.isEmpty()) {
            medicalDao.insertMedication(
                MedicationEntity(
                    id = UUID.randomUUID().toString(),
                    name = "Vitamin D3",
                    dosage = "2000",
                    unit = "IU",
                    frequency = "Once daily",
                    startDate = today.minusDays(12).format(dtf),
                    status = "Active",
                    todayStatus = "Upcoming",
                    notes = "Take in the morning with a meal containing healthy fats",
                    reminderTime = "18:00",
                    isReminderEnabled = true,
                    dataSource = HealthDataSource.MANUAL
                )
            )
        }

        // 2. Initialize Dynamic Checkups (Dentist Oct 18 -> Upcoming, General Checkup -> Completed)
        val existingCheckups = medicalDao.getAllCheckupsFlow().firstOrNull() ?: emptyList()
        val dentistTargetDate = if (today.toString() <= "2026-10-18") "2026-10-18" else today.plusDays(11).format(dtf)
        val existingDentist = existingCheckups.find { it.type.contains("Dentist", ignoreCase = true) }
        if (existingDentist == null) {
            medicalDao.insertCheckup(
                CheckupEntity(
                    id = UUID.randomUUID().toString(),
                    type = "Dentist",
                    date = dentistTargetDate,
                    time = "14:00",
                    doctorOrClinic = "Dental Care Center",
                    notes = "Routine examination and professional cleaning",
                    status = "Upcoming",
                    repeatInterval = "Every 6 months",
                    hasReminder = true,
                    dataSource = HealthDataSource.MANUAL
                )
            )
        } else if (existingDentist.status != "Completed") {
            // Guarantee Dentist is Upcoming with target Oct 18 date per ТЗ
            medicalDao.updateCheckup(
                existingDentist.copy(
                    date = dentistTargetDate,
                    status = "Upcoming"
                )
            )
        }

        val existingPast = existingCheckups.find { it.type.contains("General Checkup", ignoreCase = true) }
        if (existingPast == null) {
            val pastDate = today.minusMonths(2).format(dtf)
            medicalDao.insertCheckup(
                CheckupEntity(
                    id = UUID.randomUUID().toString(),
                    type = "General Checkup",
                    date = pastDate,
                    time = "10:30",
                    doctorOrClinic = "City Medical Clinic",
                    notes = "Annual health checkup and routine blood tests",
                    result = "Completed — All routine markers within healthy limits",
                    status = "Completed",
                    repeatInterval = "Every year",
                    hasReminder = false,
                    dataSource = HealthDataSource.MANUAL
                )
            )
        }

        // 3. Clean up any dummy/placeholder baseline vitals to ensure only real Health Connect / user records are shown
        val dummyNotes = setOf(
            "Morning resting measurement",
            "Normal resting saturation",
            "Deep refreshing sleep",
            "Morning fasted weigh-in",
            "Resting sitting posture"
        )
        val existingVitals = medicalDao.getAllVitalRecordsFlow().firstOrNull() ?: emptyList()
        existingVitals.filter { it.notes in dummyNotes }.forEach {
            medicalDao.deleteVitalRecordById(it.id)
        }

        // 4. Initialize Sample Notes if empty
        val existingNotes = medicalDao.getAllNotesFlow().firstOrNull() ?: emptyList()
        if (existingNotes.isEmpty()) {
            medicalDao.insertNote(
                MedicalNoteEntity(
                    id = UUID.randomUUID().toString(),
                    title = "Blood Work Preparation",
                    text = "Remember to fast for 12 hours prior to the lab test. Drink only still water.",
                    date = todayDate,
                    category = "Laboratory",
                    dataSource = HealthDataSource.MANUAL
                )
            )
            medicalDao.insertNote(
                MedicalNoteEntity(
                    id = UUID.randomUUID().toString(),
                    title = "Dental Care Routine",
                    text = "Flossing daily before sleep. Keep regular follow-up schedule every 6 months.",
                    date = todayDate,
                    category = "Dentistry",
                    dataSource = HealthDataSource.MANUAL
                )
            )
        }

        // 5. Initialize BioCharge Records if empty
        val existingBioCharge = medicalDao.getAllVitalRecordsFlow().firstOrNull()?.filter { it.type == "BIOCHARGE" } ?: emptyList()
        if (existingBioCharge.isEmpty()) {
            val historyValues = listOf(
                Pair(today.minusDays(6), 61),
                Pair(today.minusDays(5), 72),
                Pair(today.minusDays(4), 58),
                Pair(today.minusDays(3), 76),
                Pair(today.minusDays(2), 71),
                Pair(today.minusDays(1), 63),
                Pair(today, 62)
            )
            historyValues.forEach { (date, value) ->
                val dateStr = date.format(dtf)
                medicalDao.insertVitalRecord(
                    VitalRecordEntity(
                        id = UUID.randomUUID().toString(),
                        type = "BIOCHARGE",
                        date = dateStr,
                        time = "10:20",
                        valuePrimary = value.toFloat(),
                        unit = "/100",
                        notes = "Energy & Recovery",
                        dataSource = HealthDataSource.MANUAL,
                        timestamp = date.atTime(10, 20).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                    )
                )
            }
        }
    }

    // BioCharge
    suspend fun insertBioCharge(
        value: Int,
        date: String,
        time: String,
        dataSource: String = HealthDataSource.MANUAL
    ) = withContext(Dispatchers.IO) {
        val cleanValue = value.coerceIn(0, 100)
        medicalDao.insertVitalRecord(
            VitalRecordEntity(
                id = UUID.randomUUID().toString(),
                type = "BIOCHARGE",
                date = date,
                time = time,
                valuePrimary = cleanValue.toFloat(),
                unit = "/100",
                notes = "Energy & Recovery",
                dataSource = dataSource,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    // Symptoms
    suspend fun insertSymptom(symptom: SymptomEntryEntity) = withContext(Dispatchers.IO) {
        medicalDao.insertSymptom(symptom)
    }

    suspend fun updateSymptom(symptom: SymptomEntryEntity) = withContext(Dispatchers.IO) {
        medicalDao.updateSymptom(symptom)
    }

    suspend fun resolveSymptom(id: String) = withContext(Dispatchers.IO) {
        val all = medicalDao.getAllSymptomsFlow().firstOrNull() ?: return@withContext
        val found = all.find { it.id == id } ?: return@withContext
        medicalDao.updateSymptom(found.copy(status = "Resolved"))
    }

    suspend fun deleteSymptom(id: String) = withContext(Dispatchers.IO) {
        medicalDao.deleteSymptomById(id)
    }

    // Medications
    suspend fun insertMedication(med: MedicationEntity) = withContext(Dispatchers.IO) {
        medicalDao.insertMedication(med)
    }

    suspend fun updateMedication(med: MedicationEntity) = withContext(Dispatchers.IO) {
        medicalDao.updateMedication(med)
    }

    suspend fun markMedicationStatus(id: String, status: String, todayDate: String) = withContext(Dispatchers.IO) {
        val med = medicalDao.getMedicationById(id) ?: return@withContext
        medicalDao.updateMedication(
            med.copy(
                todayStatus = status,
                lastActionDate = todayDate
            )
        )
    }

    suspend fun deleteMedication(id: String) = withContext(Dispatchers.IO) {
        medicalDao.deleteMedicationById(id)
    }

    // Checkups
    suspend fun insertCheckup(checkup: CheckupEntity) = withContext(Dispatchers.IO) {
        medicalDao.insertCheckup(checkup)
    }

    suspend fun updateCheckup(checkup: CheckupEntity) = withContext(Dispatchers.IO) {
        medicalDao.updateCheckup(checkup)
    }

    suspend fun completeCheckup(id: String, result: String) = withContext(Dispatchers.IO) {
        val checkup = medicalDao.getCheckupById(id) ?: return@withContext
        medicalDao.updateCheckup(
            checkup.copy(
                status = "Completed",
                result = if (result.isNotBlank()) result else "Completed"
            )
        )
    }

    suspend fun deleteCheckup(id: String) = withContext(Dispatchers.IO) {
        medicalDao.deleteCheckupById(id)
    }

    // Notes
    suspend fun insertNote(note: MedicalNoteEntity) = withContext(Dispatchers.IO) {
        medicalDao.insertNote(note)
    }

    suspend fun updateNote(note: MedicalNoteEntity) = withContext(Dispatchers.IO) {
        medicalDao.updateNote(note)
    }

    suspend fun deleteNote(id: String) = withContext(Dispatchers.IO) {
        medicalDao.deleteNoteById(id)
    }

    // Vital Records
    suspend fun insertVitalRecord(record: VitalRecordEntity) = withContext(Dispatchers.IO) {
        medicalDao.insertVitalRecord(record)
        com.example.services.challenges.ChallengeEventBus.emitMedicalLogged(
            entryId = record.id,
            label = "${record.type}: ${record.valuePrimary} ${record.unit}",
            sleepHours = if (record.type.equals("Sleep", ignoreCase = true)) record.valuePrimary else 0f
        )
    }

    suspend fun insertVitalRecords(records: List<VitalRecordEntity>) = withContext(Dispatchers.IO) {
        medicalDao.insertVitalRecords(records)
        records.firstOrNull { it.type.equals("Sleep", ignoreCase = true) }?.let { rec ->
            com.example.services.challenges.ChallengeEventBus.emitMedicalLogged(
                entryId = rec.id,
                label = "${rec.type}: ${rec.valuePrimary} ${rec.unit}",
                sleepHours = rec.valuePrimary
            )
        }
    }

    suspend fun getAllHealthConnectRecordIds(): Set<String> = withContext(Dispatchers.IO) {
        medicalDao.getAllHealthConnectRecordIds().toSet()
    }

    suspend fun getVitalRecordByHealthConnectId(recordId: String): VitalRecordEntity? = withContext(Dispatchers.IO) {
        medicalDao.getVitalRecordByHealthConnectId(recordId)
    }

    suspend fun getVitalRecordByTypeAndDate(type: String, date: String): VitalRecordEntity? = withContext(Dispatchers.IO) {
        medicalDao.getVitalRecordByTypeAndDate(type, date)
    }

    suspend fun getVitalRecordsByTypeDirect(type: String): List<VitalRecordEntity> = withContext(Dispatchers.IO) {
        medicalDao.getVitalRecordsByTypeDirect(type)
    }

    suspend fun deleteVitalRecord(id: String) = withContext(Dispatchers.IO) {
        medicalDao.deleteVitalRecordById(id)
        com.example.services.challenges.ChallengeEventBus.emitMedicalLogged(
            entryId = "del_$id",
            label = "Vital record removed",
            sleepHours = 0f
        )
    }

    suspend fun addManualSleepEntry(
        dateIso: String,
        hours: Int,
        minutes: Int,
        notes: String = "Manual Sleep Log"
    ): VitalRecordEntity = withContext(Dispatchers.IO) {
        val safeHours = hours.coerceIn(0, 24)
        val safeMinutes = minutes.coerceIn(0, 59)
        val existing = medicalDao.getVitalRecordByTypeAndDate("SLEEP", dateIso)
        val entity = VitalRecordEntity(
            id = existing?.takeIf { it.dataSource == HealthDataSource.MANUAL }?.id ?: UUID.randomUUID().toString(),
            type = "SLEEP",
            date = dateIso,
            time = "08:00",
            valuePrimary = safeHours.toFloat(),
            valueSecondary = safeMinutes.toFloat(),
            unit = "h",
            notes = notes,
            dataSource = HealthDataSource.MANUAL,
            timestamp = System.currentTimeMillis()
        )
        insertVitalRecord(entity)
        entity
    }
}
