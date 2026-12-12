package com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote


import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface WorkerPostApiService {

    // --- Create & Media Upload ---

    @POST("post/workers/worker-posts")
    suspend fun createWorkerPost(
        @Body request: CreateWorkerPostRequestDto
    ): Response<WorkerPostResponseDto>

    @Multipart
    @POST("post/workers/worker-posts/media")
    suspend fun uploadPostPhoto(
        @Part file: MultipartBody.Part
    ): Response<UploadedMediaResponseDto>

    // --- Read (Single & Lists) ---

    @GET("post/workers/worker-posts/{postId}")
    suspend fun getWorkerPostById(
        @Path("postId") postId: String
    ): Response<WorkerPostResponseDto>

    @GET("post/workers/worker-posts/me")
    suspend fun getMyWorkerPosts(
        @Query("category") category: String? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): Response<WorkerPostListResponseDto>

    @GET("post/workers/worker-posts")
    suspend fun getWorkerPostsFeed(
        @Query("category") category: String? = null,
        @Query("availability_id") availabilityId: String? = null,
        @Query("location") location: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): Response<WorkerPostListResponseDto>

    // --- Update, Status & Delete ---

    @PUT("post/workers/worker-posts/{postId}")
    suspend fun updateWorkerPost(
        @Path("postId") postId: String,
        @Body request: UpdateWorkerPostRequestDto
    ): Response<WorkerPostResponseDto>

    @PATCH("post/workers/worker-posts/{postId}/status")
    suspend fun updateWorkerPostStatus(
        @Path("postId") postId: String,
        @Body request: UpdatePostStatusRequestDto
    ): Response<WorkerPostResponseDto>

    @DELETE("post/workers/worker-posts/{postId}")
    suspend fun deleteWorkerPost(
        @Path("postId") postId: String
    ): Response<ApiActionResponseDto>
}