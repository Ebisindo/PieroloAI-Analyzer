package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.BrokerPartnerConfig
import com.example.domain.CryptoWalletOption
import com.example.domain.PartnerLifecycleState
import com.example.domain.PaymentGatewayConfigDoc
import com.example.domain.PaymentMethod
import com.example.domain.PaymentOrderDoc
import com.example.domain.SaaSPlanCode
import com.example.domain.SubscriptionEventDoc
import com.example.ui.AddSpecialBrokerDraft
import com.example.ui.BrokerEditorDraft
import com.example.ui.BrokerGovernanceUiState
import com.example.ui.SaaSActionFeedback
import com.example.ui.SaaSProfileUiState
import com.example.ui.components.BrokerLogoBadge
import com.example.ui.components.SaaSPaymentCheckoutDialog
import com.example.ui.components.SaaSSubscriptionCard
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.theme.AmberGold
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

private enum class GovernanceSubTab(val label: String) {
    DIRECTORY_AND_RULES("Directory & Rules"),
    SUPER_ADMIN_CONSOLE("isSuperAdmin Console")
}

@Composable
fun RulesScreen(
    isSampleAiMode: Boolean,
    brokerState: BrokerGovernanceUiState,
    directoryBrokers: List<BrokerPartnerConfig> = brokerState.directoryBrokers,
    saasProfileState: SaaSProfileUiState,
    saasFeedback: SaaSActionFeedback,
    gatewayConfig: PaymentGatewayConfigDoc,
    userOrders: List<PaymentOrderDoc>,
    adminOrders: List<PaymentOrderDoc>,
    subscriptionEvents: List<SubscriptionEventDoc>,
    onDowngradeToFree: () -> Unit,
    onStartGatewayCheckout: (SaaSPlanCode, PaymentMethod, (orderId: String, checkoutUrl: String) -> Unit) -> Unit,
    onSubmitGatewayReference: (orderId: String, SaaSPlanCode, PaymentMethod, reference: String, onDone: () -> Unit) -> Unit,
    onSubmitCryptoRemittance: (SaaSPlanCode, CryptoWalletOption, txHash: String, onDone: () -> Unit) -> Unit,
    onSaveGatewayConfig: (Boolean, String, String, Boolean, String, String, Boolean) -> Unit,
    onApproveOrder: (PaymentOrderDoc) -> Unit,
    onRejectOrder: (PaymentOrderDoc, String) -> Unit,
    onClearCheckoutSession: () -> Unit,
    onSeedAdminPlans: () -> Unit,
    onSignOut: () -> Unit,
    onSandboxConfirmationChange: (Boolean) -> Unit,
    onUnlockSandbox: () -> Unit,
    onLockSession: () -> Unit,
    onAttemptSelfPromotion: () -> Unit,
    onSelectBroker: (String) -> Unit,
    onUpdateEditor: ((BrokerEditorDraft) -> BrokerEditorDraft) -> Unit,
    onSaveBrokerConfig: () -> Unit,
    onTransitionLifecycle: (PartnerLifecycleState) -> Unit,
    onToggleAddBrokerForm: (Boolean) -> Unit,
    onUpdateAddBrokerDraft: ((AddSpecialBrokerDraft) -> AddSpecialBrokerDraft) -> Unit,
    onRegisterSpecialBroker: () -> Unit,
    onRemoveCustomBroker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val isSuperAdmin = (saasProfileState as? SaaSProfileUiState.Ready)?.let {
        it.verifiedSuperAdmin || it.profile.isSuperAdmin
    } == true

    var activeTab by rememberSaveable { mutableStateOf(GovernanceSubTab.DIRECTORY_AND_RULES) }
    var checkoutTargetPlanCode by rememberSaveable { mutableStateOf<String?>(null) }
    var resumeOrder by androidx.compose.runtime.remember { mutableStateOf<PaymentOrderDoc?>(null) }

    androidx.compose.runtime.LaunchedEffect(isSuperAdmin) {
        if (!isSuperAdmin && activeTab == GovernanceSubTab.SUPER_ADMIN_CONSOLE) {
            activeTab = GovernanceSubTab.DIRECTORY_AND_RULES
        }
    }

    val openUrl: (String) -> Unit = { url ->
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }
    val copyUrl: (String) -> Unit = { url ->
        clipboardManager.setText(AnnotatedString(url))
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_pierolo_foreground),
                    contentDescription = "PieroloAI Standalone Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(44.dp)
                )
                Column {
                    Text(
                        text = if (isSuperAdmin) "Governance & isSuperAdmin Hub" else "Governance & Broker Directory",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Special Brokers (Deriv, Exness, XM, IC Markets), IB links & 4-TF rules",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        if (isSuperAdmin) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GovernanceSubTab.entries.forEach { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldBullDim,
                                selectedLabelColor = EmeraldBull
                            ),
                            modifier = Modifier.testTag("governance_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (isSampleAiMode) {
            item {
                SampleAiNoticeBanner(
                    title = stringResource(R.string.firebase_notice_title),
                    body = stringResource(R.string.firebase_notice_body)
                )
            }
        }

        if (isSuperAdmin && activeTab == GovernanceSubTab.SUPER_ADMIN_CONSOLE) {
            item {
                SuperAdminDashboardContent(
                    brokerState = brokerState,
                    gatewayConfig = gatewayConfig,
                    adminOrders = adminOrders,
                    saasFeedback = saasFeedback,
                    onSaveGatewayConfig = onSaveGatewayConfig,
                    onApproveOrder = onApproveOrder,
                    onRejectOrder = onRejectOrder,
                    onSandboxConfirmationChange = onSandboxConfirmationChange,
                    onUnlockSandbox = onUnlockSandbox,
                    onLockSession = onLockSession,
                    onAttemptSelfPromotion = onAttemptSelfPromotion,
                    onSelectBroker = onSelectBroker,
                    onUpdateEditor = onUpdateEditor,
                    onSaveBrokerConfig = onSaveBrokerConfig,
                    onTransitionLifecycle = onTransitionLifecycle,
                    onToggleAddBrokerForm = onToggleAddBrokerForm,
                    onUpdateAddBrokerDraft = onUpdateAddBrokerDraft,
                    onRegisterSpecialBroker = onRegisterSpecialBroker,
                    onRemoveCustomBroker = onRemoveCustomBroker,
                    onOpenUrl = openUrl,
                    onCopyUrl = copyUrl
                )
            }
        } else {
            item {
                ClientBrokerDirectoryCard(
                    brokers = directoryBrokers,
                    showSuperAdminButton = isSuperAdmin,
                    onOpenAdminTab = { activeTab = GovernanceSubTab.SUPER_ADMIN_CONSOLE },
                    onOpenUrl = openUrl,
                    onCopyUrl = copyUrl
                )
            }

            item {
                PrincipleCard(
                    icon = Icons.Rounded.Layers,
                    accent = EmeraldBull,
                    title = "Canonical D1 • H4 • H1 • M15 Mechanism",
                    body = "D1 establishes macro narrative, H4 maps dealing range & Premium/Discount, H1 tracks intraday structure transition (never silently optional), and M15 confirms execution via HL/LH/MSS. Optional M5 adds precision refinement."
                )
            }

            item {
                PrincipleCard(
                    icon = Icons.Rounded.Calculate,
                    accent = CyanAccent,
                    title = "Independent Risk Manager & ANALYSIS_ONLY",
                    body = "AI never submits orders or bypasses deterministic risk controls. Minimum Account Equity is $20.00, and broker minimum-lot exposure is audited against your max risk cap. New accounts default strictly to ANALYSIS_ONLY; DEMO_AUTOMATION and LIVE_AUTOMATION require separate broker verification, authorization, and Risk Manager approval."
                )
            }

            item {
                PrincipleCard(
                    icon = Icons.Rounded.Gavel,
                    accent = AmberGold,
                    title = "WAIT, NO TRADE & INSUFFICIENT EVIDENCE",
                    body = "Premium alone is not a sell signal and Discount alone is not a buy signal. Missing screenshots, unaligned H1 transition, or sub-2.00R geometry force INSUFFICIENT EVIDENCE, NO TRADE, or WAIT."
                )
            }

            item {
                PrincipleCard(
                    icon = Icons.Rounded.Security,
                    accent = EmeraldBull,
                    title = "Untrusted Screenshot & Provenance Validation",
                    body = "Screenshots picked via Android Photo Picker are validated for MIME type, 20 MB ceiling, minimum 320×200 resolution, and chart aspect ratio. Each timeframe maintains independent provenance without cross-timeframe copying."
                )
            }

            item {
                SaaSSubscriptionCard(
                    profileState = saasProfileState,
                    actionFeedback = saasFeedback,
                    subscriptionEvents = subscriptionEvents,
                    userOrders = userOrders,
                    onUpgradePlanClicked = { plan ->
                        resumeOrder = null
                        checkoutTargetPlanCode = plan.code
                    },
                    onDowngradeToFree = onDowngradeToFree,
                    onResumeCheckoutOrder = { order ->
                        resumeOrder = order
                        checkoutTargetPlanCode = order.resolvedPlan.code
                    },
                    onSeedAdminPlans = onSeedAdminPlans,
                    onSignOut = onSignOut
                )
            }

            if (isSuperAdmin) {
                item {
                    PrincipleCard(
                        icon = Icons.Rounded.AdminPanelSettings,
                        accent = CyanAccent,
                        title = "Server-Side Broker, IB & isSuperAdmin Governance",
                        body = "Platform-wide broker directory publication, IB attribution webhooks, partner secrets, and isSuperAdmin privileges are strictly restricted to designated verified Super Admins."
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = SlateCard,
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.disclaimer_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = AmberGold
                            )
                            Text(
                                text = stringResource(R.string.disclaimer_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }

    val dialogPlan = checkoutTargetPlanCode?.let { SaaSPlanCode.fromCode(it) }
    if (dialogPlan != null && dialogPlan != SaaSPlanCode.FREE) {
        SaaSPaymentCheckoutDialog(
            targetPlan = dialogPlan,
            gatewayConfig = gatewayConfig,
            actionFeedback = saasFeedback,
            initialOrderId = resumeOrder?.id,
            initialMethod = resumeOrder?.resolvedMethod,
            onStartGatewayCheckout = { plan, method ->
                onStartGatewayCheckout(plan, method) { _, url ->
                    if (url.isNotBlank()) openUrl(url)
                }
            },
            onSubmitGatewayReference = { orderId, plan, method, ref ->
                onSubmitGatewayReference(orderId, plan, method, ref) {
                    resumeOrder = null
                    checkoutTargetPlanCode = null
                }
            },
            onSubmitCryptoRemittance = { plan, wallet, txHash ->
                onSubmitCryptoRemittance(plan, wallet, txHash) {
                    resumeOrder = null
                    checkoutTargetPlanCode = null
                }
            },
            onDismiss = {
                onClearCheckoutSession()
                resumeOrder = null
                checkoutTargetPlanCode = null
            }
        )
    }
}

@Composable
private fun ClientBrokerDirectoryCard(
    brokers: List<BrokerPartnerConfig>,
    showSuperAdminButton: Boolean,
    onOpenAdminTab: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onCopyUrl: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f))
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Handshake,
                        contentDescription = null,
                        tint = CyanAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Platform Broker Directory",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                if (showSuperAdminButton) {
                    OutlinedButton(
                        onClick = onOpenAdminTab,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_superadmin_tab_button")
                    ) {
                        Text("isSuperAdmin", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Text(
                text = if (showSuperAdminButton) {
                    "Read-only client directory governed via isSuperAdmin. Platform minimum Account Equity is $20.00."
                } else {
                    "Verified Broker IB partner directory. Platform minimum Account Equity is $20.00."
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            brokers.forEach { broker ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateCardElevated, MaterialTheme.shapes.medium)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BrokerLogoBadge(
                            broker = broker,
                            size = 40.dp,
                            onLogoClick = if (broker.referralUrl.startsWith("https://")) {
                                { onOpenUrl(broker.referralUrl) }
                            } else {
                                null
                            }
                        )
                        Text(
                            text = broker.brokerName,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = broker.lifecycleState.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (broker.lifecycleState == PartnerLifecycleState.ACTIVE) EmeraldBull else AmberGold
                        )
                    }
                    Text(
                        text = "Entity: ${broker.legalEntity} • Commission: ${broker.commissionModel.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent
                    )
                    Text(
                        text = "Platforms: ${broker.platforms.joinToString(" • ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = broker.legalDisclosure,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    if (broker.referralUrl.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Allowlisted",
                                tint = EmeraldBull,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Allowlisted IB Link" + (broker.extractedIbCode?.let { " • Code: $it" } ?: ""),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFamily,
                                color = EmeraldBull
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenUrl(broker.referralUrl) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("directory_open_${broker.brokerId}")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open IB Link")
                            }
                            OutlinedButton(
                                onClick = { onCopyUrl(broker.referralUrl) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("directory_copy_${broker.brokerId}")
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy")
                            }
                        }
                    } else {
                        Text(
                            text = if (showSuperAdminButton) {
                                "No IB referral link published yet — configure in isSuperAdmin Console."
                            } else {
                                "IB referral link pending broker verification."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberGold
                        )
                    }
                }
            }

            Text(
                text = "Affiliate Disclosure: Referral clicks never guarantee confirmed registrations or financial outcomes.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun PrincipleCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    body: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}
