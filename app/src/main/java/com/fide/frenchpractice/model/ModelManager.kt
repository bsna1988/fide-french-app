package com.fide.frenchpractice.model

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.RandomAccessFile
import java.util.concurrent.TimeUnit

/**
 * Downloads and tracks the local LLM (GGUF) file.
 *
 * Design notes:
 *  - The model is NOT bundled in the APK; it is downloaded after install into
 *    internal app storage (`filesDir/models`), which is private to the app.
 *  - Downloads stream to a `.part` file and support HTTP range **resume**: if a
 *    partial file exists, an `Range: bytes=<offset>-` request continues it.
 *  - Retries a few times on failure.
 *  - The completed file is verified to exist and exceed a minimum size.
 */
class ModelManager(private val context: Context) {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val modelsDir: File
        get() = File(context.filesDir, "models").apply { if (!exists()) mkdirs() }

    private val finalFile: File get() = File(modelsDir, ModelConfig.FILE_NAME)
    private val partFile: File get() = File(modelsDir, ModelConfig.FILE_NAME + ".part")

    fun isModelDownloaded(): Boolean =
        finalFile.exists() && finalFile.length() >= ModelConfig.MIN_VALID_BYTES

    fun getModelPath(): String = finalFile.absolutePath

    /** Current on-disk bytes (partial or complete), for status display. */
    fun downloadedBytes(): Long = when {
        finalFile.exists() -> finalFile.length()
        partFile.exists() -> partFile.length()
        else -> 0L
    }

    fun deleteModel() {
        finalFile.delete()
        partFile.delete()
    }

    /**
     * Blocking, resumable download. Call from a background thread / coroutine /
     * Worker. [onProgress] reports 0–100. Throws on unrecoverable failure.
     */
    fun downloadModel(
        url: String = ModelConfig.PRIMARY_URL,
        maxRetries: Int = 3,
        isCancelled: () -> Boolean = { false },
        onProgress: (Int) -> Unit
    ) {
        if (isModelDownloaded()) {
            onProgress(100)
            return
        }

        var attempt = 0
        var lastError: Exception? = null
        while (attempt < maxRetries) {
            try {
                streamDownload(url, isCancelled, onProgress)
                // Success: promote .part to final and verify.
                if (partFile.exists()) {
                    if (finalFile.exists()) finalFile.delete()
                    if (!partFile.renameTo(finalFile)) {
                        partFile.copyTo(finalFile, overwrite = true)
                        partFile.delete()
                    }
                }
                check(isModelDownloaded()) { "Downloaded file failed verification." }
                onProgress(100)
                return
            } catch (c: CancellationException) {
                throw c
            } catch (e: Exception) {
                lastError = e
                attempt++
            }
        }
        throw lastError ?: IllegalStateException("Download failed after $maxRetries attempts")
    }

    private fun streamDownload(
        url: String,
        isCancelled: () -> Boolean,
        onProgress: (Int) -> Unit
    ) {
        val existing = if (partFile.exists()) partFile.length() else 0L

        val request = Request.Builder()
            .url(url)
            .apply { if (existing > 0) header("Range", "bytes=$existing-") }
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("HTTP ${response.code} for $url")
            }
            val body = response.body ?: error("Empty response body")

            // If the server ignored our Range request, restart from scratch.
            val resumed = response.code == 206
            if (existing > 0 && !resumed) {
                partFile.delete()
            }
            val startOffset = if (resumed) existing else 0L

            // Total = already-have + remaining advertised by this response.
            val remaining = body.contentLength()
            val total = if (remaining > 0) startOffset + remaining else -1L

            RandomAccessFile(partFile, "rw").use { out ->
                out.seek(startOffset)
                body.byteStream().use { input ->
                    val buffer = ByteArray(1 shl 16) // 64 KB
                    var downloaded = startOffset
                    var lastPct = -1
                    while (true) {
                        if (isCancelled()) throw CancellationException()
                        val read = input.read(buffer)
                        if (read == -1) break
                        out.write(buffer, 0, read)
                        downloaded += read
                        if (total > 0) {
                            val pct = ((downloaded * 100) / total).toInt().coerceIn(0, 99)
                            if (pct != lastPct) {
                                lastPct = pct
                                onProgress(pct)
                            }
                        }
                    }
                }
            }
        }
    }

    /** Internal cancellation signal used to abort the streaming loop. */
    class CancellationException : Exception()
}
