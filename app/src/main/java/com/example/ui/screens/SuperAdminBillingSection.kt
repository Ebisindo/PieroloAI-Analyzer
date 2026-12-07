package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.CryptoPaymentCatalog
import com.example.domain.PaymentGatewayConfigDoc
import com.example.domain.PaymentOrderDoc
import com.example.domain.PaymentOrderStatus
import com.example.ui.SaaSActionFeedback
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

@Composable
fun SuperAdminBillingSection(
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
    onRejectOrder: (PaymentOrderDoc, String) -> Unit
) {
    var stripeEnabled by rememberSaveable(gatewayConfig.stripeEnabled) {
        mutableStateOf(gatewayConfig.stripeEnabled)
    }
    var stripePremiumUrl by rememberSaveable(gatewayConfig.stripePremiumUrl) {
        mutableStateOf(gatewayConfig.stripePremiumUrl)
    }
    var stripeGoldUrl by rememberSaveable(gatewayConfig.stripeGoldUrl) {
        mutableStateOf(gatewayConfig.stripeGoldUrl)
    }
    var paystackEnabled by rememberSaveable(gatewayConfig.paystackEnabled) {
        mutableStateOf(gatewayConfig.paystackEnabled)
    }
    var paystackPremiumUrl by rememberSaveable(gatewayConfig.paystackPremiumUrl) {
        mutableStateOf(gatewayConfig.paystackPremiumUrl)
    }
    var paystackGoldUrl by rememberSaveable(gatewayConfig.paystackGoldUrl) {
        mutableStateOf(gatewayConfig.paystackGoldUrl)
    }
    var cryptoEnabled by rememberSaveable(gatewayConfig.cryptoEnabled) {
        mutableStateOf(gatewayConfig.cryptoEnabled)
    }

    LaunchedEffect(gatewayConfig) {
        stripeEnabled = gatewayConfig.stripeEnabled
        stripePremiumUrl = gatewayConfig.stripePremiumUrl
        stripeGoldUrl = gatewayConfig.stripeGoldUrl
        paystackEnabled = gatewayConfig.paystackEnabled
        paystackPremiumUrl = gatewayConfig.paystackPremiumUrl
        paystackGoldUrl = gatewayConfig.paystackGoldUrl
        cryptoEnabled = gatewayConfig.cryptoEnabled
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = SlateCard,
            border = BorderStroke(1.dp, EmeraldBull.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Stripe, Paystack & Crypto Gateway Setup",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }

                Text(
                    text = "Configure HTTPS Stripe (stripe.com) and Paystack (paystack.com / paystack.shop) checkout links. Secret keys stay server-side and are never stored in the app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                GatewayToggleRow(
                    title = "Enable Stripe Checkout",
                    checked = stripeEnabled,
                    onCheckedChange = { stripeEnabled = it },
                    testTag = "admin_stripe_toggle"
                )
                OutlinedTextField(
                    value = stripePremiumUrl,
                    onValueChange = { stripePremiumUrl = it },
                    singleLine = true,
                    label = { Text("Stripe Premium Link ($29/mo)") },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                    modifier = Modifier.fillMaxWidth().testTag("admin_stripe_premium_url")
                )
                OutlinedTextField(
                    value = stripeGoldUrl,
                    onValueChange = { stripeGoldUrl = it },
                    singleLine = true,
                    label = { Text("Stripe Gold Link ($79/mo)") },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                    modifier = Modifier.fillMaxWidth().testTag("admin_stripe_gold_url")
                )

                GatewayToggleRow(
                    title = "Enable Paystack Checkout",
                    checked = paystackEnabled,
                    onCheckedChange = { paystackEnabled = it },
                    testTag = "admin_paystack_toggle"
                )
                OutlinedTextField(
                    value = paystackPremiumUrl,
                    onValueChange = { paystackPremiumUrl = it },
                    singleLine = true,
                    label = { Text("Paystack Premium Link ($29/mo)") },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                    modifier = Modifier.fillMaxWidth().testTag("admin_paystack_premium_url")
                )
                OutlinedTextField(
                    value = paystackGoldUrl,
                    onValueChange = { paystackGoldUrl = it },
                    singleLine = true,
                    label = { Text("Paystack Gold Link ($79/mo)") },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                    modifier = Modifier.fillMaxWidth().testTag("admin_paystack_gold_url")
                )

                GatewayToggleRow(
                    title = "Enable Allowlisted Crypto Wallets",
                    checked = cryptoEnabled,
                    onCheckedChange = { cryptoEnabled = it },
                    testTag = "admin_crypto_toggle"
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateCardElevated, MaterialTheme.shapes.small)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Rule-Locked Receiving Crypto Wallets",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberGold
                    )
                    CryptoPaymentCatalog.allowlistedWallets.forEach { w ->
                        Text(
                            text = "${w.shortLabel}: ${w.address}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = TextSecondary
                        )
                    }
                }

                saasFeedback.errorMessage?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = CrimsonBear)
                }
                saasFeedback.statusMessage?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = EmeraldBull)
                }

                Button(
                    onClick = {
                        onSaveGatewayConfig(
                            stripeEnabled,
                            stripePremiumUrl,
                            stripeGoldUrl,
                            paystackEnabled,
                            paystackPremiumUrl,
                            paystackGoldUrl,
                            cryptoEnabled
                        )
                    },
                    enabled = !saasFeedback.busy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldBull,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("admin_save_gateway_button")
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save SaaS Payment Gateways", fontWeight = FontWeight.Bold)
                }
            }
        }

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
                    Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, tint = AmberGold, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Subscriber Payment Verification Queue",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }

                if (adminOrders.isEmpty()) {
                    Text(
                        text = "No subscriber Stripe, Paystack, or Crypto remittance orders submitted yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                } else {
                    adminOrders.forEach { order ->
                        val status = order.resolvedStatus
                        val statusColor = when (status) {
                            PaymentOrderStatus.VERIFIED_ACTIVE -> EmeraldBull
                            PaymentOrderStatus.PENDING_VERIFICATION -> AmberGold
                            PaymentOrderStatus.CHECKOUT_INITIATED -> CyanAccent
                            PaymentOrderStatus.REJECTED -> CrimsonBear
                        }
                        val isTransferDoneSignal = order.referenceOrTxHash == "TRANSFER_DONE_PENDING_CONFIRMATION"
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SlateCardElevated, MaterialTheme.shapes.medium)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${order.userEmail} • ${order.targetPlan}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (status == PaymentOrderStatus.PENDING_VERIFICATION && order.method == "CRYPTO") {
                                        "Transfer Done • Awaiting Confirm"
                                    } else {
                                        status.label
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${order.resolvedMethod.label} • $${"%.2f".format(order.amountUsd)} USD" +
                                    (order.cryptoNetwork?.let { " • $it" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = CyanAccent
                            )
                            Text(
                                text = if (isTransferDoneSignal) {
                                    "Client Confirmation: Clicked Transfer Done (Verify incoming wallet deposit)"
                                } else {
                                    "Ref / TXID: ${order.referenceOrTxHash}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFamily,
                                color = if (isTransferDoneSignal) AmberGold else TextSecondary
                            )
                            order.walletAddress?.let { addr ->
                                Text(
                                    text = "To Wallet: $addr",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = TextMuted
                                )
                            }
                            if (status == PaymentOrderStatus.PENDING_VERIFICATION || status == PaymentOrderStatus.CHECKOUT_INITIATED) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onApproveOrder(order) },
                                        enabled = !saasFeedback.busy,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldBull,
                                            contentColor = ObsidianBg
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("approve_order_${order.id}")
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Confirm & Approve Tier", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onRejectOrder(order, "Payment could not be verified.") },
                                        enabled = !saasFeedback.busy,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("reject_order_${order.id}")
                                    ) {
                                        Text("Reject", color = CrimsonBear)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GatewayToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SlateCardElevated, MaterialTheme.shapes.small)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
