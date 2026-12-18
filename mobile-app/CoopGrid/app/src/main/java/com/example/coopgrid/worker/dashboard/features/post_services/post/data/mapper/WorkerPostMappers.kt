package com.example.coopgrid.worker.dashboard.features.post_services.post.data.mapper

import com.example.coopgrid.worker.dashboard.features.post_services.post.data.local.entity.WorkerPostEntity
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.AgriSuppliesPostDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.CreateWorkerPostRequestDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.CreateWorkerPostResponseDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.MachineryRentalPostDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.SkilledWorkerPostDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote.WorkerPostResponseDto
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostCategory
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostUiState


data class WorkerPostListing(
    val postId: String,
    val category: WorkerPostCategory,
    val title: String,
    val description: String,
    val originalPrice: Int?,
    val offerPrice: Int,
    val rateUnitId: String,
    val availabilityId: String,
    val locationText: String,
    val photoUrl: String?,
    val status: String,
    val createdAt: String?
)
fun CreateWorkerPostRequestDto.toEntity(
    response: CreateWorkerPostResponseDto,
    workerId: String?,
    createdAtEpochMs: Long = System.currentTimeMillis()
): WorkerPostEntity {
    return WorkerPostEntity(
        postId = response.postId,
        workerId = workerId,
        category = category,
        title = title,
        description = description,
        originalPrice = originalPrice,
        offerPrice = offerPrice,
        rateUnit = rateUnitId,
        availability = availabilityId,
        locationText = locationText,
        latitude = latitude,
        longitude = longitude,
        photoMediaId = photoMediaId,
        status = response.status,
        createdAtEpochMs = createdAtEpochMs
    )
}

fun WorkerPostUiState.toCreateRequestDto(): CreateWorkerPostRequestDto {
    val parsedOriginalPrice = originalPrice.trim().toIntOrNull()
    val parsedOfferPrice = offerPrice.trim().toIntOrNull() ?: 0
    val normalizedLocation = locationText.trim()
    val normalizedTitle = title.trim()
    val normalizedDescription = description.trim()

    val selectedMachine = savedMachines.find { it.id == selectedMachineId }

    return CreateWorkerPostRequestDto(
        category = selectedCategory.name,
        title = normalizedTitle,
        description = normalizedDescription,
        originalPrice = parsedOriginalPrice,
        offerPrice = parsedOfferPrice,
        rateUnitId = selectedRateUnitId,
        availabilityId = selectedAvailabilityId,
        locationText = normalizedLocation,
        latitude = latitude,
        longitude = longitude,
        photoMediaId = uploadedPhotoMediaId,
        skilledWorkerDetails = if (selectedCategory == WorkerPostCategory.SKILLED_WORKER) {
            SkilledWorkerPostDto(
                skill = selectedSkill.trim()
            )
        } else {
            null
        },
        machineryRentalDetails = if (selectedCategory == WorkerPostCategory.MACHINERY_RENTAL && selectedMachine != null) {
            MachineryRentalPostDto(
                machineId = selectedMachine.id,
                machineNameSnapshot = selectedMachine.name,
                operatorIncluded = operatorIncluded,
                fuelIncluded = fuelIncluded
            )
        } else {
            null
        },
        agriSuppliesDetails = if (selectedCategory == WorkerPostCategory.AGRI_SUPPLIES) {
            AgriSuppliesPostDto(
                itemName = selectedAgriItem.trim(),
                availableQuantity = availableQuantity.trim().toDoubleOrNull() ?: 0.0,
                quantityUnitId = selectedQuantityUnitId,
                fulfillmentId = selectedFulfillmentId
            )
        } else {
            null
        }
    )
}

fun WorkerPostResponseDto.toDomainListing(): WorkerPostListing {
    val mappedCategory = when (category.uppercase()) {
        WorkerPostCategory.MACHINERY_RENTAL.name -> WorkerPostCategory.MACHINERY_RENTAL
        WorkerPostCategory.AGRI_SUPPLIES.name -> WorkerPostCategory.AGRI_SUPPLIES
        else -> WorkerPostCategory.SKILLED_WORKER
    }

    return WorkerPostListing(
        postId = postId,
        category = mappedCategory,
        title = title,
        description = description,
        originalPrice = originalPrice,
        offerPrice = offerPrice,
        rateUnitId = rateUnitId,
        availabilityId = availabilityId,
        locationText = locationText,
        photoUrl = photoUrl,
        status = status,
        createdAt = createdAt
    )
}