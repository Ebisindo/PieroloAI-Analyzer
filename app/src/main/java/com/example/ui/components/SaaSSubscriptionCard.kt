package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.PaymentOrderDoc
import com.example.domain.PaymentOrderStatus
import com.example.domain.SaaSPlanCode
import com.example.domain.SubscriptionEventDoc
import com.example.ui.SaaSActionFeedback
import com.example.ui.SaaSProfileUiState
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
fun SaaSSubscriptionCard(
    profileState: SaaSProfileUiState,
    actionFeedback: SaaSActionFeedback,
    subscriptionEvents: List<SubscriptionEventDoc>,
    userOrders: List<PaymentOrderDoc>,
    onUpgradePlanClicked: (SaaSPlanCode) -> Unit,
    onDowngradeToFree: () -> Unit,
    onResumeCheckoutOrder: (PaymentOrderDoc) -> Unit,
    onSeedAdminPlans: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f))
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = AmberGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Account & SaaS Plan",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }

                OutlinedButton(
                    onClick = onSignOut,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Sign Out",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sign Out", style = MaterialTheme.typography.labelMedium)
                }
            }

            when (profileState) {
                is SaaSProfileUiState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = EmeraldBull
                        )
                        Text(
                            text = "Syncing Google account & SaaS entitlements…",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                is SaaSProfileUiState.Error -> {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, CrimsonBear)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CrimsonBear)
                            Text(
                                text = profileState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }

                is SaaSProfileUiState.Ready -> {
                    val profile = profileState.profile
                    val activePlan = profile.resolvedPlan
                    val usedToday = profile.effectiveUsedForDate(profileState.todayUtc)
                    val limit = profile.dailyAuditsLimit.coerceAtLeast(1L)
                    val progress = (usedToday.toFloat() / limit.toFloat()).coerceIn(0f, 1f)
                    val isAdminUser = profileState.verifiedSuperAdmin || profile.isSuperAdmin

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SlateCardElevated, MaterialTheme.shapes.medium)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                tint = CyanAccent,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = profile.displayName.ifBlank { "Google Trader" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = profile.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (activePlan == SaaSPlanCode.GOLD) AmberGold.copy(alpha = 0.2f) else EmeraldBullDim,
                                border = BorderStroke(
                                    1.dp,
                                    if (activePlan == SaaSPlanCode.GOLD) AmberGold else EmeraldBull.copy(alpha = 0.6f)
                                )
                            ) {
                                Text(
                                    text = activePlan.code,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (activePlan == SaaSPlanCode.GOLD) AmberGold else EmeraldBull,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (isAdminUser) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ObsidianBg,
                                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.7f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AdminPanelSettings,
                                            contentDescription = null,
                                            tint = CyanAccent,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "isSuperAdmin",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanAccent
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SlateCardElevated, MaterialTheme.shapes.medium)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Daily Audit Quota (${profileState.todayUtc} UTC)",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            val limitText = if (limit >= 999_999L) "Unlimited" else "$usedToday / $limit used"
                            Text(
                                text = limitText,
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = JetBrainsMonoFamily,
                                color = if (profile.isQuotaExhausted(profileState.todayUtc)) CrimsonBear else EmeraldBull
                            )
                        }
                        if (limit < 999_999L) {
                            LinearProgressIndicator(
                                progress = { progress },
                                color = if (profile.isQuotaExhausted(profileState.todayUtc)) CrimsonBear else EmeraldBull,
                                trackColor = ObsidianBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                            )
                        }
                        Text(
                            text = "Mode: ${profile.accountOperatingMode} • Min Equity Floor: $${"%.2f".format(profile.minEquityUsd)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }

                    actionFeedback.statusMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldBull
                        )
                    }
                    actionFeedback.errorMessage?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonBear
                        )
                    }

                    Text(
                        text = "Subscription Tiers • Pay via Stripe, Paystack, or Crypto Wallet (USDT/USDC):",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    SaaSPlanCode.entries.forEach { plan ->
                        val isCurrent = plan == activePlan
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = if (isCurrent) EmeraldBullDim.copy(alpha = 0.25f) else SlateCardElevated,
                            border = BorderStroke(
                                1.dp,
                                if (isCurrent) EmeraldBull.copy(alpha = 0.65f) else HairlineBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${plan.displayName} • ${plan.priceBadge}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isCurrent) EmeraldBull else TextPrimary
                                        )
                                        Text(
                                            text = plan.tagline,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }

                                    if (isCurrent) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Active plan",
                                                tint = EmeraldBull,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Active",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = EmeraldBull,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    } else if (plan == SaaSPlanCode.FREE) {
                                        if (!isAdminUser) {
                                            OutlinedButton(
                                                onClick = onDowngradeToFree,
                                                enabled = !actionFeedback.busy,
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("select_plan_free")
                                            ) {
                                                Text("Switch", style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                    } else {
                                        Button(
                                            onClick = { onUpgradePlanClicked(plan) },
                                            enabled = !actionFeedback.busy,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (plan == SaaSPlanCode.GOLD) AmberGold else EmeraldBull,
                                                contentColor = ObsidianBg
                                            ),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("select_plan_${plan.code.lowercase()}")
                                        ) {
                                            Text(
                                                text = "Subscribe",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                plan.features.forEach { feature ->
                                    Text(
                                        text = "• $feature",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    if (userOrders.isNotEmpty()) {
                        Text(
                            text = "Recent Payment Orders",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        userOrders.take(4).forEach { order ->
                            val status = order.resolvedStatus
                            val statusColor = when (status) {
                                PaymentOrderStatus.VERIFIED_ACTIVE -> EmeraldBull
                                PaymentOrderStatus.PENDING_VERIFICATION -> AmberGold
                                PaymentOrderStatus.CHECKOUT_INITIATED -> CyanAccent
                                PaymentOrderStatus.REJECTED -> CrimsonBear
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ObsidianBg.copy(alpha = 0.6f), MaterialTheme.shapes.small)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${order.resolvedPlan.displayName} • ${order.resolvedMethod.label} ($${"%.0f".format(order.amountUsd)})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = if (order.referenceOrTxHash == "TRANSFER_DONE_PENDING_CONFIRMATION") {
                                            "Transfer Done — Awaiting Confirmation"
                                        } else {
                                            "Ref: ${order.referenceOrTxHash.take(28)}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = TextMuted
                                    )
                                    if (!order.reviewNote.isNullOrBlank()) {
                                        Text(
                                            text = order.reviewNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = statusColor
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = status.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (status == PaymentOrderStatus.CHECKOUT_INITIATED) {
                                        TextButton(onClick = { onResumeCheckoutOrder(order) }) {
                                            Text("Attach Ref", color = CyanAccent)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isAdminUser) {
                        OutlinedButton(
                            onClick = onSeedAdminPlans,
                            enabled = !actionFeedback.busy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("admin_seed_plans_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = CyanAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Super Admin: Sync Plan Catalog to Firestore")
                        }
                    }

                    if (subscriptionEvents.isNotEmpty()) {
                        Text(
                            text = "Recent SaaS Ledger",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        subscriptionEvents.take(4).forEach { evt ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ObsidianBg.copy(alpha = 0.6f), MaterialTheme.shapes.small)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "${evt.eventType} (${evt.fromPlan} -> ${evt.toPlan})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanAccent
                                )
                                Text(
                                    text = evt.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
