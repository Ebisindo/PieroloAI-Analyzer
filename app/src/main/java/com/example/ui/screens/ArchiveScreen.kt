package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.HistoryToggleOff
import androidx.compose.material.icons.rounded.Scoreboard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AnalysisEntity
import com.example.domain.DayJournalSummary
import com.example.domain.JournalScoreboardStats
import com.example.domain.MetaTraderConnectionDoc
import com.example.domain.TradeDecision
import com.example.domain.TradeDirection
import com.example.domain.TradeJournalEntryDoc
import com.example.domain.TradeOutcome
import com.example.ui.DeskFormState
import com.example.ui.EcosystemActionFeedback
import com.example.ui.components.DecisionBadge
import com.example.ui.components.WinLossCalendarSection
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDim
import com.example.ui.theme.CrimsonBear
import com.example.ui.theme.CrimsonBearDim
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
import java.util.Locale

private enum class JournalTab(val label: String) {
    TRADE_JOURNAL("Trade Journal & Calendar"),
    AUDIT_ARCHIVE("4-TF Audit Trail")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArchiveScreen(
    history: List<AnalysisEntity>,
    journalEntries: List<TradeJournalEntryDoc>,
    scoreboard: JournalScoreboardStats,
    calendarSummaryByDate: Map<String, DayJournalSummary>,
    activeMtConnection: MetaTraderConnectionDoc?,
    formState: DeskFormState,
    defaultUtcDate: String,
    ecosystemFeedback: EcosystemActionFeedback,
    onLogTradeEntry: (
        pair: String,
        direction: TradeDirection,
        platformType: String,
        brokerId: String,
        outcome: TradeOutcome,
        entryPrice: Double,
        stopLoss: Double,
        takeProfit: Double,
        lotSize: Double,
        pnlUsd: Double,
        realizedR: Double,
        tradeDateUtc: String,
        notes: String
    ) -> Unit,
    onUpdateTradeOutcome: (entryId: String, outcome: TradeOutcome, pnlUsd: Double, realizedR: Double) -> Unit,
    onDeleteTradeEntry: (String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by rememberSaveable { mutableStateOf(JournalTab.TRADE_JOURNAL) }
    var selectedCalendarDate by rememberSaveable { mutableStateOf<String?>(null) }
    var showLogForm by rememberSaveable { mutableStateOf(false) }

    // Trade logging form state
    var pairInput by rememberSaveable(formState.pair) { mutableStateOf(formState.pair) }
    var directionCode by rememberSaveable { mutableStateOf(TradeDirection.BUY.code) }
    var platformCode by rememberSaveable(activeMtConnection?.platform) {
        mutableStateOf(activeMtConnection?.platform ?: "MT5")
    }
    var outcomeCode by rememberSaveable { mutableStateOf(TradeOutcome.WIN.code) }
    var entryInput by rememberSaveable(formState.currentPriceText) {
        mutableStateOf(formState.currentPriceText.ifBlank { "100.0" })
    }
    var slInput by rememberSaveable(formState.stopLossText) {
        mutableStateOf(formState.stopLossText.ifBlank { "95.0" })
    }
    var tpInput by rememberSaveable(formState.takeProfitText) {
        mutableStateOf(formState.takeProfitText.ifBlank { "115.0" })
    }
    var lotInput by rememberSaveable {
        mutableStateOf(
            formState.liveRiskReward?.estimatedLotSize?.let { "%.2f".format(Locale.US, it) } ?: "0.01"
        )
    }
    var pnlInput by rememberSaveable { mutableStateOf("25.00") }
    var rInput by rememberSaveable { mutableStateOf("2.50") }
    var dateInput by rememberSaveable(defaultUtcDate) { mutableStateOf(defaultUtcDate) }
    var notesInput by rememberSaveable { mutableStateOf("") }

    val filteredJournalEntries = androidx.compose.runtime.remember(journalEntries, selectedCalendarDate) {
        if (selectedCalendarDate == null) journalEntries
        else journalEntries.filter { it.tradeDateUtc == selectedCalendarDate }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Trade Journal & Archive",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Record MT4/MT5 executions, score Win/Loss activity, and inspect 4-TF audits.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                if (activeTab == JournalTab.AUDIT_ARCHIVE && history.isNotEmpty()) {
                    TextButton(
                        onClick = onClearAll,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clear_archive_button")
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear archive", tint = TextMuted, modifier = Modifier.size(18.dp))
                        Text(" Clear", color = TextMuted)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JournalTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldBullDim,
                            selectedLabelColor = EmeraldBull
                        ),
                        modifier = Modifier.testTag("journal_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        if (activeTab == JournalTab.TRADE_JOURNAL) {
            // 1. Scoreboard Summary Card
            item {
                TradeScoreboardCard(
                    scoreboard = scoreboard,
                    showLogForm = showLogForm,
                    onToggleLogForm = { showLogForm = !showLogForm }
                )
            }

            // 2. Log Trade Form (when expanded)
            if (showLogForm) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = SlateCard,
                        border = BorderStroke(1.2.dp, CyanAccent.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Log Trade Record",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = pairInput,
                                    onValueChange = { pairInput = it.uppercase(Locale.US).take(24) },
                                    label = { Text("Pair") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("journal_pair_input")
                                )
                                OutlinedTextField(
                                    value = dateInput,
                                    onValueChange = { dateInput = it.take(10) },
                                    label = { Text("UTC Date (YYYY-MM-DD)") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .testTag("journal_date_input")
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TradeDirection.entries.forEach { dir ->
                                    FilterChip(
                                        selected = directionCode == dir.code,
                                        onClick = { directionCode = dir.code },
                                        label = { Text(dir.code) },
                                        modifier = Modifier.testTag("journal_dir_${dir.code.lowercase()}")
                                    )
                                }
                                listOf("MT5", "MT4").forEach { plat ->
                                    FilterChip(
                                        selected = platformCode == plat,
                                        onClick = { platformCode = plat },
                                        label = { Text(plat) },
                                        modifier = Modifier.testTag("journal_plat_${plat.lowercase()}")
                                    )
                                }
                            }

                            Text("Outcome", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TradeOutcome.entries.forEach { out ->
                                    FilterChip(
                                        selected = outcomeCode == out.code,
                                        onClick = {
                                            outcomeCode = out.code
                                            when (out) {
                                                TradeOutcome.WIN -> {
                                                    if ((pnlInput.toDoubleOrNull() ?: 0.0) <= 0.0) pnlInput = "25.00"
                                                    if ((rInput.toDoubleOrNull() ?: 0.0) <= 0.0) rInput = "2.50"
                                                }
                                                TradeOutcome.LOSS -> {
                                                    if ((pnlInput.toDoubleOrNull() ?: 0.0) >= 0.0) pnlInput = "-10.00"
                                                    if ((rInput.toDoubleOrNull() ?: 0.0) >= 0.0) rInput = "-1.00"
                                                }
                                                TradeOutcome.BREAKEVEN, TradeOutcome.OPEN -> {
                                                    pnlInput = "0.00"
                                                    rInput = "0.00"
                                                }
                                            }
                                        },
                                        label = { Text(out.label) },
                                        modifier = Modifier.testTag("journal_outcome_${out.code.lowercase()}")
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = entryInput,
                                    onValueChange = { entryInput = it },
                                    label = { Text("Entry") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = slInput,
                                    onValueChange = { slInput = it },
                                    label = { Text("SL") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = tpInput,
                                    onValueChange = { tpInput = it },
                                    label = { Text("TP") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = lotInput,
                                    onValueChange = { lotInput = it },
                                    label = { Text("Lots") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(0.9f)
                                )
                                OutlinedTextField(
                                    value = pnlInput,
                                    onValueChange = { pnlInput = it },
                                    label = { Text("P&L ($)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .testTag("journal_pnl_input")
                                )
                                OutlinedTextField(
                                    value = rInput,
                                    onValueChange = { rInput = it },
                                    label = { Text("R Mult") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .testTag("journal_r_input")
                                )
                            }

                            OutlinedTextField(
                                value = notesInput,
                                onValueChange = { notesInput = it.take(500) },
                                label = { Text("Setup Notes / Session Reflection") },
                                maxLines = 2,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("journal_notes_input")
                            )

                            ecosystemFeedback.errorMessage?.let { err ->
                                Text(err, style = MaterialTheme.typography.bodySmall, color = CrimsonBear)
                            }
                            ecosystemFeedback.statusMessage?.let { ok ->
                                Text(ok, style = MaterialTheme.typography.bodySmall, color = EmeraldBull)
                            }

                            Button(
                                onClick = {
                                    onLogTradeEntry(
                                        pairInput,
                                        TradeDirection.fromCode(directionCode),
                                        platformCode,
                                        activeMtConnection?.brokerId ?: "deriv",
                                        TradeOutcome.fromCode(outcomeCode),
                                        entryInput.toDoubleOrNull() ?: 1.0,
                                        slInput.toDoubleOrNull() ?: 0.0,
                                        tpInput.toDoubleOrNull() ?: 0.0,
                                        lotInput.toDoubleOrNull() ?: 0.01,
                                        pnlInput.toDoubleOrNull() ?: 0.0,
                                        rInput.toDoubleOrNull() ?: 0.0,
                                        dateInput,
                                        notesInput
                                    )
                                    showLogForm = false
                                    notesInput = ""
                                },
                                enabled = !ecosystemFeedback.busy,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBull, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("journal_submit_btn")
                            ) {
                                Text("Save Trade to Journal & Calendar", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 3. Win / Loss Interactive Calendar
            item {
                WinLossCalendarSection(
                    summaryByDate = calendarSummaryByDate,
                    selectedDateUtc = selectedCalendarDate,
                    onSelectDate = { selectedCalendarDate = it }
                )
            }

            // 4. Trade Journal Entries List
            item {
                val heading = if (selectedCalendarDate != null) {
                    "Journal Trades on $selectedCalendarDate (${filteredJournalEntries.size})"
                } else {
                    "Recorded Trades (${filteredJournalEntries.size})"
                }
                Text(
                    text = heading,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            if (filteredJournalEntries.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = SlateCard,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Scoreboard, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(34.dp))
                            Text(
                                text = if (selectedCalendarDate != null) {
                                    "No trades logged on $selectedCalendarDate"
                                } else {
                                    "No Trade Journal Records Yet"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "Log MT4/MT5 trades above to track Win Rate, Net P&L, and green/red Win-Loss calendar days.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredJournalEntries, key = { it.id }) { trade ->
                    TradeJournalItemCard(
                        trade = trade,
                        onMarkOutcome = { out, pnl, r ->
                            onUpdateTradeOutcome(trade.id, out, pnl, r)
                        },
                        onDelete = { onDeleteTradeEntry(trade.id) }
                    )
                }
            }
        } else {
            // Existing 4-TF Local Audit Trail
            if (history.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = SlateCard,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.HistoryToggleOff, contentDescription = null, tint = EmeraldBull, modifier = Modifier.size(44.dp))
                            Text(
                                text = stringResource(R.string.empty_archive_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = stringResource(R.string.empty_archive_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(history, key = { it.id }) { entry ->
                    ArchiveItemCard(
                        entry = entry,
                        onDelete = { onDeleteItem(entry.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TradeScoreboardCard(
    scoreboard: JournalScoreboardStats,
    showLogForm: Boolean,
    onToggleLogForm: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trade_scoreboard_card"),
        shape = MaterialTheme.shapes.large,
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Performance Scoreboard",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = scoreboard.streakLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = CyanAccent
                    )
                }
                Button(
                    onClick = onToggleLogForm,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (showLogForm) SlateCardElevated else EmeraldBull,
                        contentColor = if (showLogForm) TextPrimary else ObsidianBg
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("journal_toggle_log_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (showLogForm) "Close Form" else "Log Trade", fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScoreMetricTile(
                    label = "Win Rate",
                    value = "${"%.1f".format(Locale.US, scoreboard.winRatePercent)}%",
                    accent = EmeraldBull,
                    modifier = Modifier.weight(1f)
                )
                ScoreMetricTile(
                    label = "Net P&L",
                    value = "${if (scoreboard.netPnlUsd >= 0) "+" else ""}${"%.2f".format(Locale.US, scoreboard.netPnlUsd)}$",
                    accent = if (scoreboard.netPnlUsd >= 0) EmeraldBull else CrimsonBear,
                    modifier = Modifier.weight(1f)
                )
                ScoreMetricTile(
                    label = "W / L",
                    value = "${scoreboard.wins}W / ${scoreboard.losses}L",
                    accent = AmberGold,
                    modifier = Modifier.weight(1f)
                )
                ScoreMetricTile(
                    label = "Net R",
                    value = "${if (scoreboard.netRealizedR >= 0) "+" else ""}${"%.1f".format(Locale.US, scoreboard.netRealizedR)}R",
                    accent = CyanAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ScoreMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(SlateCardElevated, MaterialTheme.shapes.small)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1
        )
    }
}

@Composable
private fun TradeJournalItemCard(
    trade: TradeJournalEntryDoc,
    onMarkOutcome: (TradeOutcome, Double, Double) -> Unit,
    onDelete: () -> Unit
) {
    val outcomeColor = when (trade.resolvedOutcome) {
        TradeOutcome.WIN -> EmeraldBull
        TradeOutcome.LOSS -> CrimsonBear
        TradeOutcome.BREAKEVEN -> AmberGold
        TradeOutcome.OPEN -> CyanAccent
    }
    val outcomeBg = when (trade.resolvedOutcome) {
        TradeOutcome.WIN -> EmeraldBullDim
        TradeOutcome.LOSS -> CrimsonBearDim
        TradeOutcome.BREAKEVEN -> AmberGoldDim
        TradeOutcome.OPEN -> SlateCardElevated
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("journal_entry_${trade.id}"),
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, outcomeColor.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(trade.pair, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = trade.direction,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (trade.resolvedDirection == TradeDirection.BUY) EmeraldBull else CrimsonBear
                        )
                        Text(
                            text = "${trade.platformType} • ${trade.lotSize} lots",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = CyanAccent
                        )
                    }
                    Text(
                        text = "${trade.tradeDateUtc} • Entry ${trade.entryPrice} • SL ${trade.stopLoss} • TP ${trade.takeProfit}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = TextMuted
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = MaterialTheme.shapes.small, color = outcomeBg) {
                        Text(
                            text = "${trade.resolvedOutcome.label.uppercase(Locale.US)} ${if (trade.pnlUsd >= 0) "+" else ""}${"%.2f".format(Locale.US, trade.pnlUsd)}$",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = outcomeColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_journal_${trade.id}")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete journal trade", tint = TextMuted)
                    }
                }
            }

            if (trade.notes.isNotBlank()) {
                Text(trade.notes, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }

            if (trade.resolvedOutcome == TradeOutcome.OPEN) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onMarkOutcome(TradeOutcome.WIN, 20.0, 2.0) },
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Text("Close Win", color = EmeraldBull, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { onMarkOutcome(TradeOutcome.LOSS, -10.0, -1.0) },
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Text("Close Loss", color = CrimsonBear, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { onMarkOutcome(TradeOutcome.BREAKEVEN, 0.0, 0.0) },
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Text("BE", color = AmberGold, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun ArchiveItemCard(
    entry: AnalysisEntity,
    onDelete: () -> Unit
) {
    val decision = runCatching { TradeDecision.valueOf(entry.decision) }
        .getOrDefault(TradeDecision.INSUFFICIENT_EVIDENCE)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("archive_card_${entry.id}"),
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
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(entry.pair, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = if (entry.includeM5Refinement) "4TF+M5" else "4TF",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent
                        )
                    }
                    Text(
                        text = "${formatTimestamp(entry.timestampMillis)} • ${entry.operatingMode}" +
                            if (entry.isSampleAi) " • Sample AI" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (entry.isSampleAi) AmberGold else TextMuted
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DecisionBadge(decision = decision)
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_archive_${entry.id}")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete analysis", tint = TextMuted)
                    }
                }
            }

            Text(entry.executiveSummary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateCardElevated, MaterialTheme.shapes.small)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Rules ${entry.rulesPassedCount}/${entry.rulesTotalCount}",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = JetBrainsMonoFamily,
                    color = TextPrimary
                )
                entry.positionPercent?.let { pos ->
                    Text(
                        text = "Zone ${"%.1f".format(pos)}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFamily,
                        color = AmberGold
                    )
                }
                entry.riskRewardRatio?.let { rr ->
                    Text(
                        text = "${"%.2f".format(rr)}R",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFamily,
                        color = EmeraldBull
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text("D1: ${entry.d1Summary}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Text("H4: ${entry.h4Summary}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Text("H1: ${entry.h1Summary}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Text("M15: ${entry.m15Summary}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
    }
}
