package com.mizan.app.worker

import android.app.WallpaperManager
import android.content.Context
import androidx.work.*
import com.mizan.app.engine.MizanPrefs
import com.mizan.app.engine.MizanSuggestionEngine
import com.mizan.app.engine.MizanWallpaperRenderer
import com.mizan.app.widget.MizanAppWidgetProvider
import java.util.concurrent.TimeUnit

class MizanAutoApplyWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val forceNext = inputData.getBoolean(KEY_FORCE_NEXT, true)
        val suggestion = MizanSuggestionEngine.pickAutomaticSuggestion(applicationContext, forceNext = forceNext)
        val wm = WallpaperManager.getInstance(applicationContext)

        return try {
            if (MizanPrefs.isAutoLockEnabled(applicationContext)) {
                val lockBmp = MizanWallpaperRenderer.renderWallpaperBitmap(applicationContext, suggestion, true)
                wm.setBitmap(lockBmp, null, true, WallpaperManager.FLAG_LOCK)
                lockBmp.recycle()
            }
            if (MizanPrefs.isAutoHomeEnabled(applicationContext)) {
                val homeBmp = MizanWallpaperRenderer.renderWallpaperBitmap(applicationContext, suggestion, false)
                wm.setBitmap(homeBmp, null, true, WallpaperManager.FLAG_SYSTEM)
                homeBmp.recycle()
            }
            if (MizanPrefs.isAutoWidgetEnabled(applicationContext)) {
                MizanAppWidgetProvider.updateAllWidgets(applicationContext, suggestion)
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val UNIQUE_PERIODIC_NAME = "mizan_periodic_auto_apply"
        const val KEY_FORCE_NEXT = "force_next"

        fun scheduleWithIntervalKey(context: Context, intervalKey: String) {
            val hours = when (intervalKey) {
                "1h" -> 1L
                "3h" -> 3L
                "6h" -> 6L
                "24h" -> 24L
                else -> 3L // 'prayer' checks every 3h aligned to 5 prayer windows
            }
            val request = PeriodicWorkRequestBuilder<MizanAutoApplyWorker>(hours, TimeUnit.HOURS)
                .setInputData(workDataOf(KEY_FORCE_NEXT to true))
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_PERIODIC_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun schedulePeriodic(context: Context) {
            scheduleWithIntervalKey(context, "prayer")
        }
    }
}
