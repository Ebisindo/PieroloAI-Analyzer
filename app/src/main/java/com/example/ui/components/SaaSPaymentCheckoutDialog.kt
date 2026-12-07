package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.CurrencyBitcoin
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.CryptoPaymentCatalog
import com.example.domain.CryptoWalletOption
import com.example.domain.PaymentGatewayConfigDoc
import com.example.domain.PaymentMethod
import com.example.domain.SaaSPlanCode
import com.example.ui.SaaSActionFeedback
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
fun SaaSPaymentCheckoutDialog(
    targetPlan: SaaSPlanCode,
    gatewayConfig: PaymentGatewayConfigDoc,
    actionFeedback: SaaSActionFeedback,
    initialOrderId: String? = null,
    initialMethod: PaymentMethod? = null,
    onStartGatewayCheckout: (SaaSPlanCode, PaymentMethod) -> Unit,
    onSubmitGatewayReference: (orderId: String, SaaSPlanCode, PaymentMethod, reference: String) -> Unit,
    onSubmitCryptoRemittance: (SaaSPlanCode, CryptoWalletOption, txHash: String) -> Unit,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val availableMethods = remember(gatewayConfig) {
        buildList {
            if (gatewayConfig.stripeEnabled) add(PaymentMethod.STRIPE)
            if (gatewayConfig.paystackEnabled) add(PaymentMethod.PAYSTACK)
            if (gatewayConfig.cryptoEnabled) add(PaymentMethod.CRYPTO)
        }.ifEmpty { listOf(PaymentMethod.CRYPTO) }
    }

    var selectedMethodName by rememberSaveable(targetPlan.code, initialMethod?.code) {
        mutableStateOf((initialMethod ?: availableMethods.first()).code)
    }
    val selectedMethod = PaymentMethod.fromCode(selectedMethodName)

    var selectedWalletId by rememberSaveable {
        mutableStateOf(CryptoPaymentCatalog.allowlistedWallets.first().id)
    }
    val selectedWallet = CryptoPaymentCatalog.allowlistedWallets
        .firstOrNull { it.id == selectedWalletId }
        ?: CryptoPaymentCatalog.allowlistedWallets.first()

    var referenceOrTxHash by rememberSaveable(targetPlan.code, selectedMethodName) {
        mutableStateOf("")
    }
    var copiedWalletId by remember { mutableStateOf<String?>(null) }
    val activeOrderId = actionFeedback.activeCheckoutOrderId ?: initialOrderId

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = SlateCard,
            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Upgrade to ${targetPlan.displayName}",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Subscription Amount: ${targetPlan.priceBadge}",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberGold,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_checkout_dialog_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                Text(
                    text = "Payment Method",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableMethods.forEach { method ->
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = { selectedMethodName = method.code },
                            label = {
                                Text(
                                    text = method.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldBullDim,
                                selectedLabelColor = EmeraldBull
                            ),
                            modifier = Modifier.testTag("checkout_method_${method.code.lowercase()}")
                        )
                    }
                }

                if (selectedMethod == PaymentMethod.STRIPE || selectedMethod == PaymentMethod.PAYSTACK) {
                    val configuredUrl = gatewayConfig.checkoutUrlFor(selectedMethod, targetPlan)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SlateCardElevated, MaterialTheme.shapes.medium)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CreditCard,
                                contentDescription = null,
                                tint = CyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${selectedMethod.label} Hosted Checkout",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                        }

                        Text(
                            text = if (configuredUrl.isNotBlank()) {
                                "Step 1: Open secure ${selectedMethod.label} checkout to remit ${targetPlan.priceBadge}. Step 2: Submit your receipt or payment reference below."
                            } else {
                                "Create a tracked ${selectedMethod.label} order now. Your Super Admin can configure the live ${selectedMethod.label} checkout link in the Governance Console."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        Button(
                            onClick = { onStartGatewayCheckout(targetPlan, selectedMethod) },
                            enabled = !actionFeedback.busy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanAccent,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("start_gateway_checkout_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (configuredUrl.isNotBlank()) {
                                    "Pay ${targetPlan.priceBadge} with ${selectedMethod.label}"
                                } else {
                                    "Create ${selectedMethod.label} Order (${targetPlan.priceBadge})"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (!activeOrderId.isNullOrBlank()) {
                            Text(
                                text = "Active Order ID: #${activeOrderId.take(8)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = JetBrainsMonoFamily,
                                color = EmeraldBull
                            )
                            OutlinedTextField(
                                value = referenceOrTxHash,
                                onValueChange = { referenceOrTxHash = it },
                                singleLine = true,
                                label = { Text("${selectedMethod.label} Receipt / Reference ID") },
                                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("gateway_reference_input")
                            )
                            Button(
                                onClick = {
                                    onSubmitGatewayReference(
                                        activeOrderId,
                                        targetPlan,
                                        selectedMethod,
                                        referenceOrTxHash
                                    )
                                },
                                enabled = !actionFeedback.busy && referenceOrTxHash.trim().length >= 4,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldBull,
                                    contentColor = ObsidianBg
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("submit_gateway_reference_button")
                            ) {
                                Text("Submit ${selectedMethod.label} Reference", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SlateCardElevated, MaterialTheme.shapes.medium)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CurrencyBitcoin,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Cryptocurrency Wallet Remittance",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                        }

                        Text(
                            text = "Select network, transfer exact $${"%.2f".format(targetPlan.monthlyPriceUsd)} USD equivalent to the wallet below, then tap \"Transfer Done\" for isSuperAdmin verification.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CryptoPaymentCatalog.allowlistedWallets.forEach { wallet ->
                                FilterChip(
                                    selected = selectedWallet.id == wallet.id,
                                    onClick = { selectedWalletId = wallet.id },
                                    label = {
                                        Text(wallet.shortLabel, style = MaterialTheme.typography.labelSmall)
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldBullDim,
                                        selectedLabelColor = EmeraldBull
                                    ),
                                    modifier = Modifier.testTag("crypto_wallet_chip_${wallet.id}")
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small,
                            color = ObsidianBg,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${selectedWallet.asset} • ${selectedWallet.network}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyanAccent
                                )
                                Text(
                                    text = selectedWallet.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = TextPrimary
                                )
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(selectedWallet.address))
                                        copiedWalletId = selectedWallet.id
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("copy_crypto_wallet_button")
                                ) {
                                    Icon(
                                        imageVector = if (copiedWalletId == selectedWallet.id) {
                                            Icons.Rounded.CheckCircle
                                        } else {
                                            Icons.Rounded.ContentCopy
                                        },
                                        contentDescription = "Copy wallet address",
                                        tint = if (copiedWalletId == selectedWallet.id) EmeraldBull else CyanAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (copiedWalletId == selectedWallet.id) "Address Copied" else "Copy Wallet Address"
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = referenceOrTxHash,
                            onValueChange = { referenceOrTxHash = it },
                            singleLine = true,
                            label = { Text("Transaction Hash / TXID (Optional)") },
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("crypto_tx_hash_input")
                        )

                        Button(
                            onClick = {
                                onSubmitCryptoRemittance(
                                    targetPlan,
                                    selectedWallet,
                                    referenceOrTxHash
                                )
                            },
                            enabled = !actionFeedback.busy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldBull,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("crypto_transfer_done_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Transfer Done ($${"%.0f".format(targetPlan.monthlyPriceUsd)} ${selectedWallet.asset})",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                actionFeedback.errorMessage?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = CrimsonBear)
                }
                actionFeedback.statusMessage?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = EmeraldBull)
                }
            }
        }
    }
}
