package com.example.coopgrid.employer.dashboard.features.job_post.data.local

import com.example.coopgrid.employer.dashboard.features.job_post.data.dto.CompanyJobDto
import com.example.coopgrid.employer.dashboard.features.job_post.data.dto.FarmerJobDto
import com.example.coopgrid.employer.dashboard.features.job_post.data.dto.HouseholdJobDto
import com.example.coopgrid.employer.dashboard.features.job_post.data.dto.JobPostDto
import com.example.coopgrid.employer.dashboard.features.job_post.data.dto.WholesalerJobDto
import com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel.EmployerJobCategory


fun HouseholdJobDto.toEmbedded(): HouseholdJobEmbedded = HouseholdJobEmbedded(
    wageAmount = wageAmount,
    selectedWageUnit = selectedWageUnit,
    workType = workType,
    timeSlot = timeSlot,
    toolsProvidedAtHome = toolsProvidedAtHome,
    genderPreference = genderPreference
)

fun FarmerJobDto.toEmbedded(): FarmerJobEmbedded = FarmerJobEmbedded(
    wageAmount = wageAmount,
    selectedWageUnit = selectedWageUnit,
    farmWorkType = farmWorkType,
    cropOrLandInfo = cropOrLandInfo,
    toolsArrangement = toolsArrangement,
    foodProvided = foodProvided
)

fun CompanyJobDto.toEmbedded(): CompanyJobEmbedded = CompanyJobEmbedded(
    wageAmount = wageAmount,
    selectedWageUnit = selectedWageUnit,
    roleType = roleType,
    experienceLevel = experienceLevel,
    shiftTiming = shiftTiming,
    customShiftNote = customShiftNote
)

fun WholesalerJobDto.toEmbedded(): WholesalerJobEmbedded = WholesalerJobEmbedded(
    wageAmount = wageAmount,
    selectedWageUnit = selectedWageUnit,
    tradeWorkType = tradeWorkType,
    goodsType = goodsType,
    heavyLiftingRequired = heavyLiftingRequired
)

fun JobPostDto.toEntity(
    employerId: String,
    remoteJobId: String? = null,
    isSynced: Boolean = false,
    createdAtMillis: Long = System.currentTimeMillis()
): JobPostEntity {
    val parsedCategory = EmployerJobCategory.fromKey(category)

    return JobPostEntity(
        employerId = employerId.trim(),
        remoteJobId = remoteJobId,
        category = category,
        jobTitle = jobTitle,
        description = description,
        workersCount = workersCount,
        locationText = locationText,
        latitude = latitude,
        longitude = longitude,
        startDateText = startDateText,
        durationText = durationText,
        photoMediaId = photoMediaId,
        createdAtMillis = createdAtMillis,
        isSynced = isSynced,
        household = if (parsedCategory == EmployerJobCategory.HOUSEHOLD) household?.toEmbedded() else null,
        farmer = if (parsedCategory == EmployerJobCategory.FARMER) farmer?.toEmbedded() else null,
        company = if (parsedCategory == EmployerJobCategory.COMPANY) company?.toEmbedded() else null,
        wholesaler = if (parsedCategory == EmployerJobCategory.WHOLESALER) wholesaler?.toEmbedded() else null
    )
}