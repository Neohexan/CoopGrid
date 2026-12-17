package com.example.coopgrid.worker.data.repo

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.coopgrid.data.utils.NativeImageCompressor
import com.example.coopgrid.worker.data.apiservice.ApiService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.UUID
import javax.inject.Inject


sealed interface MediaUploadOutcome {
    data object Uploading : MediaUploadOutcome
    data class Success(val mediaId: String, val localUri: Uri? = null) : MediaUploadOutcome
    data class Error(val message: String) : MediaUploadOutcome
}

class MediaUploader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val apiService: ApiService,
    private val prettyJson: Json
) {
    suspend fun compressAndUpload(
        uri: Uri,
        contextLabel: String = "MEDIA"
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanLabel = contextLabel.trim().ifBlank { "MEDIA" }

        val compressedFile = NativeImageCompressor.compressImage(
            context = context,
            imageUri = uri
        ) ?: return@withContext Result.failure(
            IllegalStateException("Image compression failed. Please try another image.")
        )

        if (!compressedFile.exists() || compressedFile.length() == 0L) {
            return@withContext Result.failure(
                IllegalArgumentException("Compressed file is missing or empty.")
            )
        }

        uploadFileInChunks(
            file = compressedFile,
            originalUri = uri,
            contextLabel = cleanLabel
        )
    }

    private suspend fun uploadFileInChunks(
        file: File,
        originalUri: Uri? = null,
        contextLabel: String = "MEDIA"
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanLabel = contextLabel.trim().ifBlank { "MEDIA" }
        val cleanPrefix = cleanLabel.lowercase().replace(Regex("[^a-z0-9]+"), "_")

        try {
            logCompressionStats(
                contextLabel = cleanLabel,
                originalUri = originalUri,
                compressedFile = file
            )

            val mediaId = UUID.randomUUID().toString()
            val fileName = "${cleanPrefix}_${System.currentTimeMillis()}.jpg"
            val contentType = "image/jpeg"

            val textMediaType = "text/plain".toMediaTypeOrNull()
            val mediaIdBody = mediaId.toRequestBody(textMediaType)
            val fileNameBody = fileName.toRequestBody(textMediaType)
            val contentTypeBody = contentType.toRequestBody(textMediaType)

            val fileRequestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            val filePart = MultipartBody.Part.createFormData("file", fileName, fileRequestBody)

            val response = apiService.uploadSingleMedia(
                mediaId = mediaIdBody,
                fileName = fileNameBody,
                contentType = contentTypeBody,
                file = filePart
            )

            if (!response.isSuccessful || response.body()?.success != true) {
                val serverMessage = response.body()?.message ?: response.message().ifBlank { "Unknown error" }
                val errorCode = response.code()
                return@withContext Result.failure(
                    Exception("Upload failed [Code $errorCode]: $serverMessage")
                )
            }

            val body = response.body()
            val responseJson = body?.let { dto ->
                runCatching { prettyJson.encodeToString(dto) }.getOrElse { dto.toString() }
            } ?: "null"
            Log.d(TAG, "[uploadFileInChunks] <<< RESPONSE (${response.code()}):\n$responseJson")

            val finalMediaId = body?.mediaId?.takeIf { it.isNotBlank() } ?: mediaId
            Result.success(finalMediaId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun logCompressionStats(
        contextLabel: String = "MEDIA",
        originalUri: Uri?,
        compressedFile: File
    ) {
        try {
            val compressedFileSize = compressedFile.length()
            var originalFileSize = -1L

            if (originalUri != null) {
                context.contentResolver.openFileDescriptor(originalUri, "r")?.use { pfd ->
                    originalFileSize = pfd.statSize
                }
            }

            fun formatSize(size: Long): String {
                if (size <= 0L) return "Unknown"
                val kb = size / 1024.0
                val mb = kb / 1024.0
                return if (mb >= 1.0) String.format("%.2f MB", mb) else String.format("%.2f KB", kb)
            }

            val cleanTag = contextLabel.trim().ifBlank { "MEDIA" }
            Log.i(TAG, "📊 COMPRESSION STATS for [$cleanTag]:")
            if (originalFileSize > 0L) {
                Log.i(TAG, "   - Original Size: ${formatSize(originalFileSize)} ($originalFileSize bytes)")
            }
            Log.i(TAG, "   - Compressed Size: ${formatSize(compressedFileSize)} ($compressedFileSize bytes)")

            if (originalFileSize > 0L && compressedFileSize > 0L) {
                val reductionPercent = ((originalFileSize - compressedFileSize).toDouble() / originalFileSize) * 100.0
                Log.i(TAG, "   - Space Saved: ${String.format("%.1f%%", reductionPercent)}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error calculating compression stats", e)
        }
    }

    companion object {
        private const val TAG = "MediaUploader"
    }
}
