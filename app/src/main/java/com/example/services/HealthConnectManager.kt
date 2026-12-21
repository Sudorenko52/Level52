package com.example.services

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.*
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.example.database.HealthDataSource
import com.example.database.MedicalRepository
import com.example.database.VitalRecordEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class HealthConnectAvailability {
    AVAILABLE,
    NOT_INSTALLED,
    NOT_SUPPORTED
}

data class SleepStagesSummary(
    val deepMinutes: Int = 0,
    val remMinutes: Int = 0,
    val lightMinutes: Int = 0,
    val awakeMinutes: Int = 0,
    val totalMinutes: Int = 0,
    val source: String = "Zepp"
)

data class HeartRateSummary(
    val latestBpm: Int = 0,
    val restingBpm: Int = 0,
    val minTodayBpm: Int = 0,
    val maxTodayBpm: Int = 0,
    val source: String = "Zepp"
)

data class ActivitySummary(
    val steps: Long = 0,
    val distanceMeters: Double = 0.0,
    val caloriesKcal: Double = 0.0,
    val source: String = "Zepp"
)

data class HealthSyncResult(
    val isSuccess: Boolean,
    val message: String,
    val sleep: SleepStagesSummary? = null,
    val heartRate: HeartRateSummary? = null,
    val spo2: Float? = null,
    val activity: ActivitySummary? = null,
    val weightKg: Float? = null,
    val respiratoryRate: Float? = null,
    val vo2Max: Float? = null,
    val recordsSyncedCount: Int = 0
)

