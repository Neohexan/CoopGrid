package com.example.coopgrid.worker.dashboard.features.post_services.post.components


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostEvent
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostUiState
import com.example.coopgrid.worker.dashboard.features.post_services.strings.AgriSuppliesConfig

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgriSuppliesSection(
    state: WorkerPostUiState,
    config: AgriSuppliesConfig,
    onEvent: (WorkerPostEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Eco,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = config.sectionTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = config.itemNameLabel,
                    style = MaterialTheme.typography.labelLarge
                )

                if (state.savedAgriItems.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.savedAgriItems.forEach { item ->
                            FilterChip(
                                selected = state.selectedAgriItem.equals(item, ignoreCase = true),
                                onClick = { onEvent(WorkerPostEvent.AgriItemSelected(item)) },
                                label = { Text(item) }
                            )
                        }
                    }
                } else if (config.noSavedItemsText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = config.noSavedItemsText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (state.agriItemError != null) {
                    Text(
                        text = state.agriItemError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            OutlinedTextField(
                value = state.availableQuantity,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() || it == '.' }
                    onEvent(WorkerPostEvent.AvailableQuantityChanged(filtered))
                },
                label = { Text(config.quantityLabel) },
                placeholder = { Text(config.quantityPlaceholder) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = state.quantityError != null,
                supportingText = state.quantityError?.let { msg -> { Text(msg) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (config.quantityUnits.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = config.quantityUnitLabel,
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        config.quantityUnits.forEach { unit ->
                            FilterChip(
                                selected = state.selectedQuantityUnitId == unit.id,
                                onClick = { onEvent(WorkerPostEvent.QuantityUnitSelected(unit.id)) },
                                label = { Text(unit.label) }
                            )
                        }
                    }
                }
            }

            if (config.fulfillmentOptions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalShipping,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = config.fulfillmentLabel,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        config.fulfillmentOptions.forEach { option ->
                            FilterChip(
                                selected = state.selectedFulfillmentId == option.id,
                                onClick = { onEvent(WorkerPostEvent.FulfillmentOptionSelected(option.id)) },
                                label = { Text(option.label) }
                            )
                        }
                    }
                }
            }
        }
    }
}