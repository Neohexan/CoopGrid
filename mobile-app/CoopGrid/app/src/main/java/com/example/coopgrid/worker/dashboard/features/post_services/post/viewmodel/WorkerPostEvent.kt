package com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel


import android.net.Uri
import com.example.coopgrid.worker.dashboard.features.post_services.strings.WorkerPostConfig

enum class WorkerPostCategory {
    SKILLED_WORKER,
    MACHINERY_RENTAL,
    AGRI_SUPPLIES
}

data class SavedMachineOption(
    val id: String,
    val name: String,
    val subtitle: String? = null
)

data class WorkerPostUiState(
    val config: WorkerPostConfig = WorkerPostConfig(),
    val selectedCategory: WorkerPostCategory = WorkerPostCategory.SKILLED_WORKER,

    // --- Common Fields ---
    val title: String = "",
    val description: String = "",
    val originalPrice: String = "",
    val offerPrice: String = "",
    val selectedRateUnitId: String = "",
    val selectedAvailabilityId: String = "TODAY",
    val locationText: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val selectedPhotoUri: Uri? = null,
    val uploadedPhotoMediaId: String? = null,
    val isPhotoUploading: Boolean = false,

    // --- Skilled Worker (Profile-Driven) ---
    val savedSkills: List<String> = emptyList(),
    val selectedSkill: String = "",
    val profileExperienceText: String = "",
    val profileServiceRadiusText: String = "",

    // --- Machinery Rental (Profile-Driven) ---
    val savedMachines: List<SavedMachineOption> = emptyList(),
    val selectedMachineId: String? = null,
    val operatorIncluded: Boolean? = null,
    val fuelIncluded: Boolean? = null,

    // --- Agri Supplies (Profile-Driven Items + Offer Stock) ---
    val savedAgriItems: List<String> = emptyList(),
    val selectedAgriItem: String = "",
    val availableQuantity: String = "",
    val selectedQuantityUnitId: String = "",
    val selectedFulfillmentId: String = "",

    // --- Validation / Error States ---
    val titleError: String? = null,
    val descriptionError: String? = null,
    val offerPriceError: String? = null,
    val locationError: String? = null,
    val skillError: String? = null,
    val machineError: String? = null,
    val agriItemError: String? = null,
    val quantityError: String? = null,
    val generalError: String? = null,

    val isSubmitting: Boolean = false
)
sealed interface WorkerPostEvent {
    // Common
    data class TitleChanged(val value: String) : WorkerPostEvent
    data class DescriptionChanged(val value: String) : WorkerPostEvent
    data class OriginalPriceChanged(val value: String) : WorkerPostEvent
    data class OfferPriceChanged(val value: String) : WorkerPostEvent
    data class RateUnitSelected(val unitId: String) : WorkerPostEvent
    data class AvailabilitySelected(val availabilityId: String) : WorkerPostEvent
    data class LocationChanged(val value: String) : WorkerPostEvent
    data class PhotoPicked(val uri: Uri?) : WorkerPostEvent
    data object ClearPhoto : WorkerPostEvent

    // Skilled Worker
    data class SkillSelected(val skill: String) : WorkerPostEvent

    // Machinery Rental
    data class SavedMachineSelected(val machineId: String) : WorkerPostEvent
    data class FuelIncludedChanged(val included: Boolean?) : WorkerPostEvent

    // Agri Supplies
    data class AgriItemSelected(val item: String) : WorkerPostEvent
    data class AvailableQuantityChanged(val value: String) : WorkerPostEvent
    data class QuantityUnitSelected(val unitId: String) : WorkerPostEvent
    data class FulfillmentOptionSelected(val fulfillmentId: String) : WorkerPostEvent

    // Submit
    data object SubmitClicked : WorkerPostEvent
}