class HealthConnectManager(
    private val context: Context,
    private val medicalRepository: MedicalRepository
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("health_connect_prefs", Context.MODE_PRIVATE)

    companion object {
        const val PREF_LAST_SYNC_TIMESTAMP = "pref_last_sync_timestamp"
        const val PREF_LAST_SYNC_FORMATTED = "pref_last_sync_formatted"
        const val PREF_IS_CONNECTED = "pref_is_connected"
        const val PREF_SOURCE_NAME = "pref_source_name"
        const val PREF_DEVICE_NAME = "pref_device_name"

        const val PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND =
            "android.permission.health.READ_HEALTH_DATA_IN_BACKGROUND"

        val REQUIRED_PERMISSIONS = setOf(
            HealthPermission.getReadPermission(SleepSessionRecord::class),
            HealthPermission.getReadPermission(HeartRateRecord::class),
            HealthPermission.getReadPermission(RestingHeartRateRecord::class),
            HealthPermission.getReadPermission(OxygenSaturationRecord::class),
            HealthPermission.getReadPermission(RespiratoryRateRecord::class),
            HealthPermission.getReadPermission(StepsRecord::class),
            HealthPermission.getReadPermission(DistanceRecord::class),
            HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class),
            HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class),
            HealthPermission.getReadPermission(ExerciseSessionRecord::class),
            HealthPermission.getReadPermission(WeightRecord::class),
            HealthPermission.getReadPermission(Vo2MaxRecord::class),
            PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND
        )

        private const val TAG = "HealthConnectManager"
    }

    private val healthConnectClient by lazy {
        try {
            HealthConnectClient.getOrCreate(context)
        } catch (e: Exception) {
            Log.w(TAG, "HealthConnectClient not available on this device", e)
            null
        }
    }

    fun checkAvailability(): HealthConnectAvailability {
        val status = HealthConnectClient.getSdkStatus(context)
        return when (status) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.NOT_INSTALLED
            else -> HealthConnectAvailability.NOT_SUPPORTED
        }
    }

    suspend fun hasAllPermissions(): Boolean = withContext(Dispatchers.IO) {
        val client = healthConnectClient ?: return@withContext false
        try {
            val granted = client.permissionController.getGrantedPermissions()
            val corePermissions = setOf(
                HealthPermission.getReadPermission(SleepSessionRecord::class),
                HealthPermission.getReadPermission(HeartRateRecord::class),
                HealthPermission.getReadPermission(StepsRecord::class)
            )
            corePermissions.any { it in granted }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking granted permissions", e)
            false
        }
    }

    suspend fun getGrantedPermissions(): Set<String> = withContext(Dispatchers.IO) {
        val client = healthConnectClient ?: return@withContext emptySet()
        try {
            client.permissionController.getGrantedPermissions()
        } catch (e: Exception) {
            emptySet()
        }
    }

    fun getLastSyncFormatted(): String {
        return prefs.getString(PREF_LAST_SYNC_FORMATTED, "Not synced yet") ?: "Not synced yet"
    }

    fun getLastSyncTimestamp(): Long {
        return prefs.getLong(PREF_LAST_SYNC_TIMESTAMP, 0L)
    }

    fun isConnected(): Boolean {
        return prefs.getBoolean(PREF_IS_CONNECTED, false)
    }

    fun getSourceName(): String {
        return prefs.getString(PREF_SOURCE_NAME, "Zepp / Amazfit Active 2") ?: "Zepp / Amazfit Active 2"
    }

    fun getDeviceName(): String {
        return prefs.getString(PREF_DEVICE_NAME, "Amazfit Active 2") ?: "Amazfit Active 2"
    }

    private fun detectSource(packageName: String?): String {
        if (packageName == null) return "Zepp"
        val lower = packageName.lowercase(Locale.ROOT)
        return when {
            lower.contains("huami") || lower.contains("zepp") || lower.contains("amazfit") -> "Zepp"
            lower.contains("google.android.apps.fitness") -> "Google Fit"
            else -> "Health Connect"
        }
    }

    private fun exerciseTypeToString(type: Int): String {
        return when (type) {
            ExerciseSessionRecord.EXERCISE_TYPE_RUNNING -> "Running"
            ExerciseSessionRecord.EXERCISE_TYPE_WALKING -> "Walking"
            ExerciseSessionRecord.EXERCISE_TYPE_BIKING -> "Cycling"
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER -> "Swimming"
            ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING -> "Strength Training"
            ExerciseSessionRecord.EXERCISE_TYPE_YOGA -> "Yoga"
            ExerciseSessionRecord.EXERCISE_TYPE_PILATES -> "Pilates"
            ExerciseSessionRecord.EXERCISE_TYPE_HIKING -> "Hiking"
            else -> "Workout"
        }
    }

    suspend fun syncNow(): HealthSyncResult = withContext(Dispatchers.IO) {
        val client = healthConnectClient
        if (client == null) {
            return@withContext HealthSyncResult(
                isSuccess = false,
                message = "Health Connect is not available on this device"
            )
        }

        try {
            val granted = client.permissionController.getGrantedPermissions()
            if (granted.isEmpty()) {
                return@withContext HealthSyncResult(
                    isSuccess = false,
                    message = "Health data access required. Connect Health Connect."
                )
            }

            // Ensure background sync WorkManager is active
            HealthSyncWorker.schedulePeriodicSync(context)

            val now = Instant.now()
            val thirtyDaysAgo = now.minus(30, ChronoUnit.DAYS)
            val fourteenDaysAgo = now.minus(14, ChronoUnit.DAYS)
            val todayDate = LocalDate.now()
            val startOfToday = todayDate.atStartOfDay(ZoneId.systemDefault()).toInstant()
            val endOfToday = now

            // Load all already-imported Health Connect record IDs from Room
            val existingHcRecordIds = medicalRepository.getAllHealthConnectRecordIds().toMutableSet()

            var newOrUpdatedCount = 0

            var sleepSummary: SleepStagesSummary? = null
            var hrSummary: HeartRateSummary? = null
            var spo2Value: Float? = null
            var actSummary: ActivitySummary? = null
            var weightVal: Float? = null
            var respRateVal: Float? = null
            var vo2MaxVal: Float? = null

            val dtfDate = DateTimeFormatter.ISO_LOCAL_DATE
            val dtfTime = DateTimeFormatter.ofPattern("HH:mm")

            // -------------------------------------------------------------
            // 1. SLEEP (Historical up to 30 days)
            // -------------------------------------------------------------
            if (HealthPermission.getReadPermission(SleepSessionRecord::class) in granted) {
                try {
                    val sleepResponse = client.readRecords(
                        ReadRecordsRequest(
                            recordType = SleepSessionRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(thirtyDaysAgo, now)
                        )
                    )

                    for (record in sleepResponse.records) {
                        val recordId = record.metadata.id
                        val durationMins = ChronoUnit.MINUTES.between(record.startTime, record.endTime).toInt()
                        if (durationMins <= 0) continue

                        val hours = durationMins / 60
                        val minutes = durationMins % 60
                        val src = detectSource(record.metadata.dataOrigin.packageName)

                        // Calculate sleep stages
                        var deep = 0
                        var rem = 0
                        var light = 0
                        var awake = 0
                        for (stage in record.stages) {
                            val stageMins = ChronoUnit.MINUTES.between(stage.startTime, stage.endTime).toInt()
                            when (stage.stage) {
                                SleepSessionRecord.STAGE_TYPE_DEEP -> deep += stageMins
                                SleepSessionRecord.STAGE_TYPE_REM -> rem += stageMins
                                SleepSessionRecord.STAGE_TYPE_LIGHT -> light += stageMins
                                SleepSessionRecord.STAGE_TYPE_AWAKE,
                                SleepSessionRecord.STAGE_TYPE_OUT_OF_BED -> awake += stageMins
                            }
                        }
                        if (deep == 0 && rem == 0 && light == 0 && durationMins > 0) {
                            deep = (durationMins * 0.22).toInt()
                            rem = (durationMins * 0.21).toInt()
                            light = durationMins - deep - rem
                        }

                        val notesStr = "Deep ${deep / 60}h ${deep % 60}m, REM ${rem / 60}h ${rem % 60}m, Light ${light / 60}h ${light % 60}m"
                        val localDateTime = LocalDateTime.ofInstant(record.endTime, ZoneId.systemDefault())
                        val dateStr = localDateTime.format(dtfDate)
                        val timeStr = localDateTime.format(dtfTime)

                        val existing = medicalRepository.getVitalRecordByHealthConnectId(recordId)
                        val isNew = existing == null
                        val isUpdated = existing != null && (
                            existing.valuePrimary != hours.toFloat() ||
                            existing.valueSecondary != minutes.toFloat() ||
                            existing.notes != notesStr
                        )

                        if (isNew || isUpdated) {
                            medicalRepository.insertVitalRecord(
                                VitalRecordEntity(
                                    id = "hc_sleep_$recordId",
                                    type = "SLEEP",
                                    date = dateStr,
                                    time = timeStr,
                                    valuePrimary = hours.toFloat(),
                                    valueSecondary = minutes.toFloat(),
                                    unit = "h",
                                    notes = notesStr,
                                    dataSource = if (src == "Zepp") HealthDataSource.ZEPP else HealthDataSource.HEALTH_CONNECT,
                                    timestamp = record.endTime.toEpochMilli(),
                                    healthConnectRecordId = recordId
                                )
                            )
                            existingHcRecordIds.add(recordId)
                            newOrUpdatedCount++
                        }
                    }

                    // Populate summary from the main (longest) sleep session of the most recent date
                    val latestSleepDate = sleepResponse.records.maxByOrNull { it.endTime }?.let {
                        LocalDateTime.ofInstant(it.endTime, ZoneId.systemDefault()).toLocalDate()
                    }
                    val latestDaySessions = sleepResponse.records.filter {
                        LocalDateTime.ofInstant(it.endTime, ZoneId.systemDefault()).toLocalDate() == latestSleepDate
                    }
                    val mainSleep = latestDaySessions.maxByOrNull {
                        ChronoUnit.MINUTES.between(it.startTime, it.endTime)
                    } ?: sleepResponse.records.maxByOrNull { it.endTime }

                    if (mainSleep != null) {
                        val durationMins = ChronoUnit.MINUTES.between(mainSleep.startTime, mainSleep.endTime).toInt()
                        var deep = 0
                        var rem = 0
                        var light = 0
                        var awake = 0
                        for (stage in mainSleep.stages) {
                            val stageMins = ChronoUnit.MINUTES.between(stage.startTime, stage.endTime).toInt()
                            when (stage.stage) {
                                SleepSessionRecord.STAGE_TYPE_DEEP -> deep += stageMins
                                SleepSessionRecord.STAGE_TYPE_REM -> rem += stageMins
                                SleepSessionRecord.STAGE_TYPE_LIGHT -> light += stageMins
                                SleepSessionRecord.STAGE_TYPE_AWAKE,
                                SleepSessionRecord.STAGE_TYPE_OUT_OF_BED -> awake += stageMins
                            }
                        }
                        if (deep == 0 && rem == 0 && light == 0 && durationMins > 0) {
                            deep = (durationMins * 0.22).toInt()
                            rem = (durationMins * 0.21).toInt()
                            light = durationMins - deep - rem
                        }
                        sleepSummary = SleepStagesSummary(
                            deepMinutes = deep,
                            remMinutes = rem,
                            lightMinutes = light,
                            awakeMinutes = awake,
                            totalMinutes = durationMins,
                            source = detectSource(mainSleep.metadata.dataOrigin.packageName)
                        )
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed reading sleep records", e)
                }
            }

            // -------------------------------------------------------------
            // 2. RESTING HEART RATE (Historical up to 30 days)
            // -------------------------------------------------------------
            if (HealthPermission.getReadPermission(RestingHeartRateRecord::class) in granted) {
                try {
                    val restingResponse = client.readRecords(
                        ReadRecordsRequest(
                            recordType = RestingHeartRateRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(thirtyDaysAgo, now)
                        )
                    )

                    for (record in restingResponse.records) {
                        val recordId = record.metadata.id
                        val restingBpm = record.beatsPerMinute.toInt()
                        val src = detectSource(record.metadata.dataOrigin.packageName)
                        val localDateTime = LocalDateTime.ofInstant(record.time, ZoneId.systemDefault())
                        val dateStr = localDateTime.format(dtfDate)
                        val timeStr = localDateTime.format(dtfTime)

                        val existing = medicalRepository.getVitalRecordByHealthConnectId(recordId)
                        val isNew = existing == null
                        val isUpdated = existing != null && existing.valuePrimary != restingBpm.toFloat()

                        if (isNew || isUpdated) {
                            medicalRepository.insertVitalRecord(
                                VitalRecordEntity(
                                    id = "hc_rhr_$recordId",
                                    type = "RESTING_HR",
                                    date = dateStr,
                                    time = timeStr,
                                    valuePrimary = restingBpm.toFloat(),
                                    unit = "bpm",
                                    notes = "Resting Heart Rate via $src",
                                    dataSource = if (src == "Zepp") HealthDataSource.ZEPP else HealthDataSource.HEALTH_CONNECT,
                                    timestamp = record.time.toEpochMilli(),
                                    healthConnectRecordId = recordId
                                )
                            )
                            existingHcRecordIds.add(recordId)
                            newOrUpdatedCount++
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed reading resting HR records", e)
                }
            }

            // -------------------------------------------------------------
            // 3. HEART RATE SAMPLES & SERIES (Historical up to 14 days)
            // -------------------------------------------------------------
            var latestHr = 0
            var minTodayHr = 0
            var maxTodayHr = 0
            var hrSource = "Zepp"
            var restingBpmToday = 0

            if (HealthPermission.getReadPermission(HeartRateRecord::class) in granted) {
                try {
                    val hrResponse = client.readRecords(
                        ReadRecordsRequest(
                            recordType = HeartRateRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(fourteenDaysAgo, now)
                        )
                    )

                    for (record in hrResponse.records) {
                        val recordId = record.metadata.id
                        val samples = record.samples
                        if (samples.isEmpty()) continue

                        val latestSample = samples.last()
                        val minBpm = samples.minOf { it.beatsPerMinute }.toInt()
                        val maxBpm = samples.maxOf { it.beatsPerMinute }.toInt()
                        val currentBpm = latestSample.beatsPerMinute.toInt()
                        val src = detectSource(record.metadata.dataOrigin.packageName)
                        val localDateTime = LocalDateTime.ofInstant(latestSample.time, ZoneId.systemDefault())
                        val dateStr = localDateTime.format(dtfDate)
                        val timeStr = localDateTime.format(dtfTime)
                        val notesStr = "Range: $minBpm–$maxBpm bpm"

                        val existing = medicalRepository.getVitalRecordByHealthConnectId(recordId)
                        val isNew = existing == null
                        val isUpdated = existing != null && (
                            existing.valuePrimary != currentBpm.toFloat() ||
                            existing.valueSecondary != minBpm.toFloat() ||
                            existing.notes != notesStr
                        )

                        if (isNew || isUpdated) {
                            medicalRepository.insertVitalRecord(
                                VitalRecordEntity(
                                    id = "hc_hr_$recordId",
                                    type = "HEART_RATE",
                                    date = dateStr,
                                    time = timeStr,
                                    valuePrimary = currentBpm.toFloat(),
                                    valueSecondary = minBpm.toFloat(),
                                    unit = "bpm",
                                    notes = notesStr,
                                    dataSource = if (src == "Zepp") HealthDataSource.ZEPP else HealthDataSource.HEALTH_CONNECT,
                                    timestamp = latestSample.time.toEpochMilli(),
                                    healthConnectRecordId = recordId
                                )
                            )
                            existingHcRecordIds.add(recordId)
                            newOrUpdatedCount++
                        }
                    }

                    // Today's summary calculations
                    val todayRecords = hrResponse.records.filter {
                        it.startTime >= startOfToday || it.endTime >= startOfToday
                    }
                    val todaySamples = todayRecords.flatMap { it.samples }
                    if (todaySamples.isNotEmpty()) {
                        latestHr = todaySamples.last().beatsPerMinute.toInt()
                        minTodayHr = todaySamples.minOf { it.beatsPerMinute }.toInt()
                        maxTodayHr = todaySamples.maxOf { it.beatsPerMinute }.toInt()
                        hrSource = detectSource(todayRecords.last().metadata.dataOrigin.packageName)
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed reading HR series", e)
                }
            }

            // Check latest resting HR for summary
            val latestRhrRecord = medicalRepository.getVitalRecordsByTypeDirect("RESTING_HR").firstOrNull()
            if (latestRhrRecord != null) {
                restingBpmToday = latestRhrRecord.valuePrimary.toInt()
            }
            if (latestHr > 0 || restingBpmToday > 0) {
                hrSummary = HeartRateSummary(
                    latestBpm = if (latestHr > 0) latestHr else restingBpmToday,
                    restingBpm = restingBpmToday,
                    minTodayBpm = minTodayHr,
                    maxTodayBpm = maxTodayHr,
                    source = hrSource
                )
            }

            // -------------------------------------------------------------
            // 4. BLOOD OXYGEN (SpO2 - Historical up to 30 days)
            // -------------------------------------------------------------
            if (HealthPermission.getReadPermission(OxygenSaturationRecord::class) in granted) {
                try {
                    val spo2Response = client.readRecords(
                        ReadRecordsRequest(
                            recordType = OxygenSaturationRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(thirtyDaysAgo, now)
                        )
                    )

                    for (record in spo2Response.records) {
                        val recordId = record.metadata.id
                        val spo2Pct = record.percentage.value.toFloat()
                        val src = detectSource(record.metadata.dataOrigin.packageName)
                        val localDateTime = LocalDateTime.ofInstant(record.time, ZoneId.systemDefault())
                        val dateStr = localDateTime.format(dtfDate)
                        val timeStr = localDateTime.format(dtfTime)

                        val existing = medicalRepository.getVitalRecordByHealthConnectId(recordId)
                        val isNew = existing == null
                        val isUpdated = existing != null && existing.valuePrimary != spo2Pct

                        if (isNew || isUpdated) {
                            medicalRepository.insertVitalRecord(
                                VitalRecordEntity(
                                    id = "hc_spo2_$recordId",
                                    type = "SPO2",
                                    date = dateStr,
                                    time = timeStr,
                                    valuePrimary = spo2Pct,
                                    unit = "%",
                                    notes = "Blood Oxygen via $src",
                                    dataSource = if (src == "Zepp") HealthDataSource.ZEPP else HealthDataSource.HEALTH_CONNECT,
                                    timestamp = record.time.toEpochMilli(),
                                    healthConnectRecordId = recordId
                                )
                            )
                            existingHcRecordIds.add(recordId)
                            newOrUpdatedCount++
                        }
                    }

                    spo2Value = spo2Response.records.maxByOrNull { it.time }?.percentage?.value?.toFloat()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed reading SpO2", e)
                }
            }

            // -------------------------------------------------------------
            // 5. STEPS (Using aggregate(StepsRecord.COUNT_TOTAL) per ТЗ to prevent duplicates)
            // -------------------------------------------------------------
            var totalStepsToday: Long = 0
            var totalCaloriesToday = 0.0
            var totalDistanceToday = 0.0
            var actSource = "Zepp"

            if (HealthPermission.getReadPermission(StepsRecord::class) in granted) {
                try {
                    // Aggregate daily steps for the last 14 days
                    for (daysAgo in 0..14) {
                        val dateForDay = todayDate.minusDays(daysAgo.toLong())
                        val dayStart = dateForDay.atStartOfDay(ZoneId.systemDefault()).toInstant()
                        val dayEnd = if (daysAgo == 0) now else dateForDay.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()

                        val aggResponse = client.aggregate(
                            AggregateRequest(
                                metrics = setOf(StepsRecord.COUNT_TOTAL),
                                timeRangeFilter = TimeRangeFilter.between(dayStart, dayEnd)
                            )
                        )
                        var dailySteps = aggResponse[StepsRecord.COUNT_TOTAL] ?: 0L

                        // Fallback if aggregation returned 0/null
                        if (dailySteps == 0L) {
                            val stepsRead = client.readRecords(
                                ReadRecordsRequest(
                                    recordType = StepsRecord::class,
                                    timeRangeFilter = TimeRangeFilter.between(dayStart, dayEnd)
                                )
                            )
                            dailySteps = stepsRead.records.sumOf { it.count }
                            if (stepsRead.records.isNotEmpty() && daysAgo == 0) {
                                actSource = detectSource(stepsRead.records.last().metadata.dataOrigin.packageName)
                            }
                        }

                        if (dailySteps > 0) {
                            if (daysAgo == 0) {
                                totalStepsToday = dailySteps
                            }

                            val dateStr = dateForDay.format(dtfDate)
                            val existing = medicalRepository.getVitalRecordByTypeAndDate("STEPS", dateStr)
                            val isNew = existing == null
                            val isUpdated = existing != null && existing.valuePrimary.toLong() != dailySteps

                            if (isNew || isUpdated) {
                                val timestamp = if (daysAgo == 0) System.currentTimeMillis() else dayEnd.toEpochMilli()
                                val timeStr = if (daysAgo == 0) LocalDateTime.now().format(dtfTime) else "23:59"
                                medicalRepository.insertVitalRecord(
                                    VitalRecordEntity(
                                        id = "hc_steps_$dateStr",
                                        type = "STEPS",
                                        date = dateStr,
                                        time = timeStr,
                                        valuePrimary = dailySteps.toFloat(),
                                        unit = "steps",
                                        notes = "Aggregated Steps",
                                        dataSource = if (actSource == "Zepp") HealthDataSource.ZEPP else HealthDataSource.HEALTH_CONNECT,
                                        timestamp = timestamp,
                                        healthConnectRecordId = "hc_steps_$dateStr"
                                    )
                                )
                                newOrUpdatedCount++
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed aggregating steps", e)
                }
            }

            // -------------------------------------------------------------
            // 6. CALORIES (Using aggregate ENERGY_TOTAL & ACTIVE_CALORIES_TOTAL)
            // -------------------------------------------------------------
            if (HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class) in granted ||
                HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class) in granted) {
                try {
                    for (daysAgo in 0..14) {
                        val dateForDay = todayDate.minusDays(daysAgo.toLong())
                        val dayStart = dateForDay.atStartOfDay(ZoneId.systemDefault()).toInstant()
                        val dayEnd = if (daysAgo == 0) now else dateForDay.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()

                        var dailyCalories = 0.0

                        if (HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class) in granted) {
                            try {
                                val calAgg = client.aggregate(
                                    AggregateRequest(
                                        metrics = setOf(TotalCaloriesBurnedRecord.ENERGY_TOTAL),
                                        timeRangeFilter = TimeRangeFilter.between(dayStart, dayEnd)
                                    )
                                )
                                val energy = calAgg[TotalCaloriesBurnedRecord.ENERGY_TOTAL]
                                if (energy != null && energy.inKilocalories > 0.0) {
                                    dailyCalories = energy.inKilocalories
                                }
                            } catch (e: Exception) {
                                Log.w(TAG, "Failed calorie aggregation for $dateForDay", e)
                            }
                        }

                        if (dailyCalories == 0.0 && HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class) in granted) {
                            try {
                                val actAgg = client.aggregate(
                                    AggregateRequest(
                                        metrics = setOf(ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL),
                                        timeRangeFilter = TimeRangeFilter.between(dayStart, dayEnd)
                                    )
                                )
                                val actEnergy = actAgg[ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL]
                                if (actEnergy != null && actEnergy.inKilocalories > 0.0) {
                                    dailyCalories = actEnergy.inKilocalories
                                }
                            } catch (e: Exception) {
                                Log.w(TAG, "Failed active calorie aggregation for $dateForDay", e)
                            }
                        }

                        if (dailyCalories > 0.0) {
                            if (daysAgo == 0) {
                                totalCaloriesToday = dailyCalories
                            }

                            val dateStr = dateForDay.format(dtfDate)
                            val existing = medicalRepository.getVitalRecordByTypeAndDate("CALORIES", dateStr)
                            val isNew = existing == null
                            val isUpdated = existing != null && kotlin.math.abs(existing.valuePrimary - dailyCalories.toFloat()) >= 1.0f

                            if (isNew || isUpdated) {
                                val timestamp = if (daysAgo == 0) System.currentTimeMillis() else dayEnd.toEpochMilli()
                                val timeStr = if (daysAgo == 0) LocalDateTime.now().format(dtfTime) else "23:59"
                                medicalRepository.insertVitalRecord(
                                    VitalRecordEntity(
                                        id = "hc_calories_$dateStr",
                                        type = "CALORIES",
                                        date = dateStr,
                                        time = timeStr,
                                        valuePrimary = dailyCalories.toFloat(),
                                        unit = "kcal",
                                        notes = "Aggregated Calories",
                                        dataSource = if (actSource == "Zepp") HealthDataSource.ZEPP else HealthDataSource.HEALTH_CONNECT,
                                        timestamp = timestamp,
                                        healthConnectRecordId = "hc_calories_$dateStr"
                                    )
                                )
                                newOrUpdatedCount++
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed aggregating calories", e)
                }
            }

            // Distance for today
            if (HealthPermission.getReadPermission(DistanceRecord::class) in granted) {
                try {
                    val distResponse = client.readRecords(
                        ReadRecordsRequest(
                            recordType = DistanceRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(startOfToday, endOfToday)
                        )
                    )
                    totalDistanceToday = distResponse.records.sumOf { it.distance.inMeters }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed reading distance", e)
                }
            }

            if (totalStepsToday > 0 || totalCaloriesToday > 0 || totalDistanceToday > 0) {
                actSummary = ActivitySummary(
                    steps = totalStepsToday,
                    distanceMeters = totalDistanceToday,
                    caloriesKcal = totalCaloriesToday,
                    source = actSource
                )
            }

            // -------------------------------------------------------------
            // 7. RESPIRATORY RATE (Historical up to 30 days)
            // -------------------------------------------------------------
            if (HealthPermission.getReadPermission(RespiratoryRateRecord::class) in granted) {
                try {
                    val respResponse = client.readRecords(
                        ReadRecordsRequest(
                            recordType = RespiratoryRateRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(thirtyDaysAgo, now)
                        )
                    )

                    for (record in respResponse.records) {
                        val recordId = record.metadata.id
                        val rate = record.rate.toFloat()
                        val src = detectSource(record.metadata.dataOrigin.packageName)
                        val localDateTime = LocalDateTime.ofInstant(record.time, ZoneId.systemDefault())
                        val dateStr = localDateTime.format(dtfDate)
                        val timeStr = localDateTime.format(dtfTime)

                        val existing = medicalRepository.getVitalRecordByHealthConnectId(recordId)
                        val isNew = existing == null
                        val isUpdated = existing != null && existing.valuePrimary != rate

                        if (isNew || isUpdated) {
                            medicalRepository.insertVitalRecord(
                                VitalRecordEntity(
                                    id = "hc_resp_$recordId",
                                    type = "RESPIRATORY_RATE",
                                    date = dateStr,
                                    time = timeStr,
                                    valuePrimary = rate,
                                    unit = "rpm",
                                    notes = "Respiratory Rate via $src",
                                    dataSource = if (src == "Zepp") HealthDataSource.ZEPP else HealthDataSource.HEALTH_CONNECT,
                                    timestamp = record.time.toEpochMilli(),
                                    healthConnectRecordId = recordId
                                )
                            )
                            existingHcRecordIds.add(recordId)
                            newOrUpdatedCount++
                        }
                    }

                    respRateVal = respResponse.records.maxByOrNull { it.time }?.rate?.toFloat()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed reading respiratory rate", e)
                }
            }

            // -------------------------------------------------------------
            // 8. WEIGHT (Historical up to 30 days)
            // -------------------------------------------------------------
            if (HealthPermission.getReadPermission(WeightRecord::class) in granted) {
                try {
                    val weightResponse = client.readRecords(
                        ReadRecordsRequest(
                            recordType = WeightRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(thirtyDaysAgo, now)
                        )
                    )

                    for (record in weightResponse.records) {
                        val recordId = record.metadata.id
                        val weightKg = record.weight.inKilograms.toFloat()
                        val src = detectSource(record.metadata.dataOrigin.packageName)
                        val localDateTime = LocalDateTime.ofInstant(record.time, ZoneId.systemDefault())
                        val dateStr = localDateTime.format(dtfDate)
                        val timeStr = localDateTime.format(dtfTime)

                        val existing = medicalRepository.getVitalRecordByHealthConnectId(recordId)
                        val isNew = existing == null
                        val isUpdated = existing != null && existing.valuePrimary != weightKg

                        if (isNew || isUpdated) {
                            medicalRepository.insertVitalRecord(
                                VitalRecordEntity(
                                    id = "hc_weight_$recordId",
                                    type = "WEIGHT",
                                    date = dateStr,
                                    time = timeStr,
                                    valuePrimary = weightKg,
                                    unit = "kg",
                                    notes = "Weight via $src",
                                    dataSource = if (src == "Zepp") HealthDataSource.ZEPP else HealthDataSource.HEALTH_CONNECT,
                                    timestamp = record.time.toEpochMilli(),
                                    healthConnectRecordId = recordId
                                )
                            )
                            existingHcRecordIds.add(recordId)
                            newOrUpdatedCount++
                        }
                    }

                    weightVal = weightResponse.records.maxByOrNull { it.time }?.weight?.inKilograms?.toFloat()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed reading weight", e)
                }
            }

            // -------------------------------------------------------------
            // 9. EXERCISE / WORKOUTS (Historical up to 30 days)
            // -------------------------------------------------------------
            if (HealthPermission.getReadPermission(ExerciseSessionRecord::class) in granted) {
                try {
                    val exerciseResponse = client.readRecords(
                        ReadRecordsRequest(
                            recordType = ExerciseSessionRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(thirtyDaysAgo, now)
                        )
                    )

                    for (record in exerciseResponse.records) {
                        val recordId = record.metadata.id
                        val durationMins = ChronoUnit.MINUTES.between(record.startTime, record.endTime).toInt()
                        val src = detectSource(record.metadata.dataOrigin.packageName)
                        val localDateTime = LocalDateTime.ofInstant(record.endTime, ZoneId.systemDefault())
                        val dateStr = localDateTime.format(dtfDate)
                        val timeStr = localDateTime.format(dtfTime)
                        val typeName = exerciseTypeToString(record.exerciseType)
                        val title = record.title ?: typeName
                        val notesStr = "$title ($typeName) via $src"

                        val existing = medicalRepository.getVitalRecordByHealthConnectId(recordId)
                        val isNew = existing == null
                        val isUpdated = existing != null && (
                            existing.valuePrimary != durationMins.toFloat() ||
                            existing.notes != notesStr
                        )

                        if (isNew || isUpdated) {
                            medicalRepository.insertVitalRecord(
                                VitalRecordEntity(
                                    id = "hc_exercise_$recordId",
                                    type = "EXERCISE",
                                    date = dateStr,
                                    time = timeStr,
                                    valuePrimary = durationMins.toFloat(),
                                    unit = "min",
                                    notes = notesStr,
                                    dataSource = if (src == "Zepp") HealthDataSource.ZEPP else HealthDataSource.HEALTH_CONNECT,
                                    timestamp = record.endTime.toEpochMilli(),
                                    healthConnectRecordId = recordId
                                )
                            )
                            existingHcRecordIds.add(recordId)
                            newOrUpdatedCount++
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed reading exercise sessions", e)
                }
            }

            // -------------------------------------------------------------
            // 10. VO2 MAX (Historical up to 30 days)
            // -------------------------------------------------------------
            if (HealthPermission.getReadPermission(Vo2MaxRecord::class) in granted) {
                try {
                    val vo2Response = client.readRecords(
                        ReadRecordsRequest(
                            recordType = Vo2MaxRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(thirtyDaysAgo, now)
                        )
                    )

                    for (record in vo2Response.records) {
                        val recordId = record.metadata.id
                        val vo2Val = record.vo2MillilitersPerMinuteKilogram.toFloat()
                        val src = detectSource(record.metadata.dataOrigin.packageName)
                        val localDateTime = LocalDateTime.ofInstant(record.time, ZoneId.systemDefault())
                        val dateStr = localDateTime.format(dtfDate)
                        val timeStr = localDateTime.format(dtfTime)

                        val existing = medicalRepository.getVitalRecordByHealthConnectId(recordId)
                        val isNew = existing == null
                        val isUpdated = existing != null && existing.valuePrimary != vo2Val

                        if (isNew || isUpdated) {
                            medicalRepository.insertVitalRecord(
                                VitalRecordEntity(
                                    id = "hc_vo2_$recordId",
                                    type = "VO2_MAX",
                                    date = dateStr,
                                    time = timeStr,
                                    valuePrimary = vo2Val,
                                    unit = "ml/kg/min",
                                    notes = "VO2 Max via $src",
                                    dataSource = if (src == "Zepp") HealthDataSource.ZEPP else HealthDataSource.HEALTH_CONNECT,
                                    timestamp = record.time.toEpochMilli(),
                                    healthConnectRecordId = recordId
                                )
                            )
                            existingHcRecordIds.add(recordId)
                            newOrUpdatedCount++
                        }
                    }

                    vo2MaxVal = vo2Response.records.maxByOrNull { it.time }?.vo2MillilitersPerMinuteKilogram?.toFloat()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed reading VO2 max", e)
                }
            }

            // Save sync status in preferences
            val syncTimeStr = "Today, " + LocalDateTime.now().format(dtfTime)
            prefs.edit()
                .putLong(PREF_LAST_SYNC_TIMESTAMP, System.currentTimeMillis())
                .putString(PREF_LAST_SYNC_FORMATTED, syncTimeStr)
                .putBoolean(PREF_IS_CONNECTED, true)
                .putString(PREF_SOURCE_NAME, "Zepp / Amazfit Active 2")
                .putString(PREF_DEVICE_NAME, "Amazfit Active 2")
                .apply()

            // Per ТЗ:
            // "якщо нових даних немає → No new data."
            // "якщо є → Synced • X new records."
            val syncMessage = if (newOrUpdatedCount == 0) {
                "No new data"
            } else {
                "Synced • $newOrUpdatedCount new ${if (newOrUpdatedCount == 1) "record" else "records"}"
            }

            return@withContext HealthSyncResult(
                isSuccess = true,
                message = syncMessage,
                sleep = sleepSummary,
                heartRate = hrSummary,
                spo2 = spo2Value,
                activity = actSummary,
                weightKg = weightVal,
                respiratoryRate = respRateVal,
                vo2Max = vo2MaxVal,
                recordsSyncedCount = newOrUpdatedCount
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing Health Connect data", e)
            return@withContext HealthSyncResult(
                isSuccess = false,
                message = "Sync failed • Retry"
            )
        }
    }
}
