package com.example.coopgrid.employer.dashboard.features.job_post.data

import com.example.coopgrid.employer.dashboard.features.job_post.data.dto.JobHistoryResponseDto
import com.example.coopgrid.employer.dashboard.features.job_post.data.dto.JobPostDto
import com.example.coopgrid.employer.dashboard.features.job_post.data.dto.JobPostResponseDto
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface JobPostApiService {

    @POST("api/v1/employer/jobs")
    suspend fun createJobPost(
        @Body request: JobPostDto
    ): Response<JobPostResponseDto>

    @GET("api/v1/employer/jobs")
    suspend fun getEmployerJobHistory(
        @Query("employerId") employerId: String
    ): Response<JobHistoryResponseDto>
}