package com.example.coopgrid.employer.dashboard.features.job_post.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CommonJobCardUiState
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CommonJobPostCard
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CompanyJobPostCard
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CompanyJobUiState
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.FarmerJobPostCard
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.FarmerJobUiState
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.HouseholdJobPostCard
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.HouseholdJobUiState
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.WholesalerJobPostCard
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.WholesalerJobUiState
import com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel.EmployerJobCategory
import com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel.JobPostUiStates

@Composable
private fun PreviewFrame(content: @Composable () -> Unit) {
    MaterialTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}

// 1. Common Card Preview
@Preview(name = "1. Common Job Post Card", showBackground = true)
@Composable
private fun PreviewCommonJobPostCard() {
    PreviewFrame {
        CommonJobPostCard(
            state = CommonJobCardUiState(
                jobTitle = "Ghar aur aas-paas safai ke liye helper",
                description = "Subah 9 baje se kaam shuru hoga, safai aur saman set karna hai.",
                workersCount = 2,
                locationText = "Sector 12, Civil Lines",
                startDateText = "Tomorrow",
                durationText = "1 Day"
            ),
            onTitleChange = {},
            onDescriptionChange = {},
            onWorkersCountChange = {},
            onLocationChange = {},
            onStartDateClick = {},
            onDurationChange = {},
            onPhotoClick = {},
            modifier = Modifier.padding(12.dp)
        )
    }
}

// 2. Household Card Preview
@Preview(name = "2. Household Job Post Card", showBackground = true)
@Composable
private fun PreviewHouseholdJobPostCard() {
    PreviewFrame {
        HouseholdJobPostCard(
            state = HouseholdJobUiState(
                wageAmount = "500",
                selectedWageUnit = "PER_DAY",
                workType = "Cleaning",
                timeSlot = "Morning",
                toolsProvidedAtHome = true,
                genderPreference = "Any"
            ),
            onWageAmountChange = {},
            onWageUnitSelect = {},
            onWorkTypeSelect = {},
            onTimeSlotSelect = {},
            onToolsProvidedSelect = {},
            onGenderPreferenceSelect = {},
            modifier = Modifier.padding(12.dp)
        )
    }
}

// 3. Farmer Card Preview
@Preview(name = "3. Farmer Job Post Card", showBackground = true)
@Composable
private fun PreviewFarmerJobPostCard() {
    PreviewFrame {
        FarmerJobPostCard(
            state = FarmerJobUiState(
                wageAmount = "1200",
                selectedWageUnit = "PER_ACRE",
                farmWorkType = "Harvesting",
                cropOrLandInfo = "2 Acre Paddy",
                toolsArrangement = "Farmer Provides",
                foodProvided = true
            ),
            onWageAmountChange = {},
            onWageUnitSelect = {},
            onFarmWorkTypeSelect = {},
            onCropOrLandInfoChange = {},
            onToolsArrangementSelect = {},
            onFoodProvidedSelect = {},
            modifier = Modifier.padding(12.dp)
        )
    }
}

// 4. Company Card Preview
@Preview(name = "4. Company Job Post Card", showBackground = true)
@Composable
private fun PreviewCompanyJobPostCard() {
    PreviewFrame {
        CompanyJobPostCard(
            state = CompanyJobUiState(
                wageAmount = "15000",
                selectedWageUnit = "MONTHLY",
                roleType = "Helper / Office Boy",
                experienceLevel = "Fresher",
                shiftTiming = "Custom Hours",
                customShiftNote = "10:00 AM - 6:00 PM"
            ),
            onWageAmountChange = {},
            onWageUnitSelect = {},
            onRoleTypeSelect = {},
            onExperienceLevelSelect = {},
            onShiftTimingSelect = {},
            onCustomShiftNoteChange = {},
            modifier = Modifier.padding(12.dp)
        )
    }
}

// 5. Wholesaler Card Preview
@Preview(name = "5. Wholesaler Job Post Card", showBackground = true)
@Composable
private fun PreviewWholesalerJobPostCard() {
    PreviewFrame {
        WholesalerJobPostCard(
            state = WholesalerJobUiState(
                wageAmount = "25",
                selectedWageUnit = "PER_BAG",
                tradeWorkType = "Loading / Unloading",
                goodsType = "Grains / Sacks",
                heavyLiftingRequired = true
            ),
            onWageAmountChange = {},
            onWageUnitSelect = {},
            onTradeWorkTypeSelect = {},
            onGoodsTypeSelect = {},
            onHeavyLiftingSelect = {},
            modifier = Modifier.padding(12.dp)
        )
    }
}

