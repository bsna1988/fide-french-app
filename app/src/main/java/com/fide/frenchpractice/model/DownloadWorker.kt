package com.fide.frenchpractice.model

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Background, resumable model download. Progress is published via setProgress so
 * the UI can observe it through WorkManager's LiveData/Flow. Network constraints
 * (incl. WiFi-only) are applied by the enqueuer in [DownloadScheduler].
 */
class DownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val manager = ModelManager(applicationContext)
        val url = inputData.getString(KEY_URL) ?: ModelConfig.PRIMARY_URL
        try {
            manager.downloadModel(
                url = url,
                isCancelled = { isStopped }
            ) { pct ->
                setProgressAsyncSafe(pct)
            }
            Result.success(workDataOf(KEY_PROGRESS to 100))
        } catch (c: ModelManager.CancellationException) {
            Result.failure(workDataOf(KEY_ERROR to "cancelled"))
        } catch (e: Exception) {
            // Try the fallback source once before giving up.
            if (url != ModelConfig.FALLBACK_URL) {
                try {
                    manager.downloadModel(
                        url = ModelConfig.FALLBACK_URL,
                        isCancelled = { isStopped }
                    ) { pct -> setProgressAsyncSafe(pct) }
                    return@withContext Result.success(workDataOf(KEY_PROGRESS to 100))
                } catch (_: Exception) { /* fall through */ }
            }
            Result.retry()
        }
    }

    private fun setProgressAsyncSafe(pct: Int) {
        try {
            setProgressAsync(Data.Builder().putInt(KEY_PROGRESS, pct).build())
        } catch (_: Exception) { /* ignore */ }
    }

    companion object {
        const val KEY_URL = "url"
        const val KEY_PROGRESS = "progress"
        const val KEY_ERROR = "error"
        const val UNIQUE_WORK = "model_download"
    }
}
