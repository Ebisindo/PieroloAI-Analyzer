package com.example.domain

import java.net.URI
import java.net.URLDecoder

enum class PartnerLifecycleState(val label: String) {
    DRAFT("DRAFT (Client Preview)"),
    UNDER_REVIEW("UNDER_REVIEW"),
    APPROVED("APPROVED"),
    ACTIVE("ACTIVE"),
    SUSPENDED("SUSPENDED"),
    EXPIRED("EXPIRED"),
    ARCHIVED("ARCHIVED")
}

enum class IbCommissionModel(val label: String) {
    REVENUE_SHARE("Revenue Share"),
    LOT_REBATE("Lot Rebate ($/lot)"),
    CPA("Qualified CPA"),
    HYBRID("Hybrid (CPA + Rebate)")
}

enum class AdminRoleBoundary(val label: String) {
    TENANT_USER("Standard Tenant / Analyst"),
    CLIENT_SANDBOX_ADMIN("Local Preview Admin (Unverified Client Sandbox)"),
    SERVER_VERIFIED_SUPER_ADMIN("Server-Verified Super Admin (Requires Backend + MFA)")
}

data class SuperAdminAuthState(
    val roleBoundary: AdminRoleBoundary = AdminRoleBoundary.TENANT_USER,
    val isServerVerifiedSuperAdmin: Boolean = false,
    val isLocalSandboxUnlocked: Boolean = false,
    val serverAuthRequirementNote: String =
        "Production isSuperAdmin access requires server-verified custom claims, MFA, and audit logging. Client toggles or local storage never grant production Super Admin authority.",
    val lastSessionActionMillis: Long? = null
)

data class SuperAdminAuditEntry(
    val id: Long,
    val timestampMillis: Long,
    val actorLabel: String,
    val action: String,
    val brokerId: String,
    val detail: String,
    val outcome: String
)

data class BrokerPartnerConfig(
    val brokerId: String = "deriv",
    val brokerName: String = "Deriv",
    val legalEntity: String = "Deriv Group (Deriv (FX) Ltd / Deriv (SVG) LLC)",
    val officialWebsite: String = "https://deriv.com",
    val legalDisclosure: String =
        "Deriv offers 24/7 Synthetic Indices alongside Forex and Metals via Deriv MT5 (DMT5), Deriv X, and Deriv cTrader.",
    val platforms: List<String> = listOf("Deriv MT5 (DMT5)", "Deriv X", "Deriv cTrader"),
    val supportedMarkets: List<String> = listOf(
        "Volatility Indices (V10–V100, 1s)",
        "Crash & Boom Indices",
        "Step & Jump Indices",
        "Forex & Metals"
    ),
    val supportedJurisdictions: List<String> = listOf("Global Non-Restricted Jurisdictions (SVG / Labuan / BVI / VFSC)"),
    val accountTypes: List<String> = listOf("Derived", "Financial", "Financial STP", "Swap-Free"),
    val allowedHosts: List<String> = listOf(
        "deriv.com",
        "track.deriv.com",
        "app.deriv.com",
        "hub.deriv.com",
        "partners.deriv.com"
    ),
    val minPlatformEquityUsd: Double = DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD,
    val commissionModel: IbCommissionModel = IbCommissionModel.REVENUE_SHARE,
    val ibPartnerId: String = "",
    val attributionNote: String = "Attribution clicks are tracked on partner links; clicks never guarantee verified registrations.",
    val verificationEvidence: String = "",
    val lifecycleState: PartnerLifecycleState = PartnerLifecycleState.DRAFT,
    val isPublishedInDirectory: Boolean = true,
    val referralUrl: String = "",
    val extractedIbCode: String? = null,
    val lastUpdatedMillis: Long? = null,
    val isServerVerified: Boolean = false,
    val isCustomBroker: Boolean = false
)

sealed interface ReferralValidationResult {
    data class Valid(
        val normalizedUrl: String,
        val host: String,
        val extractedIbCode: String?
    ) : ReferralValidationResult

    data class Invalid(val reason: String) : ReferralValidationResult
}

object BrokerPartnerDefaults {

