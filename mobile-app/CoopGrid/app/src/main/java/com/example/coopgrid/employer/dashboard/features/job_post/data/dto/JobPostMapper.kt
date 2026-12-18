package com.example.coopgrid.employer.dashboard.features.job_post.data.dto

import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CompanyJobUiState
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.FarmerJobUiState
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.HouseholdJobUiState
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.WholesalerJobUiState
import com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel.EmployerJobCategory
import com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel.JobPostUiStates


fun HouseholdJobUiState.toHouseholdJobDto(): HouseholdJobDto = HouseholdJobDto(
    wageAmount = wageAmount.trim(),
    selectedWageUnit = selectedWageUnit,
    workType = workType,
    timeSlot = timeSlot,
    toolsProvidedAtHome = toolsProvidedAtHome,
    genderPreference = genderPreference
)

fun FarmerJobUiState.toFarmerJobDto(): FarmerJobDto = FarmerJobDto(
    wageAmount = wageAmount.trim(),
    selectedWageUnit = selectedWageUnit,
    farmWorkType = farmWorkType,
    cropOrLandInfo = cropOrLandInfo.trim(),
    toolsArrangement = toolsArrangement,
    foodProvided = foodProvided
)

fun CompanyJobUiState.toCompanyJobDto(): CompanyJobDto = CompanyJobDto(
    wageAmount = wageAmount.trim(),
    selectedWageUnit = selectedWageUnit,
    roleType = roleType,
    experienceLevel = experienceLevel,
    shiftTiming = shiftTiming,
    customShiftNote = customShiftNote.trim()
)

fun WholesalerJobUiState.toWholesalerJobDto(): WholesalerJobDto = WholesalerJobDto(
    wageAmount = wageAmount.trim(),
    selectedWageUnit = selectedWageUnit,
    tradeWorkType = tradeWorkType,
    goodsType = goodsType,
    heavyLiftingRequired = heavyLiftingRequired
)

fun JobPostUiStates.toJobPostDto(): JobPostDto {
    val common = commonState

    return JobPostDto(
        category = employerCategory.key,
        jobTitle = common.jobTitle.trim(),
        description = common.description.trim(),
        workersCount = common.workersCount,
        locationText = common.locationText.trim(),
        latitude = common.latitude,
        longitude = common.longitude ,
        startDateText = common.startDateText.trim(),
        durationText = common.durationText.trim(),
        photoMediaId = common.photoMediaId,
        household = if (employerCategory == EmployerJobCategory.HOUSEHOLD) {
            householdState.toHouseholdJobDto()
        } else {
            null
        },
        farmer = if (employerCategory == EmployerJobCategory.FARMER) {
            farmerState.toFarmerJobDto()
        } else {
            null
        },
        company = if (employerCategory == EmployerJobCategory.COMPANY) {
            companyState.toCompanyJobDto()
        } else {
            null
        },
        wholesaler = if (employerCategory == EmployerJobCategory.WHOLESALER) {
            wholesalerState.toWholesalerJobDto()
        } else {
            null
        }
    )
}