// 6. Full Screen Previews — Ek-Ek Category Ke Liye
@Preview(name = "Screen - Household", showBackground = true, heightDp = 1150)
@Composable
private fun PreviewJobPostScreenHousehold() {
    val snackbarHostState = remember { SnackbarHostState() }
    PreviewFrame {
        JobPostScreen(
            uiState = JobPostUiStates(
                employerCategory = EmployerJobCategory.HOUSEHOLD,
                postingAsLabel = "Posting as: Household",
                commonState = CommonJobCardUiState(
                    jobTitle = "Ghar ki safai aur shifting helper",
                    description = "Room safai aur 2-3 halka box shift karna hai.",
                    workersCount = 1,
                    locationText = "Model Town"
                ),
                householdState = HouseholdJobUiState(
                    wageAmount = "500",
                    selectedWageUnit = "PER_DAY",
                    workType = "Cleaning",
                    timeSlot = "Morning",
                    toolsProvidedAtHome = true
                )
            ),
            snackbarHostState = snackbarHostState,
            onEvent = {},
            onBackClick = {},
            onPickPhotoClick = {}
        )
    }
}

@Preview(name = "Screen - Farmer", showBackground = true, heightDp = 1150)
@Composable
private fun PreviewJobPostScreenFarmer() {
    val snackbarHostState = remember { SnackbarHostState() }
    PreviewFrame {
        JobPostScreen(
            uiState = JobPostUiStates(
                employerCategory = EmployerJobCategory.FARMER,
                postingAsLabel = "Posting as: Farmer",
                commonState = CommonJobCardUiState(
                    jobTitle = "Dhan katai ke liye mazdoor",
                    description = "Khet par subah 7 baje pahunchana hai.",
                    workersCount = 4,
                    locationText = "Rampur Khet Road"
                ),
                farmerState = FarmerJobUiState(
                    wageAmount = "1100",
                    selectedWageUnit = "PER_ACRE",
                    farmWorkType = "Harvesting",
                    cropOrLandInfo = "3 Acre",
                    toolsArrangement = "Farmer Provides",
                    foodProvided = true
                )
            ),
            snackbarHostState = snackbarHostState,
            onEvent = {},
            onBackClick = {},
            onPickPhotoClick = {}
        )
    }
}

@Preview(name = "Screen - Company", showBackground = true, heightDp = 1150)
@Composable
private fun PreviewJobPostScreenCompany() {
    val snackbarHostState = remember { SnackbarHostState() }
    PreviewFrame {
        JobPostScreen(
            uiState = JobPostUiStates(
                employerCategory = EmployerJobCategory.COMPANY,
                postingAsLabel = "Posting as: Company",
                commonState = CommonJobCardUiState(
                    jobTitle = "Godown & office helper",
                    description = "Regular daily kaam ke liye helper chahiye.",
                    workersCount = 2,
                    locationText = "Industrial Area Phase 2"
                ),
                companyState = CompanyJobUiState(
                    wageAmount = "14000",
                    selectedWageUnit = "MONTHLY",
                    roleType = "Helper / Office Boy",
                    experienceLevel = "Fresher",
                    shiftTiming = "Day Shift"
                )
            ),
            snackbarHostState = snackbarHostState,
            onEvent = {},
            onBackClick = {},
            onPickPhotoClick = {}
        )
    }
}

@Preview(name = "Screen - Wholesaler", showBackground = true, heightDp = 1150)
@Composable
private fun PreviewJobPostScreenWholesaler() {
    val snackbarHostState = remember { SnackbarHostState() }
    PreviewFrame {
        JobPostScreen(
            uiState = JobPostUiStates(
                employerCategory = EmployerJobCategory.WHOLESALER,
                postingAsLabel = "Posting as: Wholesaler",
                commonState = CommonJobCardUiState(
                    jobTitle = "Anaaj bori loading / unloading",
                    description = "Mandi godown mein truck se bori utarni hai.",
                    workersCount = 3,
                    locationText = "Anaj Mandi Gate 2"
                ),
                wholesalerState = WholesalerJobUiState(
                    wageAmount = "20",
                    selectedWageUnit = "PER_BAG",
                    tradeWorkType = "Loading / Unloading",
                    goodsType = "Grains / Sacks",
                    heavyLiftingRequired = true
                )
            ),
            snackbarHostState = snackbarHostState,
            onEvent = {},
            onBackClick = {},
            onPickPhotoClick = {}
        )
    }
}