    fun defaultCatalog(): List<BrokerPartnerConfig> = listOf(
        BrokerPartnerConfig(
            brokerId = "deriv",
            brokerName = "Deriv",
            legalEntity = "Deriv Group (Deriv (FX) Ltd / Deriv (SVG) LLC)",
            officialWebsite = "https://deriv.com",
            legalDisclosure = "Deriv provides 24/7 Synthetic Indices alongside Forex and Metals via Deriv MT5 (DMT5), Deriv X, and Deriv cTrader. PieroloAI enforces a $20.00 minimum Account Equity floor.",
            platforms = listOf("Deriv MT5 (DMT5)", "Deriv X", "Deriv cTrader"),
            supportedMarkets = listOf(
                "Volatility Indices (V10–V100, 1s)",
                "Crash & Boom Indices",
                "Step & Jump Indices",
                "Forex & Metals"
            ),
            supportedJurisdictions = listOf("International (SVG / Labuan / BVI / VFSC)"),
            accountTypes = listOf("Derived", "Financial", "Financial STP", "Swap-Free"),
            allowedHosts = listOf(
                "deriv.com",
                "track.deriv.com",
                "app.deriv.com",
                "hub.deriv.com",
                "partners.deriv.com"
            ),
            minPlatformEquityUsd = DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD,
            commissionModel = IbCommissionModel.REVENUE_SHARE,
            verificationEvidence = "Pending partner portal agreement ID",
            lifecycleState = PartnerLifecycleState.DRAFT,
            isPublishedInDirectory = true
        ),
        BrokerPartnerConfig(
            brokerId = "exness",
            brokerName = "Exness",
            legalEntity = "Exness (SC) Ltd / Exness B.V.",
            officialWebsite = "https://www.exness.com",
            legalDisclosure = "Exness offers multi-asset Forex, Metals (XAUUSD), Indices, and Crypto CFDs on MT4, MT5, and Exness Terminal. PieroloAI enforces a $20.00 minimum Account Equity floor.",
            platforms = listOf("MetaTrader 4", "MetaTrader 5", "Exness Terminal", "Exness Trade"),
            supportedMarkets = listOf(
                "Major & Cross Forex",
                "Metals (XAUUSD / XAGUSD)",
                "Global Indices & Energies",
                "Crypto CFDs"
            ),
            supportedJurisdictions = listOf("FSA Seychelles / CBCS / FSC Mauritius / CMA Kenya"),
            accountTypes = listOf("Standard", "Standard Cent", "Raw Spread", "Zero", "Pro"),
            allowedHosts = listOf(
                "exness.com",
                "one.exness.link",
                "one.exness-track.com",
                "my.exness.com",
                "partners.exness.com"
            ),
            minPlatformEquityUsd = DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD,
            commissionModel = IbCommissionModel.LOT_REBATE,
            verificationEvidence = "Pending Exness Partner Portal IB ID",
            lifecycleState = PartnerLifecycleState.DRAFT,
            isPublishedInDirectory = true
        ),
        BrokerPartnerConfig(
            brokerId = "xm",
            brokerName = "XM Global",
            legalEntity = "XM Global Limited",
            officialWebsite = "https://www.xm.com",
            legalDisclosure = "XM Global provides Forex, Commodities, Equity Indices, and Precious Metals on MT4 and MT5 with negative balance protection. Subject to regional eligibility.",
            platforms = listOf("MetaTrader 4", "MetaTrader 5", "XM App"),
            supportedMarkets = listOf("Forex Majors/Minors", "Precious Metals", "Indices", "Energies"),
            supportedJurisdictions = listOf("FSC Belize / DFSA / CySEC (Entity-Specific)"),
            accountTypes = listOf("Standard", "Micro", "XM Ultra Low"),
            allowedHosts = listOf(
                "xm.com",
                "partners.xm.com",
                "clicks.pipaffiliates.com"
            ),
            minPlatformEquityUsd = DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD,
            commissionModel = IbCommissionModel.HYBRID,
            verificationEvidence = "Pending XM Partner verification",
            lifecycleState = PartnerLifecycleState.DRAFT,
            isPublishedInDirectory = true
        ),
        BrokerPartnerConfig(
            brokerId = "icmarkets",
            brokerName = "IC Markets",
            legalEntity = "Raw Trading Ltd (IC Markets Global)",
            officialWebsite = "https://www.icmarkets.com",
            legalDisclosure = "IC Markets provides Raw Spread liquidity across Forex, Metals, and Indices on MT4, MT5, and cTrader. Availability depends on client jurisdiction.",
            platforms = listOf("MetaTrader 4", "MetaTrader 5", "cTrader"),
            supportedMarkets = listOf("Raw Spread Forex", "Metals & Commodities", "Equity Indices"),
            supportedJurisdictions = listOf("FSA Seychelles / SCB Bahamas / CySEC"),
            accountTypes = listOf("Raw Spread", "Standard", "cTrader Raw"),
            allowedHosts = listOf(
                "icmarkets.com",
                "partners.icmarkets.com",
                "icmarkets-zh.com"
            ),
            minPlatformEquityUsd = DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD,
            commissionModel = IbCommissionModel.LOT_REBATE,
            verificationEvidence = "Pending IC Markets IB agreement",
            lifecycleState = PartnerLifecycleState.DRAFT,
            isPublishedInDirectory = true
        )
    )
}

