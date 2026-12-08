package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.IbCommissionModel
import com.example.domain.PartnerLifecycleState
import com.example.domain.PaymentGatewayConfigDoc
import com.example.domain.PaymentOrderDoc
import com.example.domain.SuperAdminAuditEntry
import com.example.ui.AddSpecialBrokerDraft
import com.example.ui.BrokerEditorDraft
import com.example.ui.BrokerGovernanceUiState
import com.example.ui.SaaSActionFeedback
import com.example.ui.components.BrokerLogoBadge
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SuperAdminDashboardContent(
    brokerState: BrokerGovernanceUiState,
    gatewayConfig: PaymentGatewayConfigDoc,
    adminOrders: List<PaymentOrderDoc>,
    saasFeedback: SaaSActionFeedback,
    onSaveGatewayConfig: (
        stripeEnabled: Boolean,
        stripePremiumUrl: String,
        stripeGoldUrl: String,
        paystackEnabled: Boolean,
        paystackPremiumUrl: String,
        paystackGoldUrl: String,
        cryptoEnabled: Boolean
    ) -> Unit,
    onApproveOrder: (PaymentOrderDoc) -> Unit,
    onRejectOrder: (PaymentOrderDoc, String) -> Unit,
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
    onOpenUrl: (String) -> Unit,
    onCopyUrl: (String) -> Unit
) {
    val auth = brokerState.authState
    val isServerAdmin = auth.isServerVerifiedSuperAdmin
    val unlocked = auth.isLocalSandboxUnlocked || isServerAdmin
    val selected = brokerState.selectedBroker
    val activeCount = brokerState.brokers.count {
        it.lifecycleState == PartnerLifecycleState.ACTIVE || it.lifecycleState == PartnerLifecycleState.APPROVED
    }
    val draftCount = brokerState.brokers.count {
        it.lifecycleState == PartnerLifecycleState.DRAFT || it.lifecycleState == PartnerLifecycleState.UNDER_REVIEW
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Platform Security Boundary & Overview KPIs
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = SlateCard,
            border = BorderStroke(1.dp, if (unlocked) AmberGold.copy(alpha = 0.6f) else CyanAccent.copy(alpha = 0.45f))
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = if (unlocked) AmberGold else CyanAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "isSuperAdmin Control Plane",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SlateCardElevated,
                        border = BorderStroke(
                            1.dp,
                            when {
                                isServerAdmin -> EmeraldBull
                                unlocked -> AmberGold
                                else -> CrimsonBear
                            }
                        )
                    ) {
                        Text(
                            text = when {
                                isServerAdmin -> "SERVER SUPER ADMIN"
                                unlocked -> "LOCAL SANDBOX"
                                else -> "LOCKED"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                isServerAdmin -> EmeraldBull
                                unlocked -> AmberGold
                                else -> CrimsonBear
                            },
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateCardElevated, MaterialTheme.shapes.small)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isServerAdmin) {
                            "Server Claim isSuperAdmin: TRUE (Gold Institutional Auto-Granted)"
                        } else {
                            "Server Claim isSuperAdmin: FALSE (Client Preview Only)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFamily,
                        color = if (isServerAdmin) EmeraldBull else CrimsonBear
                    )
                    Text(
                        text = "Active Boundary: ${auth.roleBoundary.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyanAccent
                    )
                    Text(
                        text = "Non-Bypassable Policy: ANALYSIS_ONLY Locked • Min Account Equity $20.00",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldBull
                    )
                    Text(
                        text = auth.serverAuthRequirementNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }

                // KPI Summary Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateCardElevated, MaterialTheme.shapes.medium)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AdminKpiCell("Brokers", brokerState.brokers.size.toString(), CyanAccent)
                    AdminKpiCell("Approved/Active", activeCount.toString(), EmeraldBull)
                    AdminKpiCell("Draft/Review", draftCount.toString(), AmberGold)
                    AdminKpiCell("Audits", brokerState.auditTrail.size.toString(), TextPrimary)
                }

                if (!unlocked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = brokerState.sandboxConfirmationChecked,
                            onCheckedChange = onSandboxConfirmationChange,
                            modifier = Modifier.testTag("superadmin_ack_checkbox")
                        )
                        Text(
                            text = "Acknowledge: Local preview only. Server IAM + MFA is required for live platform broker publication.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onUnlockSandbox,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberGold,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("unlock_superadmin_button")
                        ) {
                            Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Unlock Admin Preview")
                        }
                        OutlinedButton(
                            onClick = onAttemptSelfPromotion,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("test_self_promotion_guard_button")
                        ) {
                            Icon(Icons.Rounded.GppBad, contentDescription = null, modifier = Modifier.size(16.dp), tint = CrimsonBear)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Test Escalation", color = CrimsonBear)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isServerAdmin) {
                            OutlinedButton(
                                onClick = onLockSession,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("lock_superadmin_button")
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp), tint = CrimsonBear)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Lock & Revoke Session", color = CrimsonBear)
                            }
                        }
                        OutlinedButton(
                            onClick = { onToggleAddBrokerForm(!brokerState.showAddBrokerForm) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("toggle_add_broker_button")
                        ) {
                            Icon(Icons.Rounded.AddBusiness, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldBull)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (brokerState.showAddBrokerForm) "Close Form" else "Add Special Broker", color = EmeraldBull)
                        }
                    }
                }

                brokerState.validationError?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = CrimsonBear)
                }
                brokerState.statusMessage?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = EmeraldBull)
                }
            }
        }

        // 2. Register New Special Broker Form (when unlocked & toggled)
        AnimatedVisibility(visible = unlocked && brokerState.showAddBrokerForm) {
            AddSpecialBrokerCard(
                draft = brokerState.addBrokerDraft,
                onUpdateDraft = onUpdateAddBrokerDraft,
                onSubmit = onRegisterSpecialBroker
            )
        }

        // 2B. Server-Verified SaaS Billing, Stripe/Paystack Gateways & Subscriber Verification Queue
        if (isServerAdmin) {
            SuperAdminBillingSection(
                gatewayConfig = gatewayConfig,
                adminOrders = adminOrders,
                saasFeedback = saasFeedback,
                onSaveGatewayConfig = onSaveGatewayConfig,
                onApproveOrder = onApproveOrder,
                onRejectOrder = onRejectOrder
            )
        }

        // 3. Special Broker Registry Selector & IB Configuration Editor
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
                    text = "Special Broker IB Registry",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Select a broker (Deriv, Exness, XM, IC Markets, or custom partner) to govern IB links, allowlisted domains, commission models, and lifecycle state.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    brokerState.brokers.forEach { broker ->
                        val isSelected = broker.brokerId == selected?.brokerId
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectBroker(broker.brokerId) },
                            leadingIcon = {
                                BrokerLogoBadge(broker = broker, size = 22.dp)
                            },
                            label = {
                                Text(
                                    text = "${broker.brokerName} • ${broker.lifecycleState.name}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldBullDim,
                                selectedLabelColor = EmeraldBull
                            ),
                            modifier = Modifier.testTag("superadmin_broker_chip_${broker.brokerId}")
                        )
                    }
                }

                if (selected != null) {
                    val editor = brokerState.editor

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SlateCardElevated, MaterialTheme.shapes.medium)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BrokerLogoBadge(
                            broker = selected,
                            size = 42.dp,
                            onLogoClick = if (selected.referralUrl.startsWith("https://")) {
                                { onOpenUrl(selected.referralUrl) }
                            } else {
                                null
                            }
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${selected.brokerName} (${selected.brokerId})",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyanAccent
                            )
                            Text(
                                text = "Lifecycle: ${selected.lifecycleState.label} • Min Equity: $${"%.2f".format(selected.minPlatformEquityUsd)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        if (selected.isCustomBroker && unlocked) {
                            TextButton(
                                onClick = onRemoveCustomBroker,
                                modifier = Modifier.testTag("remove_custom_broker_button")
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete custom broker", tint = CrimsonBear, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Remove", color = CrimsonBear)
                            }
                        }
                    }

                    // Lifecycle Transition Chips
                    Text(
                        text = "Lifecycle Governance Transitions",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            PartnerLifecycleState.DRAFT,
                            PartnerLifecycleState.UNDER_REVIEW,
                            PartnerLifecycleState.APPROVED,
                            PartnerLifecycleState.ACTIVE,
                            PartnerLifecycleState.SUSPENDED,
                            PartnerLifecycleState.ARCHIVED
                        ).forEach { targetState ->
                            FilterChip(
                                selected = selected.lifecycleState == targetState,
                                enabled = unlocked,
                                onClick = { onTransitionLifecycle(targetState) },
                                label = { Text(targetState.name, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SlateCardElevated,
                                    selectedLabelColor = AmberGold
                                ),
                                modifier = Modifier.testTag("lifecycle_chip_${targetState.name.lowercase()}")
                            )
                        }
                    }

                    // Broker / IB Config Fields
                    AdminField(
                        label = "Broker-Issued IB Referral Link (HTTPS Allowlisted)",
                        value = editor.referralUrlInput,
                        onValueChange = { v -> onUpdateEditor { it.copy(referralUrlInput = v) } },
                        enabled = unlocked,
                        mono = true,
                        testTag = "superadmin_referral_input"
                    )

                    if (selected.referralUrl.isNotBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenUrl(selected.referralUrl) },
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open Allowlisted Link")
                            }
                            OutlinedButton(
                                onClick = { onCopyUrl(selected.referralUrl) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminField(
                            label = "IB Partner ID / Token",
                            value = editor.ibPartnerIdInput,
                            onValueChange = { v -> onUpdateEditor { it.copy(ibPartnerIdInput = v) } },
                            enabled = unlocked,
                            mono = true,
                            testTag = "superadmin_ib_id_input",
                            modifier = Modifier.weight(1f)
                        )
                        AdminField(
                            label = "Official Website (HTTPS)",
                            value = editor.officialWebsiteInput,
                            onValueChange = { v -> onUpdateEditor { it.copy(officialWebsiteInput = v) } },
                            enabled = unlocked,
                            mono = true,
                            testTag = "superadmin_website_input",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "IB Commission Model",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IbCommissionModel.entries.forEach { model ->
                            FilterChip(
                                selected = editor.commissionModel == model,
                                enabled = unlocked,
                                onClick = { onUpdateEditor { it.copy(commissionModel = model) } },
                                label = { Text(model.label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldBullDim,
                                    selectedLabelColor = EmeraldBull
                                ),
                                modifier = Modifier.testTag("commission_chip_${model.name.lowercase()}")
                            )
                        }
                    }

                    AdminField(
                        label = "Allowlisted Referral Domains (comma-separated)",
                        value = editor.allowedHostsCsvInput,
                        onValueChange = { v -> onUpdateEditor { it.copy(allowedHostsCsvInput = v) } },
                        enabled = unlocked,
                        mono = true,
                        testTag = "superadmin_allowed_hosts_input"
                    )

                    AdminField(
                        label = "Verification Evidence / Agreement Reference",
                        value = editor.verificationEvidenceInput,
                        onValueChange = { v -> onUpdateEditor { it.copy(verificationEvidenceInput = v) } },
                        enabled = unlocked,
                        testTag = "superadmin_evidence_input"
                    )

                    AdminField(
                        label = "Legal Entity",
                        value = editor.legalEntityInput,
                        onValueChange = { v -> onUpdateEditor { it.copy(legalEntityInput = v) } },
                        enabled = unlocked,
                        testTag = "superadmin_legal_entity_input"
                    )

                    AdminField(
                        label = "Regulatory & Affiliate Disclosure",
                        value = editor.legalDisclosureInput,
                        onValueChange = { v -> onUpdateEditor { it.copy(legalDisclosureInput = v) } },
                        enabled = unlocked,
                        singleLine = false,
                        testTag = "superadmin_disclosure_input"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminField(
                            label = "Supported Platforms",
                            value = editor.platformsCsvInput,
                            onValueChange = { v -> onUpdateEditor { it.copy(platformsCsvInput = v) } },
                            enabled = unlocked,
                            testTag = "superadmin_platforms_input",
                            modifier = Modifier.weight(1f)
                        )
                        AdminField(
                            label = "Account Types",
                            value = editor.accountTypesCsvInput,
                            onValueChange = { v -> onUpdateEditor { it.copy(accountTypesCsvInput = v) } },
                            enabled = unlocked,
                            testTag = "superadmin_accounts_input",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    AdminField(
                        label = "Supported Jurisdictions",
                        value = editor.jurisdictionsCsvInput,
                        onValueChange = { v -> onUpdateEditor { it.copy(jurisdictionsCsvInput = v) } },
                        enabled = unlocked,
                        testTag = "superadmin_jurisdictions_input"
                    )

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
                                text = "Show in Client Broker Directory",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "Controls read-only client directory visibility (Suspended/Archived brokers are automatically hidden).",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Switch(
                            checked = editor.isPublishedInDirectory,
                            enabled = unlocked,
                            onCheckedChange = { checked ->
                                onUpdateEditor { it.copy(isPublishedInDirectory = checked) }
                            },
                            modifier = Modifier.testTag("superadmin_publish_switch")
                        )
                    }

                    Button(
                        onClick = onSaveBrokerConfig,
                        enabled = unlocked,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldBull,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("superadmin_save_broker_button")
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (unlocked) "Validate & Save ${selected.brokerName} IB Config" else "Unlock Admin Preview Above to Edit",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 4. Platform Super Admin Audit Trail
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = EmeraldBull, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Super Admin Governance Audit Trail",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                if (brokerState.auditTrail.isEmpty()) {
                    Text(
                        text = "No privileged governance events logged yet. Unlock Admin Preview or test the Tenant Self-Promotion guard to inspect audit entries.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                } else {
                    brokerState.auditTrail.take(15).forEach { entry ->
                        AuditTrailRow(entry)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddSpecialBrokerCard(
    draft: AddSpecialBrokerDraft,
    onUpdateDraft: ((AddSpecialBrokerDraft) -> AddSpecialBrokerDraft) -> Unit,
    onSubmit: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, EmeraldBull.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Register New Special Broker",
                style = MaterialTheme.typography.titleMedium,
                color = EmeraldBull
            )
            AdminField(
                label = "Broker Name (e.g. Octa, Pepperstone, HFM)",
                value = draft.brokerName,
                onValueChange = { v -> onUpdateDraft { it.copy(brokerName = v) } },
                testTag = "add_broker_name_input"
            )
            AdminField(
                label = "Legal Entity",
                value = draft.legalEntity,
                onValueChange = { v -> onUpdateDraft { it.copy(legalEntity = v) } },
                testTag = "add_broker_entity_input"
            )
            AdminField(
                label = "Official Website (https://...)",
                value = draft.officialWebsite,
                onValueChange = { v -> onUpdateDraft { it.copy(officialWebsite = v) } },
                mono = true,
                testTag = "add_broker_website_input"
            )
            AdminField(
                label = "Allowlisted Referral Domains (comma-separated)",
                value = draft.allowedHostsCsv,
                onValueChange = { v -> onUpdateDraft { it.copy(allowedHostsCsv = v) } },
                mono = true,
                testTag = "add_broker_hosts_input"
            )
            AdminField(
                label = "Platforms (comma-separated)",
                value = draft.platformsCsv,
                onValueChange = { v -> onUpdateDraft { it.copy(platformsCsv = v) } },
                testTag = "add_broker_platforms_input"
            )
            AdminField(
                label = "Markets (comma-separated)",
                value = draft.marketsCsv,
                onValueChange = { v -> onUpdateDraft { it.copy(marketsCsv = v) } },
                testTag = "add_broker_markets_input"
            )
            AdminField(
                label = "Regulatory / Legal Disclosure",
                value = draft.legalDisclosure,
                onValueChange = { v -> onUpdateDraft { it.copy(legalDisclosure = v) } },
                singleLine = false,
                testTag = "add_broker_disclosure_input"
            )
            Button(
                onClick = onSubmit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldBull,
                    contentColor = ObsidianBg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("submit_add_broker_button")
            ) {
                Text("Register Special Broker (DRAFT)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AdminField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean = true,
    mono: Boolean = false,
    singleLine: Boolean = true,
    testTag: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = singleLine,
        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
        textStyle = if (mono) {
            MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily)
        } else {
            MaterialTheme.typography.bodySmall
        },
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
private fun AdminKpiCell(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontFamily = JetBrainsMonoFamily,
            color = color
        )
    }
}

@Composable
private fun AuditTrailRow(entry: SuperAdminAuditEntry) {
    val formatter = remember { SimpleDateFormat("MMM dd HH:mm:ss", Locale.getDefault()) }
    val outcomeColor = when {
        "DENIED" in entry.outcome || "BLOCKED" in entry.outcome || "REVOKED" in entry.outcome -> CrimsonBear
        "SAVED" in entry.outcome || "UPDATED" in entry.outcome || "CREATED" in entry.outcome -> EmeraldBull
        else -> AmberGold
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SlateCardElevated, MaterialTheme.shapes.small)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${entry.action} [${entry.brokerId}]",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = JetBrainsMonoFamily,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = entry.outcome,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFamily,
                color = outcomeColor
            )
        }
        Text(
            text = entry.detail,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Text(
            text = "${formatter.format(Date(entry.timestampMillis))} • ${entry.actorLabel}",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }
}
