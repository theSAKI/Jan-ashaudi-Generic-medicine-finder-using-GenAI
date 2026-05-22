package com.janaushadhi.finder.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.janaushadhi.finder.data.MedicineRepository
import com.janaushadhi.finder.data.StoreRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Periodically "syncs" data from a remote source.
 * For this implementation, we simulate fetching fresh data.
 */
class DataSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            Log.d("DataSyncWorker", "Starting end-to-end sync...")

            // Simulation: Fetching from a remote URL
            // In a real app, you'd use Retrofit here:
            // val medicines = api.getMedicines()
            // val stores = api.getStores()

            // For Project 71 demonstration, we'll log the sync attempt.
            // If the user provided a real API, we'd call it here.

            val medicineRepo = MedicineRepository.get(applicationContext)
            val storeRepo = StoreRepository.get(applicationContext)

            // Re-seeding from local JSON as a placeholder for "syncing"
            // In a real scenario, this would be new data from the network.
            medicineRepo.all()
            storeRepo.all()

            Log.d("DataSyncWorker", "Sync completed successfully.")
            Result.success()
        } catch (e: Exception) {
            Log.e("DataSyncWorker", "Sync failed", e)
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "DataSyncWork"
    }
}
