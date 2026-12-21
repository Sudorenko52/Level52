package com.example.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

object HealthDataSource {
    const val MANUAL = "MANUAL"
    const val HEALTH_CONNECT = "HEALTH_CONNECT"
    const val ZEPP = "ZEPP"
    const val AMAZFIT = "AMAZFIT"
}

data class BioChargeHistoryPoint(
    val date: String,
    val dayLabel: String,
    val value: Int,
    val isToday: Boolean = false
)

@Entity(tableName = "medical_profile")
data class MedicalProfileEntity(
    @PrimaryKey val id: String = "default_profile",
    val healthScore: Int = 82,
    val overallStatus: String = "Good",
    val overallNote: String = "Keep taking care of yourself.",
    val sleepStatus: String = "Good",
    val energyStatus: String = "Good",
    val immunityStatus: String = "Good",
    val respiratoryStatus: String = "Good",
    val mentalHealthStatus: String = "Stable",
    val targetSleepHours: Float = 8.0f,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "symptom_entries")
data class SymptomEntryEntity(
    @PrimaryKey val id: String,
    val date: String, // "YYYY-MM-DD"
    val name: String,
    val intensity: String = "Mild", // "Mild", "Moderate", "Severe"
    val description: String = "",
    val time: String = "12:00",
    val category: String = "General",
    val duration: String = "",
    val status: String = "Active", // "Active", "Resolved"
    val dataSource: String = HealthDataSource.MANUAL,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val dosage: String = "",
    val unit: String = "mg",
    val frequency: String = "Daily",
    val startDate: String,
    val endDate: String = "",
    val status: String = "Active", // "Active", "Completed", "Paused"
    val todayStatus: String = "Upcoming", // "Upcoming", "Taken", "Skipped", "Missed"
    val lastActionDate: String = "",
    val notes: String = "",
    val reminderTime: String = "09:00",
    val isReminderEnabled: Boolean = false,
    val dataSource: String = HealthDataSource.MANUAL,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "checkups")
data class CheckupEntity(
    @PrimaryKey val id: String,
    val type: String, // e.g. "Dentist", "Blood Test", "General Checkup", "Eye", "Specialist"
    val date: String, // "YYYY-MM-DD"
    val time: String = "",
    val doctorOrClinic: String = "",
    val notes: String = "",
    val result: String = "",
    val status: String = "Upcoming", // "Upcoming", "Completed", "Cancelled"
    val repeatInterval: String = "",
    val hasReminder: Boolean = true,
    val dataSource: String = HealthDataSource.MANUAL,
    val createdAt: Long = System.currentTimeMillis()
)

fun CheckupEntity.computedStatus(todayDate: String = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)): String {
    if (this.status == "Completed") return "Completed"
    if (this.status == "Cancelled") return "Cancelled"
    return when {
        this.date > todayDate -> "Upcoming"
        this.date == todayDate -> "Today"
        else -> "Overdue"
    }
}

@Entity(tableName = "medical_notes")
data class MedicalNoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val text: String,
    val date: String,
    val category: String = "General",
    val dataSource: String = HealthDataSource.MANUAL,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "vital_records")
data class VitalRecordEntity(
    @PrimaryKey val id: String,
    val type: String, // "HEART_RATE", "RESTING_HR", "BLOOD_PRESSURE", "SPO2", "TEMPERATURE", "WEIGHT", "RESPIRATORY_RATE", "HRV", "SLEEP", "STEPS", "CALORIES", "EXERCISE", "VO2_MAX"
    val date: String, // "YYYY-MM-DD"
    val time: String = "08:00",
    val valuePrimary: Float,
    val valueSecondary: Float = 0f, // used for diastolic in BP, or minutes in sleep
    val unit: String,
    val notes: String = "",
    val dataSource: String = HealthDataSource.MANUAL,
    val timestamp: Long = System.currentTimeMillis(),
    val healthConnectRecordId: String? = null
)

