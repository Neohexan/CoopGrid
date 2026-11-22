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

data class CompanyJobUiState(
    val wageAmount: String = "",
    val selectedWageUnit: String = "MONTHLY",
    val roleType: String = "",
    val experienceLevel: String = "",
    val shiftTiming: String = "",
    val customShiftNote: String = ""
)

data class CompanyJobErrors(
    val wageAmountError: String? = null,
    val wageUnitError: String? = null,
    val roleTypeError: String? = null,
    val experienceLevelError: String? = null,
    val shiftTimingError: String? = null
)

data class CompanyJobLabels(
    val sectionTitle: String = "Company & Role Details",
    val wageAmountLabel: String = "Compensation Amount (₹)",
    val wageAmountPlaceholder: String = "e.g., 14000",
    val wageUnitLabel: String = "Pay Cycle / Unit",
    val wageUnits: List<WageUnitOption> = listOf(
        WageUnitOption("PER_DAY", "Per Day"),
        WageUnitOption("PER_HOUR", "Per Hour"),
        WageUnitOption("MONTHLY", "Monthly")
    ),
    val roleTypeLabel: String = "Role / Department",
    val roleTypeOptions: List<String> = listOf(
        "Helper / Office Boy",
        "Delivery / Field",
        "Machine Operator / Tech",
        "Security / Housekeeping",
        "Back-Office"
    ),
    val experienceLevelLabel: String = "Skill / Experience Level",
    val experienceOptions: List<String> = listOf(
        "Fresher",
        "Basic Experience",
        "Skilled / Certified"
    ),
    val shiftTimingLabel: String = "Shift Timing",
    val shiftOptions: List<String> = listOf(
        "Day Shift",
        "Night Shift",
        "Custom Hours"
    ),
    val customShiftLabel: String = "Custom Shift Hours (Optional)",
    val customShiftPlaceholder: String = "e.g., 10:00 AM - 6:30 PM"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompanyJobPostCard(
    state: CompanyJobUiState,
    labels: CompanyJobLabels = CompanyJobLabels(),
    errors: CompanyJobErrors = CompanyJobErrors(),
    onWageAmountChange: (String) -> Unit,
    onWageUnitSelect: (String) -> Unit,
    onRoleTypeSelect: (String) -> Unit,
    onExperienceLevelSelect: (String) -> Unit,
    onShiftTimingSelect: (String) -> Unit,
    onCustomShiftNoteChange: (String) -> Unit,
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

            // 1. Compensation Amount (₹)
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
                    CompanyErrorText(msg)
                }
            }

            // 2. Company Wage Units (PER_DAY, PER_HOUR, MONTHLY)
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
                    CompanyErrorText(msg)
                }
            }

            // 3. Role / Department Type
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.roleTypeLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    labels.roleTypeOptions.forEach { role ->
                        FilterChip(
                            selected = state.roleType == role,
                            onClick = { onRoleTypeSelect(role) },
                            label = { Text(role) }
                        )
                    }
                }
                errors.roleTypeError?.let { msg ->
                    CompanyErrorText(msg)
                }
            }

            // 4. Skill / Experience Level
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.experienceLevelLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    labels.experienceOptions.forEach { exp ->
                        FilterChip(
                            selected = state.experienceLevel == exp,
                            onClick = { onExperienceLevelSelect(exp) },
                            label = { Text(exp) }
                        )
                    }
                }
                errors.experienceLevelError?.let { msg ->
                    CompanyErrorText(msg)
                }
            }

            // 5. Shift Timing
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.shiftTimingLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    labels.shiftOptions.forEach { shift ->
                        FilterChip(
                            selected = state.shiftTiming == shift,
                            onClick = { onShiftTimingSelect(shift) },
                            label = { Text(shift) }
                        )
                    }
                }
                errors.shiftTimingError?.let { msg ->
                    CompanyErrorText(msg)
                }
            }

            // 6. Optional Custom Shift Hours (Useful when Custom Hours or exact timings matter)
            if (state.shiftTiming == "Custom Hours" || state.customShiftNote.isNotEmpty()) {
                OutlinedTextField(
                    value = state.customShiftNote,
                    onValueChange = onCustomShiftNoteChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(labels.customShiftLabel) },
                    placeholder = { Text(labels.customShiftPlaceholder) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    }
}

@Composable
private fun CompanyErrorText(message: String) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
    )
}