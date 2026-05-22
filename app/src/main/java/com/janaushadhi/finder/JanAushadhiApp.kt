package com.janaushadhi.finder

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.preference.PreferenceManager
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.janaushadhi.finder.workers.DataSyncWorker
import com.janaushadhi.finder.workers.ReminderWorker
import org.osmdroid.config.Configuration
import java.util.concurrent.TimeUnit

class JanAushadhiApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        configureOsmdroid()
        scheduleDataSync()
    }

    private fun scheduleDataSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = PeriodicWorkRequestBuilder<DataSyncWorker>(24, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            DataSyncWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }

    private fun configureOsmdroid() {
        // OSM tile servers ask every app to identify itself with a unique UA.
        // Required by their fair-use policy. No API key needed.
        Configuration.getInstance().apply {
            load(this@JanAushadhiApp, PreferenceManager.getDefaultSharedPreferences(this@JanAushadhiApp))
            userAgentValue = packageName
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ReminderWorker.CHANNEL_ID,
                getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.reminder_channel_desc)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
