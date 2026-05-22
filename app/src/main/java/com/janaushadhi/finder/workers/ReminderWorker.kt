package com.janaushadhi.finder.workers

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.janaushadhi.finder.MainActivity
import com.janaushadhi.finder.R
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * One-shot worker that fires a "refill reminder" notification, then schedules
 * itself again for next month. We use chained one-shots instead of a periodic
 * worker because monthly cadence is longer than WorkManager's periodic minimum
 * and lets us anchor to a specific day-of-month.
 */
class ReminderWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val reminderId = inputData.getLong(KEY_REMINDER_ID, -1L)
        val medicine = inputData.getString(KEY_MEDICINE) ?: return Result.success()
        val dose = inputData.getString(KEY_DOSE) ?: ""
        val dayOfMonth = inputData.getInt(KEY_DAY, 1)
        val hour = inputData.getInt(KEY_HOUR, 9)
        val minute = inputData.getInt(KEY_MINUTE, 0)

        showNotification(applicationContext, reminderId.toInt(), medicine, dose)

        // Re-arm for next month so the schedule continues without us holding state.
        schedule(applicationContext, reminderId, medicine, dose, dayOfMonth, hour, minute)
        return Result.success()
    }

    private fun showNotification(ctx: Context, id: Int, medicine: String, dose: String) {
        val intent = Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pi = PendingIntent.getActivity(
            ctx, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle(ctx.getString(R.string.reminder_notif_title))
            .setContentText(ctx.getString(R.string.reminder_notif_text, medicine, dose))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        runCatching { NotificationManagerCompat.from(ctx).notify(id, notif) }
    }

    companion object {
        const val CHANNEL_ID = "reminders"
        private const val KEY_REMINDER_ID = "reminderId"
        private const val KEY_MEDICINE = "medicine"
        private const val KEY_DOSE = "dose"
        private const val KEY_DAY = "day"
        private const val KEY_HOUR = "hour"
        private const val KEY_MINUTE = "minute"

        fun tagFor(reminderId: Long) = "reminder-$reminderId"

        fun schedule(
            ctx: Context,
            reminderId: Long,
            medicine: String,
            dose: String,
            dayOfMonth: Int,
            hour: Int,
            minute: Int
        ) {
            val delayMs = nextOccurrenceDelayMs(dayOfMonth, hour, minute)
            val data = Data.Builder()
                .putLong(KEY_REMINDER_ID, reminderId)
                .putString(KEY_MEDICINE, medicine)
                .putString(KEY_DOSE, dose)
                .putInt(KEY_DAY, dayOfMonth)
                .putInt(KEY_HOUR, hour)
                .putInt(KEY_MINUTE, minute)
                .build()
            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag(tagFor(reminderId))
                .build()
            WorkManager.getInstance(ctx).enqueue(request)
        }

        fun cancel(ctx: Context, reminderId: Long) {
            WorkManager.getInstance(ctx).cancelAllWorkByTag(tagFor(reminderId))
        }

        private fun nextOccurrenceDelayMs(dayOfMonth: Int, hour: Int, minute: Int): Long {
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
                set(Calendar.DAY_OF_MONTH, dayOfMonth.coerceAtMost(maxDay))
                if (timeInMillis <= now.timeInMillis) {
                    add(Calendar.MONTH, 1)
                    val newMax = getActualMaximum(Calendar.DAY_OF_MONTH)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth.coerceAtMost(newMax))
                }
            }
            return target.timeInMillis - now.timeInMillis
        }
    }
}
