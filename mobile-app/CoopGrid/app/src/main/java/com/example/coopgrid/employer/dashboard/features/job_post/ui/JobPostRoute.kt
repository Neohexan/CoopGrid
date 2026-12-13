package com.example.coopgrid.employer.dashboard.features.job_post.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel.JobPostEffect
import com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel.JobPostEvent
import com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel.JobPostViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JobPostRoute(
    viewModel: JobPostViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onSubmitSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showDatePicker by remember { mutableStateOf(false) }
    val prefCategory by viewModel.employerCategoryFlow.collectAsStateWithLifecycle()
    val prefAddress by viewModel.fullAddressFlow.collectAsStateWithLifecycle()

    LaunchedEffect(prefCategory, prefAddress) {
        viewModel.initializeFromPreferences(
            rawCategory = prefCategory,
            savedAddress = prefAddress
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onEvent(JobPostEvent.PhotoSelected(context = context, uri = uri))
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                JobPostEffect.OpenDatePicker -> {
                    showDatePicker = true
                }

                is JobPostEffect.ShowMessage -> {
                    snackbarHostState.showSnackbar(effect.message)
                }

                JobPostEffect.JobPostedSuccess -> {
                    snackbarHostState.showSnackbar("Job posted successfully")
                    onSubmitSuccess()
                }
            }
        }
    }

    if (showDatePicker) {
        JobStartDateDialog(
            onDismiss = { showDatePicker = false },
            onDateSelected = { millis ->
                val formatted = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
                viewModel.onEvent(JobPostEvent.StartDateSelected(formatted))
                showDatePicker = false
            }
        )
    }

    JobPostScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onBackClick = onNavigateBack,
        onPickPhotoClick = {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        modifier = modifier
    )
}