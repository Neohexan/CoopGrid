package com.example.coopgrid.employer.dashboard.features.job_post.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface JobPostDao {

    // --- Specific Employer Queries ---

    @Query("SELECT * FROM job_posts WHERE employerId = :employerId ORDER BY createdAtMillis DESC, localId DESC")
    fun observeJobsByEmployer(employerId: String): Flow<List<JobPostEntity>>

    @Query("SELECT * FROM job_posts WHERE employerId = :employerId ORDER BY createdAtMillis DESC, localId DESC")
    suspend fun getJobsByEmployerOnce(employerId: String): List<JobPostEntity>

    @Query("SELECT * FROM job_posts WHERE employerId = :employerId AND isSynced = 0 ORDER BY createdAtMillis ASC")
    suspend fun getUnsyncedJobsByEmployer(employerId: String): List<JobPostEntity>

    @Query("DELETE FROM job_posts WHERE employerId = :employerId")
    suspend fun deleteJobsByEmployer(employerId: String)

    @Transaction
    suspend fun replaceEmployerJobs(employerId: String, jobs: List<JobPostEntity>) {
        deleteJobsByEmployer(employerId)
        if (jobs.isNotEmpty()) {
            insertAll(jobs)
        }
    }

    // --- Full Table / DB-Wide Check & Maintenance Queries ---

    @Query("SELECT * FROM job_posts ORDER BY createdAtMillis DESC, localId DESC")
    fun observeAllJobsInDb(): Flow<List<JobPostEntity>>

    @Query("SELECT * FROM job_posts ORDER BY createdAtMillis DESC, localId DESC")
    suspend fun getAllJobsInDbOnce(): List<JobPostEntity>

    @Query("SELECT COUNT(*) FROM job_posts")
    suspend fun getTotalJobCountInDb(): Int

    @Query("DELETE FROM job_posts")
    suspend fun clearAllJobsInDb()

    // --- Insert / Update ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: JobPostEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(jobs: List<JobPostEntity>)
}