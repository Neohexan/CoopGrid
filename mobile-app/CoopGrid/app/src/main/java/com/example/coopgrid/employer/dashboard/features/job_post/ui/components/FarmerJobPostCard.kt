package com.example.coopgrid.employer.dashboard.features.job_post.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

data class FarmerJobUiState(
    val wageAmount: String = "",
    val selectedWageUnit: String = "PER_DAY",
    val farmWorkType: String = "",
    val cropOrLandInfo: String = "",
    val toolsArrangement: String = "",
    val foodProvided: Boolean? = null
)

data class FarmerJobErrors(
    val wageAmountError: String? = null,
    val wageUnitError: String? = null,
    val farmWorkTypeError: String? = null,
    val toolsArrangementError: String? = null
)

data class FarmerJobLabels(
    val sectionTitle: String = "Agriculture & Farm Details",
    val wageAmountLabel: String = "Payment / Rate (₹)",
    val wageAmountPlaceholder: String = "e.g., 450",
    val wageUnitLabel: String = "Rate Unit",
    val wageUnits: List<WageUnitOption> = listOf(
        WageUnitOption("PER_DAY", "Per Day"),
        WageUnitOption("PER_ACRE", "Per Acre"),
        WageUnitOption("PER_BAG", "Per Bag"),
        WageUnitOption("PER_QUINTAL", "Per Quintal")
    ),
    val farmWorkTypeLabel: String = "Farm Activity Type",
    val farmWorkTypeOptions: List<String> = listOf(
        "Sowing",
        "Harvesting",
        "Weeding",
        "Spraying",
        "Irrigation",
        "Tractor / Loading"
    ),
    val cropOrLandLabel: String = "Crop / Land Details (Optional)",
    val cropOrLandPlaceholder: String = "e.g., 2 Acre Paddy / Wheat",
    val toolsArrangementLabel: String = "Tools / Equipment",
    val toolsArrangementOptions: List<String> = listOf(
        "Farmer Provides",
        "Worker Brings Own",
        "Manual Only"
    ),
    val foodProvidedLabel: String = "Food / Tea Provided? (Optional)",
    val yesLabel: String = "Yes",
    val noLabel: String = "No"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FarmerJobPostCard(
    state: FarmerJobUiState,
    labels: FarmerJobLabels = FarmerJobLabels(),
    errors: FarmerJobErrors = FarmerJobErrors(),
    onWageAmountChange: (String) -> Unit,
    onWageUnitSelect: (String) -> Unit,
    onFarmWorkTypeSelect: (String) -> Unit,
    onCropOrLandInfoChange: (String) -> Unit,
    onToolsArrangementSelect: (String) -> Unit,
    onFoodProvidedSelect: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = labels.sectionTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            // 1. Wage Amount (₹)
            Column {
                OutlinedTextField(
                    value = state.wageAmount,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            onWageAmountChange(input)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = errors.wageAmountError != null,
                    label = { Text(labels.wageAmountLabel) },
                    placeholder = { Text(labels.wageAmountPlaceholder) },
                    prefix = { Text("₹ ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp)
                )
                errors.wageAmountError?.let { msg ->
                    FarmerErrorText(msg)
                }
            }

            // 2. Farmer Rate Units (PER_DAY, PER_ACRE, PER_BAG, PER_QUINTAL)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.wageUnitLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    labels.wageUnits.forEach { unit ->
                        FilterChip(
                            selected = state.selectedWageUnit == unit.code,
                            onClick = { onWageUnitSelect(unit.code) },
                            label = { Text(unit.label) }
                        )
                    }
                }
                errors.wageUnitError?.let { msg ->
                    FarmerErrorText(msg)
                }
            }

            // 3. Farm Activity Type
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.farmWorkTypeLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    labels.farmWorkTypeOptions.forEach { work ->
                        FilterChip(
                            selected = state.farmWorkType == work,
                            onClick = { onFarmWorkTypeSelect(work) },
                            label = { Text(work) }
                        )
                    }
                }
                errors.farmWorkTypeError?.let { msg ->
                    FarmerErrorText(msg)
                }
            }

            // 4. Crop / Land Details (Optional)
            OutlinedTextField(
                value = state.cropOrLandInfo,
                onValueChange = onCropOrLandInfoChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(labels.cropOrLandLabel) },
                placeholder = { Text(labels.cropOrLandPlaceholder) },
                shape = RoundedCornerShape(12.dp)
            )

            // 5. Tools / Equipment Arrangement
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.toolsArrangementLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    labels.toolsArrangementOptions.forEach { option ->
                        FilterChip(
                            selected = state.toolsArrangement == option,
                            onClick = { onToolsArrangementSelect(option) },
                            label = { Text(option) }
                        )
                    }
                }
                errors.toolsArrangementError?.let { msg ->
                    FarmerErrorText(msg)
                }
            }

            // 6. Food / Tea Provided? (Optional)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.foodProvidedLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = state.foodProvided == true,
                        onClick = { onFoodProvidedSelect(true) },
                        label = { Text(labels.yesLabel) }
                    )
                    FilterChip(
                        selected = state.foodProvided == false,
                        onClick = { onFoodProvidedSelect(false) },
                        label = { Text(labels.noLabel) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FarmerErrorText(message: String) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
    )
}