package com.example.services

import android.content.Context
import android.util.Log
import androidx.work.*
import com.example.database.AppDatabase
import com.example.database.MedicalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class HealthSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val db = AppDatabase.getDatabase(applicationContext)
            val repo = MedicalRepository(db.medicalDao())
            val healthManager = HealthConnectManager(applicationContext, repo)

            if (healthManager.checkAvailability() == HealthConnectAvailability.AVAILABLE) {
                val granted = healthManager.getGrantedPermissions()
                if (granted.isNotEmpty()) {
                    val result = healthManager.syncNow()
                    Log.d(TAG, "Periodic sync completed: ${result.message} (new records: ${result.recordsSyncedCount})")
                }
            }
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Error in periodic health sync worker", e)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "HealthSyncWorker"
        const val PERIODIC_WORK_NAME = "health_connect_periodic_sync"

        fun schedulePeriodicSync(context: Context) {
            try {
                val constraints = Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()

                val syncRequest = PeriodicWorkRequestBuilder<HealthSyncWorker>(
                    repeatInterval = 1,
                    repeatIntervalTimeUnit = TimeUnit.HOURS,
                    flexTimeInterval = 15,
                    flexTimeIntervalUnit = TimeUnit.MINUTES
                )
                    .setConstraints(constraints)
                    .build()

                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    PERIODIC_WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    syncRequest
                )
                Log.d(TAG, "Health Connect periodic sync scheduled")
            } catch (e: Exception) {
                Log.w(TAG, "Failed scheduling periodic sync work", e)
            }
        }
    }
}
