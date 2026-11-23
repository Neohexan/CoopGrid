package com.example.coopgrid.employer.dashboard.features.job_post.data

import android.util.Log
import android.content.Context
import android.net.Uri
import com.example.coopgrid.employer.dashboard.features.job_post.data.dto.JobPostDto
import com.example.coopgrid.employer.dashboard.features.job_post.data.dto.toJobPostDto
import com.example.coopgrid.employer.dashboard.features.job_post.data.local.JobPostDao
import com.example.coopgrid.employer.dashboard.features.job_post.data.local.toEntity
import com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel.JobPostUiStates
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
private const val TAG = "JobPostRepository"

@Singleton
class JobPostRepository @Inject constructor (
    private val apiService: JobPostApiService,
    private val jobPostDao: JobPostDao,
    private val json: Json
) {

    suspend fun postJob(
        state: JobPostUiStates,
        employerId: String?
    ): Result<Unit> {
        return try {
            val cleanEmployerId = employerId?.trim().orEmpty()
            if (cleanEmployerId.isEmpty()) {
                val msg = "postJob() aborted -> employerId is blank"
                Log.e(TAG, msg)
                return Result.failure(IllegalArgumentException(msg))
            }
            val dto: JobPostDto = state.toJobPostDto()
            val prettyPayload = json.encodeToString(dto)

            Log.d(
                TAG,
                "postJob() started -> employerId=$cleanEmployerId, " +
                        "category=${dto.category}, title=${dto.jobTitle}, " +
                        "workers=${dto.workersCount}, photoMediaId=${dto.photoMediaId}"
                )
            Log.d(TAG, "Outgoing JobPost Payload:\n$prettyPayload")

            val response = apiService.createJobPost(dto)
            Log.d(TAG, "API response -> code=${response.code()}, isSuccessful=${response.isSuccessful}")
            if (response.isSuccessful) {
                val body = response.body()
                val remoteId = body?.jobId
                Log.i(TAG, "Job posted on server -> jobId=$remoteId, message=${body?.message}")

                val entity = dto.toEntity(
                    employerId = cleanEmployerId,
                    remoteJobId = remoteId,
                    isSynced = true
                )
                val insertedRowId = jobPostDao.insertJob(entity)
                Log.i(TAG, "Saved to Room DB -> localId=$insertedRowId, employerId=$cleanEmployerId, remoteJobId=$remoteId")

                Result.success(Unit)
            } else {
                val errorBody = response.errorBody()?.string()
                val errorMessage = "Job post failed [HTTP ${response.code()}]: ${errorBody ?: response.message()}"
                Log.e(TAG, errorMessage)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception in postJob() -> ${e.javaClass.simpleName}: ${e.localizedMessage}", e)
            Result.failure(e)
        }
    }

    fun uploadJobPhoto(context: Context, uri: Uri): Result<String> {
        // TODO: Media upload karke mediaId return karega
        return Result.success("temp_media_id")
    }

}