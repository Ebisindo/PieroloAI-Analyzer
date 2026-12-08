package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.BrokerPartnerConfig
import com.example.domain.BrokerPartnerDefaults
import com.example.domain.BrokerServerPresets
import com.example.domain.DeterministicSmcEngine
import com.example.domain.MetaTraderAccountMode
import com.example.domain.MetaTraderConnectionDoc
import com.example.domain.MetaTraderPlatform
import com.example.ui.DeskFormState
import com.example.ui.EcosystemActionFeedback
import com.example.ui.components.BrokerLogoBadge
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MetaTraderConnectScreen(
    brokers: List<BrokerPartnerConfig>,
    mtConnections: List<MetaTraderConnectionDoc>,
    formState: DeskFormState,
    feedback: EcosystemActionFeedback,
    preselectedBrokerId: String?,
    onSaveConnection: (
        platform: MetaTraderPlatform,
        brokerId: String,
        brokerName: String,
        serverName: String,
        accountLogin: String,
        accountMode: MetaTraderAccountMode,
        equityUsd: Double
    ) -> Unit,
    onSetActiveConnection: (String) -> Unit,
    onDeleteConnection: (String) -> Unit,
    onOpenBrokerReferral: (BrokerPartnerConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var selectedPlatformCode by rememberSaveable { mutableStateOf(MetaTraderPlatform.MT5.code) }
    var selectedBrokerId by rememberSaveable { mutableStateOf(preselectedBrokerId ?: "deriv") }
    var accountModeCode by rememberSaveable { mutableStateOf(MetaTraderAccountMode.DEMO.code) }
    var selectedEntityFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var serverNameInput by rememberSaveable { mutableStateOf("Deriv-Demo") }
    var serverFilterQuery by rememberSaveable { mutableStateOf("") }
    var useCustomServerEntry by rememberSaveable { mutableStateOf(false) }
    var entityDropdownExpanded by remember { mutableStateOf(false) }
    var serverDropdownExpanded by remember { mutableStateOf(false) }
    var accountLoginInput by rememberSaveable { mutableStateOf("") }
    var equityInput by rememberSaveable {
        mutableStateOf(
            formState.accountBalanceText.ifBlank { "100" }
        )
    }
    var localTicketStatus by remember { mutableStateOf<String?>(null) }

    val effectiveBrokers = remember(brokers) {
        val defaults = BrokerPartnerDefaults.defaultCatalog()
        val providedById = brokers.associateBy { it.brokerId }
        val guaranteedCore = defaults.map { core -> providedById[core.brokerId] ?: core }
        val customExtras = brokers.filter { b -> defaults.none { it.brokerId == b.brokerId } }
        guaranteedCore + customExtras
    }
    val selectedPlatform = MetaTraderPlatform.fromCode(selectedPlatformCode)
    val selectedAccountMode = MetaTraderAccountMode.fromCode(accountModeCode)
    val selectedBroker = effectiveBrokers.firstOrNull { it.brokerId == selectedBrokerId }
        ?: effectiveBrokers.firstOrNull()
        ?: BrokerPartnerConfig()

    val availableEntities = remember(selectedBroker.brokerId, selectedPlatform) {
        BrokerServerPresets.entitiesFor(selectedBroker.brokerId, selectedPlatform)
    }
    val effectiveEntity = selectedEntityFilter?.takeIf { it in availableEntities }
    val matchingServerOptions = remember(
        selectedBroker.brokerId,
        selectedPlatform,
        selectedAccountMode,
        effectiveEntity
    ) {
        BrokerServerPresets.serverOptionsFor(
            brokerId = selectedBroker.brokerId,
            platform = selectedPlatform,
            mode = selectedAccountMode,
            entityFilter = effectiveEntity
        )
    }
    val filteredServerOptions = remember(matchingServerOptions, serverFilterQuery) {
        val q = serverFilterQuery.trim()
        if (q.isBlank()) {
            matchingServerOptions
        } else {
            matchingServerOptions.filter {
                it.serverName.contains(q, ignoreCase = true) ||
                    it.entityName.contains(q, ignoreCase = true)
            }
        }
    }
    val selectedOptionMeta = matchingServerOptions.firstOrNull { it.serverName == serverNameInput }

    val syncDefaultServer: (String, MetaTraderPlatform, MetaTraderAccountMode, String?) -> Unit =
        { bId, plat, mode, entity ->
            useCustomServerEntry = false
            serverFilterQuery = ""
            val options = BrokerServerPresets.serverOptionsFor(bId, plat, mode, entity)
            if (options.isNotEmpty()) {
                serverNameInput = options.first().serverName
            }
        }

    LaunchedEffect(preselectedBrokerId) {
        if (!preselectedBrokerId.isNullOrBlank()) {
            selectedBrokerId = preselectedBrokerId
            selectedEntityFilter = null
            syncDefaultServer(preselectedBrokerId, selectedPlatform, selectedAccountMode, null)
        }
    }

    val isPlatformAppInstalled = remember(selectedPlatform) {
        context.packageManager.getLaunchIntentForPackage(selectedPlatform.packageName) != null
    }

    val launchMetaTraderApp: (MetaTraderPlatform) -> Unit = { target ->
        val launchIntent = context.packageManager.getLaunchIntentForPackage(target.packageName)
        if (launchIntent != null) {
            runCatching { context.startActivity(launchIntent) }
        } else {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target.playStoreUrl)))
            }
        }
    }

    val copyActiveDeskTicket: () -> Unit = {
        val rr = formState.liveRiskReward
        val summary = if (rr != null) {
            "PieroloAI Ticket | ${formState.pair} | ${rr.impliedDirection.label} | Entry: ${rr.entryPrice} | SL: ${rr.stopLoss} | TP: ${rr.takeProfit} | Lots: ${"%.2f".format(rr.estimatedLotSize)} | R:R ${"%.2f".format(rr.riskRewardRatio)}"
        } else {
            "PieroloAI Watchlist | ${formState.pair} | Equity: $${equityInput} | Platform: ${selectedPlatform.code}"
        }
        clipboard.setText(AnnotatedString(summary))
        localTicketStatus = "Copied trade parameters to clipboard — paste inside ${selectedPlatform.code} ticket."
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "MetaTrader Onboarding Hub",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Choose MetaTrader 5 (MT5) or MetaTrader 4 (MT4), link your broker account ID, and launch your trading terminal.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        // Security & ANALYSIS_ONLY transparency banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = SlateCard,
                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = CyanAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Credential-Safe Terminal Onboarding: PieroloAI never asks for or stores broker master passwords. Link your MT4/MT5 Login ID & server to hand off tickets safely while remaining in ANALYSIS_ONLY mode.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // 1. Choose MT5 vs MT4 Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = SlateCard,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "1. Select Trading Terminal (MT5 or MT4)",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetaTraderPlatform.entries.forEach { platform ->
                            val isSelected = selectedPlatform == platform
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        selectedPlatformCode = platform.code
                                        selectedEntityFilter = null
                                        syncDefaultServer(selectedBroker.brokerId, platform, selectedAccountMode, null)
                                    }
                                    .testTag("mt_select_${platform.code.lowercase()}"),
                                shape = MaterialTheme.shapes.medium,
                                color = if (isSelected) EmeraldBullDim else SlateCardElevated,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) EmeraldBull else HairlineBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = platform.shortLabel,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) EmeraldBull else TextPrimary
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Selected",
                                                tint = EmeraldBull,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = platform.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = selectedPlatform.capabilitySummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { launchMetaTraderApp(selectedPlatform) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("mt_launch_app_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPlatformAppInstalled) {
                                    "Open ${selectedPlatform.shortLabel} App"
                                } else {
                                    "Install ${selectedPlatform.shortLabel}"
                                },
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        OutlinedButton(
                            onClick = copyActiveDeskTicket,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("mt_copy_ticket_btn")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Ticket", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    localTicketStatus?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldBull
                        )
                    }
                }
            }
        }

        // 2. Onboarding Broker + Login Setup Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = SlateCard,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "2. Onboard & Connect Broker Account",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )

                    Text(
                        text = "Select Broker (tap any IB-configured logo to create a trading account):",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        effectiveBrokers.chunked(2).forEach { rowBrokers ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowBrokers.forEach { broker ->
                                    val isSelected = selectedBroker.brokerId == broker.brokerId
                                    val hasIbLink = broker.referralUrl.startsWith("https://")
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = if (isSelected) SlateCardElevated else ObsidianBg,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) CyanAccent else HairlineBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clickable {
                                                selectedBrokerId = broker.brokerId
                                                selectedEntityFilter = null
                                                syncDefaultServer(broker.brokerId, selectedPlatform, selectedAccountMode, null)
                                            }
                                            .testTag("mt_broker_chip_${broker.brokerId}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            BrokerLogoBadge(
                                                broker = broker,
                                                size = 36.dp,
                                                onLogoClick = if (hasIbLink) {
                                                    { onOpenBrokerReferral(broker) }
                                                } else {
                                                    null
                                                }
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = broker.brokerName,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (isSelected) CyanAccent else TextPrimary,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = if (hasIbLink) "IB Signup Ready" else "MT4 / MT5 Ready",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (hasIbLink) EmeraldBull else TextMuted,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                                if (rowBrokers.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    if (selectedBroker.brokerId == "deriv" && selectedPlatform == MetaTraderPlatform.MT4) {
                        Text(
                            text = "Note: Deriv operates exclusively on Deriv MT5 (DMT5) across Deriv (SVG) LLC, Deriv (BVI) Ltd, Deriv (V) Ltd & Deriv (FX) Ltd.",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberGold
                        )
                    }

                    if (selectedBroker.referralUrl.startsWith("https://")) {
                        OutlinedButton(
                            onClick = { onOpenBrokerReferral(selectedBroker) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("mt_register_selected_broker_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Create ${selectedBroker.brokerName} Trading Account via IB Partner Link")
                        }
                    }

                    // Account Mode (DEMO / LIVE)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetaTraderAccountMode.entries.forEach { mode ->
                            val selected = accountModeCode == mode.code
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    accountModeCode = mode.code
                                    syncDefaultServer(selectedBroker.brokerId, selectedPlatform, mode, effectiveEntity)
                                },
                                label = { Text(mode.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldBullDim,
                                    selectedLabelColor = EmeraldBull
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mt_mode_${mode.code.lowercase()}")
                            )
                        }
                    }

                    // 2A. Regulated Broker Entity / Jurisdiction Dropdown
                    ExposedDropdownMenuBox(
                        expanded = entityDropdownExpanded,
                        onExpandedChange = { entityDropdownExpanded = !entityDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = effectiveEntity ?: "All ${selectedBroker.brokerName} Entities (${availableEntities.size})",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Broker Legal Entity / Regulator") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = entityDropdownExpanded)
                            },
                            singleLine = true,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                .fillMaxWidth()
                                .testTag("mt_entity_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = entityDropdownExpanded,
                            onDismissRequest = { entityDropdownExpanded = false },
                            modifier = Modifier.heightIn(max = 280.dp)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = "All ${selectedBroker.brokerName} Entities (${availableEntities.size})",
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Show every tradable server across all jurisdictions",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                },
                                onClick = {
                                    selectedEntityFilter = null
                                    entityDropdownExpanded = false
                                    syncDefaultServer(selectedBroker.brokerId, selectedPlatform, selectedAccountMode, null)
                                }
                            )
                            HorizontalDivider(color = HairlineBorder)
                            availableEntities.forEach { entity ->
                                val countForEntity = BrokerServerPresets.serverOptionsFor(
                                    brokerId = selectedBroker.brokerId,
                                    platform = selectedPlatform,
                                    mode = selectedAccountMode,
                                    entityFilter = entity
                                ).size
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = entity,
                                                fontWeight = if (entity == effectiveEntity) FontWeight.Bold else FontWeight.Normal,
                                                color = if (entity == effectiveEntity) EmeraldBull else TextPrimary
                                            )
                                            Text(
                                                text = "$countForEntity ${selectedAccountMode.code} server(s)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedEntityFilter = entity
                                        entityDropdownExpanded = false
                                        syncDefaultServer(selectedBroker.brokerId, selectedPlatform, selectedAccountMode, entity)
                                    }
                                )
                            }
                        }
                    }

                    // Optional quick search filter when a broker renders many servers (e.g. Exness / XM / IC Markets)
                    if (matchingServerOptions.size > 8) {
                        OutlinedTextField(
                            value = serverFilterQuery,
                            onValueChange = { serverFilterQuery = it },
                            label = { Text("Quick Filter Server # (${matchingServerOptions.size} available)") },
                            placeholder = { Text("e.g. 18, Real24, Trial3, BVI") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mt_server_filter_input")
                        )
                    }

                    // 2B. Complete Tradable Broker Server Dropdown
                    ExposedDropdownMenuBox(
                        expanded = serverDropdownExpanded,
                        onExpandedChange = { serverDropdownExpanded = !serverDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val serverFieldLabel = if (useCustomServerEntry) {
                            "${selectedPlatform.shortLabel} Assigned Server (Custom Mode)"
                        } else {
                            "${selectedPlatform.shortLabel} Assigned Server (${filteredServerOptions.size} servers)"
                        }
                        OutlinedTextField(
                            value = serverNameInput,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(serverFieldLabel) },
                            supportingText = {
                                val metaText = selectedOptionMeta?.let {
                                    "Entity: ${it.entityName} • ${it.accountMode.label}"
                                } ?: "Tap dropdown to choose assigned broker server"
                                Text(metaText, style = MaterialTheme.typography.labelSmall, color = CyanAccent)
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = serverDropdownExpanded)
                            },
                            singleLine = true,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                .fillMaxWidth()
                                .testTag("mt_server_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = serverDropdownExpanded,
                            onDismissRequest = { serverDropdownExpanded = false },
                            modifier = Modifier.heightIn(max = 320.dp)
                        ) {
                            filteredServerOptions.forEach { option ->
                                val isCurrent = !useCustomServerEntry &&
                                    serverNameInput == option.serverName &&
                                    (effectiveEntity == null || effectiveEntity == option.entityName)
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = option.serverName,
                                                fontFamily = JetBrainsMonoFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isCurrent) EmeraldBull else TextPrimary
                                            )
                                            Text(
                                                text = "${option.entityName} • ${option.platform.shortLabel} ${option.accountMode.code}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                    },
                                    onClick = {
                                        useCustomServerEntry = false
                                        serverNameInput = option.serverName
                                        serverDropdownExpanded = false
                                    }
                                )
                            }
                            HorizontalDivider(color = HairlineBorder)
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Other / Enter Custom Server Manually...",
                                        color = AmberGold,
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                onClick = {
                                    useCustomServerEntry = true
                                    serverDropdownExpanded = false
                                }
                            )
                        }
                    }

                    if (useCustomServerEntry) {
                        OutlinedTextField(
                            value = serverNameInput,
                            onValueChange = { serverNameInput = it },
                            label = { Text("Custom ${selectedPlatform.shortLabel} Server Name") },
                            placeholder = { Text("Enter exact server from MetaTrader") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mt_server_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = accountLoginInput,
                            onValueChange = { raw -> accountLoginInput = raw.filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(32) },
                            label = { Text("Account Login ID") },
                            placeholder = { Text("e.g. 40981234") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("mt_login_input")
                        )
                        OutlinedTextField(
                            value = equityInput,
                            onValueChange = { raw -> equityInput = raw.filter { it.isDigit() || it == '.' } },
                            label = { Text("Equity ($ Min 20)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mt_equity_input")
                        )
                    }

                    feedback.errorMessage?.let { err ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = CrimsonBearDim,
                            border = BorderStroke(1.dp, CrimsonBear.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonBear,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    feedback.statusMessage?.let { msg ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = EmeraldBullDim,
                            border = BorderStroke(1.dp, EmeraldBull.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldBull,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val parsedEquity = equityInput.toDoubleOrNull() ?: 0.0
                            onSaveConnection(
                                selectedPlatform,
                                selectedBroker.brokerId,
                                selectedBroker.brokerName,
                                serverNameInput,
                                accountLoginInput,
                                MetaTraderAccountMode.fromCode(accountModeCode),
                                parsedEquity.coerceAtLeast(0.0)
                            )
                        },
                        enabled = !feedback.busy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldBull,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("mt_save_connection_btn")
                    ) {
                        if (feedback.busy) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = ObsidianBg, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Connect ${selectedPlatform.shortLabel} Account",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 3. Connected MetaTrader Accounts List
        item {
            Text(
                text = "Connected MetaTrader Terminals (${mtConnections.size})",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }

        if (mtConnections.isEmpty()) {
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
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Terminal, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(32.dp))
                        Text(
                            text = "No MetaTrader Accounts Linked Yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Select MT5 or MT4 above, enter your Demo or Live Login ID (>= $20 equity), and connect.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        } else {
            items(mtConnections, key = { it.id }) { conn ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mt_conn_card_${conn.id}"),
                    shape = MaterialTheme.shapes.large,
                    color = SlateCard,
                    border = BorderStroke(
                        width = if (conn.activeConnection) 1.4.dp else 1.dp,
                        color = if (conn.activeConnection) EmeraldBull.copy(alpha = 0.7f) else HairlineBorder
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val connBroker = effectiveBrokers.firstOrNull { it.brokerId == conn.brokerId }
                            ?: BrokerPartnerConfig(brokerId = conn.brokerId, brokerName = conn.brokerName)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BrokerLogoBadge(
                                broker = connBroker,
                                size = 36.dp,
                                onLogoClick = if (connBroker.referralUrl.startsWith("https://")) {
                                    { onOpenBrokerReferral(connBroker) }
                                } else {
                                    null
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = AmberGoldDim
                                    ) {
                                        Text(
                                            text = conn.resolvedPlatform.shortLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = AmberGold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = "${conn.brokerName} • ${conn.accountLogin}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                }
                                Text(
                                    text = "${conn.serverName} • ${conn.resolvedMode.label} • $${"%.2f".format(conn.equityUsd)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = TextMuted
                                )
                            }
                            IconButton(
                                onClick = { onDeleteConnection(conn.id) },
                                modifier = Modifier.testTag("mt_delete_${conn.id}")
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete terminal", tint = TextMuted)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (conn.activeConnection) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = MaterialTheme.shapes.small,
                                    color = EmeraldBullDim
                                ) {
                                    Text(
                                        text = "ACTIVE TERMINAL",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldBull,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onSetActiveConnection(conn.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("mt_set_active_${conn.id}")
                                ) {
                                    Text("Set Active")
                                }
                            }
                            OutlinedButton(
                                onClick = { launchMetaTraderApp(conn.resolvedPlatform) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("mt_launch_conn_${conn.id}")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open ${conn.resolvedPlatform.shortLabel}")
                            }
                        }
                    }
                }
            }
        }
    }
}
