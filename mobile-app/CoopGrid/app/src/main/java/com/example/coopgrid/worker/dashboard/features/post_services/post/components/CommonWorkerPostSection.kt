package com.example.coopgrid.worker.dashboard.features.post_services.post.components


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostEvent
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostUiState
import com.example.coopgrid.worker.dashboard.features.post_services.strings.CommonPostConfig
import com.example.coopgrid.worker.dashboard.features.post_services.strings.OptionItem


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommonWorkerPostSection(
    state: WorkerPostUiState,
    config: CommonPostConfig,
    rateUnits: List<OptionItem>,
    onEvent: (WorkerPostEvent) -> Unit,
    onPickPhotoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val discountPercent = remember(state.originalPrice, state.offerPrice) {
        val orig = state.originalPrice.toIntOrNull()
        val offer = state.offerPrice.toIntOrNull()
        if (orig != null && offer != null && orig > 0 && offer in 1 until orig) {
            (((orig - offer).toFloat() / orig) * 100).toInt()
        } else {
            null
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Title
        OutlinedTextField(
            value = state.title,
            onValueChange = { onEvent(WorkerPostEvent.TitleChanged(it)) },
            label = { Text(config.titleLabel) },
            placeholder = { Text(config.titlePlaceholder) },
            isError = state.titleError != null,
            supportingText = state.titleError?.let { msg -> { Text(msg) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // 2. Description
        OutlinedTextField(
            value = state.description,
            onValueChange = { onEvent(WorkerPostEvent.DescriptionChanged(it)) },
            label = { Text(config.descriptionLabel) },
            placeholder = { Text(config.descriptionPlaceholder) },
            isError = state.descriptionError != null,
            supportingText = state.descriptionError?.let { msg -> { Text(msg) } },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth()
        )

        // 3. Pricing Card (Original Price vs Offer Price + Rate Unit)
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = config.pricingSectionTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (discountPercent != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "$discountPercent% OFF",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = state.originalPrice,
                        onValueChange = { raw ->
                            onEvent(WorkerPostEvent.OriginalPriceChanged(raw.filter { it.isDigit() }))
                        },
                        label = { Text(config.originalPriceLabel) },
                        placeholder = { Text(config.originalPricePlaceholder) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = state.offerPrice,
                        onValueChange = { raw ->
                            onEvent(WorkerPostEvent.OfferPriceChanged(raw.filter { it.isDigit() }))
                        },
                        label = { Text(config.offerPriceLabel) },
                        placeholder = { Text(config.offerPricePlaceholder) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = state.offerPriceError != null,
                        supportingText = state.offerPriceError?.let { msg -> { Text(msg) } },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (state.offerPrice.isNotBlank()) {
                    val selectedUnitLabel = rateUnits.find { it.id == state.selectedRateUnitId }?.label.orEmpty()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (state.originalPrice.isNotBlank()) {
                            Text(
                                text = "₹${state.originalPrice}",
                                style = MaterialTheme.typography.bodyMedium,
                                textDecoration = TextDecoration.LineThrough,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "₹${state.offerPrice}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (selectedUnitLabel.isNotBlank()) {
                            Text(
                                text = selectedUnitLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (rateUnits.isNotEmpty()) {
                    Text(
                        text = config.rateUnitLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rateUnits.forEach { unit ->
                            FilterChip(
                                selected = state.selectedRateUnitId == unit.id,
                                onClick = { onEvent(WorkerPostEvent.RateUnitSelected(unit.id)) },
                                label = { Text(unit.label) }
                            )
                        }
                    }
                }
            }
        }

        // 4. Availability Window Chips
        if (config.availabilityOptions.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = config.availabilityLabel,
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    config.availabilityOptions.forEach { option ->
                        FilterChip(
                            selected = state.selectedAvailabilityId == option.id,
                            onClick = { onEvent(WorkerPostEvent.AvailabilitySelected(option.id)) },
                            label = { Text(option.label) }
                        )
                    }
                }
            }
        }

        // 5. Location Field
        OutlinedTextField(
            value = state.locationText,
            onValueChange = { onEvent(WorkerPostEvent.LocationChanged(it)) },
            label = { Text(config.locationLabel) },
            placeholder = { Text(config.locationPlaceholder) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null
                )
            },
            isError = state.locationError != null,
            supportingText = state.locationError?.let { msg -> { Text(msg) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // 6. Photo Upload Section
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = config.photoSectionTitle,
                style = MaterialTheme.typography.labelLarge
            )

            OutlinedCard(
                onClick = {
                    if (!state.isPhotoUploading) {
                        onPickPhotoClick()
                    }
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        state.selectedPhotoUri != null -> {
                            AsyncImage(
                                model = state.selectedPhotoUri,
                                contentDescription = config.photoSectionTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                            )

                            IconButton(
                                onClick = { onEvent(WorkerPostEvent.ClearPhoto) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(18.dp)
                                    )
                                }
                            }

                            if (state.isPhotoUploading) {
                                Surface(
                                    color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(26.dp),
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = config.photoUploadingText,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = config.photoUploadHint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}