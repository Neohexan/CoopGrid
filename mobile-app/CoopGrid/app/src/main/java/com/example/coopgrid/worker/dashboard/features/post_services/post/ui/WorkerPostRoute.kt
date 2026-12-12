package com.example.coopgrid.worker.dashboard.features.post_services.post.ui


import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostEvent
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostViewModel

sealed interface WorkerPostEffect {
    data class PostCreated(val postId: String) : WorkerPostEffect
    data object NavigateBack : WorkerPostEffect
}

@Composable
fun WorkerPostRoute(
    onNavigateBack: () -> Unit,
    onPostPublished: (createdPostId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WorkerPostViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        viewModel.onEvent(WorkerPostEvent.PhotoPicked(uri))
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is WorkerPostEffect.PostCreated -> onPostPublished(effect.postId)
                WorkerPostEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    WorkerPostScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onPickPhotoClick = {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        modifier = modifier
    )
}