package com.example.coopgrid.employer.dashboard.features.job_post.ui.components

import coil3.request.crossfade
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest

data class CommonJobCardUiState(
    val jobTitle: String = "",
    val description: String = "",
    val workersCount: Int = 1,
    val locationText: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val startDateText: String = "Today",
    val durationText: String = "1 Day",
    val photoModel: Any? = null,
    val photoMediaId: String? = null,
    val isPhotoUploading: Boolean = false
)
data class Coordinates(
    val latitude: Double?,
    val longitude: Double?
)
data class CommonJobCardErrors(
    val titleError: String? = null,
    val descriptionError: String? = null,
    val workersError: String? = null,
    val locationError: String? = null,
    val startDateError: String? = null,
    val photoError: String? = null
)

data class CommonJobCardLabels(
    val sectionTitle: String = "Basic Job Details",
    val titleLabel: String = "Job Title",
    val titlePlaceholder: String = "Enter work title",
    val descriptionLabel: String = "Job Description",
    val descriptionPlaceholder: String = "Describe work details, timing, or notes",
    val workersLabel: String = "Workers Needed",
    val locationLabel: String = "Work Location",
    val locationPlaceholder: String = "Enter or confirm work location",
    val startDateLabel: String = "Start Date",
    val durationLabel: String = "Duration",
    val durationPlaceholder: String = "e.g., 1 Day, 3 Days, Ongoing",
    val photoLabel: String = "Work / Site Photo (Optional)",
    val photoAttachedText: String = "Photo attached"
)

@Composable
fun CommonJobPostCard(
    state: CommonJobCardUiState,
    labels: CommonJobCardLabels = CommonJobCardLabels(),
    errors: CommonJobCardErrors = CommonJobCardErrors(),
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onWorkersCountChange: (Int) -> Unit,
    onLocationChange: (String) -> Unit,
    onStartDateClick: () -> Unit,
    onDurationChange: (String) -> Unit,
    onPhotoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = labels.sectionTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            // 1. Job Title
            Column {
                OutlinedTextField(
                    value = state.jobTitle,
                    onValueChange = onTitleChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = errors.titleError != null,
                    label = { Text(labels.titleLabel) },
                    placeholder = { Text(labels.titlePlaceholder) },
                    shape = RoundedCornerShape(12.dp)
                )
                errors.titleError?.let { msg ->
                    FieldErrorText(msg)
                }
            }

            // 2. Job Description
            Column {
                OutlinedTextField(
                    value = state.description,
                    onValueChange = onDescriptionChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 96.dp),
                    minLines = 3,
                    maxLines = 5,
                    isError = errors.descriptionError != null,
                    label = { Text(labels.descriptionLabel) },
                    placeholder = { Text(labels.descriptionPlaceholder) },
                    shape = RoundedCornerShape(12.dp)
                )
                errors.descriptionError?.let { msg ->
                    FieldErrorText(msg)
                }
            }

            // 3. Workers Needed Counter
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = labels.workersLabel,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                if (state.workersCount > 1) {
                                    onWorkersCountChange(state.workersCount - 1)
                                }
                            },
                            enabled = state.workersCount > 1,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Decrease workers",
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = state.workersCount.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.widthIn(min = 24.dp)
                        )

                        FilledTonalIconButton(
                            onClick = { onWorkersCountChange(state.workersCount + 1) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Increase workers",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                errors.workersError?.let { msg ->
                    FieldErrorText(msg)
                }
            }

            // 4. Work Location
            Column {
                OutlinedTextField(
                    value = state.locationText,
                    onValueChange = onLocationChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = errors.locationError != null,
                    label = { Text(labels.locationLabel) },
                    placeholder = { Text(labels.locationPlaceholder) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null
                        )
                    },
                    shape = RoundedCornerShape(12.dp)
                )
                errors.locationError?.let { msg ->
                    FieldErrorText(msg)
                }
            }

            // 5. Start Date & Duration Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = state.startDateText,
                        onValueChange = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onStartDateClick),
                        readOnly = true,
                        enabled = false,
                        isError = errors.startDateError != null,
                        label = { Text(labels.startDateLabel) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    errors.startDateError?.let { msg ->
                        FieldErrorText(msg)
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = state.durationText,
                        onValueChange = onDurationChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(labels.durationLabel) },
                        placeholder = { Text(labels.durationPlaceholder) },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // 6. Optional Work / Site Photo Box
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = labels.photoLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val hasPhoto = when (val model = state.photoModel) {
                    is String -> model.isNotBlank()
                    is Uri -> true
                    else -> model != null
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(128.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .clickable(enabled = !state.isPhotoUploading, onClick = onPhotoClick),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasPhoto) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(state.photoModel)
                                .crossfade(true)
                                .build(),
                            contentDescription = labels.photoLabel,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = labels.photoLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (state.isPhotoUploading) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(30.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }

                if (!state.photoMediaId.isNullOrBlank() && !state.isPhotoUploading) {
                    Text(
                        text = labels.photoAttachedText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                errors.photoError?.let { msg ->
                    FieldErrorText(msg)
                }
            }
        }
    }
}

@Composable
private fun FieldErrorText(message: String) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}