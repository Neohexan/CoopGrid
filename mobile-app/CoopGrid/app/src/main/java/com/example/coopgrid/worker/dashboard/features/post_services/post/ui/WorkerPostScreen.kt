package com.example.coopgrid.worker.dashboard.features.post_services.post.ui


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.coopgrid.worker.dashboard.features.post_services.post.components.AgriSuppliesSection
import com.example.coopgrid.worker.dashboard.features.post_services.post.components.CommonWorkerPostSection
import com.example.coopgrid.worker.dashboard.features.post_services.post.components.MachineryRentalSection
import com.example.coopgrid.worker.dashboard.features.post_services.post.components.SkilledWorkerSection
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostCategory
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostEvent
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostUiState
import com.example.coopgrid.worker.dashboard.features.post_services.strings.OptionItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerPostScreen(
    state: WorkerPostUiState,
    onEvent: (WorkerPostEvent) -> Unit,
    onPickPhotoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeRateUnits: List<OptionItem> = when (state.selectedCategory) {
        WorkerPostCategory.SKILLED_WORKER -> state.config.skilledWorker.rateUnits
        WorkerPostCategory.MACHINERY_RENTAL -> state.config.machineryRental.rateUnits
        WorkerPostCategory.AGRI_SUPPLIES -> state.config.agriSupplies.rateUnits
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.config.screenTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = { onEvent(WorkerPostEvent.SubmitClicked) },
                        enabled = !state.isSubmitting && !state.isPhotoUploading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (state.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = state.config.submittingButtonText)
                        } else {
                            Text(
                                text = state.config.submitButtonText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            if (!state.generalError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.generalError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            CommonWorkerPostSection(
                state = state,
                config = state.config.common,
                rateUnits = activeRateUnits,
                onEvent = onEvent,
                onPickPhotoClick = onPickPhotoClick
            )

            when (state.selectedCategory) {
                WorkerPostCategory.SKILLED_WORKER -> {
                    SkilledWorkerSection(
                        state = state,
                        config = state.config.skilledWorker,
                        onEvent = onEvent
                    )
                }

                WorkerPostCategory.MACHINERY_RENTAL -> {
                    MachineryRentalSection(
                        state = state,
                        config = state.config.machineryRental,
                        onEvent = onEvent
                    )
                }

                WorkerPostCategory.AGRI_SUPPLIES -> {
                    AgriSuppliesSection(
                        state = state,
                        config = state.config.agriSupplies,
                        onEvent = onEvent
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun String.toWorkerPostCategoryOrNull(): WorkerPostCategory? =
    when (this.uppercase()) {
        "SKILLED_WORKER" -> WorkerPostCategory.SKILLED_WORKER
        "MACHINERY_RENTAL" -> WorkerPostCategory.MACHINERY_RENTAL
        "AGRI_SUPPLIES" -> WorkerPostCategory.AGRI_SUPPLIES
        else -> null
    }