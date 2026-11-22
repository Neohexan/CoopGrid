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

data class WageUnitOption(
    val code: String,
    val label: String
)

data class HouseholdJobUiState(
    val wageAmount: String = "",
    val selectedWageUnit: String = "PER_DAY",
    val workType: String = "",
    val timeSlot: String = "",
    val toolsProvidedAtHome: Boolean? = null,
    val genderPreference: String? = null
)

data class HouseholdJobErrors(
    val wageAmountError: String? = null,
    val wageUnitError: String? = null,
    val workTypeError: String? = null,
    val timeSlotError: String? = null,
    val toolsProvidedError: String? = null
)

data class HouseholdJobLabels(
    val sectionTitle: String = "Household Work Details",
    val wageAmountLabel: String = "Payment Amount (₹)",
    val wageAmountPlaceholder: String = "e.g., 500",
    val wageUnitLabel: String = "Payment Basis",
    val wageUnits: List<WageUnitOption> = listOf(
        WageUnitOption("PER_DAY", "Per Day"),
        WageUnitOption("PER_HOUR", "Per Hour"),
        WageUnitOption("FIXED_TASK", "Fixed Task")
    ),
    val workTypeLabel: String = "Work Type",
    val workTypeOptions: List<String> = listOf(
        "Cleaning",
        "Shifting / Moving",
        "Gardening",
        "Cooking / Domestic",
        "Minor Repair / Helper"
    ),
    val timeSlotLabel: String = "Preferred Time Slot",
    val timeSlotOptions: List<String> = listOf(
        "Morning",
        "Afternoon",
        "Evening",
        "Full Day"
    ),
    val toolsProvidedLabel: String = "Tools / Cleaning Material Available at Home?",
    val yesLabel: String = "Yes",
    val noLabel: String = "No",
    val genderPreferenceLabel: String = "Gender Preference (Optional)",
    val genderOptions: List<String> = listOf("Any", "Male", "Female")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HouseholdJobPostCard(
    state: HouseholdJobUiState,
    labels: HouseholdJobLabels = HouseholdJobLabels(),
    errors: HouseholdJobErrors = HouseholdJobErrors(),
    onWageAmountChange: (String) -> Unit,
    onWageUnitSelect: (String) -> Unit,
    onWorkTypeSelect: (String) -> Unit,
    onTimeSlotSelect: (String) -> Unit,
    onToolsProvidedSelect: (Boolean) -> Unit,
    onGenderPreferenceSelect: (String) -> Unit,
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
                        // Sirf digits (aur optional decimal) allow karte hain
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
                    HouseholdErrorText(msg)
                }
            }

            // 2. Household Wage Unit (PER_DAY, PER_HOUR, FIXED_TASK)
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
                    HouseholdErrorText(msg)
                }
            }

            // 3. Household Work Type
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.workTypeLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    labels.workTypeOptions.forEach { option ->
                        FilterChip(
                            selected = state.workType == option,
                            onClick = { onWorkTypeSelect(option) },
                            label = { Text(option) }
                        )
                    }
                }
                errors.workTypeError?.let { msg ->
                    HouseholdErrorText(msg)
                }
            }

            // 4. Time Slot
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.timeSlotLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    labels.timeSlotOptions.forEach { slot ->
                        FilterChip(
                            selected = state.timeSlot == slot,
                            onClick = { onTimeSlotSelect(slot) },
                            label = { Text(slot) }
                        )
                    }
                }
                errors.timeSlotError?.let { msg ->
                    HouseholdErrorText(msg)
                }
            }

            // 5. Tools / Material Available at Home? (Yes / No)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.toolsProvidedLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = state.toolsProvidedAtHome == true,
                        onClick = { onToolsProvidedSelect(true) },
                        label = { Text(labels.yesLabel) }
                    )
                    FilterChip(
                        selected = state.toolsProvidedAtHome == false,
                        onClick = { onToolsProvidedSelect(false) },
                        label = { Text(labels.noLabel) }
                    )
                }
                errors.toolsProvidedError?.let { msg ->
                    HouseholdErrorText(msg)
                }
            }

            // 6. Gender Preference (Optional)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.genderPreferenceLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    labels.genderOptions.forEach { gender ->
                        FilterChip(
                            selected = state.genderPreference == gender,
                            onClick = { onGenderPreferenceSelect(gender) },
                            label = { Text(gender) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HouseholdErrorText(message: String) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
    )
}