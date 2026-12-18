package com.example.coopgrid.worker.dashboard.features.post_services.post.components


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.LocalGasStation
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
import androidx.compose.ui.unit.dp
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostEvent
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostUiState
import com.example.coopgrid.worker.dashboard.features.post_services.strings.MachineryRentalConfig

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MachineryRentalSection(
    state: WorkerPostUiState,
    config: MachineryRentalConfig,
    onEvent: (WorkerPostEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val verifiedMachines = state.savedMachines.take(5)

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
                    imageVector = Icons.Outlined.Agriculture,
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
                    text = config.savedMachinesLabel,
                    style = MaterialTheme.typography.labelLarge
                )

                if (verifiedMachines.isNotEmpty()) {
                    if (config.savedMachinesHelper.isNotBlank()) {
                        Text(
                            text = config.savedMachinesHelper,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        verifiedMachines.forEach { machine ->
                            FilterChip(
                                selected = state.selectedMachineId == machine.id,
                                onClick = { onEvent(WorkerPostEvent.SavedMachineSelected(machine.id)) },
                                label = {
                                    Text(
                                        text = if (!machine.subtitle.isNullOrBlank()) {
                                            "${machine.name} (${machine.subtitle})"
                                        } else {
                                            machine.name
                                        }
                                    )
                                }
                            )
                        }
                    }
                } else if (config.noSavedMachinesText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = config.noSavedMachinesText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (state.machineError != null) {
                    Text(
                        text = state.machineError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Profile-verified Operator status (read-only display)
            if (state.operatorIncluded != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Engineering,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = config.operatorIncludedLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Text(
                            text = if (state.operatorIncluded) config.operatorYesLabel else config.operatorNoLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Diesel / Fuel option for this offer
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocalGasStation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = config.fuelIncludedLabel,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = state.fuelIncluded == true,
                        onClick = {
                            val next = if (state.fuelIncluded == true) null else true
                            onEvent(WorkerPostEvent.FuelIncludedChanged(next))
                        },
                        label = { Text(config.fuelYesLabel) }
                    )
                    FilterChip(
                        selected = state.fuelIncluded == false,
                        onClick = {
                            val next = if (state.fuelIncluded == false) null else false
                            onEvent(WorkerPostEvent.FuelIncludedChanged(next))
                        },
                        label = { Text(config.fuelNoLabel) }
                    )
                }
            }
        }
    }
}