package com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel


import android.content.Context
import android.net.Uri
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CommonJobCardErrors
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CommonJobCardLabels
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CommonJobCardUiState
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CompanyJobErrors
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CompanyJobLabels
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CompanyJobUiState
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.FarmerJobErrors
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.FarmerJobLabels
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.FarmerJobUiState
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.HouseholdJobErrors
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.HouseholdJobLabels
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.HouseholdJobUiState
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.WholesalerJobErrors
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.WholesalerJobLabels
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.WholesalerJobUiState

enum class EmployerJobCategory(val key: String) {
    HOUSEHOLD("HOUSEHOLD"),
    FARMER("FARMER"),
    COMPANY("COMPANY"),
    WHOLESALER("WHOLESALER");

    companion object {
        fun fromKey(raw: String?): EmployerJobCategory {
            val normalized = raw?.trim()?.uppercase()
            return entries.firstOrNull { it.key == normalized } ?: HOUSEHOLD
        }
    }
}

sealed interface RequestStatus {
    data object Idle : RequestStatus
    data object Loading : RequestStatus
    data object Success : RequestStatus
    data class Error(val message: String) : RequestStatus
}

data class JobPostUiStates(
    val employerCategory: EmployerJobCategory = EmployerJobCategory.HOUSEHOLD,
    val postingAsLabel: String = "Posting as: Household",
    val submitButtonText: String = "Post Job",

    // Common Base State & Errors
    val commonState: CommonJobCardUiState = CommonJobCardUiState(),
    val commonLabels: CommonJobCardLabels = CommonJobCardLabels(),
    val commonErrors: CommonJobCardErrors = CommonJobCardErrors(),

    // Category States, Labels & Errors
    val householdState: HouseholdJobUiState = HouseholdJobUiState(),
    val householdLabels: HouseholdJobLabels = HouseholdJobLabels(),
    val householdErrors: HouseholdJobErrors = HouseholdJobErrors(),

    val farmerState: FarmerJobUiState = FarmerJobUiState(),
    val farmerLabels: FarmerJobLabels = FarmerJobLabels(),
    val farmerErrors: FarmerJobErrors = FarmerJobErrors(),

    val companyState: CompanyJobUiState = CompanyJobUiState(),
    val companyLabels: CompanyJobLabels = CompanyJobLabels(),
    val companyErrors: CompanyJobErrors = CompanyJobErrors(),

    val wholesalerState: WholesalerJobUiState = WholesalerJobUiState(),
    val wholesalerLabels: WholesalerJobLabels = WholesalerJobLabels(),
    val wholesalerErrors: WholesalerJobErrors = WholesalerJobErrors(),

    // Submit & Feedback State
    val isSubmitting: Boolean = false,
    val generalErrorMessage: String? = null,
    val submitStatus: Any? = null
)

sealed interface JobPostEvent {
    // Common Events
    data class TitleChanged(val value: String) : JobPostEvent
    data class DescriptionChanged(val value: String) : JobPostEvent
    data class WorkersCountChanged(val count: Int) : JobPostEvent
    data class LocationChanged(val location: String) : JobPostEvent
    data object StartDateClicked : JobPostEvent
    data class StartDateSelected(val dateText: String) : JobPostEvent
    data class DurationChanged(val duration: String) : JobPostEvent
    data class PhotoSelected(val context: Context, val uri: Uri) : JobPostEvent

    // Household Events
    data class HouseholdWageAmountChanged(val amount: String) : JobPostEvent
    data class HouseholdWageUnitSelected(val unitCode: String) : JobPostEvent
    data class HouseholdWorkTypeSelected(val workType: String) : JobPostEvent
    data class HouseholdTimeSlotSelected(val timeSlot: String) : JobPostEvent
    data class HouseholdToolsProvidedSelected(val provided: Boolean) : JobPostEvent
    data class HouseholdGenderPreferenceSelected(val gender: String) : JobPostEvent

    // Farmer Events
    data class FarmerWageAmountChanged(val amount: String) : JobPostEvent
    data class FarmerWageUnitSelected(val unitCode: String) : JobPostEvent
    data class FarmerFarmWorkTypeSelected(val workType: String) : JobPostEvent
    data class FarmerCropOrLandInfoChanged(val info: String) : JobPostEvent
    data class FarmerToolsArrangementSelected(val arrangement: String) : JobPostEvent
    data class FarmerFoodProvidedSelected(val provided: Boolean) : JobPostEvent

    // Company Events
    data class CompanyWageAmountChanged(val amount: String) : JobPostEvent
    data class CompanyWageUnitSelected(val unitCode: String) : JobPostEvent
    data class CompanyRoleTypeSelected(val role: String) : JobPostEvent
    data class CompanyExperienceLevelSelected(val experience: String) : JobPostEvent
    data class CompanyShiftTimingSelected(val shift: String) : JobPostEvent
    data class CompanyCustomShiftNoteChanged(val note: String) : JobPostEvent

    // Wholesaler Events
    data class WholesalerWageAmountChanged(val amount: String) : JobPostEvent
    data class WholesalerWageUnitSelected(val unitCode: String) : JobPostEvent
    data class WholesalerTradeWorkTypeSelected(val workType: String) : JobPostEvent
    data class WholesalerGoodsTypeSelected(val goodsType: String) : JobPostEvent
    data class WholesalerHeavyLiftingSelected(val required: Boolean) : JobPostEvent

    // Submit Action
    data object SubmitJobPost : JobPostEvent
    data object ClearGeneralError : JobPostEvent
}

sealed interface JobPostEffect {
    data object OpenDatePicker : JobPostEffect
    data class ShowMessage(val message: String) : JobPostEffect
    data object JobPostedSuccess : JobPostEffect
}

data class JobPostPayload(
    val category: String,
    val title: String,
    val description: String,
    val workersCount: Int,
    val location: String,
    val startDate: String,
    val duration: String,
    val photoMediaId: String?,
    val wageAmount: Double,
    val wageUnit: String,
    val categoryDetails: Map<String, Any?>
)
