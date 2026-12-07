package com.example.domain

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

object SuperAdminRegistry {
    val DESIGNATED_EMAILS: Set<String> = setOf(
        "pierolocorpinternational@gmail.com",
        "ebisindojames@gmail.com"
    )

    fun isDesignatedEmail(email: String?): Boolean {
        val normalized = email?.trim()?.lowercase().orEmpty()
        return normalized.isNotBlank() && normalized in DESIGNATED_EMAILS
    }
}

enum class SaaSPlanCode(
    val code: String,
    val displayName: String,
    val monthlyPriceUsd: Double,
    val dailyAuditsLimit: Long,
    val priceBadge: String,
    val tagline: String,
    val features: List<String>
) {
    FREE(
        code = "FREE",
        displayName = "Free Starter",
        monthlyPriceUsd = 0.0,
        dailyAuditsLimit = 5L,
        priceBadge = "$0 / mo",
        tagline = "Included automatically for every Google Sign-In trader",
        features = listOf(
            "5 MTF 4-Timeframe Audits per UTC day",
            "Deriv Synthetics & Forex/Metals R:R calculator",
            "$20.00 min equity & broker min-lot risk audit",
            "Platform Broker Partner IB Directory access"
        )
    ),
    PREMIUM(
        code = "PREMIUM",
        displayName = "Premium Analyst",
        monthlyPriceUsd = 29.0,
        dailyAuditsLimit = 100L,
        priceBadge = "$29 / mo",
        tagline = "High-frequency desk quotas & cloud audit sync",
        features = listOf(
            "100 MTF 4-Timeframe Audits per UTC day",
            "Optional M5 precision entry refinement audits",
            "Cloud-synced MTF audit history across devices",
            "Priority structure & liquidity POI breakdown"
        )
    ),
    GOLD(
        code = "GOLD",
        displayName = "Gold Institutional",
        monthlyPriceUsd = 79.0,
        dailyAuditsLimit = 999_999L,
        priceBadge = "$79 / mo",
        tagline = "Unlimited desk capacity & institutional workflows",
        features = listOf(
            "Unlimited daily 4-Timeframe & M5 audits",
            "Full cloud audit trail & Risk Manager enforcement",
            "Dedicated Deriv / Exness / XM IB desk tools",
            "Priority workspace & governance reporting"
        )
    );

    companion object {
        fun fromCode(raw: String?): SaaSPlanCode =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: FREE
    }
}

enum class PaymentMethod(val code: String, val label: String) {
    STRIPE("STRIPE", "Stripe"),
    PAYSTACK("PAYSTACK", "Paystack"),
    CRYPTO("CRYPTO", "Crypto Wallet");

    companion object {
        fun fromCode(raw: String?): PaymentMethod =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: CRYPTO
    }
}

enum class PaymentOrderStatus(val code: String, val label: String) {
    CHECKOUT_INITIATED("CHECKOUT_INITIATED", "Checkout Started"),
    PENDING_VERIFICATION("PENDING_VERIFICATION", "Pending Verification"),
    VERIFIED_ACTIVE("VERIFIED_ACTIVE", "Verified & Active"),
    REJECTED("REJECTED", "Rejected");

    companion object {
        fun fromCode(raw: String?): PaymentOrderStatus =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: PENDING_VERIFICATION
    }
}

data class CryptoWalletOption(
    val id: String,
    val asset: String,
    val network: String,
    val address: String,
    val shortLabel: String
)

object CryptoPaymentCatalog {
    val allowlistedWallets: List<CryptoWalletOption> = listOf(
        CryptoWalletOption(
            id = "usdt_tron",
            asset = "USDT",
            network = "Tron (TRC-20)",
            address = "TZ6zPq17FahJAZyYfxWqdiLWQrcK65zBee",
            shortLabel = "USDT • TRC-20"
        ),
        CryptoWalletOption(
            id = "usdt_bnb",
            asset = "USDT",
            network = "BNB Smart Chain (BEP-20)",
            address = "0x09b2a4C74f0fc63b0985a522E3F25c3a01f1c326",
            shortLabel = "USDT • BEP-20"
        ),
        CryptoWalletOption(
            id = "usdc_eth",
            asset = "USDC",
            network = "Ethereum (ERC-20)",
            address = "0x6fa44aE009Cb513f7c459D02a799d53C59b160bc",
            shortLabel = "USDC • ERC-20"
        ),
        CryptoWalletOption(
            id = "usdc_sol",
            asset = "USDC",
            network = "Solana (SPL)",
            address = "3N6LdJqHHpy8DJ9NKJT6Bu2tQGwpR23q1jRF6ngMZ84W",
            shortLabel = "USDC • SPL"
        ),
        CryptoWalletOption(
            id = "usdc_bnb",
            asset = "USDC",
            network = "BNB Smart Chain (BEP-20)",
            address = "0x09b2a4C74f0fc63b0985a522E3F25c3a01f1c326",
            shortLabel = "USDC • BEP-20"
        )
    )