object BrokerReferralValidator {

    private val DEFAULT_DERIV_HOSTS = listOf(
        "deriv.com",
        "track.deriv.com",
        "app.deriv.com",
        "hub.deriv.com",
        "partners.deriv.com"
    )
    private val SAFE_HOST_REGEX = Regex("^[a-z0-9.-]+$")
    private val IPV4_REGEX = Regex("^\\d{1,3}(\\.\\d{1,3}){3}$")
    private val IB_QUERY_KEYS = setOf(
        "t", "aff", "referral", "ib", "partner", "c", "a", "sidc", "token", "utm_campaign", "mpc"
    )

    fun validateDerivReferralLink(rawInput: String): ReferralValidationResult =
        validateBrokerReferralLink(rawInput, DEFAULT_DERIV_HOSTS, "Deriv")

    fun validateBrokerReferralLink(
        rawInput: String,
        allowedHosts: List<String>,
        brokerLabel: String = "Broker"
    ): ReferralValidationResult {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) {
            return ReferralValidationResult.Invalid("Enter a Broker-issued $brokerLabel referral URL (https://...).")
        }
        if (trimmed.any { it.isWhitespace() || it.isISOControl() }) {
            return ReferralValidationResult.Invalid("Referral URL must not contain spaces or control characters.")
        }
        if (trimmed.length > 512) {
            return ReferralValidationResult.Invalid("Referral URL exceeds maximum length (512 characters).")
        }

        val normalizedAllowlist = parseAllowlistedHosts(allowedHosts)
        if (normalizedAllowlist.isEmpty()) {
            return ReferralValidationResult.Invalid("At least one valid HTTPS allowlisted domain is required for $brokerLabel.")
        }

        val parsed = runCatching { URI(trimmed) }.getOrNull()
            ?: return ReferralValidationResult.Invalid("Malformed URL syntax.")

        val scheme = parsed.scheme?.lowercase()
        if (scheme != "https") {
            return ReferralValidationResult.Invalid("Only HTTPS URLs are permitted for broker referral destinations.")
        }
        if (parsed.rawUserInfo != null) {
            return ReferralValidationResult.Invalid("Embedded credentials/userinfo are prohibited in referral URLs.")
        }

        val host = parsed.host?.lowercase()?.trimEnd('.')
            ?: return ReferralValidationResult.Invalid("Referral URL must specify a valid host.")

        if (!SAFE_HOST_REGEX.matches(host) || IPV4_REGEX.matches(host)) {
            return ReferralValidationResult.Invalid("Host '$host' is not a valid domain name.")
        }

        val isAllowlisted = normalizedAllowlist.any { allowed ->
            host == allowed || host.endsWith(".$allowed")
        }
        if (!isAllowlisted) {
            return ReferralValidationResult.Invalid(
                "Host '$host' is not allowlisted for $brokerLabel. Approved domains: ${normalizedAllowlist.joinToString(", ")}."
            )
        }

