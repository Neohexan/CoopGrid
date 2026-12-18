package com.example.coopgrid.worker.dashboard.features.post_services.post.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.local.entity.WorkerPostEntity

@Dao
interface WorkerPostDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: WorkerPostEntity)
}
