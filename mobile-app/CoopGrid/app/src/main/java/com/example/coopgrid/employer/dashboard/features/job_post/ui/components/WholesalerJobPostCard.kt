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

data class WholesalerJobUiState(
    val wageAmount: String = "",
    val selectedWageUnit: String = "PER_DAY",
    val tradeWorkType: String = "",
    val goodsType: String = "",
    val heavyLiftingRequired: Boolean? = null
)

data class WholesalerJobErrors(
    val wageAmountError: String? = null,
    val wageUnitError: String? = null,
    val tradeWorkTypeError: String? = null,
    val goodsTypeError: String? = null,
    val heavyLiftingError: String? = null
)

data class WholesalerJobLabels(
    val sectionTitle: String = "Wholesaler & Trade Details",
    val wageAmountLabel: String = "Rate / Wage Amount (₹)",
    val wageAmountPlaceholder: String = "e.g., 600",
    val wageUnitLabel: String = "Rate Unit",
    val wageUnits: List<WageUnitOption> = listOf(
        WageUnitOption("PER_DAY", "Per Day"),
        WageUnitOption("PER_BAG", "Per Bag"),
        WageUnitOption("PER_QUINTAL", "Per Quintal"),
        WageUnitOption("PER_TON", "Per Ton"),
        WageUnitOption("PER_KG", "Per Kg")
    ),
    val tradeWorkTypeLabel: String = "Trade Work Type",
    val tradeWorkTypeOptions: List<String> = listOf(
        "Loading / Unloading",
        "Packing / Sorting",
        "Godown / Stock Helper",
        "Tempo / Delivery Helper"
    ),
    val goodsTypeLabel: String = "Goods / Material Type",
    val goodsTypeOptions: List<String> = listOf(
        "Grains / Sacks",
        "Cartons / Boxes",
        "Construction Material",
        "FMCG / Fragile"
    ),
    val heavyLiftingLabel: String = "Heavy Lifting Required?",
    val yesLabel: String = "Yes",
    val noLabel: String = "No"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WholesalerJobPostCard(
    state: WholesalerJobUiState,
    labels: WholesalerJobLabels = WholesalerJobLabels(),
    errors: WholesalerJobErrors = WholesalerJobErrors(),
    onWageAmountChange: (String) -> Unit,
    onWageUnitSelect: (String) -> Unit,
    onTradeWorkTypeSelect: (String) -> Unit,
    onGoodsTypeSelect: (String) -> Unit,
    onHeavyLiftingSelect: (Boolean) -> Unit,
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

            // 1. Wage / Rate Amount (₹)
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
                    WholesalerErrorText(msg)
                }
            }

            // 2. Wholesaler Rate Units (PER_DAY, PER_BAG, PER_QUINTAL, PER_TON, PER_KG)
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
                    WholesalerErrorText(msg)
                }
            }

            // 3. Trade Work Type
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.tradeWorkTypeLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    labels.tradeWorkTypeOptions.forEach { work ->
                        FilterChip(
                            selected = state.tradeWorkType == work,
                            onClick = { onTradeWorkTypeSelect(work) },
                            label = { Text(work) }
                        )
                    }
                }
                errors.tradeWorkTypeError?.let { msg ->
                    WholesalerErrorText(msg)
                }
            }

            // 4. Goods / Material Type
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.goodsTypeLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    labels.goodsTypeOptions.forEach { goods ->
                        FilterChip(
                            selected = state.goodsType == goods,
                            onClick = { onGoodsTypeSelect(goods) },
                            label = { Text(goods) }
                        )
                    }
                }
                errors.goodsTypeError?.let { msg ->
                    WholesalerErrorText(msg)
                }
            }

            // 5. Heavy Lifting Required? (Yes / No)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.heavyLiftingLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = state.heavyLiftingRequired == true,
                        onClick = { onHeavyLiftingSelect(true) },
                        label = { Text(labels.yesLabel) }
                    )
                    FilterChip(
                        selected = state.heavyLiftingRequired == false,
                        onClick = { onHeavyLiftingSelect(false) },
                        label = { Text(labels.noLabel) }
                    )
                }
                errors.heavyLiftingError?.let { msg ->
                    WholesalerErrorText(msg)
                }
            }
        }
    }
}

@Composable
private fun WholesalerErrorText(message: String) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
    )
}