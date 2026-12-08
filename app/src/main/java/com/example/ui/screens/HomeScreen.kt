package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AccountOperatingMode
import com.example.domain.DayJournalSummary
import com.example.domain.JournalScoreboardStats
import com.example.domain.MetaTraderConnectionDoc
import com.example.ui.DeskFormState
import com.example.ui.SaaSProfileUiState
import com.example.ui.components.CapabilityMicroDiagram
import com.example.ui.components.CapabilityVisualType
import com.example.ui.components.ChartPipelineDiagram
import com.example.ui.components.HeroSmcSchematicDiagram
import com.example.ui.components.MtfSequenceFlowDiagram
import com.example.ui.components.OperatingModePill
import com.example.ui.components.PremiumDiscountModelDiagram
import com.example.ui.components.WinLossCalendarSection
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonBear
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldBull
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

enum class IntelligenceModuleTab(val label: String) {
    MARKET_BIAS("Market Bias"),
    MARKET_STRUCTURE("Structure Analysis"),
    LIQUIDITY("Liquidity Analysis"),
    PREMIUM_DISCOUNT("Premium & Discount"),
    INSTITUTIONAL_POIS("Point of Interest"),
    PRECISION_ENTRY("Entry Analysis")
}

private data class CapabilitySpec(
    val title: String,
    val summary: String,
    val destinationLabel: String,
    val visualType: CapabilityVisualType,
    val accent: Color,
    val testTag: String,
    val onOpen: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    formState: DeskFormState,
    saasProfileState: SaaSProfileUiState,
    activeMtConnection: MetaTraderConnectionDoc? = null,
    scoreboard: JournalScoreboardStats = JournalScoreboardStats(),
    calendarSummaryByDate: Map<String, DayJournalSummary> = emptyMap(),
    onAnalyzeChart: () -> Unit,
    onExplorePlatform: () -> Unit,
    onOpenIntelligenceModule: (IntelligenceModuleTab) -> Unit,
    onOpenRiskManagement: () -> Unit,
    onOpenMethodology: () -> Unit,
    onOpenPricing: () -> Unit,
    onOpenResources: () -> Unit,
    onOpenMetaTrader: () -> Unit = {},
    onOpenJournalCalendar: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val readyProfile = (saasProfileState as? SaaSProfileUiState.Ready)?.profile
    var selectedHomeDate by rememberSaveable { mutableStateOf<String?>(null) }

    val capabilities = listOf(
        CapabilitySpec(
            title = "Market Bias",
            summary = "Align D1 narrative with H4 directional intent before execution.",
            destinationLabel = "Market Analysis",
            visualType = CapabilityVisualType.MARKET_BIAS,
            accent = EmeraldBull,
            testTag = "cap_card_market_bias",
            onOpen = { onOpenIntelligenceModule(IntelligenceModuleTab.MARKET_BIAS) }
        ),
        CapabilitySpec(
            title = "Market Structure",
            summary = "Map HH, HL, LH, LL swings, BOS, CHoCH, and intraday transitions.",
            destinationLabel = "Structure Analysis",
            visualType = CapabilityVisualType.MARKET_STRUCTURE,
            accent = CyanAccent,
            testTag = "cap_card_market_structure",
            onOpen = { onOpenIntelligenceModule(IntelligenceModuleTab.MARKET_STRUCTURE) }
        ),
        CapabilitySpec(
            title = "Liquidity Intelligence",
            summary = "Locate buy-side and sell-side liquidity pools and liquidity sweeps.",
            destinationLabel = "Liquidity Analysis",
            visualType = CapabilityVisualType.LIQUIDITY,
            accent = AmberGold,
            testTag = "cap_card_liquidity",
            onOpen = { onOpenIntelligenceModule(IntelligenceModuleTab.LIQUIDITY) }
        ),
        CapabilitySpec(
            title = "Premium & Discount",
            summary = "Evaluate price against the 50% equilibrium dealing range.",
            destinationLabel = "Premium & Discount",
            visualType = CapabilityVisualType.PREMIUM_DISCOUNT,
            accent = EmeraldBull,
            testTag = "cap_card_premium_discount",
            onOpen = { onOpenIntelligenceModule(IntelligenceModuleTab.PREMIUM_DISCOUNT) }
        ),
        CapabilitySpec(
            title = "Institutional POIs",
            summary = "Isolate Order Blocks, Fair Value Gaps, and breaker zones.",
            destinationLabel = "Point of Interest",
            visualType = CapabilityVisualType.INSTITUTIONAL_POIS,
            accent = CyanAccent,
            testTag = "cap_card_pois",
            onOpen = { onOpenIntelligenceModule(IntelligenceModuleTab.INSTITUTIONAL_POIS) }
        ),
        CapabilitySpec(
            title = "Precision Entry",
            summary = "Require M15 Market Structure Shift confirmation and 2.00R floor.",
            destinationLabel = "Entry Analysis",
            visualType = CapabilityVisualType.PRECISION_ENTRY,
            accent = AmberGold,
            testTag = "cap_card_precision_entry",
            onOpen = { onOpenIntelligenceModule(IntelligenceModuleTab.PRECISION_ENTRY) }
        ),
        CapabilitySpec(
            title = "Risk Management",
            summary = "Size positions deterministically with a $20 minimum equity floor.",
            destinationLabel = "Risk Management",
            visualType = CapabilityVisualType.RISK_MANAGEMENT,
            accent = EmeraldBull,
            testTag = "cap_card_risk_management",
            onOpen = onOpenRiskManagement
        )
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Minimalist Hero Section + 2D Analytical Diagram
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = SlateCard,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                BoxWithConstraints(modifier = Modifier.padding(18.dp)) {
                    val wideHero = maxWidth >= 660.dp
                    if (wideHero) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HeroCopyAndActions(
                                pair = formState.pair,
                                tierLabel = readyProfile?.resolvedPlan?.code ?: "FREE",
                                operatingMode = formState.riskPolicy.operatingMode,
                                onAnalyzeChart = onAnalyzeChart,
                                onExplorePlatform = onExplorePlatform,
                                onOpenPricing = onOpenPricing,
                                modifier = Modifier.weight(1.05f)
                            )
                            HeroSmcSchematicDiagram(modifier = Modifier.weight(0.95f))
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            HeroCopyAndActions(
                                pair = formState.pair,
                                tierLabel = readyProfile?.resolvedPlan?.code ?: "FREE",
                                operatingMode = formState.riskPolicy.operatingMode,
                                onAnalyzeChart = onAnalyzeChart,
                                onExplorePlatform = onExplorePlatform,
                                onOpenPricing = onOpenPricing,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HeroSmcSchematicDiagram(modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }

        // 1B. Platform Trading Terminal & Win/Loss Calendar Activity Snapshot
        item {
            PlatformTradingActivityCard(
                activeMtConnection = activeMtConnection,
                scoreboard = scoreboard,
                calendarSummaryByDate = calendarSummaryByDate,
                selectedDateUtc = selectedHomeDate,
                onSelectDate = { selectedHomeDate = it },
                onOpenMetaTrader = onOpenMetaTrader,
                onOpenJournalCalendar = onOpenJournalCalendar
            )
        }

        // 2. Visual Product Architecture Header + Responsive Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "One Intelligence Platform. Multiple Analytical Capabilities.",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Select an analytical module to inspect its methodology or launch live chart validation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = when {
                        maxWidth >= 780.dp -> 3
                        maxWidth >= 520.dp -> 2
                        else -> 1
                    }
                    val chunked = capabilities.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        chunked.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { spec ->
                                    CapabilityCard(
                                        spec = spec,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Institutional Workflow Diagrams
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Analytical Workflows & Gate Models",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )

                MtfSequenceFlowDiagram(
                    onTimeframeClick = { tf ->
                        when (tf) {
                            "D1" -> onOpenIntelligenceModule(IntelligenceModuleTab.MARKET_BIAS)
                            "H4" -> onOpenIntelligenceModule(IntelligenceModuleTab.PREMIUM_DISCOUNT)
                            "H1" -> onOpenIntelligenceModule(IntelligenceModuleTab.MARKET_STRUCTURE)
                            else -> onOpenIntelligenceModule(IntelligenceModuleTab.PRECISION_ENTRY)
                        }
                    }
                )

                PremiumDiscountModelDiagram(
                    livePositionPercent = formState.liveDealingRange?.positionPercent
                )

                ChartPipelineDiagram(
                    onStartAnalyze = onAnalyzeChart
                )
            }
        }

        // 4. Concise Footer Quick Links
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = SlateCardElevated,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = onExplorePlatform,
                        modifier = Modifier.testTag("home_footer_platform")
                    ) {
                        Text("Platform & Brokers", color = CyanAccent)
                    }
                    TextButton(
                        onClick = onOpenMethodology,
                        modifier = Modifier.testTag("home_footer_methodology")
                    ) {
                        Text("Methodology", color = TextSecondary)
                    }
                    TextButton(
                        onClick = onOpenPricing,
                        modifier = Modifier.testTag("home_footer_pricing")
                    ) {
                        Text("Pricing Plans", color = AmberGold)
                    }
                    TextButton(
                        onClick = onOpenResources,
                        modifier = Modifier.testTag("home_footer_resources")
                    ) {
                        Text("Resources & Guide", color = TextSecondary)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroCopyAndActions(
    pair: String,
    tierLabel: String,
    operatingMode: AccountOperatingMode,
    onAnalyzeChart: () -> Unit,
    onExplorePlatform: () -> Unit,
    onOpenPricing: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OperatingModePill(mode = operatingMode)
            Surface(
                shape = MaterialTheme.shapes.small,
                color = SlateCardElevated,
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenPricing)
                    .testTag("home_hero_plan_pill")
            ) {
                Text(
                    text = "$tierLabel • $pair",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFamily,
                    color = AmberGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Text(
            text = "Institutional Market Intelligence. Powered by AI.",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            text = "Analyze financial markets through multi-timeframe Smart Money Concepts, ICT methodology, liquidity intelligence, and precision-based market structure analysis.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onAnalyzeChart,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldBull,
                    contentColor = ObsidianBg
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_cta_analyze_chart")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Analytics,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Analyze a Chart",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onExplorePlatform,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_cta_explore_platform")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Explore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Explore the Platform")
            }
        }
    }
}

@Composable
private fun CapabilityCard(
    spec: CapabilitySpec,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = spec.onOpen)
            .testTag(spec.testTag),
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CapabilityMicroDiagram(
                    type = spec.visualType,
                    accent = spec.accent
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = spec.destinationLabel,
                    tint = spec.accent,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = spec.title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )

            Text(
                text = spec.summary,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Text(
                text = spec.destinationLabel,
                style = MaterialTheme.typography.labelMedium,
                color = spec.accent
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlatformTradingActivityCard(
    activeMtConnection: MetaTraderConnectionDoc?,
    scoreboard: JournalScoreboardStats,
    calendarSummaryByDate: Map<String, DayJournalSummary>,
    selectedDateUtc: String?,
    onSelectDate: (String?) -> Unit,
    onOpenMetaTrader: () -> Unit,
    onOpenJournalCalendar: () -> Unit
) {
    val selectedSummary = selectedDateUtc?.let { calendarSummaryByDate[it] }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Terminal & Win/Loss Activity",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = if (activeMtConnection != null) {
                            "${activeMtConnection.platform} • ${activeMtConnection.brokerName} (#${activeMtConnection.accountLogin})"
                        } else {
                            "Choose MT5 or MT4 for client onboarding & track journal results"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (activeMtConnection != null) EmeraldBull else TextMuted
                    )
                }
                OutlinedButton(
                    onClick = onOpenMetaTrader,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_open_metatrader_btn")
                ) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (activeMtConnection != null) activeMtConnection.platform else "MT4 / MT5")
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeMetricChip(
                    label = "Win Rate",
                    value = "${String.format(Locale.US, "%.1f", scoreboard.winRatePercent)}%",
                    accent = if (scoreboard.winRatePercent >= 50.0) EmeraldBull else AmberGold
                )
                HomeMetricChip(
                    label = "W / L",
                    value = "${scoreboard.wins}W - ${scoreboard.losses}L",
                    accent = CyanAccent
                )
                HomeMetricChip(
                    label = "Net P&L",
                    value = "${if (scoreboard.netPnlUsd >= 0) "+" else ""}$${String.format(Locale.US, "%.2f", scoreboard.netPnlUsd)}",
                    accent = if (scoreboard.netPnlUsd >= 0) EmeraldBull else CrimsonBear
                )
            }

            WinLossCalendarSection(
                summaryByDate = calendarSummaryByDate,
                selectedDateUtc = selectedDateUtc,
                onSelectDate = onSelectDate
            )

            if (selectedSummary != null) {
                Text(
                    text = "${selectedSummary.dateUtc}: ${selectedSummary.wins} Win(s), ${selectedSummary.losses} Loss(es), Net $${String.format(Locale.US, "%.2f", selectedSummary.netPnlUsd)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFamily,
                    color = TextSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenJournalCalendar,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_open_journal_calendar_btn")
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Trade Journal")
                }
            }
        }
    }
}

@Composable
private fun HomeMetricChip(
    label: String,
    value: String,
    accent: Color
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = SlateCardElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}
