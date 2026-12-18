package com.example.coopgrid.worker.dashboard.features.post_services.post.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "worker_posts")
data class WorkerPostEntity(
    @PrimaryKey
    val postId: String,
    val workerId: String?,
    val category: String,
    val title: String,
    val description: String,
    val originalPrice: Int?,
    val offerPrice: Int,
    val rateUnit: String,
    val availability: String,
    val locationText: String,
    val latitude: Double,
    val longitude: Double,
    val photoMediaId: String?,
    val status: String,
    val createdAtEpochMs: Long
)
