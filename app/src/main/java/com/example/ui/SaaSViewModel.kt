package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.SaaSRepository
import com.example.domain.AnalysisReport
import com.example.domain.CloudAnalysisSummaryDoc
import com.example.domain.CryptoWalletOption
import com.example.domain.PaymentGatewayConfigDoc
import com.example.domain.PaymentMethod
import com.example.domain.PaymentOrderDoc
import com.example.domain.SaaSPlanCode
import com.example.domain.SubscriptionEventDoc
import com.example.domain.UserSaaSProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SaaSProfileUiState {
    data object Loading : SaaSProfileUiState
    data class Ready(
        val profile: UserSaaSProfile,
        val todayUtc: String,
        val verifiedSuperAdmin: Boolean
    ) : SaaSProfileUiState
    data class Error(val message: String) : SaaSProfileUiState
}

data class SaaSActionFeedback(
    val busy: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val quotaBlockedMessage: String? = null,
    val activeCheckoutOrderId: String? = null
)

class SaaSViewModel(
    private val repository: SaaSRepository,
    private val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "SaaSViewModel"
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }

    private val _actionFeedback = MutableStateFlow(SaaSActionFeedback())
    val actionFeedback: StateFlow<SaaSActionFeedback> = _actionFeedback.asStateFlow()

    val isVerifiedSuperAdmin: Boolean
        get() = repository.isVerifiedSuperAdminUser(Firebase.auth.currentUser)

    init {
        viewModelScope.launch {
            val activeUser = Firebase.auth.currentUser
            if (activeUser != null && activeUser.uid == currentUserId) {
                repository.ensureOnboardingAndRoles(activeUser).onFailure { err ->
                    _actionFeedback.update {
                        it.copy(errorMessage = err.localizedMessage ?: "Failed to initialize Google account.")
                    }
                }
            }
        }
    }

    val profileState: StateFlow<SaaSProfileUiState> = repository.observeUserProfile(currentUserId)
        .map<UserSaaSProfile?, SaaSProfileUiState> { profile ->
            if (profile == null) {
                SaaSProfileUiState.Loading
            } else {
                SaaSProfileUiState.Ready(
                    profile = profile,
                    todayUtc = repository.currentUtcDateString(),
                    verifiedSuperAdmin = isVerifiedSuperAdmin || profile.isSuperAdmin
                )
            }
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing SaaS profile", rootError)
            emit(SaaSProfileUiState.Error(rootError.localizedMessage ?: "Unable to sync SaaS subscription profile."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SaaSProfileUiState.Loading
        )

    val gatewayConfig: StateFlow<PaymentGatewayConfigDoc> = repository.observePaymentGatewayConfig()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing payment gateway config", firestoreError ?: error)
            emit(PaymentGatewayConfigDoc())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = PaymentGatewayConfigDoc()
        )

    val userOrders: StateFlow<List<PaymentOrderDoc>> = repository.observeUserPaymentOrders(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing user payment orders", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val adminPaymentQueue: StateFlow<List<PaymentOrderDoc>> = if (isVerifiedSuperAdmin) {
        repository.observeAllPaymentOrdersAsAdmin()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing admin payment queue", firestoreError ?: error)
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList()
            )
    } else {
        flowOf(emptyList<PaymentOrderDoc>()).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )
    }

    val subscriptionEvents: StateFlow<List<SubscriptionEventDoc>> = repository.observeSubscriptionEvents(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing subscription events", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val cloudAnalyses: StateFlow<List<CloudAnalysisSummaryDoc>> = repository.observeCloudAnalyses(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing cloud analyses", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    fun downgradeToFree() {
        viewModelScope.launch {
            _actionFeedback.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            repository.downgradeToFreePlan(currentUserId).fold(
                onSuccess = {
                    _actionFeedback.update {
                        it.copy(busy = false, statusMessage = "Switched to Free Starter tier.")
                    }
                },
                onFailure = { err ->
                    _actionFeedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Failed to update tier.")
                    }
                }
            )
        }
    }

    fun startGatewayCheckout(
        targetPlan: SaaSPlanCode,
        method: PaymentMethod,
        onCheckoutOrderReady: (orderId: String, checkoutUrl: String) -> Unit
    ) {
        viewModelScope.launch {
            _actionFeedback.update {
                it.copy(busy = true, errorMessage = null, statusMessage = null, activeCheckoutOrderId = null)
            }
            val url = gatewayConfig.value.checkoutUrlFor(method, targetPlan)
            repository.initiateGatewayCheckoutOrder(targetPlan, method).fold(
                onSuccess = { orderId ->
                    _actionFeedback.update {
                        it.copy(
                            busy = false,
                            activeCheckoutOrderId = orderId,
                            statusMessage = if (url.isNotBlank()) {
                                "${method.label} checkout started (#${orderId.take(6)}). Complete payment and paste your reference below."
                            } else {
                                "Order #${orderId.take(6)} recorded. Paste your ${method.label} receipt/reference once issued by Billing Admin."
                            }
                        )
                    }
                    onCheckoutOrderReady(orderId, url)
                },
                onFailure = { err ->
                    _actionFeedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Failed to start ${method.label} checkout.")
                    }
                }
            )
        }
    }

    fun submitGatewayReference(
        orderId: String,
        targetPlan: SaaSPlanCode,
        method: PaymentMethod,
        reference: String,
        onSuccessDismiss: () -> Unit
    ) {
        viewModelScope.launch {
            _actionFeedback.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            repository.submitGatewayPaymentReference(orderId, targetPlan, method, reference).fold(
                onSuccess = {
                    _actionFeedback.update {
                        it.copy(
                            busy = false,
                            activeCheckoutOrderId = null,
                            statusMessage = "${method.label} payment reference submitted for Super Admin verification."
                        )
                    }
                    onSuccessDismiss()
                },
                onFailure = { err ->
                    _actionFeedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Failed to submit reference.")
                    }
                }
            )
        }
    }

    fun submitCryptoRemittance(
        targetPlan: SaaSPlanCode,
        walletOption: CryptoWalletOption,
        txHash: String,
        onSuccessDismiss: () -> Unit
    ) {
        viewModelScope.launch {
            _actionFeedback.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            repository.submitCryptoRemittanceOrder(targetPlan, walletOption, txHash).fold(
                onSuccess = { orderId ->
                    _actionFeedback.update {
                        it.copy(
                            busy = false,
                            statusMessage = "${walletOption.shortLabel} remittance (#${orderId.take(6)}) submitted for verification."
                        )
                    }
                    onSuccessDismiss()
                },
                onFailure = { err ->
                    _actionFeedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Failed to submit crypto remittance.")
                    }
                }
            )
        }
    }

    fun saveGatewayConfigAsAdmin(
        stripeEnabled: Boolean,
        stripePremiumUrl: String,
        stripeGoldUrl: String,
        paystackEnabled: Boolean,
        paystackPremiumUrl: String,
        paystackGoldUrl: String,
        cryptoEnabled: Boolean
    ) {
        viewModelScope.launch {
            _actionFeedback.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            repository.savePaymentGatewayConfigAsAdmin(
                stripeEnabled = stripeEnabled,
                stripePremiumUrl = stripePremiumUrl,
                stripeGoldUrl = stripeGoldUrl,
                paystackEnabled = paystackEnabled,
                paystackPremiumUrl = paystackPremiumUrl,
                paystackGoldUrl = paystackGoldUrl,
                cryptoEnabled = cryptoEnabled
            ).fold(
                onSuccess = {
                    _actionFeedback.update {
                        it.copy(busy = false, statusMessage = "Stripe, Paystack & Crypto gateway configuration saved to Firestore.")
                    }
                },
                onFailure = { err ->
                    _actionFeedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Failed to save gateway config.")
                    }
                }
            )
        }
    }

    fun approvePaymentOrderAsAdmin(order: PaymentOrderDoc) {
        viewModelScope.launch {
            _actionFeedback.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            repository.approvePaymentOrderAsAdmin(order).fold(
                onSuccess = {
                    _actionFeedback.update {
                        it.copy(busy = false, statusMessage = "Approved & activated ${order.targetPlan} for ${order.userEmail}.")
                    }
                },
                onFailure = { err ->
                    _actionFeedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Failed to approve order.")
                    }
                }
            )
        }
    }

    fun rejectPaymentOrderAsAdmin(order: PaymentOrderDoc, reason: String) {
        viewModelScope.launch {
            _actionFeedback.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            repository.rejectPaymentOrderAsAdmin(order, reason).fold(
                onSuccess = {
                    _actionFeedback.update {
                        it.copy(busy = false, statusMessage = "Marked order #${order.id.take(6)} as Rejected.")
                    }
                },
                onFailure = { err ->
                    _actionFeedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Failed to reject order.")
                    }
                }
            )
        }
    }

    suspend fun consumeCreditForAnalysis(): Result<UserSaaSProfile> {
        _actionFeedback.update { it.copy(quotaBlockedMessage = null, errorMessage = null) }
        val result = repository.consumeAuditCredit(currentUserId)
        result.onFailure { err ->
            _actionFeedback.update {
                it.copy(quotaBlockedMessage = err.localizedMessage ?: "Daily audit quota limit reached.")
            }
        }
        return result
    }

    fun syncCloudAnalysis(report: AnalysisReport, accountEquityUsd: Double) {
        viewModelScope.launch {
            repository.syncAnalysisSummary(currentUserId, report, accountEquityUsd)
        }
    }

    fun seedCatalogAsAdmin() {
        viewModelScope.launch {
            _actionFeedback.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            val result = repository.seedDefaultSubscriptionPlansAsAdmin()
            result.fold(
                onSuccess = {
                    _actionFeedback.update {
                        it.copy(busy = false, statusMessage = "Synced FREE, PREMIUM & GOLD catalog to Firestore.")
                    }
                },
                onFailure = { err ->
                    _actionFeedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Admin catalog sync failed.")
                    }
                }
            )
        }
    }

    fun clearCheckoutSession() {
        _actionFeedback.update { it.copy(activeCheckoutOrderId = null) }
    }

    fun clearFeedback() {
        _actionFeedback.update {
            it.copy(statusMessage = null, errorMessage = null, quotaBlockedMessage = null, activeCheckoutOrderId = null)
        }
    }
}
