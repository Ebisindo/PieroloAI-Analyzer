package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.domain.AnalysisReport
import com.example.domain.CloudAnalysisSummaryDoc
import com.example.domain.CryptoPaymentCatalog
import com.example.domain.CryptoWalletOption
import com.example.domain.DeterministicSmcEngine
import com.example.domain.PaymentGatewayConfigDoc
import com.example.domain.PaymentMethod
import com.example.domain.PaymentOrderDoc
import com.example.domain.PaymentOrderStatus
import com.example.domain.SaaSPlanCode
import com.example.domain.SubscriptionEventDoc
import com.example.domain.SubscriptionPlanDoc
import com.example.domain.SuperAdminRegistry
import com.example.domain.UserSaaSProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class QuotaExceededException(message: String) : IllegalStateException(message)

class SaaSRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val GATEWAY_CONFIG_DOC_ID = "saas_gateways"
        private val STRIPE_URL_REGEX = Regex("^https://([a-z0-9-]+\\.)?stripe\\.com(/.*)?$")
        private val PAYSTACK_URL_REGEX = Regex("^https://([a-z0-9-]+\\.)?paystack\\.(com|shop)(/.*)?$")
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing SaaS workspace.")
    }

    fun currentUtcDateString(nowMillis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return formatter.format(Date(nowMillis))
    }

    fun isVerifiedSuperAdminUser(user: FirebaseUser?): Boolean {
        if (user == null) return false
        return user.isEmailVerified && SuperAdminRegistry.isDesignatedEmail(user.email)
    }

    suspend fun ensureOnboardingAndRoles(user: FirebaseUser): Result<Unit> {
        val docPath = "users/${user.uid}"
        return try {
            val activeUid = requireUserId()
            check(activeUid == user.uid) { "Authenticated user mismatch during onboarding." }
            val userDocRef = db.collection("users").document(user.uid)
            val snapshot = userDocRef.get().await()
            val todayUtc = currentUtcDateString()
            val isSuperAdmin = isVerifiedSuperAdminUser(user)
            val safeDisplayName = (user.displayName ?: user.email?.substringBefore('@') ?: "Pierolo Trader")
                .trim()
                .ifBlank { "Pierolo Trader" }
                .take(80)
            val safeEmail = (user.email ?: "${user.uid}@google.oauth")
                .trim()
                .ifBlank { "${user.uid}@google.oauth" }
                .take(160)
            val safePhotoUrl = user.photoUrl?.toString()?.take(500)

            if (!snapshot.exists()) {
                val initialPlan = if (isSuperAdmin) SaaSPlanCode.GOLD else SaaSPlanCode.FREE
                val onboardingPayload = buildMap<String, Any?> {
                    put("userId", user.uid)
                    put("email", safeEmail)
                    put("displayName", safeDisplayName)
                    put("photoUrl", safePhotoUrl)
                    put("planId", initialPlan.code)
                    put("subscriptionStatus", "ACTIVE")
                    put("isSuperAdmin", isSuperAdmin)
                    put("dailyAuditsLimit", initialPlan.dailyAuditsLimit)
                    put("dailyAuditsUsed", 0L)
                    put("usageDateUtc", todayUtc)
                    put("accountOperatingMode", "ANALYSIS_ONLY")
                    put("minEquityUsd", DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }.filterValues { it != null }

                userDocRef.set(onboardingPayload).await()

                val eventRef = userDocRef.collection("subscription_events").document()
                val eventType = if (isSuperAdmin) "SUPER_ADMIN_GOLD_GRANTED" else "ONBOARDED_FREE"
                val eventNote = if (isSuperAdmin) {
                    "Designated Super Admin ($safeEmail) auto-granted Gold Institutional & isSuperAdmin governance."
                } else {
                    "Onboarded via Google Sign-In onto FREE SaaS plan (5 audits/day)."
                }
                eventRef.set(
                    mapOf(
                        "userId" to user.uid,
                        "eventType" to eventType,
                        "fromPlan" to "NONE",
                        "toPlan" to initialPlan.code,
                        "note" to eventNote,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else if (isSuperAdmin) {
                val currentPlan = snapshot.getString("planId") ?: SaaSPlanCode.FREE.code
                val currentLimit = snapshot.getLong("dailyAuditsLimit") ?: 0L
                val currentSuperAdmin = snapshot.getBoolean("isSuperAdmin") ?: false
                if (
                    currentPlan != SaaSPlanCode.GOLD.code ||
                    currentLimit != SaaSPlanCode.GOLD.dailyAuditsLimit ||
                    !currentSuperAdmin
                ) {
                    val elevatePayload = buildMap<String, Any?> {
                        put("displayName", safeDisplayName)
                        if (safePhotoUrl != null) put("photoUrl", safePhotoUrl)
                        put("planId", SaaSPlanCode.GOLD.code)
                        put("subscriptionStatus", "ACTIVE")
                        put("isSuperAdmin", true)
                        put("dailyAuditsLimit", SaaSPlanCode.GOLD.dailyAuditsLimit)
                        put("updatedAt", FieldValue.serverTimestamp())
                    }.filterValues { it != null }
                    userDocRef.update(elevatePayload).await()

                    userDocRef.collection("subscription_events").document().set(
                        mapOf(
                            "userId" to user.uid,
                            "eventType" to "SUPER_ADMIN_GOLD_GRANTED",
                            "fromPlan" to currentPlan,
                            "toPlan" to SaaSPlanCode.GOLD.code,
                            "note" to "Designated Super Admin ($safeEmail) elevated to Gold Institutional + isSuperAdmin.",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } else {
                val existingName = snapshot.getString("displayName") ?: ""
                val existingPhoto = snapshot.getString("photoUrl")
                if (existingName != safeDisplayName || (safePhotoUrl != null && existingPhoto != safePhotoUrl)) {
                    val syncPayload = buildMap<String, Any?> {
                        put("displayName", safeDisplayName)
                        if (safePhotoUrl != null) put("photoUrl", safePhotoUrl)
                        put("updatedAt", FieldValue.serverTimestamp())
                    }.filterValues { it != null }
                    userDocRef.update(syncPayload).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserSaaSProfile?> = flow {
        val activeUid = requireUserId()
        check(activeUid == userId) { "Refusing cross-user profile stream." }
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots().map { snapshot ->
                if (!snapshot.exists()) {
                    null
                } else {
                    snapshot.toObject(
                        UserSaaSProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
        )
    }

    fun observeSubscriptionEvents(userId: String): Flow<List<SubscriptionEventDoc>> = flow {
        val activeUid = requireUserId()
        check(activeUid == userId) { "Refusing cross-user subscription ledger stream." }
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("subscription_events")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SubscriptionEventDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
        )
    }

    fun observeCloudAnalyses(userId: String): Flow<List<CloudAnalysisSummaryDoc>> = flow {
        val activeUid = requireUserId()
        check(activeUid == userId) { "Refusing cross-user cloud archive stream." }
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("analyses")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudAnalysisSummaryDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
        )
    }

    fun observePaymentGatewayConfig(): Flow<PaymentGatewayConfigDoc> = flow {
        requireUserId()
        emitAll(
            db.collection("payment_gateway_config")
                .document(GATEWAY_CONFIG_DOC_ID)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        PaymentGatewayConfigDoc()
                    } else {
                        snapshot.toObject(
                            PaymentGatewayConfigDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: PaymentGatewayConfigDoc()
                    }
                }
        )
    }

    fun observeUserPaymentOrders(userId: String): Flow<List<PaymentOrderDoc>> = flow {
        val activeUid = requireUserId()
        check(activeUid == userId) { "Refusing cross-user payment order stream." }
        emitAll(
            db.collection("payment_orders")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PaymentOrderDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
        )
    }

    fun observeAllPaymentOrdersAsAdmin(): Flow<List<PaymentOrderDoc>> = flow {
        val user = auth.currentUser
        check(isVerifiedSuperAdminUser(user)) {
            "Designated verified Super Admin required for global payment verification queue."
        }
        emitAll(
            db.collection("payment_orders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PaymentOrderDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
        )
    }

    suspend fun savePaymentGatewayConfigAsAdmin(
        stripeEnabled: Boolean,
        stripePremiumUrl: String,
        stripeGoldUrl: String,
        paystackEnabled: Boolean,
        paystackPremiumUrl: String,
        paystackGoldUrl: String,
        cryptoEnabled: Boolean
    ): Result<Unit> {
        val user = auth.currentUser
        if (!isVerifiedSuperAdminUser(user)) {
            return Result.failure(SecurityException("Only designated Super Admins can configure Stripe & Paystack links."))
        }
        val uid = user?.uid ?: return Result.failure(IllegalStateException("Missing UID"))

        val cleanStripePrem = stripePremiumUrl.trim()
        val cleanStripeGold = stripeGoldUrl.trim()
        val cleanPaystackPrem = paystackPremiumUrl.trim()
        val cleanPaystackGold = paystackGoldUrl.trim()

        if (cleanStripePrem.isNotEmpty() && !STRIPE_URL_REGEX.matches(cleanStripePrem)) {
            return Result.failure(IllegalArgumentException("Stripe Premium link must be HTTPS on stripe.com (e.g. https://buy.stripe.com/...)."))
        }
        if (cleanStripeGold.isNotEmpty() && !STRIPE_URL_REGEX.matches(cleanStripeGold)) {
            return Result.failure(IllegalArgumentException("Stripe Gold link must be HTTPS on stripe.com."))
        }
        if (cleanPaystackPrem.isNotEmpty() && !PAYSTACK_URL_REGEX.matches(cleanPaystackPrem)) {
            return Result.failure(IllegalArgumentException("Paystack Premium link must be HTTPS on paystack.com or paystack.shop."))
        }
        if (cleanPaystackGold.isNotEmpty() && !PAYSTACK_URL_REGEX.matches(cleanPaystackGold)) {
            return Result.failure(IllegalArgumentException("Paystack Gold link must be HTTPS on paystack.com or paystack.shop."))
        }

        val docPath = "payment_gateway_config/$GATEWAY_CONFIG_DOC_ID"
        return try {
            db.collection("payment_gateway_config").document(GATEWAY_CONFIG_DOC_ID).set(
                mapOf(
                    "stripeEnabled" to stripeEnabled,
                    "stripePremiumUrl" to cleanStripePrem,
                    "stripeGoldUrl" to cleanStripeGold,
                    "paystackEnabled" to paystackEnabled,
                    "paystackPremiumUrl" to cleanPaystackPrem,
                    "paystackGoldUrl" to cleanPaystackGold,
                    "cryptoEnabled" to cryptoEnabled,
                    "updatedByUid" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun initiateGatewayCheckoutOrder(
        targetPlan: SaaSPlanCode,
        method: PaymentMethod
    ): Result<String> {
        if (targetPlan == SaaSPlanCode.FREE) {
            return Result.failure(IllegalArgumentException("Select PREMIUM or GOLD for checkout."))
        }
        if (method != PaymentMethod.STRIPE && method != PaymentMethod.PAYSTACK) {
            return Result.failure(IllegalArgumentException("Hosted checkout supports Stripe or Paystack."))
        }
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Google authentication required."))
        val docRef = db.collection("payment_orders").document()
        val email = (user.email ?: "${user.uid}@google.oauth").trim().take(160)

        return try {
            docRef.set(
                mapOf(
                    "userId" to user.uid,
                    "userEmail" to email,
                    "targetPlan" to targetPlan.code,
                    "amountUsd" to targetPlan.monthlyPriceUsd,
                    "method" to method.code,
                    "referenceOrTxHash" to "${method.code.lowercase()}_checkout_started",
                    "status" to PaymentOrderStatus.CHECKOUT_INITIATED.code,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "payment_orders/${docRef.id}")
            Result.failure(e)
        }
    }

    suspend fun submitGatewayPaymentReference(
        orderId: String,
        targetPlan: SaaSPlanCode,
        method: PaymentMethod,
        referenceInput: String
    ): Result<Unit> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Google authentication required."))
        val cleanRef = referenceInput.trim()
        if (cleanRef.length < 4 || cleanRef.length > 200) {
            return Result.failure(IllegalArgumentException("Enter a valid ${method.label} payment reference / receipt ID (min 4 chars)."))
        }

        val docPath = "payment_orders/$orderId"
        return try {
            db.collection("payment_orders").document(orderId).update(
                mapOf(
                    "referenceOrTxHash" to cleanRef,
                    "status" to PaymentOrderStatus.PENDING_VERIFICATION.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            runCatching {
                db.collection("users").document(user.uid).collection("subscription_events").document().set(
                    mapOf(
                        "userId" to user.uid,
                        "eventType" to "PAYMENT_SUBMITTED",
                        "fromPlan" to SaaSPlanCode.FREE.code,
                        "toPlan" to targetPlan.code,
                        "note" to "Submitted ${method.label} reference ($cleanRef) for ${targetPlan.displayName}.",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitCryptoRemittanceOrder(
        targetPlan: SaaSPlanCode,
        walletOption: CryptoWalletOption,
        txHashInput: String
    ): Result<String> {
        if (targetPlan == SaaSPlanCode.FREE) {
            return Result.failure(IllegalArgumentException("Select PREMIUM or GOLD for Crypto remittance."))
        }
        if (!CryptoPaymentCatalog.isAllowlisted(walletOption)) {
            return Result.failure(SecurityException("Rejected: Unrecognized destination wallet address."))
        }
        val cleanTxHash = txHashInput.trim()
        if (cleanTxHash.length > 200 || (cleanTxHash.isNotEmpty() && cleanTxHash.any { it.isWhitespace() })) {
            return Result.failure(IllegalArgumentException("Transaction hash must not contain spaces and must be <= 200 characters."))
        }
        val recordedRef = if (cleanTxHash.length >= 6) {
            cleanTxHash
        } else if (cleanTxHash.isEmpty()) {
            "TRANSFER_DONE_PENDING_CONFIRMATION"
        } else {
            return Result.failure(IllegalArgumentException("Enter at least 6 characters for TX Hash, or leave blank and tap Transfer Done."))
        }
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Google authentication required."))
        val email = (user.email ?: "${user.uid}@google.oauth").trim().take(160)
        val docRef = db.collection("payment_orders").document()

        return try {
            docRef.set(
                mapOf(
                    "userId" to user.uid,
                    "userEmail" to email,
                    "targetPlan" to targetPlan.code,
                    "amountUsd" to targetPlan.monthlyPriceUsd,
                    "method" to PaymentMethod.CRYPTO.code,
                    "cryptoAsset" to walletOption.asset,
                    "cryptoNetwork" to walletOption.network,
                    "walletAddress" to walletOption.address,
                    "referenceOrTxHash" to recordedRef,
                    "status" to PaymentOrderStatus.PENDING_VERIFICATION.code,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            runCatching {
                db.collection("users").document(user.uid).collection("subscription_events").document().set(
                    mapOf(
                        "userId" to user.uid,
                        "eventType" to "PAYMENT_SUBMITTED",
                        "fromPlan" to SaaSPlanCode.FREE.code,
                        "toPlan" to targetPlan.code,
                        "note" to "Client clicked Transfer Done (${walletOption.shortLabel} • ${recordedRef.take(36)}) for ${targetPlan.displayName}.",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "payment_orders/${docRef.id}")
            Result.failure(e)
        }
    }

    suspend fun approvePaymentOrderAsAdmin(order: PaymentOrderDoc): Result<Unit> {
        val admin = auth.currentUser
        if (!isVerifiedSuperAdminUser(admin)) {
            return Result.failure(SecurityException("Only designated verified Super Admins can approve & activate subscriptions."))
        }
        val adminUid = admin?.uid ?: return Result.failure(IllegalStateException("Missing Admin UID"))
        val targetPlan = order.resolvedPlan
        if (targetPlan == SaaSPlanCode.FREE) {
            return Result.failure(IllegalArgumentException("Order does not reference a paid plan."))
        }

        val orderPath = "payment_orders/${order.id}"
        return try {
            val userDocRef = db.collection("users").document(order.userId)
            val userSnap = userDocRef.get().await()
            val prevPlan = userSnap.getString("planId") ?: SaaSPlanCode.FREE.code

            db.collection("payment_orders").document(order.id).update(
                mapOf(
                    "status" to PaymentOrderStatus.VERIFIED_ACTIVE.code,
                    "reviewedByUid" to adminUid,
                    "reviewNote" to "Approved & activated ${targetPlan.displayName} via ${order.resolvedMethod.label}.",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (userSnap.exists()) {
                userDocRef.update(
                    mapOf(
                        "planId" to targetPlan.code,
                        "subscriptionStatus" to "ACTIVE",
                        "dailyAuditsLimit" to targetPlan.dailyAuditsLimit,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            userDocRef.collection("subscription_events").document().set(
                mapOf(
                    "userId" to order.userId,
                    "eventType" to "PAYMENT_VERIFIED",
                    "fromPlan" to prevPlan,
                    "toPlan" to targetPlan.code,
                    "note" to "Verified ${order.resolvedMethod.label} (${order.referenceOrTxHash.take(28)}) & activated ${targetPlan.displayName}.",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, orderPath)
            Result.failure(e)
        }
    }

    suspend fun rejectPaymentOrderAsAdmin(order: PaymentOrderDoc, reason: String): Result<Unit> {
        val admin = auth.currentUser
        if (!isVerifiedSuperAdminUser(admin)) {
            return Result.failure(SecurityException("Only designated verified Super Admins can reject payment orders."))
        }
        val adminUid = admin?.uid ?: return Result.failure(IllegalStateException("Missing Admin UID"))
        val cleanReason = reason.trim().ifBlank { "Payment receipt or transaction hash could not be verified." }.take(280)
        return try {
            db.collection("payment_orders").document(order.id).update(
                mapOf(
                    "status" to PaymentOrderStatus.REJECTED.code,
                    "reviewedByUid" to adminUid,
                    "reviewNote" to cleanReason,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "payment_orders/${order.id}")
            Result.failure(e)
        }
    }

    suspend fun consumeAuditCredit(userId: String): Result<UserSaaSProfile> {
        val docPath = "users/$userId"
        return try {
            val activeUid = requireUserId()
            check(activeUid == userId) { "Signed-in user mismatch on audit quota consumption." }

            val user = auth.currentUser
                ?: throw IllegalStateException("Google authentication required.")
            val userDocRef = db.collection("users").document(userId)
            var snapshot = userDocRef.get().await()
            if (!snapshot.exists()) {
                ensureOnboardingAndRoles(user).getOrThrow()
                snapshot = userDocRef.get().await()
            }

            val profile = snapshot.toObject(
                UserSaaSProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: throw IllegalStateException("Unable to load subscription profile.")

            val todayUtc = currentUtcDateString()
            val existingDate = profile.usageDateUtc
            val currentUsed = (snapshot.getLong("dailyAuditsUsed") ?: 0L).coerceAtLeast(0L)
            val effectiveUsed = if (existingDate == todayUtc) currentUsed else 0L
            val limit = snapshot.getLong("dailyAuditsLimit") ?: profile.resolvedPlan.dailyAuditsLimit

            if (effectiveUsed >= limit) {
                val quotaEventRef = userDocRef.collection("subscription_events").document()
                runCatching {
                    quotaEventRef.set(
                        mapOf(
                            "userId" to userId,
                            "eventType" to "QUOTA_EXHAUSTED",
                            "fromPlan" to profile.resolvedPlan.code,
                            "toPlan" to profile.resolvedPlan.code,
                            "note" to "Daily quota exhausted ($effectiveUsed/$limit) on ${profile.resolvedPlan.displayName}.",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                throw QuotaExceededException(
                    "Daily limit reached ($effectiveUsed/$limit audits used on ${profile.resolvedPlan.displayName}). Upgrade to PREMIUM or GOLD for higher daily allowance."
                )
            }

            val nextUsed = if (existingDate == todayUtc) effectiveUsed + 1L else 1L
            userDocRef.update(
                mapOf(
                    "dailyAuditsUsed" to nextUsed,
                    "usageDateUtc" to todayUtc,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(profile.copy(dailyAuditsUsed = nextUsed, usageDateUtc = todayUtc))
        } catch (e: CancellationException) {
            throw e
        } catch (e: QuotaExceededException) {
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun downgradeToFreePlan(userId: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val activeUid = requireUserId()
            check(activeUid == userId) { "Signed-in user mismatch on plan update." }

            val userDocRef = db.collection("users").document(userId)
            val snapshot = userDocRef.get().await()
            if (!snapshot.exists()) {
                val user = auth.currentUser ?: throw IllegalStateException("Signed-in user missing.")
                ensureOnboardingAndRoles(user).getOrThrow()
                return Result.success(Unit)
            }

            val currentPlanRaw = snapshot.getString("planId") ?: SaaSPlanCode.FREE.code
            val fromPlan = SaaSPlanCode.fromCode(currentPlanRaw)
            if (fromPlan == SaaSPlanCode.FREE) return Result.success(Unit)

            val existingUsed = (snapshot.getLong("dailyAuditsUsed") ?: 0L).coerceAtLeast(0L)
            val clampedUsed = existingUsed.coerceAtMost(SaaSPlanCode.FREE.dailyAuditsLimit)

            userDocRef.update(
                mapOf(
                    "planId" to SaaSPlanCode.FREE.code,
                    "subscriptionStatus" to "ACTIVE",
                    "dailyAuditsLimit" to SaaSPlanCode.FREE.dailyAuditsLimit,
                    "dailyAuditsUsed" to clampedUsed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            userDocRef.collection("subscription_events").document().set(
                mapOf(
                    "userId" to userId,
                    "eventType" to "PLAN_CHANGED",
                    "fromPlan" to fromPlan.code,
                    "toPlan" to SaaSPlanCode.FREE.code,
                    "note" to "Subscription switched from ${fromPlan.displayName} to Free Starter.",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncAnalysisSummary(
        userId: String,
        report: AnalysisReport,
        accountEquityUsd: Double
    ): Result<Unit> {
        val docPath = "users/$userId/analyses"
        return try {
            val activeUid = requireUserId()
            check(activeUid == userId) { "Refusing cross-user cloud analysis sync." }

            val docRef = db.collection("users").document(userId).collection("analyses").document()
            val clampedEquity = accountEquityUsd.coerceAtLeast(DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD)
            val safePair = report.pair.trim().ifBlank { "UNSPECIFIED" }.take(24)
            val safeSummary = report.executiveSummary.trim().ifBlank { report.decision.label }.take(2000)
            val safeRr = (report.riskReward?.riskRewardRatio ?: 0.0).coerceIn(0.0, 1000.0)

            val payload = mapOf(
                "userId" to userId,
                "pair" to safePair,
                "decision" to report.decision.name,
                "operatingMode" to "ANALYSIS_ONLY",
                "includeM5" to report.includeM5Refinement,
                "executiveSummary" to safeSummary,
                "riskRewardRatio" to safeRr,
                "accountEquityUsd" to clampedEquity,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultSubscriptionPlansAsAdmin(): Result<Unit> {
        val user = auth.currentUser
        if (!isVerifiedSuperAdminUser(user)) {
            return Result.failure(SecurityException("Only designated verified Super Admins can seed global SaaS plan catalog."))
        }
        return try {
            SaaSPlanCode.entries.forEach { plan ->
                val docRef = db.collection("subscription_plans").document(plan.code)
                docRef.set(
                    mapOf(
                        "code" to plan.code,
                        "displayName" to plan.displayName,
                        "monthlyPriceUsd" to plan.monthlyPriceUsd,
                        "dailyAuditsLimit" to plan.dailyAuditsLimit,
                        "tagline" to plan.tagline,
                        "featuresCsv" to plan.features.joinToString(", "),
                        "active" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "subscription_plans")
            Result.failure(e)
        }
    }

    fun observePublishedPlanDocs(): Flow<List<SubscriptionPlanDoc>> = flow {
        requireUserId()
        emitAll(
            db.collection("subscription_plans")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SubscriptionPlanDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
        )
    }
}
