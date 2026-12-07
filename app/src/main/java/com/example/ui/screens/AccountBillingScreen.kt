package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.domain.CryptoWalletOption
import com.example.domain.PaymentGatewayConfigDoc
import com.example.domain.PaymentMethod
import com.example.domain.PaymentOrderDoc
import com.example.domain.SaaSPlanCode
import com.example.domain.SubscriptionEventDoc
import com.example.ui.SaaSActionFeedback
import com.example.ui.SaaSProfileUiState
import com.example.ui.components.SaaSPaymentCheckoutDialog
import com.example.ui.components.SaaSSubscriptionCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun AccountBillingScreen(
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Plans & Billing",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Manage daily quota, upgrade via Stripe, Paystack or Crypto Transfer Done, and inspect orders.",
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
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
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
