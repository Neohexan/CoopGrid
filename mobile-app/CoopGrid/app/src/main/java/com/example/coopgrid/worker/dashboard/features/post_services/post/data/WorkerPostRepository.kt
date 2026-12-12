package com.example.coopgrid.worker.dashboard.features.post_services.post.data

import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.WorkerPostApiService
import android.util.Log
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.mapper.WorkerPostListing
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.mapper.toCreateRequestDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.mapper.toDomainListing
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.ApiActionResponseDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.CreateWorkerPostRequestDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.UpdatePostStatusRequestDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.UpdateWorkerPostRequestDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.UploadedMediaResponseDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.WorkerPostListResponseDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.WorkerPostResponseDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MultipartBody
import javax.inject.Inject
import javax.inject.Singleton

sealed interface WorkerPostResult<out T> {
    data class Success<T>(val data: T) : WorkerPostResult<T>
    data class Error(
        val message: String,
        val code: Int? = null,
        val cause: Throwable? = null
    ) : WorkerPostResult<Nothing>
}

@Singleton
class WorkerPostRepository @Inject constructor(
    private val apiService: WorkerPostApiService
) {
    companion object {
        private const val TAG = "WorkerPostRepo"
    }
    private val prettyJson = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }


    // 1. UI State se Request DTO banata hai, payload log karta hai, aur POST API fire karta hai
    suspend fun createWorkerPost(
        uiState: WorkerPostUiState
    ): WorkerPostResult<WorkerPostListing> = withContext(Dispatchers.IO) {
        val actionTag = "createWorkerPost"
        Log.d(TAG, "[$actionTag] Start -> mapping UiState for category=${uiState.selectedCategory}")

        try {
            // Step A: UI state ko CreateWorkerPostRequestDto mein map karna
            val requestDto: CreateWorkerPostRequestDto = uiState.toCreateRequestDto()
            val jsonPayload = runCatching {
                prettyJson.encodeToString(requestDto)
            }.getOrElse { ex ->
                Log.w(TAG, "[$actionTag] Failed to encode requestDto -> ${ex.localizedMessage}")
                requestDto.toString()
            }
            Log.d(TAG, "[$actionTag] >>> REQUEST JSON:\n$jsonPayload")

            // Step B: Network call fire karna
            Log.i(TAG, "[$actionTag] Firing POST api/v1/worker-posts ...")
            val response = apiService.createWorkerPost(requestDto)

            // Step C: Response status aur DTO log karna
            if (response.isSuccessful) {
                val body: WorkerPostResponseDto? = response.body()
                val responseJson = body?.let { dto ->
                    runCatching { prettyJson.encodeToString(dto) }.getOrElse { dto.toString() }
                } ?: "null"
                Log.d(TAG, "[$actionTag] <<< RESPONSE (${response.code()}):\n$responseJson")

                if (body != null) {
                    val listing = body.toDomainListing()
                    Log.i(TAG, "[$actionTag] Success -> created post id=${listing.id}, status=${listing.status}")
                    WorkerPostResult.Success(listing)
                } else {
                    Log.e(TAG, "[$actionTag] Empty response body with HTTP ${response.code()}")
                    WorkerPostResult.Error(
                        message = "Empty server response while creating post",
                        code = response.code()
                    )
                }
            } else {
                val rawError = response.errorBody()?.string().orEmpty()
                Log.e(
                    TAG,
                    "[$actionTag] HTTP Error -> code=${response.code()}, message=${response.message()}, errorBody=$rawError"
                )
                WorkerPostResult.Error(
                    message = rawError.ifBlank { response.message().ifBlank { "Failed to create post" } },
                    code = response.code()
                )
            }
        } catch (ex: Exception) {
            Log.e(TAG, "[$actionTag] Exception while creating post -> ${ex.localizedMessage}", ex)
            WorkerPostResult.Error(
                message = ex.localizedMessage ?: "Network or serialization error while creating post",
                cause = ex
            )
        }
    }

    // 2. Multipart photo upload karke media_id + url return karta hai
    suspend fun uploadPostPhoto(
        filePart: MultipartBody.Part
    ): WorkerPostResult<UploadedMediaResponseDto> = withContext(Dispatchers.IO) {
        val actionTag = "uploadPostPhoto"
        Log.d(TAG, "[$actionTag] Start -> uploading multipart file partName=${filePart.headers?.get("Content-Disposition")}")

        try {
            Log.i(TAG, "[$actionTag] Firing MULTIPART POST api/v1/worker-posts/media ...")
            val response = apiService.uploadPostPhoto(filePart)

            if (response.isSuccessful) {
                val body = response.body()
                val responseJson = body?.let { dto ->
                    runCatching { prettyJson.encodeToString(dto) }.getOrElse { dto.toString() }
                } ?: "null"
                Log.d(TAG, "[$actionTag] <<< RESPONSE (${response.code()}):\n$responseJson")

                if (body != null && body.mediaId.isNotBlank()) {
                    Log.i(TAG, "[$actionTag] Success -> mediaId=${body.mediaId}")
                    WorkerPostResult.Success(body)
                } else {
                    Log.e(TAG, "[$actionTag] Missing mediaId in response body (HTTP ${response.code()})")
                    WorkerPostResult.Error(
                        message = "Invalid media upload response from server",
                        code = response.code()
                    )
                }
            } else {
                val rawError = response.errorBody()?.string().orEmpty()
                Log.e(TAG, "[$actionTag] HTTP Error -> code=${response.code()}, errorBody=$rawError")
                WorkerPostResult.Error(
                    message = rawError.ifBlank { response.message().ifBlank { "Photo upload failed" } },
                    code = response.code()
                )
            }
        } catch (ex: Exception) {
            Log.e(TAG, "[$actionTag] Exception during photo upload -> ${ex.localizedMessage}", ex)
            WorkerPostResult.Error(
                message = ex.localizedMessage ?: "Photo upload failed",
                cause = ex
            )
        }
    }

    // 3. Single post detail fetch karta hai
    suspend fun getWorkerPostById(
        postId: String
    ): WorkerPostResult<WorkerPostListing> = withContext(Dispatchers.IO) {
        val actionTag = "getWorkerPostById"
        Log.d(TAG, "[$actionTag] Start -> postId=$postId")

        try {
            val response = apiService.getWorkerPostById(postId)
            if (response.isSuccessful) {
                val body = response.body()
                val responseJson = body?.let { dto ->
                    runCatching { prettyJson.encodeToString(dto) }.getOrElse { dto.toString() }
                } ?: "null"
                Log.d(TAG, "[$actionTag] <<< RESPONSE (${response.code()}):\n$responseJson")
                if (body != null) {
                    WorkerPostResult.Success(body.toDomainListing())
                } else {
                    Log.e(TAG, "[$actionTag] Empty body for postId=$postId")
                    WorkerPostResult.Error("Post not found in response", response.code())
                }
            } else {
                val rawError = response.errorBody()?.string().orEmpty()
                Log.e(TAG, "[$actionTag] HTTP Error -> code=${response.code()}, errorBody=$rawError")
                WorkerPostResult.Error(
                    message = rawError.ifBlank { response.message().ifBlank { "Failed to load post" } },
                    code = response.code()
                )
            }
        } catch (ex: Exception) {
            Log.e(TAG, "[$actionTag] Exception -> ${ex.localizedMessage}", ex)
            WorkerPostResult.Error(ex.localizedMessage ?: "Error loading post", cause = ex)
        }
    }

    // 4. Current user ke apne posts fetch karta hai
    suspend fun getMyWorkerPosts(
        category: String? = null,
        status: String? = null,
        page: Int = 1,
        pageSize: Int = 20
    ): WorkerPostResult<List<WorkerPostListing>> = withContext(Dispatchers.IO) {
        val actionTag = "getMyWorkerPosts"
        Log.d(TAG, "[$actionTag] Start -> category=$category, status=$status, page=$page, pageSize=$pageSize")

        try {
            val response = apiService.getMyWorkerPosts(
                category = category,
                status = status,
                page = page,
                pageSize = pageSize
            )
            if (response.isSuccessful) {
                val body: WorkerPostListResponseDto? = response.body()
                val responseJson = body?.let { dto ->
                    runCatching { prettyJson.encodeToString(dto) }.getOrElse { dto.toString() }
                } ?: "null"
                Log.d(TAG, "[$actionTag] <<< RESPONSE (${response.code()}):\n$responseJson")

                val mappedList = body?.items.orEmpty().map { it.toDomainListing() }
                Log.i(TAG, "[$actionTag] Success -> count=${mappedList.size}, hasMore=${body?.hasMore}")
                WorkerPostResult.Success(mappedList)
            } else {
                val rawError = response.errorBody()?.string().orEmpty()
                Log.e(TAG, "[$actionTag] HTTP Error -> code=${response.code()}, errorBody=$rawError")
                WorkerPostResult.Error(
                    message = rawError.ifBlank { response.message().ifBlank { "Failed to load my posts" } },
                    code = response.code()
                )
            }
        } catch (ex: Exception) {
            Log.e(TAG, "[$actionTag] Exception -> ${ex.localizedMessage}", ex)
            WorkerPostResult.Error(ex.localizedMessage ?: "Error loading my posts", cause = ex)
        }
    }

    // 5. Public/filtered feed posts fetch karta hai
    suspend fun getWorkerPostsFeed(
        category: String? = null,
        availabilityId: String? = null,
        location: String? = null,
        page: Int = 1,
        pageSize: Int = 20
    ): WorkerPostResult<List<WorkerPostListing>> = withContext(Dispatchers.IO) {
        val actionTag = "getWorkerPostsFeed"
        Log.d(
            TAG,
            "[$actionTag] Start -> category=$category, availabilityId=$availabilityId, location=$location, page=$page"
        )

        try {
            val response = apiService.getWorkerPostsFeed(
                category = category,
                availabilityId = availabilityId,
                location = location,
                page = page,
                pageSize = pageSize
            )
            if (response.isSuccessful) {
                val body = response.body()
                val responseJson = body?.let { dto ->
                    runCatching { prettyJson.encodeToString(dto) }.getOrElse { dto.toString() }
                } ?: "null"
                Log.d(TAG, "[$actionTag] <<< RESPONSE (${response.code()}):\n$responseJson")
                val mappedList = body?.items.orEmpty().map { it.toDomainListing() }
                Log.i(TAG, "[$actionTag] Success -> count=${mappedList.size}, hasMore=${body?.hasMore}")
                WorkerPostResult.Success(mappedList)
            } else {
                val rawError = response.errorBody()?.string().orEmpty()
                Log.e(TAG, "[$actionTag] HTTP Error -> code=${response.code()}, errorBody=$rawError")
                WorkerPostResult.Error(
                    message = rawError.ifBlank { response.message().ifBlank { "Failed to load posts feed" } },
                    code = response.code()
                )
            }
        } catch (ex: Exception) {
            Log.e(TAG, "[$actionTag] Exception -> ${ex.localizedMessage}", ex)
            WorkerPostResult.Error(ex.localizedMessage ?: "Error loading posts feed", cause = ex)
        }
    }

    // 6. Existing post ko update karta hai
    suspend fun updateWorkerPost(
        postId: String,
        requestDto: UpdateWorkerPostRequestDto
    ): WorkerPostResult<WorkerPostListing> = withContext(Dispatchers.IO) {
        val actionTag = "updateWorkerPost"
        Log.d(TAG, "[$actionTag] Start -> postId=$postId")
        val jsonPayload = runCatching {
            prettyJson.encodeToString(requestDto)
        }.getOrElse { ex ->
            Log.w(TAG, "[$actionTag] Failed to encode requestDto -> ${ex.localizedMessage}")
            requestDto.toString()
        }
        Log.d(TAG, "[$actionTag] >>> REQUEST JSON:\n$jsonPayload")

        try {
            val response = apiService.updateWorkerPost(postId = postId, request = requestDto)
            if (response.isSuccessful) {
                val body = response.body()
                val responseJson = body?.let { dto ->
                    runCatching { prettyJson.encodeToString(dto) }.getOrElse { dto.toString() }
                } ?: "null"
                Log.d(TAG, "[$actionTag] <<< RESPONSE (${response.code()}):\n$responseJson")
                if (body != null) {
                    WorkerPostResult.Success(body.toDomainListing())
                } else {
                    WorkerPostResult.Error("Empty response after post update", response.code())
                }
            } else {
                val rawError = response.errorBody()?.string().orEmpty()
                Log.e(TAG, "[$actionTag] HTTP Error -> code=${response.code()}, errorBody=$rawError")
                WorkerPostResult.Error(
                    message = rawError.ifBlank { response.message().ifBlank { "Failed to update post" } },
                    code = response.code()
                )
            }
        } catch (ex: Exception) {
            Log.e(TAG, "[$actionTag] Exception -> ${ex.localizedMessage}", ex)
            WorkerPostResult.Error(ex.localizedMessage ?: "Error updating post", cause = ex)
        }
    }

    // 7. Post status (ACTIVE / PAUSED / SOLD_OUT / ARCHIVED) update karta hai
    suspend fun updateWorkerPostStatus(
        postId: String,
        status: String
    ): WorkerPostResult<WorkerPostListing> = withContext(Dispatchers.IO) {
        val actionTag = "updateWorkerPostStatus"
        val payload = UpdatePostStatusRequestDto(status = status)
        Log.d(TAG, "[$actionTag] Start -> postId=$postId")
        val jsonPayload = runCatching {
            prettyJson.encodeToString(payload)
        }.getOrElse { ex ->
            Log.w(TAG, "[$actionTag] Failed to encode requestDto -> ${ex.localizedMessage}")
            payload.toString()
        }
        Log.d(TAG, "[$actionTag] >>> REQUEST JSON:\n$jsonPayload")

        try {
            val response = apiService.updateWorkerPostStatus(postId = postId, request = payload)
            if (response.isSuccessful) {
                val body = response.body()
                val responseJson = body?.let { dto ->
                    runCatching { prettyJson.encodeToString(dto) }.getOrElse { dto.toString() }
                } ?: "null"
                Log.d(TAG, "[$actionTag] <<< RESPONSE (${response.code()}):\n$responseJson")
                if (body != null) {
                    WorkerPostResult.Success(body.toDomainListing())
                } else {
                    WorkerPostResult.Error("Empty response after status update", response.code())
                }
            } else {
                val rawError = response.errorBody()?.string().orEmpty()
                Log.e(TAG, "[$actionTag] HTTP Error -> code=${response.code()}, errorBody=$rawError")
                WorkerPostResult.Error(
                    message = rawError.ifBlank { response.message().ifBlank { "Failed to update post status" } },
                    code = response.code()
                )
            }
        } catch (ex: Exception) {
            Log.e(TAG, "[$actionTag] Exception -> ${ex.localizedMessage}", ex)
            WorkerPostResult.Error(ex.localizedMessage ?: "Error updating post status", cause = ex)
        }
    }

    // 8. Post delete karta hai
    suspend fun deleteWorkerPost(
        postId: String
    ): WorkerPostResult<ApiActionResponseDto> = withContext(Dispatchers.IO) {
        val actionTag = "deleteWorkerPost"
        Log.d(TAG, "[$actionTag] Start -> postId=$postId")

        try {
            val response = apiService.deleteWorkerPost(postId)
            if (response.isSuccessful) {
                val body = response.body() ?: ApiActionResponseDto(success = true)
                val responseJson = body?.let { dto ->
                    runCatching { prettyJson.encodeToString(dto) }.getOrElse { dto.toString() }
                } ?: "null"
                Log.d(TAG, "[$actionTag] <<< RESPONSE (${response.code()}):\n$responseJson")
                Log.i(TAG, "[$actionTag] Success -> deleted postId=$postId")
                WorkerPostResult.Success(body)
            } else {
                val rawError = response.errorBody()?.string().orEmpty()
                Log.e(TAG, "[$actionTag] HTTP Error -> code=${response.code()}, errorBody=$rawError")
                WorkerPostResult.Error(
                    message = rawError.ifBlank { response.message().ifBlank { "Failed to delete post" } },
                    code = response.code()
                )
            }
        } catch (ex: Exception) {
            Log.e(TAG, "[$actionTag] Exception -> ${ex.localizedMessage}", ex)
            WorkerPostResult.Error(ex.localizedMessage ?: "Error deleting post", cause = ex)
        }
    }
}