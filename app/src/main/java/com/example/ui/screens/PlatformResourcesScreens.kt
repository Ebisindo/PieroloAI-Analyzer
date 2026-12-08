package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.BrokerGovernanceUiState
import com.example.ui.SaaSActionFeedback
import com.example.ui.SaaSProfileUiState
import com.example.ui.components.BrokerLogoBadge
import com.example.ui.components.ChartPipelineDiagram
import com.example.ui.components.HeroSmcSchematicDiagram
import com.example.ui.components.MtfSequenceFlowDiagram
import com.example.ui.components.PremiumDiscountModelDiagram
import com.example.ui.components.SaaSPaymentCheckoutDialog
import com.example.ui.components.SaaSSubscriptionCard
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.theme.AmberGold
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

@Composable
fun PlatformOverviewScreen(
    brokerState: BrokerGovernanceUiState,
    directoryBrokers: List<BrokerPartnerConfig> = brokerState.directoryBrokers,
    isSuperAdmin: Boolean,
    onOpenAnalyzer: () -> Unit,
    onOpenMethodology: () -> Unit,
    onOpenMetaTrader: (String) -> Unit = {},
    onOpenSuperAdminConsole: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val openUrl: (String) -> Unit = { url ->
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Platform Architecture & Partners",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Institutional Smart Money engine paired with verified Deriv & Forex broker IB directories.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        item {
            HeroSmcSchematicDiagram()
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = SlateCard,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Core Platform Architecture",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "• Vision & Evidence Gate: Validates D1, H4, H1, and M15 charts independently with provenance metadata.\n" +
                            "• Deterministic Math Core: Computes Dealing Range %, Equilibrium, R:R floor (2.00R), and $20.00 minimum equity sizing.\n" +
                            "• Safety Mode: Runs strictly in ANALYSIS_ONLY on mobile; automated execution remains disabled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenAnalyzer,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldBull, contentColor = ObsidianBg),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("platform_open_analyzer_btn")
                        ) {
                            Text("Launch Analyzer", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenMethodology,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("platform_open_methodology_btn")
                        ) {
                            Text("Methodology")
                        }
                    }
                }
            }
        }

        item {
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
                            Icon(Icons.Rounded.Handshake, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(22.dp))
                            Text(
                                text = "Verified Broker IB Directory",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        if (isSuperAdmin) {
                            OutlinedButton(
                                onClick = onOpenSuperAdminConsole,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("platform_open_superadmin_btn")
                            ) {
                                Text("isSuperAdmin", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    Text(
                        text = "Platform minimum Account Equity is $20.00 across Forex, Metals, and Deriv Synthetics.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    directoryBrokers.forEach { broker ->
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
                                    size = 44.dp,
                                    onLogoClick = if (broker.referralUrl.startsWith("https://")) {
                                        { openUrl(broker.referralUrl) }
                                    } else {
                                        null
                                    }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(broker.brokerName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        text = "Entity: ${broker.legalEntity} • ${broker.commissionModel.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanAccent
                                    )
                                }
                                Text(
                                    text = broker.lifecycleState.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (broker.lifecycleState == PartnerLifecycleState.ACTIVE) EmeraldBull else AmberGold
                                )
                            }
                            Text(
                                text = "Platforms: ${broker.platforms.joinToString(" • ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            if (broker.referralUrl.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldBull, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "Tap Broker Logo or IB Link to open account" + (broker.extractedIbCode?.let { " • $it" } ?: ""),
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
                                        onClick = { openUrl(broker.referralUrl) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("platform_broker_open_${broker.brokerId}")
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Open IB")
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenMetaTrader(broker.brokerId) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("platform_broker_mt_${broker.brokerId}")
                                    ) {
                                        Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("MT4/MT5")
                                    }
                                    OutlinedButton(
                                        onClick = { clipboard.setText(AnnotatedString(broker.referralUrl)) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("platform_broker_copy_${broker.brokerId}")
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                                    }
                                }
                            } else {
                                Text(
                                    text = "IB referral link pending broker verification.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MethodologyScreen(
    isSampleAiMode: Boolean,
    livePositionPercent: Double?,
    onOpenAnalyzer: () -> Unit,
    onOpenMarketIntelligence: (IntelligenceModuleTab) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "SMC / ICT Methodology",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Canonical four-timeframe rules, Premium/Discount discipline, and evidence provenance.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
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

        item {
            MtfSequenceFlowDiagram(
                onTimeframeClick = { tf ->
                    when (tf) {
                        "D1" -> onOpenMarketIntelligence(IntelligenceModuleTab.MARKET_BIAS)
                        "H4" -> onOpenMarketIntelligence(IntelligenceModuleTab.PREMIUM_DISCOUNT)
                        "H1" -> onOpenMarketIntelligence(IntelligenceModuleTab.MARKET_STRUCTURE)
                        else -> onOpenMarketIntelligence(IntelligenceModuleTab.PRECISION_ENTRY)
                    }
                }
            )
        }

        item {
            PremiumDiscountModelDiagram(livePositionPercent = livePositionPercent)
        }

        item {
            ChartPipelineDiagram(onStartAnalyze = onOpenAnalyzer)
        }

        item {
            MethodologyRuleCard(
                icon = Icons.Rounded.Layers,
                accent = EmeraldBull,
                title = "Canonical D1 • H4 • H1 • M15 Mechanism",
                body = "D1 sets macro narrative, H4 maps dealing range & Premium/Discount, H1 validates intraday structure transition (never silently optional), and M15 confirms HL/LH/MSS triggers. Optional M5 refines entry precision."
            )
        }

        item {
            MethodologyRuleCard(
                icon = Icons.Rounded.Calculate,
                accent = CyanAccent,
                title = "Independent Risk Manager & ANALYSIS_ONLY",
                body = "AI never submits orders or overrides deterministic risk limits. Minimum Account Equity is $20.00 and minimum lot exposure is audited against your max risk cap."
            )
        }

        item {
            MethodologyRuleCard(
                icon = Icons.Rounded.Gavel,
                accent = AmberGold,
                title = "WAIT, NO TRADE & INSUFFICIENT EVIDENCE",
                body = "Premium alone is never a sell signal and Discount alone is never a buy signal. Missing charts, conflicting H1 transitions, or < 2.00R force NO TRADE or WAIT."
            )
        }

        item {
            MethodologyRuleCard(
                icon = Icons.Rounded.Security,
                accent = EmeraldBull,
                title = "Screenshot Provenance & File Validation",
                body = "Photo Picker images are checked for MIME type, 20 MB ceiling, >= 320x200 resolution, and chart aspect ratio with strict per-timeframe isolation."
            )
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
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AmberGold, modifier = Modifier.size(22.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.disclaimer_title), style = MaterialTheme.typography.titleSmall, color = AmberGold)
                        Text(stringResource(R.string.disclaimer_body), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun PricingScreen(
    saasProfileState: SaaSProfileUiState,
    saasFeedback: SaaSActionFeedback,
    gatewayConfig: PaymentGatewayConfigDoc,
    userOrders: List<PaymentOrderDoc>,
    subscriptionEvents: List<SubscriptionEventDoc>,
    onDowngradeToFree: () -> Unit,
    onStartGatewayCheckout: (SaaSPlanCode, PaymentMethod, (orderId: String, checkoutUrl: String) -> Unit) -> Unit,
    onSubmitGatewayReference: (orderId: String, SaaSPlanCode, PaymentMethod, reference: String, onDone: () -> Unit) -> Unit,
    onSubmitCryptoRemittance: (SaaSPlanCode, CryptoWalletOption, txHash: String, onDone: () -> Unit) -> Unit,
    onClearCheckoutSession: () -> Unit,
    onSeedAdminPlans: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var checkoutTargetPlanCode by rememberSaveable { mutableStateOf<String?>(null) }
    var resumeOrder by remember { mutableStateOf<PaymentOrderDoc?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Subscription Tiers & Billing",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Manage Free, Premium Institutional, or Gold Institutional plans via Stripe, Paystack, or Crypto.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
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
                    if (url.isNotBlank()) {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                    }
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
fun ResourcesScreen(
    onOpenAnalyzer: () -> Unit,
    onOpenRiskLab: () -> Unit,
    onOpenPricing: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Resources, Guide & Support",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Quick onboarding guide, operational FAQ, and direct desk support.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        item {
            MethodologyRuleCard(
                icon = Icons.Rounded.Layers,
                accent = EmeraldBull,
                title = "Quick Start Guide (4 Steps)",
                body = "1) Select Deriv Synthetics (V75, Boom/Crash) or Forex & Metals in Chart Analyzer.\n" +
                    "2) Attach independent D1, H4, H1, and M15 screenshots via Android Photo Picker.\n" +
                    "3) Enter Dealing Range High/Low, Entry/SL/TP, and Account Equity (>= $20.00).\n" +
                    "4) Run 4-Timeframe Analysis to inspect the deterministic gate report & Risk Lab sizing."
            )
        }

        item {
            MethodologyRuleCard(
                icon = Icons.Rounded.HelpOutline,
                accent = CyanAccent,
                title = "Frequently Asked Questions",
                body = "• Why is $20.00 the minimum equity? Platform risk rules block sizing below $20.00 to avoid oversized minimum-lot exposure.\n" +
                    "• Does PieroloAI place live broker trades? No — mobile runs strictly in ANALYSIS_ONLY mode.\n" +
                    "• How do Crypto tier upgrades activate? Select your network wallet in Pricing, complete transfer, tap Transfer Done, and verification grants immediate tier access."
            )
        }

        item {
            MethodologyRuleCard(
                icon = Icons.Rounded.SupportAgent,
                accent = AmberGold,
                title = "Institutional Support & Inquiries",
                body = "For account billing verification, IB onboarding, or technical chart validation assistance, reach support at pierolocorpinternational@gmail.com."
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenAnalyzer,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBull, contentColor = ObsidianBg),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("resources_open_analyzer_btn")
                ) {
                    Text("Analyzer", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenRiskLab,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("resources_open_risk_btn")
                ) {
                    Text("Risk Lab")
                }
                OutlinedButton(
                    onClick = onOpenPricing,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("resources_open_pricing_btn")
                ) {
                    Text("Pricing")
                }
            }
        }
    }
}

@Composable
private fun MethodologyRuleCard(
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
