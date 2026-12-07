package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.AccountOperatingMode
import com.example.domain.AnalysisReport
import com.example.domain.ChartInput
import com.example.domain.InstrumentCatalog
import com.example.domain.InstrumentSpec
import com.example.domain.Timeframe
import com.example.ui.AnalysisUiState
import com.example.ui.DeskFormState
import com.example.ui.InstrumentFilterTab
import com.example.ui.SaaSProfileUiState
import com.example.ui.components.DealingRangeGauge
import com.example.ui.components.DecisionBadge
import com.example.ui.components.OperatingModePill
import com.example.ui.components.RuleAuditRow
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.components.formatLotSize
import com.example.ui.components.formatPrice
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonBear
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

@Composable
fun DeskScreen(
    formState: DeskFormState,
    analysisState: AnalysisUiState,
    isSampleAiMode: Boolean,
    saasProfileState: SaaSProfileUiState,
    saasQuotaBlockedMessage: String?,
    onOpenSaaSPlans: () -> Unit,
    onInstrumentFilterChange: (InstrumentFilterTab) -> Unit,
    onPairChange: (String) -> Unit,
    onToggleM5Refinement: (Boolean) -> Unit,
    onChartSelected: (Timeframe, android.net.Uri) -> Unit,
    onRemoveChart: (Timeframe) -> Unit,
    onRangeHighChange: (String) -> Unit,
    onRangeLowChange: (String) -> Unit,
    onCurrentPriceChange: (String) -> Unit,
    onStopLossChange: (String) -> Unit,
    onTakeProfitChange: (String) -> Unit,
    onAccountBalanceChange: (String) -> Unit,
    onRiskPercentChange: (String) -> Unit,
    onLoadSampleLevels: () -> Unit,
    onRunAnalysis: () -> Unit,
    onResetDesk: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activePickerTimeframe by rememberSaveable { mutableStateOf(Timeframe.D1) }
    var levelsExpanded by rememberSaveable { mutableStateOf(true) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onChartSelected(activePickerTimeframe, uri)
            }
        }
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeroBannerHeader(isSampleAiMode = isSampleAiMode)
        }

        item {
            DeskSaaSStatusStrip(
                saasProfileState = saasProfileState,
                quotaBlockedMessage = saasQuotaBlockedMessage,
                onOpenSaaSPlans = onOpenSaaSPlans
            )
        }

        if (isSampleAiMode) {
            item {
                SampleAiNoticeBanner(
                    title = stringResource(R.string.firebase_notice_title),
                    body = stringResource(R.string.firebase_notice_body)
                )
            }
        }

        item {
            InstrumentSelectorCard(
                pair = formState.pair,
                selectedTab = formState.instrumentFilter,
                activeSpec = formState.activeInstrumentSpec,
                includeM5Refinement = formState.includeM5Refinement,
                onFilterTabChange = onInstrumentFilterChange,
                onPairChange = onPairChange,
                onToggleM5Refinement = onToggleM5Refinement,
                onResetDesk = onResetDesk
            )
        }

        item {
            val activeTfs = formState.activeTimeframes
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Four-Timeframe Evidence Deck",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    val validCount = activeTfs.count { tf -> formState.charts[tf]?.hasValidChart == true }
                    Text(
                        text = "$validCount/${activeTfs.size} Validated",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (validCount == activeTfs.size) EmeraldBull else AmberGold
                    )
                }

                activeTfs.forEach { timeframe ->
                    val chart = formState.charts[timeframe] ?: ChartInput(timeframe = timeframe)
                    TimeframeScreenshotCard(
                        chart = chart,
                        onSelectClick = {
                            activePickerTimeframe = timeframe
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onRemoveClick = { onRemoveChart(timeframe) }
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
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { levelsExpanded = !levelsExpanded }
                            .minimumInteractiveComponentSize(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Deterministic Price Anchors",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Powers Premium/Discount & Risk Manager validation",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Icon(
                            imageVector = if (levelsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle price anchors",
                            tint = TextSecondary
                        )
                    }

                    AnimatedVisibility(visible = levelsExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NumericLevelField(
                                    label = stringResource(R.string.d1_high_label),
                                    value = formState.rangeHighText,
                                    onValueChange = onRangeHighChange,
                                    testTag = "desk_range_high_input",
                                    modifier = Modifier.weight(1f)
                                )
                                NumericLevelField(
                                    label = stringResource(R.string.d1_low_label),
                                    value = formState.rangeLowText,
                                    onValueChange = onRangeLowChange,
                                    testTag = "desk_range_low_input",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            NumericLevelField(
                                label = stringResource(R.string.current_price_label),
                                value = formState.currentPriceText,
                                onValueChange = onCurrentPriceChange,
                                testTag = "desk_current_price_input",
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NumericLevelField(
                                    label = stringResource(R.string.stop_loss_label),
                                    value = formState.stopLossText,
                                    onValueChange = onStopLossChange,
                                    testTag = "desk_stop_loss_input",
                                    modifier = Modifier.weight(1f)
                                )
                                NumericLevelField(
                                    label = stringResource(R.string.take_profit_label),
                                    value = formState.takeProfitText,
                                    onValueChange = onTakeProfitChange,
                                    testTag = "desk_take_profit_input",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NumericLevelField(
                                    label = stringResource(R.string.account_balance_label),
                                    value = formState.accountBalanceText,
                                    onValueChange = onAccountBalanceChange,
                                    isError = formState.equityError != null,
                                    testTag = "desk_account_balance_input",
                                    modifier = Modifier.weight(1f)
                                )
                                NumericLevelField(
                                    label = stringResource(R.string.risk_percent_label),
                                    value = formState.riskPercentText,
                                    onValueChange = onRiskPercentChange,
                                    testTag = "desk_risk_pct_input",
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
                                        modifier = Modifier.testTag("desk_equity_chip_$preset")
                                    )
                                }
                            }

                            formState.rangeError?.let { err ->
                                Text(text = err, style = MaterialTheme.typography.bodySmall, color = CrimsonBear)
                            }
                            formState.equityError?.let { err ->
                                Text(text = err, style = MaterialTheme.typography.bodySmall, color = CrimsonBear)
                            }
                            formState.riskError?.let { err ->
                                Text(text = err, style = MaterialTheme.typography.bodySmall, color = CrimsonBear)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = onLoadSampleLevels,
                                    modifier = Modifier.testTag("load_sample_levels_button")
                                ) {
                                    Text("Fill Sample Geometry", color = AmberGold)
                                }
                                formState.liveRiskReward?.let { rr ->
                                    Text(
                                        text = "Live R:R ${"%.2f".format(rr.riskRewardRatio)}R",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (rr.withinPolicyRrFloor) EmeraldBull else AmberGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            val isAnalyzing = analysisState is AnalysisUiState.Analyzing
            Button(
                onClick = onRunAnalysis,
                enabled = !isAnalyzing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("run_analysis_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldBull,
                    contentColor = ObsidianBg
                )
            ) {
                if (isAnalyzing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = ObsidianBg
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.analyzing_charts),
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Analytics,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.run_analysis),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        when (analysisState) {
            is AnalysisUiState.Error -> {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, CrimsonBear)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CrimsonBear)
                            Text(
                                text = analysisState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            is AnalysisUiState.Ready -> {
                item {
                    AnalysisVerdictSection(report = analysisState.report)
                }
            }

            else -> Unit
        }
    }
}

@Composable
private fun HeroBannerHeader(isSampleAiMode: Boolean) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(164.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = SlateCard,
        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.35f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_platform_logo),
                contentDescription = "PieroloAI Platform Background Logo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.34f
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.45f),
                                ObsidianBg.copy(alpha = 0.90f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = EmeraldBullDim.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, EmeraldBull.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = EmeraldBull,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "D1 • H4 • H1 • M15",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldBull,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OperatingModePill(mode = AccountOperatingMode.ANALYSIS_ONLY)
                        if (isSampleAiMode) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ObsidianBg.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = "SAMPLE AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberGold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_pierolo_foreground),
                        contentDescription = "PieroloAI Standalone Emblem",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Fit
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "PieroloAI Analyzer",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeskSaaSStatusStrip(
    saasProfileState: SaaSProfileUiState,
    quotaBlockedMessage: String?,
    onOpenSaaSPlans: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(
            1.dp,
            if (quotaBlockedMessage != null) CrimsonBear.copy(alpha = 0.7f) else HairlineBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = AmberGold,
                        modifier = Modifier.size(20.dp)
                    )
                    when (saasProfileState) {
                        is SaaSProfileUiState.Loading -> {
                            Text(
                                text = "Google Onboarding: Syncing FREE tier…",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        is SaaSProfileUiState.Error -> {
                            Text(
                                text = saasProfileState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonBear
                            )
                        }

                        is SaaSProfileUiState.Ready -> {
                            val profile = saasProfileState.profile
                            val remaining = profile.remainingForDate(saasProfileState.todayUtc)
                            val quotaSummary = if (profile.dailyAuditsLimit >= 999_999L) {
                                "Unlimited Audits"
                            } else {
                                "$remaining/${profile.dailyAuditsLimit} audits left today"
                            }
                            Column {
                                Text(
                                    text = "${profile.resolvedPlan.displayName} • $quotaSummary",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldBull
                                )
                                Text(
                                    text = profile.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onOpenSaaSPlans,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("open_saas_plans_button")
                ) {
                    Text("Plans", style = MaterialTheme.typography.labelMedium)
                }
            }

            quotaBlockedMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = CrimsonBear
                )
            }
        }
    }
}

@Composable
private fun InstrumentSelectorCard(
    pair: String,
    selectedTab: InstrumentFilterTab,
    activeSpec: InstrumentSpec?,
    includeM5Refinement: Boolean,
    onFilterTabChange: (InstrumentFilterTab) -> Unit,
    onPairChange: (String) -> Unit,
    onToggleM5Refinement: (Boolean) -> Unit,
    onResetDesk: () -> Unit
) {
    val catalogList = when (selectedTab) {
        InstrumentFilterTab.DERIV_SYNTHETICS -> InstrumentCatalog.derivSynthetics
        InstrumentFilterTab.FOREX_METALS -> InstrumentCatalog.forexAndMetals
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.pair_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                TextButton(
                    onClick = onResetDesk,
                    modifier = Modifier.testTag("reset_desk_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = TextMuted
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.clear_session), color = TextMuted)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InstrumentFilterTab.entries.forEach { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { onFilterTabChange(tab) },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SlateCardElevated,
                            selectedLabelColor = CyanAccent
                        ),
                        modifier = Modifier.testTag("market_tab_${tab.name.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = pair,
                onValueChange = onPairChange,
                singleLine = true,
                label = { Text("Pair / Synthetic Symbol (e.g. V75, BOOM1000, EURUSD)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pair_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                catalogList.forEach { item ->
                    FilterChip(
                        selected = pair.equals(item.symbol, ignoreCase = true),
                        onClick = { onPairChange(item.symbol) },
                        label = {
                            Text(
                                text = item.symbol,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldBullDim,
                            selectedLabelColor = EmeraldBull
                        ),
                        modifier = Modifier.testTag("pair_chip_${item.symbol}")
                    )
                }
            }

            activeSpec?.let { spec ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateCardElevated, MaterialTheme.shapes.small)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${spec.displayName} • ${spec.brokerLabel}",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyanAccent
                        )
                        Text(
                            text = "Min Lot: ${formatLotSize(spec.minLotSize, spec.lotDecimals)} • $${"%.2f".format(spec.dollarPerUnitPerLot)}/${spec.unitLabel} per 1.0 lot",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateCardElevated, MaterialTheme.shapes.medium)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Include Optional M5 Refinement",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "D1/H4/H1/M15 remain mandatory; M5 adds micro precision",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                Switch(
                    checked = includeM5Refinement,
                    onCheckedChange = onToggleM5Refinement,
                    modifier = Modifier.testTag("toggle_m5_switch")
                )
            }
        }
    }
}

@Composable
private fun TimeframeScreenshotCard(
    chart: ChartInput,
    onSelectClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    val borderColor = when {
        chart.hasValidChart -> EmeraldBull.copy(alpha = 0.6f)
        chart.uriString != null && !chart.isValidated -> CrimsonBear.copy(alpha = 0.7f)
        else -> HairlineBorder
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(SlateCardElevated)
                    .clickable(onClick = onSelectClick)
                    .testTag("chart_slot_${chart.timeframe.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                if (chart.uriString != null) {
                    AsyncImage(
                        model = chart.uriString,
                        contentDescription = "${chart.timeframe.label} chart screenshot",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = "Select ${chart.timeframe.label} chart",
                        tint = TextMuted,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SlateCardElevated
                    ) {
                        Text(
                            text = chart.timeframe.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (chart.timeframe.isCanonicalRequired) EmeraldBull else CyanAccent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = if (chart.timeframe.isCanonicalRequired) "REQUIRED" else "OPTIONAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    if (chart.hasValidChart) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Validated",
                            tint = EmeraldBull,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = chart.timeframe.role,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = chart.validationNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = when {
                        chart.hasValidChart -> EmeraldBull
                        chart.uriString != null -> CrimsonBear
                        else -> TextMuted
                    }
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedButton(
                    onClick = onSelectClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("pick_chart_${chart.timeframe.name.lowercase()}")
                ) {
                    Text(
                        text = if (chart.uriString == null) stringResource(R.string.select_screenshot) else stringResource(R.string.replace_screenshot),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                if (chart.uriString != null) {
                    IconButton(
                        onClick = onRemoveClick,
                        modifier = Modifier.testTag("remove_chart_${chart.timeframe.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.remove_screenshot),
                            tint = TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumericLevelField(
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
private fun AnalysisVerdictSection(report: AnalysisReport) {
    val decimals = InstrumentCatalog.resolve(report.pair)?.priceDecimals
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = SlateCard,
            border = BorderStroke(1.dp, HairlineBorder)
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
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${report.pair} Verdict",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        OperatingModePill(mode = report.operatingMode)
                    }
                    DecisionBadge(decision = report.decision)
                }

                Text(
                    text = report.executiveSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                report.riskReward?.let { rr ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SlateCardElevated, MaterialTheme.shapes.medium)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricPill("R:R Ratio", "${"%.2f".format(rr.riskRewardRatio)}R")
                        MetricPill("Eff. Risk ($)", "$${"%.2f".format(rr.effectiveDollarRisk)}")
                        MetricPill("Est. Lots", formatLotSize(rr.estimatedLotSize, rr.lotDecimals))
                        MetricPill("Target ($)", "$${"%.2f".format(rr.effectivePotentialProfit)}")
                    }
                }
            }
        }

        report.dealingRange?.let { range ->
            DealingRangeGauge(metrics = range)
        }

        Surface(
            shape = MaterialTheme.shapes.large,
            color = SlateCard,
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Independent Timeframe Provenance",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                report.timeframeInterpretations.forEach { tf ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SlateCardElevated, MaterialTheme.shapes.medium)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${tf.timeframe.label} • ${tf.bias.label} (${tf.confidencePercent}%)",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = tf.confirmation.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (tf.evidenceSufficient) EmeraldBull else AmberGold
                            )
                        }
                        Text(
                            text = "Source: ${tf.sourceArtifact}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent
                        )
                        Text(
                            text = "Structure: ${tf.observedStructure}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Liquidity: ${tf.liquidityObservation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                        Text(
                            text = "POI: ${tf.poiObservation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                        Text(
                            text = "Conflicts / Uncertainty: ${tf.conflictingEvidence} ${tf.uncertaintyNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberGold
                        )
                    }
                }
            }
        }

        Surface(
            shape = MaterialTheme.shapes.large,
            color = SlateCard,
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Deterministic Execution & Risk Audit",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                report.ruleAudits.forEach { audit ->
                    RuleAuditRow(
                        ruleName = audit.ruleName,
                        passed = audit.passed,
                        detail = audit.detail
                    )
                }
                report.dealingRange?.let { range ->
                    Text(
                        text = "EQ: ${formatPrice(range.equilibrium, decimals)}  |  61.8%: ${formatPrice(range.premiumThreshold618, decimals)}  |  38.2%: ${formatPrice(range.discountThreshold382, decimals)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = JetBrainsMonoFamily,
            color = TextPrimary
        )
    }
}
