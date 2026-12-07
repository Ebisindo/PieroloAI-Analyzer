package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.AccountOperatingMode
import com.example.domain.InstrumentCatalog
import com.example.ui.DeskFormState
import com.example.ui.InstrumentFilterTab
import com.example.ui.components.DealingRangeGauge
import com.example.ui.components.OperatingModePill
import com.example.ui.components.formatLotSize
import com.example.ui.components.formatPrice
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonBear
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldBull
import com.example.ui.theme.EmeraldBullDim
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RangeLabScreen(
    formState: DeskFormState,
    onInstrumentFilterChange: (InstrumentFilterTab) -> Unit,
    onPairChange: (String) -> Unit,
    onRangeHighChange: (String) -> Unit,
    onRangeLowChange: (String) -> Unit,
    onCurrentPriceChange: (String) -> Unit,
    onStopLossChange: (String) -> Unit,
    onTakeProfitChange: (String) -> Unit,
    onAccountBalanceChange: (String) -> Unit,
    onRiskPercentChange: (String) -> Unit,
    onMaxRiskLimitChange: (String) -> Unit,
    onMaxDailyLossChange: (String) -> Unit,
    onEquilibriumToleranceChange: (String) -> Unit,
    onLoadSampleLevels: () -> Unit,
    modifier: Modifier = Modifier
) {
    val decimals = formState.activeInstrumentSpec?.priceDecimals
    val catalogList = when (formState.instrumentFilter) {
        InstrumentFilterTab.DERIV_SYNTHETICS -> InstrumentCatalog.derivSynthetics
        InstrumentFilterTab.FOREX_METALS -> InstrumentCatalog.forexAndMetals
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Deterministic Risk & Range Lab",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Independent Risk Manager boundary & Premium/Discount math",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                OutlinedButton(
                    onClick = onLoadSampleLevels,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("lab_sample_levels_button")
                ) {
                    Text("Sample")
                }
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = SlateCard,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Account Operating Mode",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        OperatingModePill(mode = formState.riskPolicy.operatingMode)
                    }
                    Text(
                        text = AccountOperatingMode.ANALYSIS_ONLY.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "DEMO_AUTOMATION & LIVE_AUTOMATION remain locked until broker verification, independent Risk Manager approval, and explicit authorization.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        formState.liveDealingRange?.let { range ->
            item {
                DealingRangeGauge(metrics = range)
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = SlateCard,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Dealing Range & Equilibrium Inputs",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabDecimalInput(
                            label = stringResource(R.string.d1_high_label),
                            value = formState.rangeHighText,
                            onValueChange = onRangeHighChange,
                            testTag = "lab_range_high_input",
                            modifier = Modifier.weight(1f)
                        )
                        LabDecimalInput(
                            label = stringResource(R.string.d1_low_label),
                            value = formState.rangeLowText,
                            onValueChange = onRangeLowChange,
                            testTag = "lab_range_low_input",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabDecimalInput(
                            label = stringResource(R.string.current_price_label),
                            value = formState.currentPriceText,
                            onValueChange = onCurrentPriceChange,
                            testTag = "lab_current_price_input",
                            modifier = Modifier.weight(1.4f)
                        )
                        LabDecimalInput(
                            label = stringResource(R.string.eq_tolerance_label),
                            value = formState.equilibriumToleranceText,
                            onValueChange = onEquilibriumToleranceChange,
                            testTag = "lab_eq_tol_input",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    formState.rangeError?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = CrimsonBear)
                    }

                    formState.liveDealingRange?.let { range ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SlateCardElevated, MaterialTheme.shapes.medium)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatLine("Classification", range.zone.label, AmberGold)
                            StatLine("Equilibrium (50%)", formatPrice(range.equilibrium, decimals))
                            StatLine(
                                "Premium OTE (79% / 61.8%)",
                                "${formatPrice(range.oteUpper79, decimals)} / ${formatPrice(range.premiumThreshold618, decimals)}"
                            )
                            StatLine(
                                "Discount OTE (38.2% / 21%)",
                                "${formatPrice(range.discountThreshold382, decimals)} / ${formatPrice(range.oteLower21, decimals)}"
                            )
                        }
                    } ?: Text(
                        text = "Enter Range High, Range Low, and Current Price to compute Equilibrium and Premium/Discount positioning.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = SlateCard,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Risk Manager Policy & Position Sizing",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        InstrumentFilterTab.entries.forEach { tab ->
                            FilterChip(
                                selected = formState.instrumentFilter == tab,
                                onClick = { onInstrumentFilterChange(tab) },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelLarge) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SlateCardElevated,
                                    selectedLabelColor = CyanAccent
                                ),
                                modifier = Modifier.testTag("lab_market_tab_${tab.name.lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = formState.pair,
                        onValueChange = onPairChange,
                        singleLine = true,
                        label = { Text(stringResource(R.string.pair_label)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lab_pair_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        catalogList.forEach { item ->
                            FilterChip(
                                selected = formState.pair.equals(item.symbol, ignoreCase = true),
                                onClick = { onPairChange(item.symbol) },
                                label = { Text(item.symbol, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldBullDim,
                                    selectedLabelColor = EmeraldBull
                                ),
                                modifier = Modifier.testTag("lab_pair_chip_${item.symbol}")
                            )
                        }
                    }

                    formState.activeInstrumentSpec?.let { spec ->
                        Text(
                            text = "${spec.displayName} (${spec.brokerLabel}) • Min Lot ${formatLotSize(spec.minLotSize, spec.lotDecimals)} • $${"%.2f".format(spec.dollarPerUnitPerLot)}/${spec.unitLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanAccent
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabDecimalInput(
                            label = stringResource(R.string.stop_loss_label),
                            value = formState.stopLossText,
                            onValueChange = onStopLossChange,
                            testTag = "lab_sl_input",
                            modifier = Modifier.weight(1f)
                        )
                        LabDecimalInput(
                            label = stringResource(R.string.take_profit_label),
                            value = formState.takeProfitText,
                            onValueChange = onTakeProfitChange,
                            testTag = "lab_tp_input",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabDecimalInput(
                            label = stringResource(R.string.account_balance_label),
                            value = formState.accountBalanceText,
                            onValueChange = onAccountBalanceChange,
                            isError = formState.equityError != null,
                            testTag = "lab_balance_input",
                            modifier = Modifier.weight(1f)
                        )
                        LabDecimalInput(
                            label = stringResource(R.string.risk_percent_label),
                            value = formState.riskPercentText,
                            onValueChange = onRiskPercentChange,
                            testTag = "lab_risk_pct_input",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("20", "50", "100", "500", "1000", "10000").forEach { preset ->
                            val isSelected = formState.accountBalanceText.toDoubleOrNull() == preset.toDouble()
                            FilterChip(
                                selected = isSelected,
                                onClick = { onAccountBalanceChange(preset) },
                                label = {
                                    Text(
                                        text = if (preset == "20") "$20 Min" else "$$preset",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldBullDim,
                                    selectedLabelColor = EmeraldBull
                                ),
                                modifier = Modifier.testTag("lab_equity_chip_$preset")
                            )
                        }
                    }

                    formState.equityError?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = CrimsonBear)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabDecimalInput(
                            label = stringResource(R.string.max_risk_limit_label),
                            value = formState.maxRiskLimitText,
                            onValueChange = onMaxRiskLimitChange,
                            testTag = "lab_max_risk_input",
                            modifier = Modifier.weight(1f)
                        )
                        LabDecimalInput(
                            label = stringResource(R.string.max_daily_loss_label),
                            value = formState.maxDailyLossText,
                            onValueChange = onMaxDailyLossChange,
                            testTag = "lab_max_daily_loss_input",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    formState.riskError?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = CrimsonBear)
                    }

                    formState.liveRiskReward?.let { rr ->
                        val policyApproved = rr.withinPolicyRiskCap && rr.withinPolicyRrFloor
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SlateCardElevated, MaterialTheme.shapes.medium)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatLine(
                                "Risk Manager Status",
                                if (policyApproved) "POLICY APPROVED" else "POLICY BREACH",
                                if (policyApproved) EmeraldBull else CrimsonBear
                            )
                            StatLine(
                                "Account Equity",
                                "$${"%.2f".format(rr.accountBalance)} (Min $20.00)",
                                CyanAccent
                            )
                            StatLine("Geometry Bias", rr.impliedDirection.label)
                            StatLine(
                                "Risk-to-Reward",
                                "${"%.2f".format(rr.riskRewardRatio)}R",
                                if (rr.withinPolicyRrFloor) EmeraldBull else AmberGold
                            )
                            StatLine("Stop Distance", "${"%.1f".format(rr.pipRisk)} ${rr.unitLabel}")
                            StatLine(
                                "Target Risk (${"%.1f".format(rr.riskPercent)}%)",
                                "$${"%.2f".format(rr.dollarRisk)}",
                                AmberGold
                            )
                            StatLine(
                                "Effective Min-Lot Risk",
                                "$${"%.2f".format(rr.effectiveDollarRisk)} (${"%.2f".format(rr.effectiveRiskPercent)}%)",
                                if (rr.minLotExceedsRiskCap || !rr.withinPolicyRiskCap) CrimsonBear else EmeraldBull
                            )
                            StatLine(
                                "Target Profit (Effective)",
                                "$${"%.2f".format(rr.effectivePotentialProfit)}",
                                EmeraldBull
                            )
                            StatLine(
                                "Estimated Position Size",
                                "${formatLotSize(rr.estimatedLotSize, rr.lotDecimals)} lots",
                                AmberGold
                            )
                        }
                    } ?: Text(
                        text = if (formState.equityError != null) {
                            "Available Account Equity ($) must be at least $20.00 to compute Risk Manager position sizing."
                        } else {
                            "Enter Entry Price, Invalidation (SL), and Liquidity Target (TP) to run Risk Manager checks."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (formState.equityError != null) CrimsonBear else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun LabDecimalInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    testTag: String,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        isError = isError,
        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
        modifier = modifier.testTag(testTag)
    )
}

@Composable
private fun StatLine(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontFamily = JetBrainsMonoFamily,
            color = valueColor
        )
    }
}