    fun isAllowlisted(wallet: CryptoWalletOption): Boolean =
        allowlistedWallets.any {
            it.asset == wallet.asset && it.network == wallet.network && it.address == wallet.address
        }
}

@Keep
@IgnoreExtraProperties
data class UserSaaSProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val planId: String = "FREE",
    val subscriptionStatus: String = "ACTIVE",
    @get:PropertyName("isSuperAdmin")
    @PropertyName("isSuperAdmin")
    val isSuperAdmin: Boolean = false,
    val dailyAuditsLimit: Long = 5L,
    val dailyAuditsUsed: Long = 0L,
    val usageDateUtc: String = "",
    val accountOperatingMode: String = "ANALYSIS_ONLY",
    val minEquityUsd: Double = 20.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedPlan: SaaSPlanCode
        get() = SaaSPlanCode.fromCode(planId)

    fun effectiveUsedForDate(todayUtc: String): Long =
        if (usageDateUtc == todayUtc) dailyAuditsUsed.coerceAtLeast(0L) else 0L

    fun remainingForDate(todayUtc: String): Long =
        (dailyAuditsLimit - effectiveUsedForDate(todayUtc)).coerceAtLeast(0L)

    fun isQuotaExhausted(todayUtc: String): Boolean =
        effectiveUsedForDate(todayUtc) >= dailyAuditsLimit
}

@Keep
@IgnoreExtraProperties
data class PaymentGatewayConfigDoc(
    @DocumentId val id: String = "saas_gateways",
    val stripeEnabled: Boolean = true,
    val stripePremiumUrl: String = "",
    val stripeGoldUrl: String = "",
    val paystackEnabled: Boolean = true,
    val paystackPremiumUrl: String = "",
    val paystackGoldUrl: String = "",
    val cryptoEnabled: Boolean = true,
    val updatedByUid: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun checkoutUrlFor(method: PaymentMethod, plan: SaaSPlanCode): String = when (method) {
        PaymentMethod.STRIPE -> when (plan) {
            SaaSPlanCode.PREMIUM -> stripePremiumUrl
            SaaSPlanCode.GOLD -> stripeGoldUrl
            SaaSPlanCode.FREE -> ""
        }
        PaymentMethod.PAYSTACK -> when (plan) {
            SaaSPlanCode.PREMIUM -> paystackPremiumUrl
            SaaSPlanCode.GOLD -> paystackGoldUrl
            SaaSPlanCode.FREE -> ""
        }
        PaymentMethod.CRYPTO -> ""
    }
}

@Keep
@IgnoreExtraProperties
data class PaymentOrderDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val targetPlan: String = "PREMIUM",
    val amountUsd: Double = 29.0,
    val method: String = "CRYPTO",
    val cryptoAsset: String? = null,
    val cryptoNetwork: String? = null,
    val walletAddress: String? = null,
    val referenceOrTxHash: String = "",
    val status: String = "PENDING_VERIFICATION",
    val reviewedByUid: String? = null,
    val reviewNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedPlan: SaaSPlanCode get() = SaaSPlanCode.fromCode(targetPlan)
    val resolvedMethod: PaymentMethod get() = PaymentMethod.fromCode(method)
    val resolvedStatus: PaymentOrderStatus get() = PaymentOrderStatus.fromCode(status)
}

@Keep
@IgnoreExtraProperties
data class SubscriptionPlanDoc(
    @DocumentId val id: String = "",
    val code: String = "FREE",
    val displayName: String = "Free Starter",
    val monthlyPriceUsd: Double = 0.0,
    val dailyAuditsLimit: Long = 5L,
    val tagline: String = "",
    val featuresCsv: String = "",
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SubscriptionEventDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eventType: String = "ONBOARDED_FREE",
    val fromPlan: String = "NONE",
    val toPlan: String = "FREE",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAnalysisSummaryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val pair: String = "",
    val decision: String = "WAIT",
    val operatingMode: String = "ANALYSIS_ONLY",
    val includeM5: Boolean = false,
    val executiveSummary: String = "",
    val riskRewardRatio: Double = 0.0,
    val accountEquityUsd: Double = 20.0,
    @ServerTimestamp val createdAt: Timestamp? = null
)
