package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.domain.PartnerLifecycleState
import com.example.domain.PaymentGatewayConfigDoc
import com.example.domain.PaymentOrderDoc
import com.example.ui.AddSpecialBrokerDraft
import com.example.ui.BrokerEditorDraft
import com.example.ui.BrokerGovernanceUiState
import com.example.ui.SaaSActionFeedback

@Composable
fun SuperAdminScreen(
    brokerState: BrokerGovernanceUiState,
    gatewayConfig: PaymentGatewayConfigDoc,
    adminOrders: List<PaymentOrderDoc>,
    saasFeedback: SaaSActionFeedback,
    onSaveGatewayConfig: (Boolean, String, String, Boolean, String, String, Boolean) -> Unit,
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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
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
                onOpenUrl = { url ->
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                },
                onCopyUrl = { url ->
                    clipboard.setText(AnnotatedString(url))
                }
            )
        }
    }
}