@Entity(tableName = "vital_entries")
data class VitalEntryEntity(
    @PrimaryKey val id: String,
    val date: String, // "YYYY-MM-DD"
    val restingHr: Int = 62,
    val bloodPressureSys: Int = 120,
    val bloodPressureDia: Int = 80,
    val temperature: Float = 36.6f,
    val weightKg: Float = 75.0f,
    val sleepHours: Float = 7.5f,
    val energyScore: Int = 76,
    val immunityScore: Int = 80,
    val sleepChangePct: Int = 12,
    val energyChangePct: Int = 8,
    val immunityChangePct: Int = 5,
    val hrChangePct: Int = -3,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface MedicalDao {
    // Profile
    @Query("SELECT * FROM medical_profile WHERE id = 'default_profile' LIMIT 1")
    fun getProfileFlow(): Flow<MedicalProfileEntity?>

    @Query("SELECT * FROM medical_profile WHERE id = 'default_profile' LIMIT 1")
    suspend fun getProfileDirect(): MedicalProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: MedicalProfileEntity)

    // Symptoms
    @Query("SELECT * FROM symptom_entries WHERE date = :date ORDER BY timestamp DESC")
    fun getSymptomsByDateFlow(date: String): Flow<List<SymptomEntryEntity>>

    @Query("SELECT * FROM symptom_entries ORDER BY timestamp DESC")
    fun getAllSymptomsFlow(): Flow<List<SymptomEntryEntity>>

    @Query("SELECT * FROM symptom_entries WHERE status = 'Active' ORDER BY timestamp DESC")
    fun getActiveSymptomsFlow(): Flow<List<SymptomEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptom(symptom: SymptomEntryEntity)

    @Update
    suspend fun updateSymptom(symptom: SymptomEntryEntity)

    @Query("DELETE FROM symptom_entries WHERE id = :id")
    suspend fun deleteSymptomById(id: String)

    // Medications
    @Query("SELECT * FROM medications ORDER BY createdAt DESC")
    fun getAllMedicationsFlow(): Flow<List<MedicationEntity>>

    @Query("SELECT * FROM medications WHERE status = 'Active' ORDER BY createdAt DESC")
    fun getActiveMedicationsFlow(): Flow<List<MedicationEntity>>

    @Query("SELECT * FROM medications WHERE id = :id LIMIT 1")
    suspend fun getMedicationById(id: String): MedicationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: MedicationEntity)

    @Update
    suspend fun updateMedication(medication: MedicationEntity)

    @Query("DELETE FROM medications WHERE id = :id")
    suspend fun deleteMedicationById(id: String)

    // Checkups
    @Query("SELECT * FROM checkups ORDER BY date ASC, createdAt DESC")
    fun getAllCheckupsFlow(): Flow<List<CheckupEntity>>

    @Query("SELECT * FROM checkups WHERE status = 'Upcoming' ORDER BY date ASC LIMIT 1")
    fun getNextUpcomingCheckupFlow(): Flow<CheckupEntity?>

    @Query("SELECT * FROM checkups WHERE id = :id LIMIT 1")
    suspend fun getCheckupById(id: String): CheckupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckup(checkup: CheckupEntity)

    @Update
    suspend fun updateCheckup(checkup: CheckupEntity)

    @Query("DELETE FROM checkups WHERE id = :id")
    suspend fun deleteCheckupById(id: String)

    // Notes
    @Query("SELECT * FROM medical_notes ORDER BY timestamp DESC")
    fun getAllNotesFlow(): Flow<List<MedicalNoteEntity>>

    @Query("SELECT * FROM medical_notes WHERE title LIKE '%' || :query || '%' OR text LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchNotesFlow(query: String): Flow<List<MedicalNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: MedicalNoteEntity)

    @Update
    suspend fun updateNote(note: MedicalNoteEntity)

    @Query("DELETE FROM medical_notes WHERE id = :id")
    suspend fun deleteNoteById(id: String)

    // Vital Records
    @Query("SELECT * FROM vital_records ORDER BY timestamp DESC")
    fun getAllVitalRecordsFlow(): Flow<List<VitalRecordEntity>>

    @Query("SELECT * FROM vital_records WHERE type = :type ORDER BY timestamp DESC")
    fun getVitalRecordsByTypeFlow(type: String): Flow<List<VitalRecordEntity>>

    @Query("SELECT * FROM vital_records WHERE type = :type ORDER BY timestamp DESC LIMIT 1")
    fun getLatestVitalRecordFlow(type: String): Flow<VitalRecordEntity?>

    @Query("SELECT * FROM vital_records WHERE type = :type ORDER BY timestamp DESC")
    suspend fun getVitalRecordsByTypeDirect(type: String): List<VitalRecordEntity>

    @Query("SELECT * FROM vital_records WHERE healthConnectRecordId = :recordId LIMIT 1")
    suspend fun getVitalRecordByHealthConnectId(recordId: String): VitalRecordEntity?

    @Query("SELECT * FROM vital_records WHERE type = :type AND date = :date LIMIT 1")
    suspend fun getVitalRecordByTypeAndDate(type: String, date: String): VitalRecordEntity?

    @Query("SELECT healthConnectRecordId FROM vital_records WHERE healthConnectRecordId IS NOT NULL")
    suspend fun getAllHealthConnectRecordIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVitalRecord(record: VitalRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVitalRecords(records: List<VitalRecordEntity>)

    @Query("DELETE FROM vital_records WHERE id = :id")
    suspend fun deleteVitalRecordById(id: String)

    // Legacy vitals
    @Query("SELECT * FROM vital_entries WHERE date = :date LIMIT 1")
    fun getVitalByDateFlow(date: String): Flow<VitalEntryEntity?>

    @Query("SELECT * FROM vital_entries WHERE date = :date LIMIT 1")
    suspend fun getVitalByDateDirect(date: String): VitalEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVital(vital: VitalEntryEntity)

    @Update
    suspend fun updateVital(vital: VitalEntryEntity)
}