        val ibCode = extractIbCode(parsed.rawPath, parsed.rawQuery)
        return ReferralValidationResult.Valid(
            normalizedUrl = trimmed,
            host = host,
            extractedIbCode = ibCode
        )
    }

    fun validateOfficialWebsite(rawUrl: String): Result<String> {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("Official broker website URL is required (https://...)."))
        }
        if (trimmed.any { it.isWhitespace() || it.isISOControl() }) {
            return Result.failure(IllegalArgumentException("Official website must not contain spaces or control characters."))
        }
        val parsed = runCatching { URI(trimmed) }.getOrNull()
            ?: return Result.failure(IllegalArgumentException("Malformed official website URL."))
        if (parsed.scheme?.lowercase() != "https" || parsed.rawUserInfo != null) {
            return Result.failure(IllegalArgumentException("Official website must use HTTPS without embedded credentials."))
        }
        val host = parsed.host?.lowercase()?.trimEnd('.')
            ?: return Result.failure(IllegalArgumentException("Official website must include a valid host."))
        if (!SAFE_HOST_REGEX.matches(host) || IPV4_REGEX.matches(host) || !host.contains('.')) {
            return Result.failure(IllegalArgumentException("Invalid website domain '$host'."))
        }
        return Result.success(trimmed)
    }

    fun parseAllowlistedHosts(rawHosts: List<String>): List<String> =
        rawHosts.map { it.trim().lowercase().removePrefix("https://").removePrefix("http://").substringBefore("/").trimEnd('.') }
            .filter { host ->
                host.isNotBlank() &&
                    host.contains('.') &&
                    SAFE_HOST_REGEX.matches(host) &&
                    !IPV4_REGEX.matches(host) &&
                    host != "localhost"
            }
            .distinct()

    private fun extractIbCode(rawPath: String?, rawQuery: String?): String? {
        if (!rawQuery.isNullOrBlank()) {
            val fromQuery = rawQuery.split("&")
                .mapNotNull { pair ->
                    val idx = pair.indexOf('=')
                    if (idx <= 0) return@mapNotNull null
                    val key = runCatching { URLDecoder.decode(pair.substring(0, idx), "UTF-8") }
                        .getOrNull()?.lowercase() ?: return@mapNotNull null
                    val value = runCatching { URLDecoder.decode(pair.substring(idx + 1), "UTF-8") }
                        .getOrNull()?.trim() ?: return@mapNotNull null
                    if (key in IB_QUERY_KEYS && value.isNotBlank()) value else null
                }
                .firstOrNull()
            if (fromQuery != null) return fromQuery
        }

        // Handle Exness-style affiliate path segments such as /a/<partner_code> or /_ib_token
        if (!rawPath.isNullOrBlank()) {
            val segments = rawPath.split("/").filter { it.isNotBlank() }
            val aIndex = segments.indexOfFirst { it.equals("a", ignoreCase = true) }
            if (aIndex >= 0 && aIndex + 1 < segments.size) {
                return segments[aIndex + 1].take(48)
            }
            val underscoreToken = segments.firstOrNull { it.startsWith("_") && it.length > 2 }
            if (underscoreToken != null) {
                return underscoreToken.take(48)
            }
        }
        return null
    }
}

object SuperAdminGovernanceValidator {

    fun validatePublicationTransition(
        config: BrokerPartnerConfig,
        targetState: PartnerLifecycleState
    ): Result<Unit> {
        if (targetState == PartnerLifecycleState.APPROVED || targetState == PartnerLifecycleState.ACTIVE) {
            if (config.brokerName.isBlank() || config.legalEntity.isBlank()) {
                return Result.failure(IllegalArgumentException("Broker name and legal entity are required before approval."))
            }
            if (config.legalDisclosure.isBlank()) {
                return Result.failure(IllegalArgumentException("Regulatory / legal disclosure is required before approval."))
            }
            if (config.minPlatformEquityUsd < DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD) {
                return Result.failure(
                    IllegalArgumentException(
                        "Platform minimum Account Equity cannot be set below $${"%.2f".format(DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD)}."
                    )
                )
            }
            if (config.referralUrl.isBlank()) {
                return Result.failure(
                    IllegalArgumentException("Configure and validate an HTTPS allowlisted IB referral link before setting ${targetState.label}.")
                )
            }
            val urlCheck = BrokerReferralValidator.validateBrokerReferralLink(
                rawInput = config.referralUrl,
                allowedHosts = config.allowedHosts,
                brokerLabel = config.brokerName
            )
            if (urlCheck is ReferralValidationResult.Invalid) {
                return Result.failure(IllegalArgumentException(urlCheck.reason))
            }
            if (config.verificationEvidence.isBlank()) {
                return Result.failure(
                    IllegalArgumentException("Provide verification evidence or IB agreement reference before ${targetState.label}.")
                )
            }
        }
        return Result.success(Unit)
    }
}
