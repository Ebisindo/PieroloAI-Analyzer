package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.DeskFormState
import com.example.ui.components.CapabilityMicroDiagram
import com.example.ui.components.CapabilityVisualType
import com.example.ui.components.DealingRangeGauge
import com.example.ui.components.HeroSmcSchematicDiagram
import com.example.ui.components.MtfSequenceFlowDiagram
import com.example.ui.components.PremiumDiscountModelDiagram
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldBull
import com.example.ui.theme.EmeraldBullDim
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarketIntelligenceScreen(
    selectedTab: IntelligenceModuleTab,
    formState: DeskFormState,
    onSelectTab: (IntelligenceModuleTab) -> Unit,
    onLaunchChartAnalyzer: () -> Unit,
    onOpenRiskManagement: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Market Intelligence Workspace",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Active Instrument: ${formState.pair} • Inspect methodology signals before running a 4-TF audit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IntelligenceModuleTab.entries.forEach { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { onSelectTab(tab) },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldBullDim,
                            selectedLabelColor = EmeraldBull
                        ),
                        modifier = Modifier.testTag("intel_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        item {
            when (selectedTab) {
                IntelligenceModuleTab.MARKET_BIAS -> IntelligenceDetailCard(
                    title = "Market Bias • Multi-Timeframe Directional Alignment",
                    visualType = CapabilityVisualType.MARKET_BIAS,
                    accent = EmeraldBull,
                    summary = "D1 establishes institutional narrative while H4 defines the active dealing range. Conflicting D1/H4 bias blocks directional execution and forces WAIT.",
                    rules = listOf(
                        "D1 Narrative: Identify macro draw on liquidity (BSL or SSL).",
                        "H4 Alignment: Confirm intermediate order flow aligns with D1 intent.",
                        "Gate Behavior: Any macro conflict immediately suppresses BUY/SELL signals."
                    )
                )

                IntelligenceModuleTab.MARKET_STRUCTURE -> IntelligenceDetailCard(
                    title = "Market Structure • HH, HL, LH, LL & Intraday Transition",
                    visualType = CapabilityVisualType.MARKET_STRUCTURE,
                    accent = CyanAccent,
                    summary = "Track external swing points alongside internal H1/M15 Break of Structure (BOS), Change of Character (CHoCH), and Market Structure Shifts (MSS).",
                    rules = listOf(
                        "Mandatory H1 Check: H1 transition is never silently optional in 4-TF validation.",
                        "Bullish Regime: Protected Higher Lows (HL) expanding into Higher Highs (HH).",
                        "Bearish Regime: Protected Lower Highs (LH) breaking Lower Lows (LL)."
                    )
                )

                IntelligenceModuleTab.LIQUIDITY -> IntelligenceDetailCard(
                    title = "Liquidity Intelligence • BSL, SSL & Sweep Mapping",
                    visualType = CapabilityVisualType.LIQUIDITY,
                    accent = AmberGold,
                    summary = "Map resting buy-side liquidity above equal highs and sell-side liquidity below equal lows to separate inducement sweeps from genuine expansion.",
                    rules = listOf(
                        "BSL Pools: Equal highs, prior session highs, and range peaks.",
                        "SSL Pools: Equal lows, prior day lows, and range troughs.",
                        "Sweep Validation: Displacement after sweep confirms institutional intent."
                    )
                )

                IntelligenceModuleTab.PREMIUM_DISCOUNT -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        IntelligenceDetailCard(
                            title = "Premium & Discount • 50% Equilibrium Filter",
                            visualType = CapabilityVisualType.PREMIUM_DISCOUNT,
                            accent = EmeraldBull,
                            summary = "Classify current price relative to the active H4/D1 dealing range midpoint. Deep OTE bands isolate institutional 79%/21% zones.",
                            rules = listOf(
                                "Discount (0%–50%): Permitted zone for bullish HL setups only.",
                                "Premium (50%–100%): Permitted zone for bearish LH setups only.",
                                "No-Signal Gate: Zone location alone never authorizes an entry."
                            )
                        )
                        formState.liveDealingRange?.let { liveMetrics ->
                            DealingRangeGauge(metrics = liveMetrics)
                        }
                        PremiumDiscountModelDiagram(
                            livePositionPercent = formState.liveDealingRange?.positionPercent
                        )
                    }
                }

                IntelligenceModuleTab.INSTITUTIONAL_POIS -> IntelligenceDetailCard(
                    title = "Institutional POIs • Order Blocks, FVGs & Breakers",
                    visualType = CapabilityVisualType.INSTITUTIONAL_POIS,
                    accent = CyanAccent,
                    summary = "Filter high-probability Points of Interest strictly inside the aligned Premium or Discount zone before evaluating M15 triggers.",
                    rules = listOf(
                        "Fair Value Gap (FVG): 3-candle institutional imbalance awaiting rebalancing.",
                        "Order Block (OB): Last opposing displacement origin prior to a structural break.",
                        "Breaker Block: Failed Order Block reclaimed after liquidity sweep."
                    )
                )

                IntelligenceModuleTab.PRECISION_ENTRY -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        IntelligenceDetailCard(
                            title = "Precision Entry • M15 Confirmation & M5 Refinement",
                            visualType = CapabilityVisualType.PRECISION_ENTRY,
                            accent = AmberGold,
                            summary = "M15 confirms execution via HL/LH or Market Structure Shift inside the aligned POI, enforcing a deterministic 2.00R minimum target.",
                            rules = listOf(
                                "Mandatory M15 Trigger: Unconfirmed setups resolve to WAIT.",
                                "Optional M5 Refinement: Tightens invalidation without overriding D1/H4.",
                                "Minimum Geometry: Reward-to-risk must meet >= 2.00R."
                            )
                        )
                        HeroSmcSchematicDiagram()
                    }
                }
            }
        }

        item {
            MtfSequenceFlowDiagram(
                onTimeframeClick = { tf ->
                    when (tf) {
                        "D1" -> onSelectTab(IntelligenceModuleTab.MARKET_BIAS)
                        "H4" -> onSelectTab(IntelligenceModuleTab.PREMIUM_DISCOUNT)
                        "H1" -> onSelectTab(IntelligenceModuleTab.MARKET_STRUCTURE)
                        else -> onSelectTab(IntelligenceModuleTab.PRECISION_ENTRY)
                    }
                }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onLaunchChartAnalyzer,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldBull,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("intel_launch_analyzer_btn")
                ) {
                    Icon(Icons.Rounded.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chart Analyzer", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onOpenRiskManagement,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("intel_launch_risk_btn")
                ) {
                    Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Risk Lab")
                }
            }
        }
    }
}

@Composable
private fun IntelligenceDetailCard(
    title: String,
    visualType: CapabilityVisualType,
    accent: Color,
    summary: String,
    rules: List<String>
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CapabilityMicroDiagram(type = visualType, accent = accent)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = SlateCardElevated,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "OPERATIONAL RULES",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = accent
                    )
                    rules.forEach { line ->
                        Text(
                            text = "• $line",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
