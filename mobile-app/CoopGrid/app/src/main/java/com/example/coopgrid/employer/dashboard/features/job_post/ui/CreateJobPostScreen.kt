package com.example.coopgrid.employer.dashboard.features.job_post.ui


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CommonJobPostCard
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CompanyJobPostCard
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.FarmerJobPostCard
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.HouseholdJobPostCard
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.WholesalerJobPostCard
import com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel.EmployerJobCategory
import com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel.JobPostEvent
import com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel.JobPostUiStates
import com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel.RequestStatus


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobPostScreen(
    uiState: JobPostUiStates,
    snackbarHostState: SnackbarHostState,
    onEvent: (JobPostEvent) -> Unit,
    onBackClick: () -> Unit,
    onPickPhotoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val isSubmitting = uiState.submitStatus is RequestStatus.Loading || uiState.isSubmitting
    val isSubmitEnabled = !isSubmitting && !uiState.commonState.isPhotoUploading

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Create Job Post",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = uiState.postingAsLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick, enabled = !isSubmitting) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val errorText = uiState.generalErrorMessage
                        ?: (uiState.submitStatus as? RequestStatus.Error)?.message

                    if (errorText != null) {
                        Text(
                            text = errorText,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = { onEvent(JobPostEvent.SubmitJobPost) },
                        enabled = isSubmitEnabled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = uiState.submitButtonText,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Common Base Form Card (Universal Fields Only)
            CommonJobPostCard(
                state = uiState.commonState,
                labels = uiState.commonLabels,
                errors = uiState.commonErrors,
                onTitleChange = { onEvent(JobPostEvent.TitleChanged(it)) },
                onDescriptionChange = { onEvent(JobPostEvent.DescriptionChanged(it)) },
                onWorkersCountChange = { onEvent(JobPostEvent.WorkersCountChanged(it)) },
                onLocationChange = { onEvent(JobPostEvent.LocationChanged(it)) },
                onStartDateClick = { onEvent(JobPostEvent.StartDateClicked) },
                onDurationChange = { onEvent(JobPostEvent.DurationChanged(it)) },
                onPhotoClick = onPickPhotoClick
            )

            // 2. Category-Specific Form Card (Strictly Matches Employer Account Category)
            when (uiState.employerCategory) {
                EmployerJobCategory.HOUSEHOLD -> {
                    HouseholdJobPostCard(
                        state = uiState.householdState,
                        labels = uiState.householdLabels,
                        errors = uiState.householdErrors,
                        onWageAmountChange = { onEvent(JobPostEvent.HouseholdWageAmountChanged(it)) },
                        onWageUnitSelect = { onEvent(JobPostEvent.HouseholdWageUnitSelected(it)) },
                        onWorkTypeSelect = { onEvent(JobPostEvent.HouseholdWorkTypeSelected(it)) },
                        onTimeSlotSelect = { onEvent(JobPostEvent.HouseholdTimeSlotSelected(it)) },
                        onToolsProvidedSelect = { onEvent(JobPostEvent.HouseholdToolsProvidedSelected(it)) },
                        onGenderPreferenceSelect = { onEvent(JobPostEvent.HouseholdGenderPreferenceSelected(it)) }
                    )
                }

                EmployerJobCategory.FARMER -> {
                    FarmerJobPostCard(
                        state = uiState.farmerState,
                        labels = uiState.farmerLabels,
                        errors = uiState.farmerErrors,
                        onWageAmountChange = { onEvent(JobPostEvent.FarmerWageAmountChanged(it)) },
                        onWageUnitSelect = { onEvent(JobPostEvent.FarmerWageUnitSelected(it)) },
                        onFarmWorkTypeSelect = { onEvent(JobPostEvent.FarmerFarmWorkTypeSelected(it)) },
                        onCropOrLandInfoChange = { onEvent(JobPostEvent.FarmerCropOrLandInfoChanged(it)) },
                        onToolsArrangementSelect = { onEvent(JobPostEvent.FarmerToolsArrangementSelected(it)) },
                        onFoodProvidedSelect = { onEvent(JobPostEvent.FarmerFoodProvidedSelected(it)) }
                    )
                }

                EmployerJobCategory.COMPANY -> {
                    CompanyJobPostCard(
                        state = uiState.companyState,
                        labels = uiState.companyLabels,
                        errors = uiState.companyErrors,
                        onWageAmountChange = { onEvent(JobPostEvent.CompanyWageAmountChanged(it)) },
                        onWageUnitSelect = { onEvent(JobPostEvent.CompanyWageUnitSelected(it)) },
                        onRoleTypeSelect = { onEvent(JobPostEvent.CompanyRoleTypeSelected(it)) },
                        onExperienceLevelSelect = { onEvent(JobPostEvent.CompanyExperienceLevelSelected(it)) },
                        onShiftTimingSelect = { onEvent(JobPostEvent.CompanyShiftTimingSelected(it)) },
                        onCustomShiftNoteChange = { onEvent(JobPostEvent.CompanyCustomShiftNoteChanged(it)) }
                    )
                }

                EmployerJobCategory.WHOLESALER -> {
                    WholesalerJobPostCard(
                        state = uiState.wholesalerState,
                        labels = uiState.wholesalerLabels,
                        errors = uiState.wholesalerErrors,
                        onWageAmountChange = { onEvent(JobPostEvent.WholesalerWageAmountChanged(it)) },
                        onWageUnitSelect = { onEvent(JobPostEvent.WholesalerWageUnitSelected(it)) },
                        onTradeWorkTypeSelect = { onEvent(JobPostEvent.WholesalerTradeWorkTypeSelected(it)) },
                        onGoodsTypeSelect = { onEvent(JobPostEvent.WholesalerGoodsTypeSelected(it)) },
                        onHeavyLiftingSelect = { onEvent(JobPostEvent.WholesalerHeavyLiftingSelected(it)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobStartDateDialog(
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val datePickerState = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val selectedMillis = datePickerState.selectedDateMillis
                    if (selectedMillis != null) {
                        onDateSelected(selectedMillis)
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}