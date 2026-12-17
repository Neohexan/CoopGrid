package com.example.coopgrid.worker.dashboard.features.post_services.post.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class CreateWorkerPostResponseDto(
    @SerialName("status") val status: String,
    @SerialName("message") val message: String,
    @SerialName("post_id") val postId: String
)

@Serializable
data class CreateWorkerPostRequestDto(
    @SerialName("category")
    val category: String,
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String,
    @SerialName("original_price")
    val originalPrice: Int? = null,
    @SerialName("offer_price")
    val offerPrice: Int,
    @SerialName("rate_unit_id")
    val rateUnitId: String,
    @SerialName("availability_id")
    val availabilityId: String,
    @SerialName("location_text")
    val locationText: String,
    @SerialName("latitude")
    val latitude: Double,
    @SerialName("longitude")
    val longitude: Double,
    @SerialName("photo_media_id")
    val photoMediaId: String? = null,

    // Skilled Worker payload (when category == SKILLED_WORKER)
    @SerialName("skilled_worker_details")
    val skilledWorkerDetails: SkilledWorkerPostDto? = null,

    // Machinery Rental payload (when category == MACHINERY_RENTAL)
    @SerialName("machinery_rental_details")
    val machineryRentalDetails: MachineryRentalPostDto? = null,

    // Agri Supplies payload (when category == AGRI_SUPPLIES)
    @SerialName("agri_supplies_details")
    val agriSuppliesDetails: AgriSuppliesPostDto? = null
)

@Serializable
data class SkilledWorkerPostDto(
    @SerialName("skill")
    val skill: String
)

@Serializable
data class MachineryRentalPostDto(
    @SerialName("machine_id")
    val machineId: String,
    @SerialName("machine_name_snapshot")
    val machineNameSnapshot: String,
    @SerialName("operator_included")
    val operatorIncluded: Boolean? = null,
    @SerialName("fuel_included")
    val fuelIncluded: Boolean? = null
)

@Serializable
data class AgriSuppliesPostDto(
    @SerialName("item_name")
    val itemName: String,
    @SerialName("available_quantity")
    val availableQuantity: Double,
    @SerialName("quantity_unit_id")
    val quantityUnitId: String,
    @SerialName("fulfillment_id")
    val fulfillmentId: String
)

@Serializable
data class WorkerPostResponseDto(
    @SerialName("id")
    val postId: String,
    @SerialName("category")
    val category: String,
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String,
    @SerialName("original_price")
    val originalPrice: Int? = null,
    @SerialName("offer_price")
    val offerPrice: Int,
    @SerialName("rate_unit_id")
    val rateUnitId: String,
    @SerialName("availability_id")
    val availabilityId: String,
    @SerialName("location_text")
    val locationText: String,
    @SerialName("photo_url")
    val photoUrl: String? = null,
    @SerialName("status")
    val status: String = "ACTIVE",
    @SerialName("created_at")
    val createdAt: String? = null
)

@Serializable
data class UpdateWorkerPostRequestDto(
    @SerialName("title")
    val title: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("original_price")
    val originalPrice: Int? = null,
    @SerialName("offer_price")
    val offerPrice: Int? = null,
    @SerialName("rate_unit_id")
    val rateUnitId: String? = null,
    @SerialName("availability_id")
    val availabilityId: String? = null,
    @SerialName("location_text")
    val locationText: String? = null,
    @SerialName("photo_media_id")
    val photoMediaId: String? = null,
    @SerialName("machinery_rental_details")
    val machineryRentalDetails: MachineryRentalPostDto? = null,
    @SerialName("agri_supplies_details")
    val agriSuppliesDetails: AgriSuppliesPostDto? = null
)

@Serializable
data class UpdatePostStatusRequestDto(
    @SerialName("status")
    val status: String // e.g., "ACTIVE", "PAUSED", "SOLD_OUT", "ARCHIVED"
)

@Serializable
data class WorkerPostListResponseDto(
    @SerialName("items")
    val items: List<WorkerPostResponseDto> = emptyList(),
    @SerialName("page")
    val page: Int = 1,
    @SerialName("has_more")
    val hasMore: Boolean = false
)

@Serializable
data class ApiActionResponseDto(
    @SerialName("success")
    val success: Boolean = true,
    @SerialName("message")
    val message: String? = null
)