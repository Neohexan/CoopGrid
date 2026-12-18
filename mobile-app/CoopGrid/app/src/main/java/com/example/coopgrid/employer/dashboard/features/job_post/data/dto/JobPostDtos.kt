package com.example.coopgrid.employer.dashboard.features.job_post.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class JobPostDto(
    @SerialName("category")
    val category: String = "",

    @SerialName("job_title")
    val jobTitle: String = "",

    @SerialName("description")
    val description: String = "",

    @SerialName("workers_count")
    val workersCount: Int = 1,

    @SerialName("location_text")
    val locationText: String = "",

    @SerialName("latitude")
    val latitude: Double? = null,

    @SerialName("longitude")
    val longitude: Double? = null,

    @SerialName("start_date_text")
    val startDateText: String = "Today",

    @SerialName("duration_text")
    val durationText: String = "1 Day",

    @SerialName("photo_media_id")
    val photoMediaId: String? = null,

    @SerialName("household")
    val household: HouseholdJobDto? = null,

    @SerialName("farmer")
    val farmer: FarmerJobDto? = null,

    @SerialName("company")
    val company: CompanyJobDto? = null,

    @SerialName("wholesaler")
    val wholesaler: WholesalerJobDto? = null
)

@Serializable
data class HouseholdJobDto(
    @SerialName("wage_amount")
    val wageAmount: String = "",

    @SerialName("selected_wage_unit")
    val selectedWageUnit: String = "",

    @SerialName("work_type")
    val workType: String = "",

    @SerialName("time_slot")
    val timeSlot: String = "",

    @SerialName("tools_provided_at_home")
    val toolsProvidedAtHome: Boolean? = null,

    @SerialName("gender_preference")
    val genderPreference: String? = null
)

@Serializable
data class FarmerJobDto(
    @SerialName("wage_amount")
    val wageAmount: String = "",

    @SerialName("selected_wage_unit")
    val selectedWageUnit: String = "",

    @SerialName("farm_work_type")
    val farmWorkType: String = "",

    @SerialName("crop_or_land_info")
    val cropOrLandInfo: String = "",

    @SerialName("tools_arrangement")
    val toolsArrangement: String = "",

    @SerialName("food_provided")
    val foodProvided: Boolean? = null
)

@Serializable
data class CompanyJobDto(
    @SerialName("wage_amount")
    val wageAmount: String = "",

    @SerialName("selected_wage_unit")
    val selectedWageUnit: String = "",

    @SerialName("role_type")
    val roleType: String = "",

    @SerialName("experience_level")
    val experienceLevel: String = "",

    @SerialName("shift_timing")
    val shiftTiming: String = "",

    @SerialName("custom_shift_note")
    val customShiftNote: String = ""
)

@Serializable
data class WholesalerJobDto(
    @SerialName("wage_amount")
    val wageAmount: String = "",

    @SerialName("selected_wage_unit")
    val selectedWageUnit: String = "",

    @SerialName("trade_work_type")
    val tradeWorkType: String = "",

    @SerialName("goods_type")
    val goodsType: String = "",

    @SerialName("heavy_lifting_required")
    val heavyLiftingRequired: Boolean? = null
)

@Serializable
data class JobPostResponseDto(
    @SerialName("success")
    val success: Boolean = true,

    @SerialName("message")
    val message: String? = null,

    @SerialName("job_id")
    val jobId: String? = null,

)

@Serializable
data class JobHistoryResponseDto(
    @SerialName("success")
    val success: Boolean = true,

    @SerialName("jobs")
    val jobs: List<JobPostDto> = emptyList()
)