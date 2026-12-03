package com.enes.kelimekarti.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.enes.kelimekarti.data.Settings
import java.util.concurrent.TimeUnit

class RotateWordWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        WidgetUpdater.rotateAll(applicationContext)
        return Result.success()
    }
}

object WidgetScheduler {
    private const val PERIODIC = "word_rotation"
    private const val NOW = "word_rotation_now"

    /** ⚠️ Android, periyodik işleri en sık 15 dakikada bir çalıştırır. */
    fun schedule(context: Context, policy: ExistingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.KEEP) {
        val minutes = Settings(context).intervalMinutes.toLong().coerceAtLeast(15)
        val request = PeriodicWorkRequestBuilder<RotateWordWorker>(minutes, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(PERIODIC, policy, request)
    }

    fun reschedule(context: Context) = schedule(context, ExistingPeriodicWorkPolicy.UPDATE)

    fun refreshNow(context: Context) {
        WorkManager.getInstance(context)
            .enqueueUniqueWork(NOW, ExistingWorkPolicy.REPLACE, OneTimeWorkRequestBuilder<RotateWordWorker>().build())
    }
}
